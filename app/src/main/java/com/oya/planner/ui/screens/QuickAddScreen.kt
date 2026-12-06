package com.oya.planner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.oya.planner.data.Category
import com.oya.planner.data.Day
import com.oya.planner.data.MockParser
import com.oya.planner.data.OyaViewModel
import com.oya.planner.ui.components.ButtonTone
import com.oya.planner.ui.components.CircleIconButton
import com.oya.planner.ui.components.FooterBar
import com.oya.planner.ui.components.OyaButton
import com.oya.planner.ui.components.ScreenFrame
import com.oya.planner.ui.components.SectionLabel
import com.oya.planner.ui.components.Hairline
import com.oya.planner.data.amPm
import com.oya.planner.data.formatClock
import androidx.compose.ui.unit.sp
import com.oya.planner.ui.components.TextLink
import com.oya.planner.ui.theme.Fill
import com.oya.planner.ui.theme.Ink
import com.oya.planner.ui.theme.OyaGreen
import com.oya.planner.ui.theme.OyaType
import com.oya.planner.ui.theme.Secondary

@Composable
fun QuickAddScreen(
    vm: OyaViewModel,
    onClose: () -> Unit,
    onAdded: () -> Unit,
    onManyThings: () -> Unit,
) {
    var text by rememberSaveable { mutableStateOf("") }
    var dayOverride by remember { mutableStateOf<Day?>(null) }
    var categoryOverride by remember { mutableStateOf<Category?>(null) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    val parsed = remember(text) { if (text.isBlank()) null else MockParser.parse(text) }
    // Several things in one sentence? The Assistant handles that better.
    val looksLikeMany = remember(text) { MockParser.parseMany(text).size > 1 && text.length > 25 }

    val effective = parsed?.let { p ->
        val d = dayOverride
        val withDay = if (d == null || d == p.day) p else p.copy(
            day = d,
            date = when (d) {
                Day.Tomorrow -> java.time.LocalDate.now().plusDays(1)
                Day.ThisWeek -> java.time.LocalDate.now().plusDays(3)
                else -> java.time.LocalDate.now()
            },
        )
        withDay.copy(category = categoryOverride ?: withDay.category)
    }

    ScreenFrame {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("New task", style = OyaType.h1Small, modifier = Modifier.weight(1f))
            CircleIconButton(Icons.Outlined.Close, "Close", onClick = onClose)
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            // "What?" card
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(1.5.dp, Ink, RoundedCornerShape(20.dp))
                    .padding(20.dp),
            ) {
                SectionLabel("What")
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Box(Modifier.weight(1f)) {
                        if (text.isEmpty()) {
                            Text("e.g. Transfer 20k to Chidi tomorrow before 5pm", style = OyaType.body, color = Secondary)
                        }
                        BasicTextField(
                            value = text,
                            onValueChange = {
                                text = it
                                dayOverride = null
                                categoryOverride = null
                            },
                            textStyle = OyaType.body,
                            cursorBrush = SolidColor(OyaGreen),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 72.dp)
                                .focusRequester(focus),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    CircleIconButton(Icons.Outlined.Mic, "Speak instead", onClick = {}, background = Fill, outlined = false)
                }
                if (effective != null) {
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.AutoAwesome, null, tint = OyaGreen, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            buildAnnotatedString {
                                append("I'll save it as ")
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = Ink)) { append(effective.title) }
                            },
                            style = OyaType.meta,
                        )
                    }
                }
                if (looksLikeMany) {
                    Spacer(Modifier.height(8.dp))
                    TextLink(
                        "That sounds like a few tasks. Split them up",
                        onClick = {
                            vm.sendToAssistant(text)
                            onManyThings()
                        },
                        style = OyaType.metaStrong,
                        color = OyaGreen,
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            DetailCard(
                label = "When",
                timeMin = effective?.timeMin,
                value = effective?.let { if (it.timeMin != null) it.dayLabel else it.whenLabel } ?: "Today · anytime",
                hint = "Tap to change",
                onClick = {
                    val cur = dayOverride ?: effective?.day ?: Day.Today
                    dayOverride = when (cur) {
                        Day.Today -> Day.Tomorrow
                        Day.Tomorrow -> Day.ThisWeek
                        else -> Day.Today
                    }
                },
            )
            DetailCard(
                label = "Category",
                value = (effective?.category ?: categoryOverride ?: Category.Personal).label,
                hint = "Tap to change",
                onClick = {
                    val cur = categoryOverride ?: effective?.category ?: Category.Personal
                    categoryOverride = Category.entries[(cur.ordinal + 1) % Category.entries.size]
                },
            )
            DetailCard(
                label = "Remind me",
                value = effective?.reminderSummary ?: "With your morning plan",
                hint = null,
                onClick = null,
            )
            Spacer(Modifier.height(16.dp))
        }

        FooterBar(
            leading = {
                TextLink("Clear", onClick = {
                    text = ""
                    dayOverride = null
                    categoryOverride = null
                })
            },
            trailing = {
                OyaButton(
                    "Add task",
                    icon = Icons.Outlined.Add,
                    tone = ButtonTone.Green,
                    enabled = effective != null,
                    onClick = {
                        effective?.let {
                            vm.addParsed(it)
                            vm.myDayFilter = it.day.takeIf { d -> d != Day.Yesterday } ?: Day.Today
                            onAdded()
                        }
                    },
                )
            },
        )
    }
}

/** A detail on a rule, not in a card. When there's a time, the time is set big. */
@Composable
private fun DetailCard(label: String, value: String, hint: String?, onClick: (() -> Unit)?, timeMin: Int? = null) {
    Column(Modifier.padding(horizontal = 8.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.width(96.dp)) {
                Text(label.uppercase(), style = OyaType.label)
                if (hint != null) Text(hint, style = OyaType.meta.copy(fontSize = 12.sp))
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                if (timeMin != null) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(formatClock(timeMin), style = OyaType.numeralM)
                        Text(" ${amPm(timeMin)}", style = OyaType.numeralS.copy(fontSize = 14.sp), color = Secondary, modifier = Modifier.padding(bottom = 4.dp))
                    }
                }
                Text(value, style = if (timeMin != null) OyaType.meta else OyaType.bodyStrong, textAlign = TextAlign.End)
            }
        }
        Hairline()
    }
}
