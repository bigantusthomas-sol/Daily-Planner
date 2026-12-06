package com.oya.planner.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oya.planner.data.Category
import com.oya.planner.data.Day
import com.oya.planner.data.OyaTask
import com.oya.planner.data.OyaViewModel
import com.oya.planner.data.formatClock
import com.oya.planner.data.formatDate
import com.oya.planner.data.formatTime
import com.oya.planner.ui.components.ButtonTone
import com.oya.planner.ui.components.CircleIconButton
import com.oya.planner.ui.components.Hairline
import com.oya.planner.ui.components.OyaButton
import com.oya.planner.ui.components.ScreenFrame
import com.oya.planner.ui.components.SectionLabel
import com.oya.planner.ui.components.TimePickDialog
import com.oya.planner.ui.theme.Attention
import com.oya.planner.ui.theme.Fill
import com.oya.planner.ui.theme.GreenTint
import com.oya.planner.ui.theme.HairlineStrong
import com.oya.planner.ui.theme.Ink
import com.oya.planner.ui.theme.LockBg
import com.oya.planner.ui.theme.OyaFont
import com.oya.planner.ui.theme.OyaGreen
import com.oya.planner.ui.theme.OyaType
import com.oya.planner.ui.theme.Secondary
import com.oya.planner.ui.theme.Paper
import com.oya.planner.ui.theme.NextYellow
import com.oya.planner.ui.theme.Clash
import com.oya.planner.ui.theme.Surface
import java.time.LocalDate
import java.time.LocalTime

private fun nowMinutes(): Int = LocalTime.now().let { it.hour * 60 + it.minute }

/** "Time to go" stage title. "Oya" is reserved for this moment and the My Day greeting. */
private fun headline(task: OyaTask): String = when (task.category) {
    Category.Errands, Category.Health -> "Oya, time to head out"
    else -> "Oya, time to start"
}

// ------------------------------------------------------------------
// Reminder on the lock screen (preview of what the notification looks like)
// ------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderPreviewScreen(
    vm: OyaViewModel,
    taskId: Long,
    onClose: () -> Unit,
    onReschedule: () -> Unit,
) {
    val task = vm.task(taskId)
    if (task == null) {
        LaunchedEffect(Unit) { onClose() }
        return
    }
    val context = LocalContext.current
    var showSnooze by remember { mutableStateOf(false) }
    var picking by remember { mutableStateOf(false) }
    val taskTime = task.timeMin
    val lockMin = if (taskTime != null) taskTime - 30 else nowMinutes()
    val body = if (taskTime != null) {
        "${task.title} at ${formatTime(taskTime)}. You have 30 minutes."
    } else {
        "${task.title} is still on your list today."
    }

    ScreenFrame(background = LockBg) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Reminder preview", style = OyaType.meta, color = Color.White.copy(alpha = 0.6f), modifier = Modifier.weight(1f))
            CircleIconButton(
                Icons.Outlined.Close,
                "Close preview",
                onClick = onClose,
                outlined = false,
                background = Color.White.copy(alpha = 0.12f),
                tint = Color.White,
            )
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(24.dp))
            Text(
                formatClock(lockMin),
                style = OyaType.display.copy(fontSize = 72.sp, lineHeight = 80.sp, fontWeight = FontWeight.Light, fontFamily = androidx.compose.ui.text.font.FontFamily.Default),
                color = Color.White,
            )
            Text(formatDate(LocalDate.now(), "EEEE, d MMMM"), style = OyaType.body, color = Color.White.copy(alpha = 0.8f))
            Spacer(Modifier.height(40.dp))

            // Main notification
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Paper)
                    .padding(16.dp),
            ) {
                NotificationHeader("now")
                Spacer(Modifier.height(10.dp))
                if (taskTime != null) {
                    // The yellow chip: the time it's all about.
                    Text(
                        formatTime(taskTime),
                        style = OyaType.numeralS,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NextYellow)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Text(headline(task), style = OyaType.h3)
                Text(body, style = OyaType.meta.copy(color = Ink))
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OyaButton("Done", compact = true, modifier = Modifier.weight(1f), onClick = {
                        vm.markDone(task.id)
                        Toast.makeText(context, "Nice one. Marked as done.", Toast.LENGTH_SHORT).show()
                        onClose()
                    })
                    OyaButton("Snooze", compact = true, tone = ButtonTone.Grey, modifier = Modifier.weight(1f), onClick = { showSnooze = true })
                    OyaButton("Reschedule", compact = true, tone = ButtonTone.Grey, modifier = Modifier.weight(1.3f), onClick = onReschedule)
                }
            }

            Spacer(Modifier.height(10.dp))
            if (taskTime != null) {
                OlderNotification(
                    title = "Coming up: ${task.title} at ${formatTime(taskTime)}. Start getting ready.",
                    time = formatTime(taskTime - 60),
                )
                Spacer(Modifier.height(8.dp))
            }
            OlderNotification(title = "Good morning. Your plan for today is ready.", time = formatTime(vm.morningMin))
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showSnooze) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSnooze = false },
            sheetState = sheetState,
            containerColor = Paper,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ) {
            SnoozeSheet(
                task = task,
                lockMin = lockMin,
                onSnooze = { minutes ->
                    Toast.makeText(context, "Okay. I'll remind you again at ${formatTime(lockMin + minutes)}.", Toast.LENGTH_SHORT).show()
                    showSnooze = false
                    onClose()
                },
                onPickTime = { picking = true },
                onMoveDay = {
                    showSnooze = false
                    onReschedule()
                },
                onSkip = {
                    vm.skip(task.id)
                    Toast.makeText(context, "Skipped. No wahala.", Toast.LENGTH_SHORT).show()
                    showSnooze = false
                    onClose()
                },
                onCancel = { showSnooze = false },
            )
        }
    }

    if (picking) {
        TimePickDialog(
            initialMinutes = lockMin + 15,
            title = "Remind me again at",
            onDismiss = { picking = false },
            onConfirm = { m ->
                picking = false
                showSnooze = false
                Toast.makeText(context, "Okay. I'll remind you again at ${formatTime(m)}.", Toast.LENGTH_SHORT).show()
                onClose()
            },
        )
    }
}

