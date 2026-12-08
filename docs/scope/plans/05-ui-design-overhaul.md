# 05. UI Design Overhaul

- **Date:** 2026-12-07
- **Phase:** 05 — UI Design Overhaul
- **Project Mode:** Prototype / MVP
- **Build Approach:** Tracer Bullet
- **Status:** Developed
- **Stack & Libraries:** Existing Native Android stack — Kotlin 2.0.21, Jetpack Compose BOM 2024.10.01 (Material 3, `material-icons-extended`), Navigation Compose 2.8.3, Jetpack Glance 1.1.1, Preferences DataStore 1.1.1, Room 2.6.1 (schema unchanged), JUnit 4 + bundled offline static `.ttf` fonts (`Outfit`, `DM Sans`, `JetBrains Mono`) in `app/src/main/res/font/` (zero new Gradle dependencies, zero `INTERNET` permission)

## Summary
Overhaul the entire KuroShelf UI—all three main screens (`Routines`, `PAO Shelf`, `Wishlist`), all eight modal bottom sheets, the shared navigation bar, `KuroMascot` palette integration, and `RoutineGlanceWidget`—to match the Stitch `KuroShelf` design system (**Sakura Porcelain** light mode and **Midnight Berry** dark mode, flat `1dp` hairline layering, and `Outfit` / `DM Sans` / `JetBrains Mono` typography). All Stitch cat JPEG images are replaced by the existing animated Canvas `KuroMascot` composable, while preserving every existing behavior (`System` / `Light` / `Dark` mode selection, `Today` / `All days` routine filtering, routine step `▲/▼` reordering, `Unopened` / `Finished` Shelf filters, ratings & reviews, `Move to Shelf`, reminders, and JSON backup).

## Rationale & Trade-Offs
- **Chosen direction:** Extend `KuroColorPalette` (`LocalKuroColors`) with the `Sakura Porcelain` and `Midnight Berry` token hierarchy and bundle static `.ttf` font files directly in `app/src/main/res/font/`. This preserves zero-network offline guarantees, keeps the reactive `KuroColors` + Glance `widgetColor` architecture intact, and prevents Google Play Services runtime font failures.
- **Runner-up considered:** Using Android Downloadable Fonts (`ui-text-google-fonts`) or keeping system `SansSerif` / `Monospace` defaults. Downloadable fonts violate strict offline-first operation on cold launch; system fonts lose Stitch's editorial typography (`Outfit` headlines + tabular `JetBrains Mono` metadata).
- **Trade-off accepted:** Jetpack Glance (`RoutineGlanceWidget`) keeps system `FontFamily.SansSerif` and `FontFamily.Monospace` because OEM launchers do not reliably render custom app `.ttf` resources inside `RemoteViews`, while adopting the full `Sakura Porcelain` and `Midnight Berry` colors and flat proportions. Per-tab headers follow Stitch (sticky Top Utility Bar on `Routines` only; editorial headers on `PAO Shelf` and `Wishlist`) and routine step reordering keeps compact subtle `▲/▼` icon buttons on `RoutineStepCard`.

