package com.poe.app.data.db

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.poe.app.data.model.ProductEntity
import com.poe.app.data.model.RecipeEntity
import com.poe.app.data.model.StoreEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Загружает встроенный снапшот базы из assets/db при первом запуске. */
class AssetSeeder(private val context: Context, private val db: AppDatabase) {

    private val gson = Gson()

    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        if (db.productDao().count() == 0) {
            val products: List<ProductEntity> = parse("db/products.json")
            db.productDao().insertAll(products)
        }
        if (db.recipeDao().count() == 0) {
            val recipes: List<RecipeEntity> = parse("db/recipes.json")
            db.recipeDao().insertAll(recipes)
        }
        if (db.storeDao().count() == 0) {
            val stores: List<StoreEntity> = parse("db/stores.json")
            db.storeDao().insertAll(stores)
        }
    }

    private inline fun <reified T> parse(path: String): List<T> {
        val json = context.assets.open(path).bufferedReader().use { it.readText() }
        return gson.fromJson(json, object : TypeToken<List<T>>() {}.type)
    }
}
