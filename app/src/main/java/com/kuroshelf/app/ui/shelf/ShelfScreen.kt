package com.kuroshelf.app.ui.shelf

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kuroshelf.app.data.local.entity.ShelfProductEntity
import com.kuroshelf.app.domain.model.MascotState
import com.kuroshelf.app.domain.model.ProductStatus
import com.kuroshelf.app.ui.components.KuroChip
import com.kuroshelf.app.ui.components.KuroEmptyState
import com.kuroshelf.app.ui.components.KuroFlatCard
import com.kuroshelf.app.ui.components.KuroPillBadge
import com.kuroshelf.app.ui.components.KuroSecondaryButton
import com.kuroshelf.app.ui.components.ProductStatusBadge
import com.kuroshelf.app.ui.theme.KuroColors
import java.time.format.DateTimeFormatter

@Composable
fun ShelfScreen(
    viewModel: ShelfViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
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
    var editingProduct by remember { mutableStateOf<ShelfProductEntity?>(null) }
    var finishingProduct by remember { mutableStateOf<ShelfProductEntity?>(null) }
    var reviewingProduct by remember { mutableStateOf<ShelfProductEntity?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = KuroColors.Background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingProduct = null
                    showSheet = true
                },
                containerColor = KuroColors.RoseAccent,
                contentColor = KuroColors.OnRoseAccent,
                elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp)
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = "Add bottle to shelf")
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
            Text(
                text = "PAO Shelf",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = if (uiState.totalCount == 0) {
                    "Track open bottles and period-after-opening dates"
                } else {
                    "${uiState.totalCount} bottle${if (uiState.totalCount == 1) "" else "s"} tracked"
                },
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShelfFilter.entries.forEach { filter ->
                    KuroChip(
                        label = filter.label,
                        selected = uiState.selectedFilter == filter,
                        onClick = { viewModel.selectFilter(filter) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.items.isEmpty()) {
                val isFilteredEmpty = uiState.totalCount > 0 && uiState.selectedFilter != ShelfFilter.ALL
                KuroEmptyState(
                    title = if (isFilteredEmpty) {
                        "No ${uiState.selectedFilter.label.lowercase()} bottles"
                    } else {
                        "Your shelf is empty"
                    },
                    subtitle = if (isFilteredEmpty) {
                        "Try another status filter or log a new skincare bottle."
                    } else {
                        "Add a bottle in seconds with just its name and PAO duration."
                    },
                    ctaLabel = "Add a bottle",
                    mascotState = if (uiState.selectedFilter == ShelfFilter.FINISHED) {
                        MascotState.BOTTLE_FINISHED
                    } else {
                        MascotState.EMPTY_CURIOUS
                    },
                    onCtaClick = {
                        editingProduct = null
                        showSheet = true
                    }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.items, key = { it.entity.id }) { item ->
                        ShelfProductCard(
                            item = item,
                            onClick = {
                                editingProduct = item.entity
                                showSheet = true
                            },
                            onOpenToday = { viewModel.markOpenedToday(item.entity.id) },
                            onFinish = { finishingProduct = item.entity },
                            onEditReview = { reviewingProduct = item.entity }
                        )
                    }
                }
            }
        }
    }

    if (showSheet) {
        ShelfProductSheet(
            editingProduct = editingProduct,
            onDismiss = { showSheet = false },
            onSave = { id, name, brand, category, paoMonths, openedDate, finishedDate ->
                viewModel.saveProduct(
                    id = id,
                    name = name,
                    brand = brand,
                    category = category,
                    paoMonths = paoMonths,
                    openedDate = openedDate,
                    finishedDate = finishedDate
                )
            },
            onDelete = { id -> viewModel.deleteProduct(id) }
        )
    }

    val productToFinish = finishingProduct
    if (productToFinish != null) {
        FinishBottleSheet(
            product = productToFinish,
            isEditOnly = false,
            onDismiss = { finishingProduct = null },
            onConfirm = { rating, reviewNote, addToRepurchase ->
                viewModel.finishProductWithReview(
                    product = productToFinish,
                    rating = rating,
                    reviewNote = reviewNote,
                    addToRepurchase = addToRepurchase
                )
            }
        )
    }

    val productToReview = reviewingProduct
    if (productToReview != null) {
        FinishBottleSheet(
            product = productToReview,
            isEditOnly = true,
            onDismiss = { reviewingProduct = null },
            onConfirm = { rating, reviewNote, _ ->
                viewModel.updateProductReview(
                    productId = productToReview.id,
                    rating = rating,
                    reviewNote = reviewNote
                )
            }
        )
    }
}

@Composable
private fun ShelfProductCard(
    item: ShelfProductUiItem,
    onClick: () -> Unit,
    onOpenToday: () -> Unit,
    onFinish: () -> Unit,
    onEditReview: () -> Unit
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    val entity = item.entity

    KuroFlatCard(onClick = onClick) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entity.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (!entity.brand.isNullOrBlank()) {
                        Text(
                            text = entity.brand,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                ProductStatusBadge(
                    status = item.status,
                    label = item.remainingLabel
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                KuroPillBadge(
                    text = entity.category.displayName,
                    backgroundColor = KuroColors.BlushContainer,
                    textColor = KuroColors.RoseAccentDark
                )
                Text(
                    text = "${entity.paoMonths}M PAO",
                    style = MaterialTheme.typography.labelMedium
                )
                if (item.expiryDate != null && item.status != ProductStatus.FINISHED) {
                    Text(
                        text = "· Exp ${item.expiryDate.format(dateFormatter)}",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            when (item.status) {
                ProductStatus.UNOPENED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        KuroSecondaryButton(
                            label = "Open Today",
                            onClick = onOpenToday
                        )
                    }
                }
                ProductStatus.ACTIVE,
                ProductStatus.EXPIRING_SOON,
                ProductStatus.EXPIRED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        KuroSecondaryButton(
                            label = "Finish",
                            onClick = onFinish
                        )
                    }
                }
                ProductStatus.FINISHED -> {
                    val hasReview = entity.rating != null || !entity.reviewNote.isNullOrBlank()
                    if (hasReview) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(KuroColors.Background)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val savedRating = entity.rating
                            if (savedRating != null) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    for (star in 1..5) {
                                        Icon(
                                            imageVector = if (star <= savedRating) {
                                                Icons.Rounded.Star
                                            } else {
                                                Icons.Rounded.StarOutline
                                            },
                                            contentDescription = null,
                                            tint = if (star <= savedRating) {
                                                KuroColors.RoseAccent
                                            } else {
                                                KuroColors.Border
                                            },
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            if (!entity.reviewNote.isNullOrBlank()) {
                                Text(
                                    text = "\"${entity.reviewNote}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = KuroColors.TextSecondary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        KuroSecondaryButton(
                            label = if (hasReview) "Edit Review" else "Add Review",
                            onClick = onEditReview
                        )
                    }
                }
            }
        }
    }
}
