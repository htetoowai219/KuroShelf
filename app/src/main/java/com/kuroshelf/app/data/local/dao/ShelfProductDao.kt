package com.kuroshelf.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kuroshelf.app.data.local.entity.ShelfProductEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface ShelfProductDao {
    @Query("SELECT * FROM shelf_products ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ShelfProductEntity>>

    @Query("SELECT * FROM shelf_products ORDER BY createdAt DESC")
    suspend fun getAll(): List<ShelfProductEntity>

    @Query("SELECT * FROM shelf_products WHERE id = :id")
    suspend fun getById(id: Long): ShelfProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ShelfProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ShelfProductEntity>)

    @Update
    suspend fun update(product: ShelfProductEntity)

    @Query("UPDATE shelf_products SET openedDate = :openedDate WHERE id = :id")
    suspend fun markOpened(id: Long, openedDate: LocalDate)

    @Query(
        "UPDATE shelf_products SET finishedDate = :finishedDate, rating = :rating, reviewNote = :reviewNote " +
            "WHERE id = :id"
    )
    suspend fun markFinishedWithReview(
        id: Long,
        finishedDate: LocalDate,
        rating: Int?,
        reviewNote: String?
    )

    @Query("UPDATE shelf_products SET rating = :rating, reviewNote = :reviewNote WHERE id = :id")
    suspend fun updateReview(id: Long, rating: Int?, reviewNote: String?)

    @Query("DELETE FROM shelf_products WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM shelf_products")
    suspend fun deleteAll()
}
