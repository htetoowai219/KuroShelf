# Code Review: Phase 05 — UI Design Overhaul (`2026-12-08`)

- **Project Mode:** Prototype / MVP
- **Scope:** 30 working-tree changes on `main` (`22` modified files, `6` font `.ttf` binaries in `app/src/main/res/font/`, `ShelfHealthSummaryTest.kt`, `docs/scope/plans/05-ui-design-overhaul.md`)
- **Reviewer:** `research` subagent (model: `pro`)
- **Verdict:** Changes requested

## Summary
The Phase 05 UI Design Overhaul faithfully implements the `Sakura Porcelain` and `Midnight Berry` design tokens, local static `Outfit` / `DM Sans` / `JetBrains Mono` typography, Canvas `KuroMascot` placements without Stitch JPEGs, filter-independent Shelf health summary tiles, all eight bottom sheets, and Jetpack Glance palette synchronization. No Blockers or regressions to offline/Room v2 guarantees were found, though three Major UI issues (double `WindowInsets` top gap from nested `Scaffold`s, non-scrollable `MoveToShelfSheet` when `"Custom"` PAO triggers the keyboard, and low-contrast `OutlineVariant` unfilled rating stars) and five Minor polish/contrast items should be addressed before release.

## Major
### 🟠 Nested `Scaffold`s re-apply `WindowInsets.systemBars` — `app/src/main/java/com/kuroshelf/app/ui/navigation/KuroShelfNavHost.kt:156-161`
- **Problem:** With `enableEdgeToEdge()` active in `MainActivity.kt:32`, the outer `Scaffold` passes `innerPadding` to `NavHost(modifier = Modifier.padding(innerPadding))` without `consumeWindowInsets(innerPadding)`. Each tab screen (`RoutinesScreen.kt:113-135`, `ShelfScreen.kt:91-113`, `WishlistScreen.kt:78-101`) wraps its content in a nested `Scaffold` using default `ScaffoldDefaults.contentWindowInsets` (`WindowInsets.systemBars`), applying status-bar top padding and navigation-bar bottom padding a second time.
- **Impact:** Creates a visible extra status-bar-height blank band above `RoutinesStickyTopBar` / tab headers and offsets floating action buttons higher than intended across all three tabs.
- **Suggested Fix:** Apply `Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)` on `NavHost` in `KuroShelfNavHost.kt`, or pass `contentWindowInsets = WindowInsets(0, 0, 0, 0)` on the three inner `Scaffold`s.

### 🟠 `MoveToShelfSheet` cannot scroll when `"Custom"` PAO opens the keyboard — `app/src/main/java/com/kuroshelf/app/ui/wishlist/MoveToShelfSheet.kt:62-69`
- **Problem:** Unlike the other form sheets (`RoutineStepSheet`, `ShelfProductSheet`, `WishlistItemSheet`, `FinishBottleSheet`, `RemindersSheet`, `BackupSheet`), `MoveToShelfSheet`'s root `Column` lacks `.verticalScroll(rememberScrollState())`. With Phase 05's taller header, summary `KuroFlatCard`, and `16.dp` spacing, selecting `"Custom"` PAO expands a text field and opens the IME (`imePadding()`).
- **Impact:** On smaller or landscape screens, the `"Move to Shelf"` primary button or header can clip off-screen with no scroll path.
- **Suggested Fix:** Add `.verticalScroll(rememberScrollState())` to the sheet's root `Column` in `MoveToShelfSheet.kt` (matching `ShelfProductSheet.kt:126`).

### 🟠 Unfilled rating stars have near-invisible contrast (`1.05:1`–`1.32:1`) — `app/src/main/java/com/kuroshelf/app/ui/shelf/FinishBottleSheet.kt:167`
- **Problem:** Unselected `Icons.Rounded.StarOutline` icons in `FinishBottleSheet.kt:167` and `ShelfScreen.kt:493` use `KuroColors.OutlineVariant` (`#E4E8F0` light / `#282E45` dark) over `SurfaceContainerLowest` / `SurfaceContainerLow`, yielding ~1.05:1–1.32:1 contrast.
- **Impact:** The 5 interactive star slots in `FinishBottleSheet` look nearly blank before tapping, and remaining outline stars in partial Shelf reviews are hard to distinguish.
- **Suggested Fix:** Tint unfilled rating stars with `KuroColors.Outline` (`#64748B` light / `#6E7899` dark) or `KuroColors.TextMuted`.

