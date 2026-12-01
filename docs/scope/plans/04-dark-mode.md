# 04. Dark Mode

- **Date:** 2026-12-01
- **Phase:** 04 — Dark Mode
- **Project Mode:** Prototype / MVP
- **Build Approach:** Tracer Bullet
- **Status:** Verified
- **Stack & Libraries:** Existing Native Android stack — Kotlin 2.0.21, Jetpack Compose (Material 3), Preferences DataStore 1.1.1, Jetpack Glance 1.1.1, `enableEdgeToEdge`, JUnit 4 (zero new Gradle dependencies, zero Room schema changes)

## Summary
Add a cohesive dark pink/charcoal theme (**Warm Plum-Charcoal & Soft Rose**) across all KuroShelf screens, modal sheets, system bars, `KuroMascot`, and the Jetpack Glance home-screen widget, controlled by a persisted `System` / `Light` / `Dark` appearance preference accessible from the `RoutinesScreen` header.

## Rationale & Trade-Offs
- **Chosen direction:** Provide an immutable `KuroColorPalette` (`LightKuroPalette` / `DarkKuroPalette`) through `LocalKuroColors` (`staticCompositionLocalOf`) and expose `KuroColors` properties as `@Composable @ReadOnlyComposable` getters. All ~280 existing Compose call sites become theme-reactive immediately with zero mass-churn across 14 screen/sheet files, while non-Compose surfaces (Glance widget, typography builder, unit tests) consume the pure palette objects directly.
- **Runner-up considered:** Replacing every `KuroColors.*` reference with `MaterialTheme.colorScheme.*` plus a separate `ExtendedColors` object for semantic PAO badges. Skipped because it causes large mechanical diffs across every UI file for identical runtime behavior.
- **Trade-off accepted:** No separate Settings screen or 4th navigation tab; appearance selection lives in a compact `AppearanceSheet` launched from the `RoutinesScreen` header alongside Reminders and Backup. Notification icon accent (`KuroNotificationHelper`) remains rose (`#D96B8A`), which already renders legibly on both light and dark Android notification shades.

## Requirements & Acceptance Criteria
- **AC-1 (Appearance Preference & Persistence):** Users can select `System`, `Light`, or `Dark` from a compact `AppearanceSheet` opened from the `RoutinesScreen` header. The default is `System`, the change takes effect immediately without restarting the activity, and the selection persists across cold app restarts.
- **AC-2 (Warm Plum-Charcoal & Soft Rose Palette Across App & System Bars):** Every screen (`RoutinesScreen`, `ShelfScreen`, `WishlistScreen`), bottom navigation bar, floating action button, modal bottom sheet (`RoutineStepSheet`, `ShelfProductSheet`, `FinishBottleSheet`, `WishlistItemSheet`, `MoveToShelfSheet`, `RemindersSheet`, `BackupSheet`, `AppearanceSheet`), and semantic status/priority badge renders in the flat dark palette with clear text/icon contrast. Status and navigation bar icon contrast updates dynamically via `enableEdgeToEdge`, and cold-launching while the device is in system dark mode avoids a white window flash (`values-night/themes.xml`).
- **AC-3 (`KuroMascot` Dark-Surface Readability):** All 7 `KuroMascot` states (`IDLE_LOUNGE`, `AM_COMPLETE`, `PM_SHEET_MASK`, `EXPIRY_ALERT`, `EMPTY_CURIOUS`, `BOTTLE_FINISHED`, `WISHLIST_DREAMING`) keep Kuro's fur genuinely jet-black (`#1A1718`) while rendering a soft dusty-blush circular backdrop (`#3D2C35` with `#563E4B` hairline ring) and a subtle warm rose-tinted silhouette rim highlight in dark mode so Kuro stays crisp on dark headers, cards, and empty states, preserving draw-phase animation reads.
- **AC-4 (Glance Home-Screen Widget Dark Mode):** `RoutineGlanceWidget` follows the user's `ThemeMode` (`System` uses Glance day/night `ColorProvider(day, night)` for automatic OS switching; `Light` and `Dark` apply the explicit palette), replaces any hardcoded `Color.White`, keeps the header cat mark legible in dark mode, and refreshes immediately when the theme mode changes in-app.
- **AC-5 (No Regressions & Offline/Schema Invariants):** Room stays on schema v2 (zero DB migrations), `AndroidManifest.xml` keeps zero `INTERNET` permission, all existing unit tests + new `ThemeModeTest` pass, and `./gradlew testDebugUnitTest assembleDebug` succeeds cleanly.

