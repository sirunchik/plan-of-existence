package com.poe.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

data class Ingredient(
    val product_id: String,
    val name: String,
    val g: Double
)

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val cuisine: String,
    val category: String, // breakfast / lunch / dinner / snack
    @SerializedName("time_min") val timeMin: Int,
    val tags: List<String>,
    val allergens: List<String>,
    val kcal: Double,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
    @SerializedName("cost_rub") val costRub: Double,
    val ingredients: List<Ingredient>,
    val steps: String
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val unit: String,
    @SerializedName("pack_size") val packSize: Double,
    @SerializedName("pack_price_rub") val packPriceRub: Double,
    @SerializedName("price_per_100") val pricePer100: Double,
    @SerializedName("kcal_100") val kcal100: Double,
    @SerializedName("protein_100") val protein100: Double,
    @SerializedName("fat_100") val fat100: Double,
    @SerializedName("carbs_100") val carbs100: Double,
    val allergens: List<String>
)

@Entity(tableName = "stores")
data class StoreEntity(
    @PrimaryKey val id: String,
    val name: String,
    val coef: Double,
    val note: String
)

@Entity(tableName = "price_overrides", primaryKeys = ["storeId", "productId"])
data class PriceOverrideEntity(
    val storeId: String,
    val productId: String,
    val price: Double
)

@Entity(tableName = "plans")
data class PlanEntity(
    @PrimaryKey val id: Int = 1,
    val json: String,
    val createdAt: Long
)
