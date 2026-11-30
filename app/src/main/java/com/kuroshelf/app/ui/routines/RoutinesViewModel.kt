package com.kuroshelf.app.ui.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kuroshelf.app.data.local.entity.RoutineStepEntity
import com.kuroshelf.app.data.local.entity.ShelfProductEntity
import com.kuroshelf.app.data.repository.KuroShelfRepository
import com.kuroshelf.app.domain.DaySchedule
import com.kuroshelf.app.domain.PaoCalculator
import com.kuroshelf.app.domain.RoutineLogic
import com.kuroshelf.app.domain.model.MascotState
import com.kuroshelf.app.domain.model.ProductStatus
import com.kuroshelf.app.domain.model.RoutinePeriod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class RoutineStepUiItem(
    val entity: RoutineStepEntity,
    val isCheckedToday: Boolean,
    val isScheduledToday: Boolean,
    val scheduleLabel: String?,
    val linkedProductName: String?,
    val linkedProductBrand: String?,
    val linkedProductStatus: ProductStatus?
)

data class RoutinesUiState(
    val selectedPeriod: RoutinePeriod = RoutinePeriod.AM,
    val showAllDays: Boolean = false,
    val steps: List<RoutineStepUiItem> = emptyList(),
    val allPeriodStepsCount: Int = 0,
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val mascotState: MascotState = MascotState.IDLE_LOUNGE,
    val expiringOrExpiredCount: Int = 0,
    val linkableProducts: List<ShelfProductEntity> = emptyList()
)

class RoutinesViewModel(
    private val repository: KuroShelfRepository
) : ViewModel() {

    private val selectedPeriod = MutableStateFlow(RoutinePeriod.AM)
    private val showAllDays = MutableStateFlow(false)
    private val todayFlow = MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<RoutinesUiState> = combine(
        selectedPeriod,
        showAllDays,
        repository.observeRoutineSteps(),
        repository.observeShelfProducts(),
        todayFlow
    ) { period, includeOffDays, allSteps, allProducts, today ->
        val productById = allProducts.associateBy { it.id }

        val productStatuses = allProducts.associate { product ->
            product.id to PaoCalculator.deriveStatus(
                openedDate = product.openedDate,
                finishedDate = product.finishedDate,
                paoMonths = product.paoMonths,
                today = today
            )
        }

        val alertCount = productStatuses.values.count {
            it == ProductStatus.EXPIRING_SOON || it == ProductStatus.EXPIRED
        }

        val allPeriodItems = allSteps
            .filter { it.period == period }
            .sortedWith(compareBy<RoutineStepEntity> { it.sortOrder }.thenBy { it.id })
            .map { step ->
                val linked = step.linkedProductId?.let { productById[it] }
                val linkedStatus = linked?.let { productStatuses[it.id] }
                val scheduledToday = DaySchedule.isScheduledOn(step.activeDaysMask, today.dayOfWeek)
                val scheduleLabel = if (DaySchedule.isEveryDay(step.activeDaysMask)) {
                    null
                } else {
                    DaySchedule.formatShort(step.activeDaysMask)
                }
                RoutineStepUiItem(
                    entity = step,
                    isCheckedToday = RoutineLogic.isCheckedToday(step.lastCheckedDate, today),
                    isScheduledToday = scheduledToday,
                    scheduleLabel = scheduleLabel,
                    linkedProductName = linked?.name,
                    linkedProductBrand = linked?.brand,
                    linkedProductStatus = linkedStatus
                )
            }

        val todayItems = allPeriodItems.filter { it.isScheduledToday }
        val visibleItems = if (includeOffDays) allPeriodItems else todayItems

        val completed = todayItems.count { it.isCheckedToday }
        val isComplete = RoutineLogic.isPeriodComplete(todayItems.map { it.isCheckedToday })
        val mascot = RoutineLogic.deriveHomeMascotState(
            selectedPeriod = period,
            isSelectedPeriodComplete = isComplete,
            hasExpiringOrExpiredShelfItems = alertCount > 0
        )

        val linkable = allProducts.filter { product ->
            productStatuses[product.id] != ProductStatus.FINISHED
        }

        RoutinesUiState(
            selectedPeriod = period,
            showAllDays = includeOffDays,
            steps = visibleItems,
            allPeriodStepsCount = allPeriodItems.size,
            completedCount = completed,
            totalCount = todayItems.size,
            mascotState = mascot,
            expiringOrExpiredCount = alertCount,
            linkableProducts = linkable
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RoutinesUiState()
    )

    fun refreshToday() {
        val now = LocalDate.now()
        if (todayFlow.value != now) {
            todayFlow.value = now
        }
    }

    fun selectPeriod(period: RoutinePeriod) {
        selectedPeriod.value = period
    }

    fun setShowAllDays(showAll: Boolean) {
        showAllDays.value = showAll
    }

    fun toggleStep(stepId: Long) {
        viewModelScope.launch {
            val today = LocalDate.now()
            todayFlow.value = today
            repository.toggleRoutineStep(stepId, today)
        }
    }

    fun saveStep(
        id: Long?,
        period: RoutinePeriod,
        title: String,
        linkedProductId: Long?,
        activeDaysMask: Int
    ) {
        viewModelScope.launch {
            repository.saveRoutineStep(
                id = id,
                period = period,
                title = title,
                linkedProductId = linkedProductId,
                activeDaysMask = activeDaysMask
            )
        }
    }

    fun reorderStep(stepId: Long, moveUp: Boolean) {
        viewModelScope.launch {
            val dayFilter = if (showAllDays.value) null else todayFlow.value.dayOfWeek
            repository.reorderRoutineStep(stepId, moveUp, onlyScheduledOn = dayFilter)
        }
    }

    fun deleteStep(stepId: Long) {
        viewModelScope.launch {
            repository.deleteRoutineStep(stepId)
        }
    }

    class Factory(private val repository: KuroShelfRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RoutinesViewModel(repository) as T
        }
    }
}