## Requirements & Acceptance Criteria
- **AC-1 (`Sakura Porcelain` & `Midnight Berry` Design Tokens + Offline Typography):** `Color.kt`, `Theme.kt`, `Type.kt`, and `res/values*/themes.xml` implement the Stitch token hierarchy (`Sakura Porcelain` `#F8F9FC`/`#FFFFFF`/`#FCEAF1`/`#B81D56`/`#181D27`; `Midnight Berry` `#0E101A`/`#0B0D15`/`#161927`/`#281C33`/`#F472B6`/`#F4F6FB`), `1dp` hairline `outlineVariant` borders (`0dp` elevation), pill/card radii (`12dp` cards, `16dp` sheet tops, `999dp` pills/buttons), and bundled offline `Outfit`, `DM Sans`, and `JetBrains Mono` (`tnum`) styles with zero `INTERNET` permission added.
- **AC-2 (Canvas `KuroMascot` Everywhere, Zero Stitch Cat JPEGs):** No Stitch JPEG images (`kuro_*_cat.jpg` or bitmap cat photos) are added to the codebase. The existing Canvas `KuroMascot` appears in the `Routines` sticky top bar (`36dp` mini avatar), the `Routines` Hero Progress Card (`64dp`), the `PAO Shelf` header (`64dp`), the `Wishlist` header (`64dp`), empty states, and `FinishBottleSheet`, with dark-mode backdrop/rim colors harmonized to `Midnight Berry` (`#281C33` / `#282E45` / `#F472B6`).
- **AC-3 (`RoutinesScreen` Sticky Top Bar, Hero Progress Card & Step Cards):** `RoutinesScreen` renders a sticky top bar (`KuroMascot` mini badge + `KuroShelf` + circular Appearance / Backup / Reminders icon buttons), followed by the Hero Progress Card (`SurfaceContainerLow`, `Daily Ritual` eyebrow, dynamic period/completion title & helper message, clickable expiring-bottle alert strip when `expiringOrExpiredCount > 0`, and progress bar + `JetBrains Mono` `completed / total done`), AM/PM pill toggle + `Today`/`All days` filter, `Morning Steps`/`Evening Steps` count header, and redesigned `RoutineStepCard` items retaining `▲/▼` reordering and click-to-edit.
- **AC-4 (`ShelfScreen` & `WishlistScreen` Overhaul):** `ShelfScreen` renders the editorial header with `KuroMascot`, the 3-column **Shelf Health Summary Strip** (`Active`, `Expiring soon`, `Expired` counts sourced from full shelf state in `JetBrains Mono`, tappable to toggle filter), all 6 filter chips (`All`, `Active`, `Expiring Soon`, `Expired`, `Unopened`, `Finished`), and updated `ShelfProductCard`s preserving `Open Today`, `Finish`, and star rating/review cards + `Edit Review`. `WishlistScreen` renders the editorial header with `KuroMascot(WISHLIST_DREAMING)`, filter chips (`All`, `To-Try`, `Repurchase`), and updated `WishlistItemCard`s with top badges, tabular right-aligned price in `JetBrains Mono`, divider-separated notes, URL preview, and `Move to Shelf`.
- **AC-5 (All 8 Modal Sheets & Bottom Navigation Bar):** The bottom `NavigationBar` (`KuroShelfNavHost`) adopts flat `SurfaceContainerLowest` + `1dp` top `outlineVariant` border and `SurfaceContainerLow` active pill indicator. All 8 modal sheets (`RoutineStepSheet`, `ShelfProductSheet`, `WishlistItemSheet`, `FinishBottleSheet`, `MoveToShelfSheet`, `AppearanceSheet`, `RemindersSheet`, `BackupSheet`) adopt `16dp` top radius, `1dp` hairline drag handles, Stitch sheet headers with circular `×` close button, full-pill primary CTAs, updated Stitch form/chip/card styling, and updated `AppearanceSheet` copy referencing `Sakura Porcelain` and `Midnight Berry`.
- **AC-6 (`RoutineGlanceWidget` & Regression Safety):** `RoutineGlanceWidget` renders the updated `LightKuroPalette` and `DarkKuroPalette` tokens cleanly for `System` (`ColorProvider(day, night)`), `Light`, and `Dark` modes; all unit tests pass and `./gradlew testDebugUnitTest assembleDebug` succeeds cleanly.

## Technical Design

