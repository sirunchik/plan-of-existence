package com.poe.app.ui.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.poe.app.AppContainer
import com.poe.app.data.model.StoreEntity
import com.poe.app.data.prefs.UserSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

val ALLERGENS = listOf(
    "gluten" to "Глютен",
    "milk" to "Молоко",
    "egg" to "Яйца",
    "fish" to "Рыба",
    "shellfish" to "Морепродукты",
    "soy" to "Соя",
    "nuts" to "Орехи",
    "honey" to "Мёд"
)

class OnboardingViewModel(private val container: AppContainer) : ViewModel() {

    var step by mutableStateOf(0)
        private set

    // Шаг 1: бюджет
    var budgetText by mutableStateOf("5000")

    // Шаг 2: период
    var periodDays by mutableStateOf(7)
    var customStart by mutableStateOf("")
    var customEnd by mutableStateOf("")

    // Шаг 3: люди
    var adults by mutableStateOf(1)
    var kids by mutableStateOf(0)

    // Шаг 4: приёмы пищи
    var meals by mutableStateOf(setOf("breakfast", "lunch", "dinner"))

    // Шаг 5: исключения
    var allergens by mutableStateOf(setOf<String>())
    var excludedInput by mutableStateOf("")
    var excludedProducts by mutableStateOf(listOf<String>())
    var vegOnly by mutableStateOf(false)
    var budgetOnly by mutableStateOf(false)

    // Шаг 6: кухонные инструменты
    var equipment by mutableStateOf(com.poe.app.data.model.DEFAULT_EQUIPMENT)

    // Шаг 7: магазин — подписываемся на Flow, чтобы список появился,
    // как только сидер закончит загрузку базы из assets
    val stores: StateFlow<List<StoreEntity>> = container.db.storeDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    var storeId by mutableStateOf("pyaterochka")

    var generating by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)

    init {
        viewModelScope.launch {
            stores.collect { list ->
                if (list.isNotEmpty() && list.none { it.id == storeId }) {
                    storeId = list.first().id
                }
            }
        }
    }

    fun next() {
        error = validateStep(step)
        if (error == null && step < 6) step++
    }

    fun back() {
        error = null
        if (step > 0) step--
    }

    fun addExcluded() {
        val v = excludedInput.trim()
        if (v.isNotEmpty() && excludedProducts.none { it.equals(v, true) }) {
            excludedProducts = excludedProducts + v
        }
        excludedInput = ""
    }

    fun removeExcluded(value: String) {
        excludedProducts = excludedProducts - value
    }

    private fun validateStep(s: Int): String? = when (s) {
        0 -> if ((budgetText.replace(",", ".").toDoubleOrNull() ?: 0.0) <= 0)
            "Введите бюджет больше нуля" else null
        1 -> if (periodDays == -1) validateCustomDates() else null
        2 -> if (adults + kids <= 0) "Укажите хотя бы одного человека" else null
        3 -> if (meals.isEmpty()) "Выберите хотя бы один приём пищи" else null
        6 -> if (stores.value.isEmpty()) "Список магазинов ещё загружается…" else null
        else -> null
    }

    private fun validateCustomDates(): String? {
        val fmt = DateTimeFormatter.ISO_LOCAL_DATE
        val start = parseDate(customStart) ?: return "Неверная дата начала (дд.мм.гггг)"
        val end = parseDate(customEnd) ?: return "Неверная дата конца (дд.мм.гггг)"
        if (end.isBefore(start)) return "Дата конца раньше даты начала"
        if (ChronoUnit.DAYS.between(start, end) > 62) return "Период не длиннее 62 дней"
        return null
    }

    private fun parseDate(raw: String): LocalDate? {
        val t = raw.trim()
        if (t.isEmpty()) return null
        return try {
            if (t.contains("-")) LocalDate.parse(t)
            else {
                val p = t.split(".")
                LocalDate.of(p[2].toInt(), p[1].toInt(), p[0].toInt())
            }
        } catch (e: Exception) {
            null
        }
    }

    fun finish(onDone: () -> Unit) {
        error = validateStep(6)
        if (error != null) return
        generating = true
        viewModelScope.launch {
            val fmt = DateTimeFormatter.ISO_LOCAL_DATE
            val isCustom = periodDays == -1
            val start = if (isCustom) parseDate(customStart)!! else LocalDate.now()
            val days = if (isCustom) {
                (ChronoUnit.DAYS.between(start, parseDate(customEnd)!!) + 1).toInt()
            } else periodDays

            val settings = UserSettings(
                onboardingDone = true,
                budget = budgetText.replace(",", ".").toDouble(),
                periodDays = days,
                startDate = start.format(fmt),
                adults = adults,
                kids = kids,
                meals = meals,
                allergens = allergens,
                excludedProducts = excludedProducts.toSet(),
                vegOnly = vegOnly,
                budgetOnly = budgetOnly,
                equipment = equipment,
                storeId = storeId,
                kcalAdult = container.prefs.current().kcalAdult,
                kcalChild = container.prefs.current().kcalChild,
                pricesUrl = container.prefs.current().pricesUrl,
                pricesUpdatedAt = container.prefs.current().pricesUpdatedAt
            )
            container.prefs.save(settings)
            container.plans.generateAndSave(settings, container.planner)
            generating = false
            onDone()
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { OnboardingViewModel(container) }
        }
    }
}
