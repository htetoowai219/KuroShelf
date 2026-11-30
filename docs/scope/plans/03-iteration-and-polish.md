# 03. Iteration & Polish

- **Date:** 2026-11-30
- **Phase:** 03 — Iteration & Polish
- **Project Mode:** Prototype / MVP
- **Build Approach:** Tracer Bullet
- **Status:** Verified
- **Stack & Libraries:** Native Android — Kotlin 2.0.21, Jetpack Compose (Material 3), Navigation Compose, Jetpack Glance, Room (SQLite, schema v2 with explicit `Migration(1, 2)`) + KSP, WorkManager, Preferences DataStore, Android Storage Access Framework (`ActivityResultContracts.CreateDocument` / `OpenDocument`) + built-in `org.json` (plus `org.json:json` test-only JVM dependency), Coroutines/StateFlow, manual DI (`AppContainer`), JUnit 4 (`minSdk = 26`, `compileSdk = 35`)

## Summary
Phase 03 deepens KuroShelf's daily skincare utility and personality with four cohesive offline features: day-of-week skin cycling schedules across app/widget/notifications, empty bottle star ratings and reviews during the finish flow, expanded animated states for Kuro the black cat mascot, and full local JSON backup/export and restore via Android Storage Access Framework. Everything stays 100% offline with zero `INTERNET` permission and preserves existing on-device Room data through an explicit `v1 → v2` migration.

## Rationale & Trade-Offs
- **Chosen direction:** Use a compact 7-bit `activeDaysMask` column on `routine_steps`, nullable `rating`/`reviewNote` columns on `shelf_products`, an explicit Room `MIGRATION_1_2`, built-in `org.json` with Android SAF for backup/restore, and lightweight `rememberInfiniteTransition` Compose Canvas animations inside `KuroMascot`.
- **Runner-up considered:** Adding `kotlinx.serialization-json` (Gradle plugin + runtime dependency) for backup serialization and a separate join table for routine day schedules. Skipped to keep APK size, build times, and schema complexity minimal for a 3-table Prototype/MVP.
- **Trade-off accepted:** Backup restore uses full atomic replacement (after a preview + confirmation dialog) rather than fuzzy merge/deduplication; backup files are user-managed via SAF rather than automatic background cloud sync.

## Requirements & Acceptance Criteria
- **AC-1 (Room v1 → v2 Migration):** Upgrading an existing v1 database to v2 runs `MIGRATION_1_2` cleanly without data loss, defaulting existing routine steps to daily (`activeDaysMask = 127`) and existing shelf products to `rating = NULL`, `reviewNote = NULL`.
- **AC-2 (Day-of-Week Skin Cycling):** Users can assign any routine step to specific days of the week (M–S chips + quick presets `Daily`, `MWF`, `T/Th`, requiring at least 1 day selected). `RoutinesScreen` shows only today's scheduled steps by default (with a `"Today"` / `"All days"` toggle to view/edit/reorder off-day steps), and today's progress count, `RoutineGlanceWidget`, and `RoutineReminderWorker` all evaluate only steps scheduled for today.
- **AC-3 (Empty Bottle Ratings & Reviews):** Tapping `"Finish"` on a shelf bottle opens `FinishBottleSheet` with optional 1–5 star rating, optional short review note, and an optional `"Also add to Repurchase wishlist"` switch; tapping `"Finish Bottle"` works immediately even if rating/note are blank. Finished cards display saved stars/review and allow editing the review later; toggling Repurchase creates a `REPURCHASE` wishlist item in the same transaction.
- **AC-4 (Expanded Animated Kuro Mascot):** `MascotState` adds `BOTTLE_FINISHED` (shown in `FinishBottleSheet` and Finished-empty moments) and `WISHLIST_DREAMING` (shown on `WishlistScreen`), and `KuroMascot` renders subtle, flat-minimalist Compose animations (gentle breathing bob, periodic blink/ear twitch, accent pulse, smooth state tilt) strictly using `KuroColors`.
- **AC-5 (Local JSON Backup & Restore):** Users can open `BackupSheet` from the `RoutinesScreen` header, export all Shelf products, Routine steps, and Wishlist items to a local `.json` file via Android SAF (`kuroshelf-backup-YYYY-MM-DD.json`), and import a `.json` backup via SAF. Invalid/malformed JSON surfaces a clear inline error without touching local data; valid JSON shows item counts in a confirmation dialog and atomically replaces local data inside a Room transaction while preserving `RoutineStepEntity.linkedProductId` references and refreshing the Glance widget.
- **AC-6 (Offline Purity & Build Integrity):** Merged `AndroidManifest.xml` contains zero `INTERNET` permission, and all unit tests (including new `DayScheduleTest` and `BackupSerializerTest`) plus debug APK assembly pass cleanly.

