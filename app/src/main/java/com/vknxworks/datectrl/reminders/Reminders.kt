package com.vknxworks.datectrl.reminders

import android.app.AlarmManager
import com.vknxworks.datectrl.data.calendar.READ_AGAIN_SOON
import com.vknxworks.datectrl.data.calendar.readOrNull
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.CalendarContract
import android.provider.CalendarContract.CalendarAlerts
import androidx.core.content.ContextCompat
import com.vknxworks.datectrl.MainActivity
import com.vknxworks.datectrl.R
import com.vknxworks.datectrl.container
import com.vknxworks.datectrl.ui.common.timeRange
import kotlinx.coroutines.runBlocking

/**
 * Android's calendar storage keeps track of reminders and broadcasts EVENT_REMINDER when one is due; the
 * calendar app shows it. DateCtrl reads the due alerts, shows a notification for each and marks them shown.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != CalendarContract.ACTION_EVENT_REMINDER) return
        val alarmTime = intent.data?.lastPathSegment?.toLongOrNull() ?: System.currentTimeMillis()
        val pending = goAsync()
        Thread {
            try {
                Reminders.fireOrLater(context.applicationContext, alarmTime, 0)
            } catch (_: Throwable) {
                // A broken calendar provider must never crash the app.
            }
            try {
                // Any calendar broadcast is also a chance to set lost snooze alarms again (DateCtrl was force-stopped,
                // or the phone started and the restart broadcast hasn't come yet).
                Snoozes.rearm(context.applicationContext)
            } catch (_: Throwable) {
                // A broken calendar provider must never crash the app.
            } finally {
                pending.finish()
            }
        }.start()
    }
}

/** The buttons on a reminder: Snooze, Dismiss, and swiping it away. Not exported. */
class ReminderActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_READ_AGAIN) {
            val waiting = goAsync()
            Thread {
                try {
                    Reminders.fireOrLater(context.applicationContext, intent.getLongExtra(EXTRA_DUE, 0L), intent.getIntExtra(EXTRA_TRY, 1))
                } catch (_: Throwable) {
                } finally {
                    waiting.finish()
                }
            }.start()
            return
        }
        val r = Reminders.Reminder.from(intent) ?: return
        val pending = goAsync()
        Thread {
            try {
                when (intent.action) {
                    ACTION_DISMISS -> Reminders.dismiss(context.applicationContext, r)
                    ACTION_SNOOZE -> Reminders.snooze(context.applicationContext, r)
                    // Left from DateCtrl 0.6.1 and older (a snooze without calendar write access).
                    ACTION_REPOST -> Reminders.show(context.applicationContext, r)
                    ACTION_SNOOZE_DUE -> {
                        val at = intent.getLongExtra(Snoozes.EXTRA_AT, 0L)
                        if (at > 0) {
                            Snoozes.alarm(context.applicationContext, r.eventId, r.begin, at)
                        } else {
                            // An alarm set by DateCtrl 0.6.1: show whatever is due now.
                            Reminders.fireOrLater(context.applicationContext, System.currentTimeMillis(), 0)
                        }
                    }
                }
            } catch (_: Throwable) {
            } finally {
                pending.finish()
            }
        }.start()
    }

    companion object {
        const val ACTION_DISMISS = "com.vknxworks.datectrl.REMINDER_DISMISS"
        const val ACTION_SNOOZE = "com.vknxworks.datectrl.REMINDER_SNOOZE"
        const val ACTION_REPOST = "com.vknxworks.datectrl.REMINDER_REPOST"
        const val ACTION_SNOOZE_DUE = "com.vknxworks.datectrl.REMINDER_SNOOZE_DUE"

        /** The calendar couldn't be read when a reminder was due: try again. */
        const val ACTION_READ_AGAIN = "com.vknxworks.datectrl.REMINDER_READ_AGAIN"
        const val EXTRA_DUE = "due"
        const val EXTRA_TRY = "try"
    }
}

object Reminders {
    const val CHANNEL = "reminders"

    /**
     * Set on the notification's open intent, so opening a reminder cancels a snooze waiting for it. Holds this
     * install's secret token ([Snoozes.openToken]), not just "true", so another app can't fake it.
     */
    const val EXTRA_FROM_REMINDER = "com.vknxworks.datectrl.FROM_REMINDER"
    private const val SNOOZE_MS = 10 * 60_000L

    data class Reminder(val eventId: Long, val begin: Long, val end: Long, val title: String, val location: String, val allDay: Boolean) {
        val notificationId: Int get() = (eventId * 31 + begin / 60_000).hashCode()

        fun into(intent: Intent): Intent = intent
            .putExtra("event_id", eventId).putExtra("begin", begin).putExtra("end", end)
            .putExtra("title", title).putExtra("location", location).putExtra("all_day", allDay)

