# FitStreak V2 — Move More. Stay Active. Build Your Streak.

**FitStreak V2** is a complete, offline-first Android fitness and activity tracking application built with **Kotlin and Jetpack Compose** for the **IAIB 2026 Student Hackathon**.

---

## Problem Statement & Solution

**Problem:** Many fitness trackers require accounts, cloud servers, subscriptions, or invasive telemetry before users can build a simple daily movement routine.

**Solution:** FitStreak V2 delivers a deep-navy, purple-and-blue glassmorphic fitness dashboard that runs 100% locally on Android phones and tablets—no login, no servers, and no API keys. Users log activities in seconds, visualize their rolling 7-day movement analytics, receive calendar-accurate inactivity and goal alerts, earn persisted achievement badges, and export records as CSV anytime.

---

## Mandatory Features (F1 – F6)

- **F1 — Add Activity:** Interactive entry form with Material 3 DatePicker + quick presets (`Today`, `Yesterday`, `2 Days Ago`), 8 categories (`Walking`, `Running`, `Cycling`, `Sports`, `Dancing`, `Yoga`, `Gym`, `Other`), strict positive whole-number active minutes validation, post-activity energy rating (`1–5`), rejection of impossible and future dates, and instant success feedback.
- **F2 — Saved History:** On-device Room SQLite persistence sorted newest-first across app restarts, with a custom empty-state illustration and one-tap fictional demo data loader.
- **F3 — Edit & Delete:** Inline editing of date, category, name, minutes, and energy rating, delete confirmation dialogs, and immediate recalculation of all dashboard totals, charts, streaks, and alerts.
- **F4 — Filter & Search:** Live search by activity name or category, category chips, inclusive start/end date range filters, invalid-range detection, and one-tap Clear Filters.
- **F5 — Goal & Dashboard:** Configurable weekly active-minute goal (default `300` min) stored in Jetpack DataStore, animated progress bar, completion percentage, remaining minutes, and 10 live dashboard analytics cards.
- **F6 — Smart Alerts:** Local-calendar-date alert engine:
  - Displays `"No activity logged for 3 days. Time to move!"` when zero activities exist in the 3-day calendar window (`today - 2` through `today`).
  - Displays dynamic remaining minutes (`"You're X minutes short of this week's goal."`) or a congratulatory message when the goal is completed.

---

## V2 Advanced Analytics & Bonus Features

- **10 Dashboard Analytics Components:** Weekly Activity Bar Chart (all 7 calendar days), Activity Category Doughnut Chart, Weekly Goal Progress Bar, Total Active Minutes, Unique Active Days, Average Minutes per Active Day, Consecutive-Day Activity Streak, Recent Five Activity Records, Remaining Weekly Goal Minutes, and Weekly Achievement Status.
- **Persisted Achievement Badges:** `First Activity`, `3-Day Streak`, `7-Day Streak`, and `Weekly Goal Achieved`, persisted with unlock dates in DataStore Preferences.
- **Movement Timer:** Live Start / Pause / Reset timer with one-tap **Log** prefill into Add Activity.
- **Personal Milestones:** Lifetime active minutes progress bar toward milestone tiers (`100`, `300`, `600`, `1000`, `2000`, `5000` min), longest session, average energy, and category variety.
- **Weekly Activity Summary & Actionable Suggestions:** Personalized movement tips with one-tap **Try** shortcuts that prefill the Add Activity form.

---

## Tech Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose + Material Design 3
- **Navigation:** Navigation Compose (`FitStreakApp` with mobile bottom bar below `600dp` and collapsible left sidebar at `600dp+`)
- **Local Persistence:** AndroidX Room (SQLite) + Jetpack DataStore Preferences
- **Charts & Graphics:** Custom Jetpack Compose `Canvas` 7-day bar chart (with tap inspection) and category doughnut chart (responsive layout down to `320dp`)
- **Typography:** Bundled local Google Fonts (`Space Grotesk`, `Plus Jakarta Sans`, `JetBrains Mono`)
- **Testing & Linting:** JUnit 4, Android Lint, Robolectric

---

## Installation, Build & Deployment

```bash
# Run core domain, validation, filter, alert, and CSV unit tests
./gradlew :app:testDebugUnitTest --tests "com.example.FitStreakLogicTest" --tests "com.example.ExampleUnitTest"

# Run Android Lint verification
./gradlew lint

# Build debug APK
./gradlew :app:assembleDebug

# Build release Android App Bundle (AAB)
./gradlew :app:bundleRelease
```

- **APK Output:** `app/build/outputs/apk/debug/app-debug.apk`
- **Preview:** Run the `:app` target in AI Studio's Streaming Android Emulator or Android Studio on phone (`320dp+`) and tablet (`600dp+`) form factors.
- **GitHub Publishing:**
  ```bash
  git init
  git add .
  git commit -m "FitStreak V2 IAIB 2026 release"
  git branch -M main
  git remote add origin https://github.com/<your-username>/fitstreak-android.git
  git push -u origin main
  ```

---

## Quality Assurance Status

- **Verified by Execution:**
  - `FitStreakLogicTest` & `ExampleUnitTest` (`./gradlew :app:testDebugUnitTest --tests "com.example.FitStreakLogicTest" --tests "com.example.ExampleUnitTest"`): Passed — covers valid/invalid activity validation, edit/delete recalculation, `HistoryFilterEngine` combined filters, `ActivityEntity` round-trip serialization, 7-day rolling window & unique active days, goal progress, 3-day inactivity alerts, remaining-minute alerts, streaks/persisted badges, and CSV export.
  - Debug APK Compilation (`compile_applet`): Passed.
  - Android Lint (`./gradlew lint`): Passed.
- **Environment Notes:**
  - `ExampleRobolectricTest` requires downloading `org.robolectric:android-all-instrumented` over the network, which is unavailable in the offline build container.
  - FitStreak is implemented as a native Android (Kotlin + Jetpack Compose) APK rather than a browser PWA, so browser refresh and web service-worker installation do not apply.

---

## Privacy & Local Storage

FitStreak requires **no account, no login, no server, and no API keys**. All activity records are stored locally on-device in Room SQLite (`fitstreak_db`), and weekly goals and unlocked achievement badges are stored in DataStore Preferences (`fitstreak_preferences`). Users can export records to CSV or clear all stored data anytime from **Settings**.
