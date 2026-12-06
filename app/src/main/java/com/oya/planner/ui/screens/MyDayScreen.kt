package com.oya.planner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.oya.planner.data.Day
import com.oya.planner.data.HistoryEntry
import com.oya.planner.data.OyaTask
import com.oya.planner.data.OyaViewModel
import com.oya.planner.data.amPm
import com.oya.planner.data.formatClock
import com.oya.planner.data.formatDate
import com.oya.planner.data.formatTime
import com.oya.planner.ui.components.BadgeTone
import com.oya.planner.ui.components.Hairline
import com.oya.planner.ui.components.OyaChip
import com.oya.planner.ui.components.OyaTab
import com.oya.planner.ui.components.OyaTabBar
import com.oya.planner.ui.components.RouteRow
import com.oya.planner.ui.components.ScreenFrame
import com.oya.planner.ui.components.SectionLabel
import com.oya.planner.ui.components.SegmentedProgress
import com.oya.planner.ui.components.StatusBadge
import com.oya.planner.ui.components.TaskCheck
import com.oya.planner.ui.components.TextLink
import com.oya.planner.ui.components.floatShadow
import com.oya.planner.ui.theme.Hairline as HairlineColor
import com.oya.planner.ui.theme.Ink
import com.oya.planner.ui.theme.NextYellow
import com.oya.planner.ui.theme.OyaGreen
import com.oya.planner.ui.theme.OyaType
import com.oya.planner.ui.theme.Secondary
import com.oya.planner.ui.theme.Surface
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun MyDayScreen(
    vm: OyaViewModel,
    onAdd: () -> Unit,
    onOpenTask: (Long) -> Unit,
    onTab: (OyaTab) -> Unit,
) {
    var showDone by remember { mutableStateOf(false) }
    val filter = vm.myDayFilter
    val dayTasks = vm.tasks.filter { it.day == filter }
    val open = dayTasks.filter { !it.done }
        .sortedWith(compareBy<OyaTask> { it.timeMin == null }.thenBy { it.timeMin ?: 0 })
    val done = dayTasks.filter { it.done }
    val carry = if (filter == Day.Today) vm.tasks.filter { it.day == Day.Yesterday && !it.done } else emptyList()
    // "Next up" is the first open task with a time, today only.
    val next = if (filter == Day.Today) open.firstOrNull { it.timeMin != null } else null
    val rest = open.filter { it.id != next?.id }
    val today = LocalDate.now()

    ScreenFrame {
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(top = 16.dp, bottom = 104.dp),
            ) {
                item(key = "top") {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val date = if (filter == Day.Tomorrow) today.plusDays(1) else today
                        Text(
                            if (filter == Day.ThisWeek) "THIS WEEK" else formatDate(date, "EEE · d MMM").uppercase(),
                            style = OyaType.label.copy(fontFamily = OyaType.numeralS.fontFamily, letterSpacing = OyaType.label.letterSpacing),
                            modifier = Modifier.weight(1f),
                        )
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(Day.Today to "Today", Day.Tomorrow to "Tomorrow", Day.ThisWeek to "Week").forEach { (d, label) ->
                                OyaChip(label, selected = filter == d, onClick = { vm.myDayFilter = d })
                            }
                        }
                    }
                }

                item(key = "header") {
                    Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 18.dp)) {
                        Text(headline(vm.userName, filter, dayTasks.size), style = OyaType.h1)
                        if (dayTasks.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SegmentedProgress(done.size, dayTasks.size)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    if (filter == Day.Today) "${done.size} of ${dayTasks.size} done" else "${dayTasks.size} ${if (dayTasks.size == 1) "task" else "tasks"}",
                                    style = OyaType.metaStrong,
                                )
                            }
                        }
                    }
                }

                if (next != null) {
                    item(key = "next_${next.id}") {
                        NextUpCard(
                            task = next,
                            onDone = { vm.toggleDone(next.id) },
                            onSnooze = { onOpenTask(next.id) },
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp),
                        )
                    }
                }

                items(carry, key = { "carry_${it.id}" }) { task ->
                    CarryOverRow(task, onToday = { vm.moveToToday(task.id) })
                }

                if (rest.isNotEmpty()) {
                    item(key = "later_label") {
                        SectionLabel(
                            when (filter) {
                                Day.Today -> if (next != null) "Later today" else "Today"
                                Day.Tomorrow -> "Tomorrow"
                                else -> "This week"
                            },
                            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 14.dp),
                        )
                    }
                    items(rest, key = { it.id }) { task ->
                        RouteRow(
                            timeMin = task.timeMin,
                            done = false,
                            showLine = task.id != rest.last().id,
                            onStopClick = { vm.toggleDone(task.id) },
                            modifier = Modifier
                                .clickable { onOpenTask(task.id) }
                                .padding(horizontal = 24.dp),
                            trailing = { task.badge?.let { StatusBadge(it, BadgeTone.Attention) } },
                        ) {
                            Text(task.title, style = OyaType.bodyStrong)
                            Text(routeMeta(task), style = OyaType.meta)
                        }
                    }
                }

                if (open.isEmpty()) {
                    item(key = "empty") {
                        Column(Modifier.padding(horizontal = 24.dp, vertical = 32.dp)) {
                            Text(
                                if (dayTasks.isEmpty()) "Your day is clear" else "All done for today. Nice one.",
                                style = OyaType.h3,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                if (dayTasks.isEmpty()) "Add a task, or ask me to plan your day." else "Anything else? Add it below.",
                                style = OyaType.meta,
                            )
                        }
                    }
                }

                if (done.isNotEmpty()) {
                    item(key = "show_done") {
                        TextLink(
                            if (showDone) "Hide done" else "Show ${done.size} done",
                            onClick = { showDone = !showDone },
                            style = OyaType.metaStrong.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(start = 22.dp, top = 8.dp),
                        )
                    }
                    if (showDone) {
                        items(done, key = { "done_${it.id}" }) { task ->
                            RouteRow(
                                timeMin = task.timeMin,
                                done = true,
                                showLine = false,
                                onStopClick = { vm.toggleDone(task.id) },
                                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp),
                            ) {
                                Text(
                                    task.title,
                                    style = OyaType.bodyStrong.copy(textDecoration = TextDecoration.LineThrough),
                                    color = Secondary,
                                )
                                Text(task.category.label, style = OyaType.meta)
                            }
                        }
                    }
                }
            }

            AddBar(
                onAdd = onAdd,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            )
        }
        OyaTabBar(selected = OyaTab.MyDay, onSelect = onTab)
    }
}