## Technical Design

### Files & Module Layout
- `app/src/main/java/com/kuroshelf/app/domain/model/ThemeMode.kt` — *(new)* `ThemeMode` enum (`SYSTEM`, `LIGHT`, `DARK`) with `storageValue`, `fromStorageValue(raw: String?): ThemeMode`, and `isDark(isSystemDark: Boolean): Boolean`.
- `app/src/main/java/com/kuroshelf/app/data/preferences/AppearancePreferencesRepository.kt` — *(new)* Preferences DataStore (`kuroshelf_appearance`) storing `"theme_mode"`, exposing `themeMode: Flow<ThemeMode>`, `getThemeModeSnapshot(): ThemeMode`, and `setThemeMode(mode: ThemeMode)`.
- `app/src/main/java/com/kuroshelf/app/ui/appearance/AppearanceSheet.kt` — *(new)* Compact Material 3 `ModalBottomSheet` displaying `System`, `Light`, and `Dark` selectable flat option rows with one-line descriptions and an active rose indicator.
- `app/src/main/res/values-night/themes.xml` — *(new)* Night launch theme (`android:Theme.Material.NoActionBar`, `#161215` background/status bar, `#211B1F` navigation bar, `windowLightStatusBar = false`).
- `app/src/test/java/com/kuroshelf/app/domain/ThemeModeTest.kt` — *(new)* JVM unit tests for `ThemeMode.fromStorageValue` (valid, null, unknown/corrupt strings) and `ThemeMode.isDark(isSystemDark)` across all 6 combinations.
- `app/src/main/java/com/kuroshelf/app/ui/theme/Color.kt` — *(modified)* Immutable `@Immutable data class KuroColorPalette`, `LightKuroPalette`, `DarkKuroPalette`, `LocalKuroColors`, `LocalKuroIsDark`, and reactive `@Composable @ReadOnlyComposable` `KuroColors` getters.
- `app/src/main/java/com/kuroshelf/app/ui/theme/Type.kt` — *(modified)* Replace static `KuroTypography` with `kuroTypography(palette: KuroColorPalette): Typography` so `TextPrimary` / `TextSecondary` typography defaults adapt to light/dark palettes cleanly.
- `app/src/main/java/com/kuroshelf/app/ui/theme/Theme.kt` — *(modified)* Add `KuroDarkColorScheme`, `KuroShelfTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit)` providing `LocalKuroColors`, `LocalKuroIsDark`, `MaterialTheme(colorScheme, typography)`.
- `app/src/main/java/com/kuroshelf/app/di/AppContainer.kt` — *(modified)* Instantiate and expose `appearancePreferences: AppearancePreferencesRepository`.
- `app/src/main/java/com/kuroshelf/app/MainActivity.kt` — *(modified)* Collect `container.appearancePreferences.themeMode` via `collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)`, resolve `darkTheme = themeMode.isDark(isSystemInDarkTheme())`, update `enableEdgeToEdge(statusBarStyle, navigationBarStyle)` in `DisposableEffect(darkTheme)`, and pass `darkTheme` to `KuroShelfTheme` and `themeMode` / `onSelectThemeMode` into `KuroShelfNavHost`.
- `app/src/main/java/com/kuroshelf/app/ui/navigation/KuroShelfNavHost.kt` — *(modified)* Forward `themeMode: ThemeMode` and `onSelectThemeMode: (ThemeMode) -> Unit` into `RoutinesScreen`.
- `app/src/main/java/com/kuroshelf/app/ui/routines/RoutinesScreen.kt` — *(modified)* Add compact Appearance icon button in `HomeMascotHeader` (next to Reminders and Backup) that opens `AppearanceSheet`.
- `app/src/main/java/com/kuroshelf/app/ui/components/KuroMascot.kt` — *(modified)* Capture `val colors = LocalKuroColors.current` and `val isDark = LocalKuroIsDark.current` outside `Canvas` (preserving draw-phase animation reads); render the dark-mode dusty-blush backdrop circle + subtle warm rim highlight around Kuro's silhouette across all 7 states.
- `app/src/main/java/com/kuroshelf/app/ui/widget/RoutineGlanceWidget.kt` — *(modified)* Read `appearancePreferences.getThemeModeSnapshot()` in `provideGlance`, resolve colors via `widgetColor(themeMode, light, dark)` (`ColorProvider(day, night)` for `SYSTEM`, fixed `ColorProvider` for `LIGHT`/`DARK`), remove hardcoded `Color.White`, and tint the 20dp header cat icon with `DarkKuroPalette.roseAccent` in dark mode.

