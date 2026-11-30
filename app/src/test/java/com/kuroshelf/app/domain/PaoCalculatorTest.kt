package com.kuroshelf.app.domain

import com.kuroshelf.app.domain.model.ProductStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PaoCalculatorTest {

    @Test
    fun `unopened product derives UNOPENED status and null expiry`() {
        val today = LocalDate.of(2026, 6, 1)
        assertNull(PaoCalculator.expiryDate(openedDate = null, paoMonths = 12))
        assertNull(PaoCalculator.daysRemaining(openedDate = null, paoMonths = 12, today = today))
        assertEquals(
            ProductStatus.UNOPENED,
            PaoCalculator.deriveStatus(
                openedDate = null,
                finishedDate = null,
                paoMonths = 12,
                today = today
            )
        )
    }

    @Test
    fun `finished status takes precedence over expired and unopened`() {
        val today = LocalDate.of(2026, 6, 1)
        val finishedExpired = PaoCalculator.deriveStatus(
            openedDate = LocalDate.of(2024, 1, 1),
            finishedDate = LocalDate.of(2026, 5, 1),
            paoMonths = 6,
            today = today
        )
        val finishedUnopened = PaoCalculator.deriveStatus(
            openedDate = null,
            finishedDate = LocalDate.of(2026, 5, 1),
            paoMonths = 12,
            today = today
        )
        assertEquals(ProductStatus.FINISHED, finishedExpired)
        assertEquals(ProductStatus.FINISHED, finishedUnopened)
    }

    @Test
    fun `boundary at 31 days remaining is ACTIVE`() {
        val opened = LocalDate.of(2026, 1, 1) // expiry = 2026-07-01
        val expiry = PaoCalculator.expiryDate(opened, 6)
        assertEquals(LocalDate.of(2026, 7, 1), expiry)

        val today = LocalDate.of(2026, 7, 1).minusDays(31)
        assertEquals(31L, PaoCalculator.daysRemaining(opened, 6, today))
        assertEquals(
            ProductStatus.ACTIVE,
            PaoCalculator.deriveStatus(opened, null, 6, today)
        )
        assertEquals("31d left", PaoCalculator.formatRemainingLabel(ProductStatus.ACTIVE, 31L))
    }

    @Test
    fun `boundary at 30 days remaining is EXPIRING_SOON`() {
        val opened = LocalDate.of(2026, 1, 1) // expiry = 2026-07-01
        val today = LocalDate.of(2026, 7, 1).minusDays(30)
        assertEquals(30L, PaoCalculator.daysRemaining(opened, 6, today))
        assertEquals(
            ProductStatus.EXPIRING_SOON,
            PaoCalculator.deriveStatus(opened, null, 6, today)
        )
        assertEquals("30d left", PaoCalculator.formatRemainingLabel(ProductStatus.EXPIRING_SOON, 30L))
    }

    @Test
    fun `boundary at 0 days remaining is EXPIRING_SOON and formats Expires today`() {
        val opened = LocalDate.of(2026, 1, 1) // expiry = 2026-07-01
        val today = LocalDate.of(2026, 7, 1)
        assertEquals(0L, PaoCalculator.daysRemaining(opened, 6, today))
        assertEquals(
            ProductStatus.EXPIRING_SOON,
            PaoCalculator.deriveStatus(opened, null, 6, today)
        )
        assertEquals("Expires today", PaoCalculator.formatRemainingLabel(ProductStatus.EXPIRING_SOON, 0L))
    }

    @Test
    fun `boundary at -1 days remaining is EXPIRED`() {
        val opened = LocalDate.of(2026, 1, 1) // expiry = 2026-07-01
        val today = LocalDate.of(2026, 7, 2)
        assertEquals(-1L, PaoCalculator.daysRemaining(opened, 6, today))
        assertEquals(
            ProductStatus.EXPIRED,
            PaoCalculator.deriveStatus(opened, null, 6, today)
        )
        assertEquals("Expired 1d ago", PaoCalculator.formatRemainingLabel(ProductStatus.EXPIRED, -1L))
        assertEquals("Expired 5d ago", PaoCalculator.formatRemainingLabel(ProductStatus.EXPIRED, -5L))
    }

    @Test
    fun `pao months validation rejects zero negative and above 120`() {
        assertFalse(PaoCalculator.isValidPaoMonths(null))
        assertFalse(PaoCalculator.isValidPaoMonths(0))
        assertFalse(PaoCalculator.isValidPaoMonths(-3))
        assertFalse(PaoCalculator.isValidPaoMonths(121))
        assertTrue(PaoCalculator.isValidPaoMonths(1))
        assertTrue(PaoCalculator.isValidPaoMonths(12))
        assertTrue(PaoCalculator.isValidPaoMonths(120))
    }
}
