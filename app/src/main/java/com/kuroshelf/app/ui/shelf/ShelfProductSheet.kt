package com.kuroshelf.app.ui.shelf

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kuroshelf.app.data.local.entity.ShelfProductEntity
import com.kuroshelf.app.domain.PaoCalculator
import com.kuroshelf.app.domain.model.ProductCategory
import com.kuroshelf.app.ui.components.CategoryPickerRow
import com.kuroshelf.app.ui.components.KuroChip
import com.kuroshelf.app.ui.components.KuroPrimaryButton
import com.kuroshelf.app.ui.components.PRESET_PAO_MONTHS
import com.kuroshelf.app.ui.components.PaoQuickSelectSection
import com.kuroshelf.app.ui.components.kuroTextFieldColors
import com.kuroshelf.app.ui.theme.KuroColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShelfProductSheet(
    editingProduct: ShelfProductEntity?,
    onDismiss: () -> Unit,
    onSave: (
        id: Long?,
        name: String,
        brand: String?,
        category: ProductCategory,
        paoMonths: Int,
        openedDate: LocalDate?,
        finishedDate: LocalDate?
    ) -> Unit,
    onDelete: ((Long) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = editingProduct != null

    var name by remember(editingProduct) { mutableStateOf(editingProduct?.name ?: "") }
    var nameTouched by remember(editingProduct) { mutableStateOf(false) }
    var brand by remember(editingProduct) { mutableStateOf(editingProduct?.brand ?: "") }
    var category by remember(editingProduct) {
        mutableStateOf(editingProduct?.category ?: ProductCategory.OTHER)
    }

    val initialPao = editingProduct?.paoMonths ?: 12
    val initialIsPreset = initialPao in PRESET_PAO_MONTHS
    var selectedPreset by remember(editingProduct) {
        mutableStateOf(if (initialIsPreset) initialPao else null)
    }
    var isCustomPao by remember(editingProduct) { mutableStateOf(!initialIsPreset) }
    var customPaoText by remember(editingProduct) {
        mutableStateOf(if (initialIsPreset) "" else initialPao.toString())
    }

    var isOpened by remember(editingProduct) {
        mutableStateOf(if (editingProduct == null) true else editingProduct.openedDate != null)
    }
    var openedDate by remember(editingProduct) {
        mutableStateOf(editingProduct?.openedDate ?: LocalDate.now())
    }

    val resolvedPao: Int? = if (isCustomPao) customPaoText.toIntOrNull() else selectedPreset
    val isNameValid = name.trim().isNotEmpty()
    val isPaoValid = PaoCalculator.isValidPaoMonths(resolvedPao)

    val nameError = if (nameTouched && !isNameValid) "Product name is required" else null
    val paoError = if (isCustomPao && !isPaoValid) {
        "Enter a valid PAO between 1 and 120 months"
    } else {
        null
    }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }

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
                    text = if (isEditing) "Edit Bottle" else "Add to Shelf",
                    style = MaterialTheme.typography.titleLarge
                )
                if (editingProduct != null && onDelete != null) {
                    TextButton(onClick = {
                        onDelete(editingProduct.id)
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

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameTouched = true
                },
                label = { Text("Product name *") },
                placeholder = { Text("e.g. Barrier Repair Cream") },
                singleLine = true,
                isError = nameError != null,
                supportingText = nameError?.let { msg ->
                    { Text(text = msg, color = KuroColors.StatusExpiredText) }
                },
                colors = kuroTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            PaoQuickSelectSection(
                selectedPreset = selectedPreset,
                isCustomMode = isCustomPao,
                customMonthsText = customPaoText,
                paoError = paoError,
                onSelectPreset = { months ->
                    selectedPreset = months
                    isCustomPao = false
                },
                onSelectCustom = {
                    isCustomPao = true
                },
                onCustomTextChange = { customPaoText = it }
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Status",
                    style = MaterialTheme.typography.labelLarge,
                    color = KuroColors.TextPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KuroChip(
                        label = if (isEditing && editingProduct?.openedDate != null && openedDate != LocalDate.now()) {
                            "Opened ${openedDate.format(dateFormatter)}"
                        } else {
                            "Opened Today"
                        },
                        selected = isOpened,
                        onClick = {
                            isOpened = true
                            if (editingProduct?.openedDate == null) {
                                openedDate = LocalDate.now()
                            }
                        }
                    )
                    KuroChip(
                        label = "Unopened",
                        selected = !isOpened,
                        onClick = { isOpened = false }
                    )
                }
            }

            OutlinedTextField(
                value = brand,
                onValueChange = { brand = it },
                label = { Text("Brand (optional)") },
                placeholder = { Text("e.g. Purito, CeraVe") },
                singleLine = true,
                colors = kuroTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelLarge,
                    color = KuroColors.TextPrimary
                )
                CategoryPickerRow(
                    selected = category,
                    onSelect = { category = it }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            KuroPrimaryButton(
                label = if (isEditing) "Save Changes" else "Save Bottle",
                enabled = isNameValid && isPaoValid,
                onClick = {
                    val pao = resolvedPao ?: return@KuroPrimaryButton
                    onSave(
                        editingProduct?.id,
                        name.trim(),
                        brand.trim().takeIf { it.isNotEmpty() },
                        category,
                        pao,
                        if (isOpened) openedDate else null,
                        editingProduct?.finishedDate
                    )
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
