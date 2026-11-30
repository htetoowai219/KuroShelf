package com.kuroshelf.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.kuroshelf.app.domain.DaySchedule
import com.kuroshelf.app.domain.model.RoutinePeriod
import java.time.LocalDate

@Entity(
    tableName = "routine_steps",
    foreignKeys = [
        ForeignKey(
            entity = ShelfProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["linkedProductId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["linkedProductId"]),
        Index(value = ["period", "sortOrder"])
    ]
)
data class RoutineStepEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val period: RoutinePeriod,
    val title: String,
    val sortOrder: Int,
    val linkedProductId: Long? = null,
    val needsRelink: Boolean = false,
    val lastCheckedDate: LocalDate? = null,
    val activeDaysMask: Int = DaySchedule.EVERY_DAY_MASK
)
