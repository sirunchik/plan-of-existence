package com.poe.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

const val DEFAULT_PRICES_URL =
    "https://raw.githubusercontent.com/your-username/plan-of-existence/main/prices.json"

data class UserSettings(
    val onboardingDone: Boolean = false,
    val budget: Double = 5000.0,
    val periodDays: Int = 7,
    val startDate: String = "", // ISO yyyy-MM-dd; пусто = сегодня
    val adults: Int = 1,
    val kids: Int = 0,
    val meals: Set<String> = setOf("breakfast", "lunch", "dinner"),
    val allergens: Set<String> = emptySet(),
    val excludedProducts: Set<String> = emptySet(),
    val vegOnly: Boolean = false,
    val budgetOnly: Boolean = false,
    val equipment: Set<String> = com.poe.app.data.model.DEFAULT_EQUIPMENT,
    val storeId: String = "pyaterochka",
    val kcalAdult: Int = 2200,
    val kcalChild: Int = 1600,
    val pricesUrl: String = DEFAULT_PRICES_URL,
    val pricesUpdatedAt: String = "",
    val checkedItems: Set<String> = emptySet(),
    val themeMode: String = "system", // system / light / dark
    val excludedDates: Set<String> = emptySet() // ISO-даты, на которые план не нужен
) {
    val persons: Int get() = adults + kids
    val dailyKcalNorm: Double get() = (adults * kcalAdult + kids * kcalChild).toDouble()
}

class UserPrefs(private val context: Context) {

    private object K {
        val onboardingDone = booleanPreferencesKey("onboarding_done")
        val budget = doublePreferencesKey("budget")
        val periodDays = intPreferencesKey("period_days")
        val startDate = stringPreferencesKey("start_date")
        val adults = intPreferencesKey("adults")
        val kids = intPreferencesKey("kids")
        val meals = stringSetPreferencesKey("meals")
        val allergens = stringSetPreferencesKey("allergens")
        val excludedProducts = stringSetPreferencesKey("excluded_products")
        val vegOnly = booleanPreferencesKey("veg_only")
        val budgetOnly = booleanPreferencesKey("budget_only")
        val equipment = stringSetPreferencesKey("equipment")
        val storeId = stringPreferencesKey("store_id")
        val kcalAdult = intPreferencesKey("kcal_adult")
        val kcalChild = intPreferencesKey("kcal_child")
        val pricesUrl = stringPreferencesKey("prices_url")
        val pricesUpdatedAt = stringPreferencesKey("prices_updated_at")
        val checkedItems = stringSetPreferencesKey("checked_items")
        val themeMode = stringPreferencesKey("theme_mode")
        val excludedDates = stringSetPreferencesKey("excluded_dates")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { p ->
        UserSettings(
            onboardingDone = p[K.onboardingDone] ?: false,
            budget = p[K.budget] ?: 5000.0,
            periodDays = p[K.periodDays] ?: 7,
            startDate = p[K.startDate] ?: "",
            adults = p[K.adults] ?: 1,
            kids = p[K.kids] ?: 0,
            meals = p[K.meals] ?: setOf("breakfast", "lunch", "dinner"),
            allergens = p[K.allergens] ?: emptySet(),
            excludedProducts = p[K.excludedProducts] ?: emptySet(),
            vegOnly = p[K.vegOnly] ?: false,
            budgetOnly = p[K.budgetOnly] ?: false,
            equipment = p[K.equipment] ?: com.poe.app.data.model.DEFAULT_EQUIPMENT,
            storeId = p[K.storeId] ?: "pyaterochka",
            kcalAdult = p[K.kcalAdult] ?: 2200,
            kcalChild = p[K.kcalChild] ?: 1600,
            pricesUrl = p[K.pricesUrl] ?: DEFAULT_PRICES_URL,
            pricesUpdatedAt = p[K.pricesUpdatedAt] ?: "",
            checkedItems = p[K.checkedItems] ?: emptySet(),
            themeMode = p[K.themeMode] ?: "system",
            excludedDates = p[K.excludedDates] ?: emptySet()
        )
    }

    suspend fun current(): UserSettings = settings.first()

    suspend fun save(s: UserSettings) {
        context.dataStore.edit { p ->
            p[K.onboardingDone] = s.onboardingDone
            p[K.budget] = s.budget
            p[K.periodDays] = s.periodDays
            p[K.startDate] = s.startDate
            p[K.adults] = s.adults
            p[K.kids] = s.kids
            p[K.meals] = s.meals
            p[K.allergens] = s.allergens
            p[K.excludedProducts] = s.excludedProducts
            p[K.vegOnly] = s.vegOnly
            p[K.budgetOnly] = s.budgetOnly
            p[K.equipment] = s.equipment
            p[K.storeId] = s.storeId
            p[K.kcalAdult] = s.kcalAdult
            p[K.kcalChild] = s.kcalChild
            p[K.pricesUrl] = s.pricesUrl
            p[K.pricesUpdatedAt] = s.pricesUpdatedAt
            p[K.checkedItems] = s.checkedItems
            p[K.themeMode] = s.themeMode
            p[K.excludedDates] = s.excludedDates
        }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.dataStore.edit { it[K.onboardingDone] = done }
    }

    suspend fun setPricesUpdatedAt(value: String) {
        context.dataStore.edit { it[K.pricesUpdatedAt] = value }
    }

    suspend fun setPricesUrl(value: String) {
        context.dataStore.edit { it[K.pricesUrl] = value }
    }

    suspend fun toggleChecked(productId: String) {
        context.dataStore.edit { p ->
            val cur = p[K.checkedItems] ?: emptySet()
            p[K.checkedItems] = if (productId in cur) cur - productId else cur + productId
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
