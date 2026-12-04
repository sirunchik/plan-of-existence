package com.poe.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poe.app.PoeApp
import com.poe.app.data.model.categoryLabel
import com.poe.app.ui.BudgetRing
import com.poe.app.ui.CenteredContent
import com.poe.app.ui.IconTile
import com.poe.app.ui.StaggeredAppear
import com.poe.app.ui.formatDayHeader
import com.poe.app.ui.formatRub
import com.poe.app.ui.isLandscape
import com.poe.app.ui.mealEmoji
import com.poe.app.ui.ringProgressColor
import java.time.LocalTime
import kotlin.math.roundToInt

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
            Text("🌱", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text("Плана пока нет", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(
                "Пройдите настройку, и мы составим меню, список покупок и смету.",
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = { onNavigate("onboarding") }) { Text("Создать план") }
        }
        return
    }

    val today = plan.days.getOrNull(state.todayIndex)
    val remaining = plan.budget - plan.totalCost
    val remainingFraction = if (plan.budget > 0) (remaining / plan.budget).toFloat() else 0f
    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> "Доброе утро!"
        in 12..17 -> "Добрый день!"
        in 18..22 -> "Добрый вечер!"
        else -> "Доброй ночи!"
    }

    CenteredContent(maxWidth = if (isLandscape()) 720.dp else 600.dp) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Приветствие — градиентный хиро-блок
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(24.dp))
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(
                                com.poe.app.ui.theme.BrandForest,
                                com.poe.app.ui.theme.BrandGreen
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        "🌿 Plan of Existence",
                        style = MaterialTheme.typography.labelMedium,
                        color = androidx.compose.ui.graphics.Color(0xFFCDEEDD)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        greeting,
                        style = MaterialTheme.typography.headlineSmall,
                        color = androidx.compose.ui.graphics.Color.White
                    )
                    Text(
                        "Давайте накормим ваши цели сегодня",
                        style = MaterialTheme.typography.bodyMedium,
                        color = androidx.compose.ui.graphics.Color(0xFFE4F4EA)
                    )
                }
            }

            var cardIndex = 0

            // Кольцо бюджета
            StaggeredAppear(index = cardIndex++) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BudgetRing(
                            progress = remainingFraction.coerceIn(0f, 1f),
                            progressColor = ringProgressColor(remainingFraction)
                        ) {
                            Text(
                                "Останется",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                formatRub(remaining),
                                style = MaterialTheme.typography.headlineSmall,
                                color = if (remaining >= 0) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.error
                            )
                            Text(
                                "после покупок по плану",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                if (remainingFraction >= 0)
                                    "${(remainingFraction * 100).roundToInt()}% бюджета"
                                else "бюджет превышен",
                                style = MaterialTheme.typography.labelMedium,
                                color = ringProgressColor(remainingFraction)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "Бюджет",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(formatRub(plan.budget), style = MaterialTheme.typography.titleMedium)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "Смета покупок",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(formatRub(plan.totalCost), style = MaterialTheme.typography.titleMedium)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "Магазин",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(plan.storeName, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Из бюджета ${formatRub(plan.budget)} вычтена смета ${formatRub(plan.totalCost)} — " +
                                    "столько стоят все продукты из списка покупок на ${plan.periodDays} дн. " +
                                    "Точные цены — на вкладке «Покупки».",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        if (!plan.budgetMet) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Смета превышает бюджет — показан минимально возможный вариант.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Подсказки-предупреждения (стиль «Insight» из референсов)
            plan.warnings.forEach { w ->
                StaggeredAppear(index = cardIndex++) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconTile("💡", size = 40.dp, background = MaterialTheme.colorScheme.surfaceContainerLowest)
                            Spacer(Modifier.width(12.dp))
                            Text(w, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // Меню сегодня
            if (today == null) {
                Text("Период плана уже завершён. Создайте новый план в настройках.")
            } else if (today.meals.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconTile("🎉", size = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Свободный день!", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "На сегодня план не нужен — например, вы в кафе.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Меню на сегодня", style = MaterialTheme.typography.titleMedium)
                    Text(
                        formatDayHeader(today.date),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                today.meals.forEach { meal ->
                    StaggeredAppear(index = cardIndex++) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onNavigate("recipe/${meal.recipeId}") }
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconTile(mealEmoji(meal.category))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        categoryLabel(meal.category),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(meal.recipeName, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${meal.kcal.toInt()} ккал · ${meal.cuisine}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        formatRub(meal.cost * plan.persons * today.portionFactor),
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Icon(
                                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Итого на человека",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "${today.kcalPerPerson.toInt()} ккал из ${today.kcalNormPerPerson.toInt()}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