### Files & Module Layout
- `app/src/main/res/font/` — *(new directory)* Static `.ttf` files: `outfit_bold.ttf`, `outfit_semibold.ttf`, `dm_sans_regular.ttf`, `dm_sans_medium.ttf`, `dm_sans_semibold.ttf`, `jetbrains_mono_medium.ttf`.
- `app/src/main/res/values/themes.xml` — *(modified)* Light window launch colors updated to `Sakura Porcelain` (`#F8F9FC` statusBar/windowBackground, `#FFFFFF` navigationBar, `windowLightStatusBar = true`).
- `app/src/main/res/values-night/themes.xml` — *(modified)* Dark window launch colors updated to `Midnight Berry` (`#0E101A` windowBackground/statusBar, `#0B0D15` navigationBar, `windowLightStatusBar = false`).
- `app/src/main/java/com/kuroshelf/app/ui/theme/Color.kt` — *(modified)* Expanded `KuroColorPalette` with full `Sakura Porcelain` (`LightKuroPalette`) and `Midnight Berry` (`DarkKuroPalette`) surface, primary, secondary, tertiary, warning, error, outline, and status badge tokens, plus `KuroColors` accessors.
- `app/src/main/java/com/kuroshelf/app/ui/theme/Type.kt` — *(modified)* `OutfitFamily`, `DmSansFamily`, `JetBrainsMonoFamily`, `kuroTypography(palette)`, and `monoTabularStyle()` helper (`tnum`).
- `app/src/main/java/com/kuroshelf/app/ui/theme/Theme.kt` — *(modified)* Update `KuroLightColorScheme`, `KuroDarkColorScheme`, and `KuroShapes` (`small = 8.dp`, `medium = 12.dp`, `large = 16.dp`) inside `KuroShelfTheme`.
- `app/src/main/java/com/kuroshelf/app/ui/components/KuroMascot.kt` — *(modified)* Harmonize dark-mode backdrop/rim colors with `Midnight Berry` tokens and add optional compact circular mini-badge framing support (`showDarkBackdrop` / border sizing for `36dp`).
- `app/src/main/java/com/kuroshelf/app/ui/components/SharedComponents.kt` — *(modified)* Update `KuroFlatCard` (`12dp` radius, `outlineVariant` border), `KuroChip` (`Primary`/`OnPrimary` active fill), `KuroPillBadge`, `ProductStatusBadge`, `KuroPrimaryButton` (`RoundedCornerShape(999.dp)`), `KuroSecondaryButton`, `kuroTextFieldColors()`, `KuroEmptyState`, and add `KuroModalSheetHeader` + `KuroCircleIconButton`.
- `app/src/main/java/com/kuroshelf/app/ui/navigation/KuroShelfNavHost.kt` — *(modified)* Flat Stitch bottom navigation bar (`SurfaceContainerLowest`, `1dp` top `outlineVariant` hairline, `SurfaceContainerLow` active indicator pill, active `Primary` tint).
- `app/src/main/java/com/kuroshelf/app/ui/routines/RoutinesScreen.kt` — *(modified)* Sticky top utility bar (`KuroMascot` `36dp` mini badge + `KuroShelf` + circular Appearance/Backup/Reminders buttons), Cat-Companion Hero Progress Card with `LinearProgressIndicator` & mono counter, AM/PM segmented control + `Today`/`All days` filter, steps section count header, `RoutineStepCard` with compact `▲/▼` reorder buttons, and `CircleShape` FAB.
- `app/src/main/java/com/kuroshelf/app/ui/shelf/ShelfViewModel.kt` — *(modified)* Add `activeCount`, `expiringSoonCount`, and `expiredCount` to `ShelfUiState` from full shelf list.
- `app/src/main/java/com/kuroshelf/app/ui/shelf/ShelfScreen.kt` — *(modified)* Editorial header with `KuroMascot`, 3-column Shelf Health Summary Strip, filter chips, redesigned `ShelfProductCard` preserving all actions (`Open Today`, `Finish`, review stars, `Edit Review`), and `CircleShape` FAB.
- `app/src/main/java/com/kuroshelf/app/ui/wishlist/WishlistScreen.kt` — *(modified)* Editorial header with `KuroMascot(WISHLIST_DREAMING)`, filter chips, redesigned `WishlistItemCard` with top-right tabular price (`JetBrains Mono`), divider-separated notes, URL preview, `Move to Shelf`, and `CircleShape` FAB.
- `app/src/main/java/com/kuroshelf/app/ui/routines/RoutineStepSheet.kt` — *(modified)* Stitch `Add / Edit Routine Step` sheet styling (header + `×` button, period chips with sun/moon icons, 7 circular weekday pills + presets + mono summary, bottle link selection cards with check indicators, full-pill primary CTA, preserved edit/delete).
- `app/src/main/java/com/kuroshelf/app/ui/shelf/ShelfProductSheet.kt` — *(modified)* Stitch `Add / Edit to Shelf` sheet styling (header + `×`, tabular PAO chips + custom input, `Opened Today`/`Unopened` chips, optional date picker trigger, category chips, full-pill CTA, preserved edit/delete).
- `app/src/main/java/com/kuroshelf/app/ui/wishlist/WishlistItemSheet.kt` — *(modified)* Stitch `Add / Edit to Wishlist` sheet styling (header + `×`, `List`/`Priority`/`Category` chips, side-by-side Brand & tabular Price fields, optional Link & Notes, full-pill CTA, preserved edit/delete).
- `app/src/main/java/com/kuroshelf/app/ui/shelf/FinishBottleSheet.kt` — *(modified)* Update surfaces, typography, star colors, and full-pill CTA to `Sakura Porcelain` / `Midnight Berry` tokens.
- `app/src/main/java/com/kuroshelf/app/ui/wishlist/MoveToShelfSheet.kt` — *(modified)* Update surfaces, header, PAO chips, and full-pill CTA to new tokens.
- `app/src/main/java/com/kuroshelf/app/ui/appearance/AppearanceSheet.kt` — *(modified)* Update styling + theme descriptions (`"Sakura Porcelain — crisp white & vibrant rose"` and `"Midnight Berry — obsidian slate & sakura bloom"`).
- `app/src/main/java/com/kuroshelf/app/ui/reminders/RemindersSheet.kt` — *(modified)* Update surfaces, cards, switches, TimePicker colors, and headers to new tokens.
- `app/src/main/java/com/kuroshelf/app/ui/backup/BackupSheet.kt` — *(modified)* Update surfaces, cards, buttons, status banners, and headers to new tokens.
- `app/src/main/java/com/kuroshelf/app/ui/widget/RoutineGlanceWidget.kt` — *(modified)* Consume redesigned `LightKuroPalette` and `DarkKuroPalette` colors across header, badge, AM/PM pill, empty state, and step rows.

