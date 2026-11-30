package com.kuroshelf.app.domain

import com.kuroshelf.app.domain.model.RoutinePeriod
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Locale

object ReminderTimeCalculator {

    const val PM_CUTOFF_HOUR = 15
    private val MIN_DELAY: Duration = Duration.ofMinutes(1)

    fun defaultWidgetPeriod(now: LocalTime): RoutinePeriod {
        return if (now.hour < PM_CUTOFF_HOUR) RoutinePeriod.AM else RoutinePeriod.PM
    }

    fun delayUntilNext(
        hour: Int,
        minute: Int,
        now: LocalDateTime
    ): Duration {
        require(hour in 0..23) { "Hour must be in 0..23" }
        require(minute in 0..59) { "Minute must be in 0..59" }

        val todayTarget = now.toLocalDate().atTime(hour, minute)
        val nextTarget = if (todayTarget.isAfter(now)) {
            todayTarget
        } else {
            todayTarget.plusDays(1)
        }

        val rawDelay = Duration.between(now, nextTarget)
        return if (rawDelay < MIN_DELAY) {
            Duration.between(now, nextTarget.plusDays(1))
        } else {
            rawDelay
        }
    }

    fun formatTime12Hour(hour: Int, minute: Int): String {
        val period = if (hour < 12) "AM" else "PM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return String.format(Locale.US, "%d:%02d %s", displayHour, minute, period)
    }
}
