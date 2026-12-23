package com.vknxworks.datectrl.ui

import com.vknxworks.datectrl.data.calendar.Instance
import com.vknxworks.datectrl.ui.month.DayLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

class DayLayoutTest {
    private val zone = ZoneId.of("Europe/Brussels")
    private val day = LocalDate.of(2026, 11, 4)

    private fun at(d: LocalDate, h: Int, m: Int = 0) = d.atTime(h, m).atZone(zone).toInstant().toEpochMilli()
    private fun ev(id: Long, begin: Long, end: Long, allDay: Boolean = false) = Instance(id, begin, end, "E$id", "", allDay, 1, 0, false)
    private fun of(vararg e: Instance, on: LocalDate = day) = DayLayout.of(e.toList(), on, zone)

    @Test
    fun `events apart keep the full width`() {
        val b = of(ev(1, at(day, 9), at(day, 10)), ev(2, at(day, 10), at(day, 11)))
        assertEquals(listOf(540 to 600, 600 to 660), b.map { it.from to it.to })
        assertTrue(b.all { it.column == 0 && it.columns == 1 })
    }

    @Test
    fun `overlapping events stand side by side and reuse a free column`() {
        val b = of(ev(1, at(day, 9), at(day, 12)), ev(2, at(day, 9, 30), at(day, 10)), ev(3, at(day, 10), at(day, 11)), ev(4, at(day, 14), at(day, 15)))
        assertEquals(listOf(0 to 2, 1 to 2, 1 to 2, 0 to 1), b.map { it.column to it.columns })
    }

    @Test
    fun `a short event is drawn at least half an hour long, also just before midnight`() {
        assertEquals(listOf(600 to 630), of(ev(1, at(day, 10), at(day, 10, 5))).map { it.from to it.to })
        assertEquals(listOf(1410 to 1440), of(ev(1, at(day, 23, 55), at(day, 23, 58))).map { it.from to it.to })
    }

    @Test
    fun `an event across midnight stops and goes on at the day's edge`() {
        val night = ev(1, at(day, 22), at(day.plusDays(1), 2))
        assertEquals(1320 to 1440, of(night).single().let { it.from to it.to })
        assertEquals(0 to 120, of(night, on = day.plusDays(1)).single().let { it.from to it.to })
    }

    @Test
    fun `all-day events and days filled from midnight to midnight go above the hours`() {
        val trip = ev(1, at(day.minusDays(1), 12), at(day.plusDays(1), 12))
        val holiday = ev(2, day.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(), day.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(), allDay = true)
        assertTrue(of(trip, holiday).isEmpty())
        assertTrue(DayLayout.fillsDay(trip, day, zone) && DayLayout.fillsDay(holiday, day, zone))
        assertTrue(!DayLayout.fillsDay(trip, day.plusDays(1), zone))
    }

    @Test
    fun `the clock's own time counts on the day it changes`() {
        val change = LocalDate.of(2026, 3, 29)
        val e = ev(1, LocalDateTime.of(2026, 3, 29, 9, 0).atZone(zone).toInstant().toEpochMilli(), LocalDateTime.of(2026, 3, 29, 10, 0).atZone(zone).toInstant().toEpochMilli())
        assertEquals(540 to 600, of(e, on = change).single().let { it.from to it.to })
    }
}
