package com.kuroshelf.app.ui.shelf

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.kuroshelf.app.ui.components.KuroMascot
import com.kuroshelf.app.ui.components.KuroPillBadge
import com.kuroshelf.app.ui.components.KuroSecondaryButton
import com.kuroshelf.app.ui.components.ProductStatusBadge
import com.kuroshelf.app.ui.theme.JetBrainsMonoFamily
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

    fun toggleHealthFilter(targetFilter: ShelfFilter) {
        val next = if (uiState.selectedFilter == targetFilter) ShelfFilter.ALL else targetFilter
        viewModel.selectFilter(next)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = KuroColors.Background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingProduct = null
                    showSheet = true
                },
                shape = CircleShape,
                containerColor = KuroColors.Primary,
                contentColor = KuroColors.OnPrimary,
                elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp)
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = "Add bottle to shelf")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 18.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "shelf_header") {
                val headerMascot = when {
                    uiState.selectedFilter == ShelfFilter.FINISHED -> MascotState.BOTTLE_FINISHED
                    uiState.expiringOrExpiredCount > 0 -> MascotState.EXPIRY_ALERT
                    else -> MascotState.IDLE_LOUNGE
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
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
                            text = "SHELF INVENTORY",
                            style = MaterialTheme.typography.labelMedium,
                            color = KuroColors.Primary,
                            letterSpacing = 0.9.sp
                        )
                        Text(
                            text = "PAO Shelf",
                            style = MaterialTheme.typography.displayMedium,
                            color = KuroColors.TextPrimary
                        )
                        Text(
                            text = if (uiState.totalCount == 0) {
                                "Track open bottles and period-after-opening dates"
                            } else {
                                "${uiState.totalCount} bottle${if (uiState.totalCount == 1) "" else "s"} tracked"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = KuroColors.TextSecondary
                        )
                    }
                    KuroMascot(
                        state = headerMascot,
                        size = 64.dp
                    )
                }
            }

            item(key = "health_strip") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ShelfHealthTile(
                        count = uiState.activeCount,
                        label = "Active",
                        accentColor = KuroColors.StatusActiveText,
                        selected = uiState.selectedFilter == ShelfFilter.ACTIVE,
                        onClick = { toggleHealthFilter(ShelfFilter.ACTIVE) },
                        modifier = Modifier.weight(1f)
                    )
                    ShelfHealthTile(
                        count = uiState.expiringSoonCount,
                        label = "Expiring",
                        accentColor = KuroColors.StatusExpiringText,
                        selected = uiState.selectedFilter == ShelfFilter.EXPIRING_SOON,
                        onClick = { toggleHealthFilter(ShelfFilter.EXPIRING_SOON) },
                        modifier = Modifier.weight(1f)
                    )
                    ShelfHealthTile(
                        count = uiState.expiredCount,
                        label = "Expired",
                        accentColor = KuroColors.StatusExpiredText,
                        selected = uiState.selectedFilter == ShelfFilter.EXPIRED,
                        onClick = { toggleHealthFilter(ShelfFilter.EXPIRED) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item(key = "filter_chips") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ShelfFilter.entries, key = { it.name }) { filter ->
                        KuroChip(
                            label = filter.label,
                            selected = uiState.selectedFilter == filter,
                            onClick = { viewModel.selectFilter(filter) }
                        )
                    }
                }
            }

            if (uiState.items.isEmpty()) {
                item(key = "shelf_empty") {
                    val isFilteredEmpty = uiState.totalCount > 0 && uiState.selectedFilter != ShelfFilter.ALL
                    KuroEmptyState(
                        modifier = Modifier.padding(horizontal = 16.dp),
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
                }
            } else {
                items(uiState.items, key = { it.entity.id }) { item ->
                    ShelfProductCard(
                        item = item,
                        modifier = Modifier.padding(horizontal = 16.dp),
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
private fun ShelfHealthTile(
    count: Int,
    label: String,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    KuroFlatCard(
        modifier = modifier,
        containerColor = if (selected) KuroColors.SurfaceContainerLow else KuroColors.SurfaceContainerLowest,
        borderColor = if (selected) KuroColors.Primary else KuroColors.OutlineVariant,
        cornerRadius = 12.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Medium,
                    fontFeatureSettings = "tnum"
                ),
                color = accentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) KuroColors.Primary else KuroColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ShelfProductCard(
    item: ShelfProductUiItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onOpenToday: () -> Unit,
    onFinish: () -> Unit,
    onEditReview: () -> Unit
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    val entity = item.entity
    val borderColor = when (item.status) {
        ProductStatus.EXPIRING_SOON -> KuroColors.StatusExpiringText.copy(alpha = 0.35f)
        ProductStatus.EXPIRED -> KuroColors.StatusExpiredText.copy(alpha = 0.45f)
        else -> KuroColors.OutlineVariant
    }

    KuroFlatCard(
        modifier = modifier,
        containerColor = KuroColors.SurfaceContainerLowest,
        borderColor = borderColor,
        cornerRadius = 12.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = entity.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = KuroColors.TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!entity.brand.isNullOrBlank()) {
                        Text(
                            text = entity.brand,
                            style = MaterialTheme.typography.bodyMedium,
                            color = KuroColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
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
                    backgroundColor = KuroColors.SurfaceContainerLow,
                    textColor = KuroColors.Secondary
                )
                Text(
                    text = "${entity.paoMonths}M PAO",
                    style = MaterialTheme.typography.labelSmall,
                    color = KuroColors.TextSecondary
                )
                if (item.expiryDate != null && item.status != ProductStatus.FINISHED) {
                    Text(
                        text = "· Exp ${item.expiryDate.format(dateFormatter)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = KuroColors.TextMuted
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
                                .background(KuroColors.SurfaceContainerLow)
                                .border(1.dp, KuroColors.OutlineVariant, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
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
                                                KuroColors.Primary
                                            } else {
                                                KuroColors.Outline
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
