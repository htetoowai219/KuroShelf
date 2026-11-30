package com.kuroshelf.app.domain

import com.kuroshelf.app.domain.model.RoutinePeriod
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime

class ReminderTimeCalculatorTest {

    @Test
    fun defaultWidgetPeriod_returnsAmBefore1500AndPmFrom1500Onward() {
        assertEquals(RoutinePeriod.AM, ReminderTimeCalculator.defaultWidgetPeriod(LocalTime.of(0, 0)))
        assertEquals(RoutinePeriod.AM, ReminderTimeCalculator.defaultWidgetPeriod(LocalTime.of(14, 59)))
        assertEquals(RoutinePeriod.PM, ReminderTimeCalculator.defaultWidgetPeriod(LocalTime.of(15, 0)))
        assertEquals(RoutinePeriod.PM, ReminderTimeCalculator.defaultWidgetPeriod(LocalTime.of(23, 59)))
    }

    @Test
    fun delayUntilNext_schedulesLaterTodayWhenTargetIsInFuture() {
        val now = LocalDateTime.of(2026, 11, 30, 7, 15)
        val delay = ReminderTimeCalculator.delayUntilNext(hour = 8, minute = 0, now = now)
        assertEquals(Duration.ofMinutes(45), delay)
    }

    @Test
    fun delayUntilNext_rollsOverToTomorrowWhenTargetHasPassed() {
        val now = LocalDateTime.of(2026, 11, 30, 21, 30)
        val delay = ReminderTimeCalculator.delayUntilNext(hour = 21, minute = 0, now = now)
        assertEquals(Duration.ofHours(23).plusMinutes(30), delay)
    }

    @Test
    fun delayUntilNext_rollsOverWhenTargetIsExactCurrentTimeOrUnderOneMinuteAway() {
        val exact = LocalDateTime.of(2026, 11, 30, 8, 0, 0)
        assertEquals(
            Duration.ofHours(24),
            ReminderTimeCalculator.delayUntilNext(hour = 8, minute = 0, now = exact)
        )

        val underOneMinute = LocalDateTime.of(2026, 11, 30, 7, 59, 30)
        assertEquals(
            Duration.ofHours(24).plusSeconds(30),
            ReminderTimeCalculator.delayUntilNext(hour = 8, minute = 0, now = underOneMinute)
        )
    }

    @Test
    fun formatTime12Hour_formatsMorningNoonEveningAndMidnight() {
        assertEquals("12:00 AM", ReminderTimeCalculator.formatTime12Hour(0, 0))
        assertEquals("8:00 AM", ReminderTimeCalculator.formatTime12Hour(8, 0))
        assertEquals("12:30 PM", ReminderTimeCalculator.formatTime12Hour(12, 30))
        assertEquals("9:05 PM", ReminderTimeCalculator.formatTime12Hour(21, 5))
    }
}
