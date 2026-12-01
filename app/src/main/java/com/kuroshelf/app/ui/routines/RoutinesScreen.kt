package com.kuroshelf.app.ui.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kuroshelf.app.data.local.entity.RoutineStepEntity
import com.kuroshelf.app.domain.model.MascotState
import com.kuroshelf.app.domain.model.RoutinePeriod
import com.kuroshelf.app.domain.model.ThemeMode
import com.kuroshelf.app.ui.appearance.AppearanceSheet
import com.kuroshelf.app.ui.backup.BackupSheet
import com.kuroshelf.app.ui.backup.BackupViewModel
import com.kuroshelf.app.ui.components.KuroChip
import com.kuroshelf.app.ui.components.KuroEmptyState
import com.kuroshelf.app.ui.components.KuroFlatCard
import com.kuroshelf.app.ui.components.KuroMascot
import com.kuroshelf.app.ui.components.KuroPillBadge
import com.kuroshelf.app.ui.reminders.RemindersSheet
import com.kuroshelf.app.ui.reminders.RemindersViewModel
import com.kuroshelf.app.ui.theme.KuroColors

@Composable
fun RoutinesScreen(
    viewModel: RoutinesViewModel,
    remindersViewModel: RemindersViewModel,
    backupViewModel: BackupViewModel,
    themeMode: ThemeMode,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onNavigateToShelf: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val reminderSettings by remindersViewModel.settings.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshToday()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var showSheet by remember { mutableStateOf(false) }
    var showRemindersSheet by remember { mutableStateOf(false) }
    var showBackupSheet by remember { mutableStateOf(false) }
    var showAppearanceSheet by remember { mutableStateOf(false) }
    var editingStep by remember { mutableStateOf<RoutineStepEntity?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = KuroColors.Background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingStep = null
                    showSheet = true
                },
                containerColor = KuroColors.RoseAccent,
                contentColor = KuroColors.OnRoseAccent,
                elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp)
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = "Add routine step")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            HomeMascotHeader(
                mascotState = uiState.mascotState,
                expiringOrExpiredCount = uiState.expiringOrExpiredCount,
                hasActiveReminders = reminderSettings.hasAnyEnabled,
                themeMode = themeMode,
                onOpenAppearance = { showAppearanceSheet = true },
                onOpenReminders = { showRemindersSheet = true },
                onOpenBackup = { showBackupSheet = true },
                onNavigateToShelf = onNavigateToShelf
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PeriodSegmentedToggle(
                        selected = uiState.selectedPeriod,
                        onSelect = viewModel::selectPeriod
                    )
                    KuroChip(
                        label = if (uiState.showAllDays) "All days" else "Today",
                        selected = uiState.showAllDays,
                        onClick = { viewModel.setShowAllDays(!uiState.showAllDays) }
                    )
                }

                KuroPillBadge(
                    text = "${uiState.completedCount} / ${uiState.totalCount} done",
                    backgroundColor = if (uiState.totalCount > 0 && uiState.completedCount == uiState.totalCount) {
                        KuroColors.StatusActiveBg
                    } else {
                        KuroColors.BlushContainer
                    },
                    textColor = if (uiState.totalCount > 0 && uiState.completedCount == uiState.totalCount) {
                        KuroColors.StatusActiveText
                    } else {
                        KuroColors.RoseAccentDark
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.steps.isEmpty()) {
                val periodLabel = uiState.selectedPeriod.displayName
                val hasOffDaySteps = !uiState.showAllDays && uiState.allPeriodStepsCount > 0
                KuroEmptyState(
                    title = if (hasOffDaySteps) {
                        "No $periodLabel steps scheduled today"
                    } else {
                        "No $periodLabel routine steps yet"
                    },
                    subtitle = if (hasOffDaySteps) {
                        "${uiState.allPeriodStepsCount} $periodLabel step${if (uiState.allPeriodStepsCount == 1) " is" else "s are"} scheduled for other days of the week."
                    } else {
                        "Build your daily $periodLabel checklist with standalone steps or bottles from your Shelf."
                    },
                    ctaLabel = if (hasOffDaySteps) "Show all days" else "Add your first $periodLabel step",
                    onCtaClick = {
                        if (hasOffDaySteps) {
                            viewModel.setShowAllDays(true)
                        } else {
                            editingStep = null
                            showSheet = true
                        }
                    }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(uiState.steps, key = { _, item -> item.entity.id }) { index, item ->
                        RoutineStepCard(
                            item = item,
                            canMoveUp = index > 0,
                            canMoveDown = index < uiState.steps.lastIndex,
                            onToggle = { viewModel.toggleStep(item.entity.id) },
                            onMoveUp = { viewModel.reorderStep(item.entity.id, moveUp = true) },
                            onMoveDown = { viewModel.reorderStep(item.entity.id, moveUp = false) },
                            onClick = {
                                editingStep = item.entity
                                showSheet = true
                            }
                        )
                    }
                }
            }
        }
    }

    if (showSheet) {
        RoutineStepSheet(
            defaultPeriod = uiState.selectedPeriod,
            editingStep = editingStep,
            linkableProducts = uiState.linkableProducts,
            onDismiss = { showSheet = false },
            onSave = { id, period, title, linkedProductId, activeDaysMask ->
                viewModel.saveStep(id, period, title, linkedProductId, activeDaysMask)
            },
            onDelete = { id -> viewModel.deleteStep(id) }
        )
    }

    if (showRemindersSheet) {
        RemindersSheet(
            settings = reminderSettings,
            onDismiss = { showRemindersSheet = false },
            onToggleAm = remindersViewModel::setAmEnabled,
            onChangeAmTime = remindersViewModel::setAmTime,
            onTogglePm = remindersViewModel::setPmEnabled,
            onChangePmTime = remindersViewModel::setPmTime,
            onTogglePao = remindersViewModel::setPaoEnabled
        )
    }

    if (showBackupSheet) {
        BackupSheet(
            viewModel = backupViewModel,
            onDismiss = { showBackupSheet = false }
        )
    }

    if (showAppearanceSheet) {
        AppearanceSheet(
            selectedMode = themeMode,
            onSelectMode = onSelectThemeMode,
            onDismiss = { showAppearanceSheet = false }
        )
    }
}