        companion object {
            fun from(intent: Intent): Reminder? = runCatching {
                val id = intent.getLongExtra("event_id", -1L)
                if (id <= 0) return null
                Reminder(
                    id, intent.getLongExtra("begin", 0L), intent.getLongExtra("end", 0L),
                    intent.getStringExtra("title").orEmpty(), intent.getStringExtra("location").orEmpty(), intent.getBooleanExtra("all_day", false),
                )
            }.getOrNull()
        }
    }

    private fun granted(context: Context, p: String) = ContextCompat.checkSelfPermission(context, p) == PackageManager.PERMISSION_GRANTED

    /** "Event reminders" in Settings; read straight from the settings file (the app may not be running). */
    internal fun enabled(context: Context): Boolean = runCatching {
        runBlocking { context.container.settings.reminders() }
    }.getOrDefault(true)

    fun createChannel(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val ch = NotificationChannel(CHANNEL, context.getString(R.string.ch_reminders), NotificationManager.IMPORTANCE_HIGH).apply {
            description = context.getString(R.string.ch_reminders_desc)
            lockscreenVisibility = Notification.VISIBILITY_PRIVATE
        }
        nm.createNotificationChannel(ch)
    }

    /** The waits before the next try while the calendar can't be read: an alarm each, as DateCtrl may not be running. */
    internal val TRY_AGAIN_MS = longArrayOf(30_000, 60_000, 2 * 60_000, 5 * 60_000, 10 * 60_000, 30 * 60_000, 60 * 60_000)

