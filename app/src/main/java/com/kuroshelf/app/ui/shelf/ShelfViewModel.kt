package com.kuroshelf.app.ui.shelf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kuroshelf.app.data.local.entity.ShelfProductEntity
import com.kuroshelf.app.data.repository.KuroShelfRepository
import com.kuroshelf.app.domain.PaoCalculator
import com.kuroshelf.app.domain.model.ProductCategory
import com.kuroshelf.app.domain.model.ProductStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class ShelfFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    EXPIRING_SOON("Expiring Soon"),
    EXPIRED("Expired"),
    UNOPENED("Unopened"),
    FINISHED("Finished")
}

data class ShelfProductUiItem(
    val entity: ShelfProductEntity,
    val status: ProductStatus,
    val expiryDate: LocalDate?,
    val daysRemaining: Long?,
    val remainingLabel: String
)

data class ShelfHealthSummary(
    val activeCount: Int,
    val expiringSoonCount: Int,
    val expiredCount: Int,
    val expiringOrExpiredCount: Int
)

internal fun computeShelfHealthSummary(statuses: List<ProductStatus>): ShelfHealthSummary {
    val active = statuses.count { it == ProductStatus.ACTIVE }
    val expiring = statuses.count { it == ProductStatus.EXPIRING_SOON }
    val expired = statuses.count { it == ProductStatus.EXPIRED }
    return ShelfHealthSummary(
        activeCount = active,
        expiringSoonCount = expiring,
        expiredCount = expired,
        expiringOrExpiredCount = expiring + expired
    )
}

data class ShelfUiState(
    val selectedFilter: ShelfFilter = ShelfFilter.ALL,
    val items: List<ShelfProductUiItem> = emptyList(),
    val totalCount: Int = 0,
    val activeCount: Int = 0,
    val expiringSoonCount: Int = 0,
    val expiredCount: Int = 0,
    val expiringOrExpiredCount: Int = 0
)

class ShelfViewModel(
    private val repository: KuroShelfRepository
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(ShelfFilter.ALL)
    private val todayFlow = MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<ShelfUiState> = combine(
        repository.observeShelfProducts(),
        selectedFilter,
        todayFlow
    ) { products, filter, today ->
        val mapped = products.map { entity ->
            val status = PaoCalculator.deriveStatus(
                openedDate = entity.openedDate,
                finishedDate = entity.finishedDate,
                paoMonths = entity.paoMonths,
                today = today
            )
            val expiry = PaoCalculator.expiryDate(entity.openedDate, entity.paoMonths)
            val days = PaoCalculator.daysRemaining(entity.openedDate, entity.paoMonths, today)
            val label = PaoCalculator.formatRemainingLabel(status, days)
            ShelfProductUiItem(
                entity = entity,
                status = status,
                expiryDate = expiry,
                daysRemaining = days,
                remainingLabel = label
            )
        }.sortedWith(
            compareBy<ShelfProductUiItem> { statusSortRank(it.status) }
                .thenBy { it.daysRemaining ?: Long.MAX_VALUE }
                .thenByDescending { it.entity.createdAt }
        )

        val filtered = when (filter) {
            ShelfFilter.ALL -> mapped
            ShelfFilter.ACTIVE -> mapped.filter { it.status == ProductStatus.ACTIVE }
            ShelfFilter.EXPIRING_SOON -> mapped.filter { it.status == ProductStatus.EXPIRING_SOON }
            ShelfFilter.EXPIRED -> mapped.filter { it.status == ProductStatus.EXPIRED }
            ShelfFilter.UNOPENED -> mapped.filter { it.status == ProductStatus.UNOPENED }
            ShelfFilter.FINISHED -> mapped.filter { it.status == ProductStatus.FINISHED }
        }

        val health = computeShelfHealthSummary(mapped.map { it.status })

        ShelfUiState(
            selectedFilter = filter,
            items = filtered,
            totalCount = mapped.size,
            activeCount = health.activeCount,
            expiringSoonCount = health.expiringSoonCount,
            expiredCount = health.expiredCount,
            expiringOrExpiredCount = health.expiringOrExpiredCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ShelfUiState()
    )

    fun refreshToday() {
        val now = LocalDate.now()
        if (todayFlow.value != now) {
            todayFlow.value = now
        }
    }

    fun selectFilter(filter: ShelfFilter) {
        selectedFilter.value = filter
    }

    fun saveProduct(
        id: Long?,
        name: String,
        brand: String?,
        category: ProductCategory,
        paoMonths: Int,
        openedDate: LocalDate?,
        finishedDate: LocalDate?
    ) {
        viewModelScope.launch {
            repository.saveShelfProduct(
                id = id,
                name = name,
                brand = brand,
                category = category,
                paoMonths = paoMonths,
                openedDate = openedDate,
                finishedDate = finishedDate
            )
        }
    }

    fun markOpenedToday(productId: Long) {
        viewModelScope.launch {
            val today = LocalDate.now()
            todayFlow.value = today
            repository.markProductOpenedToday(productId, today)
        }
    }

    fun finishProductWithReview(
        product: ShelfProductEntity,
        rating: Int?,
        reviewNote: String?,
        addToRepurchase: Boolean
    ) {
        viewModelScope.launch {
            val today = LocalDate.now()
            todayFlow.value = today
            repository.finishProductWithReview(
                product = product,
                rating = rating,
                reviewNote = reviewNote,
                addToRepurchase = addToRepurchase,
                today = today
            )
        }
    }

    fun updateProductReview(
        productId: Long,
        rating: Int?,
        reviewNote: String?
    ) {
        viewModelScope.launch {
            repository.updateProductReview(
                productId = productId,
                rating = rating,
                reviewNote = reviewNote
            )
        }
    }

    fun deleteProduct(productId: Long) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
        }
    }

    private fun statusSortRank(status: ProductStatus): Int = when (status) {
        ProductStatus.EXPIRED -> 0
        ProductStatus.EXPIRING_SOON -> 1
        ProductStatus.ACTIVE -> 2
        ProductStatus.UNOPENED -> 3
        ProductStatus.FINISHED -> 4
    }

    class Factory(private val repository: KuroShelfRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ShelfViewModel(repository) as T
        }
    }
}
