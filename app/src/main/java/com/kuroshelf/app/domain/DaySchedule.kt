package com.kuroshelf.app.domain

import java.time.DayOfWeek

object DaySchedule {
    const val EVERY_DAY_MASK: Int = 0b1111111 // 127 (Mon..Sun)
    const val MWF_MASK: Int = (1 shl 0) or (1 shl 2) or (1 shl 4) // Mon, Wed, Fri (21)
    const val TUE_THU_MASK: Int = (1 shl 1) or (1 shl 3) // Tue, Thu (10)

    val orderedDays: List<DayOfWeek> = listOf(
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY,
        DayOfWeek.SATURDAY,
        DayOfWeek.SUNDAY
    )

    fun bitFor(day: DayOfWeek): Int = 1 shl (day.value - 1)

    fun normalize(mask: Int): Int {
        val masked = mask and EVERY_DAY_MASK
        return if (masked == 0) EVERY_DAY_MASK else masked
    }

    fun isEveryDay(mask: Int): Boolean = normalize(mask) == EVERY_DAY_MASK

    fun isScheduledOn(mask: Int, day: DayOfWeek): Boolean {
        val normalized = normalize(mask)
        return (normalized and bitFor(day)) != 0
    }

    /**
     * Toggles [day] in [mask]. Enforces the invariant that at least one day stays selected:
     * attempting to deselect the last remaining day returns the normalized mask unchanged.
     */
    fun toggleDay(mask: Int, day: DayOfWeek): Int {
        val normalized = normalize(mask)
        val bit = bitFor(day)
        val next = normalized xor bit
        return if (next == 0) normalized else next
    }

    fun selectedDays(mask: Int): List<DayOfWeek> {
        val normalized = normalize(mask)
        return orderedDays.filter { (normalized and bitFor(it)) != 0 }
    }

    fun singleLetter(day: DayOfWeek): String = when (day) {
        DayOfWeek.MONDAY -> "M"
        DayOfWeek.TUESDAY -> "T"
        DayOfWeek.WEDNESDAY -> "W"
        DayOfWeek.THURSDAY -> "T"
        DayOfWeek.FRIDAY -> "F"
        DayOfWeek.SATURDAY -> "S"
        DayOfWeek.SUNDAY -> "S"
    }

    fun shortLabel(day: DayOfWeek): String = when (day) {
        DayOfWeek.MONDAY -> "Mon"
        DayOfWeek.TUESDAY -> "Tue"
        DayOfWeek.WEDNESDAY -> "Wed"
        DayOfWeek.THURSDAY -> "Thu"
        DayOfWeek.FRIDAY -> "Fri"
        DayOfWeek.SATURDAY -> "Sat"
        DayOfWeek.SUNDAY -> "Sun"
    }

    fun formatShort(mask: Int): String {
        val normalized = normalize(mask)
        if (normalized == EVERY_DAY_MASK) return "Daily"
        return selectedDays(normalized).joinToString(" · ") { shortLabel(it) }
    }
}
