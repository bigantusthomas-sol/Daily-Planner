package com.oya.planner.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import java.time.LocalDate
import kotlin.math.abs

/**
 * Front-end only: all state lives in memory and resets when the app process dies.
 * Room, AlarmManager, WorkManager and the AI service replace the fake parts later.
 */
class OyaViewModel : ViewModel() {

    private var nextId = 1000L
    private fun newId() = nextId++

    // ---------- Onboarding / settings ----------
    var userName by mutableStateOf("Tolu")
    var wakeMin by mutableIntStateOf(6 * 60 + 30)
    var bedMin by mutableIntStateOf(23 * 60)
    var morningOn by mutableStateOf(true)
    var morningMin by mutableIntStateOf(7 * 60)
    var middayOn by mutableStateOf(false)
    var middayMin by mutableIntStateOf(13 * 60)
    var eveningOn by mutableStateOf(true)
    var eveningMin by mutableIntStateOf(20 * 60 + 30)
    var notificationsAllowed by mutableStateOf(false)

    val planningWindowLabel: String
        get() {
            var span = bedMin - wakeMin
            if (span <= 0) span += 24 * 60
            val hours = span / 60
            val rest = span % 60
            return when {
                rest == 0 -> "$hours hours"
                rest == 30 -> "$hours½ hours"
                else -> "$hours hr $rest min"
            }
        }

    // ---------- Tasks ----------
    val tasks = mutableStateListOf(
        OyaTask(1, "Morning devotion", Category.Personal, timeMin = 6 * 60 + 45, done = true),
        OyaTask(2, "Reply Ada's email", Category.Work, timeMin = 8 * 60 + 30, done = true),
        OyaTask(3, "Buy data bundle", Category.Money, timeMin = 9 * 60, done = true),
        OyaTask(4, "Submit timesheet", Category.Work, timeMin = 9 * 60 + 30, done = true),
        OyaTask(5, "Doctor's appointment", Category.Health, timeMin = 10 * 60),
        OyaTask(6, "Pay electricity bill", Category.Money, timeMin = 13 * 60, badge = "Due 5:00 PM"),
        OyaTask(7, "Call mum", Category.Family, timeMin = 19 * 60),
        OyaTask(8, "Buy foodstuff", Category.Errands),
        OyaTask(9, "Send CV to 3 companies", Category.Work, day = Day.Yesterday),
        OyaTask(10, "Team meeting", Category.Work, day = Day.Tomorrow, timeMin = 10 * 60),
    )

    var myDayFilter by mutableStateOf(Day.Today)

    val history = mutableStateListOf<HistoryEntry>()

    fun task(id: Long): OyaTask? = tasks.firstOrNull { it.id == id }

    private fun update(id: Long, change: (OyaTask) -> OyaTask) {
        val i = tasks.indexOfFirst { it.id == id }
        if (i >= 0) tasks[i] = change(tasks[i])
    }

    fun toggleDone(id: Long) {
        val t = task(id) ?: return
        update(id) { it.copy(done = !it.done) }
        if (!t.done) history.add(0, HistoryEntry(t.title, "Done · ${t.category.label}", HistoryEntry.Kind.Done))
        else history.removeAll { it.title == t.title && it.kind == HistoryEntry.Kind.Done }
    }

    fun markDone(id: Long) {
        val t = task(id) ?: return
        if (!t.done) toggleDone(id)
    }

    fun skip(id: Long) {
        val t = task(id) ?: return
        tasks.removeAll { it.id == id }
        history.add(0, HistoryEntry(t.title, "Skipped", HistoryEntry.Kind.Skipped))
    }

    fun moveToToday(id: Long) = update(id) { it.copy(day = Day.Today, dateLabel = null) }

    fun dismiss(id: Long) {
        tasks.removeAll { it.id == id }
    }

    fun moveTo(id: Long, day: Day, timeMin: Int?) {
        val t = task(id) ?: return
        val label = when (day) {
            Day.Tomorrow -> "Tomorrow"
            else -> null
        }
        update(id) { it.copy(day = day, timeMin = timeMin, done = false, dateLabel = label) }
        val whenText = (label ?: day.label) + (timeMin?.let { ", " + formatTime(it) } ?: "")
        history.add(0, HistoryEntry(t.title, "Moved to $whenText", HistoryEntry.Kind.Moved))
    }

    fun setTime(id: Long, timeMin: Int) = update(id) { it.copy(timeMin = timeMin) }

    fun addParsed(p: ParsedTask, timeOverride: Int? = p.timeMin) {
        val label = when (p.day) {
            Day.Tomorrow -> "Tomorrow"
            Day.ThisWeek -> formatDate(p.date, "EEE d MMM")
            else -> null
        }
        tasks.add(
            OyaTask(
                id = newId(),
                title = p.title,
                category = p.category,
                day = p.day,
                timeMin = timeOverride,
                dueBy = p.dueBy && timeOverride == p.timeMin,
                dateLabel = label,
            )
        )
    }

    /** Free slot tomorrow near [base], at least 90 min away from anything already there. */
    fun firstFreeSlotTomorrow(base: Int): Int {
        val busy = tasks.filter { it.day == Day.Tomorrow && it.timeMin != null }.mapNotNull { it.timeMin }
        var c = base
        while (c < bedMin && busy.any { abs(it - c) < 90 }) c += 30
        return c
    }

