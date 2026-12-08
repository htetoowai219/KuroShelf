package com.kuroshelf.app.ui.routines

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.kuroshelf.app.ui.components.KuroCircleIconButton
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
                shape = CircleShape,
                containerColor = KuroColors.Primary,
                contentColor = KuroColors.OnPrimary,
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
        ) {
            RoutinesStickyTopBar(
                mascotState = uiState.mascotState,
                themeMode = themeMode,
                hasActiveReminders = reminderSettings.hasAnyEnabled,
                onOpenAppearance = { showAppearanceSheet = true },
                onOpenBackup = { showBackupSheet = true },
                onOpenReminders = { showRemindersSheet = true }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "hero_card") {
                    RoutineHeroProgressCard(
                        mascotState = uiState.mascotState,
                        selectedPeriod = uiState.selectedPeriod,
                        completedCount = uiState.completedCount,
                        totalCount = uiState.totalCount,
                        expiringOrExpiredCount = uiState.expiringOrExpiredCount,
                        onNavigateToShelf = onNavigateToShelf
                    )
                }

                item(key = "period_controls") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoutinePeriodPillToggle(
                            selectedPeriod = uiState.selectedPeriod,
                            onSelectPeriod = viewModel::selectPeriod,
                            modifier = Modifier.weight(1f)
                        )
                        KuroChip(
                            label = if (uiState.showAllDays) "All days" else "Today",
                            selected = uiState.showAllDays,
                            onClick = { viewModel.setShowAllDays(!uiState.showAllDays) }
                        )
                    }
                }

                item(key = "steps_header") {
                    val periodStepsTitle = if (uiState.selectedPeriod == RoutinePeriod.AM) {
                        "Morning Steps"
                    } else {
                        "Evening Steps"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = periodStepsTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = KuroColors.TextPrimary
                        )
                        val countLabel = if (uiState.steps.size == 1) "1 step" else "${uiState.steps.size} steps"
                        KuroPillBadge(
                            text = countLabel,
                            backgroundColor = KuroColors.SurfaceContainerHigh,
                            textColor = KuroColors.TextSecondary,
                            useMonoFont = true
                        )
                    }
                }

                if (uiState.steps.isEmpty()) {
                    item(key = "empty_steps") {
                        val periodLabel = if (uiState.selectedPeriod == RoutinePeriod.AM) "morning" else "evening"
                        val hasOffDaySteps = !uiState.showAllDays && uiState.allPeriodStepsCount > 0
                        KuroEmptyState(
                            mascotState = MascotState.EMPTY_CURIOUS,
                            title = if (hasOffDaySteps) {
                                "No $periodLabel steps today"
                            } else {
                                "No $periodLabel steps yet"
                            },
                            subtitle = if (hasOffDaySteps) {
                                "You have ${uiState.allPeriodStepsCount} scheduled step(s) for other weekdays."
                            } else {
                                "Add cleanser, serum, sunscreen, or actives — and optionally link bottles from your shelf."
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
                    }
                } else {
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
private fun RoutinesStickyTopBar(
    mascotState: MascotState,
    themeMode: ThemeMode,
    hasActiveReminders: Boolean,
    onOpenAppearance: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenReminders: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(KuroColors.Surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KuroMascot(
                    state = mascotState,
                    size = 36.dp,
                    showBorder = true
                )
                Text(
                    text = "KuroShelf",
                    style = MaterialTheme.typography.headlineMedium,
                    color = KuroColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                KuroCircleIconButton(
                    icon = when (themeMode) {
                        ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                        ThemeMode.LIGHT -> Icons.Rounded.LightMode
                        ThemeMode.DARK -> Icons.Rounded.DarkMode
                    },
                    contentDescription = "Appearance",
                    onClick = onOpenAppearance
                )
                KuroCircleIconButton(
                    icon = Icons.Rounded.SaveAlt,
                    contentDescription = "JSON backup",
                    onClick = onOpenBackup
                )
                KuroCircleIconButton(
                    icon = if (hasActiveReminders) Icons.Rounded.Notifications else Icons.Rounded.NotificationsNone,
                    contentDescription = "Reminders",
                    onClick = onOpenReminders,
                    showBadgeDot = hasActiveReminders,
                    tint = if (hasActiveReminders) KuroColors.Primary else KuroColors.TextSecondary
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = KuroColors.OutlineVariant)
    }
}

@Composable
private fun RoutineHeroProgressCard(
    mascotState: MascotState,
    selectedPeriod: RoutinePeriod,
    completedCount: Int,
    totalCount: Int,
    expiringOrExpiredCount: Int,
    onNavigateToShelf: () -> Unit
) {
    val (headline, subtitle) = when (mascotState) {
        MascotState.AM_COMPLETE -> "Morning Complete" to "Kuro approves — you are ready for the day."
        MascotState.PM_SHEET_MASK -> "Evening Complete" to "Sheet mask on. Time to wind down."
        MascotState.EXPIRY_ALERT -> {
            val periodHeadline = if (selectedPeriod == RoutinePeriod.AM) "Morning Glow" else "Evening Wind-Down"
            periodHeadline to "Kuro spotted a bottle on your shelf needing a PAO check."
        }
        MascotState.IDLE_LOUNGE,
        MascotState.EMPTY_CURIOUS,
        MascotState.BOTTLE_FINISHED,
        MascotState.WISHLIST_DREAMING -> {
            val periodHeadline = if (selectedPeriod == RoutinePeriod.AM) "Morning Glow" else "Evening Wind-Down"
            val helper = if (totalCount == 0) {
                "Build a gentle, repeatable ritual step by step."
            } else {
                "Take a mindful moment for your skin."
            }
            periodHeadline to helper
        }
    }

    val targetProgress = if (totalCount == 0) 0f else (completedCount.toFloat() / totalCount).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 300),
        label = "routineProgress"
    )

    KuroFlatCard(
        containerColor = KuroColors.SurfaceContainerLow,
        borderColor = KuroColors.OutlineVariant,
        cornerRadius = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "DAILY RITUAL",
                        style = MaterialTheme.typography.labelMedium,
                        color = KuroColors.Primary,
                        letterSpacing = 0.9.sp
                    )
                    Text(
                        text = headline,
                        style = MaterialTheme.typography.displayMedium,
                        color = KuroColors.TextPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = KuroColors.TextSecondary
                    )
                }

                KuroMascot(
                    state = mascotState,
                    size = 68.dp
                )
            }

            if (expiringOrExpiredCount > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(KuroColors.StatusExpiringBg)
                        .border(
                            1.dp,
                            KuroColors.StatusExpiringText.copy(alpha = 0.25f),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable(onClick = onNavigateToShelf)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = KuroColors.StatusExpiringText,
                            modifier = Modifier.size(16.dp)
                        )
                        val countWord = if (expiringOrExpiredCount == 1) "bottle" else "bottles"
                        Text(
                            text = "$expiringOrExpiredCount shelf $countWord expiring or expired — review PAO",
                            style = MaterialTheme.typography.labelLarge,
                            color = KuroColors.StatusExpiringText
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Open Shelf",
                        tint = KuroColors.StatusExpiringText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Checklist progress",
                        style = MaterialTheme.typography.labelMedium,
                        color = KuroColors.TextSecondary
                    )
                    Text(
                        text = "$completedCount / $totalCount done",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = KuroColors.Primary
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(KuroColors.SurfaceContainerHighest)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedProgress)
                            .clip(RoundedCornerShape(999.dp))
                            .background(KuroColors.Primary)
                    )
                }
            }
        }
    }
}

