<div align="center">
  <h1>KuroShelf</h1>
  <p>Offline-first Android skincare tracker for daily AM/PM routines, PAO bottle expiry, and wishlists.</p>
  <p>
    <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-D96B8A?style=flat-square" alt="Android 8.0+" />
    <img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat-square" alt="Kotlin 2.0.21" />
    <img src="https://img.shields.io/badge/Offline-No%20Internet%20Permission-2F6B48?style=flat-square" alt="Offline Only" />
  </p>
</div>

## Quick Start

### Prerequisites
- JDK 17
- Android SDK (`compileSdk 35`, `minSdk 26`) with `ANDROID_HOME` set
- An Android device (USB debugging enabled) or emulator running Android 8.0+

### Build & Install
```bash
# 1. Build the debug APK
./gradlew assembleDebug

# 2. Install onto a connected Android device or emulator
adb install -r app/build/outputs/apk/debug/app-debug.apk

# 3. Run JVM unit tests (29 tests across PAO, schedules, reminders, share parsing, and backup)
./gradlew testDebugUnitTest
```

You can also open the root folder directly in Android Studio and run the `app` configuration.

## Why I Built This
Keeping track of open skincare bottles, Period After Opening (PAO) expiry dates, rotating active nights, and products to rebuy usually ends up scattered across sticky notes and browser tabs. I wanted a single offline Android app that stays fast, asks for zero accounts or internet access, and keeps everything in a flat minimalist pink interface with a black cat mascot.

## What It Does
- **AM/PM Routines & Skin Cycling:** Daily morning and evening checklists that reset automatically at local midnight. Assign any step to specific days of the week (M–S chips plus `Daily`, `MWF`, and `T/Th` presets), filter between `Today` and `All days`, reorder steps, and link steps directly to bottles on your Shelf.
- **PAO Shelf & Empty Bottle Reviews:** Add bottles with name, category, and PAO months (quick chips for `3M`, `6M`, `12M`, `24M`, or custom `1–120`). Statuses (`Unopened`, `Active`, `Expiring Soon`, `Expired`, `Finished`) recalculate automatically from local dates. Finishing a bottle opens a review sheet for an optional 1–5 star rating, short review note, and a one-tap switch to add it to your Repurchase wishlist.
- **Wishlist & Android Share Sheet:** Organize `To-Try` and `Repurchase` items with priority levels, move purchased items straight onto your Shelf with PAO setup, or share a product URL from any browser/app directly into a pre-filled Wishlist entry via Android's `ACTION_SEND` share sheet.
- **Interactive Home-Screen Widget:** A Jetpack Glance widget displays today's scheduled AM or PM steps, lets you toggle checkboxes directly from your home screen, and stays synced two-way with the app's Room database.
- **Offline Local Reminders:** Schedule daily AM/PM routine nudges and PAO expiry alerts with WorkManager and Preferences DataStore. Reminders skip notifications if today's scheduled steps are already checked off.
- **Local JSON Backup & Restore:** Export your entire Shelf, Routines, and Wishlist to a portable `.json` file via Android's Storage Access Framework (SAF), and restore atomically after previewing item counts.
- **Animated Kuro Mascot:** A Compose Canvas black cat reacts to morning completion, evening sheet-mask mode, PAO expiry alerts, finished bottles, and wishlist daydreaming.

<details>
<summary>Tech Stack & Project Structure</summary>

### Tech Stack
- **UI:** Jetpack Compose (Material 3), Navigation Compose, Jetpack Glance (AppWidget)
- **Persistence:** Room (SQLite, schema v2 with explicit `MIGRATION_1_2`) + KSP, Preferences DataStore
- **Background & Storage:** WorkManager, Android Storage Access Framework (`CreateDocument` / `OpenDocument`), `org.json`
- **Testing:** JUnit 4 (pure JVM domain tests)

### Project Layout
```text
app/src/
├── main/java/com/kuroshelf/app/
│   ├── data/
│   │   ├── local/          # Room database, MIGRATION_1_2, DAOs, and entities
│   │   ├── preferences/    # DataStore reminder settings
│   │   └── repository/     # Single repository with Room transactions and widget sync
│   ├── domain/             # Pure logic: PaoCalculator, RoutineLogic, DaySchedule, BackupSerializer, ShareIntentParser
│   ├── notifications/      # WorkManager workers, scheduler, and notification channels
│   └── ui/
│       ├── backup/         # SAF export/restore bottom sheet and ViewModel
│       ├── components/     # Shared flat UI primitives and animated KuroMascot Canvas
│       ├── navigation/     # 3-tab NavHost and Share/Notification intent routing
│       ├── reminders/      # Reminder time and toggle settings sheet
│       ├── routines/       # AM/PM checklist, Today/All days filter, step editor
│       ├── shelf/          # PAO shelf, bottle editor, and FinishBottleSheet
│       ├── theme/          # Flat minimalist pink KuroColors and typography
│       ├── widget/         # Interactive Jetpack Glance home-screen widget
│       └── wishlist/       # To-Try/Repurchase list and MoveToShelfSheet
└── test/java/com/kuroshelf/app/domain/  # Unit tests for all domain calculators & serializers
```
</details>

## Privacy & Offline Boundary
KuroShelf requests zero `INTERNET` permission and zero legacy external storage permissions. All data stays in local SQLite (`kuroshelf.db`) and DataStore on your device unless you explicitly export a JSON backup file through Android's system file picker.
