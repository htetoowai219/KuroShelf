# Code Review: Phase 03 — Iteration & Polish (`2026-11-30`)

- **Project Mode:** Prototype / MVP
- **Scope:** 25 Kotlin source & test files (Phase 03 "Iteration & Polish" + integrated app surfaces; workspace has no git repo)
- **Reviewer:** Fresh-eyes read-only review subagent (`research`)
- **Verdict:** Approve *(resolved both Major findings, all 3 Minors, and 2/3 Nits on 2026-11-30; intentionally skipped `@ColumnInfo(defaultValue = "127")` to preserve existing Room v2 identity hash on already-migrated devices)*

## Summary
Phase 03 ("Iteration & Polish") cleanly delivers Room `v1 → v2` migration, day-of-week skin cycling, empty bottle ratings/reviews, expanded animated `KuroMascot` states, and offline SAF JSON backup/restore while keeping the offline-first boundary intact. No blockers or data-loss bugs were found, but **2 Major** issues should be addressed before release: reordering routine steps while filtered to `"Today"` swaps against hidden off-day steps, and backup import needs a `paoMonths` upper-bound check (`1..120`), a SAF file-size cap, and off-main-thread JSON parsing.

## Major

### 🟠 Reordering steps in default `"Today"` view swaps against hidden off-day steps — `app/src/main/java/com/kuroshelf/app/data/repository/KuroShelfRepository.kt:230-249`
- **Problem:** `RoutinesScreen` (`RoutinesScreen.kt:196-203`) defaults to `showAllDays = false` (`Today`), where `uiState.steps` contains only today's scheduled steps, but `KuroShelfRepository.reorderRoutineStep` loads *all* steps for `target.period` (`routineDao.getByPeriod(target.period)`) and swaps `index` with `index ± 1` in the unfiltered list.
- **Impact:** Whenever one or more off-day steps sit between two of today's steps (the core skin-cycling scenario in AC-2), tapping Move Up/Down swaps with a hidden off-day step and produces zero visible change until tapped repeatedly.
- **Suggested Fix:** Pass the adjacent visible step ID from `RoutinesScreen` (e.g., `swapRoutineSteps(stepId, targetStepId)`) or pass `onlyScheduledOn: DayOfWeek?` when `showAllDays == false`, so Move Up/Down jumps directly across the adjacent visible neighbor and reindexes `sortOrder`.

### 🟠 Backup import misses `paoMonths` upper bound, has unbounded SAF read on `*/*`, and decodes JSON on Main — `app/src/main/java/com/kuroshelf/app/domain/BackupSerializer.kt:133-136`, `app/src/main/java/com/kuroshelf/app/ui/backup/BackupViewModel.kt:97-123`
- **Problem:**
  1. `BackupSerializer.decode` checks `paoMonths <= 0` instead of `PaoCalculator.isValidPaoMonths(paoMonths)` (`1..120`), allowing huge values that can trigger `DateTimeException` in `LocalDate.plusMonths` during UI rendering.
  2. `BackupSheet.kt:215` opens SAF with `*/*` and `BackupViewModel.kt:104` calls unbounded `readText()`, risking `OutOfMemoryError` if a large non-JSON file is picked.
  3. `BackupViewModel.kt:114` calls `BackupSerializer.decode(rawJson)` on `Dispatchers.Main` outside `withContext(Dispatchers.IO)`.
- **Impact:** Crafted/edited backups can crash the shelf/routines UI after restore; accidental large-file selection can OOM; JSON parsing blocks the main thread.
- **Suggested Fix:** Validate with `!PaoCalculator.isValidPaoMonths(paoMonths)`, enforce a byte cap (e.g., 5 MB) while reading the SAF stream, and run `BackupSerializer.decode` inside `withContext(Dispatchers.IO)`.

## Minor & Nits
- 🟡 `app/src/main/java/com/kuroshelf/app/data/repository/KuroShelfRepository.kt:95-101, 160-170` & `app/src/main/java/com/kuroshelf/app/data/local/dao/ShelfProductDao.kt:35-36` — Unused pre-Phase 03 methods (`finishProduct`, `addFinishedProductToWishlist`, `markFinished`) remain after `finishProductWithReview` replaced them; remove dead code.
- 🟡 `app/src/main/java/com/kuroshelf/app/domain/BackupSerializer.kt:170, 215, 245` & `app/src/main/java/com/kuroshelf/app/data/repository/KuroShelfRepository.kt:344-350` — Duplicate entity IDs in a hand-edited backup are silently overwritten by `OnConflictStrategy.REPLACE` (causing preview/restore count mismatch), and `exportBackupSnapshot()` reads the 3 tables outside `database.withTransaction`.
- 🟡 `app/src/main/java/com/kuroshelf/app/ui/widget/RoutineGlanceWidget.kt:258-259` — Empty widget copy reads `"No AM/PM steps yet — tap to add"` even when steps exist for other days of the week; adjust copy to reflect today's schedule.
- ⚪ `app/src/main/java/com/kuroshelf/app/ui/backup/BackupSheet.kt:145, 161` — Replace `uiState.statusMessage!!` / `uiState.errorMessage!!` with safe `?.let { ... }`.
- ⚪ `app/src/main/java/com/kuroshelf/app/ui/components/KuroMascot.kt:53-90` — Defer animated `State<Float>` reads into the `Canvas` draw lambda so breathing/blink animations stay draw-phase only instead of recomposing `KuroMascot` at 60fps.
- ⚪ `app/src/main/java/com/kuroshelf/app/data/local/entity/RoutineStepEntity.kt:35` — Add `@ColumnInfo(defaultValue = "127")` so Room's entity schema explicitly mirrors `MIGRATION_1_2` if `exportSchema` is ever enabled.

## Strengths
- **Clean, pure domain boundaries & unit tests:** `DaySchedule` and `BackupSerializer` have zero Android framework dependencies, are covered by focused JUnit tests, and `sanitizeRoutineLinks` guarantees restore never trips SQLite foreign-key constraints.
- **Consistent day-of-week filtering across all surfaces:** `DaySchedule.isScheduledOn` is applied uniformly across `RoutinesViewModel`, `RoutineGlanceWidget`, and `RoutineReminderWorker`, and off-day steps are properly muted and non-checkable in `"All days"` mode.
- **Thoughtful data-preservation details:** `KuroShelfRepository.finishProductWithReview` wraps finish + routine unlink + optional repurchase wishlist creation in a single Room transaction, and `saveShelfProduct` preserves existing `rating` and `reviewNote` on bottle edits.
