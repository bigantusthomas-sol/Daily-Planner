package com.oya.planner.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oya.planner.data.OyaViewModel
import com.oya.planner.data.amPm
import com.oya.planner.data.formatClock
import com.oya.planner.data.formatTime
import com.oya.planner.ui.components.ButtonTone
import com.oya.planner.ui.components.FooterBar
import com.oya.planner.ui.components.Hairline
import com.oya.planner.ui.components.OyaButton
import com.oya.planner.ui.components.OyaSwitch
import com.oya.planner.ui.components.RouteRow
import com.oya.planner.ui.components.ScreenFrame
import com.oya.planner.ui.components.SectionLabel
import com.oya.planner.ui.components.StepProgress
import com.oya.planner.ui.components.StopKind
import com.oya.planner.ui.components.TextLink
import com.oya.planner.ui.components.TimePickDialog
import com.oya.planner.ui.components.floatShadow
import com.oya.planner.ui.theme.Fill
import com.oya.planner.ui.theme.HairlineStrong
import com.oya.planner.ui.theme.Ink
import com.oya.planner.ui.theme.Muted
import com.oya.planner.ui.theme.NextYellow
import com.oya.planner.ui.theme.OyaGreen
import com.oya.planner.ui.theme.OyaType
import com.oya.planner.ui.theme.Paper
import com.oya.planner.ui.theme.Secondary
import com.oya.planner.ui.theme.Surface

// ------------------------------------------------------------------
// 1. Welcome: name, promise, then a real-looking slice of a day.
// ------------------------------------------------------------------
@Composable
fun OnboardWelcomeScreen(onStart: () -> Unit, onLogIn: () -> Unit) {
    ScreenFrame {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Column(Modifier.padding(start = 28.dp, end = 28.dp, top = 24.dp)) {
                Text("Oya", style = OyaType.h2.copy(fontSize = 26.sp), color = OyaGreen)
                Spacer(Modifier.height(28.dp))
                Text("Wake up knowing what matters today", style = OyaType.display)
                Spacer(Modifier.height(14.dp))
                Text(
                    "Plan your day, get nudged before it's too late, and end the day in control.",
                    style = OyaType.body,
                    color = Secondary,
                )
            }

            val shape = RoundedCornerShape(24.dp)
            Column(
                Modifier
                    .padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 16.dp)
                    .fillMaxWidth()
                    .floatShadow(shape, small = true)
                    .clip(shape)
                    .background(Surface)
                    .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 8.dp),
            ) {
                SectionLabel("A day with Oya")
                Spacer(Modifier.height(14.dp))
                DayPreviewRow(9 * 60, "Finish work proposal", null, "Done", state = PreviewState.Done)
                DayPreviewRow(13 * 60, "Pay electricity bill", "I'll remind you at 12:30", "Next up", state = PreviewState.Next)
                DayPreviewRow(19 * 60, "Call mum", null, "Later", state = PreviewState.Later)
            }
        }
        Column(Modifier.padding(start = 28.dp, end = 28.dp, bottom = 20.dp, top = 8.dp)) {
            OyaButton(
                "Let's go",
                onClick = onStart,
                tone = ButtonTone.Green,
                modifier = Modifier.fillMaxWidth(),
                icon = null,
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Already using Oya? ", style = OyaType.meta)
                TextLink("Log in", onClick = onLogIn, style = OyaType.metaStrong.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

private enum class PreviewState { Done, Next, Later }

@Composable
private fun DayPreviewRow(timeMin: Int, title: String, sub: String?, status: String, state: PreviewState) {
    val next = state == PreviewState.Next
    Row(
        Modifier
            .padding(bottom = 14.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (next) NextYellow else Color.Transparent)
            .padding(horizontal = if (next) 10.dp else 0.dp, vertical = if (next) 12.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.width(48.dp)) {
            Text(formatClock(timeMin), style = OyaType.numeralS, color = if (state == PreviewState.Done) Secondary else Ink)
            Text(amPm(timeMin), style = OyaType.label.copy(letterSpacing = 0.sp), color = if (next) Ink else Secondary)
        }
        Box(Modifier.width(28.dp), contentAlignment = Alignment.Center) {
            if (state == PreviewState.Done) {
                Box(
                    Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(OyaGreen),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Outlined.Check, null, tint = Color.White, modifier = Modifier.size(14.dp)) }
            } else {
                Box(
                    Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .border(2.dp, Ink, CircleShape),
                )
            }
        }
        Column(
            Modifier
                .weight(1f)
                .padding(start = 8.dp),
        ) {
            Text(
                title,
                style = (if (next) OyaType.bodyStrong.copy(fontWeight = FontWeight.Bold) else OyaType.bodyStrong).copy(
                    fontSize = 15.sp,
                    textDecoration = if (state == PreviewState.Done) TextDecoration.LineThrough else null,
                ),
                color = if (state == PreviewState.Done) Secondary else Ink,
            )
            if (sub != null) Text(sub, style = OyaType.meta.copy(fontSize = 12.sp), color = Ink)
        }
        Text(
            status.uppercase(),
            style = OyaType.label.copy(fontSize = 11.sp, letterSpacing = 0.8.sp),
            color = when (state) {
                PreviewState.Done -> OyaGreen
                PreviewState.Next -> Ink
                PreviewState.Later -> Secondary
            },
        )
    }
}

// ------------------------------------------------------------------
// Shared bits for steps 2-4
// ------------------------------------------------------------------
@Composable
private fun SkipRow(onSkip: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.End,
    ) {
        Text(
            "Skip",
            style = OyaType.metaStrong,
            modifier = Modifier
                .clip(CircleShape)
                .border(1.dp, HairlineStrong, CircleShape)
                .clickable(onClick = onSkip)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun OnboardFooter(step: Int, onBack: () -> Unit, nextLabel: String, onNext: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Paper)) {
        StepProgress(step = step, modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp))
        FooterBar(
            leading = { TextLink("Back", onClick = onBack) },
            trailing = { OyaButton(nextLabel, onClick = onNext, tone = ButtonTone.Green) },
        )
    }
}

/** A setting with its time set big, so the time is the thing you see. Tap the time to change it. */
@Composable
private fun BigTimeRow(label: String, sub: String, minutes: Int, onPick: (Int) -> Unit) {
    var picking by remember { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { picking = true }
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = OyaType.bodyStrong)
            Text(sub, style = OyaType.meta)
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(formatClock(minutes), style = OyaType.numeralM)
            Text(" ${amPm(minutes)}", style = OyaType.numeralS.copy(fontSize = 14.sp), color = Secondary, modifier = Modifier.padding(bottom = 4.dp))
        }
    }
    if (picking) {
        TimePickDialog(
            initialMinutes = minutes,
            title = label,
            onDismiss = { picking = false },
            onConfirm = {
                onPick(it)
                picking = false
            },
        )
    }
}

