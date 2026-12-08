package com.kuroshelf.app.ui.shelf

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kuroshelf.app.data.local.entity.ShelfProductEntity
import com.kuroshelf.app.domain.BackupSerializer
import com.kuroshelf.app.domain.model.MascotState
import com.kuroshelf.app.ui.components.KuroFlatCard
import com.kuroshelf.app.ui.components.KuroMascot
import com.kuroshelf.app.ui.components.KuroModalSheetHeader
import com.kuroshelf.app.ui.components.KuroPrimaryButton
import com.kuroshelf.app.ui.components.KuroSheetDragHandle
import com.kuroshelf.app.ui.components.KuroSheetShape
import com.kuroshelf.app.ui.components.kuroTextFieldColors
import com.kuroshelf.app.ui.theme.KuroColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinishBottleSheet(
    product: ShelfProductEntity,
    isEditOnly: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (rating: Int?, reviewNote: String?, addToRepurchase: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var rating by remember(product) { mutableStateOf(product.rating) }
    var reviewNote by remember(product) { mutableStateOf(product.reviewNote ?: "") }
    var addToRepurchase by remember(product) { mutableStateOf(false) }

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
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            KuroModalSheetHeader(
                eyebrow = "Empty Bottle",
                title = if (isEditOnly) "Empty Bottle Review" else "Finish Bottle",
                onDismiss = onDismiss
            )

            KuroFlatCard(
                containerColor = KuroColors.SurfaceContainerLow,
                borderColor = KuroColors.OutlineVariant,
                cornerRadius = 12.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    KuroMascot(
                        state = MascotState.BOTTLE_FINISHED,
                        size = 58.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = KuroColors.TextPrimary
                        )
                        if (!product.brand.isNullOrBlank()) {
                            Text(
                                text = product.brand,
                                style = MaterialTheme.typography.bodyMedium,
                                color = KuroColors.TextSecondary
                            )
                        }
                    }
                }
            }

            if (!isEditOnly) {
                Text(
                    text = "This bottle will be marked Finished and unlinked from any routine steps. Rating and notes are optional.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KuroColors.TextSecondary
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rating (optional)",
                        style = MaterialTheme.typography.labelLarge,
                        color = KuroColors.TextPrimary
                    )
                    Text(
                        text = if (rating != null) "$rating / 5 stars" else "Tap a star",
                        style = MaterialTheme.typography.labelSmall,
                        color = KuroColors.Primary
                    )
                }

                KuroFlatCard(
                    containerColor = KuroColors.SurfaceContainerLowest,
                    borderColor = KuroColors.OutlineVariant,
                    cornerRadius = 12.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (star in 1..5) {
                            val filled = (rating ?: 0) >= star
                            IconButton(
                                onClick = {
                                    rating = if (rating == star) null else star
                                }
                            ) {
                                Icon(
                                    imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                    contentDescription = "$star star${if (star == 1) "" else "s"}",
                                    tint = if (filled) KuroColors.Primary else KuroColors.Outline,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = reviewNote,
                onValueChange = { input ->
                    if (input.length <= BackupSerializer.MAX_REVIEW_NOTE_LENGTH) {
                        reviewNote = input
                    }
                },
                label = { Text("Empty bottle review (optional)") },
                placeholder = { Text("How did your skin feel? Would you repurchase?") },
                minLines = 2,
                maxLines = 4,
                supportingText = {
                    Text(
                        text = "${reviewNote.length} / ${BackupSerializer.MAX_REVIEW_NOTE_LENGTH}",
                        style = MaterialTheme.typography.labelSmall,
                        color = KuroColors.TextMuted
                    )
                },
                colors = kuroTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (!isEditOnly) {
                KuroFlatCard(
                    containerColor = KuroColors.SurfaceContainerLowest,
                    borderColor = KuroColors.OutlineVariant,
                    cornerRadius = 12.dp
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
                                text = "Add to Repurchase wishlist",
                                style = MaterialTheme.typography.labelLarge,
                                color = KuroColors.TextPrimary
                            )
                            Text(
                                text = "Save this bottle under Wishlist → Repurchase",
                                style = MaterialTheme.typography.bodyMedium,
                                color = KuroColors.TextSecondary
                            )
                        }
                        Switch(
                            checked = addToRepurchase,
                            onCheckedChange = { addToRepurchase = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = KuroColors.OnPrimary,
                                checkedTrackColor = KuroColors.Primary,
                                uncheckedThumbColor = KuroColors.TextSecondary,
                                uncheckedTrackColor = KuroColors.SurfaceContainerHigh,
                                uncheckedBorderColor = KuroColors.OutlineVariant
                            )
                        )
                    }
                }
            }

            KuroPrimaryButton(
                label = if (isEditOnly) "Save Review" else "Finish Bottle",
                onClick = {
                    onConfirm(rating, reviewNote, addToRepurchase)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
