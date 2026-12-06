# Mobbin research notes (raw, per batch)

Platform searched: iOS (Mobbin has no Android); patterns adapted to Android/Material.

## Batch 1: Onboarding + notification permission priming

- Joi onboarding (https://mobbin.com/flows/069c7f45-d1bc-4005-8a58-26fb3f31e292): 12 screens. Welcome = one-line promise ("Tasks, meetings and habits in one timeline") + Get started + Skip. Step 1 "Set your wake-up and wind-down hours": two rows, each with a tappable time chip (8:00 AM / 10:00 PM). Step 4 habit chips (multi-select, skippable). Lands on a day timeline bracketed by "Wake up 8:00 AM" and "Wind down 10:00 PM" anchors, week strip on top, centre + button. Onboarding answers become the visible shape of the day.
- Structured onboarding (https://mobbin.com/flows/88def011-f342-45ad-9597-764a72338f2d): 20 screens, progress bar + Skip on every step. "When did you wake up?" scroll wheel with warm illustration. Then walks the user through creating a first task (duration chips 15m/30/45/1h/1.5h, colour) with a live preview card of the task. Ends with Free vs Pro comparison (Structured AI, recurring tasks, custom notifications are Pro).
- stoic. check-in setup (https://mobbin.com/flows/64fe4566-9666-4303-87a5-0c5905935890): "Find your check-in style": two big selectable cards, "One daily check-in" vs "Morning & Evening check-ins". CTA "Continue with 2 Check-Ins", reassurance "You can change that anytime!". Home then shows Morning Preparation / Evening Reflection cards side by side with Begin.
- Google Health (Fitbit) sleep schedule (https://mobbin.com/flows/aad8d760-3909-4fe2-aa2e-94b870fd333e): hours/minutes with +/- steppers and a plain sentence of feedback under it ("This is a healthy duration goal").

Permission priming screens:
- Klarna (https://mobbin.com/screens/ab40e9ef-1207-44fa-a1bc-9e084e2bc94f): mock notification card + list of specific notification types, each icon + title + one-line benefit ("When your payment is due - Never miss a payment"). Get notified / Skip for now.
- Affirm (https://mobbin.com/screens/c797ee4d-1c25-4e77-b592-9f6732e5725a): "Choose to allow notifications on the next screen" + bullet list + "update any time in Settings".
- Strava (https://mobbin.com/screens/c43f3937-d7e3-4af8-9a56-1bb85e63a06d): realistic mock notification + "Make sure you select Allow on the next step".
- Best Buy (https://mobbin.com/screens/cc5cf14d-eec5-472f-99bd-b793fd3b9cad): "Step 1 of 2", mock notifications on a phone, CTA "Continue to notification permissions" (sets expectation of the system dialog).
- Luma (https://mobbin.com/screens/f8b9c208-0980-466d-a9f3-696fb4cd6876): stacked mock notifications showing real-looking content.
- Cash App (https://mobbin.com/screens/be5cd190-352d-4597-a544-31cb00eeea3a): minimal, Skip / Turn on, "You can turn them off anytime".
- Wysa (https://mobbin.com/screens/ff59c484-845f-4eb0-a383-8be9c465b5fc): ties notifications to "reminders to check in".

## Batch 2: My Day dashboard + Plan timeline

- Tiimo Today (https://mobbin.com/screens/82a74fbd-c1f2-4734-8c99-9c0f17b15d65, https://mobbin.com/screens/afc89c0c-ca6b-4739-b2cc-24cb31e9971c): almost exactly the PRD's Plan structure. Collapsible sections ANYTIME / MORNING / DAY(afternoon) / EVENING, each with a count and a "+" to add straight into that part of the day. Empty sections show a dashed placeholder with friendly copy ("Anytime today works", "End the day your way"). Small "0 / 8" progress pill top-left. Big serif day name + date, prev/next arrows. Mascot floating bottom-right (assistant entry). Bottom tabs: To-do / Today / Focus / Me.
- Structured timeline (https://mobbin.com/screens/574482d9-3640-4553-805e-944f11f27428, https://mobbin.com/screens/f87538a4-bf7c-46ac-80ed-061e9ee855a5): vertical timeline, pill height = duration, time range + duration "(15 min)". Gaps between tasks get friendly text ("A well-deserved break", "Brief calm for 21m, then go!", "A window: 5h 30m of potential"). Conflicts flagged inline: "Tasks are overlapping" in accent colour with the two pills merged. "Use 4h 55m, task approaching" countdown. Week strip with coloured dots per day. Tabs: Inbox / Timeline / AI / Settings, + FAB.
- Asana home (https://mobbin.com/screens/53b9bc89-e6fe-4844-8476-93e1ad99d0c5): "Good morning, Sam" greeting + date, a dismissible "A task is due in 3 days" attention card with a single View task CTA above the task list. Due labels on the right (Today in green).
- ClickUp My Work (https://mobbin.com/screens/ecb1790e-e9b8-494c-8022-224b41476d34): "Overdue 2 items" as the first chip in the date strip, overdue section below today in red; time chips per task.
- Liven To-do (https://mobbin.com/screens/830acd26-9c41-4a51-a754-0ce158b73563): "3 of 4 completed" counter, completed items struck through but stay in place, category colour bar on each card's left edge.
- Insight Timer (https://mobbin.com/screens/71782ac6-9f21-4620-8cc7-e1d53c6f57c0): "0 / 1 complete" as the heading; recurrence shown under title ("Every week on Thu"); snackbar "Activity added - View" after save.
- Numo (https://mobbin.com/screens/f1d52f25-13aa-4392-a12f-87e3b19d52dd): category filter chips, time on right, mic button beside + FAB (voice capture).
- Superlist (https://mobbin.com/screens/3e9c7d4b-c7cc-4251-bbb3-4aea6b29d40d): "New task" pill + voice button at the bottom (thumb zone).
- Me+ (https://mobbin.com/screens/bad3ad4f-aae7-4160-94b9-6269434e41eb): "Anytime" label vs "10:00 AM - 12:00 PM" on cards: time-less tasks are first-class.
- Amie (https://mobbin.com/screens/99497487-ddd7-4ed5-a523-37ff062e1d9a): top half calendar, bottom sheet of lists with counts (Work 4, Personal 2, Family 1): categories as navigation.
- Calendar grids (Google Calendar, Outlook, Toggl) are too dense for this audience: hour grids leave empty space and hide flexible tasks. Tiimo/Structured approach fits better.

## Batch 3: Quick add (natural language) + AI planner

Quick add:
- Todoist quick add sheet (https://mobbin.com/screens/d73506db-d527-4084-a876-3cf7f1e037f7): bottom sheet over the list, one text field with an example placeholder ("e.g., Organize family photos Sunday p3"), a row of chips under it (Deadline, Priority, Reminders "2", more), project picker, big DICTATE mic. Parsing happens in the same field: no separate form.
- Todoist voice capture (https://mobbin.com/screens/a3bcf07b-20f0-4cc1-8938-16f1b5035a14): "Listening... Say everything you need to get done." Each parsed task appears as a card at the top as you speak, with date chip in green ("Today 10:00 PM"). Pause + tick to confirm.
- Evernote tasks (https://mobbin.com/screens/d2272ad9-4551-4a28-8624-2406e9bfb949): parsed details become removable chips under the task ("Due 6 Nov at 10.00", "1 hour before", "At due time"). Each reminder stage is its own chip with an x. Strong model for showing multi-stage reminders.
- Tiimo assistant (https://mobbin.com/screens/45a7dc11-a595-41d0-8069-dc06f3326e5a): conversational add. Assistant asks one follow-up ("What would you like the task to be called?"), shows a task card preview, restates in plain words ("...will take about 30 minutes"), then a "Create tasks (1)" button. Nothing saved until confirmed. Input "Ask anything" + language pill + Speak.
- Structured AI entry (https://mobbin.com/screens/ba22f03f-6ce9-4bbb-be66-1b0b01e7a049): "Hi there! What tasks are on your agenda?" + example prompt cards above the input ("Bake banana bread", "Breakdown...") + mic. Examples teach what to type.
- Apple Reminders (https://mobbin.com/screens/38267c18-dcc0-4510-93be-36b7060dcbd6): classic manual form with toggles for Date / Time / Urgent: the fallback manual path.

AI planner / assistant output:
- Me+ chat (https://mobbin.com/screens/e3d6a34a-b9a7-40c2-bee2-04ae1790d8d9): "Your schedule is ready!" plan card (time range, title, sub-items, recurrence text) followed by three stacked choices: "Add to my schedule" / "Help me edit it" / "Discard plan". Exactly the accept/edit/reject the PRD asks for.
- Structured AI (https://mobbin.com/screens/b9d89e7d-49f0-47bd-bcb1-2b8fe9007e0a): explains its reasoning in one sentence ("...late morning, so it doesn't overlap with your other plans"), created-task card with Edit / Undo / Show buttons, disclaimer "The AI may make mistakes...", thumbs up/down. Note: Structured saves first then offers Undo; PRD prefers confirm-before-save when uncertain.
- TikTok Tako (https://mobbin.com/screens/0682a6c3-4c22-47a3-a82f-ee71fa386d29): restates the result in a sentence, "Scheduled task" card, then suggested follow-up chips ("What if I miss the time?").
- Bevel (https://mobbin.com/screens/917eb5ec-cbe1-4074-82bd-3a8ff7a64055): result card "Hydration Check-in - Every day at 2:00 PM" + friendly confirmation "I've got you covered".
- Saturn Calendar (https://mobbin.com/screens/f04c00a1-1105-4a3c-8d65-b1ef74b7e731): event card with editable date / start / end pills inside the chat; tooltip nudges voice ("Describe a typical week out loud!").
- Claude (https://mobbin.com/screens/3dee74bc-68cb-41f4-9a7c-ffed15d7ac9b): clarifying question as a bottom panel with numbered quick answers + free-text option, "2 of 2" pager. Good model for when the AI is unsure (TC-02 uncertainty).
- Google Health coach (https://mobbin.com/screens/78fbb87b-30d5-4e0b-8957-00bede5f3320): ends plan with "Does this look good to you?" + chips "Looks good" / "I want to change something".

## Batch 4: Snooze / reschedule, end-of-day review, history

Snooze / reschedule sheets:
- ClickUp (https://mobbin.com/screens/05508dd8-4e90-4871-bba7-6151c342a847): overdue banner on the task ("Task is overdue. Due date was Nov 8 9:05 PM") + snooze bottom sheet: Later (in 2 hours) / Tomorrow (Sat, 8:00 AM) / Next week / Custom date & time. The exact resolved time is shown on the right of every option.
- Microsoft Outlook (https://mobbin.com/screens/946c0a3b-6b40-4070-8e80-805f3303c02d): Later Today / This Evening / This Weekend / Next Week / Choose a Time, each with icon + resolved time. "This Evening" fits Nigerian errands well ("after work").
- Todoist reminders (https://mobbin.com/screens/771b5c68-c1d3-4604-a1f4-27ad8f3ae7b2): "Suggestions" group (In 5 minutes / Later / Tomorrow / Next week) + Custom Date & Time.
- Linear (https://mobbin.com/screens/71e64165-edeb-4ae5-a51c-f7776c8e5629): same pattern, very compact.
- Atoms (https://mobbin.com/screens/db1d5148-e5a6-4740-9903-1879d1a1ff8a): radio list + explicit Confirm/Cancel, kind copy ("Take a break from this habit and return... when ready"). Good tone for the "No worries, should we move this?" moment.
- Craft (https://mobbin.com/screens/c5db6773-9062-4e60-9723-48cc4a9d63e9): "Remind me" menu: 20 min / 1 hour / 3 hours / Tomorrow / Next week / Custom.

End-of-day:
- Joi evening state (https://mobbin.com/screens/362e5a69-9886-49b8-be3e-a260377a8681): home switches to a dark "Good evening, You have nothing left today." header. The home screen itself changes with time of day.
- Tiimo (https://mobbin.com/screens/5bfa8bc1-5a03-4942-96a9-b1faead841cd): "1h 25m -> Time left of day" line before bedtime, DONE (7) collapsed section at the bottom, dismissible "Enable reminders" card on home when notifications are off (recovery for denied permission).
- Play daily review (https://mobbin.com/screens/da35f1ea-4350-4b6e-90eb-7ac1c176c091): "Daily Review - Today, Tue 20 Jan", completed count ring, "How did today go?" note + thumbs.
- Calm Sleep (https://mobbin.com/screens/743d7cb0-c976-4712-bc3c-a52534608271): full-screen stepped review ("Let's take a look at how last night went"), progress bar, breakdown, Next. Model for a stepped evening review.
- Amie (https://mobbin.com/screens/a4ea2bef-dcfe-4b67-89c6-2766e5376383): "Hide 2 done": completed items collapse under the open ones.
- Gap: no strong "carry unfinished to tomorrow" checklist found; we design this ourselves (checkbox list of unfinished + "Move selected to tomorrow").

History / progress:
- Todoist productivity (https://mobbin.com/screens/e9a360e1-5dc6-4efd-a0dd-d9de9ee94a9f): Daily / Weekly tabs, "2/30 tasks" weekly goal with ring, weekly streak, last-4-weeks bars. Kind copy ("Big things happen one task at a time").
- Numo (https://mobbin.com/screens/9ccb7deb-86a2-4246-a947-1c14810da55e): three big numbers (17 last 30 days / 17 last 7 days / 9 today) + calendar heatmap. Simplest readable summary.
- Babbel weekly summary (https://mobbin.com/screens/65435f22-30a8-440c-9868-8fb64d41c7e9): M-S row with counts under each day, weekly goal bar. Very light.
- Finch (https://mobbin.com/screens/9ecb7f36-b877-4095-afe1-8b876f9ee18f): mascot speech bubble ("Let's do one thing at a time"), weekly dots, milestone track. Shows how a character makes progress feel supportive, not judgemental.
- Google Health (https://mobbin.com/screens/70651531-4dc1-4c05-a8a3-551812c90f2b): "This week" list of days with totals: a plain list works.
- Note: Mobbin captures in-app screens, not OS notification shades, so the Android notification layout (action buttons Done / Snooze / Reschedule) follows Android's own notification templates, not these references.
