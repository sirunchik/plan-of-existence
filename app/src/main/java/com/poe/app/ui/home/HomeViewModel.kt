package com.poe.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.poe.app.AppContainer
import com.poe.app.data.model.PlanResult
import com.poe.app.data.prefs.UserSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

data class HomeState(
    val loading: Boolean = true,
    val plan: PlanResult? = null,
    val settings: UserSettings = UserSettings(),
    val todayIndex: Int = 0
)

class HomeViewModel(container: AppContainer) : ViewModel() {

    val state: StateFlow<HomeState> = combine(
        container.plans.observePlan(),
        container.prefs.settings
    ) { plan, settings ->
        val today = LocalDate.now()
        val index = try {
            if (plan != null) {
                ChronoUnit.DAYS.between(
                    LocalDate.parse(plan.startDate, DateTimeFormatter.ISO_LOCAL_DATE), today
                ).toInt()
            } else 0
        } catch (e: Exception) { 0 }
        HomeState(loading = false, plan = plan, settings = settings, todayIndex = index)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeState())

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { HomeViewModel(container) }
        }
    }
}
