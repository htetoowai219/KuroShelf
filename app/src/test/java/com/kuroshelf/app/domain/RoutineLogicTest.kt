package com.kuroshelf.app.domain

import com.kuroshelf.app.domain.model.MascotState
import com.kuroshelf.app.domain.model.RoutinePeriod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RoutineLogicTest {

    @Test
    fun `step checked yesterday resets to unchecked today`() {
        val yesterday = LocalDate.of(2026, 6, 1)
        val today = LocalDate.of(2026, 6, 2)

        assertTrue(RoutineLogic.isCheckedToday(yesterday, yesterday))
        assertFalse(RoutineLogic.isCheckedToday(yesterday, today))
        assertFalse(RoutineLogic.isCheckedToday(null, today))
    }

    @Test
    fun `toggle writes today when unchecked and null when already checked today`() {
        val today = LocalDate.of(2026, 6, 2)
        val yesterday = LocalDate.of(2026, 6, 1)

        assertEquals(today, RoutineLogic.nextCheckedDateOnToggle(null, today))
        assertEquals(today, RoutineLogic.nextCheckedDateOnToggle(yesterday, today))
        assertNull(RoutineLogic.nextCheckedDateOnToggle(today, today))
    }

    @Test
    fun `empty period is never complete`() {
        assertFalse(RoutineLogic.isPeriodComplete(emptyList()))
        assertFalse(RoutineLogic.isPeriodComplete(listOf(true, false)))
        assertTrue(RoutineLogic.isPeriodComplete(listOf(true, true)))
    }

    @Test
    fun `home mascot precedence favors completion over expiry alert over idle`() {
        assertEquals(
            MascotState.AM_COMPLETE,
            RoutineLogic.deriveHomeMascotState(
                selectedPeriod = RoutinePeriod.AM,
                isSelectedPeriodComplete = true,
                hasExpiringOrExpiredShelfItems = true
            )
        )
        assertEquals(
            MascotState.PM_SHEET_MASK,
            RoutineLogic.deriveHomeMascotState(
                selectedPeriod = RoutinePeriod.PM,
                isSelectedPeriodComplete = true,
                hasExpiringOrExpiredShelfItems = true
            )
        )
        assertEquals(
            MascotState.EXPIRY_ALERT,
            RoutineLogic.deriveHomeMascotState(
                selectedPeriod = RoutinePeriod.AM,
                isSelectedPeriodComplete = false,
                hasExpiringOrExpiredShelfItems = true
            )
        )
        assertEquals(
            MascotState.IDLE_LOUNGE,
            RoutineLogic.deriveHomeMascotState(
                selectedPeriod = RoutinePeriod.PM,
                isSelectedPeriodComplete = false,
                hasExpiringOrExpiredShelfItems = false
            )
        )
    }
}
