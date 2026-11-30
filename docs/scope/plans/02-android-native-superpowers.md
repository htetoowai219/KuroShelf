# 02. Android-Native Superpowers

- **Date:** 2026-11-30
- **Phase:** 02 — Android-Native Superpowers
- **Project Mode:** Prototype / MVP
- **Build Approach:** Tracer Bullet
- **Status:** Verified
- **Stack & Libraries:** Existing Phase 01 Native Android stack (`Kotlin 2.0.21`, `Jetpack Compose Material 3`, `Navigation Compose`, `Room 2.6.1 + KSP`, `Coroutines/StateFlow`, `AppContainer`, `JUnit 4`) + `androidx.glance:glance-appwidget` & `glance-material3` (home-screen widget), `androidx.work:work-runtime-ktx` (offline scheduled notifications), `androidx.datastore:datastore-preferences` (reminder settings & alert dedupe)

## Summary
Phase 02 extends KuroShelf into three native Android OS surfaces while preserving the strict offline-first posture (zero `INTERNET` permission): an interactive AM/PM Jetpack Glance home-screen checklist widget synced two-way with Room, reboot-safe local WorkManager notifications for AM/PM routine nudges and PAO expiry alerts configured from a compact Reminders sheet, and an Android Share Sheet (`ACTION_SEND`) target that parses shared product URLs locally into a pre-filled Wishlist entry.

## Rationale & Trade-Offs
- **Chosen direction:** Jetpack Glance + WorkManager + Preferences DataStore keeps the entire app Compose-idiomatic, requires no `SCHEDULE_EXACT_ALARM` or `RECEIVE_BOOT_COMPLETED` boilerplate, survives device reboots automatically, and reuses `KuroShelfApp.container.repository` directly.
- **Runner-up considered:** `AlarmManager` exact alarms (requires special exact-alarm permissions on Android 12+ and manual boot receivers) and classic XML `RemoteViews` widgets (imperative layout boilerplate disconnected from Compose).
- **Trade-off accepted:** WorkManager `OneTimeWorkRequest` timing is battery-friendly and may fire within a few minutes of the configured `HH:mm` under Doze mode—acceptable for personal skincare nudges in Prototype / MVP mode without fighting OEM exact-alarm restrictions.

## Requirements & Acceptance Criteria
- **AC-1 (Interactive Home-Screen Widget & Two-Way Sync):** Adding the KuroShelf widget to the Android home screen displays today's checklist steps for the active period (`AM` before 15:00, `PM` from 15:00 onward, overridable for the current day via an `AM | PM` header pill). Tapping a step checks/unchecks it directly from the home screen, persists to Room (`lastCheckedDate`), and stays in sync with in-app changes in both directions.
- **AC-2 (Reminders Sheet & Persistence):** Tapping the bell icon in the `Routines` header opens a compact `RemindersSheet` (preserving the 3-tab bottom bar) where the user can toggle Morning Routine reminders (time picker, default `08:00`), Evening Routine reminders (time picker, default `21:00`), and Daily PAO Expiry Warnings (default `10:00`). Settings persist across app restarts via Preferences DataStore.
- **AC-3 (Notification Permission & Graceful Fallback):** On Android 13+ (API 33+), enabling any reminder requests `POST_NOTIFICATIONS` at runtime. If denied, the sheet stays usable and displays an inline prompt with a direct button to Android's app notification settings.
- **AC-4 (Smart Local Notifications & Deep Links):** Scheduled WorkManager jobs fire offline without network access: AM/PM routine nudges only notify when the period has at least one step and is not yet 100% checked off today; PAO alerts consolidate all `Expiring Soon` / `Expired` Shelf items into one daily notification (deduped per calendar day). Tapping a routine notification opens KuroShelf on `Routines` (matching `AM`/`PM`); tapping a PAO notification opens `Shelf`.
- **AC-5 (Offline Share Sheet Target):** Sharing a `text/plain` product URL/text from another Android app to KuroShelf launches or focuses `MainActivity` (`singleTop`), switches to the `Wishlist` tab, and opens `WishlistItemSheet` pre-filled with the extracted `url`, derived `name`, and `listType = TO_TRY`—with zero `INTERNET` permission.
- **AC-6 (Pure Logic & Zero-Regression Build):** `ShareIntentParser` and `ReminderTimeCalculator` are covered by JUnit 4 unit tests alongside Phase 01's 11 tests; `./gradlew testDebugUnitTest assembleDebug` succeeds cleanly with zero `INTERNET` permission in the merged manifest.

