package com.poe.app.data.model

/** Результат планирования: меню, покупки, смета. Хранится в Room как JSON. */
data class PlanResult(
    val createdAt: Long,
    val startDate: String, // ISO yyyy-MM-dd
    val periodDays: Int,
    val persons: Int,
    val storeId: String,
    val storeName: String,
    val budget: Double,
    val totalCost: Double,
    val budgetMet: Boolean,
    val days: List<PlanDay>,
    val shopping: List<ShoppingItem>,
    val substitutions: List<Substitution>,
    val warnings: List<String>
)

data class PlanDay(
    val date: String, // ISO
    val dayIndex: Int,
    val meals: List<MealEntry>,
    val portionFactor: Double,
    val kcalPerPerson: Double,
    val kcalNormPerPerson: Double
)

data class MealEntry(
    val category: String,
    val recipeId: String,
    val recipeName: String,
    val cuisine: String,
    val kcal: Double,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
    val cost: Double
)

data class ShoppingItem(
    val productId: String,
    val name: String,
    val category: String,
    val unit: String,
    val gramsNeeded: Double,
    val packs: Int,
    val packSize: Double,
    val packPrice: Double,
    val totalPrice: Double
)

data class Substitution(
    val dayIndex: Int,
    val category: String,
    val oldRecipeName: String,
    val newRecipeName: String,
    val savedRub: Double
)

fun categoryLabel(category: String): String = when (category) {
    "breakfast" -> "Завтрак"
    "lunch" -> "Обед"
    "dinner" -> "Ужин"
    "snack" -> "Перекус"
    else -> category
}

fun productCategoryLabel(category: String): String = when (category) {
    "grains" -> "Крупы и гарниры"
    "meat" -> "Мясо и птица"
    "fish" -> "Рыба и морепродукты"
    "dairy" -> "Молочные продукты"
    "vegetables" -> "Овощи и зелень"
    "fruits" -> "Фрукты"
    "legumes_nuts" -> "Бобовые и орехи"
    "canned" -> "Консервы"
    "frozen" -> "Заморозка"
    "pantry" -> "Бакалея"
    "sweets" -> "Сладости"
    "drinks" -> "Напитки"
    else -> category.replaceFirstChar { it.uppercase() }
}
