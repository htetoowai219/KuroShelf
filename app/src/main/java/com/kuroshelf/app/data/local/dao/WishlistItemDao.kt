package com.kuroshelf.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kuroshelf.app.data.local.entity.WishlistItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WishlistItemDao {
    @Query("SELECT * FROM wishlist_items ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<WishlistItemEntity>>

    @Query("SELECT * FROM wishlist_items ORDER BY createdAt DESC")
    suspend fun getAll(): List<WishlistItemEntity>

    @Query("SELECT * FROM wishlist_items WHERE id = :id")
    suspend fun getById(id: Long): WishlistItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: WishlistItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<WishlistItemEntity>)

    @Update
    suspend fun update(item: WishlistItemEntity)

    @Query("DELETE FROM wishlist_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM wishlist_items")
    suspend fun deleteAll()
}
