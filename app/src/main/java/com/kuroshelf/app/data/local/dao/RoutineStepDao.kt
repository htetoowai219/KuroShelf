package com.kuroshelf.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kuroshelf.app.data.local.entity.RoutineStepEntity
import com.kuroshelf.app.domain.model.RoutinePeriod
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface RoutineStepDao {
    @Query("SELECT * FROM routine_steps ORDER BY period ASC, sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<RoutineStepEntity>>

    @Query("SELECT * FROM routine_steps ORDER BY period ASC, sortOrder ASC, id ASC")
    suspend fun getAll(): List<RoutineStepEntity>

    @Query("SELECT * FROM routine_steps WHERE period = :period ORDER BY sortOrder ASC, id ASC")
    fun observeByPeriod(period: RoutinePeriod): Flow<List<RoutineStepEntity>>

    @Query("SELECT * FROM routine_steps WHERE period = :period ORDER BY sortOrder ASC, id ASC")
    suspend fun getByPeriod(period: RoutinePeriod): List<RoutineStepEntity>

    @Query("SELECT * FROM routine_steps WHERE id = :id")
    suspend fun getById(id: Long): RoutineStepEntity?

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM routine_steps WHERE period = :period")
    suspend fun getMaxSortOrder(period: RoutinePeriod): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(step: RoutineStepEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(steps: List<RoutineStepEntity>)

    @Update
    suspend fun update(step: RoutineStepEntity)

    @Update
    suspend fun updateAll(steps: List<RoutineStepEntity>)

    @Query("UPDATE routine_steps SET lastCheckedDate = :lastCheckedDate WHERE id = :id")
    suspend fun updateCheckedDate(id: Long, lastCheckedDate: LocalDate?)

    @Query(
        "UPDATE routine_steps SET linkedProductId = NULL, needsRelink = 1 " +
            "WHERE linkedProductId = :productId"
    )
    suspend fun unlinkProduct(productId: Long)

    @Query("DELETE FROM routine_steps WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM routine_steps")
    suspend fun deleteAll()
}
