package com.oya.planner.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.util.Locale

/**
 * Result of reading one plain-language task. In the real app this comes from the AI service;
 * here a few regexes stand in for it so the front end has something to show.
 */
data class ParsedTask(
    val title: String,
    val day: Day,
    val date: LocalDate,
    val timeMin: Int?,
    val dueBy: Boolean,
    val category: Category,
    val needsTime: Boolean,
) {
    /** "Tomorrow, Wed 9 Dec" / "Saturday, 12 Dec" / "Today" */
    val dayLabel: String
        get() = when (day) {
            Day.Today -> "Today"
            Day.Yesterday -> "Yesterday"
            Day.Tomorrow -> "Tomorrow, " + formatDate(date, "EEE d MMM")
            Day.ThisWeek -> formatDate(date, "EEEE, d MMM")
        }

    val whenLabel: String
        get() {
            val time = when {
                timeMin == null -> "anytime"
                dueBy -> "due by ${formatTime(timeMin)}"
                else -> formatTime(timeMin)
            }
            return "$dayLabel · $time"
        }

    val reminderSummary: String
        get() = when {
            timeMin == null -> "1 reminder: in your morning plan"
            dueBy && day != Day.Today ->
                "2 reminders: the evening before at ${formatTime(timeMin)}, and ${formatTime(timeMin - 60)} on the day"
            else ->
                "3 reminders: heads-up at ${formatTime(timeMin - 60)}, time to go at ${formatTime(timeMin - 30)}, last call at ${formatTime(timeMin - 10)}"
        }

    /** "When should you go to the bank?" */
    val question: String
        get() = "When should you " + title.replaceFirstChar { it.lowercase(Locale.UK) } + "?"
}

object MockParser {

    private val weekdays = listOf("monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday")
    private val numberWords = mapOf(
        "one" to "1", "two" to "2", "three" to "3", "four" to "4", "five" to "5",
        "six" to "6", "seven" to "7", "eight" to "8", "nine" to "9", "ten" to "10",
    )
    private val dayRegex = Regex(
        "\\b(on\\s+)?(today|tonight|tomorrow|this week|next week|" + weekdays.joinToString("|") + ")\\b",
        RegexOption.IGNORE_CASE,
    )
    private val timeRegex = Regex(
        "\\b(by|before|at)?\\s*(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)\\b",
        RegexOption.IGNORE_CASE,
    )
    private val amountRegex = Regex("\\b(\\d+)k\\b", RegexOption.IGNORE_CASE)
    private val leadRegex = Regex("^(i\\s+(need|have|want)\\s+to|i\\s+must|remind me to|please)\\s+", RegexOption.IGNORE_CASE)

    fun parse(input: String, today: LocalDate = LocalDate.now()): ParsedTask {
        var text = input.trim()
        val lower = text.lowercase(Locale.ROOT)

        // Day
        var day = Day.Today
        var date = today
        dayRegex.find(lower)?.let { m ->
            when (val word = m.groupValues[2]) {
                "today", "tonight" -> Unit
                "tomorrow" -> { day = Day.Tomorrow; date = today.plusDays(1) }
                "this week" -> { day = Day.ThisWeek; date = today.plusDays(2) }
                "next week" -> { day = Day.ThisWeek; date = today.plusWeeks(1) }
                else -> {
                    val dow = DayOfWeek.valueOf(word.uppercase(Locale.ROOT))
                    date = today.with(TemporalAdjusters.next(dow))
                    day = if (date == today.plusDays(1)) Day.Tomorrow else Day.ThisWeek
                }
            }
        }

        // Time
        var timeMin: Int? = null
        var dueBy = false
        timeRegex.find(text)?.let { m ->
            val h = m.groupValues[2].toInt().coerceIn(1, 12)
            val min = m.groupValues[3].ifEmpty { "0" }.toInt().coerceIn(0, 59)
            val pm = m.groupValues[4].equals("pm", ignoreCase = true)
            timeMin = (h % 12 + if (pm) 12 else 0) * 60 + min
            val lead = m.groupValues[1].lowercase(Locale.ROOT)
            dueBy = lead == "by" || lead == "before"
            text = text.removeRange(m.range)
        }
        if (lower.contains("tonight") && timeMin == null) timeMin = 20 * 60

        // Title
        text = dayRegex.replace(text, " ")
        text = leadRegex.replace(text.trim(), "")
        text = amountRegex.replace(text) { m ->
            "₦" + String.format(Locale.US, "%,d", m.groupValues[1].toLong() * 1000)
        }
        numberWords.forEach { (word, digit) ->
            text = text.replace(Regex("\\b$word\\b", RegexOption.IGNORE_CASE), digit)
        }
        text = text.replace(Regex("\\bmy\\s+(cv|resume)\\b", RegexOption.IGNORE_CASE)) { it.groupValues[1].uppercase(Locale.ROOT) }
        val title = text.replace(Regex("\\s+"), " ").trim().trim(',', '.', ';').trim()
            .replaceFirstChar { it.uppercase(Locale.UK) }
            .ifEmpty { "New task" }

        val t = title.lowercase(Locale.ROOT)
        val category = when {
            listOf("transfer", "pay ", "bill", "₦", "money", "rent", "data").any { t.contains(it) } -> Category.Money
            listOf("call", "mum", "dad", "sister", "brother", "family", "aunty", "uncle").any { t.contains(it) } -> Category.Family
            listOf("cv", "work", "meeting", "email", "proposal", "report", "client").any { t.contains(it) } -> Category.Work
            listOf("gym", "doctor", "exercise", "hospital", "run", "drugs").any { t.contains(it) } -> Category.Health
            listOf("buy", "bank", "atm", "market", "foodstuff", "groceries", "shop", "pick up").any { t.contains(it) } -> Category.Errands
            else -> Category.Personal
        }
        val needsTime = timeMin == null && Regex("\\b(go to|visit|meet|see)\\b").containsMatchIn(t)

        return ParsedTask(title, day, date, timeMin, dueBy, category, needsTime)
    }

    /** Split "go to the bank tomorrow, send my CV and buy foodstuff on Saturday" into several tasks. */
    fun parseMany(input: String, today: LocalDate = LocalDate.now()): List<ParsedTask> {
        val cleaned = leadRegex.replace(input.trim(), "")
        return cleaned.split(Regex(",|;|\\band\\b|\\balso\\b|\\.\\s", RegexOption.IGNORE_CASE))
            .map { it.trim() }
            .filter { it.length > 2 }
            .map { parse(it, today) }
    }
}