## Technical Design

### Files & Module Layout
- `gradle/libs.versions.toml`, `app/build.gradle.kts` — Add `testImplementation("org.json:json:20240303")` for JVM unit testing of `BackupSerializer` (zero runtime/APK impact).
- `app/src/main/java/com/kuroshelf/app/domain/model/Enums.kt` — Add `BOTTLE_FINISHED` and `WISHLIST_DREAMING` to `MascotState`.
- `app/src/main/java/com/kuroshelf/app/domain/DaySchedule.kt` *(new)* — Pure bitmask utilities (`EVERY_DAY_MASK = 127`, `bitFor(DayOfWeek)`, `isScheduledOn`, `toggleDay`, `formatShort`, presets `DAILY`, `MWF`, `TUE_THU`).
- `app/src/main/java/com/kuroshelf/app/domain/BackupSerializer.kt` *(new)* — `KuroBackupSnapshot`, `BackupParseResult`, pure `encode(snapshot): String` and `decode(json): BackupParseResult` using `org.json` with `schemaVersion = 2` validation.
- `app/src/main/java/com/kuroshelf/app/data/local/entity/RoutineStepEntity.kt` — Add `activeDaysMask: Int = DaySchedule.EVERY_DAY_MASK`.
- `app/src/main/java/com/kuroshelf/app/data/local/entity/ShelfProductEntity.kt` — Add `rating: Int? = null` and `reviewNote: String? = null`.
- `app/src/main/java/com/kuroshelf/app/data/local/KuroShelfDatabase.kt` — Bump `version = 2`, define `MIGRATION_1_2` (`ALTER TABLE routine_steps ADD COLUMN activeDaysMask INTEGER NOT NULL DEFAULT 127`, `ALTER TABLE shelf_products ADD COLUMN rating INTEGER`, `ALTER TABLE shelf_products ADD COLUMN reviewNote TEXT`), attach via `.addMigrations(MIGRATION_1_2)`.
- `app/src/main/java/com/kuroshelf/app/data/local/dao/ShelfProductDao.kt`, `RoutineStepDao.kt`, `WishlistItemDao.kt` — Add `getAll()`, `insertAll(...)`, `deleteAll()`, `markFinishedWithReview(...)`, and `updateReview(...)` methods as needed for reviews and atomic backup restore.
- `app/src/main/java/com/kuroshelf/app/data/repository/KuroShelfRepository.kt` — Update `saveRoutineStep` to persist `activeDaysMask`; add `finishProductWithReview(...)`, `updateProductReview(...)`, `exportBackupSnapshot()`, and transactional `replaceAllFromBackup(snapshot)` (triggering `notifyRoutinesChanged()`).
- `app/src/main/java/com/kuroshelf/app/ui/routines/RoutinesViewModel.kt`, `RoutinesScreen.kt`, `RoutineStepSheet.kt` — Add `showAllDays` toggle state, filter default view & completion counts to today's scheduled steps, show compact schedule badge on non-daily steps, add day-of-week chip picker + presets to `RoutineStepSheet`, and add compact Backup icon button in `HomeMascotHeader`.
- `app/src/main/java/com/kuroshelf/app/ui/widget/RoutineGlanceWidget.kt`, `app/src/main/java/com/kuroshelf/app/notifications/RoutineReminderWorker.kt` — Filter fetched steps by `DaySchedule.isScheduledOn(step.activeDaysMask, today.dayOfWeek)`.
- `app/src/main/java/com/kuroshelf/app/ui/shelf/FinishBottleSheet.kt` *(new)*, `ShelfViewModel.kt`, `ShelfScreen.kt` — Replace plain Finish confirm dialog with `FinishBottleSheet` (rating, review note, repurchase switch, `KuroMascot(BOTTLE_FINISHED)`); render saved stars/review and `"Edit Review"` action on Finished shelf cards.
- `app/src/main/java/com/kuroshelf/app/ui/components/KuroMascot.kt`, `app/src/main/java/com/kuroshelf/app/ui/wishlist/WishlistScreen.kt` — Implement `BOTTLE_FINISHED` and `WISHLIST_DREAMING` Canvas drawings + subtle `rememberInfiniteTransition` / `animateFloatAsState` animations; wire `WISHLIST_DREAMING` into `WishlistScreen` empty state.
- `app/src/main/java/com/kuroshelf/app/ui/backup/BackupViewModel.kt` *(new)*, `BackupSheet.kt` *(new)*, `KuroShelfApp.kt`, `ui/navigation/KuroShelfNavHost.kt` — SAF `CreateDocument` / `OpenDocument` launchers, backup JSON generation, import parsing + confirmation dialog, status/error feedback, and `AppContainer` wiring.
- `app/src/test/java/com/kuroshelf/app/domain/DayScheduleTest.kt` *(new)*, `BackupSerializerTest.kt` *(new)* — Pure JVM unit tests covering bitmask logic, formatting, JSON round-trip, linked product ID preservation, and malformed JSON rejection.