### Data Model / State Shape
- **Database / Preferences:** Zero Room schema changes (`v2`) and zero DataStore key changes (`ThemeMode` continues storing `"system"`, `"light"`, `"dark"`).
- **`ShelfUiState` (`ui/shelf/ShelfViewModel.kt`):**
  ```kotlin
  data class ShelfUiState(
      val selectedFilter: ShelfFilter = ShelfFilter.ALL,
      val items: List<ShelfProductUiItem> = emptyList(),
      val totalCount: Int = 0,
      val activeCount: Int = 0,
      val expiringSoonCount: Int = 0,
      val expiredCount: Int = 0,
      val expiringOrExpiredCount: Int = 0
  )
  ```
- **Color Tokens (`ui/theme/Color.kt`):**
  - **Light (`Sakura Porcelain`):**
    - Surfaces: `background`/`surface = #F8F9FC`, `surfaceContainerLowest = #FFFFFF`, `surfaceContainerLow = #FCEAF1`, `surfaceContainer = #F9D5E5`, `surfaceContainerHigh = #F1F4F9`, `surfaceContainerHighest = #E4E8F0`
    - Brand & Borders: `primary = #B81D56`, `onPrimary = #FFFFFF`, `primaryContainer = #D92B6B`, `secondary = #9D2455`, `secondaryContainer = #F9D5E5`, `onSecondaryContainer = #181D27`, `outline = #64748B`, `outlineVariant = #E4E8F0`
    - Text: `onSurface = #181D27`, `onSurfaceVariant = #475569`, `textMuted = #64748B`
    - Semantic & Mascot: `tertiary/activeText = #0D7A5F`, `activeBg = #E6F4EF`, `warning/expiringText = #B45309`, `warningContainer/expiringBg = #FEF3C7`, `error/expiredText = #BE123C`, `errorContainer/expiredBg = #FFE4E6`, `unopenedBg = #F1F4F9`, `unopenedText = #475569`, `finishedBg = #E4E8F0`, `finishedText = #64748B`, `kuroBlack = #1A1718`
  - **Dark (`Midnight Berry`):**
    - Surfaces: `background`/`surface = #0E101A`, `surfaceContainerLowest = #0B0D15`, `surfaceContainerLow = #161927`, `surfaceContainer = #281C33`, `surfaceContainerHigh = #1E2235`, `surfaceContainerHighest = #282E45`
    - Brand & Borders: `primary = #F472B6`, `onPrimary = #2E071B`, `primaryContainer = #EC4899`, `secondary = #F9A8D4`, `secondaryContainer = #3B1D36`, `onSecondaryContainer = #FCE7F3`, `outline = #6E7899`, `outlineVariant = #282E45`
    - Text: `onSurface = #F4F6FB`, `onSurfaceVariant = #9EA6BF`, `textMuted = #6E7899`
    - Semantic & Mascot: `tertiary/activeText = #5EEAD4`, `activeBg = #112A28`, `warning/expiringText = #FBBF24`, `warningContainer/expiringBg = #342818`, `error/expiredText = #FDA4AF`, `errorContainer/expiredBg = #881337`, `unopenedBg = #1E2235`, `unopenedText = #9EA6BF`, `finishedBg = #161927`, `finishedText = #6E7899`, `kuroDarkBackdrop = #281C33`, `kuroDarkBackdropRing = #282E45`, `kuroDarkRim = #F472B6`

