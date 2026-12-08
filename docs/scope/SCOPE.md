# Scope: KuroShelf

An offline-first Android skincare companion app for a single user that unifies daily AM/PM routine checklists, PAO (Period After Opening) shelf tracking, and a skincare wishlist in a minimalist pink UI with an all-black cat mascot.

- **Project Mode:** Prototype / MVP — Fast working offline v1; solid core loops, skip production and store ceremony (Cap: 2–4 phases)
- **Build Approach:** Tracer Bullet (Prove local persistence, PAO/routine domain logic, and UI end-to-end in Phase 01, then layer Android-native capabilities and polish)
- **Tech Stack:** Native Android — Kotlin 2.x, Jetpack Compose (Material 3), Navigation Compose, Jetpack Glance (AppWidget), Room (SQLite) + KSP, WorkManager, Preferences DataStore, Coroutines/StateFlow, manual DI (`AppContainer`), JUnit 4 (`minSdk = 26`, `compileSdk = 35`), bundled offline static `.ttf` fonts (`Outfit`, `DM Sans`, `JetBrains Mono`)

## Non-Goals & Deferred
Out of scope for the current roadmap so phases stay focused:
- **Auth, Accounts & Cloud Sync:** Strictly offline-first single-user app; no backend, login, or server costs.
- **Routine Streaks & Calendar History:** Daily AM/PM checklists reset each day without historical tracking or analytics.
- **Google Play Store Distribution:** Built for personal direct install / sideload only; store assets, signing pipelines, and store compliance are out of scope.
- **Barcode Scanning & Product APIs:** Fast manual entry (<15s per bottle) only; no external skincare or ingredient databases.
- **iOS / Web Support:** Android-only for this roadmap.

## Trade-Offs Flagged for `/architect`
- **Native Android vs. Cross-Platform:** Phase 02 relies on three deep Android OS surfaces (interactive home-screen widget, reliable offline local notifications, and an Android Share Sheet receiver). Evaluate native Android (e.g., Kotlin/Jetpack Compose + Glance) vs. cross-platform options before locking the Phase 01 scaffold.
- **Fast Data Entry (<15s per bottle):** Keep required fields minimal (e.g., product name + PAO duration, with quick-select chips for category and common PAO periods) so logging a bottle stays effortless.

## At a Glance

| # | Phase | Status | Plan |
|---|---|---|---|
| 01 | Core Offline App | Verified | [01-core-offline-app.md](plans/01-core-offline-app.md) |
| 02 | Android-Native Superpowers | Verified | [02-android-native-superpowers.md](plans/02-android-native-superpowers.md) |
| 03 | Iteration & Polish | Verified | [03-iteration-and-polish.md](plans/03-iteration-and-polish.md) |
| 04 | Dark Mode | Verified | [04-dark-mode.md](plans/04-dark-mode.md) |
| 05 | UI Design Overhaul | Developed | [05-ui-design-overhaul.md](plans/05-ui-design-overhaul.md) |

---

## Phases

### 01. Core Offline App · Verified
Stand up the app scaffold, local persistence, and all three core V1 pillars—PAO Shelf with auto-calculated expiry statuses, AM/PM Routine CRUD with daily reset and Shelf linking, and Wishlist CRUD with one-tap Wishlist ↔ Shelf handoffs—styled in the minimalist pink UI with base black cat mascot states.
**Done when:** You can add a bottle in under 15 seconds, track its PAO countdown and status (`Unopened`, `Active`, `Expiring Soon`, `Expired`, `Finished`), manage and check off AM/PM routines that reset daily and link to active Shelf items, and move items seamlessly between Wishlist and Shelf with full offline persistence across restarts.
- [x] Architect plan: `/architect Core Offline App`
- [x] Build phase: `/develop Core Offline App`
  - [x] Gradle/Android scaffold, minimalist pink theme & 3-tab navigation shell
  - [x] Room database, PAO/routine domain engine & unit tests
  - [x] PAO Shelf & AM/PM Routines vertical slices
  - [x] Wishlist, bidirectional `Wishlist ↔ Shelf` handoffs & black cat mascot states
