package com.kuroshelf.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.kuroshelf.app.data.local.dao.RoutineStepDao
import com.kuroshelf.app.data.local.dao.ShelfProductDao
import com.kuroshelf.app.data.local.dao.WishlistItemDao
import com.kuroshelf.app.data.local.entity.RoutineStepEntity
import com.kuroshelf.app.data.local.entity.ShelfProductEntity
import com.kuroshelf.app.data.local.entity.WishlistItemEntity
import com.kuroshelf.app.domain.model.ProductCategory
import com.kuroshelf.app.domain.model.RoutinePeriod
import com.kuroshelf.app.domain.model.WishlistPriority
import com.kuroshelf.app.domain.model.WishlistType
import java.time.LocalDate

class KuroTypeConverters {
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? = date?.toString()

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }

    @TypeConverter
    fun fromProductCategory(category: ProductCategory): String = category.name

    @TypeConverter
    fun toProductCategory(value: String): ProductCategory =
        runCatching { ProductCategory.valueOf(value) }.getOrDefault(ProductCategory.OTHER)

    @TypeConverter
    fun fromRoutinePeriod(period: RoutinePeriod): String = period.name

    @TypeConverter
    fun toRoutinePeriod(value: String): RoutinePeriod = RoutinePeriod.valueOf(value)

    @TypeConverter
    fun fromWishlistType(type: WishlistType): String = type.name

    @TypeConverter
    fun toWishlistType(value: String): WishlistType =
        runCatching { WishlistType.valueOf(value) }.getOrDefault(WishlistType.TO_TRY)

    @TypeConverter
    fun fromWishlistPriority(priority: WishlistPriority): String = priority.name

    @TypeConverter
    fun toWishlistPriority(value: String): WishlistPriority =
        runCatching { WishlistPriority.valueOf(value) }.getOrDefault(WishlistPriority.MEDIUM)
}

@Database(
    entities = [
        ShelfProductEntity::class,
        RoutineStepEntity::class,
        WishlistItemEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(KuroTypeConverters::class)
abstract class KuroShelfDatabase : RoomDatabase() {
    abstract fun shelfProductDao(): ShelfProductDao
    abstract fun routineStepDao(): RoutineStepDao
    abstract fun wishlistItemDao(): WishlistItemDao

    companion object {
        private const val DB_NAME = "kuroshelf.db"

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE routine_steps ADD COLUMN activeDaysMask INTEGER NOT NULL DEFAULT 127"
                )
                db.execSQL(
                    "ALTER TABLE shelf_products ADD COLUMN rating INTEGER"
                )
                db.execSQL(
                    "ALTER TABLE shelf_products ADD COLUMN reviewNote TEXT"
                )
            }
        }

        fun create(context: Context): KuroShelfDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                KuroShelfDatabase::class.java,
                DB_NAME
            )
                .addMigrations(MIGRATION_1_2)
                .build()
        }
    }
}
