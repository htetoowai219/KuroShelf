package com.kuroshelf.app.ui.reminders

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kuroshelf.app.data.preferences.ReminderSettings
import com.kuroshelf.app.domain.ReminderTimeCalculator
import com.kuroshelf.app.domain.model.RoutinePeriod
import com.kuroshelf.app.notifications.KuroNotificationHelper
import com.kuroshelf.app.ui.components.KuroFlatCard
import com.kuroshelf.app.ui.components.KuroModalSheetHeader
import com.kuroshelf.app.ui.components.KuroSecondaryButton
import com.kuroshelf.app.ui.components.KuroSheetDragHandle
import com.kuroshelf.app.ui.components.KuroSheetShape
import com.kuroshelf.app.ui.theme.KuroColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersSheet(
    settings: ReminderSettings,
    onDismiss: () -> Unit,
    onToggleAm: (Boolean) -> Unit,
    onChangeAmTime: (Int, Int) -> Unit,
    onTogglePm: (Boolean) -> Unit,
    onChangePmTime: (Int, Int) -> Unit,
    onTogglePao: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var notificationsAllowed by remember {
        mutableStateOf(KuroNotificationHelper.canPostNotifications(context))
    }
    var permissionDeniedBanner by remember { mutableStateOf(false) }
    var pendingEnableAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var editingTimeFor by remember { mutableStateOf<RoutinePeriod?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val allowed = KuroNotificationHelper.canPostNotifications(context)
                notificationsAllowed = allowed
                if (allowed) {
                    permissionDeniedBanner = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val allowed = granted && KuroNotificationHelper.canPostNotifications(context)
        notificationsAllowed = allowed
        if (allowed) {
            permissionDeniedBanner = false
            pendingEnableAction?.invoke()
        } else {
            permissionDeniedBanner = true
        }
        pendingEnableAction = null
    }

    fun handleToggle(enabled: Boolean, applyToggle: (Boolean) -> Unit) {
        if (!enabled) {
            applyToggle(false)
            return
        }
        if (KuroNotificationHelper.canPostNotifications(context)) {
            notificationsAllowed = true
            permissionDeniedBanner = false
            applyToggle(true)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingEnableAction = { applyToggle(true) }
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            permissionDeniedBanner = true
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = KuroSheetShape,
        containerColor = KuroColors.Surface,
        dragHandle = { KuroSheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KuroModalSheetHeader(
                eyebrow = "Notifications",
                title = "Offline Reminders",
                onDismiss = onDismiss
            )

            Text(
                text = "Local nudges scheduled on your device — no internet needed.",
                style = MaterialTheme.typography.bodyMedium,
                color = KuroColors.TextSecondary
            )

            if (permissionDeniedBanner && !notificationsAllowed) {
                KuroFlatCard(
                    containerColor = KuroColors.SurfaceContainerLow,
                    borderColor = KuroColors.Primary.copy(alpha = 0.35f),
                    cornerRadius = 12.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Notifications are off for KuroShelf. Enable them in Android settings to receive routine and PAO alerts.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = KuroColors.TextPrimary
                        )
                        KuroSecondaryButton(
                            label = "Open Settings",
                            onClick = { openNotificationSettings(context) }
                        )
                    }
                }
            }

            ReminderRowCard(
                title = "Morning Routine",
                subtitle = "Only notifies if AM steps are still unchecked",
                checked = settings.amEnabled,
                onCheckedChange = { enabled -> handleToggle(enabled, onToggleAm) },
                timeLabel = ReminderTimeCalculator.formatTime12Hour(settings.amHour, settings.amMinute),
                onTimeClick = { editingTimeFor = RoutinePeriod.AM }
            )

            ReminderRowCard(
                title = "Evening Routine",
                subtitle = "Only notifies if PM steps are still unchecked",
                checked = settings.pmEnabled,
                onCheckedChange = { enabled -> handleToggle(enabled, onTogglePm) },
                timeLabel = ReminderTimeCalculator.formatTime12Hour(settings.pmHour, settings.pmMinute),
                onTimeClick = { editingTimeFor = RoutinePeriod.PM }
            )

            ReminderRowCard(
                title = "PAO Expiry Warnings",
                subtitle = "Daily check at 10:00 AM for expiring or expired bottles",
                checked = settings.paoEnabled,
                onCheckedChange = { enabled -> handleToggle(enabled, onTogglePao) },
                timeLabel = null,
                onTimeClick = null
            )

            Spacer(modifier = Modifier.height(4.dp))
        }
    }

    val targetPeriod = editingTimeFor
    if (targetPeriod != null) {
        val initialHour = if (targetPeriod == RoutinePeriod.AM) settings.amHour else settings.pmHour
        val initialMinute = if (targetPeriod == RoutinePeriod.AM) settings.amMinute else settings.pmMinute
        KuroTimePickerDialog(
            title = if (targetPeriod == RoutinePeriod.AM) "Morning reminder time" else "Evening reminder time",
            initialHour = initialHour,
            initialMinute = initialMinute,
            onDismiss = { editingTimeFor = null },
            onConfirm = { hour, minute ->
                if (targetPeriod == RoutinePeriod.AM) {
                    onChangeAmTime(hour, minute)
                } else {
                    onChangePmTime(hour, minute)
                }
                editingTimeFor = null
            }
        )
    }
}