@Composable
private fun RoutinePeriodPillToggle(
    selectedPeriod: RoutinePeriod,
    onSelectPeriod: (RoutinePeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(KuroColors.SurfaceContainerHigh)
            .border(1.dp, KuroColors.OutlineVariant, RoundedCornerShape(999.dp))
            .padding(4.dp)
    ) {
        RoutinePeriod.entries.forEach { period ->
            val isSelected = period == selectedPeriod
            val icon = if (period == RoutinePeriod.AM) Icons.Rounded.WbSunny else Icons.Rounded.Bedtime
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isSelected) KuroColors.Primary else KuroColors.SurfaceContainerHigh)
                    .clickable { onSelectPeriod(period) }
                    .padding(vertical = 9.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) KuroColors.OnPrimary else KuroColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = period.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) KuroColors.OnPrimary else KuroColors.TextSecondary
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
    val entity = item.entity
    val scheduledToday = item.isScheduledToday
    val checked = scheduledToday && item.isCheckedToday

    val containerColor = when {
        !scheduledToday -> KuroColors.SurfaceContainerHigh
        checked -> KuroColors.SurfaceContainerLow
        else -> KuroColors.SurfaceContainerLowest
    }
    val borderColor = when {
        checked -> KuroColors.Primary.copy(alpha = 0.35f)
        else -> KuroColors.OutlineVariant
    }

    KuroFlatCard(
        containerColor = containerColor,
        borderColor = borderColor,
        cornerRadius = 12.dp,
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
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            !scheduledToday -> KuroColors.SurfaceContainerHighest
                            checked -> KuroColors.Primary
                            else -> KuroColors.SurfaceContainerLowest
                        }
                    )
                    .border(
                        width = 1.5.dp,
                        color = when {
                            !scheduledToday -> KuroColors.OutlineVariant
                            checked -> KuroColors.Primary
                            else -> KuroColors.Outline
                        },
                        shape = CircleShape
                    )
                    .clickable(enabled = scheduledToday, onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Completed",
                        tint = KuroColors.OnPrimary,
                        modifier = Modifier.size(15.dp)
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
                        !scheduledToday || checked -> KuroColors.TextSecondary
                        else -> KuroColors.TextPrimary
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (item.linkedProductName != null) {
                    val subtitle = listOfNotNull(
                        item.linkedProductName,
                        item.linkedProductBrand?.takeIf { it.isNotBlank() }
                    ).joinToString(" · ")
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (scheduledToday) KuroColors.Secondary else KuroColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
                                backgroundColor = KuroColors.SurfaceContainer,
                                textColor = KuroColors.Secondary,
                                useMonoFont = true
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
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = "Move step up",
                        tint = if (canMoveUp) KuroColors.TextSecondary else KuroColors.OutlineVariant
                    )
                }
                IconButton(
                    onClick = onMoveDown,
                    enabled = canMoveDown,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Move step down",
                        tint = if (canMoveDown) KuroColors.TextSecondary else KuroColors.OutlineVariant
                    )
                }
            }
        }
    }
}
