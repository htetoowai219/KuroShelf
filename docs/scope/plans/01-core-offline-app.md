# 01. Core Offline App

- **Date:** 2026-11-30
- **Phase:** 01 — Core Offline App
- **Project Mode:** Prototype / MVP
- **Build Approach:** Tracer Bullet
- **Status:** Verified
- **Stack & Libraries:** Native Android — Kotlin 2.x, Gradle Kotlin DSL + Version Catalog (`libs.versions.toml`), Jetpack Compose (Material 3), Navigation Compose, Room (SQLite) + KSP, Kotlin Coroutines & `StateFlow`, `java.time.LocalDate` (`minSdk = 26`, `compileSdk = 35`, `targetSdk = 35`), manual DI (`AppContainer`), JUnit 4 unit tests.

## Summary
Phase 01 stands up the native Android scaffold, Room local database, minimalist pink design system, and all three core offline skincare pillars—PAO Shelf with derived expiry statuses, AM/PM Routine CRUD with automatic local-midnight reset and Shelf linking, and Skincare Wishlist with one-tap bidirectional `Wishlist ↔ Shelf` handoffs—paired with built-in minimalist vector illustrations for the all-black cat mascot. Following the Tracer Bullet approach, we build the Gradle/theme shell and Room domain engine first, then ship each vertical slice (Shelf → Routines → Wishlist + Handoffs → Mascot polish) wired end to end against real local persistence.

## Rationale & Trade-Offs
- **Chosen direction:** Native Kotlin + Jetpack Compose + Room. JDK 17 and Android SDK 35 are already installed locally, Room provides rock-solid offline SQLite persistence with reactive `Flow` queries, and Phase 02's three Android OS surfaces (Jetpack Glance home-screen widget, offline local notifications, and Android Share Sheet intent target) become first-class with zero native-bridge friction.
- **Runner-up considered:** React Native (Expo) + SQLite. Skipped because Phase 02's interactive Android widget and Share Sheet receiver would still require custom native Kotlin modules, adding dual-toolchain overhead for a single-platform Android app.
- **Trade-off accepted:** Manual DI via a lightweight `AppContainer` on `Application` instead of Hilt/Dagger, and explicit up/down reorder controls instead of complex drag-and-drop gesture libraries—keeping Phase 01 fast, debuggable, and low-boilerplate while remaining easy to extend in Phases 02–03.

## Requirements & Acceptance Criteria
- **AC-1 (Fast PAO Shelf Entry & Statuses):** Adding a bottle requires only `name` and `paoMonths` (defaulting to `12M` with quick-select chips `3M`, `6M`, `12M`, `24M`, `Custom` and `Opened today` / `Unopened` toggle) so logging takes under 15 seconds. Expiry date and status (`Unopened`, `Active`, `Expiring Soon` at ≤30 days left, `Expired` at <0 days left, `Finished`) are derived automatically and filterable.
- **AC-2 (Shelf Quick Actions & Unlink Preservation):** `Unopened` bottles offer one-tap `"Open Today"`; active/expiring/expired bottles offer `"Finish"`, which marks the bottle `Finished`, unlinks any routine step referencing it (`linkedProductId = null`, `needsRelink = true`) while preserving routine order and showing a subtle `"Unlinked"` badge, and prompts a one-tap `"Add to Wishlist (Repurchase)"` action.
- **AC-3 (AM/PM Routines CRUD, Reorder & Daily Reset):** Users can add, edit, reorder, and delete steps for both `AM` and `PM` routines, either standalone or linked to an active/unopened Shelf bottle. Checking off steps updates progress immediately and automatically resets when the device's local calendar date advances past `lastCheckedDate` (local midnight `00:00`).
- **AC-4 (Skincare Wishlist & Move-to-Shelf Handoff):** Users can create, edit, filter (`All`, `To-Try`, `Repurchase`), and delete wishlist items (name, optional brand, category, price, URL, notes, priority). Tapping `"Move to Shelf"` opens a compact sheet (`Unopened` or `Opened Today` + PAO quick-chips) and atomically inserts the Shelf bottle and removes the wishlist item.
- **AC-5 (Minimalist Pink UI & Black Cat Mascot):** All screens follow the flat, crisp minimalist pink theme (blush/rose accents, off-white/warm cream surfaces, high-contrast dark charcoal text; no muddy gradients or emoji clutter) and render built-in Compose vector `KuroMascot` states (`IDLE_LOUNGE`, `AM_COMPLETE`, `PM_SHEET_MASK`, `EXPIRY_ALERT`, `EMPTY_CURIOUS`) across the Home header and empty states.
- **AC-6 (Offline Persistence & Input Validation):** All Shelf, Routine, and Wishlist mutations persist across full app restarts via Room SQLite with zero network calls. Blank names and non-positive custom PAO months (`<= 0`) are rejected inline with clear validation feedback.