@Composable
private fun NotificationHeader(time: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(OyaGreen),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.NotificationsActive, null, tint = Color.White, modifier = Modifier.size(12.dp))
        }
        Spacer(Modifier.width(8.dp))
        Text("Oya", style = OyaType.metaStrong)
        Text(" · $time", style = OyaType.meta)
    }
}

@Composable
private fun OlderNotification(title: String, time: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Paper.copy(alpha = 0.72f))
            .padding(14.dp),
    ) {
        NotificationHeader(time)
        Spacer(Modifier.height(4.dp))
        Text(title, style = OyaType.meta.copy(color = Ink))
    }
}

@Composable
private fun SnoozeSheet(
    task: OyaTask,
    lockMin: Int,
    onSnooze: (Int) -> Unit,
    onPickTime: () -> Unit,
    onMoveDay: () -> Unit,
    onSkip: () -> Unit,
    onCancel: () -> Unit,
) {
    val taskTime = task.timeMin
    Column(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
    ) {
        Text("Not ready yet? No wahala", style = OyaType.h2)
        Text(
            task.title + (taskTime?.let { " · ${formatTime(it)}" } ?: ""),
            style = OyaType.meta,
        )
        Spacer(Modifier.height(20.dp))
        SectionLabel("Remind me again")
        SheetRow("In 5 minutes", formatTime(lockMin + 5)) { onSnooze(5) }
        Hairline()
        SheetRow("In 10 minutes", formatTime(lockMin + 10)) { onSnooze(10) }
        Hairline()
        SheetRow("Pick a time", null, onClick = onPickTime)
        Spacer(Modifier.height(20.dp))
        SectionLabel("Can't make it?")
        SheetRow("Move to another day", null, onClick = onMoveDay)
        Hairline()
        SheetRow("Skip it", null, danger = true, onClick = onSkip)
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Fill)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.Lock, null, tint = Secondary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                if (taskTime != null) "Snoozing only moves the reminder. Your task stays at ${formatTime(taskTime)}."
                else "Snoozing only moves the reminder. Your task stays on today's list.",
                style = OyaType.meta,
            )
        }
        Spacer(Modifier.height(16.dp))
        OyaButton("Cancel", tone = ButtonTone.Grey, modifier = Modifier.fillMaxWidth(), onClick = onCancel)
    }
}

@Composable
private fun SheetRow(label: String, trailing: String?, danger: Boolean = false, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = OyaType.bodyStrong, color = if (danger) Clash else Ink, modifier = Modifier.weight(1f))
        if (trailing != null) {
            Text(trailing, style = OyaType.numeralM.copy(fontSize = 21.sp))
        } else {
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Secondary)
        }
    }
}

// ------------------------------------------------------------------
// Follow-up: "How did it go?"
// ------------------------------------------------------------------
private enum class Outcome { Done, Missed }
private enum class MoveChoice { SameTime, FreeSlot, Pick, Skip }