@Composable
private fun HomeMascotHeader(
    mascotState: MascotState,
    expiringOrExpiredCount: Int,
    hasActiveReminders: Boolean,
    themeMode: ThemeMode,
    onOpenAppearance: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenBackup: () -> Unit,
    onNavigateToShelf: () -> Unit
) {
    val (headline, subtitle) = when (mascotState) {
        MascotState.AM_COMPLETE -> "Morning routine done" to "Kuro approves — you are ready for the day."
        MascotState.PM_SHEET_MASK -> "Evening routine done" to "Sheet mask on. Time to wind down."
        MascotState.EXPIRY_ALERT -> "KuroShelf" to "A bottle on your shelf needs a quick PAO check."
        MascotState.IDLE_LOUNGE,
        MascotState.EMPTY_CURIOUS,
        MascotState.BOTTLE_FINISHED,
        MascotState.WISHLIST_DREAMING -> "KuroShelf" to null
    }

    KuroFlatCard(containerColor = KuroColors.Surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KuroMascot(state = mascotState, size = 68.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = headline,
                        style = MaterialTheme.typography.titleLarge
                    )
                    if (subtitle != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenAppearance,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = when (themeMode) {
                                ThemeMode.DARK -> Icons.Rounded.DarkMode
                                ThemeMode.LIGHT -> Icons.Rounded.LightMode
                                ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                            },
                            contentDescription = "Appearance",
                            tint = KuroColors.TextSecondary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpenBackup,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SaveAlt,
                            contentDescription = "Backup and restore",
                            tint = KuroColors.TextSecondary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Box {
                        IconButton(
                            onClick = onOpenReminders,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (hasActiveReminders) {
                                    Icons.Rounded.Notifications
                                } else {
                                    Icons.Rounded.NotificationsNone
                                },
                                contentDescription = "Reminders",
                                tint = if (hasActiveReminders) {
                                    KuroColors.RoseAccentDark
                                } else {
                                    KuroColors.TextSecondary
                                },
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        if (hasActiveReminders) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 6.dp, end = 6.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(KuroColors.RoseAccent)
                            )
                        }
                    }
                }
            }

            if (expiringOrExpiredCount > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(KuroColors.StatusExpiringBg)
                        .clickable(onClick = onNavigateToShelf)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "$expiringOrExpiredCount shelf bottle${if (expiringOrExpiredCount == 1) "" else "s"} expiring soon or expired · View Shelf",
                        style = MaterialTheme.typography.labelMedium,
                        color = KuroColors.StatusExpiringText
                    )
                }
            }
        }
    }
}