## Technical Design

### Files & Module Layout
- `settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `gradle.properties`, `gradle/wrapper/*` — Root Gradle Kotlin DSL build and version catalog (new).
- `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml` — Android app module config (`com.kuroshelf.app`, `minSdk = 26`, `compileSdk = 35`, `targetSdk = 35`) and manifest (new).
- `app/src/main/java/com/kuroshelf/app/KuroShelfApp.kt` — `Application` subclass holding `AppContainer` (database + repositories) (new).
- `app/src/main/java/com/kuroshelf/app/MainActivity.kt` — Single-activity Compose host with `KuroShelfTheme` and `KuroShelfNavHost` (new).
- `app/src/main/java/com/kuroshelf/app/data/local/KuroShelfDatabase.kt` — Room database (`version = 1`) + `LocalDate` / enum `TypeConverters` (new).
- `app/src/main/java/com/kuroshelf/app/data/local/entity/ShelfProductEntity.kt` — Room entity for `shelf_products` (new).
- `app/src/main/java/com/kuroshelf/app/data/local/entity/RoutineStepEntity.kt` — Room entity for `routine_steps` (new).
- `app/src/main/java/com/kuroshelf/app/data/local/entity/WishlistItemEntity.kt` — Room entity for `wishlist_items` (new).
- `app/src/main/java/com/kuroshelf/app/data/local/dao/ShelfProductDao.kt` — Reactive `Flow` queries and CRUD for shelf products (new).
- `app/src/main/java/com/kuroshelf/app/data/local/dao/RoutineStepDao.kt` — Queries for AM/PM ordered steps, check-off updates, reorder, and unlink-by-productId (new).
- `app/src/main/java/com/kuroshelf/app/data/local/dao/WishlistItemDao.kt` — Reactive `Flow` queries and CRUD for wishlist items (new).
- `app/src/main/java/com/kuroshelf/app/domain/model/Enums.kt` — `ProductCategory`, `ProductStatus`, `RoutinePeriod`, `WishlistType`, `WishlistPriority`, `MascotState` (new).
- `app/src/main/java/com/kuroshelf/app/domain/PaoCalculator.kt` — Pure Kotlin functions computing `expiryDate`, `daysRemaining`, and `ProductStatus` given a `LocalDate` (new).
- `app/src/main/java/com/kuroshelf/app/domain/RoutineLogic.kt` — Pure Kotlin helpers for `isCheckedToday`, completion detection, and `MascotState` derivation (new).
- `app/src/main/java/com/kuroshelf/app/data/repository/KuroShelfRepository.kt` — Single cohesive repository coordinating Shelf, Routine, Wishlist, and atomic Room transactions (`finishProduct`, `deleteProduct`, `moveWishlistItemToShelf`, `reorderRoutineStep`) (new).
- `app/src/main/java/com/kuroshelf/app/ui/theme/Theme.kt`, `Color.kt`, `Type.kt` — Flat minimalist pink palette, typography, and Material 3 theme tokens (new).
- `app/src/main/java/com/kuroshelf/app/ui/components/KuroMascot.kt` — Compose Canvas / Vector black cat illustrations for all 5 `MascotState` values (new).
- `app/src/main/java/com/kuroshelf/app/ui/components/SharedComponents.kt` — Flat chip rows, category picker, PAO quick-select chips, status pill, empty state card (new).
- `app/src/main/java/com/kuroshelf/app/ui/routines/RoutinesViewModel.kt`, `RoutinesScreen.kt`, `RoutineStepSheet.kt` — Home/Routines tab state, UI, and Add/Edit/Link bottom sheet (new).
- `app/src/main/java/com/kuroshelf/app/ui/shelf/ShelfViewModel.kt`, `ShelfScreen.kt`, `ShelfProductSheet.kt` — Shelf tab state, filter bar, `<15s` Add/Edit sheet, and Finish → Repurchase prompt (new).
- `app/src/main/java/com/kuroshelf/app/ui/wishlist/WishlistViewModel.kt`, `WishlistScreen.kt`, `WishlistItemSheet.kt`, `MoveToShelfSheet.kt` — Wishlist tab state, CRUD sheet, and 1-tap Move-to-Shelf sheet (new).
- `app/src/main/java/com/kuroshelf/app/ui/navigation/KuroShelfNavHost.kt` — 3-tab bottom navigation (`Routines`, `Shelf`, `Wishlist`) (new).
- `app/src/test/java/com/kuroshelf/app/domain/PaoCalculatorTest.kt` & `RoutineLogicTest.kt` — JUnit 4 unit tests for PAO boundaries, daily reset, and mascot state derivation (new).

### Data Model / State Shape

**1. `shelf_products` (`ShelfProductEntity`)**
- `id: Long` (PK, autoGenerate)
- `name: String` (non-empty)
- `brand: String?` (nullable)
- `category: ProductCategory` (`CLEANSER`, `TONER`, `SERUM`, `MOISTURIZER`, `SPF`, `TREATMENT`, `MASK`, `OTHER`; default `OTHER`)
- `paoMonths: Int` (`> 0`, default `12`)
- `openedDate: LocalDate?` (ISO-8601 string in SQLite; `null` = `Unopened`)
- `finishedDate: LocalDate?` (ISO-8601 string in SQLite; non-null = `Finished`)
- `createdAt: Long` (epoch millis)

**2. `routine_steps` (`RoutineStepEntity`)**
- `id: Long` (PK, autoGenerate)
- `period: RoutinePeriod` (`AM`, `PM`)
- `title: String` (non-empty; auto-filled from linked product name when linking, editable)
- `sortOrder: Int` (0-based within `period`)
- `linkedProductId: Long?` (nullable FK → `shelf_products(id)`, `ON DELETE SET NULL`, indexed)
- `needsRelink: Boolean` (default `false`; set `true` when linked bottle is finished or deleted, cleared when re-linked or explicitly converted to standalone)
- `lastCheckedDate: LocalDate?` (ISO-8601 string in SQLite; `null` = unchecked)

**3. `wishlist_items` (`WishlistItemEntity`)**
- `id: Long` (PK, autoGenerate)
- `name: String` (non-empty)
- `brand: String?` (nullable)
- `category: ProductCategory` (default `OTHER`)
- `listType: WishlistType` (`TO_TRY`, `REPURCHASE`; default `TO_TRY`)
- `price: String?` (nullable freeform/currency string e.g. `"$18"` or `"18.50"`)
- `url: String?` (nullable)
- `notes: String?` (nullable)
- `priority: WishlistPriority` (`LOW`, `MEDIUM`, `HIGH`; default `MEDIUM`)
- `createdAt: Long` (epoch millis)

### Interface Surface (UI Screens & States)

| Screen | Primary Controls & Flows | Empty / Edge States |
|---|---|---|
| **Routines (Home)** | Contextual `KuroMascot` header + near-expiry summary chip (if any shelf item is `Expiring Soon` / `Expired`); `AM` / `PM` segmented toggle; progress pill (`X / Y done`); ordered step cards with checkbox, linked bottle subtitle or `"Unlinked"` badge, up/down reorder controls, tap-to-edit; `+` FAB → `RoutineStepSheet` (standalone or pick from active/unopened Shelf bottles). | Empty `AM` or `PM` list renders `EMPTY_CURIOUS` mascot + `"Add your first AM/PM step"` CTA. Completed `AM` shows `AM_COMPLETE`; completed `PM` shows `PM_SHEET_MASK`. |
| **Shelf** | Horizontal status filter chips (`All`, `Active`, `Expiring Soon`, `Expired`, `Unopened`, `Finished`); product cards with category tag, brand, PAO remaining badge (`"42d left"`, `"Expires today"`, `"Expired 3d ago"`, `"Unopened"`, `"Finished"`), inline `"Open Today"` (on `Unopened`) and `"Finish"` (on open bottles); tap card to edit/delete; `+` FAB → `ShelfProductSheet` (`name` + PAO chips + Opened Today/Unopened toggle). | Empty Shelf or empty filter renders `EMPTY_CURIOUS` mascot + `"Add a bottle"` CTA. Finishing a bottle opens confirmation dialog offering `"Add to Wishlist (Repurchase)"` or `"Done"`. |
| **Wishlist** | Segmented filter (`All`, `To-Try`, `Repurchase`); item cards with `listType` badge, priority indicator, optional brand/price/notes/link preview, inline `"Move to Shelf"` button; tap card to edit/delete; `+` FAB → `WishlistItemSheet`. | Empty Wishlist renders `EMPTY_CURIOUS` mascot + `"Save something to try"` CTA. `"Move to Shelf"` opens `MoveToShelfSheet` (`Unopened` / `Opened Today` + PAO chips). |

### Value Sourcing & Key Invariants
- **`expiryDate`:** Derived as `openedDate.plusMonths(paoMonths.toLong())` when `openedDate != null`, else `null` · invariant: never persisted separately so edits to `openedDate` or `paoMonths` immediately recalculate.
- **`daysRemaining`:** Derived as `ChronoUnit.DAYS.between(today, expiryDate)` where `today = LocalDate.now()` (injected into `PaoCalculator` for deterministic tests).
- **`ProductStatus`:** Derived strictly in precedence order:
  1. `finishedDate != null` → `Finished`
  2. `openedDate == null` → `Unopened`
  3. `daysRemaining < 0` → `Expired`
  4. `daysRemaining <= 30` → `Expiring Soon`
  5. Otherwise → `Active`
- **`isCheckedToday`:** Derived as `step.lastCheckedDate == today` (`LocalDate.now()`). Toggling ON writes `lastCheckedDate = today`; toggling OFF writes `lastCheckedDate = null` · invariant: checklists reset automatically at local midnight (`00:00`) without background jobs.
- **Unlink-on-Finish / Delete:** Inside a Room transaction, `finishProduct(id)` sets `finishedDate = today` and updates all `routine_steps WHERE linkedProductId = id` to `linkedProductId = null, needsRelink = true`. `deleteProduct(id)` updates matching `routine_steps` to `linkedProductId = null, needsRelink = true` before deleting the product row.
- **Home `MascotState` precedence:**
  1. Selected tab (`AM` or `PM`) has ≥1 step and all steps `isCheckedToday` → `AM_COMPLETE` (for `AM`) or `PM_SHEET_MASK` (for `PM`)
  2. Else if any Shelf product has derived status `Expiring Soon` or `Expired` → `EXPIRY_ALERT`
  3. Else → `IDLE_LOUNGE`
- **Minimalist Pink Theme Tokens (`Color.kt`):** Off-white/warm cream background (`#FFF9FA`), crisp white card surface (`#FFFFFF`) with hairline blush border (`#F4DCE3`), soft blush container (`#FDEBF0`), rose accent (`#D96B8A`), deep charcoal primary text (`#241F21`), muted charcoal secondary text (`#6B5E63`), muted status accents (sage for Active, warm amber for Expiring Soon, soft crimson for Expired), and jet black (`#1A1718`) for `KuroMascot`.

### Security, Validation & Edge Cases
- **Offline Boundary:** No `INTERNET` permission in `AndroidManifest.xml` for Phase 01; all data stays in app-private Room SQLite storage.
- **Input Validation:** Trim strings before save; reject blank `name`/`title` and non-positive `paoMonths` (`<= 0` or `> 120`) with inline helper text; disable Save until valid.
- **Date Edge Cases:** If the app stays open across midnight, recompute `today` on `ON_RESUME` lifecycle tick in `RoutinesViewModel` and `ShelfViewModel` so UI updates without requiring a force-close.

## Build Plan
- [x] 1. **Gradle & Android App Scaffold + Minimalist Pink Theme:** Create root/app Gradle Kotlin DSL files, `libs.versions.toml`, Gradle wrapper, `AndroidManifest.xml`, `KuroShelfTheme` (`Color.kt`, `Type.kt`, `Theme.kt`), `MainActivity`, and 3-tab `KuroShelfNavHost` shell. *(satisfies AC-5)*
- [x] 2. **Room Database, Domain Engine & Unit Tests:** Implement `Enums.kt`, `ShelfProductEntity`, `RoutineStepEntity`, `WishlistItemEntity`, DAOs, `KuroShelfDatabase`, `KuroShelfRepository`, `KuroShelfApp`/`AppContainer`, pure `PaoCalculator` & `RoutineLogic`, and JUnit 4 unit tests (`PaoCalculatorTest`, `RoutineLogicTest`). *(satisfies AC-1, AC-3, AC-6)*
- [x] 3. **PAO Shelf Vertical Slice:** Build `ShelfViewModel`, `ShelfScreen` (status filter chips, PAO countdown badges, inline `"Open Today"` & `"Finish"` actions), and `<15s` `ShelfProductSheet` with inline validation. *(satisfies AC-1, AC-2, AC-6)*
- [x] 4. **AM/PM Routines Vertical Slice:** Build `RoutinesViewModel`, `RoutinesScreen` (AM/PM segmented toggle, progress pill, midnight-reset check-off, up/down reorder, `"Unlinked"` badge), and `RoutineStepSheet` (standalone or Shelf bottle picker). *(satisfies AC-2, AC-3, AC-6)*
- [x] 5. **Wishlist & Bidirectional Handoffs:** Build `WishlistViewModel`, `WishlistScreen`, `WishlistItemSheet`, `MoveToShelfSheet`, and wire both atomic handoffs (`Finish bottle → Repurchase Wishlist` and `Wishlist → Move to Shelf`). *(satisfies AC-2, AC-4, AC-6)*
- [x] 6. **Black Cat Mascot Illustrations & End-to-End Verification Build:** Implement `KuroMascot` Compose vector illustrations for all 5 states, wire into Home header and all empty states, add `ON_RESUME` date refresh, and verify `./gradlew testDebugUnitTest` and `./gradlew assembleDebug` pass cleanly. *(satisfies AC-5, AC-6)*

## Implementation Notes
- Bootstrapped Gradle 8.7 wrapper with AGP 8.6.1, Kotlin 2.0.21, KSP 2.0.21-1.0.27, Compose BOM 2024.10.01, and Room 2.6.1.
- Added a minimalist black cat vector launcher icon at `app/src/main/res/drawable/ic_launcher_kuro.xml` and `themes.xml` / `strings.xml` resources for clean debug APK packaging.

## Verification Checklist
### Build & Static Checks
- [x] `./gradlew testDebugUnitTest` passes with zero failures (covering `PaoCalculator` status boundaries at 31d / 30d / 0d / -1d, `Unopened` / `Finished` precedence, `RoutineLogic` midnight reset, and `MascotState` precedence).
- [x] `./gradlew assembleDebug` succeeds cleanly and outputs `app/build/outputs/apk/debug/app-debug.apk`.

### System Integration & Wiring
- [x] `KuroShelfApp` is registered in `AndroidManifest.xml` (`android:name=".KuroShelfApp"`) and provides `AppContainer` to all 3 screen ViewModels.
- [x] All 3 bottom-navigation tabs (`Routines`, `Shelf`, `Wishlist`) navigate cleanly without crashes, orphaned screens, or hardcoded mock data.
- [x] `AndroidManifest.xml` does not request `INTERNET` permission (strictly offline-first).

### Functional & Acceptance Checks
- [x] **AC-1:** Adding a bottle with only `name` + default `12M` PAO succeeds in one sheet submit; derived `expiryDate` and status badges (`Unopened`, `Active`, `Expiring Soon` ≤30d, `Expired` <0d, `Finished`) display and filter accurately.
- [x] **AC-2:** Tapping `"Open Today"` on an `Unopened` bottle sets `openedDate = today` and moves it to `Active`; tapping `"Finish"` on a bottle linked to a routine step marks it `Finished`, sets `needsRelink = true` (`"Unlinked"` badge visible on the routine step without deleting it), and offers 1-tap `"Add to Wishlist (Repurchase)"`.
- [x] **AC-3:** Adding, editing, reordering, deleting, and checking off `AM` and `PM` steps persists in Room; steps checked on a prior `LocalDate` render unchecked on the new day.
- [x] **AC-4:** Creating, editing, filtering (`All` / `To-Try` / `Repurchase`), and deleting wishlist items persists in Room; tapping `"Move to Shelf"` atomically creates the `ShelfProductEntity` and removes the `WishlistItemEntity`.
- [x] **AC-5:** All 5 `KuroMascot` states (`IDLE_LOUNGE`, `AM_COMPLETE`, `PM_SHEET_MASK`, `EXPIRY_ALERT`, `EMPTY_CURIOUS`) are wired and rendered in the flat minimalist pink UI with zero muddy gradients or emoji clutter.
- [x] **AC-6:** Blank names and custom PAO `<= 0` are blocked with inline validation; all entities persist across process restart.
