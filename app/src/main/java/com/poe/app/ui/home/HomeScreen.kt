package com.poe.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poe.app.PoeApp
import com.poe.app.data.model.categoryLabel
import com.poe.app.ui.StaggeredAppear
import com.poe.app.ui.CenteredContent
import com.poe.app.ui.formatDayHeader
import com.poe.app.ui.formatRub
import com.poe.app.ui.isLandscape

@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    val context = LocalContext.current
    val container = (context.applicationContext as PoeApp).container
    val vm: HomeViewModel = viewModel(factory = HomeViewModel.factory(container))
    val state by vm.state.collectAsState()

    if (state.loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    val plan = state.plan
    if (plan == null) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Плана пока нет", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text("Пройдите настройку, и мы составим меню, список покупок и смету.")
            Spacer(Modifier.height(16.dp))
            Button(onClick = { onNavigate("onboarding") }) { Text("Создать план") }
        }
        return
    }

    val today = plan.days.getOrNull(state.todayIndex)
    val remaining = plan.budget - plan.totalCost
    val periodProgress = ((state.todayIndex + 1).coerceIn(0, plan.periodDays)).toFloat() / plan.periodDays

    CenteredContent(maxWidth = if (isLandscape()) 720.dp else 600.dp) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Меню на сегодня", style = MaterialTheme.typography.headlineSmall)

            var cardIndex = 0

            // Бюджет
            StaggeredAppear(index = cardIndex++) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Бюджет", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatRub(plan.budget))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Смета (${plan.storeName})", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatRub(plan.totalCost))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Остаток", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                formatRub(remaining),
                                color = if (remaining >= 0) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        if (!plan.budgetMet) {
                            Text(
                                "Смета превышает бюджет — показан минимально возможный вариант.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // Прогресс периода
            StaggeredAppear(index = cardIndex++) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val dayNum = (state.todayIndex + 1).coerceIn(1, plan.periodDays)
                        Text("День $dayNum из ${plan.periodDays}")
                        LinearProgressIndicator(
                            progress = { periodProgress },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            "Период с ${plan.startDate.split("-").reversed().joinToString(".")}, " +
                                    "${plan.persons} чел., ${plan.storeName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Предупреждения
            plan.warnings.forEach { w ->
                StaggeredAppear(index = cardIndex++) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    ) {
                        Text(w, Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Меню сегодня
            if (today == null) {
                Text("Период плана уже завершён. Создайте новый план в настройках.")
            } else {
                Text(
                    formatDayHeader(today.date),
                    style = MaterialTheme.typography.titleMedium
                )
                today.meals.forEach { meal ->
                    StaggeredAppear(index = cardIndex++) {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp)) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        categoryLabel(meal.category),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        "${meal.kcal.toInt()} ккал · ${formatRub(meal.cost * plan.persons * today.portionFactor)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(meal.recipeName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    meal.cuisine,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Итого на человека: ${today.kcalPerPerson.toInt()} ккал",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "норма ${today.kcalNormPerPerson.toInt()} ккал",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