## Technical Design

### Files & Module Layout
- `gradle/libs.versions.toml` & `app/build.gradle.kts` — *(modified)* Add `androidx.glance:glance-appwidget`, `androidx.glance:glance-material3`, `androidx.work:work-runtime-ktx`, and `androidx.datastore:datastore-preferences`.
- `app/src/main/AndroidManifest.xml` — *(modified)* Add `POST_NOTIFICATIONS` permission, `android:launchMode="singleTop"` + `ACTION_SEND` (`text/plain`) `<intent-filter>` on `MainActivity`, and `RoutineGlanceWidgetReceiver` `<receiver>` with `APPWIDGET_UPDATE` metadata.
- `app/src/main/res/xml/routine_widget_info.xml` — *(new)* AppWidget provider metadata (min dimensions, resize mode, initial layout, preview description).
- `app/src/main/res/drawable/ic_kuro_notification.xml` — *(new)* Monochrome black cat vector icon for Android status-bar notifications.
- `app/src/main/java/com/kuroshelf/app/domain/ShareIntentParser.kt` — *(new)* Pure parser `parse(subject: String?, text: String?): SharedWishlistDraft?` extracting first `http(s)://` URL and clean product title locally.
- `app/src/main/java/com/kuroshelf/app/domain/ReminderTimeCalculator.kt` — *(new)* Pure helper computing `delayUntilNext(hour, minute, now: LocalDateTime): Duration` and `defaultWidgetPeriod(now: LocalTime): RoutinePeriod`.
- `app/src/main/java/com/kuroshelf/app/data/preferences/ReminderPreferencesRepository.kt` — *(new)* DataStore Preferences wrapper exposing `Flow<ReminderSettings>`, update methods, and `lastPaoNotifiedDate` dedupe tracking.
- `app/src/main/java/com/kuroshelf/app/data/local/dao/ShelfProductDao.kt` & `RoutineStepDao.kt` — *(modified)* Add suspend snapshot queries (`getAll()`, `getByPeriod(...)` already exists on `RoutineStepDao`) if needed for workers/widget.
- `app/src/main/java/com/kuroshelf/app/data/repository/KuroShelfRepository.kt` — *(modified)* Add snapshot read helpers (`getShelfProductsSnapshot()`, `getRoutineStepsSnapshot(period)`) and invoke an injected `onRoutinesChanged: suspend () -> Unit` hook after routine-affecting mutations so the Glance widget refreshes immediately.
- `app/src/main/java/com/kuroshelf/app/ui/widget/RoutineGlanceWidget.kt` — *(new)* Jetpack Glance `GlanceAppWidget`, `RoutineGlanceWidgetReceiver`, `ToggleRoutineStepAction`, `SwitchWidgetPeriodAction`, and `WidgetUpdater.refreshAll(context)`.
- `app/src/main/java/com/kuroshelf/app/notifications/KuroNotificationHelper.kt` — *(new)* Creates `kuroshelf_routines` and `kuroshelf_pao` notification channels and builds PendingIntent notifications deep-linking into `MainActivity`.
- `app/src/main/java/com/kuroshelf/app/notifications/NotificationScheduler.kt` — *(new)* Enqueues/cancels unique WorkManager `OneTimeWorkRequest`s (`kuroshelf_am_reminder`, `kuroshelf_pm_reminder`, `kuroshelf_pao_alert`) based on `ReminderSettings`.
- `app/src/main/java/com/kuroshelf/app/notifications/RoutineReminderWorker.kt` & `PaoExpiryWorker.kt` — *(new)* `CoroutineWorker` implementations checking Room state, posting alerts when actionable, and self-rescheduling the next occurrence.
- `app/src/main/java/com/kuroshelf/app/ui/reminders/RemindersViewModel.kt` & `RemindersSheet.kt` — *(new)* ViewModel + minimalist pink modal bottom sheet for toggling AM/PM/PAO reminders, picking AM/PM times, and requesting `POST_NOTIFICATIONS`.
- `app/src/main/java/com/kuroshelf/app/KuroShelfApp.kt` — *(modified)* Wire `ReminderPreferencesRepository`, `NotificationScheduler`, and `WidgetUpdater` into `AppContainer`; create notification channels and sync schedules on `onCreate`.
- `app/src/main/java/com/kuroshelf/app/MainActivity.kt` — *(modified)* Parse incoming `ACTION_SEND` and notification deep-link extras in `onCreate` and `onNewIntent` into a reactive `PendingAppIntent` state passed to `KuroShelfNavHost`.
- `app/src/main/java/com/kuroshelf/app/ui/navigation/KuroShelfNavHost.kt` — *(modified)* Handle `PendingAppIntent` (switch to `Wishlist` with pre-filled draft, `Routines` with target AM/PM period, or `Shelf`) and pass `remindersViewModel` to `RoutinesScreen`.
- `app/src/main/java/com/kuroshelf/app/ui/routines/RoutinesScreen.kt` & `RoutinesViewModel.kt` — *(modified)* Add bell icon button in top header opening `RemindersSheet` (with subtle active dot when any reminder is enabled) and accept external period selection from deep links.
- `app/src/main/java/com/kuroshelf/app/ui/wishlist/WishlistScreen.kt` & `WishlistItemSheet.kt` — *(modified)* Accept `SharedWishlistDraft?` to open `WishlistItemSheet` pre-filled (`name`, `url`, `listType = TO_TRY`) and consume the draft once opened.
- `app/src/test/java/com/kuroshelf/app/domain/ShareIntentParserTest.kt` & `ReminderTimeCalculatorTest.kt` — *(new)* JUnit 4 tests for share parsing, URL slug fallback, smart widget period, and daily reminder delay rollover.

