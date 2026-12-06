package com.oya.planner.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.oya.planner.data.amPm
import com.oya.planner.data.formatClock
import com.oya.planner.ui.theme.AttentionTint
import com.oya.planner.ui.theme.Clash
import com.oya.planner.ui.theme.Fill
import com.oya.planner.ui.theme.GreenTint
import com.oya.planner.ui.theme.Hairline
import com.oya.planner.ui.theme.HairlineStrong
import com.oya.planner.ui.theme.Ink
import com.oya.planner.ui.theme.Muted
import com.oya.planner.ui.theme.NextYellow
import com.oya.planner.ui.theme.OyaGreen
import com.oya.planner.ui.theme.OyaType
import com.oya.planner.ui.theme.Paper
import com.oya.planner.ui.theme.Secondary

/** Full-screen column on warm paper that keeps clear of the system bars and keyboard. */
@Composable
fun ScreenFrame(
    modifier: Modifier = Modifier,
    background: Color = Paper,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(background)
            .systemBarsPadding()
            .imePadding(),
        content = content,
    )
}

/** Shadow only for things that float (the add bar, sheets). Tinted toward ink, not pure black. */
fun Modifier.floatShadow(shape: Shape, small: Boolean = false): Modifier = this.shadow(
    elevation = if (small) 4.dp else 10.dp,
    shape = shape,
    ambientColor = Ink.copy(alpha = if (small) 0.08f else 0.12f),
    spotColor = Ink.copy(alpha = if (small) 0.10f else 0.16f),
)

/**
 * Green = the one key action on a screen. Black = a strong secondary action (ink pill).
 * Grey = a quiet action, drawn as an ink outline.
 */
enum class ButtonTone { Black, Green, Grey }

@Composable
fun OyaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: ButtonTone = ButtonTone.Black,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    compact: Boolean = false,
) {
    val bg = when (tone) {
        ButtonTone.Black -> Ink
        ButtonTone.Green -> OyaGreen
        ButtonTone.Grey -> Color.Transparent
    }
    val fg = when (tone) {
        ButtonTone.Black -> Paper
        ButtonTone.Green -> Color.White
        ButtonTone.Grey -> Ink
    }
    val alpha = if (enabled) 1f else 0.35f
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(bg.copy(alpha = bg.alpha * alpha))
            .then(if (tone == ButtonTone.Grey) Modifier.border(1.5.dp, Ink.copy(alpha = alpha), CircleShape) else Modifier)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = if (compact) 16.dp else 26.dp, vertical = if (compact) 10.dp else 15.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = fg.copy(alpha = alpha), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text,
            style = (if (compact) OyaType.metaStrong else OyaType.bodyStrong).copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
            color = fg.copy(alpha = alpha),
        )
    }
}

@Composable
fun TextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Ink,
    style: TextStyle = OyaType.bodyStrong,
) {
    Text(
        text = text,
        style = style.copy(textDecoration = TextDecoration.Underline),
        color = color,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp),
    )
}

/** Selected = solid ink with paper text. Unselected = outline. */
@Composable
fun OyaChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(if (selected) Ink else Color.Transparent)
            .then(if (selected) Modifier else Modifier.border(1.dp, HairlineStrong, CircleShape))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
    ) {
        Text(label, style = if (selected) OyaType.metaStrong else OyaType.meta, color = if (selected) Paper else Ink)
    }
}

@Composable
fun Hairline(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier, thickness = 1.dp, color = Hairline)
}

/** Signature: tracked uppercase label led by a short green bar. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier, color: Color = Secondary) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .width(14.dp)
                .height(3.dp)
                .clip(CircleShape)
                .background(if (color == Secondary) OyaGreen else color),
        )
        Spacer(Modifier.width(8.dp))
        Text(text.uppercase(), style = OyaType.label, color = color)
    }
}

enum class BadgeTone { Attention, Green, Neutral, Next }

@Composable
fun StatusBadge(text: String, tone: BadgeTone = BadgeTone.Attention, modifier: Modifier = Modifier) {
    val (bg, fg) = when (tone) {
        BadgeTone.Attention -> AttentionTint to Clash
        BadgeTone.Green -> GreenTint to OyaGreen
        BadgeTone.Neutral -> Fill to Ink
        BadgeTone.Next -> Ink to NextYellow
    }
    Text(
        text = text,
        style = OyaType.label.copy(letterSpacing = OyaType.meta.letterSpacing),
        color = fg,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

@Composable
fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    outlined: Boolean = true,
    background: Color = Color.Transparent,
    tint: Color = Ink,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .then(if (outlined) Modifier.border(1.dp, HairlineStrong, CircleShape) else Modifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(20.dp))
    }
}

/** Round tick box: hollow ink ring, dashed for "anytime", solid green when done. */
@Composable
fun TaskCheck(done: Boolean, onClick: () -> Unit, dashed: Boolean = false, ringColor: Color = Ink, fillColor: Color = Paper) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (done) {
            Box(
                Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(OyaGreen),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Check, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(15.dp))
            }
        } else {
            Canvas(Modifier.size(22.dp)) {
                val w = 2.dp.toPx()
                drawCircle(color = fillColor, radius = size.minDimension / 2f - w / 2f)
                drawCircle(
                    color = if (dashed) Secondary else ringColor,
                    radius = size.minDimension / 2f - w / 2f,
                    style = Stroke(
                        width = w,
                        pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx())) else null,
                    ),
                )
            }
        }
    }
}