    fun clashTomorrow(time: Int): OyaTask? =
        tasks.firstOrNull { it.day == Day.Tomorrow && it.timeMin != null && abs(it.timeMin - time) < 60 }

    // ---------- Assistant (several tasks at once) ----------
    var lastUserMessage by mutableStateOf<String?>(
        "I need to go to the bank tomorrow, send my CV to three companies and buy foodstuff on Saturday."
    )
    val drafts = mutableStateListOf<Draft>().apply {
        lastUserMessage?.let { msg -> MockParser.parseMany(msg).forEach { add(Draft(newId(), it)) } }
    }

    fun sendToAssistant(text: String) {
        if (text.isBlank()) return
        lastUserMessage = text.trim()
        drafts.clear()
        MockParser.parseMany(text).forEach { drafts.add(Draft(newId(), it)) }
    }

    fun answerTime(draftId: Long, choice: String) {
        val i = drafts.indexOfFirst { it.id == draftId }
        if (i >= 0) drafts[i] = drafts[i].copy(timeChoice = choice)
    }

    fun removeDraft(draftId: Long) {
        drafts.removeAll { it.id == draftId }
    }

    fun saveDrafts(): Int {
        val n = drafts.size
        drafts.forEach { d ->
            val time = when (d.timeChoice) {
                "Morning" -> 9 * 60
                "Lunch break" -> 12 * 60 + 30
                "After work" -> 17 * 60 + 30
                else -> d.parsed.timeMin
            }
            addParsed(d.parsed, time)
        }
        drafts.clear()
        lastUserMessage = null
        return n
    }

    // ---------- Planner ----------
    private fun seedPlan() = listOf(
        PlanItem(newId(), "Work", 8 * 60, fixedStart = 9 * 60),
        PlanItem(newId(), "Call mum", 30, fixedStart = 19 * 60),
        PlanItem(newId(), "Exercise", 45),
        PlanItem(newId(), "Visit ATM", 30),
        PlanItem(newId(), "Buy groceries", 45),
    )

    val planQuote = "Work 9 to 5, call mum at 7. I want to exercise, visit the ATM and buy groceries."
    val planItems = mutableStateListOf<PlanItem>().apply { addAll(seedPlan()) }
    var breathingMin by mutableIntStateOf(15)
    var clashDismissed by mutableStateOf(false)

    fun resetPlan() {
        planItems.clear()
        planItems.addAll(seedPlan())
        breathingMin = 15
        clashDismissed = false
    }

    fun cycleDuration(id: Long) {
        val steps = listOf(15, 30, 45, 60, 90, 120)
        val i = planItems.indexOfFirst { it.id == id }
        if (i < 0) return
        val cur = planItems[i].minutes
        val next = steps.firstOrNull { it > cur } ?: steps.first()
        planItems[i] = planItems[i].copy(minutes = next)
    }

    fun addPlanItem(title: String) {
        if (title.isNotBlank()) planItems.add(PlanItem(newId(), title.trim().replaceFirstChar { it.uppercase() }, 30))
    }

    fun removePlanItem(id: Long) {
        planItems.removeAll { it.id == id }
    }

    private val workItem: PlanItem? get() = planItems.firstOrNull { it.fixed && it.title.startsWith("Work") }

    fun suggestPlan(): List<PlanSlot> {
        val buf = breathingMin
        val occupied = mutableListOf<PlanSlot>()
        planItems.forEach { item ->
            item.fixedStart?.let { s -> occupied += PlanSlot(s, s + item.minutes, item.title, true) }
        }
        workItem?.fixedStart?.let { s -> occupied += PlanSlot(s - 60, s, "Get ready and commute", true) }

        val dayStart = wakeMin + 30
        val dayEnd = if (bedMin > wakeMin) bedMin else bedMin + 24 * 60
        planItems.filter { !it.fixed }.forEach { item ->
            val candidates = (listOf(dayStart) + occupied.map { it.end + buf }).filter { it >= dayStart }.sorted()
            val start = candidates.firstOrNull { c ->
                val e = c + item.minutes
                e <= dayEnd && occupied.all { o -> e + buf <= o.start || c >= o.end + buf }
            }
            if (start != null) occupied += PlanSlot(start, start + item.minutes, item.title, false)
        }
        return occupied.sortedBy { it.start }
    }

    /** A task already on today's list that lands inside work hours. */
    fun workClash(): OyaTask? {
        if (clashDismissed) return null
        val w = workItem ?: return null
        val s = w.fixedStart ?: return null
        return tasks.firstOrNull {
            it.day == Day.Today && !it.done && it.timeMin != null && it.timeMin >= s && it.timeMin < s + w.minutes &&
                it.title != w.title
        }
    }

    fun applyPlan(slots: List<PlanSlot>) {
        slots.filter { !it.fixed }.forEach { slot ->
            val existing = tasks.firstOrNull { it.day == Day.Today && it.title.equals(slot.title, ignoreCase = true) }
            if (existing != null) setTime(existing.id, slot.start)
            else tasks.add(OyaTask(newId(), slot.title, guessCategory(slot.title), timeMin = slot.start))
        }
        myDayFilter = Day.Today
    }

    private fun guessCategory(title: String): Category =
        MockParser.parse(title, LocalDate.now()).category
}