### Data Model / State Shape
- **Preferences DataStore (`kuroshelf_reminders`):**
  - `ReminderSettings(amEnabled: Boolean = false, amHour: Int = 8, amMinute: Int = 0, pmEnabled: Boolean = false, pmHour: Int = 21, pmMinute: Int = 0, paoEnabled: Boolean = false, paoHour: Int = 10, paoMinute: Int = 0)`
  - `lastPaoNotifiedDate: String?` (ISO `LocalDate`, internal dedupe key)
- **Glance Widget State (`PreferencesGlanceStateDefinition`):**
  - `override_period: String?` (`"AM"` | `"PM"`)
  - `override_date: String?` (ISO `LocalDate` — override applies only when matching `LocalDate.now()`)
- **In-Memory Intent Handoff (`PendingAppIntent`):**
  - `ShareToWishlist(draft: SharedWishlistDraft(name: String, url: String?))`
  - `OpenTab(tab: KuroTab, routinePeriod: RoutinePeriod? = null)`

### Interface Surface (OS & UI)
- **Home-Screen Widget (`RoutineGlanceWidget`):**
  - Header: Minimal cat mark + `KuroShelf` title (taps open `Routines` tab) + `AM | PM` segmented pill (`SwitchWidgetPeriodAction`).
  - Body: Scrollable Glance `LazyColumn` of steps for active period with rose checkbox + step title (and linked product subtitle if linked); tapping a row invokes `ToggleRoutineStepAction(stepId)`.
  - Empty state: Friendly prompt (`"No AM/PM steps yet — tap to add"`) tapping into `MainActivity`.
  - Completion state: Header badge shows `X / Y` or `Done` when all steps for today are checked.
