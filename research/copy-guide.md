# Oya copy guide

## Why the copy felt out of sync

An audit of every string in the app found these problems:

1. **Three different speakers.** The app said "I'll plan your day", then "Should **we** move it?", and also talked about itself as "Oya" (for example "Oya, quick one").
2. **Uneven Nigerian flavour.** Most screens are plain English, then a full Pidgin line appears without warning ("Day don finish"). "No wahala" was used for postponing, for skipping *and* for finishing a plan.
3. **"Oya" in too many places.** Four different notification openers ("Oya, time to get ready / don't forget this one / quick one / start heading out"). That made the word feel random rather than like a signature.
4. **The four reminder stages had no fixed names.** They appeared as "Heads up / Time to go / Final / Follow-up" in one place, "prepare / act / final" in another, and "Heads up" was also the label on the plan clash card.
5. **Times written several ways:** "Due 5 PM", "due by 5:00 PM", "9:35", "Keep at 1:00".
6. **Two words for one action:** "Done, sorted" vs "Done" vs "Mark as done" vs "Ticked off".

## References (Mobbin, iOS)

- **Snooze sheets:** each option is a short label with the exact time beside it.
  - [Todoist](https://mobbin.com/screens/771b5c68-c1d3-4604-a1f4-27ad8f3ae7b2?utm_source=claude-code&utm_medium=ai-assistant&utm_source_platform=mcp): "In 5 minutes · 10:48 AM"
  - [Outlook](https://mobbin.com/screens/946c0a3b-6b40-4070-8e80-805f3303c02d?utm_source=claude-code&utm_medium=ai-assistant&utm_source_platform=mcp): "This Evening · 6:00 PM"
  - [ClickUp](https://mobbin.com/screens/05508dd8-4e90-4871-bba7-6151c342a847?utm_source=claude-code&utm_medium=ai-assistant&utm_source_platform=mcp): "Tomorrow · Sat, 8:00 AM"
- **AI planners say what they did, and why.**
  - [Structured](https://mobbin.com/screens/b9d89e7d-49f0-47bd-bcb1-2b8fe9007e0a?utm_source=claude-code&utm_medium=ai-assistant&utm_source_platform=mcp): "I've scheduled time for you to bake … so it doesn't overlap with your other plans."
  - [Bevel](https://mobbin.com/screens/917eb5ec-cbe1-4074-82bd-3a8ff7a64055?utm_source=claude-code&utm_medium=ai-assistant&utm_source_platform=mcp): "I've scheduled a daily check-in for 2:00 PM".
  - [Me+](https://mobbin.com/screens/e3d6a34a-b9a7-40c2-bee2-04ae1790d8d9?utm_source=claude-code&utm_medium=ai-assistant&utm_source_platform=mcp): buttons name the result ("Add to my schedule", "Help me edit it").
  - [Tiimo](https://mobbin.com/screens/45a7dc11-a595-41d0-8069-dc06f3326e5a?utm_source=claude-code&utm_medium=ai-assistant&utm_source_platform=mcp): the count is in the button ("Create tasks (1)").
- **Empty states:** a headline, one line, and a next step.
  - [Liven](https://mobbin.com/screens/8c1170b5-7b82-49e9-9683-7c239f9322b6?utm_source=claude-code&utm_medium=ai-assistant&utm_source_platform=mcp): "Good day starts with a plan"
  - [Evernote](https://mobbin.com/screens/9e3fbaf7-2ec1-4505-9627-fa76cef34e92?utm_source=claude-code&utm_medium=ai-assistant&utm_source_platform=mcp): "Create your first task" with a button
- **Today headers:** a greeting, then where you stand.
  - [Joi](https://mobbin.com/screens/362e5a69-9886-49b8-be3e-a260377a8681?utm_source=claude-code&utm_medium=ai-assistant&utm_source_platform=mcp): "Good evening, You have nothing left today."
  - [Insight Timer](https://mobbin.com/screens/71782ac6-9f21-4620-8cc7-e1d53c6f57c0?utm_source=claude-code&utm_medium=ai-assistant&utm_source_platform=mcp): "0 / 1 complete"

## Voice rules

1. **Oya speaks as "I". The user is "you".** Never "we", and Oya never refers to itself by name in sentences.
2. **Plain, warm English, in short sentences** of one idea each. No full Pidgin sentences.
3. **Nigerian flavour, in two fixed places only:**
   - **"Oya"** opens the My Day greeting and the *time to go* reminder. Nowhere else.
   - **"No wahala"** is said only when the user postpones or skips something. It reassures them that changing plans is fine.
4. **Tell people what happened, and why it matters to them:** "Your fixed times haven't moved", "Snoozing only moves the reminder."
5. **Buttons are a verb plus an object, and name the result:** "Add task", "Save 3 tasks", "Use this plan", "Move to 11:30 AM tomorrow". Use sentence case everywhere.
6. **Praise once, briefly:** "Nice one." on completing a task. No exclamation marks except "Let's go!".
7. **One word per action:** finishing a task is always **Done**, and a skipped task is **Skip it**.

## Fixed terms

| Thing | Always say |
|---|---|
| Time | `5:00 PM` (hours, minutes, AM/PM). Never "5 PM" or "9:35" alone. |
| Reminder stage 1 (prepare) | **Heads-up**: "Coming up: Doctor's appointment at 10:00 AM" |
| Reminder stage 2 (act) | **Time to go**: "Oya, time to head out" / "Oya, time to start" |
| Reminder stage 3 (final) | **Last call**: "10 minutes to go" |
| Reminder stage 4 (follow-up) | **Check-in**: "How did it go?" |
| Gap between plan items | Time between tasks |
| Items in a list | tasks (not "things") |
| Plan conflict | Clash (not "Heads up") |

## Copy sheet (what changed)

The app and the V2 canvas now use the same words. Where the canvas already followed the rules, its wording was kept and copied into the app.

| Where | Before | After |
|---|---|---|
| Setup info box | Your planning window is 16½ hours. I won't plan anything or send reminders outside it. | That's 16½ hours to plan in. I'll stay quiet outside those hours. |
| Check-ins subtitle | Short check-ins to keep your day on track. Change them anytime. | Short nudges to plan, review and sort what's left. Turn on the ones that suit you. |
| Check-in row | Midday check | Midday check-in |
| Morning preview | Good morning, Tolu! What are we getting done today? | Good morning, Tolu. You have 5 tasks today. Want me to plan them? |
| Evening preview | Day don finish. 4 of 7 sorted. Let's move the rest to tomorrow? | Evening, Tolu. One task is left. Want to move it to tomorrow? |
| Reminders body | Not one buzz at the last minute. I'll nudge you early, when it's time to act, and check in after. | Not one alarm at the last minute. A few nudges, timed so you can actually make it. |
| Reminder sequence | Start getting ready / Oya, time to start heading out / Starts in 10 minutes / How did it go? Still need this? | Heads-up: start getting ready / Oya, time to head out / Last call: starts in 10 minutes / Check-in: how did it go? |
| Plan clash text (canvas) | … is during work. Fine if you'll pay on your phone? | … is during work. Move it to your lunch break? |
| Assistant reply (canvas) | Got it. I found 3 things. | Got it. I found 3 tasks. One quick question before I save them. |
| Follow-up skip (canvas) | Skip it, I'll sort it myself | Skip it |
| My Day badge | Due 5 PM | Due 5:00 PM |
| Yesterday card | Do it today | Move to today |
| Empty day | Nothing here yet. / Tap "What do you need to do?" to add something. | Your day is clear / Add a task, or ask me to plan your day. |
| All done | All done. Enjoy your evening! | All done for today. Nice one. |
| Tomorrow header | 3 things lined up for tomorrow. | 3 tasks lined up for tomorrow. |
| Quick Add split link | Sounds like a few things. Let the Assistant split them | That sounds like a few tasks. Split them up |
| Quick Add footer | Clear all | Clear |
| Reminder summary | 3 reminders: 9:00 AM to prepare, 9:30 AM to act, 9:50 AM final | 3 reminders: heads-up at 9:00 AM, time to go at 9:30 AM, last call at 9:50 AM |
| Assistant subtitle | Say it how you'd say it. I'll sort it out. | Tell me everything in one go. I'll turn it into tasks. |
| Assistant reply | Got it. I found 3 things. Check them before I save. | Got it. I found 3 tasks. Check them, then save. |
| Assistant no match | Hmm, I couldn't find a task in that. Try again? | I couldn't find a task in that. Try saying what you need to do and when. |
| Time question hint | I'll set the reminders around it. | I'll time your reminders around it. |
| Plan row | Breathing room / Gap between things | Breathing room / Time between tasks |
| Plan subtitle | 15 minutes between things. Nothing fixed was moved. | 15 minutes between tasks. Your fixed times haven't moved. |
| Plan clash label | Heads up | Clash |
| Plan clash text | … is during work. Do it at lunch instead? | … is during work. Move it to your lunch break? |
| Plan clash buttons | Keep at 1:00 / Lunch, 12:30 | Keep at 1:00 PM / Move to 12:30 PM |
| Plan toast | No wahala. Your day is set. | Your day is planned. |
| Notification title | Oya, time to get ready / don't forget this one / quick one / start heading out | Oya, time to head out (for errands or health) · Oya, time to start (everything else) |
| Notification body | You've got 30 minutes. | You have 30 minutes. |
| Older notification | Heads up: Doctor's appointment at 10:00 AM | Coming up: Doctor's appointment at 10:00 AM |
| Snooze times | 9:35 | 9:35 AM |
| Snooze toast | Okay, I'll remind you at 9:35 AM | Okay. I'll remind you again at 9:35 AM. |
| Done toast | Nice one! Ticked off. | Nice one. Marked as done. |
| Follow-up choice | Done, sorted | Done |
| Follow-up prompt | No worries. Should we move it? | No wahala. Want me to move it? |
| Free slot note | Suggested · nothing else then | Suggested · you're free then |
| Skip note | I'll keep it in History | It stays in your History |
| History empty | Nothing ticked off yet. | Nothing done yet today. |