private fun headline(name: String, filter: Day, total: Int): String {
    val who = if (name.isBlank()) "Oya." else "Oya, ${name.trim()}."
    return when (filter) {
        Day.Today -> if (total == 0) "$who Your day is clear." else who
        Day.Tomorrow -> if (total == 0) "Tomorrow is free so far." else "Tomorrow, lined up."
        else -> if (total == 0) "Nothing else this week yet." else "The rest of your week."
    }
}

private fun routeMeta(task: OyaTask): String {
    val parts = mutableListOf<String>()
    if (task.dateLabel != null && task.day != Day.Today) parts += task.dateLabel
    if (task.dueBy && task.timeMin != null) parts += "Due by ${formatTime(task.timeMin)}"
    parts += task.category.label
    return parts.joinToString(" · ")
}

private fun untilLabel(timeMin: Int): String {
    val now = LocalTime.now().let { it.hour * 60 + it.minute }
    val diff = timeMin - now
    return when {
        diff <= 0 -> "Now"
        diff < 60 -> "in $diff min"
        diff % 60 == 0 -> "in ${diff / 60} hr"
        else -> "in ${diff / 60} hr ${diff % 60} min"
    }
}

/** Signature: the one yellow thing on the screen. What's coming next, in a big time. */
@Composable
private fun NextUpCard(task: OyaTask, onDone: () -> Unit, onSnooze: () -> Unit, modifier: Modifier = Modifier) {
    val t = task.timeMin ?: return
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NextYellow)
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("NEXT UP", style = OyaType.label.copy(fontWeight = FontWeight.ExtraBold), color = Ink, modifier = Modifier.weight(1f))
            StatusBadge(untilLabel(t), BadgeTone.Next)
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(formatClock(t), style = OyaType.numeralXL)
            Spacer(Modifier.width(6.dp))
            Text(amPm(t), style = OyaType.numeralS.copy(fontSize = OyaType.h3.fontSize), modifier = Modifier.padding(bottom = 8.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(task.title, style = OyaType.h3.copy(fontFamily = OyaType.body.fontFamily))
        Text(
            task.category.label + (task.badge?.let { " · ${it.replaceFirstChar { c -> c.lowercase() }}" } ?: ""),
            style = OyaType.meta,
            color = Color(0xFF3B3A1E),
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier
                    .clip(CircleShape)
                    .background(Ink)
                    .clickable(onClick = onDone)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Check, contentDescription = null, tint = NextYellow, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Done", style = OyaType.bodyStrong.copy(fontWeight = FontWeight.Bold), color = NextYellow)
            }
            Box(
                Modifier
                    .clip(CircleShape)
                    .border(1.5.dp, Ink, CircleShape)
                    .clickable(onClick = onSnooze)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Text("Snooze", style = OyaType.bodyStrong, color = Ink)
            }
        }
    }
}