## Minor & Nits
- 🟡 `app/src/main/java/com/kuroshelf/app/ui/shelf/ShelfProductSheet.kt:179-192` — Tapping `"Opened Today"` when toggling back from `"Unopened"` on an existing earlier-opened bottle does not reset `openedDate` (`if (editingProduct?.openedDate == null)`), causing the `"Opened Today"` label to conflict with the restored earlier `openedDate`. Reset `openedDate = LocalDate.now()` when toggling from `!isOpened`, or display the stored date consistently.
- 🟡 `app/src/main/java/com/kuroshelf/app/ui/shelf/ShelfProductSheet.kt:312-341` — `DatePickerDialog` sets `containerColor = KuroColors.Surface` while inner `DatePicker` keeps default `DatePickerDefaults.colors()` (`surfaceContainerHigh`), creating a two-tone dialog background; share explicit `DatePickerDefaults.colors(containerColor = KuroColors.Surface)` on both.
- 🟡 `app/src/main/java/com/kuroshelf/app/ui/backup/BackupSheet.kt:110-127` & `app/src/main/java/com/kuroshelf/app/ui/routines/RoutinesScreen.kt:319-333` — Unweighted `Row(SpaceBetween)` with `JetBrainsMonoFamily` summary counts in `BackupSheet` and missing `Modifier.weight(1f)` + `maxLines = 1, overflow = TextOverflow.Ellipsis` on the `RoutinesStickyTopBar` brand row risk text crowding/wrapping under larger `fontScale` or `360dp` widths.
- 🟡 `app/src/main/java/com/kuroshelf/app/ui/theme/Color.kt:124-125,185-186` & `app/src/main/java/com/kuroshelf/app/ui/routines/RoutinesScreen.kt:588,654` — `StatusFinishedText` on `StatusFinishedBg` (~3.80:1 light / ~3.87:1 dark) and off-day step titles (`TextMuted` on `SurfaceContainerHigh`, ~3.48:1 dark) sit below 4.5:1 contrast for `11sp`/title labels; `textSecondary` improves legibility cleanly.
- 🟡 `app/src/main/java/com/kuroshelf/app/ui/widget/RoutineGlanceWidget.kt:352` & `app/src/main/java/com/kuroshelf/app/ui/components/SharedComponents.kt:460-473` — Glance unchecked circles use low-contrast `outlineVariant` instead of `outline`, and `kuroTextFieldColors()` omits `errorContainerColor = KuroColors.SurfaceContainerLowest` (and error border/label/cursor tokens), causing fields in error state to fall back to `Color.Transparent`.
- ⚪ `app/src/main/java/com/kuroshelf/app/ui/theme/Type.kt:26-37` — `monoTabularStyle` helper is defined but unused across `ShelfScreen`, `WishlistScreen`, and `WishlistItemSheet`.
- ⚪ `app/src/main/java/com/kuroshelf/app/ui/routines/RoutinesScreen.kt:478` — Hero banner says `"expiring — review PAO"` even when `expiringOrExpiredCount` includes already-expired bottles (`"expiring or expired"` is more accurate).
- ⚪ `app/src/main/java/com/kuroshelf/app/ui/components/SharedComponents.kt:85,103` & `app/src/main/java/com/kuroshelf/app/ui/routines/RoutinesScreen.kt:710,721` — Add `padding(end = 12.dp)` before the `34.dp` close button in `KuroModalSheetHeader`, and note that the `34.dp` sheet close icon and `28.dp` `RoutineStepCard` reorder icon buttons sit below Material's `48.dp` touch target guideline.

## Strengths
- **Offline-first & asset discipline (`Color.kt`, `Type.kt`, `Theme.kt`, `themes.xml`):** All 6 `.ttf` fonts (`Outfit`, `DM Sans`, `JetBrains Mono`) are bundled locally in `res/font/` with zero `INTERNET` permission and zero Stitch JPEG assets, alongside clean M3 container token & launch-theme parity.
- **Filter-independent Shelf health invariant (`ShelfViewModel.kt`, `ShelfHealthSummaryTest.kt`):** Pure `computeShelfHealthSummary` computes `Active`, `Expiring`, and `Expired` counts over the unfiltered shelf items and verifies that invariant with unit tests.
- **Glance & Canvas mascot cohesion (`RoutineGlanceWidget.kt`, `KuroMascot.kt`):** `RoutineGlanceWidget` directly reuses `LightKuroPalette` and `DarkKuroPalette` via `DayNightColorProvider`, while `KuroMascot` preserves all 7 animated Canvas states with harmonized `Midnight Berry` backdrop/rim contrast across every size down to the `36.dp` top-bar badge.

## Resolution
All 3 Major, 5 Minor, and 3 Nit findings were resolved and re-verified with `./gradlew testDebugUnitTest assembleDebug lintDebug` (exit 0, 34/34 unit tests, 0 lint issues).
