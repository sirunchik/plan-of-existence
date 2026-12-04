package com.poe.app.planner

import com.poe.app.data.db.AppDatabase
import com.poe.app.data.model.MealEntry
import com.poe.app.data.model.PlanDay
import com.poe.app.data.model.PlanResult
import com.poe.app.data.model.RecipeEntity
import com.poe.app.data.model.ShoppingItem
import com.poe.app.data.model.Substitution
import com.poe.app.data.model.categoryLabel
import com.poe.app.data.prefs.UserSettings
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Составляет меню на период, список покупок и смету в рамках бюджета.
 */
class Planner(private val db: AppDatabase) {

    private val dateFmt: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    suspend fun generate(s: UserSettings): PlanResult {
        val warnings = mutableListOf<String>()
        val allRecipes = db.recipeDao().getAll()
        recipeCache.clear()
        recipeCache.putAll(allRecipes.associateBy { it.id })
        val products = db.productDao().getAll().associateBy { it.id }
        val store = db.storeDao().getById(s.storeId)
            ?: db.storeDao().getAll().firstOrNull()
        val coef = store?.coef ?: 1.0
        val overrides = db.priceOverrideDao().getForStore(store?.id ?: s.storeId)
            .associate { it.productId to it.price }

        if (store == null) warnings += "Магазин не найден, цены взяты базовые."

        // 1. Фильтрация рецептов
        val filtered = filterRecipes(allRecipes, s)
        if (filtered.isEmpty()) {
            warnings += "После фильтров не осталось ни одного рецепта. " +
                    "Ослабьте ограничения (аллергены, исключения, переключатели)."
        }
        val byCategory: Map<String, List<RecipeEntity>> =
            filtered.groupBy { it.category }

        val enabledMeals = MEAL_ORDER.filter { it in s.meals }
        for (cat in enabledMeals) {
            if (byCategory[cat].isNullOrEmpty()) {
                warnings += "Нет доступных рецептов для приёма пищи «${categoryLabel(cat)}» — " +
                        "этот приём пищи пропущен."
            }
        }

        // 2. Меню на период
        val startDate = parseStartDate(s.startDate)
        val persons = max(1, s.persons)
        val perPersonNorm = if (persons > 0) s.dailyKcalNorm / persons else 2000.0
        val random = Random(seed = (s.startDate + s.budget + filtered.size).hashCode())

        val lastUsed = mutableMapOf<String, Int>() // recipeId -> dayIndex
        val yesterdayCuisines = mutableSetOf<String>()
        val days = mutableListOf<PlanDay>()

        for (dayIndex in 0 until s.periodDays) {
            val date = startDate.plusDays(dayIndex.toLong())
            // День, на который план не нужен (кафе, гости и т.п.)
            if (date.format(dateFmt) in s.excludedDates) {
                days += PlanDay(
                    date = date.format(dateFmt),
                    dayIndex = dayIndex,
                    meals = emptyList(),
                    portionFactor = 1.0,
                    kcalPerPerson = 0.0,
                    kcalNormPerPerson = perPersonNorm
                )
                continue
            }
            val meals = mutableListOf<MealEntry>()
            val todayCuisines = mutableSetOf<String>()
            for (cat in enabledMeals) {
                val candidates = byCategory[cat].orEmpty()
                if (candidates.isEmpty()) continue
                val recipe = pickRecipe(candidates, dayIndex, lastUsed, yesterdayCuisines + todayCuisines, random)
                    ?: continue
                lastUsed[recipe.id] = dayIndex
                todayCuisines += recipe.cuisine
                meals += MealEntry(
                    category = cat,
                    recipeId = recipe.id,
                    recipeName = recipe.name,
                    cuisine = recipe.cuisine,
                    kcal = recipe.kcal,
                    protein = recipe.protein,
                    fat = recipe.fat,
                    carbs = recipe.carbs,
                    cost = recipe.costRub
                )
            }
            // Покрытие нормы калорий: масштабируем порции дня
            val kcalSum = meals.sumOf { it.kcal }
            var factor = 1.0
            if (kcalSum > 0 && kcalSum < perPersonNorm * 0.85) {
                factor = min(2.0, perPersonNorm * 0.95 / kcalSum)
                factor = (factor * 4).roundToInt() / 4.0 // шаг 0.25
                factor = max(1.0, factor)
            }
            days += PlanDay(
                date = startDate.plusDays(dayIndex.toLong()).format(dateFmt),
                dayIndex = dayIndex,
                meals = meals,
                portionFactor = factor,
                kcalPerPerson = kcalSum * factor,
                kcalNormPerPerson = perPersonNorm
            )
            yesterdayCuisines.clear()
            yesterdayCuisines += todayCuisines
        }

        // 3-4. Покупки, смета и подгонка под бюджет
        var shopping = buildShoppingList(days, products, persons, coef, overrides)
        var total = shopping.sumOf { it.totalPrice }
        val substitutions = mutableListOf<Substitution>()

        var iterations = 0
        while (total > s.budget && iterations < 40) {
            iterations++
            val replacement = findCheapestReplacement(days, byCategory, lastUsed) ?: break
            days[replacement.dayIndex] = replacement.newDay
            lastUsed[replacement.newRecipeId] = replacement.dayIndex
            substitutions += Substitution(
                dayIndex = replacement.dayIndex,
                category = replacement.category,
                oldRecipeName = replacement.oldName,
                newRecipeName = replacement.newName,
                savedRub = replacement.saved
            )
            shopping = buildShoppingList(days, products, persons, coef, overrides)
            val newTotal = shopping.sumOf { it.totalPrice }
            if (newTotal >= total) break // замены перестали помогать
            total = newTotal
        }

        val budgetMet = total <= s.budget
        if (!budgetMet) {
            warnings += "Уложиться в бюджет не удалось: минимальная смета " +
                    "${total.roundToInt()} ₽ при бюджете ${s.budget.roundToInt()} ₽. " +
                    "Показан самый дешёвый возможный вариант меню."
        } else if (substitutions.isNotEmpty()) {
            warnings += "Для укладки в бюджет заменено блюд: ${substitutions.size}."
        }

        return PlanResult(
            createdAt = System.currentTimeMillis(),
            startDate = startDate.format(dateFmt),
            periodDays = s.periodDays,
            persons = persons,
            storeId = store?.id ?: s.storeId,
            storeName = store?.name ?: "—",
            budget = s.budget,
            totalCost = total,
            budgetMet = budgetMet,
            days = days,
            shopping = shopping,
            substitutions = substitutions,
            warnings = warnings
        )
    }

