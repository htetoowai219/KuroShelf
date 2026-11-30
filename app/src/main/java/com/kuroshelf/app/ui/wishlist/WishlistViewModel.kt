package com.kuroshelf.app.ui.wishlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kuroshelf.app.data.local.entity.WishlistItemEntity
import com.kuroshelf.app.data.repository.KuroShelfRepository
import com.kuroshelf.app.domain.model.ProductCategory
import com.kuroshelf.app.domain.model.WishlistPriority
import com.kuroshelf.app.domain.model.WishlistType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class WishlistFilter(val label: String) {
    ALL("All"),
    TO_TRY("To-Try"),
    REPURCHASE("Repurchase")
}

data class WishlistUiState(
    val selectedFilter: WishlistFilter = WishlistFilter.ALL,
    val items: List<WishlistItemEntity> = emptyList(),
    val totalCount: Int = 0
)

class WishlistViewModel(
    private val repository: KuroShelfRepository
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(WishlistFilter.ALL)

    val uiState: StateFlow<WishlistUiState> = combine(
        repository.observeWishlistItems(),
        selectedFilter
    ) { allItems, filter ->
        val sorted = allItems.sortedWith(
            compareBy<WishlistItemEntity> { priorityRank(it.priority) }
                .thenByDescending { it.createdAt }
        )

        val filtered = when (filter) {
            WishlistFilter.ALL -> sorted
            WishlistFilter.TO_TRY -> sorted.filter { it.listType == WishlistType.TO_TRY }
            WishlistFilter.REPURCHASE -> sorted.filter { it.listType == WishlistType.REPURCHASE }
        }

        WishlistUiState(
            selectedFilter = filter,
            items = filtered,
            totalCount = allItems.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WishlistUiState()
    )

    fun selectFilter(filter: WishlistFilter) {
        selectedFilter.value = filter
    }

    fun saveItem(
        id: Long?,
        name: String,
        brand: String?,
        category: ProductCategory,
        listType: WishlistType,
        price: String?,
        url: String?,
        notes: String?,
        priority: WishlistPriority
    ) {
        viewModelScope.launch {
            repository.saveWishlistItem(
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
        }
    }

    fun deleteItem(itemId: Long) {
        viewModelScope.launch {
            repository.deleteWishlistItem(itemId)
        }
    }

    fun moveItemToShelf(
        item: WishlistItemEntity,
        paoMonths: Int,
        openedToday: Boolean
    ) {
        viewModelScope.launch {
            repository.moveWishlistItemToShelf(
                item = item,
                paoMonths = paoMonths,
                openedToday = openedToday
            )
        }
    }

    private fun priorityRank(priority: WishlistPriority): Int = when (priority) {
        WishlistPriority.HIGH -> 0
        WishlistPriority.MEDIUM -> 1
        WishlistPriority.LOW -> 2
    }

    class Factory(private val repository: KuroShelfRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WishlistViewModel(repository) as T
        }
    }
}
