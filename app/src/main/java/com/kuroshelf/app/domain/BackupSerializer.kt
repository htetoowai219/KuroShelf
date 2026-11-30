package com.kuroshelf.app.domain

import com.kuroshelf.app.data.local.entity.RoutineStepEntity
import com.kuroshelf.app.data.local.entity.ShelfProductEntity
import com.kuroshelf.app.data.local.entity.WishlistItemEntity
import com.kuroshelf.app.domain.model.ProductCategory
import com.kuroshelf.app.domain.model.RoutinePeriod
import com.kuroshelf.app.domain.model.WishlistPriority
import com.kuroshelf.app.domain.model.WishlistType
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeParseException

data class KuroBackupSnapshot(
    val schemaVersion: Int = BackupSerializer.SCHEMA_VERSION,
    val exportedAt: String = Instant.now().toString(),
    val shelfProducts: List<ShelfProductEntity>,
    val routineSteps: List<RoutineStepEntity>,
    val wishlistItems: List<WishlistItemEntity>
)

sealed interface BackupParseResult {
    data class Success(val snapshot: KuroBackupSnapshot) : BackupParseResult
    data class Error(val message: String) : BackupParseResult
}

object BackupSerializer {
    const val SCHEMA_VERSION: Int = 2
    const val MAX_REVIEW_NOTE_LENGTH: Int = 300

    fun encode(snapshot: KuroBackupSnapshot): String {
        val root = JSONObject()
        root.put("schemaVersion", SCHEMA_VERSION)
        root.put("exportedAt", snapshot.exportedAt)

        val shelfArray = JSONArray()
        snapshot.shelfProducts.forEach { product ->
            val obj = JSONObject()
            obj.put("id", product.id)
            obj.put("name", product.name)
            obj.put("brand", product.brand ?: JSONObject.NULL)
            obj.put("category", product.category.name)
            obj.put("paoMonths", product.paoMonths)
            obj.put("openedDate", product.openedDate?.toString() ?: JSONObject.NULL)
            obj.put("finishedDate", product.finishedDate?.toString() ?: JSONObject.NULL)
            obj.put("rating", product.rating ?: JSONObject.NULL)
            obj.put("reviewNote", product.reviewNote ?: JSONObject.NULL)
            obj.put("createdAt", product.createdAt)
            shelfArray.put(obj)
        }
        root.put("shelfProducts", shelfArray)

        val routineArray = JSONArray()
        snapshot.routineSteps.forEach { step ->
            val obj = JSONObject()
            obj.put("id", step.id)
            obj.put("period", step.period.name)
            obj.put("title", step.title)
            obj.put("sortOrder", step.sortOrder)
            obj.put("linkedProductId", step.linkedProductId ?: JSONObject.NULL)
            obj.put("needsRelink", step.needsRelink)
            obj.put("lastCheckedDate", step.lastCheckedDate?.toString() ?: JSONObject.NULL)
            obj.put("activeDaysMask", DaySchedule.normalize(step.activeDaysMask))
            routineArray.put(obj)
        }
        root.put("routineSteps", routineArray)

        val wishlistArray = JSONArray()
        snapshot.wishlistItems.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("name", item.name)
            obj.put("brand", item.brand ?: JSONObject.NULL)
            obj.put("category", item.category.name)
            obj.put("listType", item.listType.name)
            obj.put("price", item.price ?: JSONObject.NULL)
            obj.put("url", item.url ?: JSONObject.NULL)
            obj.put("notes", item.notes ?: JSONObject.NULL)
            obj.put("priority", item.priority.name)
            obj.put("createdAt", item.createdAt)
            wishlistArray.put(obj)
        }
        root.put("wishlistItems", wishlistArray)

