package com.poe.app.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import com.poe.app.ui.DayPickerChips
import com.poe.app.ui.EquipmentPicker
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
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(onClick = { vm.back() }, enabled = vm.step > 0 && !vm.generating) {
                    Text("Назад")
                }
                if (vm.step < 7) {
                    Button(
                        onClick = { vm.next() },
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(50)
                    ) { Text("Далее") }
                } else {
                    Button(
                        onClick = { vm.finish(onFinished) },
                        enabled = !vm.generating,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(50)
                    ) {
                        if (vm.generating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text("Составить план")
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
    val options = listOf(3 to "3 дня", 7 to "Неделя", 14 to "2 недели", 30 to "Месяц", -1 to "Произвольно")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (days, label) ->
            FilterChip(
                selected = vm.periodDays == days,
                onClick = { vm.periodDays = days },
                label = { Text(label) },
                leadingIcon = if (vm.periodDays == days) {
                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                } else null
            )
        }
    }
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
        DayPickerChips(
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
    listOf("breakfast", "lunch", "dinner", "snack").forEach { cat ->
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = cat in vm.meals,
                    onCheckedChange = { checked ->
                        vm.meals = if (checked) vm.meals + cat else vm.meals - cat
                    }
                )
                Text(categoryLabel(cat), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExclusionsStep(vm: OnboardingViewModel) {
    Text("Аллергены", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ALLERGENS.forEach { (id, label) ->
            FilterChip(
                selected = id in vm.allergens,
                onClick = {
                    vm.allergens = if (id in vm.allergens) vm.allergens - id else vm.allergens + id
                },
                label = { Text(label) }
            )
        }
    }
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
        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            colors = if (vm.storeId == store.id) CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) else CardDefaults.cardColors()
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
                androidx.compose.material3.RadioButton(
                    selected = vm.storeId == store.id,
                    onClick = { vm.storeId = store.id }
                )
            }
        }
    }
}
