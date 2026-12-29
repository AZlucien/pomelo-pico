package studio.pomelo.timer.domain.model

import java.time.LocalDate
import java.time.ZoneId

enum class Face(val title: String) { SUN("落日"), HONEY("黄葫芦"), PULSE("脉冲") }

data class Span(val from: Long, val until: Long)
data class Entry(val spans: List<Span>, val ended: Long, val done: Boolean)
data class DayEntry(val start: Long, val end: Long, val millis: Long, val done: Boolean, val continues: Boolean)
data class Day(val date: LocalDate, val entries: List<DayEntry>) {
    val duration = entries.sumOf { it.millis }
    val count = entries.count { it.done }
}

fun historyWeek(rows: List<Entry>, today: LocalDate, zone: ZoneId): List<Day> =
    (6 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        val a = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val b = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        Day(date, rows.mapNotNull { row ->
            val ms = row.spans.sumOf { (minOf(b, it.until) - maxOf(a, it.from)).coerceAtLeast(0) }
            val completed = row.done && row.ended in a until b
            if (ms == 0L && !completed) null else
                DayEntry(row.spans.first().from, row.ended, ms, completed, row.ended >= b)
        }.sortedByDescending { it.end })
    }
