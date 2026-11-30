package com.kuroshelf.app.domain

import com.kuroshelf.app.domain.model.ProductStatus
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object PaoCalculator {
    const val EXPIRING_SOON_THRESHOLD_DAYS: Long = 30L
    const val MIN_PAO_MONTHS: Int = 1
    const val MAX_PAO_MONTHS: Int = 120

    fun expiryDate(openedDate: LocalDate?, paoMonths: Int): LocalDate? {
        if (openedDate == null || paoMonths <= 0) return null
        return openedDate.plusMonths(paoMonths.toLong())
    }

    fun daysRemaining(
        openedDate: LocalDate?,
        paoMonths: Int,
        today: LocalDate
    ): Long? {
        val expiry = expiryDate(openedDate, paoMonths) ?: return null
        return ChronoUnit.DAYS.between(today, expiry)
    }

    fun deriveStatus(
        openedDate: LocalDate?,
        finishedDate: LocalDate?,
        paoMonths: Int,
        today: LocalDate
    ): ProductStatus {
        if (finishedDate != null) return ProductStatus.FINISHED
        if (openedDate == null) return ProductStatus.UNOPENED
        val remaining = daysRemaining(openedDate, paoMonths, today) ?: return ProductStatus.UNOPENED
        return when {
            remaining < 0L -> ProductStatus.EXPIRED
            remaining <= EXPIRING_SOON_THRESHOLD_DAYS -> ProductStatus.EXPIRING_SOON
            else -> ProductStatus.ACTIVE
        }
    }

    fun formatRemainingLabel(status: ProductStatus, daysRemaining: Long?): String {
        return when (status) {
            ProductStatus.UNOPENED -> "Unopened"
            ProductStatus.FINISHED -> "Finished"
            ProductStatus.EXPIRED -> {
                val overdue = -(daysRemaining ?: 0L)
                if (overdue == 1L) "Expired 1d ago" else "Expired ${overdue}d ago"
            }
            ProductStatus.EXPIRING_SOON -> {
                val left = daysRemaining ?: 0L
                if (left == 0L) "Expires today" else "${left}d left"
            }
            ProductStatus.ACTIVE -> "${daysRemaining ?: 0L}d left"
        }
    }

    fun isValidPaoMonths(paoMonths: Int?): Boolean {
        return paoMonths != null && paoMonths in MIN_PAO_MONTHS..MAX_PAO_MONTHS
    }
}