// ------------------------------------------------------------------
// 2. Name, wake and sleep
// ------------------------------------------------------------------
@Composable
fun OnboardSetupScreen(vm: OyaViewModel, onBack: () -> Unit, onNext: () -> Unit, onSkip: () -> Unit) {
    ScreenFrame {
        SkipRow(onSkip)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            Text("Let's set up your day", style = OyaType.h1)
            Spacer(Modifier.height(8.dp))
            Text("So I plan around your routine and never remind you while you're sleeping.", style = OyaType.body, color = Secondary)
            Spacer(Modifier.height(24.dp))

            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Surface)
                    .border(1.5.dp, Ink, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Text("What should I call you? (optional)", style = OyaType.meta.copy(fontSize = 12.sp))
                Spacer(Modifier.height(2.dp))
                BasicTextField(
                    value = vm.userName,
                    onValueChange = { vm.userName = it.take(30) },
                    singleLine = true,
                    textStyle = OyaType.bodyStrong.copy(fontSize = 18.sp),
                    cursorBrush = SolidColor(OyaGreen),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(12.dp))
            BigTimeRow("I usually wake up", "Morning check-in comes after", vm.wakeMin, onPick = { vm.wakeMin = it })
            Hairline()
            BigTimeRow("I go to bed around", "No reminders after this", vm.bedMin, onPick = { vm.bedMin = it })
            Hairline()
            Spacer(Modifier.height(20.dp))

            // The hours count as a big numeral: "16½ hours to plan in."
            val label = vm.planningWindowLabel
            val number = label.substringBefore(" ")
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Fill)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(number, style = OyaType.numeralL, color = OyaGreen)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("${label.substringAfter(" ")} to plan in.", style = OyaType.bodyStrong)
                    Text("I'll stay quiet outside those hours.", style = OyaType.meta)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
        OnboardFooter(step = 1, onBack = onBack, nextLabel = "Next", onNext = onNext)
    }
}

// ------------------------------------------------------------------
// 3. Check-ins, drawn as stops on the day's route
// ------------------------------------------------------------------
@Composable
fun OnboardCheckinsScreen(vm: OyaViewModel, onBack: () -> Unit, onNext: () -> Unit, onSkip: () -> Unit) {
    ScreenFrame {
        SkipRow(onSkip)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            Text("When should I check in?", style = OyaType.h1)
            Spacer(Modifier.height(8.dp))
            Text("Short nudges to plan, review and sort what's left. Turn on the ones that suit you.", style = OyaType.body, color = Secondary)
            Spacer(Modifier.height(24.dp))

            CheckinRow("Morning plan", "Plan what you'll get done", vm.morningMin, vm.morningOn, { vm.morningOn = it }, { vm.morningMin = it })
            CheckinRow("Midday check-in", "See how the day is going", vm.middayMin, vm.middayOn, { vm.middayOn = it }, { vm.middayMin = it })
            CheckinRow("Evening review", "Move what's left to tomorrow", vm.eveningMin, vm.eveningOn, { vm.eveningOn = it }, { vm.eveningMin = it }, last = true)

            Spacer(Modifier.height(16.dp))
            SectionLabel("How they sound")
            Spacer(Modifier.height(12.dp))
            SoundCard(
                when_ = "Oya · ${formatTime(vm.morningMin)}",
                text = "Good morning${nameSuffix(vm.userName)}. You have 5 tasks today. Want me to plan them?",
            )
            Spacer(Modifier.height(10.dp))
            SoundCard(
                when_ = "Oya · ${formatTime(vm.eveningMin)}",
                text = "Evening${nameSuffix(vm.userName)}. One task is left. Want to move it to tomorrow?",
            )
            Spacer(Modifier.height(24.dp))
        }
        OnboardFooter(step = 2, onBack = onBack, nextLabel = "Next", onNext = onNext)
    }
}

