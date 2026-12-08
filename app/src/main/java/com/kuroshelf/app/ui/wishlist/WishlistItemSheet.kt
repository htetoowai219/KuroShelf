package com.kuroshelf.app.ui.wishlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import com.kuroshelf.app.data.local.entity.WishlistItemEntity
import com.kuroshelf.app.domain.SharedWishlistDraft
import com.kuroshelf.app.domain.model.ProductCategory
import com.kuroshelf.app.domain.model.WishlistPriority
import com.kuroshelf.app.domain.model.WishlistType
import com.kuroshelf.app.ui.components.CategoryPickerRow
import com.kuroshelf.app.ui.components.KuroChip
import com.kuroshelf.app.ui.components.KuroModalSheetHeader
import com.kuroshelf.app.ui.components.KuroPrimaryButton
import com.kuroshelf.app.ui.components.KuroSheetDragHandle
import com.kuroshelf.app.ui.components.KuroSheetShape
import com.kuroshelf.app.ui.components.kuroTextFieldColors
import com.kuroshelf.app.ui.theme.JetBrainsMonoFamily
import com.kuroshelf.app.ui.theme.KuroColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistItemSheet(
    editingItem: WishlistItemEntity?,
    initialDraft: SharedWishlistDraft? = null,
    onDismiss: () -> Unit,
    onSave: (
        id: Long?,
        name: String,
        brand: String?,
        category: ProductCategory,
        listType: WishlistType,
        price: String?,
        url: String?,
        notes: String?,
        priority: WishlistPriority
    ) -> Unit,
    onDelete: ((Long) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = editingItem != null

    var name by remember(editingItem, initialDraft) {
        mutableStateOf(editingItem?.name ?: initialDraft?.name ?: "")
    }
    var nameTouched by remember(editingItem, initialDraft) { mutableStateOf(false) }
    var brand by remember(editingItem, initialDraft) { mutableStateOf(editingItem?.brand ?: "") }
    var category by remember(editingItem, initialDraft) {
        mutableStateOf(editingItem?.category ?: ProductCategory.OTHER)
    }
    var listType by remember(editingItem, initialDraft) {
        mutableStateOf(editingItem?.listType ?: WishlistType.TO_TRY)
    }
    var priority by remember(editingItem, initialDraft) {
        mutableStateOf(editingItem?.priority ?: WishlistPriority.MEDIUM)
    }
    var price by remember(editingItem, initialDraft) { mutableStateOf(editingItem?.price ?: "") }
    var url by remember(editingItem, initialDraft) {
        mutableStateOf(editingItem?.url ?: initialDraft?.url ?: "")
    }
    var notes by remember(editingItem, initialDraft) { mutableStateOf(editingItem?.notes ?: "") }

    val isNameValid = name.trim().isNotEmpty()
    val nameError = if (nameTouched && !isNameValid) "Item name is required" else null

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
                eyebrow = "Wishlist & Rebuy",
                title = if (isEditing) "Edit Wishlist Item" else "Add to Wishlist",
                onDismiss = onDismiss
            )

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameTouched = true
                },
                label = { Text("Product name *") },
                placeholder = { Text("e.g. Relief Sun SPF50+") },
                singleLine = true,
                isError = nameError != null,
                supportingText = nameError?.let { msg ->
                    { Text(text = msg, color = KuroColors.StatusExpiredText) }
                },
                colors = kuroTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "List",
                    style = MaterialTheme.typography.labelLarge,
                    color = KuroColors.TextPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WishlistType.entries.forEach { type ->
                        KuroChip(
                            label = type.displayName,
                            selected = listType == type,
                            onClick = { listType = type }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Priority",
                    style = MaterialTheme.typography.labelLarge,
                    color = KuroColors.TextPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WishlistPriority.entries.forEach { p ->
                        KuroChip(
                            label = p.displayName,
                            selected = priority == p,
                            onClick = { priority = p }
                        )
                    }
                }
            }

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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Brand") },
                    singleLine = true,
                    colors = kuroTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1.3f)
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price") },
                    placeholder = { Text("$18") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontFeatureSettings = "tnum"
                    ),
                    colors = kuroTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.9f)
                )
            }

            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("Link (optional)") },
                placeholder = { Text("https://...") },
                singleLine = true,
                colors = kuroTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                placeholder = { Text("Shade, size, or why you want to try it") },
                minLines = 2,
                maxLines = 4,
                colors = kuroTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            KuroPrimaryButton(
                label = if (isEditing) "Save Changes" else "Save to Wishlist",
                enabled = isNameValid,
                onClick = {
                    onSave(
                        editingItem?.id,
                        name.trim(),
                        brand.trim().takeIf { it.isNotEmpty() },
                        category,
                        listType,
                        price.trim().takeIf { it.isNotEmpty() },
                        url.trim().takeIf { it.isNotEmpty() },
                        notes.trim().takeIf { it.isNotEmpty() },
                        priority
                    )
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (editingItem != null && onDelete != null) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TextButton(onClick = {
                        onDelete(editingItem.id)
                        onDismiss()
                    }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = KuroColors.StatusExpiredText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Delete Item",
                            color = KuroColors.StatusExpiredText,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
