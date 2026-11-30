package com.kuroshelf.app.domain

import com.kuroshelf.app.data.local.entity.RoutineStepEntity
import com.kuroshelf.app.data.local.entity.ShelfProductEntity
import com.kuroshelf.app.data.local.entity.WishlistItemEntity
import com.kuroshelf.app.domain.model.ProductCategory
import com.kuroshelf.app.domain.model.RoutinePeriod
import com.kuroshelf.app.domain.model.WishlistPriority
import com.kuroshelf.app.domain.model.WishlistType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BackupSerializerTest {

    @Test
    fun roundTrip_preservesAllEntitiesReviewFieldsSchedulesAndLinks() {
        val original = KuroBackupSnapshot(
            schemaVersion = BackupSerializer.SCHEMA_VERSION,
            exportedAt = "2026-11-30T21:00:00Z",
            shelfProducts = listOf(
                ShelfProductEntity(
                    id = 10L,
                    name = "Retinal Serum",
                    brand = "Kuro Lab",
                    category = ProductCategory.TREATMENT,
                    paoMonths = 6,
                    openedDate = LocalDate.of(2026, 10, 1),
                    finishedDate = LocalDate.of(2026, 11, 20),
                    rating = 5,
                    reviewNote = "Smooth texture, zero irritation.",
                    createdAt = 1732980000000L
                ),
                ShelfProductEntity(
                    id = 11L,
                    name = "Gentle Cleanser",
                    brand = null,
                    category = ProductCategory.CLEANSER,
                    paoMonths = 12,
                    openedDate = null,
                    finishedDate = null,
                    rating = null,
                    reviewNote = null,
                    createdAt = 1732980005000L
                )
            ),
            routineSteps = listOf(
                RoutineStepEntity(
                    id = 1L,
                    period = RoutinePeriod.PM,
                    title = "Retinal night",
                    sortOrder = 0,
                    linkedProductId = 10L,
                    needsRelink = false,
                    lastCheckedDate = LocalDate.of(2026, 11, 30),
                    activeDaysMask = DaySchedule.TUE_THU_MASK
                ),
                RoutineStepEntity(
                    id = 2L,
                    period = RoutinePeriod.AM,
                    title = "Cleanse",
                    sortOrder = 0,
                    linkedProductId = null,
                    needsRelink = true,
                    lastCheckedDate = null,
                    activeDaysMask = DaySchedule.EVERY_DAY_MASK
                )
            ),
            wishlistItems = listOf(
                WishlistItemEntity(
                    id = 3L,
                    name = "Barrier Cream",
                    brand = "Aestura",
                    category = ProductCategory.MOISTURIZER,
                    listType = WishlistType.REPURCHASE,
                    price = "$28",
                    url = "https://example.com/cream",
                    notes = "Winter staple",
                    priority = WishlistPriority.HIGH,
                    createdAt = 1732980010000L
                )
            )
        )

        val encoded = BackupSerializer.encode(original)
        val decoded = BackupSerializer.decode(encoded)
        assertTrue(decoded is BackupParseResult.Success)
        val parsed = (decoded as BackupParseResult.Success).snapshot

        assertEquals(original.schemaVersion, parsed.schemaVersion)
        assertEquals(original.exportedAt, parsed.exportedAt)
        assertEquals(original.shelfProducts, parsed.shelfProducts)
        assertEquals(original.routineSteps, parsed.routineSteps)
        assertEquals(original.wishlistItems, parsed.wishlistItems)
    }

    @Test
    fun sanitizeRoutineLinks_unlinksMissingProductIds() {
        val snapshot = KuroBackupSnapshot(
            exportedAt = "2026-11-30T21:00:00Z",
            shelfProducts = listOf(
                ShelfProductEntity(id = 5L, name = "Toner", paoMonths = 12)
            ),
            routineSteps = listOf(
                RoutineStepEntity(id = 1L, period = RoutinePeriod.AM, title = "Valid", sortOrder = 0, linkedProductId = 5L),
                RoutineStepEntity(id = 2L, period = RoutinePeriod.PM, title = "Dangling", sortOrder = 0, linkedProductId = 999L)
            ),
            wishlistItems = emptyList()
        )

        val sanitized = BackupSerializer.sanitizeRoutineLinks(snapshot)
        assertEquals(5L, sanitized.routineSteps[0].linkedProductId)
        assertNull(sanitized.routineSteps[1].linkedProductId)
        assertTrue(sanitized.routineSteps[1].needsRelink)
    }

    @Test
    fun decode_rejectsMalformedJsonAndUnsupportedVersions() {
        assertTrue(BackupSerializer.decode("") is BackupParseResult.Error)
        assertTrue(BackupSerializer.decode("{not-json") is BackupParseResult.Error)
        assertTrue(
            BackupSerializer.decode("""{"schemaVersion":99,"shelfProducts":[],"routineSteps":[],"wishlistItems":[]}""")
                is BackupParseResult.Error
        )
        assertTrue(
            BackupSerializer.decode("""{"schemaVersion":2,"shelfProducts":[]}""")
                is BackupParseResult.Error
        )
        assertTrue(
            BackupSerializer.decode(
                """{"schemaVersion":2,"shelfProducts":[{"id":1,"name":"Test","paoMonths":12,"rating":8}],"routineSteps":[],"wishlistItems":[]}"""
            ) is BackupParseResult.Error
        )
        assertTrue(
            BackupSerializer.decode(
                """{"schemaVersion":2,"shelfProducts":[{"id":1,"name":"Test","paoMonths":999}],"routineSteps":[],"wishlistItems":[]}"""
            ) is BackupParseResult.Error
        )
        assertTrue(
            BackupSerializer.decode(
                """{"schemaVersion":2,"shelfProducts":[{"id":1,"name":"A","paoMonths":12},{"id":1,"name":"B","paoMonths":12}],"routineSteps":[],"wishlistItems":[]}"""
            ) is BackupParseResult.Error
        )
    }
}
