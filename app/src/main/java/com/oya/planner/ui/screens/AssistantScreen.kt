package com.oya.planner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.oya.planner.data.Day
import com.oya.planner.data.Draft
import com.oya.planner.data.OyaViewModel
import com.oya.planner.data.formatDate
import com.oya.planner.ui.theme.Paper
import androidx.compose.ui.unit.sp
import com.oya.planner.ui.components.BadgeTone
import com.oya.planner.ui.components.ButtonTone
import com.oya.planner.ui.components.CircleIconButton
import com.oya.planner.ui.components.Hairline
import com.oya.planner.ui.components.OyaButton
import com.oya.planner.ui.components.OyaChip
import com.oya.planner.ui.components.OyaTab
import com.oya.planner.ui.components.OyaTabBar
import com.oya.planner.ui.components.ScreenFrame
import com.oya.planner.ui.components.StatusBadge
import com.oya.planner.ui.components.floatShadow
import com.oya.planner.ui.theme.Fill
import com.oya.planner.ui.theme.GreenTint
import com.oya.planner.ui.theme.HairlineStrong
import com.oya.planner.ui.theme.Ink
import com.oya.planner.ui.theme.OyaGreen
import com.oya.planner.ui.theme.OyaType
import com.oya.planner.ui.theme.Secondary

private val timeChoices = listOf("Morning", "Lunch break", "After work", "Anytime")

private val examplePrompts = listOf(
    "Pay rent on Friday, call dad tonight and buy data",
    "Go to the bank tomorrow and send the report by 3pm",
    "Gym tomorrow at 6am, then buy foodstuff",
)

@Composable
fun AssistantScreen(vm: OyaViewModel, onSaved: () -> Unit, onTab: (OyaTab) -> Unit) {
    var input by rememberSaveable { mutableStateOf("") }
    val message = vm.lastUserMessage
    val drafts = vm.drafts

    fun send() {
        if (input.isNotBlank()) {
            vm.sendToAssistant(input)
            input = ""
        }
    }

    ScreenFrame {
        Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 4.dp)) {
            Text("Assistant", style = OyaType.h1Small)
            Text("Tell me everything in one go. I'll turn it into tasks.", style = OyaType.meta)
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (message == null) {
                item {
                    Column(Modifier.padding(top = 24.dp)) {
                        Icon(Icons.Outlined.AutoAwesome, null, tint = OyaGreen, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("What's on your mind?", style = OyaType.h3)
                        Text("Type or say everything you need to do. I'll split it into tasks and ask if anything's unclear.", style = OyaType.meta)
                        Spacer(Modifier.height(16.dp))
                        examplePrompts.forEach { p ->
                            OyaChip(p, selected = false, onClick = { vm.sendToAssistant(p) }, modifier = Modifier.padding(bottom = 8.dp))
                        }
                    }
                }
            } else {
                item { UserBubble(message) }
                item {
                    Row(verticalAlignment = Alignment.Top) {
                        OyaAvatar()
                        Spacer(Modifier.width(10.dp))
                        Text(
                            when (drafts.size) {
                                0 -> "I couldn't find a task in that. Try saying what you need to do and when."
                                1 -> "Got it. I found 1 task. Check it, then save."
                                else -> "Got it. I found ${drafts.size} tasks. " +
                                    if (drafts.any { it.parsed.needsTime && it.timeChoice == null }) "One quick question before I save them." else "Check them, then save."
                            },
                            style = OyaType.body,
                        )
                    }
                }
                if (drafts.isNotEmpty()) {
                    item {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White)
                                .border(1.dp, HairlineStrong, RoundedCornerShape(20.dp))
                                .padding(horizontal = 16.dp),
                        ) {
                            drafts.forEachIndexed { i, d ->
                                DraftRow(d, onRemove = { vm.removeDraft(d.id) })
                                if (i < drafts.lastIndex) Hairline()
                            }
                        }
                    }
                }
                drafts.filter { it.parsed.needsTime }.forEach { d ->
                    item(key = "q_${d.id}") {
                        QuestionCard(d, onPick = { vm.answerTime(d.id, it) })
                    }
                }
            }
        }

        // Composer
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            if (drafts.isNotEmpty()) {
                OyaButton(
                    text = "Save ${drafts.size} ${if (drafts.size == 1) "task" else "tasks"}",
                    tone = ButtonTone.Green,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        vm.saveDrafts()
                        vm.myDayFilter = Day.Today
                        onSaved()
                    },
                )
                Spacer(Modifier.height(10.dp))
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .floatShadow(CircleShape, small = true)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, HairlineStrong, CircleShape)
                    .padding(start = 20.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) {
                    if (input.isEmpty()) {
                        Text(
                            if (message == null) "Tell me what you need to do" else "Add more or change something",
                            style = OyaType.body,
                            color = Secondary,
                        )
                    }
                    BasicTextField(
                        value = input,
                        onValueChange = { input = it },
                        textStyle = OyaType.body,
                        cursorBrush = SolidColor(OyaGreen),
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Send,
                        ),
                        keyboardActions = KeyboardActions(onSend = { send() }),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.width(8.dp))
                if (input.isBlank()) {
                    CircleIconButton(Icons.Outlined.Mic, "Speak", onClick = {}, outlined = false, background = Fill, size = 44.dp)
                } else {
                    CircleIconButton(
                        Icons.AutoMirrored.Outlined.Send,
                        "Send",
                        onClick = { send() },
                        outlined = false,
                        background = Ink,
                        tint = Color.White,
                        size = 44.dp,
                    )
                }
            }
        }
        OyaTabBar(selected = OyaTab.Assistant, onSelect = onTab)
    }
}

