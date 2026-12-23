package com.vknxworks.datectrl.ui.month

import com.vknxworks.datectrl.data.calendar.Instance
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** An event's place in one day of the week and day views: minutes from midnight, and its column among events at the same time. */
data class DayBlock(val event: Instance, val from: Int, val to: Int, val column: Int, val columns: Int)

object DayLayout {
    const val DAY_MINUTES = 24 * 60

    /** Shorter events are drawn this long, so there's something to read and tap. */
    const val SHORTEST = 30

    /** Whether [e] fills all of [day]: it goes above the hours instead of between them. */
    fun fillsDay(e: Instance, day: LocalDate, zone: ZoneId = ZoneId.systemDefault()): Boolean {
        if (e.allDay) return e.isOn(day, zone)
        return e.begin <= day.atStartOfDay(zone).toInstant().toEpochMilli() && e.end >= day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
    }

    /** Minutes from midnight on the clock (so 9:00 stands at 9:00 too on days when the clock changes). */
    private fun minuteOf(millis: Long, day: LocalDate, zone: ZoneId): Int {
        val t = Instant.ofEpochMilli(millis).atZone(zone)
        return when {
            t.toLocalDate().isBefore(day) -> 0
            t.toLocalDate().isAfter(day) -> DAY_MINUTES
            else -> t.hour * 60 + t.minute
        }
    }

    /**
     * The timed events of [day], side by side where they overlap: each group of events that touch gets as many
     * columns as it needs, and an event takes the first column that's free.
     */
    fun of(events: List<Instance>, day: LocalDate, zone: ZoneId = ZoneId.systemDefault()): List<DayBlock> {
        class Item(val e: Instance, val from: Int, val to: Int) { var column = 0 }
        val items = events.filter { !it.allDay && it.isOn(day, zone) && !fillsDay(it, day, zone) }.map { e ->
            val from = minuteOf(e.begin, day, zone).coerceAtMost(DAY_MINUTES - SHORTEST)
            Item(e, from, minuteOf(e.end, day, zone).coerceIn(from + SHORTEST, DAY_MINUTES))
        }.sortedWith(compareBy<Item> { it.from }.thenByDescending { it.to }.thenBy { it.e.eventId })
        val out = ArrayList<DayBlock>(items.size)
        val group = ArrayList<Item>()
        val ends = ArrayList<Int>()
        fun close() {
            group.mapTo(out) { DayBlock(it.e, it.from, it.to, it.column, ends.size) }
            group.clear()
            ends.clear()
        }
        for (i in items) {
            if (ends.isNotEmpty() && ends.all { it <= i.from }) close()
            val free = ends.indexOfFirst { it <= i.from }
            i.column = if (free >= 0) free else ends.size
            if (free >= 0) ends[free] = i.to else ends += i.to
            group += i
        }
        close()
        return out
    }
}