    // --- фильтрация ---

    private fun filterRecipes(all: List<RecipeEntity>, s: UserSettings): List<RecipeEntity> {
        val excluded = s.excludedProducts.map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        return all.filter { r ->
            // аллергены
            if (r.allergens.any { it in s.allergens }) return@filter false
            // исключённые продукты: совпадение по id или по имени (подстрока)
            if (excluded.isNotEmpty()) {
                val hit = r.ingredients.any { ing ->
                    val id = ing.product_id.lowercase()
                    val name = ing.name.lowercase()
                    excluded.any { ex -> id == ex || name.contains(ex) }
                }
                if (hit) return@filter false
            }
            // переключатели
            if (s.vegOnly && "vegetarian" !in r.tags) return@filter false
            if (s.budgetOnly && "budget" !in r.tags) return@filter false
            // оборудование: всё необходимое должно быть на кухне
            if (!com.poe.app.data.model.requiredEquipment(r).all { it in s.equipment }) return@filter false
            true
        }
    }

    // --- выбор блюда ---

    private fun pickRecipe(
        candidates: List<RecipeEntity>,
        dayIndex: Int,
        lastUsed: Map<String, Int>,
        recentCuisines: Set<String>,
        random: Random
    ): RecipeEntity? {
        // одно блюдо не чаще 1 раза в 3 дня
        val cooled = candidates.filter { r ->
            val last = lastUsed[r.id]
            last == null || dayIndex - last >= 3
        }
        val pool = cooled.ifEmpty { candidates }
        // чередуем кухни: предпочитаем кухни, которых не было вчера/сегодня
        val freshCuisine = pool.filter { it.cuisine !in recentCuisines }
        val pool2 = freshCuisine.ifEmpty { pool }
        // из них — из дешёвой половины с небольшим джиттером для разнообразия
        val sorted = pool2.sortedBy { it.costRub }
        val cheapHalf = sorted.subList(0, max(1, sorted.size / 2))
        return cheapHalf[random.nextInt(cheapHalf.size)]
    }

