package com.oya.planner.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.oya.planner.data.OyaViewModel
import com.oya.planner.data.PlanItem
import com.oya.planner.data.PlanSlot
import com.oya.planner.data.amPm
import com.oya.planner.data.formatClock
import com.oya.planner.data.formatDate
import com.oya.planner.data.formatDuration
import com.oya.planner.data.formatTime
import com.oya.planner.ui.components.AttentionCard
import com.oya.planner.ui.components.ButtonTone
import com.oya.planner.ui.components.CircleIconButton
import com.oya.planner.ui.components.FooterBar
import com.oya.planner.ui.components.Hairline
import com.oya.planner.ui.components.OyaButton
import com.oya.planner.ui.components.ScreenFrame
import com.oya.planner.ui.components.SectionLabel
import com.oya.planner.ui.components.TextLink
import com.oya.planner.ui.components.RouteRow
import com.oya.planner.ui.components.StopKind
import com.oya.planner.ui.theme.Clash
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.oya.planner.ui.components.floatShadow
import com.oya.planner.ui.theme.Attention
import com.oya.planner.ui.theme.AttentionText
import com.oya.planner.ui.theme.Fill
import com.oya.planner.ui.theme.Ink
import com.oya.planner.ui.theme.OyaGreen
import com.oya.planner.ui.theme.OyaType
import com.oya.planner.ui.theme.Secondary
import java.time.LocalDate

// ------------------------------------------------------------------
// Step 1: review what I heard
// ------------------------------------------------------------------
@Composable
fun PlanReviewScreen(vm: OyaViewModel, onBack: () -> Unit, onSuggest: () -> Unit) {
    val context = LocalContext.current
    var adding by remember { mutableStateOf(false) }

    ScreenFrame {
        PlanHeader(
            onBack = onBack,
            onTune = { Toast.makeText(context, "Plan settings are coming soon", Toast.LENGTH_SHORT).show() },
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
        ) {
            item {
                Text(
                    "${formatDate(LocalDate.now(), "EEE · d MMM").uppercase()} · ${vm.planItems.size} TASKS",
                    style = OyaType.label.copy(fontFamily = OyaType.numeralS.fontFamily),
                )
                Spacer(Modifier.height(6.dp))
                Text("Plan my day", style = OyaType.display)
                Spacer(Modifier.height(20.dp))
                SectionLabel("Here's what I heard")
                Spacer(Modifier.height(10.dp))
                // The quote, set in the display face with a green bar: it's your words, not mine.
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    Box(Modifier.width(3.dp).fillMaxHeight().clip(CircleShape).background(OyaGreen))
                    Spacer(Modifier.width(14.dp))
                    Text("“${vm.planQuote}”", style = OyaType.h3.copy(fontWeight = FontWeight.SemiBold))
                }
                Spacer(Modifier.height(24.dp))
                SectionLabel("Check the details")
                Spacer(Modifier.height(4.dp))
                Text("Tap a duration to change it.", style = OyaType.meta)
                Spacer(Modifier.height(4.dp))
            }
            items(vm.planItems, key = { it.id }) { item ->
                PlanItemRow(item, onCycle = { vm.cycleDuration(item.id) }, onRemove = { vm.removePlanItem(item.id) })
            }
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Breathing room", style = OyaType.bodyStrong)
                        Text("Time between tasks", style = OyaType.meta)
                    }
                    CircleIconButton(Icons.Outlined.Remove, "Less", onClick = {
                        vm.breathingMin = (vm.breathingMin - 5).coerceAtLeast(0)
                    }, size = 36.dp)
                    Text(
                        "${vm.breathingMin} min",
                        style = OyaType.numeralS,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(72.dp),
                    )
                    CircleIconButton(Icons.Outlined.Add, "More", onClick = {
                        vm.breathingMin = (vm.breathingMin + 5).coerceAtMost(60)
                    }, size = 36.dp)
                }
                Hairline()
            }
        }
        FooterBar(
            leading = {
                Column {
                    Text("Step 1 of 2", style = OyaType.meta)
                    TextLink("Add something", onClick = { adding = true })
                }
            },
            trailing = {
                OyaButton(
                    "Suggest a plan",
                    tone = ButtonTone.Green,
                    enabled = vm.planItems.isNotEmpty(),
                    onClick = onSuggest,
                )
            },
        )
    }

    if (adding) {
        var title by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { adding = false },
            containerColor = Color.White,
            title = { Text("Add something", style = OyaType.h3) },
            text = {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    singleLine = true,
                    placeholder = { Text("e.g. Read for 30 minutes", style = OyaType.body, color = Secondary) },
                    textStyle = OyaType.body,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Ink,
                        cursorColor = OyaGreen,
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.addPlanItem(title)
                    adding = false
                }) { Text("Add", style = OyaType.bodyStrong, color = OyaGreen) }
            },
            dismissButton = {
                TextButton(onClick = { adding = false }) { Text("Cancel", style = OyaType.bodyStrong, color = Ink) }
            },
        )
    }
}