### Interface Surface
- **Top Bar (`RoutinesScreen`):** Sticky row over `Surface` with `1dp` bottom `outlineVariant` border — left: `36dp` circular `KuroMascot` + `KuroShelf` (`headlineMedium`); right: `36dp`–`40dp` circular outlined icon buttons (`Appearance`, `Backup`, `Reminders` with unread/active primary dot).
- **Hero Progress Card (`RoutinesScreen`):** `SurfaceContainerLow` (`12dp` radius, `1dp` `outlineVariant` border), `Daily Ritual` uppercase primary label, dynamic `displayMedium` title (`Morning Glow` / `Evening Wind-Down` / completion state), helper message, `64dp` `KuroMascot`, optional expiring-bottles banner linking to `Shelf`, `Checklist progress` + tabular `X / Y done`, and `8dp` rounded progress bar.
- **Shelf Health Summary Strip (`ShelfScreen`):** 3 equal-width `SurfaceContainerLowest` tiles (`12dp` radius, `1dp` `outlineVariant` border, or highlighted with `Primary` border when actively filtered): `Active` (`tertiary`), `Expiring soon` (`warning`), `Expired` (`error`) numbers in `JetBrains Mono`.
- **Modal Sheets (8 total):** Consistent `ModalBottomSheet` with `Surface` container, `16dp` top corner radius, `40dp x 4dp` `outlineVariant` drag handle, `KuroModalSheetHeader` (eyebrow + `Outfit` title + circular `×` button), and full-pill `Primary` submit buttons (`999dp`).

