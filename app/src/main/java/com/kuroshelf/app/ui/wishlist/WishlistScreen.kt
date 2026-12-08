package com.kuroshelf.app.ui.wishlist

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kuroshelf.app.data.local.entity.WishlistItemEntity
import com.kuroshelf.app.domain.SharedWishlistDraft
import com.kuroshelf.app.domain.model.MascotState
import com.kuroshelf.app.domain.model.WishlistPriority
import com.kuroshelf.app.domain.model.WishlistType
import com.kuroshelf.app.ui.components.KuroChip
import com.kuroshelf.app.ui.components.KuroEmptyState
import com.kuroshelf.app.ui.components.KuroFlatCard
import com.kuroshelf.app.ui.components.KuroMascot
import com.kuroshelf.app.ui.components.KuroPillBadge
import com.kuroshelf.app.ui.components.KuroSecondaryButton
import com.kuroshelf.app.ui.theme.JetBrainsMonoFamily
import com.kuroshelf.app.ui.theme.KuroColors

@Composable
fun WishlistScreen(
    viewModel: WishlistViewModel,
    pendingShareDraft: SharedWishlistDraft? = null,
    onShareDraftConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showItemSheet by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<WishlistItemEntity?>(null) }
    var activeShareDraft by remember { mutableStateOf<SharedWishlistDraft?>(null) }
    var itemToMove by remember { mutableStateOf<WishlistItemEntity?>(null) }

    LaunchedEffect(pendingShareDraft) {
        if (pendingShareDraft != null) {
            editingItem = null
            activeShareDraft = pendingShareDraft
            showItemSheet = true
            onShareDraftConsumed()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = KuroColors.Background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingItem = null
                    activeShareDraft = null
                    showItemSheet = true
                },
                shape = CircleShape,
                containerColor = KuroColors.Primary,
                contentColor = KuroColors.OnPrimary,
                elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp)
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = "Add wishlist item")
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
            item(key = "wishlist_header") {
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
                            text = "WISHLIST & REBUY",
                            style = MaterialTheme.typography.labelMedium,
                            color = KuroColors.Primary,
                            letterSpacing = 0.9.sp
                        )
                        Text(
                            text = "Wishlist",
                            style = MaterialTheme.typography.displayMedium,
                            color = KuroColors.TextPrimary
                        )
                        Text(
                            text = if (uiState.totalCount == 0) {
                                "Save skincare to try or repurchase next"
                            } else {
                                "${uiState.totalCount} saved item${if (uiState.totalCount == 1) "" else "s"}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = KuroColors.TextSecondary
                        )
                    }
                    KuroMascot(
                        state = MascotState.WISHLIST_DREAMING,
                        size = 64.dp
                    )
                }
            }

            item(key = "wishlist_filters") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(WishlistFilter.entries, key = { it.name }) { filter ->
                        KuroChip(
                            label = filter.label,
                            selected = uiState.selectedFilter == filter,
                            onClick = { viewModel.selectFilter(filter) }
                        )
                    }
                }
            }

            if (uiState.items.isEmpty()) {
                item(key = "wishlist_empty") {
                    val isFilteredEmpty = uiState.totalCount > 0 && uiState.selectedFilter != WishlistFilter.ALL
                    KuroEmptyState(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        title = if (isFilteredEmpty) {
                            "No ${uiState.selectedFilter.label.lowercase()} items"
                        } else {
                            "Your wishlist is empty"
                        },
                        subtitle = if (isFilteredEmpty) {
                            "Switch filters or add a product you want to keep in mind."
                        } else {
                            "Keep track of products to try and empties to repurchase."
                        },
                        ctaLabel = "Save something to try",
                        mascotState = MascotState.WISHLIST_DREAMING,
                        onCtaClick = {
                            editingItem = null
                            activeShareDraft = null
                            showItemSheet = true
                        }
                    )
                }
            } else {
                items(uiState.items, key = { it.id }) { item ->
                    WishlistItemCard(
                        item = item,
                        modifier = Modifier.padding(horizontal = 16.dp),
                        onClick = {
                            editingItem = item
                            activeShareDraft = null
                            showItemSheet = true
                        },
                        onMoveToShelf = { itemToMove = item }
                    )
                }
            }
        }
    }

    if (showItemSheet) {
        WishlistItemSheet(
            editingItem = editingItem,
            initialDraft = activeShareDraft,
            onDismiss = {
                showItemSheet = false
                activeShareDraft = null
            },
            onSave = { id, name, brand, category, listType, price, url, notes, priority ->
                viewModel.saveItem(
                    id = id,
                    name = name,
                    brand = brand,
                    category = category,
                    listType = listType,
                    price = price,
                    url = url,
                    notes = notes,
                    priority = priority
                )
            },
            onDelete = { id -> viewModel.deleteItem(id) }
        )
    }

    val movingItem = itemToMove
    if (movingItem != null) {
        MoveToShelfSheet(
            item = movingItem,
            onDismiss = { itemToMove = null },
            onConfirm = { paoMonths, openedToday ->
                viewModel.moveItemToShelf(
                    item = movingItem,
                    paoMonths = paoMonths,
                    openedToday = openedToday
                )
            }
        )
    }
}

@Composable
private fun WishlistItemCard(
    item: WishlistItemEntity,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onMoveToShelf: () -> Unit
) {
    KuroFlatCard(
        modifier = modifier,
        containerColor = KuroColors.SurfaceContainerLowest,
        borderColor = KuroColors.OutlineVariant,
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
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                KuroPillBadge(
                    text = item.listType.displayName,
                    backgroundColor = if (item.listType == WishlistType.REPURCHASE) {
                        KuroColors.SurfaceContainer
                    } else {
                        KuroColors.SurfaceContainerLow
                    },
                    textColor = if (item.listType == WishlistType.REPURCHASE) {
                        KuroColors.Primary
                    } else {
                        KuroColors.Secondary
                    }
                )
                KuroPillBadge(
                    text = item.category.displayName,
                    backgroundColor = KuroColors.SurfaceContainerHigh,
                    textColor = KuroColors.TextSecondary
                )
                val (prioBg, prioFg) = when (item.priority) {
                    WishlistPriority.HIGH -> KuroColors.PriorityHighBg to KuroColors.PriorityHighText
                    WishlistPriority.MEDIUM -> KuroColors.StatusUnopenedBg to KuroColors.StatusUnopenedText
                    WishlistPriority.LOW -> KuroColors.StatusFinishedBg to KuroColors.StatusFinishedText
                }
                KuroPillBadge(
                    text = item.priority.displayName,
                    backgroundColor = prioBg,
                    textColor = prioFg
                )
            }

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
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = KuroColors.TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!item.brand.isNullOrBlank()) {
                        Text(
                            text = item.brand,
                            style = MaterialTheme.typography.bodyMedium,
                            color = KuroColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (!item.price.isNullOrBlank()) {
                    Text(
                        text = item.price,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = "tnum"
                        ),
                        color = KuroColors.Primary
                    )
                }
            }

            if (!item.notes.isNullOrBlank()) {
                HorizontalDivider(thickness = 1.dp, color = KuroColors.OutlineVariant)
                Text(
                    text = item.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = KuroColors.TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!item.url.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = KuroColors.Secondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = item.url,
                            style = MaterialTheme.typography.labelMedium,
                            color = KuroColors.Secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                KuroSecondaryButton(
                    label = "Move to Shelf",
                    onClick = onMoveToShelf
                )
            }
        }
    }
}
