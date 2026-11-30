package com.kuroshelf.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.kuroshelf.app.domain.model.ProductCategory
import java.time.LocalDate

@Entity(tableName = "shelf_products")
data class ShelfProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val brand: String? = null,
    val category: ProductCategory = ProductCategory.OTHER,
    val paoMonths: Int = 12,
    val openedDate: LocalDate? = null,
    val finishedDate: LocalDate? = null,
    val rating: Int? = null,
    val reviewNote: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
