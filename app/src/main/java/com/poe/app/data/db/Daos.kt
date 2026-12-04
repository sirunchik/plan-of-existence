package com.poe.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.poe.app.data.model.PlanEntity
import com.poe.app.data.model.PriceOverrideEntity
import com.poe.app.data.model.ProductEntity
import com.poe.app.data.model.RecipeEntity
import com.poe.app.data.model.StoreEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipes")
    suspend fun getAll(): List<RecipeEntity>

    @Query("SELECT * FROM recipes WHERE id = :id")
    suspend fun getById(id: String): RecipeEntity?

    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<RecipeEntity>)

    @Query("DELETE FROM recipes")
    suspend fun clear()
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products")
    suspend fun getAll(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<String>): List<ProductEntity>

    @Query("SELECT COUNT(*) FROM products")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ProductEntity>)

    @Query("DELETE FROM products")
    suspend fun clear()
}

@Dao
interface StoreDao {
    @Query("SELECT * FROM stores")
    fun observeAll(): Flow<List<StoreEntity>>

    @Query("SELECT * FROM stores")
    suspend fun getAll(): List<StoreEntity>

    @Query("SELECT * FROM stores WHERE id = :id")
    suspend fun getById(id: String): StoreEntity?

    @Query("SELECT COUNT(*) FROM stores")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<StoreEntity>)

    @Query("DELETE FROM stores")
    suspend fun clear()
}

@Dao
interface PriceOverrideDao {
    @Query("SELECT * FROM price_overrides WHERE storeId = :storeId")
    suspend fun getForStore(storeId: String): List<PriceOverrideEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<PriceOverrideEntity>)

    @Query("SELECT COUNT(*) FROM price_overrides")
    suspend fun count(): Int

    @Query("DELETE FROM price_overrides")
    suspend fun clear()
}

@Dao
interface PlanDao {
    @Query("SELECT * FROM plans WHERE id = 1")
    fun observePlan(): Flow<PlanEntity?>

    @Query("SELECT * FROM plans WHERE id = 1")
    suspend fun getPlan(): PlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(plan: PlanEntity)

    @Query("DELETE FROM plans")
    suspend fun clear()
}