    /** [fire], and when the calendar can't be read: again after a second and two more, and then by an alarm ([round] counts those). */
    fun fireOrLater(context: Context, alarmTime: Long, round: Int) {
        if (fire(context, alarmTime)) return
        for (pause in READ_AGAIN_SOON) {
            Thread.sleep(pause)
            if (fire(context, alarmTime)) return
        }
        val wait = TRY_AGAIN_MS.getOrNull(round) ?: return
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val pi = PendingIntent.getBroadcast(
            context, 0,
            Intent(context, ReminderActionReceiver::class.java).setAction(ReminderActionReceiver.ACTION_READ_AGAIN)
                .putExtra(ReminderActionReceiver.EXTRA_DUE, alarmTime).putExtra(ReminderActionReceiver.EXTRA_TRY, round + 1),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val at = System.currentTimeMillis() + wait
        val exact = runCatching { am.canScheduleExactAlarms() }.getOrDefault(false) &&
            runCatching { am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi) }.isSuccess
        if (!exact) runCatching { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi) }
    }

    /** Shows every alert that's due at [alarmTime] (or earlier and not shown yet) and marks it shown. False when they can't be read. */
    fun fire(context: Context, alarmTime: Long): Boolean {
        if (!granted(context, android.Manifest.permission.READ_CALENDAR)) return true
        val show = enabled(context)
        val resolver = context.contentResolver
        val proj = arrayOf(
            CalendarAlerts._ID, CalendarAlerts.EVENT_ID, CalendarAlerts.BEGIN, CalendarAlerts.END,
            CalendarAlerts.TITLE, CalendarAlerts.EVENT_LOCATION, CalendarAlerts.ALL_DAY, CalendarAlerts.ALARM_TIME,
        )
        val now = System.currentTimeMillis()
        // EVENT_REMINDER can be sent by any app, so the time in it is only trusted up to a minute ahead: a made-up
        // time far in the future must not show (and mark as shown) reminders that aren't due yet.
        val upTo = minOf(maxOf(alarmTime, now), now + 60_000L)
        val due = readOrNull({
            resolver.query(
                CalendarAlerts.CONTENT_URI, proj,
                "${CalendarAlerts.STATE}=? AND ${CalendarAlerts.ALARM_TIME}<=?",
                arrayOf(CalendarAlerts.STATE_SCHEDULED.toString(), upTo.toString()),
                "${CalendarAlerts.BEGIN} ASC",
            )
        }) { c ->
            val rows = ArrayList<Triple<Long, Reminder, Long>>()
            while (c.moveToNext()) {
                rows += Triple(
                    c.getLong(0),
                    Reminder(c.getLong(1), c.getLong(2), c.getLong(3), c.getString(4).orEmpty(), c.getString(5).orEmpty(), c.getInt(6) != 0),
                    c.getLong(7),
                )
            }
            rows
        } ?: return false
        val canWrite = granted(context, android.Manifest.permission.WRITE_CALENDAR)
        for ((alertId, r, alertTime) in due) {
            // An event that has already ended only gets a reminder if it ended in the last hour (the phone was off).
            if (show && r.end > now - 3_600_000L) show(context, r)
            if (canWrite) {
                runCatching {
                    resolver.update(
                        ContentUris.withAppendedId(CalendarAlerts.CONTENT_URI, alertId),
                        ContentValues().apply {
                            put(CalendarAlerts.STATE, CalendarAlerts.STATE_FIRED)
                            put(CalendarAlerts.NOTIFY_TIME, now)
                        },
                        null, null,
                    )
                }
            }
            // If this was a snooze, it's shown now: its own alarm isn't needed any more.
            Snoozes.shown(context, r.eventId, r.begin, alertTime)
        }
        return true
    }

    private fun broadcast(context: Context, action: String, r: Reminder, extra: Int): PendingIntent = PendingIntent.getBroadcast(
        context, r.notificationId * 4 + extra,
        r.into(Intent(context, ReminderActionReceiver::class.java).setAction(action)),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    fun show(context: Context, r: Reminder) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        if (!granted(context, android.Manifest.permission.POST_NOTIFICATIONS)) return
        createChannel(context)
        val open = PendingIntent.getActivity(
            context, r.notificationId,
            Intent(context, MainActivity::class.java)
                .setAction(Intent.ACTION_VIEW)
                .setData(ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, r.eventId))
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, r.begin)
                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, r.end)
                .putExtra(EXTRA_FROM_REMINDER, Snoozes.openToken(context))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val title = r.title.ifBlank { context.getString(R.string.no_title) }
        val text = listOf(timeRange(context, r.begin, r.end, r.allDay), r.location).filter { it.isNotBlank() }.joinToString(" · ")
        val public = Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_event)
            .setContentTitle(context.getString(R.string.reminder_public))
            .build()
        val n = Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_event)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setCategory(Notification.CATEGORY_EVENT)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setPublicVersion(public)
            .setContentIntent(open)
            .setDeleteIntent(broadcast(context, ReminderActionReceiver.ACTION_DISMISS, r, 1))
            .setAutoCancel(true)
            .setWhen(r.begin)
            .setShowWhen(!r.allDay)
            .addAction(Notification.Action.Builder(null, context.getString(R.string.snooze), broadcast(context, ReminderActionReceiver.ACTION_SNOOZE, r, 2)).build())
            .addAction(Notification.Action.Builder(null, context.getString(R.string.dismiss), broadcast(context, ReminderActionReceiver.ACTION_DISMISS, r, 1)).build())
            .build()
        runCatching { nm.notify(r.notificationId, n) }
    }

    fun dismiss(context: Context, r: Reminder) {
        context.getSystemService(NotificationManager::class.java)?.cancel(r.notificationId)
        Snoozes.cancel(context, r.eventId, r.begin)
        if (!granted(context, android.Manifest.permission.WRITE_CALENDAR)) return
        runCatching {
            context.contentResolver.update(
                CalendarAlerts.CONTENT_URI,
                ContentValues().apply { put(CalendarAlerts.STATE, CalendarAlerts.STATE_DISMISSED) },
                "${CalendarAlerts.EVENT_ID}=? AND ${CalendarAlerts.BEGIN}=? AND ${CalendarAlerts.STATE}=?",
                arrayOf(r.eventId.toString(), r.begin.toString(), CalendarAlerts.STATE_FIRED.toString()),
            )
        }
    }

    /**
     * Shows the reminder again in 10 minutes. Like the AOSP calendar app, the snooze is written to the calendar
     * storage as a new scheduled alert (the shown one is marked dismissed). An exact alarm (USE_EXACT_ALARM) wakes
     * DateCtrl at the snooze time; DateCtrl also remembers the snooze so it can set the alarm again after a restart
     * (see [Snoozes]). Without calendar write access only the alarm and the record carry it.
     */
    fun snooze(context: Context, r: Reminder) {
        context.getSystemService(NotificationManager::class.java)?.cancel(r.notificationId)
        val now = System.currentTimeMillis()
        if (granted(context, android.Manifest.permission.WRITE_CALENDAR)) {
            runCatching {
                // The alert that was showing is done; the snooze is a new one.
                context.contentResolver.update(
                    CalendarAlerts.CONTENT_URI,
                    ContentValues().apply { put(CalendarAlerts.STATE, CalendarAlerts.STATE_DISMISSED) },
                    "${CalendarAlerts.EVENT_ID}=? AND ${CalendarAlerts.BEGIN}=? AND ${CalendarAlerts.STATE}=?",
                    arrayOf(r.eventId.toString(), r.begin.toString(), CalendarAlerts.STATE_FIRED.toString()),
                )
            }
        }
        Snoozes.snooze(context, r, now + SNOOZE_MS, now)
    }

    /**
     * The columns of the calendar alert a snooze adds: due at [at], scheduled, not yet received or shown (as the
     * AOSP calendar app writes it).
     */
    internal fun snoozeAlert(eventId: Long, begin: Long, end: Long, at: Long, now: Long): List<Pair<String, Long>> = listOf(
        CalendarAlerts.EVENT_ID to eventId,
        CalendarAlerts.BEGIN to begin,
        CalendarAlerts.END to end,
        CalendarAlerts.ALARM_TIME to at,
        CalendarAlerts.CREATION_TIME to now,
        CalendarAlerts.RECEIVED_TIME to 0L,
        CalendarAlerts.NOTIFY_TIME to 0L,
        CalendarAlerts.STATE to CalendarAlerts.STATE_SCHEDULED.toLong(),
        CalendarAlerts.MINUTES to 0L,
    )
}
