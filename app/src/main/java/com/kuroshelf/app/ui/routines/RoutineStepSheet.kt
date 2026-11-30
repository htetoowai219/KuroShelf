package com.kuroshelf.app.ui.routines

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.kuroshelf.app.data.local.entity.RoutineStepEntity
import com.kuroshelf.app.data.local.entity.ShelfProductEntity
import com.kuroshelf.app.domain.DaySchedule
import com.kuroshelf.app.domain.model.RoutinePeriod
import com.kuroshelf.app.ui.components.KuroChip
import com.kuroshelf.app.ui.components.KuroFlatCard
import com.kuroshelf.app.ui.components.KuroPrimaryButton
import com.kuroshelf.app.ui.components.kuroTextFieldColors
import com.kuroshelf.app.ui.theme.KuroColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineStepSheet(
    defaultPeriod: RoutinePeriod,
    editingStep: RoutineStepEntity?,
    linkableProducts: List<ShelfProductEntity>,
    onDismiss: () -> Unit,
    onSave: (
        id: Long?,
        period: RoutinePeriod,
        title: String,
        linkedProductId: Long?,
        activeDaysMask: Int
    ) -> Unit,
    onDelete: ((Long) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = editingStep != null

    var period by remember(editingStep, defaultPeriod) {
        mutableStateOf(editingStep?.period ?: defaultPeriod)
    }
    var title by remember(editingStep) { mutableStateOf(editingStep?.title ?: "") }
    var titleTouched by remember(editingStep) { mutableStateOf(false) }
    var linkedProductId by remember(editingStep) { mutableStateOf(editingStep?.linkedProductId) }
    var activeDaysMask by remember(editingStep) {
        mutableIntStateOf(DaySchedule.normalize(editingStep?.activeDaysMask ?: DaySchedule.EVERY_DAY_MASK))
    }

    val isTitleValid = title.trim().isNotEmpty()
    val titleError = if (titleTouched && !isTitleValid) "Step title is required" else null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = KuroColors.Background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEditing) "Edit Routine Step" else "Add Routine Step",
                    style = MaterialTheme.typography.titleLarge
                )
                if (editingStep != null && onDelete != null) {
                    TextButton(onClick = {
                        onDelete(editingStep.id)
                        onDismiss()
                    }) {
                        Text(
                            text = "Delete",
                            color = KuroColors.StatusExpiredText,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Routine",
                    style = MaterialTheme.typography.labelLarge,
                    color = KuroColors.TextPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoutinePeriod.entries.forEach { p ->
                        KuroChip(
                            label = if (p == RoutinePeriod.AM) "Morning (AM)" else "Evening (PM)",
                            selected = period == p,
                            onClick = { period = p }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleTouched = true
                },
                label = { Text("Step title *") },
                placeholder = { Text("e.g. Gentle Cleanser, Vitamin C Serum") },
                singleLine = true,
                isError = titleError != null,
                supportingText = titleError?.let { msg ->
                    { Text(text = msg, color = KuroColors.StatusExpiredText) }
                },
                colors = kuroTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Schedule",
                        style = MaterialTheme.typography.labelLarge,
                        color = KuroColors.TextPrimary
                    )
                    Text(
                        text = DaySchedule.formatShort(activeDaysMask),
                        style = MaterialTheme.typography.labelMedium,
                        color = KuroColors.RoseAccentDark
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DaySchedule.orderedDays.forEach { day ->
                        val selected = DaySchedule.isScheduledOn(activeDaysMask, day)
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) KuroColors.RoseAccent else KuroColors.Surface
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) KuroColors.RoseAccent else KuroColors.Border,
                                    shape = CircleShape
                                )
                                .clickable {
                                    activeDaysMask = DaySchedule.toggleDay(activeDaysMask, day)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = DaySchedule.singleLetter(day),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) KuroColors.OnRoseAccent else KuroColors.TextSecondary
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KuroChip(
                        label = "Daily",
                        selected = activeDaysMask == DaySchedule.EVERY_DAY_MASK,
                        onClick = { activeDaysMask = DaySchedule.EVERY_DAY_MASK }
                    )
                    KuroChip(
                        label = "MWF",
                        selected = activeDaysMask == DaySchedule.MWF_MASK,
                        onClick = { activeDaysMask = DaySchedule.MWF_MASK }
                    )
                    KuroChip(
                        label = "T/Th",
                        selected = activeDaysMask == DaySchedule.TUE_THU_MASK,
                        onClick = { activeDaysMask = DaySchedule.TUE_THU_MASK }
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Link to Shelf Bottle (optional)",
                    style = MaterialTheme.typography.labelLarge,
                    color = KuroColors.TextPrimary
                )

                KuroFlatCard(
                    containerColor = if (linkedProductId == null) KuroColors.BlushContainer else KuroColors.Surface,
                    borderColor = if (linkedProductId == null) KuroColors.RoseAccent else KuroColors.Border,
                    onClick = { linkedProductId = null }
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(
                            text = "Standalone step",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (linkedProductId == null) KuroColors.RoseAccentDark else KuroColors.TextPrimary
                        )
                        Text(
                            text = "Not tied to a specific bottle on your shelf",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                if (linkableProducts.isEmpty()) {
                    Text(
                        text = "No open or unopened bottles on your Shelf yet.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    linkableProducts.forEach { product ->
                        val selected = linkedProductId == product.id
                        KuroFlatCard(
                            containerColor = if (selected) KuroColors.BlushContainer else KuroColors.Surface,
                            borderColor = if (selected) KuroColors.RoseAccent else KuroColors.Border,
                            onClick = {
                                linkedProductId = product.id
                                if (title.isBlank()) {
                                    title = product.name
                                }
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = product.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) KuroColors.RoseAccentDark else KuroColors.TextPrimary
                                    )
                                    val sub = listOfNotNull(
                                        product.brand?.takeIf { it.isNotBlank() },
                                        product.category.displayName
                                    ).joinToString(" · ")
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                Text(
                                    text = if (selected) "Linked" else "Link",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) KuroColors.RoseAccentDark else KuroColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            KuroPrimaryButton(
                label = if (isEditing) "Save Changes" else "Save Step",
                enabled = isTitleValid,
                onClick = {
                    onSave(
                        editingStep?.id,
                        period,
                        title.trim(),
                        linkedProductId,
                        activeDaysMask
                    )
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
