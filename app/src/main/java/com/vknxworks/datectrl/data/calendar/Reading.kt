package com.vknxworks.datectrl.data.calendar

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

/** An answer of the phone's calendar that may be "there is none". Without an answer there is no [Answer] at all. */
class Answer<out T>(val value: T)

/**
 * One read of the phone's calendar: null when it gave nothing to read, or failed on the way. "Can't be read" is
 * never the same as "empty": an empty list is an answer.
 */
internal inline fun <C : AutoCloseable, T : Any> readOrNull(open: () -> C?, rows: (C) -> T): T? = try {
    open()?.use(rows)
} catch (e: CancellationException) {
    throw e
} catch (_: Exception) {
    null
}

/** The pauses between tries while a page shows that the calendar can't be read. Coming back to the app starts over. */
internal val READ_AGAIN = longArrayOf(1_000, 2_000, 5_000, 10_000, 30_000, 60_000)

/** The pauses where somebody waits for a page to open, or Android for a reminder. */
internal val READ_AGAIN_SOON = longArrayOf(1_000, 2_000)

/** Reads until there is an answer, with [pauses] in between; [failed] runs once, after the first try without one. */
internal suspend fun <T : Any> readUntilAnswered(pauses: LongArray = READ_AGAIN, failed: () -> Unit = {}, read: suspend () -> T?): T? {
    read()?.let { return it }
    failed()
    for (pause in pauses) {
        delay(pause)
        read()?.let { return it }
    }
    return null
}