@Composable
private fun PeriodSegmentedToggle(
    selected: RoutinePeriod,
    onSelect: (RoutinePeriod) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(KuroColors.Surface)
            .border(1.dp, KuroColors.Border, RoundedCornerShape(999.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        RoutinePeriod.entries.forEach { period ->
            val isSelected = selected == period
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isSelected) KuroColors.RoseAccent else KuroColors.Surface)
                    .clickable { onSelect(period) }
                    .padding(horizontal = 18.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = period.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) KuroColors.OnRoseAccent else KuroColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun RoutineStepCard(
    item: RoutineStepUiItem,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onToggle: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onClick: () -> Unit
) {
    val scheduledToday = item.isScheduledToday
    val checked = scheduledToday && item.isCheckedToday
    val entity = item.entity

    val cardColor = when {
        !scheduledToday -> KuroColors.Background
        checked -> KuroColors.BlushContainer.copy(alpha = 0.45f)
        else -> KuroColors.Surface
    }

    KuroFlatCard(
        containerColor = cardColor,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            !scheduledToday -> KuroColors.StatusFinishedBg
                            checked -> KuroColors.RoseAccent
                            else -> KuroColors.Surface
                        }
                    )
                    .border(
                        width = 1.5.dp,
                        color = when {
                            !scheduledToday -> KuroColors.Border
                            checked -> KuroColors.RoseAccent
                            else -> KuroColors.Border
                        },
                        shape = CircleShape
                    )
                    .then(if (scheduledToday) Modifier.clickable(onClick = onToggle) else Modifier),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Completed",
                        tint = KuroColors.OnRoseAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = entity.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = when {
                        !scheduledToday -> KuroColors.TextMuted
                        checked -> KuroColors.TextSecondary
                        else -> KuroColors.TextPrimary
                    }
                )

                if (item.linkedProductName != null) {
                    val subtitle = listOfNotNull(
                        item.linkedProductName,
                        item.linkedProductBrand?.takeIf { it.isNotBlank() }
                    ).joinToString(" · ")
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (scheduledToday) KuroColors.RoseAccentDark else KuroColors.TextMuted
                    )
                } else if (entity.needsRelink) {
                    KuroPillBadge(
                        text = "Unlinked",
                        backgroundColor = KuroColors.StatusExpiringBg,
                        textColor = KuroColors.StatusExpiringText
                    )
                }

                if (item.scheduleLabel != null || !scheduledToday) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (item.scheduleLabel != null) {
                            KuroPillBadge(
                                text = item.scheduleLabel,
                                backgroundColor = KuroColors.BlushContainer,
                                textColor = KuroColors.RoseAccentDark
                            )
                        }
                        if (!scheduledToday) {
                            KuroPillBadge(
                                text = "Not today",
                                backgroundColor = KuroColors.StatusFinishedBg,
                                textColor = KuroColors.StatusFinishedText
                            )
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onMoveUp,
                    enabled = canMoveUp,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = "Move step up",
                        tint = if (canMoveUp) KuroColors.TextSecondary else KuroColors.Border
                    )
                }
                IconButton(
                    onClick = onMoveDown,
                    enabled = canMoveDown,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Move step down",
                        tint = if (canMoveDown) KuroColors.TextSecondary else KuroColors.Border
                    )
                }
            }
        }
    }
}
