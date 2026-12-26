package com.vknxworks.datectrl.data.settings

import android.content.Context
import androidx.annotation.StringRes
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vknxworks.datectrl.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException

private val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(name = "datectrl")

/** The first day of the week in the month view. */
enum class WeekStart(@StringRes val label: Int) {
    PHONE(R.string.week_phone),
    MONDAY(R.string.week_monday),
    SATURDAY(R.string.week_saturday),
    SUNDAY(R.string.week_sunday),
}

/** What the first tab shows: the month, or a week or a day with its hours. */
enum class CalendarView(@StringRes val label: Int) {
    MONTH(R.string.tab_month),
    WEEK(R.string.view_week),
    DAY(R.string.view_day),
}

/** How long DateCtrl can be in the background before the app lock asks again (-1: only after a restart). */
enum class LockTimeout(@StringRes val label: Int, val millis: Long) {
    IMMEDIATELY(R.string.lock_again_immediately, 0L),
    MINUTE_1(R.string.lock_again_1m, 60_000L),
    MINUTES_5(R.string.lock_again_5m, 5 * 60_000L),
    MINUTES_15(R.string.lock_again_15m, 15 * 60_000L),
    HOUR_1(R.string.lock_again_1h, 60 * 60_000L),
    RESTART(R.string.lock_again_restart, -1L),
}

data class AppSettings(
    val weekStart: WeekStart = WeekStart.PHONE,
    /** Reminder for new events, in minutes before (-1: none). */
    val defaultReminder: Int = 10,
    /** Length of new events, in minutes. */
    val defaultDuration: Int = 60,
    /** Calendar for new events (-1: the first one that can be written). */
    val defaultCalendar: Long = -1L,
    /** DateCtrl shows event reminders as notifications. */
    val reminders: Boolean = true,
    /** Week numbers next to the month view. */
    val weekNumbers: Boolean = false,
    /** Month, week or day on the first tab. */
    val view: CalendarView = CalendarView.MONTH,
    /** App lock: when it asks again after DateCtrl was in the background. */
    val lockTimeout: LockTimeout = LockTimeout.IMMEDIATELY,
    /** "Hide in screenshots": FLAG_SECURE on the app's windows (screenshots, recordings and the Recents preview). */
    val hideScreenshots: Boolean = false,
    /** "Hide in recent apps": the Recents view shows a blank card. Screenshots still work. */
    val hideRecents: Boolean = false,
)

class SettingsRepository(private val context: Context, scope: CoroutineScope) {
    private object K {
        val weekStart = stringPreferencesKey("week_start")
        val defaultReminder = intPreferencesKey("default_reminder")
        val defaultDuration = intPreferencesKey("default_duration")
        val defaultCalendar = longPreferencesKey("default_calendar")
        val reminders = booleanPreferencesKey("reminders")
        val weekNumbers = booleanPreferencesKey("week_numbers")
        val view = stringPreferencesKey("view")
        val lockTimeout = stringPreferencesKey("lock_timeout")
        val hideScreenshots = booleanPreferencesKey("hide_screenshots")
        val hideRecents = booleanPreferencesKey("hide_recents")
    }

    /** The settings file. While it can't be read: hidden in screenshots and recent apps, and event reminders on. */
    val safe = SafePrefs(context.appDataStore, File(context.filesDir, "datastore/datectrl.preferences_pb")) {
        it[K.hideScreenshots] = true
        it[K.hideRecents] = true
        it[K.reminders] = true
    }

    private val current = MutableStateFlow(safe.cautious.toSettings())
    private val read = MutableStateFlow(false)

    /** The settings; careful ones until the saved ones have been read (see [loaded]), and while they can't be. */
    val settings: StateFlow<AppSettings> = current

    /**
     * True once the saved settings have been read from storage, or couldn't be. Always set after [settings] got its first
     * saved value, so whoever sees `true` here also sees the saved settings.
     */
    val loaded: StateFlow<Boolean> = read

    init {
        scope.launch {
            safe.dataOrCautious.collect { p ->
                current.value = p.toSettings()
                read.value = true
            }
        }
    }

    private fun Preferences.toSettings() = AppSettings(
        weekStart = enumOr(this[K.weekStart], WeekStart.PHONE),
        defaultReminder = this[K.defaultReminder] ?: 10,
        defaultDuration = this[K.defaultDuration] ?: 60,
        defaultCalendar = this[K.defaultCalendar] ?: -1L,
        reminders = this[K.reminders] ?: true,
        weekNumbers = this[K.weekNumbers] ?: false,
        view = enumOr(this[K.view], CalendarView.MONTH),
        lockTimeout = enumOr(this[K.lockTimeout], LockTimeout.IMMEDIATELY),
        hideScreenshots = this[K.hideScreenshots] ?: false,
        hideRecents = this[K.hideRecents] ?: false,
    )

    /** The saved settings, or null while they can't be read. */
    suspend fun saved(): AppSettings? = safe.dataOrCautious.first().takeIf { it !== safe.cautious }?.toSettings()

    /** "Event reminders", also when nothing else of the app runs. */
    suspend fun reminders(): Boolean = safe.dataOrCautious.first().toSettings().reminders

    private val _notSaved = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /** A change that couldn't be saved although the settings can be read: the app says so ([com.vknxworks.datectrl.ui.components.NotSavedNotice]). */
    val notSaved: SharedFlow<Unit> = _notSaved

    /** Saves a change. False when the phone's storage fails or the settings can't be read: they stay as they were. */
    suspend fun update(quiet: Boolean = false, transform: (AppSettings) -> AppSettings): Boolean {
        try {
            safe.edit { p ->
                val s = transform(p.toSettings())
                p[K.weekStart] = s.weekStart.name
                p[K.defaultReminder] = s.defaultReminder
                p[K.defaultDuration] = s.defaultDuration
                p[K.defaultCalendar] = s.defaultCalendar
                p[K.reminders] = s.reminders
                p[K.weekNumbers] = s.weekNumbers
                p[K.view] = s.view.name
                p[K.lockTimeout] = s.lockTimeout.name
                p[K.hideScreenshots] = s.hideScreenshots
                p[K.hideRecents] = s.hideRecents
            }
            return true
        } catch (e: IOException) {
            if (!quiet && !safe.unreadable.value) _notSaved.tryEmit(Unit)
            return false
        }
    }
}

private inline fun <reified E : Enum<E>> enumOr(name: String?, default: E): E =
    name?.let { n -> enumValues<E>().firstOrNull { it.name == n } } ?: default