### Data Model / State Shape
- **`ThemeMode` (`domain/model/ThemeMode.kt`):**
  - `SYSTEM("system")`, `LIGHT("light")`, `DARK("dark")`
  - `isDark(isSystemDark: Boolean): Boolean`: `SYSTEM -> isSystemDark`, `LIGHT -> false`, `DARK -> true`
- **DataStore (`kuroshelf_appearance`):**
  - `theme_mode: String` — defaults to `ThemeMode.SYSTEM.storageValue` (`"system"`). Invalid/unrecognized values safely fall back to `ThemeMode.SYSTEM`.
- **`DarkKuroPalette` (`Warm Plum-Charcoal & Soft Rose`):**
  - `background = #161215`, `surface = #211B1F`, `border = #382D34`
  - `blushContainer = #2D2229`, `blushContainerStrong = #3C2B35`
  - `roseAccent = #E884A2`, `roseAccentDark = #F29EB8`, `onRoseAccent = #1E1317`
  - `textPrimary = #F5ECEF`, `textSecondary = #BDAEB4`, `textMuted = #8B7B82`
  - Semantic statuses (dark-adapted muted pills):
    - Active: bg `#1D3026`, text `#8AD1A6`
    - Expiring: bg `#342818`, text `#F0B96B`
    - Expired: bg `#381E24`, text `#F28B99`
    - Unopened: bg `#2B2334`, text `#C2AFD6`
    - Finished: bg `#272225`, text `#A99BA1`
    - Priority High: bg `#36222B`, text `#F29EB8`
  - Mascot tokens: `kuroBlack = #1A1718` (unchanged jet black), `kuroBlushCheek = #F2A7BC`, `kuroSheetMask = #F5ECEF`, `kuroDarkBackdrop = #3D2C35`, `kuroDarkBackdropRing = #563E4B`, `kuroDarkRim = #9A7886`.

### Interface Surface (UI Screens & Widget)
- **`HomeMascotHeader` (`RoutinesScreen.kt`):** Adds a 36dp flat circular icon button (`Icons.Rounded.DarkMode` / `LightMode` / `BrightnessAuto` reflecting active `ThemeMode`, `contentDescription = "Appearance"`) beside Reminders and Backup.
- **`AppearanceSheet` (`ui/appearance/AppearanceSheet.kt`):**
  - Title: `"Appearance"`, subtitle: `"Choose how KuroShelf looks on this device."`
  - Three selectable `KuroFlatCard`-style rows:
    1. **System** — *"Matches your device light or dark setting"*
    2. **Light** — *"Minimalist soft pink & white"*
    3. **Dark** — *"Warm plum-charcoal & soft rose"*
  - Selecting an option immediately persists to `AppearancePreferencesRepository`, updates the app theme, refreshes `RoutineGlanceWidget` via `WidgetUpdater.refreshAll(context)`, and dismisses or highlights the active row.
- **`RoutineGlanceWidget`:** Uses `androidx.glance.color.ColorProvider(day = ..., night = ...)` when `ThemeMode.SYSTEM` is active so OS dark-mode toggles take effect automatically without requiring the app to be opened; uses fixed `ColorProvider(...)` when `LIGHT` or `DARK` is explicitly chosen.

### Value Sourcing & Key Invariants
- Active `ThemeMode`: sourced from `AppearancePreferencesRepository.themeMode` (DataStore) · invariant: defaults to `ThemeMode.SYSTEM` on first launch or corrupt storage value.
- Resolved `darkTheme`: derived purely via `themeMode.isDark(isSystemInDarkTheme())` · invariant: single source of truth for `KuroShelfTheme` and `enableEdgeToEdge`.
- Widget theme sync: `onSelectThemeMode` persists to DataStore first, then invokes `WidgetUpdater.refreshAll(applicationContext)` on a coroutine scope so Glance always reads the newly saved `ThemeMode`.
- Zero `KuroColors` static-light leaks: `KuroColors` exposes only `@Composable @ReadOnlyComposable` properties backed by `LocalKuroColors.current`; any non-Compose caller must explicitly read `LightKuroPalette` / `DarkKuroPalette`.