private fun nameSuffix(name: String) = if (name.isBlank()) "" else ", ${name.trim()}"

@Composable
private fun CheckinRow(
    label: String,
    sub: String,
    minutes: Int,
    on: Boolean,
    onToggle: (Boolean) -> Unit,
    onPick: (Int) -> Unit,
    last: Boolean = false,
) {
    var picking by remember { mutableStateOf(false) }
    RouteRow(
        timeMin = minutes,
        kind = if (on) StopKind.Fixed else StopKind.Flexible,
        showLine = !last,
        modifier = Modifier.clickable { picking = true },
        trailing = { OyaSwitch(checked = on, onCheckedChange = onToggle) },
    ) {
        Text(label, style = OyaType.bodyStrong, color = if (on) Ink else Muted)
        Text(sub, style = OyaType.meta, color = if (on) Secondary else Muted)
    }
    if (picking) {
        TimePickDialog(
            initialMinutes = minutes,
            title = label,
            onDismiss = { picking = false },
            onConfirm = {
                onPick(it)
                picking = false
            },
        )
    }
}

/** What a check-in will actually say: a white notification card. */
@Composable
private fun SoundCard(when_: String, text: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface)
            .border(1.dp, HairlineStrong, RoundedCornerShape(16.dp))
            .padding(14.dp),
    ) {
        Text(when_, style = OyaType.meta.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold))
        Spacer(Modifier.height(4.dp))
        Text(text, style = OyaType.body.copy(fontSize = 15.sp, lineHeight = 22.sp))
    }
}

// ------------------------------------------------------------------
// 4. Reminders permission
// ------------------------------------------------------------------
@Composable
fun OnboardRemindersScreen(vm: OyaViewModel, onDone: () -> Unit) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.notificationsAllowed = granted
        onDone()
    }
    ScreenFrame {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 24.dp),
        ) {
            SectionLabel("For a 10:00 AM appointment")
            Spacer(Modifier.height(18.dp))
            SequenceRow(9 * 60, "Heads-up", "Start getting ready")
            SequenceRow(9 * 60 + 30, "Time to go", "Oya, time to head out", highlighted = true)
            SequenceRow(9 * 60 + 50, "Last call", "Starts in 10 minutes")
            SequenceRow(10 * 60 + 15, "Check-in", "How did it go?", last = true)

            Spacer(Modifier.height(20.dp))
            StepProgress(step = 3)
            Spacer(Modifier.height(20.dp))
            Text("Reminders that give you time to get ready", style = OyaType.h1)
            Spacer(Modifier.height(8.dp))
            Text(
                "Not one alarm at the last minute. A few nudges, timed so you can actually make it.",
                style = OyaType.body,
                color = Secondary,
            )
        }
        Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 8.dp)) {
            OyaButton(
                "Allow reminders",
                tone = ButtonTone.Green,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (Build.VERSION.SDK_INT >= 33) {
                        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        vm.notificationsAllowed = true
                        onDone()
                    }
                },
            )
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.Center) {
                TextLink("Not now", onClick = onDone)
            }
            Text(
                "Your phone will ask next. Tap Allow so reminders work offline too. You can change this in Settings.",
                style = OyaType.meta.copy(fontSize = 12.sp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** One reminder stage on the route. "Time to go" is the one in yellow: it's the one that gets you moving. */
@Composable
private fun SequenceRow(timeMin: Int, kind: String, text: String, highlighted: Boolean = false, last: Boolean = false) {
    RouteRow(
        timeMin = timeMin,
        kind = if (highlighted) StopKind.Fixed else StopKind.Flexible,
        showLine = !last,
    ) {
        if (highlighted) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NextYellow)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(kind.uppercase(), style = OyaType.label.copy(fontWeight = FontWeight.ExtraBold), color = Ink)
                Text(text, style = OyaType.bodyStrong.copy(fontWeight = FontWeight.Bold))
            }
        } else {
            Text(kind.uppercase(), style = OyaType.label)
            Text(text, style = OyaType.bodyStrong)
        }
    }
}
