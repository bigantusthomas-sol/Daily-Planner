# Mobbin Research Summary: Nigerian daily-life companion (MVP)

Raw per-batch notes with every link: [mobbin-notes.md](mobbin-notes.md)

## Research Goal

Find how shipped apps handle the screens the PRD puts first: Onboarding, My Day, Quick Add, AI Planner and the reminder experience. Also covered: the end-of-day review and History. Each finding is tied to a PRD section.

## Searches Used

Platform: **iOS**. Mobbin has no Android library, so these patterns get adapted to Material 3 / Compose.

| # | Tool | Query | PRD section |
|---|------|-------|-------------|
| 1 | flows | daily planner app onboarding with wake up time and bedtime selection | Flow A |
| 2 | screens | productivity app notification permission priming screen explaining why reminders matter | Flow A step 7-8, F3 |
| 3 | screens | daily planner today screen with progress count, upcoming tasks with times, overdue section | 2A Home |
| 4 | screens | day planner timeline grouped into morning, afternoon, evening, plus unscheduled tasks | 2B Plan, F2 |
| 5 | screens | quick add task with natural language input that highlights detected date, time, recurrence | F1, 2C |
| 6 | screens | AI assistant chat in a planner proposing a suggested daily schedule with accept and edit | F2, Flow B |
| 7 | screens | snooze options sheet with later today, tomorrow and pick a time | F3, F4 |
| 8 | screens | end of day review showing completed and unfinished tasks, move unfinished to tomorrow | F5, Flow E |
| 9 | screens | weekly progress with completed count, completion rate, simple chart by day | 2D History |

## Pattern Clusters

