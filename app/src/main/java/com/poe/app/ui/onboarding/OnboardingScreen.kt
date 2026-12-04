package com.poe.app.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poe.app.PoeApp
import com.poe.app.data.model.categoryLabel
import com.poe.app.ui.DayPickerGrid
import com.poe.app.ui.EmojiTilePicker
import com.poe.app.ui.EquipmentPicker
import com.poe.app.ui.GradientButton
import com.poe.app.ui.isLandscape

private val STEP_TITLES = listOf(
    "Бюджет", "Период", "Дни питания", "Сколько человек?", "Приёмы пищи",
    "Исключения", "Инструменты", "Магазин"
)

@Composable
fun OnboardingScreen(onFinished: () -> Unit) {
    val context = LocalContext.current
    val container = (context.applicationContext as PoeApp).container
    val vm: OnboardingViewModel = viewModel(factory = OnboardingViewModel.factory(container))

    val progress by animateFloatAsState(
        targetValue = (vm.step + 1) / 8f,
        animationSpec = tween(400),
        label = "stepProgress"
    )

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = if (isLandscape()) 560.dp else 600.dp)
                .fillMaxWidth()
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text("Plan of Existence", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                "Шаг ${vm.step + 1} из 8 — ${STEP_TITLES[vm.step]}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp)
            )
            Spacer(Modifier.height(16.dp))

            AnimatedContent(
                targetState = vm.step,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally(tween(300)) { it / 3 } + fadeIn(tween(300))) togetherWith
                                (slideOutHorizontally(tween(300)) { -it / 3 } + fadeOut(tween(300)))
                    } else {
                        (slideInHorizontally(tween(300)) { -it / 3 } + fadeIn(tween(300))) togetherWith
                                (slideOutHorizontally(tween(300)) { it / 3 } + fadeOut(tween(300)))
                    }
                },
                label = "stepTransition"
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    when (step) {
                        0 -> BudgetStep(vm)
                        1 -> PeriodStep(vm)
                        2 -> DaysStep(vm)
                        3 -> PersonsStep(vm)
                        4 -> MealsStep(vm)
                        5 -> ExclusionsStep(vm)
                        6 -> EquipmentStep(vm)
                        7 -> StoreStep(vm)
                    }
                    vm.error?.let {
                        Spacer(Modifier.height(12.dp))
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (vm.step > 0) {
                    OutlinedButton(
                        onClick = { vm.back() },
                        enabled = !vm.generating,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(50)
                    ) {
                        Text("Назад")
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                if (vm.step < 7) {
                    GradientButton(text = "Далее", onClick = { vm.next() })
                } else {
                    GradientButton(
                        text = "Составить план",
                        onClick = { vm.finish(onFinished) },
                        enabled = !vm.generating
                    ) {
                        if (vm.generating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp).padding(end = 8.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetStep(vm: OnboardingViewModel) {
    Text(
        "Сколько вы готовы потратить на продукты за весь период?",
        style = MaterialTheme.typography.bodyLarge
    )
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = vm.budgetText,
        onValueChange = { vm.budgetText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
        label = { Text("Бюджет, ₽") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PeriodStep(vm: OnboardingViewModel) {
    val options = listOf(
        Triple("⚡", "3 дня", 3),
        Triple("📅", "Неделя", 7),
        Triple("🗓️", "2 недели", 14),
        Triple("🌙", "Месяц", 30),
        Triple("✏️", "Произвольно", -1)
    )
    EmojiTilePicker(
        items = options.map { (emoji, label, days) ->
            Triple(emoji, label, vm.periodDays == days)
        },
        onToggle = { index -> vm.periodDays = options[index].third }
    )
    if (vm.periodDays == -1) {
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = vm.customStart,
            onValueChange = { vm.customStart = it },
            label = { Text("Дата начала (дд.мм.гггг)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = vm.customEnd,
            onValueChange = { vm.customEnd = it },
            label = { Text("Дата конца (дд.мм.гггг)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun DaysStep(vm: OnboardingViewModel) {
    Text(
        "Отметьте дни, на которые нужен план. Снимите отметку, если в этот день " +
                "не готовите — например, идёте в кафе.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(10.dp))
    val dates = vm.currentDates()
    if (dates.isEmpty()) {
        Text(
            "Сначала укажите корректные даты периода на предыдущем шаге.",
            color = MaterialTheme.colorScheme.error
        )
    } else {
        DayPickerGrid(
            dates = dates,
            excluded = vm.excludedDates,
            onToggle = { vm.toggleDay(it) }
        )
        Spacer(Modifier.height(8.dp))
        val planned = dates.count {
            it.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE) !in vm.excludedDates
        }
        Text(
            "Планируем $planned из ${dates.size} дн.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun PersonsStep(vm: OnboardingViewModel) {
    Text(
        "Нормы калорий можно изменить позже в настройках.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(12.dp))
    PersonCounter("Взрослые (~2200 ккал/день)", vm.adults) { vm.adults = it }
    Spacer(Modifier.height(8.dp))
    PersonCounter("Дети (~1600 ккал/день)", vm.kids) { vm.kids = it }
}

@Composable
private fun PersonCounter(label: String, value: Int, onChange: (Int) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        ) {
            Text(label, modifier = Modifier.weight(1f).padding(vertical = 8.dp))
            IconButton(onClick = { if (value > 0) onChange(value - 1) }) {
                Icon(Icons.Filled.Remove, contentDescription = "Меньше")
            }
            Text("$value", style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = { onChange(value + 1) }) {
                Icon(Icons.Filled.Add, contentDescription = "Больше")
            }
        }
    }
}

@Composable
private fun MealsStep(vm: OnboardingViewModel) {
    val options = listOf(
        Triple("breakfast", "🍳", "Завтрак"),
        Triple("lunch", "🍲", "Обед"),
        Triple("dinner", "🍽️", "Ужин"),
        Triple("snack", "🍎", "Перекус")
    )
    EmojiTilePicker(
        items = options.map { (id, emoji, label) -> Triple(emoji, label, id in vm.meals) },
        onToggle = { index ->
            val id = options[index].first
            vm.meals = if (id in vm.meals) vm.meals - id else vm.meals + id
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExclusionsStep(vm: OnboardingViewModel) {
    Text("Аллергены — отметьте, что исключить", style = MaterialTheme.typography.titleSmall)
    Spacer(Modifier.height(8.dp))
    val allergenEmoji = mapOf(
        "gluten" to "🌾", "milk" to "🥛", "egg" to "🥚", "fish" to "🐟",
        "shellfish" to "🦐", "soy" to "🫘", "nuts" to "🥜", "honey" to "🍯"
    )
    EmojiTilePicker(
        items = ALLERGENS.map { (id, label) ->
            Triple(allergenEmoji[id] ?: "⚠️", label, id in vm.allergens)
        },
        onToggle = { index ->
            val id = ALLERGENS[index].first
            vm.allergens = if (id in vm.allergens) vm.allergens - id else vm.allergens + id
        },
        tileWidth = 96.dp,
        tileHeight = 88.dp,
        selectedContainer = MaterialTheme.colorScheme.errorContainer,
        selectedBorder = MaterialTheme.colorScheme.error
    )
    Spacer(Modifier.height(16.dp))
    Text("Исключить продукты", style = MaterialTheme.typography.titleSmall)
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = vm.excludedInput,
            onValueChange = { vm.excludedInput = it },
            label = { Text("Например: свинина") },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = { vm.addExcluded() }) {
            Icon(Icons.Filled.Add, contentDescription = "Добавить")
        }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        vm.excludedProducts.forEach { item ->
            InputChip(
                selected = false,
                onClick = { vm.removeExcluded(item) },
                label = { Text(item) },
                trailingIcon = { Icon(Icons.Filled.Close, contentDescription = "Убрать") }
            )
        }
    }
    Spacer(Modifier.height(16.dp))
    HorizontalDivider()
    Spacer(Modifier.height(8.dp))
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text("Только вегетарианское", modifier = Modifier.weight(1f))
        Switch(checked = vm.vegOnly, onCheckedChange = { vm.vegOnly = it })
    }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text("Только бюджетные блюда", modifier = Modifier.weight(1f))
        Switch(checked = vm.budgetOnly, onCheckedChange = { vm.budgetOnly = it })
    }
}

@Composable
private fun EquipmentStep(vm: OnboardingViewModel) {
    Text(
        "Нажимайте на иконки техники, которая есть на вашей кухне, — " +
                "рецепты с недоступной исключим.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(12.dp))
    EquipmentPicker(
        selected = vm.equipment,
        onToggle = { id ->
            vm.equipment = if (id in vm.equipment) vm.equipment - id else vm.equipment + id
        }
    )
}

@Composable
private fun StoreStep(vm: OnboardingViewModel) {
    val stores by vm.stores.collectAsState()
    Text(
        "Цены будут считаться с коэффициентом выбранной сети.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(8.dp))
    if (stores.isEmpty()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(10.dp))
            Text("Загружаем список магазинов…")
        }
    }
    stores.forEach { store ->
        val selected = vm.storeId == store.id
        val borderColor by androidx.compose.animation.animateColorAsState(
            targetValue = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant,
            animationSpec = tween(250), label = "storeBorder"
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .border(2.dp, borderColor, MaterialTheme.shapes.medium),
            colors = if (selected) CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) else CardDefaults.cardColors(),
            onClick = { vm.storeId = store.id }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Column(Modifier.weight(1f)) {
                    Text(store.name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "коэф. ${store.coef}" + if (store.note.isNotBlank()) " — ${store.note}" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (selected) {
                    Text("✓", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
