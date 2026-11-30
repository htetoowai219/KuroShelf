package com.kuroshelf.app.data.repository

import androidx.room.withTransaction
import com.kuroshelf.app.data.local.KuroShelfDatabase
import com.kuroshelf.app.data.local.entity.RoutineStepEntity
import com.kuroshelf.app.data.local.entity.ShelfProductEntity
import com.kuroshelf.app.data.local.entity.WishlistItemEntity
import com.kuroshelf.app.domain.BackupSerializer
import com.kuroshelf.app.domain.DaySchedule
import com.kuroshelf.app.domain.KuroBackupSnapshot
import com.kuroshelf.app.domain.PaoCalculator
import com.kuroshelf.app.domain.RoutineLogic
import com.kuroshelf.app.domain.model.ProductCategory
import com.kuroshelf.app.domain.model.RoutinePeriod
import com.kuroshelf.app.domain.model.WishlistPriority
import com.kuroshelf.app.domain.model.WishlistType
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek
import java.time.LocalDate

class KuroShelfRepository(
    private val database: KuroShelfDatabase,
    private val onRoutinesChanged: suspend () -> Unit = {}
) {
    private val shelfDao = database.shelfProductDao()
    private val routineDao = database.routineStepDao()
    private val wishlistDao = database.wishlistItemDao()

    private suspend fun notifyRoutinesChanged() {
        runCatching { onRoutinesChanged() }
    }

    fun observeShelfProducts(): Flow<List<ShelfProductEntity>> = shelfDao.observeAll()

    suspend fun getShelfProductsSnapshot(): List<ShelfProductEntity> = shelfDao.getAll()

    fun observeRoutineSteps(): Flow<List<RoutineStepEntity>> = routineDao.observeAll()

    fun observeRoutineSteps(period: RoutinePeriod): Flow<List<RoutineStepEntity>> =
        routineDao.observeByPeriod(period)

    suspend fun getRoutineStepsSnapshot(period: RoutinePeriod): List<RoutineStepEntity> =
        routineDao.getByPeriod(period)

    fun observeWishlistItems(): Flow<List<WishlistItemEntity>> = wishlistDao.observeAll()

    suspend fun saveShelfProduct(
        id: Long?,
        name: String,
        brand: String?,
        category: ProductCategory,
        paoMonths: Int,
        openedDate: LocalDate?,
        finishedDate: LocalDate?
    ): Long {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "Product name cannot be blank" }
        require(PaoCalculator.isValidPaoMonths(paoMonths)) { "PAO months must be between 1 and 120" }
        val cleanBrand = brand?.trim()?.takeIf { it.isNotEmpty() }

        return if (id == null || id == 0L) {
            shelfDao.insert(
                ShelfProductEntity(
                    name = cleanName,
                    brand = cleanBrand,
                    category = category,
                    paoMonths = paoMonths,
                    openedDate = openedDate,
                    finishedDate = finishedDate
                )
            )
        } else {
            val existing = shelfDao.getById(id)
            val updated = ShelfProductEntity(
                id = id,
                name = cleanName,
                brand = cleanBrand,
                category = category,
                paoMonths = paoMonths,
                openedDate = openedDate,
                finishedDate = finishedDate,
                rating = existing?.rating,
                reviewNote = existing?.reviewNote,
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
            shelfDao.update(updated)
            notifyRoutinesChanged()
            id
        }
    }

    suspend fun markProductOpenedToday(productId: Long, today: LocalDate = LocalDate.now()) {
        shelfDao.markOpened(productId, today)
    }

    suspend fun finishProductWithReview(
        product: ShelfProductEntity,
        rating: Int?,
        reviewNote: String?,
        addToRepurchase: Boolean,
        today: LocalDate = LocalDate.now()
    ) {
        val cleanRating = rating?.takeIf { it in 1..5 }
        val cleanReview = reviewNote
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?.take(BackupSerializer.MAX_REVIEW_NOTE_LENGTH)

        database.withTransaction {
            shelfDao.markFinishedWithReview(
                id = product.id,
                finishedDate = today,
                rating = cleanRating,
                reviewNote = cleanReview
            )
            routineDao.unlinkProduct(product.id)
            if (addToRepurchase) {
                wishlistDao.insert(
                    WishlistItemEntity(
                        name = product.name.trim(),
                        brand = product.brand?.trim()?.takeIf { it.isNotEmpty() },
                        category = product.category,
                        listType = WishlistType.REPURCHASE,
                        priority = WishlistPriority.MEDIUM
                    )
                )
            }
        }
        notifyRoutinesChanged()
    }

    suspend fun updateProductReview(
        productId: Long,
        rating: Int?,
        reviewNote: String?
    ) {
        val cleanRating = rating?.takeIf { it in 1..5 }
        val cleanReview = reviewNote
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?.take(BackupSerializer.MAX_REVIEW_NOTE_LENGTH)
        shelfDao.updateReview(productId, cleanRating, cleanReview)
    }

    suspend fun deleteProduct(productId: Long) {
        database.withTransaction {
            routineDao.unlinkProduct(productId)
            shelfDao.deleteById(productId)
        }
        notifyRoutinesChanged()
    }

    suspend fun saveRoutineStep(
        id: Long?,
        period: RoutinePeriod,
        title: String,
        linkedProductId: Long?,
        activeDaysMask: Int = DaySchedule.EVERY_DAY_MASK
    ): Long {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty()) { "Step title cannot be blank" }
        val cleanMask = DaySchedule.normalize(activeDaysMask)

        return database.withTransaction {
            if (id == null || id == 0L) {
                val nextOrder = routineDao.getMaxSortOrder(period) + 1
                routineDao.insert(
                    RoutineStepEntity(
                        period = period,
                        title = cleanTitle,
                        sortOrder = nextOrder,
                        linkedProductId = linkedProductId,
                        needsRelink = false,
                        lastCheckedDate = null,
                        activeDaysMask = cleanMask
                    )
                )
            } else {
                val existing = routineDao.getById(id)
                val targetOrder = if (existing != null && existing.period == period) {
                    existing.sortOrder
                } else {
                    routineDao.getMaxSortOrder(period) + 1
                }
                routineDao.update(
                    RoutineStepEntity(
                        id = id,
                        period = period,
                        title = cleanTitle,
                        sortOrder = targetOrder,
                        linkedProductId = linkedProductId,
                        needsRelink = false,
                        lastCheckedDate = existing?.lastCheckedDate,
                        activeDaysMask = cleanMask
                    )
                )
                id
            }
        }.also {
            notifyRoutinesChanged()
        }
    }

    suspend fun toggleRoutineStep(stepId: Long, today: LocalDate = LocalDate.now()) {
        val step = routineDao.getById(stepId) ?: return
        val nextDate = RoutineLogic.nextCheckedDateOnToggle(step.lastCheckedDate, today)
        routineDao.updateCheckedDate(stepId, nextDate)
        notifyRoutinesChanged()
    }

    suspend fun reorderRoutineStep(
        stepId: Long,
        moveUp: Boolean,
        onlyScheduledOn: DayOfWeek? = null
    ) {
        database.withTransaction {
            val target = routineDao.getById(stepId) ?: return@withTransaction
            val steps = routineDao.getByPeriod(target.period).toMutableList()
            val index = steps.indexOfFirst { it.id == stepId }
            if (index == -1) return@withTransaction

            val swapIndex = if (onlyScheduledOn == null) {
                if (moveUp) index - 1 else index + 1
            } else {
                val range = if (moveUp) (index - 1 downTo 0) else (index + 1..steps.lastIndex)
                range.firstOrNull { candidateIdx ->
                    DaySchedule.isScheduledOn(steps[candidateIdx].activeDaysMask, onlyScheduledOn)
                } ?: -1
            }
            if (swapIndex !in steps.indices) return@withTransaction

            val item = steps.removeAt(index)
            steps.add(swapIndex, item)

            val reindexed = steps.mapIndexed { idx, step ->
                step.copy(sortOrder = idx)
            }
            routineDao.updateAll(reindexed)
        }
        notifyRoutinesChanged()
    }

    suspend fun deleteRoutineStep(stepId: Long) {
        database.withTransaction {
            val target = routineDao.getById(stepId) ?: return@withTransaction
            routineDao.deleteById(stepId)
            val remaining = routineDao.getByPeriod(target.period).mapIndexed { idx, step ->
                step.copy(sortOrder = idx)
            }
            if (remaining.isNotEmpty()) {
                routineDao.updateAll(remaining)
            }
        }
        notifyRoutinesChanged()
    }

    suspend fun saveWishlistItem(
        id: Long?,
        name: String,
        brand: String?,
        category: ProductCategory,
        listType: WishlistType,
        price: String?,
        url: String?,
        notes: String?,
        priority: WishlistPriority
    ): Long {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "Wishlist item name cannot be blank" }

        val cleanBrand = brand?.trim()?.takeIf { it.isNotEmpty() }
        val cleanPrice = price?.trim()?.takeIf { it.isNotEmpty() }
        val cleanUrl = url?.trim()?.takeIf { it.isNotEmpty() }
        val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }

        return if (id == null || id == 0L) {
            wishlistDao.insert(
                WishlistItemEntity(
                    name = cleanName,
                    brand = cleanBrand,
                    category = category,
                    listType = listType,
                    price = cleanPrice,
                    url = cleanUrl,
                    notes = cleanNotes,
                    priority = priority
                )
            )
        } else {
            val existing = wishlistDao.getById(id)
            wishlistDao.update(
                WishlistItemEntity(
                    id = id,
                    name = cleanName,
                    brand = cleanBrand,
                    category = category,
                    listType = listType,
                    price = cleanPrice,
                    url = cleanUrl,
                    notes = cleanNotes,
                    priority = priority,
                    createdAt = existing?.createdAt ?: System.currentTimeMillis()
                )
            )
            id
        }
    }

    suspend fun deleteWishlistItem(itemId: Long) {
        wishlistDao.deleteById(itemId)
    }

    suspend fun moveWishlistItemToShelf(
        item: WishlistItemEntity,
        paoMonths: Int,
        openedToday: Boolean,
        today: LocalDate = LocalDate.now()
    ): Long {
        require(PaoCalculator.isValidPaoMonths(paoMonths)) { "PAO months must be between 1 and 120" }
        return database.withTransaction {
            val insertedId = shelfDao.insert(
                ShelfProductEntity(
                    name = item.name.trim(),
                    brand = item.brand?.trim()?.takeIf { it.isNotEmpty() },
                    category = item.category,
                    paoMonths = paoMonths,
                    openedDate = if (openedToday) today else null,
                    finishedDate = null
                )
            )
            wishlistDao.deleteById(item.id)
            insertedId
        }
    }

    suspend fun exportBackupSnapshot(): KuroBackupSnapshot {
        return database.withTransaction {
            KuroBackupSnapshot(
                shelfProducts = shelfDao.getAll(),
                routineSteps = routineDao.getAll(),
                wishlistItems = wishlistDao.getAll()
            )
        }
    }

    suspend fun replaceAllFromBackup(snapshot: KuroBackupSnapshot) {
        val sanitized = BackupSerializer.sanitizeRoutineLinks(snapshot)
        database.withTransaction {
            routineDao.deleteAll()
            shelfDao.deleteAll()
            wishlistDao.deleteAll()

            if (sanitized.shelfProducts.isNotEmpty()) {
                shelfDao.insertAll(sanitized.shelfProducts)
            }
            if (sanitized.routineSteps.isNotEmpty()) {
                routineDao.insertAll(sanitized.routineSteps)
            }
            if (sanitized.wishlistItems.isNotEmpty()) {
                wishlistDao.insertAll(sanitized.wishlistItems)
            }
        }
        notifyRoutinesChanged()
    }
}
