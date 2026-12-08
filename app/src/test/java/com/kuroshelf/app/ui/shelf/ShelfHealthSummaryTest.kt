package com.kuroshelf.app.ui.shelf

import com.kuroshelf.app.domain.model.ProductStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class ShelfHealthSummaryTest {

    @Test
    fun `counts active expiring and expired statuses ignoring unopened and finished`() {
        val statuses = listOf(
            ProductStatus.ACTIVE,
            ProductStatus.ACTIVE,
            ProductStatus.EXPIRING_SOON,
            ProductStatus.EXPIRED,
            ProductStatus.UNOPENED,
            ProductStatus.FINISHED
        )

        val summary = computeShelfHealthSummary(statuses)

        assertEquals(2, summary.activeCount)
        assertEquals(1, summary.expiringSoonCount)
        assertEquals(1, summary.expiredCount)
        assertEquals(2, summary.expiringOrExpiredCount)
    }

    @Test
    fun `empty list produces zero counts`() {
        val summary = computeShelfHealthSummary(emptyList())

        assertEquals(0, summary.activeCount)
        assertEquals(0, summary.expiringSoonCount)
        assertEquals(0, summary.expiredCount)
        assertEquals(0, summary.expiringOrExpiredCount)
    }
}