### Value Sourcing & Key Invariants
- **Hero Headline & Subtitle (`RoutinesScreen`):** Sourced from `uiState.mascotState` + `uiState.selectedPeriod` + `uiState.completedCount` / `uiState.totalCount` — invariant: celebrates completion when `totalCount > 0 && completedCount == totalCount`, warns gently on `MascotState.EXPIRY_ALERT`, otherwise shows period-appropriate greeting (`Morning Glow` for `AM`, `Evening Wind-Down` for `PM`).
- **Routine Checklist Progress Bar (`RoutinesScreen`):** Sourced from `if (uiState.totalCount == 0) 0f else uiState.completedCount.toFloat() / uiState.totalCount` — invariant: always clamped to `0f..1f`; `"0 / 0 done"` when empty.
- **Shelf Health Strip Counts (`ShelfScreen`):** Sourced from `ShelfUiState.activeCount`, `expiringSoonCount`, `expiredCount` computed in `ShelfViewModel` across **all** non-filtered shelf products (`mapped`) — invariant: counts remain stable when filter chips (`Unopened`, `Finished`, etc.) are switched; tapping a tile toggles that `ShelfFilter` (or resets to `ALL` if already active).
- **Wishlist Price Display (`WishlistScreen`):** Sourced from `WishlistItemEntity.price` — invariant: rendered top-right in `JetBrains Mono` (`tnum`) only when non-blank; never fabricated or reformatted destructively.

### Security, Validation & Edge Cases
- **Offline & Asset Integrity:** Fonts are bundled as static local `.ttf` assets in `res/font/`; no external font CDN requests or `INTERNET` permission are added. No Stitch cat JPEG files exist in `res/`.
- **Form Validation Preserved:** Required-field errors on `RoutineStepSheet` (title), `ShelfProductSheet` (product name + PAO 1–120 months), and `WishlistItemSheet` (item name), plus `FinishBottleSheet` review editing and `BackupSheet` JSON preview/confirmation remain unchanged functionally.

## Build Plan
- [x] 1. Bundle static `Outfit`, `DM Sans`, and `JetBrains Mono` `.ttf` fonts into `app/src/main/res/font/`, replace `Color.kt`, `Type.kt`, and `Theme.kt` with `Sakura Porcelain` & `Midnight Berry` tokens + `KuroShapes`, and update `res/values/themes.xml` + `res/values-night/themes.xml`. *(satisfies AC-1)*
- [x] 2. Update `KuroMascot.kt` (Midnight Berry dark backdrop/rim + compact circular mini-badge mode), `SharedComponents.kt` (flat `12dp` cards, pill chips/buttons, `KuroModalSheetHeader`, `KuroCircleIconButton`, `KuroEmptyState`, text field styling), and `KuroShelfNavHost.kt` (flat `1dp` top-bordered bottom navigation bar). *(satisfies AC-1, AC-2, AC-5)*
- [x] 3. Overhaul `RoutinesScreen.kt` (sticky Top Utility Bar, Cat-Companion Hero Progress Card with animated progress bar & expiring banner, AM/PM segmented pill + `Today`/`All days` filter, steps header, redesigned `RoutineStepCard` with compact `▲/▼` reorder controls, circular FAB). *(satisfies AC-2, AC-3)*
- [x] 4. Extend `ShelfViewModel.kt` (`activeCount`, `expiringSoonCount`, `expiredCount`) and overhaul `ShelfScreen.kt` (editorial header, 3-column Shelf Health Summary Strip, filter chips, redesigned `ShelfProductCard`s) and `WishlistScreen.kt` (editorial header, filter chips, redesigned `WishlistItemCard`s with right-aligned mono price). *(satisfies AC-2, AC-4)*
- [x] 5. Overhaul all 8 modal bottom sheets (`RoutineStepSheet.kt`, `ShelfProductSheet.kt`, `WishlistItemSheet.kt`, `FinishBottleSheet.kt`, `MoveToShelfSheet.kt`, `AppearanceSheet.kt`, `RemindersSheet.kt`, `BackupSheet.kt`) and update `RoutineGlanceWidget.kt` to consume the new `LightKuroPalette` & `DarkKuroPalette` tokens. *(satisfies AC-2, AC-5, AC-6)*
- [x] 6. Update/add any unit tests impacted by `ShelfUiState` (e.g., `ShelfHealthCountsTest` if desired), verify no Stitch cat JPEG assets exist, and run `./gradlew testDebugUnitTest assembleDebug`. *(satisfies AC-1..AC-6)*

