# 2027 Planner — Android app

Offline-first native Android app (Kotlin + Jetpack Compose + Material 3 + Room).
Your goals, habits, palette and trackers are preloaded. Everything is stored locally
on the device — no login, no account, no internet needed.

## What's inside

- **Home** — greeting, date, daily-habit progress ring, XP/level, day streak, this-week
  targets, achievements, daily quote, quick links.
- **Habits** — the 9 preloaded habits. Daily habits are a daily checkbox; weekly habits
  (gym ×4, technical learning ×5, calls ×4) track a weekly target and are **not** marked
  as daily failures. Add / edit / delete habits.
- **Goals** — all your goals grouped by category (Fitness, Academics, Technical Skills,
  Personal Development, Financial, Relationships & Experiences). Add, edit, complete, delete.
- **Progress** — last-7-day bars, 5-week completion heatmap, streak, XP, goals meter, badges.
- **More → Academics** — subjects per semester, CAT/FAT/assignment/attendance, estimated
  grade % and an A-grade indicator.
- **More → Fitness** — log sets (exercise/sets/reps/weight), body-weight trend, personal records.
- **More → Technical skills** — C++, Python, Java, Electronics, Embedded Systems with hours,
  topics, projects, milestone and progress.
- **More → Finance** — income/expense entries, monthly totals, savings, spending by category.
- **More → Journal** — daily reflection (what went well / to improve / tomorrow's priorities)
  plus mood; past entries listed.
- **More → Settings** — light / dark / system theme, daily + weekly reminders (WorkManager).

Gamification: XP (+10 per check-in), levels (100 XP each), streaks, and achievement badges.

## Colours

Navy `#172554`, Sage `#789581`, Warm Ivory `#E8E5DC`, Muted Gold `#C6A56B`, Charcoal `#333B46`.

## Build the APK (Android Studio — easiest)

1. Install **Android Studio** (Koala / Ladybug or newer). On first run let it install the
   **Android SDK (API 34)**.
2. **File → Open** and select this `planner2027-android` folder.
3. Let Gradle sync finish. It will download Gradle 8.7 and the dependencies
   (needs internet the first time). If it asks about the Android SDK location, accept the default.
4. Plug in your phone with **USB debugging** on (or use an emulator), then press **Run ▶**.
   - To get a shareable file instead: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
     The debug APK lands in `app/build/outputs/apk/debug/app-debug.apk`.
5. Copy `app-debug.apk` to your phone and open it. Allow **Install from unknown sources**
   when prompted. Done — no keystore or signing needed for a debug APK.

### Command line (optional)
If you prefer the terminal, first generate the wrapper once:
```
gradle wrapper --gradle-version 8.7
./gradlew assembleDebug        # Windows: gradlew.bat assembleDebug
```
(Android Studio does the equivalent automatically, so you can skip this.)

## Version matrix (already pinned)

- Android Gradle Plugin 8.5.2, Gradle 8.7
- Kotlin 2.0.20 + Compose compiler plugin
- Compose BOM 2024.09.02, Material 3
- Room 2.6.1 (KSP), DataStore 1.1.1, WorkManager 2.9.1
- minSdk 26, compile/target 34, JDK 17

## Notes

- All data is on-device (Room + DataStore). Uninstalling clears it.
- The academic overall-% is an estimate (CAT1 15, CAT2 15, Assignment 10, FAT 60) — adjust
  the weighting in `ui/screens/Academics.kt` (`overall()`) to match your exact scheme.
- This project was generated without being compiled in the authoring environment. If the
  first sync flags anything (usually an SDK component to install or a version nudge), send me
  the exact error and I'll fix it.