@Composable
private fun PlanHeader(onBack: () -> Unit, onTune: () -> Unit) {
    Row(
        Modifier
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        CircleIconButton(Icons.AutoMirrored.Outlined.ArrowBack, "Back", onClick = onBack)
        CircleIconButton(Icons.Outlined.Tune, "Plan settings", onClick = onTune)
    }
}

/** Solid dot = fixed, hollow = flexible: the same stops as the route line. */
@Composable
private fun StopDot(fixed: Boolean) {
    Box(
        Modifier
            .size(14.dp)
            .clip(CircleShape)
            .background(if (fixed) Ink else Color.Transparent)
            .then(if (fixed) Modifier else Modifier.border(2.dp, Ink, CircleShape)),
    )
}

@Composable
private fun PlanItemRow(item: PlanItem, onCycle: () -> Unit, onRemove: () -> Unit) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StopDot(item.fixed)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(item.title, style = OyaType.bodyStrong)
                val start = item.fixedStart
                if (start != null) {
                    Text("${formatTime(start)} – ${formatTime(start + item.minutes)}", style = OyaType.meta)
                } else {
                    Text("Flexible", style = OyaType.meta)
                }
            }
            if (item.fixed) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Lock, null, tint = Secondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Fixed", style = OyaType.meta)
                }
            } else {
                TextLink(formatDuration(item.minutes), onClick = onCycle, style = OyaType.numeralS)
                Spacer(Modifier.width(4.dp))
                CircleIconButton(Icons.Outlined.Close, "Remove", onClick = onRemove, outlined = false, size = 32.dp, tint = Secondary)
            }
        }
        Hairline()
    }
}

// ------------------------------------------------------------------
// Step 2: suggested plan
// ------------------------------------------------------------------
@Composable
fun PlanSuggestedScreen(vm: OyaViewModel, onBack: () -> Unit, onStartOver: () -> Unit, onUsePlan: () -> Unit) {
    val context = LocalContext.current
    val slots = vm.suggestPlan()
    val clash = vm.workClash()
    val placedFlexible = slots.count { !it.fixed }
    val wanted = vm.planItems.count { !it.fixed }

    ScreenFrame {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 24.dp, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            CircleIconButton(Icons.AutoMirrored.Outlined.ArrowBack, "Back", onClick = onBack)
            TextLink("Start over", onClick = onStartOver)
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
        ) {
            item {
                Text("Here's how I'd arrange your day", style = OyaType.h1Small)
                Spacer(Modifier.height(8.dp))
                Text(
                    "${vm.breathingMin} minutes between tasks. Your fixed times haven't moved." +
                        if (placedFlexible < wanted) " I couldn't fit ${wanted - placedFlexible} today." else "",
                    style = OyaType.body,
                    color = Secondary,
                )
                Spacer(Modifier.height(16.dp))
            }
            slots.forEachIndexed { i, slot ->
                item(key = "slot_${slot.start}_${slot.title}") {
                    val showClash = clash != null && slot.fixed && slot.title.startsWith("Work")
                    SlotRow(slot, last = i == slots.lastIndex) {
                        if (showClash && clash != null) {
                            val t = clash.timeMin ?: 0
                            AttentionCard(Modifier.padding(top = 10.dp)) {
                                SectionLabel("Clash", color = Clash)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "${clash.title} at ${formatTime(t)} is during work. Move it to your lunch break?",
                                    style = OyaType.meta.copy(lineHeight = 21.sp),
                                    color = Ink,
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OyaButton(
                                        "Keep at ${formatTime(t)}",
                                        tone = ButtonTone.Grey,
                                        compact = true,
                                        onClick = { vm.clashDismissed = true },
                                    )
                                    OyaButton(
                                        "Move to 12:30 PM",
                                        compact = true,
                                        onClick = {
                                            vm.setTime(clash.id, 12 * 60 + 30)
                                            vm.clashDismissed = true
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        FooterBar(
            leading = { TextLink("Edit plan", onClick = onBack) },
            trailing = {
                OyaButton(
                    "Use this plan",
                    tone = ButtonTone.Green,
                    onClick = {
                        vm.applyPlan(slots)
                        Toast.makeText(context, "Your day is planned.", Toast.LENGTH_SHORT).show()
                        onUsePlan()
                    },
                )
            },
        )
    }
}

/** One stop on the day's route. Solid = fixed, hollow = flexible. */
@Composable
private fun SlotRow(slot: PlanSlot, last: Boolean, extra: @Composable () -> Unit = {}) {
    RouteRow(
        timeMin = slot.start,
        kind = if (slot.fixed) StopKind.Fixed else StopKind.Flexible,
        showLine = !last,
    ) {
        Text(slot.title, style = OyaType.bodyStrong)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (slot.fixed) {
                Icon(Icons.Outlined.Lock, "Fixed", tint = Secondary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(
                if (slot.fixed) "Fixed · until ${formatTime(slot.end)}" else formatDuration(slot.end - slot.start),
                style = OyaType.meta,
            )
        }
        extra()
    }
}