## Implementation Notes
- Extracted pure `ShelfHealthSummary` / `computeShelfHealthSummary` helper in `ui/shelf/ShelfViewModel.kt` covered by `ShelfHealthSummaryTest.kt` to test Shelf health strip counts independently of filter selection.
- Added Material 3 `DatePickerDialog` in `ShelfProductSheet.kt` for editing opened bottle dates, and placed destructive delete actions (`Delete Step` / `Delete Bottle` / `Delete Item`) centered below the primary full-pill CTA so `KuroModalSheetHeader` matches Stitch's clean title + circular `×` layout.
- Retained backward-compatible color aliases on `KuroColorPalette` / `KuroColors` mapped to `Sakura Porcelain` and `Midnight Berry` alongside the full M3 container surface hierarchy.
- Addressed all `/check review` findings (`docs/reviews/2026-12-08-phase-05-ui-design-overhaul.md`): consumed outer `Scaffold` window insets on `NavHost` to eliminate nested system-bar padding gaps, added vertical scrolling to `MoveToShelfSheet`, raised unfilled star/ring/finished-badge/off-day contrast, synchronized `ShelfProductSheet` `"Opened Today"` reset and `DatePicker` surface colors, added `errorContainerColor` tokens in `kuroTextFieldColors()`, added overflow/weight guards in `RoutinesStickyTopBar` and `BackupSheet`, and removed unused `monoTabularStyle`.

## Verification Checklist
### Build & Static Checks
- [x] `./gradlew testDebugUnitTest assembleDebug` completes with exit code 0 and all unit tests pass.
- [x] `app/src/main/AndroidManifest.xml` still declares zero `android.permission.INTERNET` permission and Room schema stays at v2.
- [x] Zero Stitch cat JPEG files (`kuro_*_cat.jpg` / bitmap cat images) exist anywhere under `app/src/main/res/`.

### System Integration & Wiring
- [x] `Theme.kt` provides all `Sakura Porcelain` (`LightKuroPalette`) and `Midnight Berry` (`DarkKuroPalette`) tokens cleanly to Compose screens, sheets, `KuroMascot`, and `RoutineGlanceWidget`.
- [x] Bundled `.ttf` font resources (`outfit_*`, `dm_sans_*`, `jetbrains_mono_*`) load without missing-resource or runtime errors offline.

### Functional & Acceptance Checks
- [ ] **AC-1:** Inspecting light/dark themes shows `Sakura Porcelain` (`#F8F9FC` / `#FFFFFF` / `#FCEAF1` / `#B81D56`) in Light mode and `Midnight Berry` (`#0E101A` / `#0B0D15` / `#161927` / `#F472B6`) in Dark mode with `1dp` hairline borders and bundled `Outfit`/`DM Sans`/`JetBrains Mono` typography.
- [ ] **AC-2:** Animated Canvas `KuroMascot` renders crisply across the `Routines` top bar (`36dp`), `Routines` Hero card, `PAO Shelf` header, `Wishlist` header, empty states, and `FinishBottleSheet` in both Light and Dark modes.
- [ ] **AC-3:** `RoutinesScreen` sticky top bar opens Appearance, Backup, and Reminders sheets; Hero progress bar & mono counter update when checking steps; AM/PM, `Today`/`All days`, and `▲/▼` step reordering all work cleanly.
- [ ] **AC-4:** `ShelfScreen` 3-column Health Summary Strip shows accurate `Active`, `Expiring soon`, and `Expired` counts and filters cleanly alongside all 6 filter chips; `Open Today`, `Finish`, and `Edit Review` work; `WishlistScreen` shows mono prices and `Move to Shelf` works.
- [ ] **AC-5:** All 8 modal sheets open with Stitch headers (`×` close button), pill CTAs, preserved validation/editing/deletion, and updated `AppearanceSheet` mode switching (`System` / `Light` / `Dark`).
- [ ] **AC-6:** `RoutineGlanceWidget` updates colors cleanly when `ThemeMode` changes and keeps widget step toggling and AM/PM switching working.