## Build Plan
- [x] 1. Create `ThemeMode`, `ThemeModeTest`, `AppearancePreferencesRepository`, and wire `appearancePreferences` into `AppContainer`; refactor `Color.kt`, `Type.kt`, and `Theme.kt` to `KuroColorPalette` + `LocalKuroColors` + `LocalKuroIsDark` + `KuroShelfTheme(darkTheme)` and add `res/values-night/themes.xml` *(satisfies AC-1, AC-2, AC-5)*
- [x] 2. Wire `ThemeMode` observation and dynamic `enableEdgeToEdge` system-bar styling in `MainActivity`, create `AppearanceSheet`, and add the Appearance trigger button to `RoutinesScreen` (`HomeMascotHeader`) with DataStore persistence and `WidgetUpdater.refreshAll` sync *(satisfies AC-1, AC-2)*
- [x] 3. Update `KuroMascot` with dark-mode dusty-blush backdrop circle + subtle warm rim highlight across all 7 states (capturing palette outside `Canvas`), and audit all screens/sheets/shared components for dark-mode contrast, borders, and `ModalBottomSheet` container colors *(satisfies AC-2, AC-3)*
- [x] 4. Update `RoutineGlanceWidget` to read `ThemeMode` from `AppearancePreferencesRepository`, apply `widgetColor(themeMode, light, dark)` across all widget surfaces/text/badges/checkboxes, fix the header cat icon dark tint, and remove the hardcoded `Color.White` *(satisfies AC-4, AC-5)*

## Implementation Notes
- `AppContainer` is defined inside `KuroShelfApp.kt` (rather than a separate `di/AppContainer.kt`), so `appearancePreferences` was wired directly in `KuroShelfApp.kt`.
- Updated `KuroMascot` eye/smile strokes from `background` to `kuroSheetMask` (`#FFF9FA` / `#F5ECEF`) so Kuro's facial features stay legible on jet-black fur in dark mode, and matched `drawMoonAccent` crescent cutout to the active backdrop color.
- Harmonized `FinishBottleSheet` unchecked `Switch` colors, explicit `kuroTextFieldColors()` text/placeholder tokens, and `KuroTimePickerDialog` clock dial text colors for dark-mode contrast.
- Fixed `KuroPrimaryButton` / `KuroSecondaryButton` text color to use `LocalContentColor.current` (preventing `labelLarge`'s light text color from overriding `OnRoseAccent` `#1E1317`), and removed the default checklist subtitle under `KuroShelf` in `HomeMascotHeader`.

## Verification Checklist
### Build & Static Checks
- [x] `./gradlew testDebugUnitTest assembleDebug` passes with exit code 0 and zero Kotlin compiler warnings (`ThemeModeTest` + all 29 existing unit tests passing)
- [x] `grep -rn "Color(" app/src/main/java/com/kuroshelf/app/` confirms zero stray hardcoded screen/widget `Color(0x...)` or `Color.White` outside `ui/theme/Color.kt` and `KuroNotificationHelper.kt`
- [x] `AndroidManifest.xml` still contains zero `INTERNET` permission and `KuroShelfDatabase` remains at `version = 2`

### System Integration & Wiring
- [x] `AppearancePreferencesRepository` is instantiated in `AppContainer`, observed in `MainActivity`, wired into `KuroShelfNavHost` -> `RoutinesScreen` -> `AppearanceSheet`, and read in `RoutineGlanceWidget.provideGlance`
- [x] Changing `ThemeMode` in `AppearanceSheet` persists to DataStore and triggers `WidgetUpdater.refreshAll(context)`

### Functional & Acceptance Checks
- [x] **AC-1:** Open `AppearanceSheet` from `RoutinesScreen` header, switch `System` -> `Dark` -> `Light` -> `Dark`, force-stop and relaunch app -> `Dark` selection persists across restart
- [x] **AC-2:** Inspect `RoutinesScreen`, `ShelfScreen`, `WishlistScreen`, bottom nav bar, and modal sheets (`RemindersSheet`, `BackupSheet`, `AppearanceSheet`, `FinishBottleSheet`) in Dark mode -> flat `#161215` canvas, `#211B1F` cards, `#382D34` hairline borders, legible status badges, and light status/navigation bar icons with zero cold-start white flash
- [x] **AC-3:** Inspect `KuroMascot` in dark mode across headers, empty states, and `FinishBottleSheet` -> jet-black cat fur stays distinct inside its soft dusty-blush circular backdrop with subtle rim highlight
- [x] **AC-4:** Verify `RoutineGlanceWidget` updates cleanly when toggling `Light` / `Dark` / `System` in-app and renders legible header cat mark, AM/PM toggle, progress badge, and checklist items in dark mode