enum class StopKind { Flexible, Fixed, Anytime }

/**
 * Signature: the route line. A time column on the left, a stop on a thin vertical line, then the content.
 * [onStopClick] makes the stop a tick box (My Day); without it the stop is just a marker (plan).
 */
@Composable
fun RouteRow(
    timeMin: Int?,
    modifier: Modifier = Modifier,
    kind: StopKind = if (timeMin == null) StopKind.Anytime else StopKind.Flexible,
    done: Boolean = false,
    showLine: Boolean = true,
    onStopClick: (() -> Unit)? = null,
    trailing: @Composable (RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Row(modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Column(Modifier.width(56.dp).padding(top = 6.dp)) {
            if (timeMin != null) {
                Text(formatClock(timeMin), style = OyaType.numeralS, color = if (done) Secondary else Ink)
                Text(amPm(timeMin), style = OyaType.label.copy(letterSpacing = OyaType.meta.letterSpacing), color = Secondary)
            } else {
                Text("ANY\nTIME", style = OyaType.label, color = Secondary)
            }
        }
        Box(Modifier.width(32.dp).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
            if (showLine) {
                Box(
                    Modifier
                        .padding(top = 18.dp)
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(Hairline),
                )
            }
            if (onStopClick != null) {
                TaskCheck(done = done, onClick = onStopClick, dashed = kind == StopKind.Anytime)
            } else {
                Box(Modifier.padding(top = 8.dp)) {
                    Box(
                        Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (kind == StopKind.Fixed) Ink else Paper)
                            .then(if (kind == StopKind.Fixed) Modifier else Modifier.border(2.dp, if (kind == StopKind.Anytime) Secondary else Ink, CircleShape)),
                    )
                }
            }
        }
        Column(
            Modifier
                .weight(1f)
                .padding(start = 10.dp, top = 4.dp, bottom = 20.dp),
            content = content,
        )
        if (trailing != null) {
            Row(Modifier.padding(top = 4.dp, start = 8.dp), verticalAlignment = Alignment.CenterVertically, content = trailing)
        }
    }
}

@Composable
fun ProgressLine(fraction: Float, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(Hairline),
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(CircleShape)
                .background(OyaGreen),
        )
    }
}

/** One short bar per task: "4 of 7" you can see at a glance. */
@Composable
fun SegmentedProgress(done: Int, total: Int, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(total.coerceIn(0, 12)) { i ->
            Box(
                Modifier
                    .width(20.dp)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(if (i < done) OyaGreen else Hairline),
            )
        }
    }
}

@Composable
fun OyaSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = OyaGreen,
            checkedBorderColor = OyaGreen,
            uncheckedThumbColor = Color.White,
            uncheckedTrackColor = Muted,
            uncheckedBorderColor = Muted,
        ),
    )
}

/** Footer: underlined link on the left, primary action on the right. */
@Composable
fun FooterBar(
    modifier: Modifier = Modifier,
    leading: @Composable () -> Unit,
    trailing: @Composable () -> Unit,
) {
    Column(modifier.fillMaxWidth().background(Paper)) {
        Hairline()
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leading()
            trailing()
        }
    }
}

/** Onboarding step bars. */
@Composable
fun StepProgress(step: Int, total: Int = 4, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { i ->
            Box(
                Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(if (i < step) Ink else Hairline),
            )
        }
    }
}

enum class OyaTab(val label: String, val icon: ImageVector) {
    MyDay("My Day", Icons.Outlined.Today),
    Plan("Plan", Icons.Outlined.CalendarMonth),
    Assistant("Assistant", Icons.Outlined.AutoAwesome),
    History("History", Icons.Outlined.History),
}

@Composable
fun OyaTabBar(selected: OyaTab, onSelect: (OyaTab) -> Unit) {
    Column(Modifier.fillMaxWidth().background(Paper)) {
        Hairline()
        Row(
            Modifier
                .fillMaxWidth()
                .height(72.dp),
        ) {
            OyaTab.entries.forEach { tab ->
                val active = tab == selected
                val c = if (active) OyaGreen else Secondary
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onSelect(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier
                            .width(24.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(if (active) OyaGreen else Color.Transparent),
                    )
                    Spacer(Modifier.height(10.dp))
                    Icon(tab.icon, contentDescription = null, tint = c, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.height(4.dp))
                    Text(tab.label, style = OyaType.tab.copy(fontWeight = if (active) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium), color = c)
                }
            }
        }
    }
}

/** Terracotta card for clashes and missed things. */
@Composable
fun AttentionCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AttentionTint)
            .padding(14.dp),
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickDialog(
    initialMinutes: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
    title: String = "Pick a time",
) {
    val state = rememberTimePickerState(
        initialHour = (initialMinutes / 60).coerceIn(0, 23),
        initialMinute = (initialMinutes % 60).coerceIn(0, 59),
        is24Hour = false,
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        title = { Text(title, style = OyaType.h3) },
        text = {
            TimePicker(
                state = state,
                colors = TimePickerDefaults.colors(
                    selectorColor = OyaGreen,
                    timeSelectorSelectedContainerColor = NextYellow,
                    timeSelectorSelectedContentColor = Ink,
                    periodSelectorSelectedContainerColor = Ink,
                    periodSelectorSelectedContentColor = Paper,
                ),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) {
                Text("Set", style = OyaType.bodyStrong, color = OyaGreen)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", style = OyaType.bodyStrong, color = Ink) }
        },
    )
}
