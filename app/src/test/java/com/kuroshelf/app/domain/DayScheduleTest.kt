package com.kuroshelf.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek

class DayScheduleTest {

    @Test
    fun everyDayMask_matchesAllSevenDays() {
        DayOfWeek.entries.forEach { day ->
            assertTrue(DaySchedule.isScheduledOn(DaySchedule.EVERY_DAY_MASK, day))
        }
        assertTrue(DaySchedule.isEveryDay(DaySchedule.EVERY_DAY_MASK))
        assertEquals("Daily", DaySchedule.formatShort(DaySchedule.EVERY_DAY_MASK))
    }

    @Test
    fun mwfAndTueThuPresets_matchExpectedDaysAndFormat() {
        assertTrue(DaySchedule.isScheduledOn(DaySchedule.MWF_MASK, DayOfWeek.MONDAY))
        assertFalse(DaySchedule.isScheduledOn(DaySchedule.MWF_MASK, DayOfWeek.TUESDAY))
        assertTrue(DaySchedule.isScheduledOn(DaySchedule.MWF_MASK, DayOfWeek.WEDNESDAY))
        assertFalse(DaySchedule.isScheduledOn(DaySchedule.MWF_MASK, DayOfWeek.THURSDAY))
        assertTrue(DaySchedule.isScheduledOn(DaySchedule.MWF_MASK, DayOfWeek.FRIDAY))
        assertFalse(DaySchedule.isScheduledOn(DaySchedule.MWF_MASK, DayOfWeek.SATURDAY))
        assertFalse(DaySchedule.isScheduledOn(DaySchedule.MWF_MASK, DayOfWeek.SUNDAY))
        assertEquals("Mon · Wed · Fri", DaySchedule.formatShort(DaySchedule.MWF_MASK))

        assertTrue(DaySchedule.isScheduledOn(DaySchedule.TUE_THU_MASK, DayOfWeek.TUESDAY))
        assertTrue(DaySchedule.isScheduledOn(DaySchedule.TUE_THU_MASK, DayOfWeek.THURSDAY))
        assertFalse(DaySchedule.isScheduledOn(DaySchedule.TUE_THU_MASK, DayOfWeek.MONDAY))
        assertEquals("Tue · Thu", DaySchedule.formatShort(DaySchedule.TUE_THU_MASK))
    }

    @Test
    fun toggleDay_preventsDeselectingLastRemainingDay() {
        val mondayOnly = DaySchedule.bitFor(DayOfWeek.MONDAY)
        assertEquals(mondayOnly, DaySchedule.toggleDay(mondayOnly, DayOfWeek.MONDAY))

        val monAndWed = DaySchedule.toggleDay(mondayOnly, DayOfWeek.WEDNESDAY)
        assertTrue(DaySchedule.isScheduledOn(monAndWed, DayOfWeek.MONDAY))
        assertTrue(DaySchedule.isScheduledOn(monAndWed, DayOfWeek.WEDNESDAY))

        val backToMonday = DaySchedule.toggleDay(monAndWed, DayOfWeek.WEDNESDAY)
        assertEquals(mondayOnly, backToMonday)
    }

    @Test
    fun normalize_coercesZeroOrOutOfRangeBits() {
        assertEquals(DaySchedule.EVERY_DAY_MASK, DaySchedule.normalize(0))
        assertEquals(
            DaySchedule.bitFor(DayOfWeek.MONDAY),
            DaySchedule.normalize(DaySchedule.bitFor(DayOfWeek.MONDAY) or (1 shl 10))
        )
    }
}