### Data Model / State Shape
- **`routine_steps` (v2 additions):**
  - `activeDaysMask: Int` (`NOT NULL DEFAULT 127`) — 7-bit mask where bit `0` = Monday (`1`) through bit `6` = Sunday (`64`). Valid range: `1..127`.
- **`shelf_products` (v2 additions):**
  - `rating: Int?` (`NULL` allowed) — `1..5` when set, `null` when unrated.
  - `reviewNote: String?` (`NULL` allowed) — trimmed optional review string (capped at 300 chars in UI/repository).
- **Backup JSON Schema (`schemaVersion = 2`):**
  ```json
  {
    "schemaVersion": 2,
    "exportedAt": "2026-11-30T21:00:00Z",
    "shelfProducts": [
      { "id": 1, "name": "...", "brand": null, "category": "SERUM", "paoMonths": 12, "openedDate": "2026-11-01", "finishedDate": null, "rating": 5, "reviewNote": "...", "createdAt": 1732980000000 }
    ],
    "routineSteps": [
      { "id": 1, "period": "PM", "title": "Exfoliate", "sortOrder": 1, "linkedProductId": 1, "needsRelink": false, "lastCheckedDate": null, "activeDaysMask": 10 }
    ],
    "wishlistItems": [
      { "id": 1, "name": "...", "brand": null, "category": "SERUM", "listType": "TO_TRY", "price": null, "url": null, "notes": null, "priority": "MEDIUM", "createdAt": 1732980000000 }
    ]
  }
  ```