@Composable
private fun ReminderRowCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    timeLabel: String?,
    onTimeClick: (() -> Unit)?
) {
    KuroFlatCard(
        containerColor = KuroColors.SurfaceContainerLowest,
        borderColor = if (checked) KuroColors.Primary.copy(alpha = 0.35f) else KuroColors.OutlineVariant,
        cornerRadius = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = KuroColors.TextPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = KuroColors.TextSecondary
                    )
                }
                Switch(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = KuroColors.OnPrimary,
                        checkedTrackColor = KuroColors.Primary,
                        uncheckedThumbColor = KuroColors.TextSecondary,
                        uncheckedTrackColor = KuroColors.SurfaceContainerHigh,
                        uncheckedBorderColor = KuroColors.OutlineVariant
                    )
                )
            }

            if (timeLabel != null && onTimeClick != null) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(KuroColors.SurfaceContainerLow)
                        .border(1.dp, KuroColors.OutlineVariant, RoundedCornerShape(999.dp))
                        .clickable(onClick = onTimeClick)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = KuroColors.Primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = KuroColors.Primary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KuroTimePickerDialog(
    title: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    val pickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = false
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KuroColors.Surface,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = KuroColors.TextPrimary
            )
        },
        text = {
            TimePicker(
                state = pickerState,
                colors = TimePickerDefaults.colors(
                    clockDialColor = KuroColors.SurfaceContainerLow,
                    clockDialSelectedContentColor = KuroColors.OnPrimary,
                    clockDialUnselectedContentColor = KuroColors.TextPrimary,
                    selectorColor = KuroColors.Primary,
                    containerColor = KuroColors.Surface,
                    periodSelectorBorderColor = KuroColors.OutlineVariant,
                    periodSelectorSelectedContainerColor = KuroColors.Primary,
                    periodSelectorSelectedContentColor = KuroColors.OnPrimary,
                    periodSelectorUnselectedContainerColor = KuroColors.SurfaceContainerLowest,
                    periodSelectorUnselectedContentColor = KuroColors.TextSecondary,
                    timeSelectorSelectedContainerColor = KuroColors.SurfaceContainer,
                    timeSelectorSelectedContentColor = KuroColors.Primary,
                    timeSelectorUnselectedContainerColor = KuroColors.SurfaceContainerHigh,
                    timeSelectorUnselectedContentColor = KuroColors.TextPrimary
                )
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(pickerState.hour, pickerState.minute) }) {
                Text(
                    text = "Save",
                    color = KuroColors.Primary,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    color = KuroColors.TextSecondary,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    )
}

private fun openNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
    }
    context.startActivity(intent)
}
