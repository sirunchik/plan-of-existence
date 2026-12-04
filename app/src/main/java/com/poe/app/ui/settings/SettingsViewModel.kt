package com.poe.app.ui.settings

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

class SettingsViewModel(private val container: AppContainer) : ViewModel() {

    val settings: StateFlow<UserSettings> = container.prefs.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    var stores by mutableStateOf<List<StoreEntity>>(emptyList())
        private set

    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)

    init {
        viewModelScope.launch { stores = container.db.storeDao().getAll() }
    }

    fun save(newSettings: UserSettings) {
        viewModelScope.launch {
            container.prefs.save(newSettings)
            message = "Сохранено"
        }
    }

    fun regenerate(newSettings: UserSettings) {
        busy = true
        message = null
        viewModelScope.launch {
            try {
                container.prefs.save(newSettings)
                container.plans.generateAndSave(newSettings, container.planner)
                message = "План пересоздан"
            } catch (e: Exception) {
                message = "Не удалось составить план: ${e.message}"
            } finally {
                busy = false
            }
        }
    }

    fun updatePrices() {
        busy = true
        message = null
        viewModelScope.launch {
            val ok = container.priceUpdater.updateNow()
            busy = false
            message = if (ok) "Цены обновлены"
            else "Не удалось обновить цены — используются встроенные"
        }
    }

    fun savePricesUrl(url: String) {
        viewModelScope.launch { container.prefs.setPricesUrl(url.trim()) }
    }

    fun resetAll(onDone: () -> Unit) {
        busy = true
        viewModelScope.launch {
            container.prefs.clearAll()
            container.db.planDao().clear()
            container.db.priceOverrideDao().clear()
            container.db.recipeDao().clear()
            container.db.productDao().clear()
            container.db.storeDao().clear()
            container.seeder.seedIfEmpty()
            busy = false
            onDone()
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { SettingsViewModel(container) }
        }
    }
}