- [x] Verify phase: `/check verify Core Offline App`
Plan: [01-core-offline-app.md](plans/01-core-offline-app.md) · Code: `app/src/main/java/com/kuroshelf/app/`, `app/src/test/java/com/kuroshelf/app/`

### 02. Android-Native Superpowers · Verified
Extend KuroShelf into Android with an interactive AM/PM home-screen checklist widget, offline local notifications for AM/PM nudges and PAO expiry warnings, and an Android Share Sheet target that sends shared product links straight into the Wishlist.
**Done when:** You can check off AM/PM steps from the Android home screen in sync with the app, receive scheduled local routine and PAO expiry alerts offline, and share a product URL from another app directly into a pre-filled Wishlist entry.
- [x] Architect plan: `/architect Android-Native Superpowers`
- [x] Build phase: `/develop Android-Native Superpowers`
  - [x] Glance, WorkManager, DataStore dependencies, manifest wiring & pure domain calculators/tests
  - [x] Offline Android Share Sheet (`ACTION_SEND`) & notification deep-link handoff
  - [x] Interactive AM/PM Jetpack Glance widget synced two-way with Room
  - [x] WorkManager AM/PM & PAO local notifications + `RemindersSheet` UI
- [x] Verify phase: `/check verify Android-Native Superpowers`
Plan: [02-android-native-superpowers.md](plans/02-android-native-superpowers.md) · Code: `app/src/main/java/com/kuroshelf/app/ui/widget/`, `app/src/main/java/com/kuroshelf/app/notifications/`, `app/src/main/java/com/kuroshelf/app/data/preferences/`, `app/src/main/java/com/kuroshelf/app/ui/reminders/`, `app/src/main/java/com/kuroshelf/app/domain/`

### 03. Iteration & Polish · Verified
Deepen daily utility and personality with day-of-week skin cycling schedules, product empty reviews/ratings on finished bottles, expanded black cat mascot animations/states, and local JSON backup/export.
**Done when:** You can assign routine steps to specific days of the week, log ratings/reviews when finishing a bottle, see expanded black cat reactions across key moments, and export/restore your shelf, routines, and wishlist via a local JSON file.
- [x] Architect plan: `/architect Iteration & Polish`
- [x] Build phase: `/develop Iteration & Polish`
  - [x] Room v2 migration (`MIGRATION_1_2`), `DaySchedule` & `BackupSerializer` domain logic + unit tests
  - [x] Day-of-week skin cycling across Routines UI, Glance widget & WorkManager reminders
  - [x] Empty bottle star ratings, review notes & Repurchase handoff in `FinishBottleSheet` and Shelf cards
  - [x] Expanded animated `KuroMascot` states (`BOTTLE_FINISHED`, `WISHLIST_DREAMING`)
  - [x] Local JSON backup/export & atomic restore via Android SAF (`BackupSheet`)
- [x] Verify phase: `/check verify Iteration & Polish`
Plan: [03-iteration-and-polish.md](plans/03-iteration-and-polish.md) · Code: `app/src/main/java/com/kuroshelf/app/data/`, `app/src/main/java/com/kuroshelf/app/domain/`, `app/src/main/java/com/kuroshelf/app/ui/routines/`, `app/src/main/java/com/kuroshelf/app/ui/shelf/`, `app/src/main/java/com/kuroshelf/app/ui/backup/`, `app/src/main/java/com/kuroshelf/app/ui/components/`, `app/src/test/java/com/kuroshelf/app/domain/`