- **Reminders Sheet (`RemindersSheet`):**
  - Triggered by bell icon in `RoutinesScreen` header.
  - Rows: `Morning Routine` (Switch + tappable time chip opening Material 3 `TimePickerDialog`), `Evening Routine` (Switch + tappable time chip), `PAO Expiry Warnings` (Switch + subtitle `"Daily check at 10:00 AM for expiring or expired bottles"`).
  - Permission banner (only shown on API 33+ when permission is denied after toggle attempt): inline rose-tinted callout with `"Open Settings"` button.
- **Share Sheet Target (`MainActivity` `ACTION_SEND`):**
  - Receives `EXTRA_TEXT` and optional `EXTRA_SUBJECT` → opens `Wishlist` tab → presents `WishlistItemSheet` pre-filled for 1-tap confirmation or quick category/brand edit.

### Value Sourcing & Key Invariants
- **Widget active period:** Sourced from Glance prefs `(override_period, override_date)` when `override_date == LocalDate.now().toString()`; otherwise derived via `ReminderTimeCalculator.defaultWidgetPeriod(LocalTime.now())` (`AM` if `hour < 15`, `PM` if `hour >= 15`).
- **Widget checklist rows & checked state:** Sourced directly from Room `RoutineStepDao.getByPeriod(period)` + `RoutineLogic.isCheckedToday(step.lastCheckedDate, LocalDate.now())` — single source of truth with the app.
- **Next notification delay:** Sourced from `ReminderSettings.(am|pm|pao)(Hour, Minute)` + `LocalDateTime.now()` via `ReminderTimeCalculator.delayUntilNext(...)`; if target time today is already `<= now`, schedules for tomorrow at `hour:minute` (minimum 1-minute guard to prevent instant double-fire).
- **PAO notification payload:** Sourced from Room `ShelfProductDao.getAll()` filtered through `PaoCalculator.deriveStatus(product, today)` for `EXPIRING_SOON` or `EXPIRED`; deduped by `lastPaoNotifiedDate == today.toString()`.
- **Shared Wishlist pre-fill:** Sourced exclusively from Android `Intent.EXTRA_SUBJECT` and `Intent.EXTRA_TEXT` via `ShareIntentParser.parse(...)` — zero network fetches.

### Security, Validation & Edge Cases
- **Offline Boundary:** No `INTERNET` permission in `AndroidManifest.xml`; shared URLs are stored as plain strings after trimming and basic `http(s)://` extraction.
- **Pending Intent Consumption:** `PendingAppIntent` is cleared immediately after `KuroShelfNavHost` applies it so configuration changes (rotation) never re-open `WishlistItemSheet` or hijack tab navigation.
- **Permission Revocation:** Both workers wrap `NotificationManagerCompat.notify(...)` with a `POST_NOTIFICATIONS` check on API 33+ (`areNotificationsEnabled()`) so revoking permission in OS settings never throws `SecurityException`.
- **Empty / Blank Shares:** If an external app sends blank `EXTRA_TEXT` and `EXTRA_SUBJECT`, `ShareIntentParser.parse` returns `null` and `MainActivity` opens normally without crashing or popping an empty sheet.