        return root.toString(2)
    }

    fun decode(rawJson: String): BackupParseResult {
        if (rawJson.isBlank()) {
            return BackupParseResult.Error("Backup file is empty.")
        }

        val root = try {
            JSONObject(rawJson)
        } catch (e: JSONException) {
            return BackupParseResult.Error("File is not valid JSON.")
        }

        if (!root.has("schemaVersion") || root.isNull("schemaVersion")) {
            return BackupParseResult.Error("Missing backup schemaVersion.")
        }
        val schemaVersion = try {
            root.getInt("schemaVersion")
        } catch (e: JSONException) {
            return BackupParseResult.Error("Invalid backup schemaVersion.")
        }
        if (schemaVersion != SCHEMA_VERSION) {
            return BackupParseResult.Error(
                "Unsupported backup version ($schemaVersion). Expected version $SCHEMA_VERSION."
            )
        }

        val exportedAt = root.optNullableString("exportedAt") ?: Instant.now().toString()

        val shelfArray = root.optJSONArray("shelfProducts")
            ?: return BackupParseResult.Error("Backup is missing shelfProducts array.")
        val routineArray = root.optJSONArray("routineSteps")
            ?: return BackupParseResult.Error("Backup is missing routineSteps array.")
        val wishlistArray = root.optJSONArray("wishlistItems")
            ?: return BackupParseResult.Error("Backup is missing wishlistItems array.")

        val shelfProducts = mutableListOf<ShelfProductEntity>()
        val seenShelfIds = mutableSetOf<Long>()
        for (i in 0 until shelfArray.length()) {
            val obj = shelfArray.optJSONObject(i)
                ?: return BackupParseResult.Error("Invalid shelf product entry at index $i.")
            val id = obj.optLong("id", 0L)
            if (id < 0L) {
                return BackupParseResult.Error("Shelf product at index $i has an invalid ID.")
            }
            if (id > 0L && !seenShelfIds.add(id)) {
                return BackupParseResult.Error("Duplicate shelf product ID ($id) in backup.")
            }
            val name = obj.optNullableString("name")?.trim().orEmpty()
            if (name.isBlank()) {
                return BackupParseResult.Error("Shelf product at index $i is missing a name.")
            }
            val paoMonths = obj.optInt("paoMonths", -1)
            if (!PaoCalculator.isValidPaoMonths(paoMonths)) {
                return BackupParseResult.Error("Shelf product \"$name\" has invalid PAO months (must be 1–120).")
            }
            val openedDate = try {
                obj.optNullableString("openedDate")?.let { LocalDate.parse(it) }
            } catch (e: DateTimeParseException) {
                return BackupParseResult.Error("Shelf product \"$name\" has an invalid openedDate.")
            }
            val finishedDate = try {
                obj.optNullableString("finishedDate")?.let { LocalDate.parse(it) }
            } catch (e: DateTimeParseException) {
                return BackupParseResult.Error("Shelf product \"$name\" has an invalid finishedDate.")
            }
            val rating = if (obj.has("rating") && !obj.isNull("rating")) {
                val rawRating = try {
                    obj.getInt("rating")
                } catch (e: JSONException) {
                    return BackupParseResult.Error("Shelf product \"$name\" has an invalid rating.")
                }
                if (rawRating !in 1..5) {
                    return BackupParseResult.Error("Shelf product \"$name\" rating must be between 1 and 5.")
                }
                rawRating
            } else {
                null
            }
            val reviewNote = obj.optNullableString("reviewNote")
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?.take(MAX_REVIEW_NOTE_LENGTH)

            val category = obj.optNullableString("category")
                ?.let { raw -> runCatching { ProductCategory.valueOf(raw) }.getOrNull() }
                ?: ProductCategory.OTHER

            shelfProducts += ShelfProductEntity(
                id = obj.optLong("id", 0L),
                name = name,
                brand = obj.optNullableString("brand")?.trim()?.takeIf { it.isNotBlank() },
                category = category,
                paoMonths = paoMonths,
                openedDate = openedDate,
                finishedDate = finishedDate,
                rating = rating,
                reviewNote = reviewNote,
                createdAt = obj.optLong("createdAt", System.currentTimeMillis())
            )
        }

        val routineSteps = mutableListOf<RoutineStepEntity>()
        val seenRoutineIds = mutableSetOf<Long>()
        for (i in 0 until routineArray.length()) {
            val obj = routineArray.optJSONObject(i)
                ?: return BackupParseResult.Error("Invalid routine step entry at index $i.")
            val id = obj.optLong("id", 0L)
            if (id < 0L) {
                return BackupParseResult.Error("Routine step at index $i has an invalid ID.")
            }
            if (id > 0L && !seenRoutineIds.add(id)) {
                return BackupParseResult.Error("Duplicate routine step ID ($id) in backup.")
            }
            val title = obj.optNullableString("title")?.trim().orEmpty()
            if (title.isBlank()) {
                return BackupParseResult.Error("Routine step at index $i is missing a title.")
            }
            val periodRaw = obj.optNullableString("period")
                ?: return BackupParseResult.Error("Routine step \"$title\" is missing a period.")
            val period = runCatching { RoutinePeriod.valueOf(periodRaw) }.getOrNull()
                ?: return BackupParseResult.Error("Routine step \"$title\" has invalid period \"$periodRaw\".")

            val linkedProductId = if (obj.has("linkedProductId") && !obj.isNull("linkedProductId")) {
                try {
                    obj.getLong("linkedProductId")
                } catch (e: JSONException) {
                    return BackupParseResult.Error("Routine step \"$title\" has invalid linkedProductId.")
                }
            } else {
                null
            }
            val lastCheckedDate = try {
                obj.optNullableString("lastCheckedDate")?.let { LocalDate.parse(it) }
            } catch (e: DateTimeParseException) {
                return BackupParseResult.Error("Routine step \"$title\" has invalid lastCheckedDate.")
            }
            val activeDaysMask = DaySchedule.normalize(
                obj.optInt("activeDaysMask", DaySchedule.EVERY_DAY_MASK)
            )

            routineSteps += RoutineStepEntity(
                id = obj.optLong("id", 0L),
                period = period,
                title = title,
                sortOrder = obj.optInt("sortOrder", i),
                linkedProductId = linkedProductId,
                needsRelink = obj.optBoolean("needsRelink", false),
                lastCheckedDate = lastCheckedDate,
                activeDaysMask = activeDaysMask
            )
        }

        val wishlistItems = mutableListOf<WishlistItemEntity>()
        val seenWishlistIds = mutableSetOf<Long>()
        for (i in 0 until wishlistArray.length()) {
            val obj = wishlistArray.optJSONObject(i)
                ?: return BackupParseResult.Error("Invalid wishlist entry at index $i.")
            val id = obj.optLong("id", 0L)
            if (id < 0L) {
                return BackupParseResult.Error("Wishlist item at index $i has an invalid ID.")
            }
            if (id > 0L && !seenWishlistIds.add(id)) {
                return BackupParseResult.Error("Duplicate wishlist item ID ($id) in backup.")
            }
            val name = obj.optNullableString("name")?.trim().orEmpty()
            if (name.isBlank()) {
                return BackupParseResult.Error("Wishlist item at index $i is missing a name.")
            }
            val category = obj.optNullableString("category")
                ?.let { raw -> runCatching { ProductCategory.valueOf(raw) }.getOrNull() }
                ?: ProductCategory.OTHER
            val listType = obj.optNullableString("listType")
                ?.let { raw -> runCatching { WishlistType.valueOf(raw) }.getOrNull() }
                ?: WishlistType.TO_TRY
            val priority = obj.optNullableString("priority")
                ?.let { raw -> runCatching { WishlistPriority.valueOf(raw) }.getOrNull() }
                ?: WishlistPriority.MEDIUM

            wishlistItems += WishlistItemEntity(
                id = obj.optLong("id", 0L),
                name = name,
                brand = obj.optNullableString("brand")?.trim()?.takeIf { it.isNotBlank() },
                category = category,
                listType = listType,
                price = obj.optNullableString("price")?.trim()?.takeIf { it.isNotBlank() },
                url = obj.optNullableString("url")?.trim()?.takeIf { it.isNotBlank() },
                notes = obj.optNullableString("notes")?.trim()?.takeIf { it.isNotBlank() },
                priority = priority,
                createdAt = obj.optLong("createdAt", System.currentTimeMillis())
            )
        }

        return BackupParseResult.Success(
            KuroBackupSnapshot(
                schemaVersion = schemaVersion,
                exportedAt = exportedAt,
                shelfProducts = shelfProducts,
                routineSteps = routineSteps,
                wishlistItems = wishlistItems
            )
        )
    }

    /**
     * Ensures any routine step referencing a missing shelf product ID is unlinked cleanly
     * so Room's foreign key constraint is never violated on restore.
     */
    fun sanitizeRoutineLinks(snapshot: KuroBackupSnapshot): KuroBackupSnapshot {
        val validProductIds = snapshot.shelfProducts.map { it.id }.filter { it > 0L }.toSet()
        val sanitizedSteps = snapshot.routineSteps.map { step ->
            val linkedId = step.linkedProductId
            if (linkedId != null && linkedId !in validProductIds) {
                step.copy(linkedProductId = null, needsRelink = true)
            } else {
                step
            }
        }
        return snapshot.copy(routineSteps = sanitizedSteps)
    }

    private fun JSONObject.optNullableString(key: String): String? {
        if (!has(key) || isNull(key)) return null
        return optString(key)
    }
}