@Composable
private fun CarryOverRow(task: OyaTask, onToday: () -> Unit) {
    Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.History, contentDescription = null, tint = Secondary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("From yesterday", style = OyaType.meta)
                Text(task.title, style = OyaType.metaStrong)
            }
            TextLink("Move to today", onClick = onToday, style = OyaType.metaStrong.copy(fontWeight = FontWeight.Bold))
        }
        Hairline()
    }
}

/** Floats above the tab bar: the one place to add anything. */
@Composable
private fun AddBar(onAdd: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .floatShadow(CircleShape)
            .clip(CircleShape)
            .background(Surface)
            .clickable(onClick = onAdd)
            .padding(start = 20.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Add, contentDescription = null, tint = Ink, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text("What do you need to do?", style = OyaType.bodyStrong, color = Ink, modifier = Modifier.weight(1f))
        Box(
            Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(OyaGreen)
                .clickable(onClick = onAdd),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.Mic, contentDescription = "Speak a task", tint = Color.White, modifier = Modifier.size(22.dp))
        }
    }
}

/** Plain task row (History). */
@Composable
fun TaskRow(task: OyaTask, onToggle: () -> Unit, onOpen: () -> Unit) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TaskCheck(done = task.done, onClick = onToggle, dashed = task.timeMin == null)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    task.title,
                    style = OyaType.bodyStrong.copy(textDecoration = if (task.done) TextDecoration.LineThrough else null),
                    color = if (task.done) Secondary else Ink,
                )
                Text(task.meta, style = OyaType.meta)
            }
            if (task.badge != null && !task.done) {
                Spacer(Modifier.width(8.dp))
                StatusBadge(task.badge, BadgeTone.Attention)
            }
        }
        Hairline()
    }
}

// ------------------------------------------------------------------
// History tab
// ------------------------------------------------------------------
@Composable
fun HistoryScreen(vm: OyaViewModel, onTab: (OyaTab) -> Unit) {
    val doneToday = vm.tasks.filter { it.day == Day.Today && it.done }
    val moved = vm.history.filter { it.kind != HistoryEntry.Kind.Done }
    val total = vm.tasks.count { it.day == Day.Today }

    ScreenFrame {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
        ) {
            item {
                SectionLabel("History")
                Spacer(Modifier.height(14.dp))
                // The count is the headline: big numeral, then what it means.
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(doneToday.size.toString(), style = OyaType.numeralXL)
                    Spacer(Modifier.width(10.dp))
                    Text("of $total done today", style = OyaType.h3, modifier = Modifier.padding(bottom = 10.dp))
                }
                if (total > 0) {
                    Spacer(Modifier.height(12.dp))
                    SegmentedProgress(doneToday.size, total)
                }
                Spacer(Modifier.height(24.dp))
                Row(Modifier.fillMaxWidth()) {
                    StatTile("Moved", moved.count { it.kind == HistoryEntry.Kind.Moved }.toString(), Modifier.weight(1f))
                    StatTile("Skipped", moved.count { it.kind == HistoryEntry.Kind.Skipped }.toString(), Modifier.weight(1f))
                }
            }
            item { SectionLabel("Done today", modifier = Modifier.padding(top = 32.dp, bottom = 4.dp)) }
            if (doneToday.isEmpty()) {
                item { Text("Nothing done yet today.", style = OyaType.meta, modifier = Modifier.padding(vertical = 12.dp)) }
            }
            items(doneToday, key = { it.id }) { task ->
                TaskRow(task, onToggle = { vm.toggleDone(task.id) }, onOpen = {})
            }
            if (moved.isNotEmpty()) {
                item { SectionLabel("Moved or skipped", modifier = Modifier.padding(top = 32.dp, bottom = 4.dp)) }
                items(moved) { entry ->
                    Column {
                        Column(Modifier.padding(vertical = 14.dp)) {
                            Text(entry.title, style = OyaType.bodyStrong)
                            Text(entry.detail, style = OyaType.meta)
                        }
                        Hairline()
                    }
                }
            }
        }
        OyaTabBar(selected = OyaTab.History, onSelect = onTab)
    }
}

/** A count on a rule, not in a box. */
@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier.padding(end = 12.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(HairlineColor),
        )
        Spacer(Modifier.height(10.dp))
        Text(value, style = OyaType.numeralM)
        Text(label, style = OyaType.meta)
    }
}