## Build Plan
- [x] 1. Add Glance, WorkManager, and DataStore dependencies to `gradle/libs.versions.toml` & `app/build.gradle.kts`; configure `AndroidManifest.xml` (`POST_NOTIFICATIONS`, `singleTop`, `ACTION_SEND` filter, widget receiver) and widget/notification XML resources *(satisfies AC-1, AC-3, AC-5, AC-6)*
- [x] 2. Implement pure domain helpers (`ShareIntentParser`, `ReminderTimeCalculator`) and JUnit 4 unit tests (`ShareIntentParserTest`, `ReminderTimeCalculatorTest`) *(satisfies AC-4, AC-5, AC-6)*
- [x] 3. Wire `PendingAppIntent` handling in `MainActivity` → `KuroShelfNavHost` → `WishlistScreen`/`WishlistItemSheet` (pre-filled share draft) and `RoutinesScreen` (deep-link period selection) *(satisfies AC-4, AC-5)*
- [x] 4. Add Room snapshot helpers & `onRoutinesChanged` hook in `KuroShelfRepository`, then implement `RoutineGlanceWidget`, `ToggleRoutineStepAction`, `SwitchWidgetPeriodAction`, and `WidgetUpdater` *(satisfies AC-1)*
- [x] 5. Implement `ReminderPreferencesRepository` (DataStore), `KuroNotificationHelper`, `NotificationScheduler`, `RoutineReminderWorker`, and `PaoExpiryWorker`, wired into `AppContainer` and `KuroShelfApp.onCreate` *(satisfies AC-2, AC-4)*
- [x] 6. Build `RemindersViewModel` and `RemindersSheet`, wire the bell trigger in `RoutinesScreen` header with Android 13+ `POST_NOTIFICATIONS` permission flow and Settings fallback, and verify full unit test + debug APK build *(satisfies AC-2, AC-3, AC-6)*

## Implementation Notes
- Extracted `PendingAppIntent`, `AppIntentExtras`, and `parsePendingAppIntent(...)` into `ui/navigation/PendingAppIntent.kt` so `MainActivity`, `KuroNotificationHelper`, and `RoutineGlanceWidget` share one typed intent contract.

## Verification Checklist
### Build & Static Checks
- [x] `./gradlew testDebugUnitTest --rerun-tasks` passes (Phase 01 tests + `ShareIntentParserTest` + `ReminderTimeCalculatorTest`)
- [x] `./gradlew assembleDebug` succeeds with zero Kotlin compiler warnings
- [x] Merged `AndroidManifest.xml` declares `POST_NOTIFICATIONS`, `ACTION_SEND` (`text/plain`) on `MainActivity`, and `RoutineGlanceWidgetReceiver`, with **zero `INTERNET` permission**

### System Integration & Wiring
- [x] `KuroShelfApp` initializes notification channels, `ReminderPreferencesRepository`, `NotificationScheduler`, and `WidgetUpdater` callback on `KuroShelfRepository` with zero orphaned files
- [x] `KuroShelfNavHost` consumes `PendingAppIntent` once for both Share Sheet drafts and notification deep links without re-triggering on recomposition

### Functional & Acceptance Checks
- [x] **AC-1:** Widget provider is registered and readable (`dumpsys appwidget`), displays active period steps from Room, toggles check-off via `ToggleRoutineStepAction`, and refreshes when routines mutate in-app
- [x] **AC-2:** Opening `RemindersSheet` from the `Routines` header toggles AM/PM/PAO reminders and updates AM/PM times; values persist across cold restart (`am force-stop` + relaunch)
- [x] **AC-3:** Enabling a reminder on API 33+ triggers `POST_NOTIFICATIONS` permission flow and displays the OS Settings fallback banner if denied
- [x] **AC-4:** Enabling reminders enqueues `kuroshelf_am_reminder`, `kuroshelf_pm_reminder`, and `kuroshelf_pao_alert` in WorkManager; workers skip completed routines, dedupe PAO alerts per day, and deep-link to `Routines` / `Shelf`
- [x] **AC-5:** Sending `adb shell am start -a android.intent.action.SEND -t text/plain --es android.intent.extra.SUBJECT "COSRX Snail Mucin" --es android.intent.extra.TEXT "https://example.com/snail-mucin"` opens `Wishlist` with `WishlistItemSheet` pre-filled and saves cleanly to Room
- [x] **AC-6:** All unit tests pass and app cold-launches cleanly on connected Android device with zero `AndroidRuntime:E` / `FATAL:E` crashes