@Composable
private fun UserBubble(text: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Text(
            text,
            style = OyaType.body,
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp))
                .background(Ink)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            color = Paper,
        )
    }
}

@Composable
private fun DraftRow(d: Draft, onRemove: () -> Unit) {
    val p = d.parsed
    val whenText = when {
        d.timeChoice != null -> "${p.dayLabel}, ${d.timeChoice.lowercase()}"
        p.timeMin != null -> p.whenLabel
        else -> "${p.dayLabel}, anytime"
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Day column: which day it lands on, as a date you can see at a glance.
        Column(Modifier.width(44.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(formatDate(p.date, "EEE").uppercase(), style = OyaType.label.copy(fontSize = 11.sp, letterSpacing = 0.8.sp))
            Text(p.date.dayOfMonth.toString(), style = OyaType.numeralM)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(p.title, style = OyaType.bodyStrong)
            Text("$whenText · ${p.category.label}", style = OyaType.meta)
        }
        Spacer(Modifier.width(8.dp))
        when {
            p.needsTime && d.timeChoice == null -> StatusBadge("Needs a time", BadgeTone.Attention)
            p.needsTime -> StatusBadge(d.timeChoice ?: "", BadgeTone.Green)
            else -> CircleIconButton(Icons.Outlined.Close, "Remove", onClick = onRemove, outlined = false, size = 32.dp, tint = Secondary)
        }
    }
}

@Composable
private fun QuestionCard(d: Draft, onPick: (String) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.5.dp, if (d.timeChoice == null) Ink else HairlineStrong, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Text(d.parsed.question, style = OyaType.bodyStrong)
        Spacer(Modifier.height(4.dp))
        Text("I'll time your reminders around it.", style = OyaType.meta)
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            timeChoices.forEach { c ->
                OyaChip(c, selected = d.timeChoice == c, onClick = { onPick(c) })
            }
        }
    }
}

/** My voice in the chat: a small green "O". */
@Composable
private fun OyaAvatar() {
    Box(
        Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(OyaGreen),
        contentAlignment = Alignment.Center,
    ) {
        Text("O", style = OyaType.numeralS.copy(fontSize = 14.sp), color = Color.White)
    }
}