### 04. Dark Mode · Verified
Add a cohesive dark pink/charcoal theme across the app, home-screen widget, and `KuroMascot` (keeping the all-black cat legible on dark surfaces) with a persisted Light / Dark / System appearance preference.
**Done when:** You can switch between `System`, `Light`, and `Dark` modes (persisted across restarts), every screen, modal sheet, status badge, and system bar renders cleanly in the flat dark palette with clear contrast, the all-black cat mascot remains crisp and readable against dark surfaces, and the home-screen routine widget follows dark mode cleanly.
- [x] Architect plan: `/architect Dark Mode`
- [x] Build phase: `/develop Dark Mode`
  - [x] `ThemeMode` domain/tests, DataStore preferences, reactive `KuroColorPalette` & `values-night` theme
  - [x] `MainActivity` edge-to-edge sync & `AppearanceSheet` entry point in `RoutinesScreen`
  - [x] `KuroMascot` dark-mode halo/rim contrast & dark screen/sheet audit
  - [x] `RoutineGlanceWidget` `ThemeMode`-aware dark palette & live refresh wiring
- [x] Verify phase: `/check verify Dark Mode`
Plan: [04-dark-mode.md](plans/04-dark-mode.md) · Code: `app/src/main/java/com/kuroshelf/app/domain/model/ThemeMode.kt`, `app/src/main/java/com/kuroshelf/app/data/preferences/AppearancePreferencesRepository.kt`, `app/src/main/java/com/kuroshelf/app/ui/theme/`, `app/src/main/java/com/kuroshelf/app/ui/appearance/`, `app/src/main/java/com/kuroshelf/app/ui/components/KuroMascot.kt`, `app/src/main/java/com/kuroshelf/app/ui/widget/RoutineGlanceWidget.kt`, `app/src/main/res/values-night/themes.xml`, `app/src/test/java/com/kuroshelf/app/domain/ThemeModeTest.kt`

### 05. UI Design Overhaul · Developed
Overhaul the entire app UI—all three main tabs, all modal bottom sheets, and the Jetpack Glance home-screen widget—to match the Stitch `KuroShelf` design system (`Sakura Porcelain` light mode and `Midnight Berry` dark mode with `Outfit`, `DM Sans`, and `JetBrains Mono` typography and flat 1dp hairline layering), substituting all Stitch cat images with the existing Canvas `KuroMascot` (including a mini top-bar badge and Hero/header placements) while preserving all existing behaviors (`System` / `Light` / `Dark` sheet, `Unopened` / `Finished` Shelf filters, routine step reordering, `Today` / `All` toggle, ratings/reviews, reminders, and backup).
**Done when:** Every screen, bottom sheet, navigation bar, and the home-screen widget reflects the `Sakura Porcelain` (light) and `Midnight Berry` (dark) tokens, typography, and redesigned Stitch layouts with crisp contrast, the Canvas `KuroMascot` appears across the top bar, Routine Hero card, and Shelf/Wishlist headers without using any Stitch cat image assets, and all existing routines, PAO shelf, wishlist, widget, reminder, appearance, and backup flows work cleanly.
- [x] Architect plan: `/architect UI Design Overhaul`
- [x] Build phase: `/develop UI Design Overhaul`
  - [x] Bundled `Outfit` / `DM Sans` / `JetBrains Mono` fonts, `Sakura Porcelain` & `Midnight Berry` tokens, and `values*/themes.xml`
  - [x] `KuroMascot` Midnight Berry & mini-badge calibration, `SharedComponents`, and flat `KuroShelfNavHost` bottom bar
  - [x] `RoutinesScreen` sticky top utility bar, Cat-Companion Hero Progress Card, and `ShelfScreen` / `WishlistScreen` overhaul
  - [x] All 8 modal bottom sheets and `RoutineGlanceWidget` overhaul
- [ ] Verify phase: `/check verify UI Design Overhaul`
Plan: [05-ui-design-overhaul.md](plans/05-ui-design-overhaul.md) · Code: `app/src/main/res/font/`, `app/src/main/java/com/kuroshelf/app/ui/`