### 1. Onboarding questions shape the day (Flow A)
- [Joi](https://mobbin.com/flows/069c7f45-d1bc-4005-8a58-26fb3f31e292) asks for wake-up and wind-down times on one screen, as two rows with time chips. Those times then show up as fixed bookends on the first timeline the user sees.
- [Structured](https://mobbin.com/flows/88def011-f342-45ad-9597-764a72338f2d) puts a progress bar and Skip on every step. It walks the user through creating a first task, with a live preview card, before they reach the home screen.
- [stoic.](https://mobbin.com/flows/64fe4566-9666-4303-87a5-0c5905935890) lets you pick a check-in style from two big cards (one a day, or morning and evening), with the reassurance "You can change that anytime".

### 2. Ask for notifications by showing them (Flow A step 7, F3)
- [Klarna](https://mobbin.com/screens/ab40e9ef-1207-44fa-a1bc-9e084e2bc94f) lists each kind of notification with a one-line benefit ("When your payment is due: Never miss a payment").
- [Strava](https://mobbin.com/screens/c43f3937-d7e3-4af8-9a56-1bb85e63a06d), [Luma](https://mobbin.com/screens/f8b9c208-0980-466d-a9f3-696fb4cd6876) and [Best Buy](https://mobbin.com/screens/cc5cf14d-eec5-472f-99bd-b793fd3b9cad) show realistic mock notifications and warn that a system dialog comes next ("Continue to notification permissions").
- [Tiimo](https://mobbin.com/screens/5bfa8bc1-5a03-4942-96a9-b1faead841cd) puts a dismissible "Enable reminders" card on the home screen when permission was declined. That's the recovery path.

### 3. The day split into parts, with "anytime" tasks treated as normal (2A, 2B, TC-03)
- [Tiimo](https://mobbin.com/screens/afc89c0c-ca6b-4739-b2cc-24cb31e9971c) has collapsible ANYTIME / MORNING / AFTERNOON / EVENING sections, each with a count and its own "+". Empty sections show dashed placeholders with friendly copy, and a small "0 / 8" progress pill sits at the top.
- [Me+](https://mobbin.com/screens/bad3ad4f-aae7-4160-94b9-6269434e41eb) labels cards "Anytime" or with a time range, so tasks without a time sit alongside timed ones.
- [Structured](https://mobbin.com/screens/f87538a4-bf7c-46ac-80ed-061e9ee855a5) draws a timeline where pill height shows duration. It labels gaps with friendly copy ("Brief calm for 21m, then go!") and marks clashes inline with **"Tasks are overlapping"**.

### 4. What needs attention goes above the list (2A)
- [Asana](https://mobbin.com/screens/53b9bc89-e6fe-4844-8476-93e1ad99d0c5) opens with a greeting and a dismissible "A task is due in 3 days" card with one button, above the task list.
- [ClickUp](https://mobbin.com/screens/ecb1790e-e9b8-494c-8022-224b41476d34) makes "Overdue 2 items" the first chip in the date strip.
- [Liven](https://mobbin.com/screens/830acd26-9c41-4a51-a754-0ce158b73563) shows "3 of 4 completed". Finished tasks get struck through but stay in place, and a colour bar marks each category.

### 5. One input, details pulled out as editable chips (F1, TC-02)
- [Todoist quick add](https://mobbin.com/screens/d73506db-d527-4084-a876-3cf7f1e037f7) is a bottom sheet with one field, an example placeholder, chips (Deadline, Priority, Reminders) and a big dictate button.
- [Evernote](https://mobbin.com/screens/d2272ad9-4551-4a28-8624-2406e9bfb949) shows each detail it picked up as a removable chip: "Due 6 Nov at 10.00", "1 hour before", "At due time". **Each reminder stage is its own chip.**
- [Todoist voice](https://mobbin.com/screens/a3bcf07b-20f0-4cc1-8938-16f1b5035a14) builds task cards live as you talk ("Say everything you need to get done").
- [Structured AI](https://mobbin.com/screens/ba22f03f-6ce9-4bbb-be66-1b0b01e7a049) shows example prompt cards above the input, which teach people what they can type.

### 6. The AI proposes a card and the user decides (F2, Flow B, Section 7)
- [Me+](https://mobbin.com/screens/e3d6a34a-b9a7-40c2-bee2-04ae1790d8d9) shows "Your schedule is ready!" with a plan card, then **Add to my schedule / Help me edit it / Discard plan**.
- [Tiimo assistant](https://mobbin.com/screens/45a7dc11-a595-41d0-8069-dc06f3326e5a) asks one follow-up question, shows a preview card, repeats the task back in plain words, and only saves on "Create tasks (1)".
- [Structured AI](https://mobbin.com/screens/b9d89e7d-49f0-47bd-bcb1-2b8fe9007e0a) explains why in one sentence ("...so it doesn't overlap with your other plans") and offers Edit / Undo / Show plus an "AI may make mistakes" note.
- [Claude](https://mobbin.com/screens/3dee74bc-68cb-41f4-9a7c-ffed15d7ac9b) asks clarifying questions in a panel with numbered quick answers and a free-text option.

### 7. Snooze options show the exact time (F3 actions, F4)
- [ClickUp](https://mobbin.com/screens/05508dd8-4e90-4871-bba7-6151c342a847), [Outlook](https://mobbin.com/screens/946c0a3b-6b40-4070-8e80-805f3303c02d) and [Todoist](https://mobbin.com/screens/771b5c68-c1d3-4604-a1f4-27ad8f3ae7b2) use a short list (Later / This evening / Tomorrow / Next week / Custom) with **the actual time shown next to each option**.
- [Atoms](https://mobbin.com/screens/db1d5148-e5a6-4740-9903-1879d1a1ff8a) uses kind, guilt-free copy for snoozing.

### 8. A gentle evening, and progress that encourages (F5, Flow E, 2D)
- In the evening, [Joi](https://mobbin.com/screens/362e5a69-9886-49b8-be3e-a260377a8681)'s home screen changes to "Good evening, you have nothing left today".
- [Play](https://mobbin.com/screens/da35f1ea-4350-4b6e-90eb-7ac1c176c091) has a daily review with a count of completed tasks and a "How did today go?" note.
- [Numo](https://mobbin.com/screens/9ccb7deb-86a2-4246-a947-1c14810da55e) shows three big numbers (today / 7 days / 30 days). [Babbel](https://mobbin.com/screens/65435f22-30a8-440c-9868-8fb64d41c7e9) shows one row of days with a count under each.
- [Finch](https://mobbin.com/screens/9ecb7f36-b877-4095-afe1-8b876f9ee18f) uses a mascot speech bubble to make progress feel supportive rather than judgemental.

## Key Observations

- **The planners that feel calm hide the clock.** Tiimo and Structured put tasks into parts of the day, or into gaps with friendly copy, instead of an hour grid. Calendar grids ([Google Calendar](https://mobbin.com/screens/de584fbe-c445-4f67-a01c-bd0de1e17580), [Outlook](https://mobbin.com/screens/435d3aa8-4ff8-4bbb-9e9a-aa1a8852200f)) are mostly empty space and have nowhere to put flexible tasks. This supports the PRD's "Morning / Afternoon / Evening / Flexible" structure.
- **Good AI shows its work and waits.** The best assistants repeat back what they understood, give a one-line reason, and leave the final tap to the user. That matches the PRD rule that AI suggests and never takes over.
- **Exact times build trust.** Every good snooze sheet says *when* "Later" is. For a reminder product, users need to know exactly when the next nudge will come.
- **Notification permission is earned with examples.** The strongest screens show what a notification will actually say. Our version can show the real multi-stage sequence: "Start getting ready", "Oya, time to head out".

## UX Opportunities

1. **Show the reminder journey in onboarding.** No app on Mobbin explains reminders that happen in stages. A permission screen showing the 9:00, 9:30, 9:50 and 10:15 sequence explains our main difference and the reason to tap Allow, both at once.
2. **Wake-up and bedtime as bookends on My Day,** like Joi. The first screen already feels personal, and it gives the AI planner its available hours.
3. **Reminder stages as chips on the task** (the Evernote pattern). "1 hr before", "15 min before" and "Follow-up" become visible and removable, which covers "configurable reminders" without a settings screen.
4. **Carrying tasks to tomorrow was a gap in the research.** Nothing on Mobbin does it well, so we design it ourselves: a checklist of unfinished tasks, "Move selected to tomorrow", and the AI noting any clashes.
5. **Snooze presets that fit Nigerian routines:** "In 30 min", "After work (6 PM)", "This evening", "Tomorrow morning", "Pick a time", each showing its exact time.

## Recommendations

- **My Day (home):** greeting + date → one "needs attention" card (overdue or next up) → progress pill "4 of 7" → sections Anytime / Morning / Afternoon / Evening, each with its own "+" → collapsed "Done (n)". The assistant entry is a floating button with a mic beside it.
- **Plan:** the same sections, plus a "Plan my day" button. The AI result shows as a timeline preview with clash warnings inline ("These overlap") and three actions: **Use this plan / Edit / Start over**. Nothing is saved until the user taps Use.
- **Quick Add:** a bottom sheet with one field and a placeholder showing an example ("Transfer 20k to Chidi tomorrow 10am"). Details the AI picks up appear as editable chips (date, time, deadline, category, reminders). When the AI is unsure, show the Tiimo-style preview card and "Save task" instead of saving straight away.
- **Assistant:** chat with result cards, one-line reasons, and quick-reply chips for questions ("Morning or evening?").
- **Reminders:** in the app, a snooze/reschedule bottom sheet that shows exact times. On Android, the notification's action buttons are Done / Snooze / Reschedule, with tap opening View. Mobbin doesn't cover system notifications, so this follows Android's own templates.
- **Evening review:** a short stepped review (the Calm Sleep pattern): what you finished (celebrate) → what's left (checklist, move to tomorrow) → a first look at tomorrow → Done.
- **History:** three numbers (today / this week / this month), one row of days, and a short list of missed or rescheduled tasks. No charts beyond that.
- **Permission declined:** a dismissible home card plus an explanation screen with a button that opens system settings. The PRD requires this.

## Reusable Patterns

| Pattern | Use in | Reference |
|---|---|---|
| Two-row wake/bed time picker | Onboarding | [Joi](https://mobbin.com/flows/069c7f45-d1bc-4005-8a58-26fb3f31e292) |
| Check-in style choice cards | Onboarding, F5 | [stoic.](https://mobbin.com/flows/64fe4566-9666-4303-87a5-0c5905935890) |
| Benefit list + mock notification priming | Permission | [Klarna](https://mobbin.com/screens/ab40e9ef-1207-44fa-a1bc-9e084e2bc94f), [Strava](https://mobbin.com/screens/c43f3937-d7e3-4af8-9a56-1bb85e63a06d) |
| Parts-of-day sections with per-section "+" | My Day, Plan | [Tiimo](https://mobbin.com/screens/afc89c0c-ca6b-4739-b2cc-24cb31e9971c) |
| Inline "Tasks are overlapping" warning | Plan, F4 | [Structured](https://mobbin.com/screens/f87538a4-bf7c-46ac-80ed-061e9ee855a5) |
| Attention card above the list | My Day | [Asana](https://mobbin.com/screens/53b9bc89-e6fe-4844-8476-93e1ad99d0c5) |
| Single-field quick add sheet + chips | Quick Add | [Todoist](https://mobbin.com/screens/d73506db-d527-4084-a876-3cf7f1e037f7) |
| Removable reminder-stage chips | Task detail, F3 | [Evernote](https://mobbin.com/screens/d2272ad9-4551-4a28-8624-2406e9bfb949) |
| Plan card + Add / Edit / Discard | AI Planner | [Me+](https://mobbin.com/screens/e3d6a34a-b9a7-40c2-bee2-04ae1790d8d9) |
| Preview card before "Create tasks (n)" | Assistant | [Tiimo](https://mobbin.com/screens/45a7dc11-a595-41d0-8069-dc06f3326e5a) |
| Clarifying question with quick answers | Assistant | [Claude](https://mobbin.com/screens/3dee74bc-68cb-41f4-9a7c-ffed15d7ac9b) |
| Snooze list with exact times | Reminders, F4 | [ClickUp](https://mobbin.com/screens/05508dd8-4e90-4871-bba7-6151c342a847), [Outlook](https://mobbin.com/screens/946c0a3b-6b40-4070-8e80-805f3303c02d) |
| Home screen that changes in the evening | My Day, F5 | [Joi](https://mobbin.com/screens/362e5a69-9886-49b8-be3e-a260377a8681) |
| Enable-reminders recovery card | My Day | [Tiimo](https://mobbin.com/screens/5bfa8bc1-5a03-4942-96a9-b1faead841cd) |
| Three-number progress summary | History | [Numo](https://mobbin.com/screens/9ccb7deb-86a2-4246-a947-1c14810da55e) |
