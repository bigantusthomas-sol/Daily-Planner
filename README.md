# Oya: Android front end

This is the front end only, built in Kotlin, Jetpack Compose and Material 3. It follows the V2 (Airbnb-style) designs.

All data is held in memory in `OyaViewModel`, so it resets when the app restarts. The assistant is mocked: a few regexes in `MockParser` stand in for the AI service. Nothing is wired up yet to Room, AlarmManager, WorkManager or Supabase.

## Run it

1. Install **Android Studio**, Ladybug (2024.2) or newer.
2. Open it, choose **File → Open**, and select this folder (`Daily planner`).
3. Let Gradle sync. It downloads Gradle 8.10.2, AGP 8.7.3 and Kotlin 2.1.0.
   - If Studio says the Gradle wrapper is missing, accept its offer to create it, or run `gradle wrapper` once.
4. Start an emulator (API 26+) or plug in a phone, then press **Run ▶**.

## Screens and how to reach them

| Screen | How to get there |
|---|---|
| Welcome, Setup, Check-ins, Reminders | First launch (onboarding) |
| My Day | After onboarding, or the **My Day** tab |
| New task (Quick Add) | Tap "What do you need to do?" on My Day |
| Assistant (several tasks at once) | **Assistant** tab, or the "Let the Assistant split them" link in Quick Add |
| Plan my day, then Suggested plan | **Plan** tab, then "Suggest a plan" |
| Reminder on the lock screen, plus Snooze sheet | Tap any task row on My Day (tapping the circle ticks it) |
| Follow-up "How did it go?" | Reminder → **Reschedule**, or Snooze → "Move to another day" |
| History | **History** tab |

## Where things live

```
app/src/main/java/com/oya/planner/
  MainActivity.kt
  data/        Models.kt, MockParser.kt, OyaViewModel.kt   (mock state + fake "AI")
  ui/OyaApp.kt                                            (navigation)
  ui/theme/    Theme.kt                                   (V2 colour + type tokens)
  ui/components/Components.kt                             (buttons, chips, tab bar, footer…)
  ui/screens/  Onboarding, MyDay(+History), QuickAdd, Assistant, Plan, Reminder screens
```

## Font

The app bundles two open-licence (SIL OFL) fonts from Google Fonts in `app/src/main/res/font/`, wired up in `ui/theme/Theme.kt`:

- **Bricolage Grotesque** (Bold, ExtraBold; display cut): times, counts and headlines.
- **Plus Jakarta Sans** (Regular, Medium, SemiBold, Bold): everything else.

The lock-screen preview clock uses the phone's own font on purpose, because the phone draws that clock, not Oya.

## Web prototype (Vercel)

`web/` is a working web version of the app in plain HTML, CSS and JavaScript, with no build step. Every screen works: onboarding, My Day, Quick add (it reads things like "Transfer 20k to Chidi tomorrow before 5pm"), the Assistant (it splits a message into tasks and asks about missing times), Plan my day, History, and the reminder, snooze and follow-up flow. What you add is kept in the browser's local storage, and "Reset the demo" clears it. Fonts and icons are bundled in `web/fonts/`, so nothing loads from other sites. On a computer the app sits in a phone frame with a "Jump to" menu; on a phone it runs full screen.

`vercel.json` tells Vercel to serve the `web/` folder as a static site, with no build step. To deploy: on vercel.com choose **Add New → Project**, import this GitHub repo and click **Deploy**. Each push to `main` redeploys it.
