package com.kuroshelf.app.domain

import com.kuroshelf.app.domain.model.MascotState
import com.kuroshelf.app.domain.model.RoutinePeriod
import java.time.LocalDate

object RoutineLogic {

    fun isCheckedToday(lastCheckedDate: LocalDate?, today: LocalDate): Boolean {
        return lastCheckedDate != null && lastCheckedDate == today
    }

    fun nextCheckedDateOnToggle(currentLastCheckedDate: LocalDate?, today: LocalDate): LocalDate? {
        return if (isCheckedToday(currentLastCheckedDate, today)) null else today
    }

    fun isPeriodComplete(checkedStates: List<Boolean>): Boolean {
        return checkedStates.isNotEmpty() && checkedStates.all { it }
    }

    fun deriveHomeMascotState(
        selectedPeriod: RoutinePeriod,
        isSelectedPeriodComplete: Boolean,
        hasExpiringOrExpiredShelfItems: Boolean
    ): MascotState {
        if (isSelectedPeriodComplete) {
            return when (selectedPeriod) {
                RoutinePeriod.AM -> MascotState.AM_COMPLETE
                RoutinePeriod.PM -> MascotState.PM_SHEET_MASK
            }
        }
        if (hasExpiringOrExpiredShelfItems) {
            return MascotState.EXPIRY_ALERT
        }
        return MascotState.IDLE_LOUNGE
    }
}
