package com.kuroshelf.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.kuroshelf.app.domain.model.ProductCategory
import com.kuroshelf.app.domain.model.WishlistPriority
import com.kuroshelf.app.domain.model.WishlistType

@Entity(tableName = "wishlist_items")
data class WishlistItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val brand: String? = null,
    val category: ProductCategory = ProductCategory.OTHER,
    val listType: WishlistType = WishlistType.TO_TRY,
    val price: String? = null,
    val url: String? = null,
    val notes: String? = null,
    val priority: WishlistPriority = WishlistPriority.MEDIUM,
    val createdAt: Long = System.currentTimeMillis()
)