@Composable
fun FollowupScreen(vm: OyaViewModel, taskId: Long, onBack: () -> Unit, onFinished: () -> Unit) {
    val task = vm.task(taskId)
    if (task == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val context = LocalContext.current
    var outcome by remember { mutableStateOf(Outcome.Missed) }
    val base = task.timeMin ?: (10 * 60)
    val clash = vm.clashTomorrow(base)
    val free = vm.firstFreeSlotTomorrow(base)

    var choice by remember { mutableStateOf(if (free != base) MoveChoice.FreeSlot else MoveChoice.SameTime) }
    var picked by remember { mutableStateOf<Int?>(null) }
    var picking by remember { mutableStateOf(false) }

    ScreenFrame {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleIconButton(Icons.AutoMirrored.Outlined.ArrowBack, "Back", onClick = onBack)
            Spacer(Modifier.width(12.dp))
            Text("Assistant", style = OyaType.h3)
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            Text(
                "Today · ${formatTime(base + 15)}",
                style = OyaType.meta,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Surface)
                    .border(1.dp, HairlineStrong, RoundedCornerShape(20.dp))
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AutoAwesome, null, tint = OyaGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("How did it go?", style = OyaType.h3)
                }
                Spacer(Modifier.height(4.dp))
                Text(task.title + " · " + task.whenLabel, style = OyaType.meta)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutcomeButton("Done", outcome == Outcome.Done, Modifier.weight(1f)) { outcome = Outcome.Done }
                    OutcomeButton("It didn't happen", outcome == Outcome.Missed, Modifier.weight(1f)) { outcome = Outcome.Missed }
                }
            }

            if (outcome == Outcome.Missed) {
                Spacer(Modifier.height(24.dp))
                Text("No wahala. Want me to move it?", style = OyaType.h2)
                Spacer(Modifier.height(8.dp))
                MoveOption(
                    title = "Tomorrow, same time",
                    trailing = formatTime(base),
                    sub = clash?.let { "Clashes with ${it.title}" },
                    subIsWarning = clash != null,
                    selected = choice == MoveChoice.SameTime,
                ) { choice = MoveChoice.SameTime }
                Hairline()
                if (free != base) {
                    MoveOption(
                        title = "Tomorrow, first free slot",
                        trailing = formatTime(free),
                        sub = "Suggested · you're free then",
                        subIsWarning = false,
                        selected = choice == MoveChoice.FreeSlot,
                    ) { choice = MoveChoice.FreeSlot }
                    Hairline()
                }
                MoveOption(
                    title = "Pick a time tomorrow",
                    trailing = picked?.let { formatTime(it) },
                    sub = null,
                    subIsWarning = false,
                    selected = choice == MoveChoice.Pick,
                ) {
                    choice = MoveChoice.Pick
                    picking = true
                }
                Hairline()
                MoveOption(
                    title = "Skip it",
                    trailing = null,
                    sub = "It stays in your History",
                    subIsWarning = false,
                    selected = choice == MoveChoice.Skip,
                ) { choice = MoveChoice.Skip }
            }
            Spacer(Modifier.height(24.dp))
        }

        // If there's no separate free slot, "FreeSlot" falls back to the same time.
        val target = when (choice) {
            MoveChoice.SameTime -> base
            MoveChoice.FreeSlot -> free
            MoveChoice.Pick -> picked
            MoveChoice.Skip -> null
        }
        val label = when {
            outcome == Outcome.Done -> "Mark as done"
            choice == MoveChoice.Skip -> "Skip it"
            target == null -> "Pick a time"
            else -> "Move to ${formatTime(target)} tomorrow"
        }
        Column(Modifier.fillMaxWidth().background(Paper)) {
            Hairline()
            OyaButton(
                label,
                tone = ButtonTone.Green,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                onClick = {
                    when {
                        outcome == Outcome.Done -> {
                            vm.markDone(task.id)
                            Toast.makeText(context, "Nice one. Marked as done.", Toast.LENGTH_SHORT).show()
                            onFinished()
                        }
                        choice == MoveChoice.Skip -> {
                            vm.skip(task.id)
                            onFinished()
                        }
                        target == null -> {
                            picking = true
                        }
                        else -> {
                            vm.moveTo(task.id, Day.Tomorrow, target)
                            Toast.makeText(context, "Moved to ${formatTime(target)} tomorrow", Toast.LENGTH_SHORT).show()
                            onFinished()
                        }
                    }
                },
            )
        }
    }

    if (picking) {
        TimePickDialog(
            initialMinutes = picked ?: base,
            title = "Tomorrow at",
            onDismiss = { picking = false },
            onConfirm = {
                picked = it
                choice = MoveChoice.Pick
                picking = false
            },
        )
    }
}

@Composable
private fun OutcomeButton(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(CircleShape)
            .background(if (selected) Ink else Color.Transparent)
            .border(1.5.dp, Ink, CircleShape)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = OyaType.metaStrong, color = if (selected) Paper else Ink)
    }
}

@Composable
private fun MoveOption(
    title: String,
    trailing: String?,
    sub: String?,
    subIsWarning: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) NextYellow else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = Ink, unselectedColor = Secondary),
        )
        Column(Modifier.weight(1f)) {
            Text(title, style = OyaType.bodyStrong)
            if (sub != null) Text(sub, style = OyaType.meta, color = if (subIsWarning) Clash else if (selected) Ink else Secondary)
        }
        if (trailing != null) Text(trailing, style = OyaType.numeralS.copy(fontSize = 18.sp), modifier = Modifier.padding(end = 12.dp))
    }
}
