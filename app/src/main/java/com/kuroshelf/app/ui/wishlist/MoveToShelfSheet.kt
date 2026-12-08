package com.kuroshelf.app.ui.wishlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kuroshelf.app.data.local.entity.WishlistItemEntity
import com.kuroshelf.app.domain.PaoCalculator
import com.kuroshelf.app.ui.components.KuroChip
import com.kuroshelf.app.ui.components.KuroFlatCard
import com.kuroshelf.app.ui.components.KuroModalSheetHeader
import com.kuroshelf.app.ui.components.KuroPrimaryButton
import com.kuroshelf.app.ui.components.KuroSheetDragHandle
import com.kuroshelf.app.ui.components.KuroSheetShape
import com.kuroshelf.app.ui.components.PaoQuickSelectSection
import com.kuroshelf.app.ui.theme.KuroColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoveToShelfSheet(
    item: WishlistItemEntity,
    onDismiss: () -> Unit,
    onConfirm: (paoMonths: Int, openedToday: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedPreset by remember(item) { mutableStateOf<Int?>(12) }
    var isCustomPao by remember(item) { mutableStateOf(false) }
    var customPaoText by remember(item) { mutableStateOf("") }
    var openedToday by remember(item) { mutableStateOf(false) }

    val resolvedPao = if (isCustomPao) customPaoText.toIntOrNull() else selectedPreset
    val isPaoValid = PaoCalculator.isValidPaoMonths(resolvedPao)
    val paoError = if (isCustomPao && !isPaoValid) {
        "Enter a valid PAO between 1 and 120 months"
    } else {
        null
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
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            KuroModalSheetHeader(
                eyebrow = "Shelf Transfer",
                title = "Move to Shelf",
                onDismiss = onDismiss
            )

            val subtitle = listOfNotNull(
                item.brand?.takeIf { it.isNotBlank() },
                item.category.displayName
            ).joinToString(" · ")

            KuroFlatCard(
                containerColor = KuroColors.SurfaceContainerLow,
                borderColor = KuroColors.OutlineVariant,
                cornerRadius = 12.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = KuroColors.TextPrimary
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = KuroColors.TextSecondary
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Initial shelf state",
                    style = MaterialTheme.typography.labelLarge,
                    color = KuroColors.TextPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KuroChip(
                        label = "Unopened",
                        selected = !openedToday,
                        onClick = { openedToday = false }
                    )
                    KuroChip(
                        label = "Opened Today",
                        selected = openedToday,
                        onClick = { openedToday = true }
                    )
                }
            }

            PaoQuickSelectSection(
                selectedPreset = selectedPreset,
                isCustomMode = isCustomPao,
                customMonthsText = customPaoText,
                paoError = paoError,
                onSelectPreset = { months ->
                    selectedPreset = months
                    isCustomPao = false
                },
                onSelectCustom = { isCustomPao = true },
                onCustomTextChange = { customPaoText = it }
            )

            KuroPrimaryButton(
                label = "Move to Shelf",
                enabled = isPaoValid,
                onClick = {
                    val pao = resolvedPao ?: return@KuroPrimaryButton
                    onConfirm(pao, openedToday)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