### Interface Surface (UI Screens & Components)
- **`RoutinesScreen`:**
  - Header: Adds a flat circular Backup icon button (`Icons.Rounded.Backup` / `Icons.Rounded.SaveAlt`) next to the Reminders bell icon to open `BackupSheet`.
  - Controls row: Adds a compact `"Today"` / `"All days"` filter chip alongside the AM/PM segmented toggle and `"X / Y done"` pill.
  - Step cards: Non-daily steps show a subtle schedule badge (e.g., `Mon · Wed · Fri`); when viewing `"All days"`, off-day steps are clearly labeled `"Not today"` and muted (checkbox disabled so off-day steps aren't accidentally checked today).
- **`RoutineStepSheet`:**
  - Adds a `"Schedule"` section with 7 circular day chips (`M T W T F S S`) and quick preset pills (`Daily`, `MWF`, `T/Th`). Prevents deselecting the last remaining day.
- **`FinishBottleSheet` & `ShelfScreen`:**
  - Bottom sheet with `KuroMascot(MascotState.BOTTLE_FINISHED)`, product header, interactive 1–5 star selector (tap active star to clear), multiline review note input (optional), `"Also add to Repurchase wishlist"` switch, and `"Finish Bottle"` primary button.
  - Finished cards show star rating (`1..5`) + review note quote if present, plus an `"Edit Review"` secondary button opening a lightweight review-edit mode of the sheet.
- **`BackupSheet`:**
  - Modal bottom sheet with two clear flat cards: **Export Backup** (launches `CreateDocument("application/json")` with default name `kuroshelf-backup-YYYY-MM-DD.json`) and **Restore Backup** (launches `OpenDocument()`).
  - States: idle (shows current local counts: bottles, steps, wishlist items), busy/loading, pending restore confirmation dialog (shows parsed backup counts + warning that current data will be replaced), success banner, and inline error banner.

### Value Sourcing & Key Invariants
- **Today's scheduled steps:** Sourced from `RoutineStepEntity.activeDaysMask` evaluated against `LocalDate.now().dayOfWeek` via `DaySchedule.isScheduledOn(mask, dayOfWeek)`. Invariant: `activeDaysMask in 1..127` (coerced to `127` if invalid).
- **Completion progress & mascot state:** `completedCount`, `totalCount`, and `isSelectedPeriodComplete` are computed strictly from **today's scheduled steps** for the selected period, never from off-day steps.
- **Empty review rating:** Sourced from `ShelfProductEntity.rating`; invariant: `rating == null || rating in 1..5`. `reviewNote` is trimmed and normalized to `null` if blank.
- **Backup referential integrity:** On restore, `shelf_products` are inserted first with their exported `id` values; any `routineStep.linkedProductId` not present in the restored shelf product ID set is sanitized to `null` (with `needsRelink = true`) before inserting `routine_steps`, guaranteeing zero SQLite foreign-key violations.
- **Widget sync after restore:** `replaceAllFromBackup` invokes `notifyRoutinesChanged()` after transaction commit so `RoutineGlanceWidget` immediately reflects restored routines.

### Security, Validation & Edge Cases
- **Offline Boundary:** Zero `INTERNET` permission; SAF grants scoped URI read/write access without requiring legacy broad storage permissions (`READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE`).
- **Validation & Failure Handling:**
  - `BackupSerializer.decode` rejects missing/unsupported `schemaVersion`, missing required arrays, blank product/step/wishlist names, invalid `paoMonths`, or malformed JSON with a descriptive `BackupParseResult.Error` message; the database is never modified on parse error.
  - Cancelled SAF pickers (`uri == null`) return cleanly to idle without error banners.
  - Deselecting the last active day in `RoutineStepSheet` is ignored (always keeps ≥ 1 day active).

## Build Plan
- [x] 1. Bump Room to `v2` with `MIGRATION_1_2`, update entities/DAOs, add `DaySchedule` & `BackupSerializer` with `DayScheduleTest` & `BackupSerializerTest` *(satisfies AC-1, AC-2, AC-5, AC-6)*
- [x] 2. Wire day-of-week skin cycling through `KuroShelfRepository`, `RoutineStepSheet`, `RoutinesViewModel`/`RoutinesScreen` (`Today`/`All days` toggle), `RoutineGlanceWidget`, and `RoutineReminderWorker` *(satisfies AC-2)*
- [x] 3. Implement empty bottle ratings & reviews via `FinishBottleSheet`, `KuroShelfRepository.finishProductWithReview` / `updateProductReview`, and Finished card display/edit in `ShelfScreen` *(satisfies AC-3)*
- [x] 4. Expand `KuroMascot` with `BOTTLE_FINISHED` and `WISHLIST_DREAMING` states plus subtle flat Compose animations, wired into `FinishBottleSheet` and `WishlistScreen` *(satisfies AC-4)*
- [x] 5. Build `BackupViewModel` and `BackupSheet` (SAF export/import, preview confirmation, atomic replace, inline feedback) and wire header entry point in `RoutinesScreen` & `AppContainer` *(satisfies AC-5, AC-6)*

## Implementation Notes
- Added an optional `mascotState: MascotState = MascotState.EMPTY_CURIOUS` parameter to `KuroEmptyState` in `SharedComponents.kt` so `WishlistScreen` (`WISHLIST_DREAMING`) and `ShelfScreen`'s Finished filter (`BOTTLE_FINISHED`) display their dedicated mascot states without duplicating empty-state layout; also placed a compact `WISHLIST_DREAMING` mascot in the populated `WishlistScreen` header.
- Removed the superseded post-finish `AlertDialog` and `recentlyFinishedProduct` state in `ShelfScreen`/`ShelfViewModel` now that `FinishBottleSheet` handles rating, review note, and Repurchase handoff in a single transaction.

## Verification Checklist
### Build & Static Checks
- [x] `JAVA_HOME=/home/htetoowai/jdk-17 ANDROID_HOME=/home/htetoowai/Android/Sdk ./gradlew testDebugUnitTest assembleDebug` exits 0 with all unit tests passing (`PaoCalculatorTest`, `RoutineLogicTest`, `ReminderTimeCalculatorTest`, `ShareIntentParserTest`, `DayScheduleTest`, `BackupSerializerTest`) and zero Kotlin warnings.
- [x] Merged `AndroidManifest.xml` contains zero `INTERNET` permission and zero legacy external storage permissions.

### System Integration & Wiring
- [x] `KuroShelfDatabase` uses `version = 2` with explicit `MIGRATION_1_2` (no `fallbackToDestructiveMigration`), and upgrading over an existing v1 install preserves all prior rows cleanly.
- [x] `DaySchedule.isScheduledOn` is wired consistently across `RoutinesViewModel`, `RoutineGlanceWidget`, and `RoutineReminderWorker`.
- [x] `BackupSheet` is reachable from `RoutinesScreen`, wired to `BackupViewModel` / `KuroShelfRepository`, and triggers `WidgetUpdater.refreshAll` on restore.

### Functional & Acceptance Checks
- [x] **AC-1 (Migration):** Installing the v2 APK over an existing v1 app with saved data launches without crash and retains existing shelf, routine, and wishlist records with default daily schedule and null reviews.
- [x] **AC-2 (Skin Cycling):** Creating a routine step scheduled only for a non-today day hides it in default `Today` view (and excludes it from today's `X / Y done` count and widget), while toggling `All days` reveals it with its day badge.
- [x] **AC-3 (Empty Reviews):** Tapping `Finish` on a bottle opens `FinishBottleSheet`; setting a star rating, review note, and enabling `Add to Repurchase` saves the review on the Finished card (editable via `Edit Review`) and creates a `REPURCHASE` wishlist item.
- [x] **AC-4 (Animated Mascot):** `KuroMascot` animates smoothly on `RoutinesScreen`, displays `BOTTLE_FINISHED` in `FinishBottleSheet`, and displays `WISHLIST_DREAMING` on `WishlistScreen`.
- [x] **AC-5 (Backup & Restore):** Exporting creates a valid JSON file via SAF; importing a malformed JSON shows an inline error without altering data; importing a valid backup shows item counts in a confirmation dialog and restores all records and routine-to-shelf links atomically.
