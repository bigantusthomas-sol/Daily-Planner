package com.oya.planner.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class Category(val label: String) {
    Work("Work"), Money("Money"), Family("Family"), Errands("Errands"), Health("Health"), Personal("Personal")
}

enum class DayPart(val label: String) {
    Morning("Morning"), Afternoon("Afternoon"), Evening("Evening"), Anytime("Anytime today")
}

enum class Day(val label: String) {
    Yesterday("Yesterday"), Today("Today"), Tomorrow("Tomorrow"), ThisWeek("This week")
}

data class OyaTask(
    val id: Long,
    val title: String,
    val category: Category,
    val day: Day = Day.Today,
    val timeMin: Int? = null,
    val dueBy: Boolean = false,
    val done: Boolean = false,
    val badge: String? = null,
    val dateLabel: String? = null,
) {
    val part: DayPart
        get() {
            val t = timeMin ?: return DayPart.Anytime
            return when {
                t < 12 * 60 -> DayPart.Morning
                t < 17 * 60 -> DayPart.Afternoon
                else -> DayPart.Evening
            }
        }

    val whenLabel: String
        get() {
            val t = timeMin
            val base = when {
                t == null -> if (day == Day.Today) "Anytime today" else "Anytime"
                dueBy -> "Due by ${formatTime(t)}"
                else -> formatTime(t)
            }
            return if (dateLabel != null && day != Day.Today) "$dateLabel · $base" else base
        }

    val meta: String get() = "$whenLabel · ${category.label}"
}

data class PlanItem(
    val id: Long,
    val title: String,
    val minutes: Int,
    val fixedStart: Int? = null,
) {
    val fixed: Boolean get() = fixedStart != null
}

data class PlanSlot(val start: Int, val end: Int, val title: String, val fixed: Boolean)

data class HistoryEntry(val title: String, val detail: String, val kind: Kind) {
    enum class Kind { Done, Moved, Skipped }
}

/** One thing the assistant pulled out of a message, before it's saved. */
data class Draft(
    val id: Long,
    val parsed: ParsedTask,
    val timeChoice: String? = null,
)

// ---- formatting helpers ----

fun formatTime(minutes: Int): String {
    val m = ((minutes % (24 * 60)) + 24 * 60) % (24 * 60)
    val h24 = m / 60
    val min = m % 60
    val h12 = if (h24 % 12 == 0) 12 else h24 % 12
    val ampm = if (h24 < 12) "AM" else "PM"
    return "%d:%02d %s".format(Locale.US, h12, min, ampm)
}

/** "9:30" without AM/PM. */
fun formatClock(minutes: Int): String {
    val m = ((minutes % (24 * 60)) + 24 * 60) % (24 * 60)
    val h12 = if ((m / 60) % 12 == 0) 12 else (m / 60) % 12
    return "%d:%02d".format(Locale.US, h12, m % 60)
}

fun amPm(minutes: Int): String {
    val m = ((minutes % (24 * 60)) + 24 * 60) % (24 * 60)
    return if (m / 60 < 12) "AM" else "PM"
}

fun formatDuration(minutes: Int): String = when {
    minutes < 60 -> "$minutes min"
    minutes % 60 == 0 -> "${minutes / 60} hr"
    else -> "${minutes / 60} hr ${minutes % 60} min"
}

fun formatDate(date: LocalDate, pattern: String): String =
    date.format(DateTimeFormatter.ofPattern(pattern, Locale.UK))
