package com.poe.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.poe.app.data.model.PlanEntity
import com.poe.app.data.model.PriceOverrideEntity
import com.poe.app.data.model.ProductEntity
import com.poe.app.data.model.RecipeEntity
import com.poe.app.data.model.StoreEntity

@Database(
    entities = [
        RecipeEntity::class,
        ProductEntity::class,
        StoreEntity::class,
        PriceOverrideEntity::class,
        PlanEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
    abstract fun productDao(): ProductDao
    abstract fun storeDao(): StoreDao
    abstract fun priceOverrideDao(): PriceOverrideDao
    abstract fun planDao(): PlanDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "plan_of_existence.db"
                ).build().also { instance = it }
            }
    }
}
