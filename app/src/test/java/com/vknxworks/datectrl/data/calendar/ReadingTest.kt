package com.vknxworks.datectrl.data.calendar

import com.vknxworks.datectrl.ui.common.CalendarRead
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** A calendar that can't be read is never taken for an empty one. */
class ReadingTest {
    private class Rows(val list: List<String>, val breaks: Boolean = false) : AutoCloseable {
        var closed = false
        fun all(): List<String> = if (breaks) error("the storage went away") else list
        override fun close() { closed = true }
    }

    private val now = longArrayOf(1, 1, 1)

    @Test
    fun noCursorIsNoAnswer() = assertNull(readOrNull<Rows, List<String>>({ null }) { it.all() })

    @Test
    fun aQueryThatThrowsIsNoAnswer() = assertNull(readOrNull<Rows, List<String>>({ throw IllegalStateException() }) { it.all() })

    @Test
    fun aReadThatBreaksOffIsNoAnswerAndIsClosed() {
        val rows = Rows(listOf("a"), breaks = true)
        assertNull(readOrNull({ rows }) { it.all() })
        assertTrue(rows.closed)
    }

    @Test
    fun anEmptyCalendarIsAnAnswer() {
        val rows = Rows(emptyList())
        assertEquals(emptyList<String>(), readOrNull({ rows }) { it.all() })
        assertTrue(rows.closed)
    }

    @Test
    fun aStoppedReadStaysStopped() {
        try {
            readOrNull<Rows, List<String>>({ throw CancellationException() }) { it.all() }
            fail("swallowed")
        } catch (_: CancellationException) {
        }
    }

    @Test
    fun twoFailedReadsAreTriedAgainAndToldOnce() = runBlocking {
        var tries = 0
        var told = 0
        val got = readUntilAnswered(now, failed = { told++ }) { if (++tries <= 2) null else listOf("Haircut") }
        assertEquals(listOf("Haircut"), got)
        assertEquals(3, tries)
        assertEquals(1, told)
    }

    @Test
    fun anAnswerAtOnceTellsNothing() = runBlocking {
        var told = 0
        assertEquals(emptyList<String>(), readUntilAnswered(now, failed = { told++ }) { emptyList<String>() })
        assertEquals(0, told)
    }

    @Test
    fun itGivesUpWithoutAnAnswer() = runBlocking {
        var tries = 0
        assertNull(readUntilAnswered<List<String>>(now) { tries++; null })
        assertEquals(4, tries)
    }

    @Test
    fun whatWasShownStaysButNotUnderAnotherDay() {
        val monday = CalendarRead("monday", listOf("Haircut"), failed = false)
        assertEquals(CalendarRead("monday", listOf("Haircut"), failed = true), monday.failedFor("monday"))
        assertEquals(CalendarRead<List<String>>("tuesday", null, failed = true), monday.failedFor("tuesday"))
    }
}