    // --- список покупок ---

    private fun buildShoppingList(
        days: List<PlanDay>,
        products: Map<String, com.poe.app.data.model.ProductEntity>,
        persons: Int,
        coef: Double,
        overrides: Map<String, Double>
    ): List<ShoppingItem> {
        // рецепты нужны для ингредиентов — берём из БД через кэш
        val grams = mutableMapOf<String, Double>()
        for (day in days) {
            val scale = persons * day.portionFactor
            for (meal in day.meals) {
                val recipe = recipeCache[meal.recipeId] ?: continue
                for (ing in recipe.ingredients) {
                    grams[ing.product_id] = (grams[ing.product_id] ?: 0.0) + ing.g * scale
                }
            }
        }
        return grams.mapNotNull { (productId, g) ->
            val p = products[productId] ?: return@mapNotNull null
            val packs = max(1, ceil(g / p.packSize).toInt())
            val packPrice = overrides[productId] ?: (p.packPriceRub * coef)
            ShoppingItem(
                productId = productId,
                name = p.name,
                category = p.category,
                unit = p.unit,
                gramsNeeded = g,
                packs = packs,
                packSize = p.packSize,
                packPrice = packPrice,
                totalPrice = packs * packPrice
            )
        }.sortedBy { it.category + it.name }
    }

    // --- подгонка под бюджет ---

    private data class Replacement(
        val dayIndex: Int,
        val category: String,
        val oldName: String,
        val newName: String,
        val newRecipeId: String,
        val saved: Double,
        val newDay: PlanDay
    )

    /** Находит замену самого дорогого блюда на самую дешёвую альтернативу той же категории. */
    private fun findCheapestReplacement(
        days: List<PlanDay>,
        byCategory: Map<String, List<RecipeEntity>>,
        lastUsed: Map<String, Int>
    ): Replacement? {
        var best: Replacement? = null
        for (day in days) {
            for ((mi, meal) in day.meals.withIndex()) {
                val alternatives = byCategory[meal.category].orEmpty()
                    .filter { it.id != meal.recipeId }
                    .filter { alt ->
                        val last = lastUsed[alt.id]
                        last == null || day.dayIndex - last >= 3
                    }
                    .sortedBy { it.costRub }
                val alt = alternatives.firstOrNull() ?: continue
                val saved = meal.cost - alt.costRub
                if (saved <= 0) continue
                if (best == null || saved > best!!.saved) {
                    val newMeal = MealEntry(
                        category = meal.category,
                        recipeId = alt.id,
                        recipeName = alt.name,
                        cuisine = alt.cuisine,
                        kcal = alt.kcal,
                        protein = alt.protein,
                        fat = alt.fat,
                        carbs = alt.carbs,
                        cost = alt.costRub
                    )
                    val newMeals = day.meals.toMutableList().also { it[mi] = newMeal }
                    val kcalSum = newMeals.sumOf { it.kcal }
                    val newDay = day.copy(
                        meals = newMeals,
                        kcalPerPerson = kcalSum * day.portionFactor
                    )
                    best = Replacement(
                        dayIndex = day.dayIndex,
                        category = meal.category,
                        oldName = meal.recipeName,
                        newName = alt.name,
                        newRecipeId = alt.id,
                        saved = saved,
                        newDay = newDay
                    )
                }
            }
        }
        return best
    }

    private fun parseStartDate(raw: String): LocalDate = try {
        if (raw.isBlank()) LocalDate.now() else LocalDate.parse(raw, dateFmt)
    } catch (e: Exception) {
        LocalDate.now()
    }

    /** Кэш рецептов для сборки ингредиентов (заполняется в generate). */
    private val recipeCache = mutableMapOf<String, RecipeEntity>()

    companion object {
        val MEAL_ORDER = listOf("breakfast", "lunch", "dinner", "snack")
    }
}
