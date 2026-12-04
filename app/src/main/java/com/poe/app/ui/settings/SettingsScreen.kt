package com.poe.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poe.app.PoeApp
import com.poe.app.data.model.categoryLabel
import com.poe.app.ui.CenteredContent
import com.poe.app.ui.DayPickerGrid
import com.poe.app.ui.EmojiTilePicker
import com.poe.app.ui.EquipmentPicker
import com.poe.app.ui.isLandscape
import com.poe.app.ui.onboarding.ALLERGENS
import com.poe.app.ui.planDates

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onReset: () -> Unit) {
    val context = LocalContext.current
    val container = (context.applicationContext as PoeApp).container
    val vm: SettingsViewModel = viewModel(factory = SettingsViewModel.factory(container))
    val settings by vm.settings.collectAsState()
    val stores by vm.stores.collectAsState()

    var budgetText by remember(settings.budget) { mutableStateOf(settings.budget.toInt().toString()) }
    var periodText by remember(settings.periodDays) { mutableStateOf(settings.periodDays.toString()) }
    var adultsText by remember(settings.adults) { mutableStateOf(settings.adults.toString()) }
    var kidsText by remember(settings.kids) { mutableStateOf(settings.kids.toString()) }
    var kcalAdultText by remember(settings.kcalAdult) { mutableStateOf(settings.kcalAdult.toString()) }
    var kcalChildText by remember(settings.kcalChild) { mutableStateOf(settings.kcalChild.toString()) }
    var urlText by remember(settings.pricesUrl) { mutableStateOf(settings.pricesUrl) }
    var showResetDialog by remember { mutableStateOf(false) }
    var storeMenuExpanded by remember { mutableStateOf(false) }

    fun currentSettings() = settings.copy(
        budget = budgetText.replace(",", ".").toDoubleOrNull() ?: settings.budget,
        periodDays = (periodText.toIntOrNull() ?: settings.periodDays).coerceIn(1, 62),
        adults = (adultsText.toIntOrNull() ?: settings.adults).coerceAtLeast(0),
        kids = (kidsText.toIntOrNull() ?: settings.kids).coerceAtLeast(0),
        kcalAdult = (kcalAdultText.toIntOrNull() ?: settings.kcalAdult).coerceIn(800, 5000),
        kcalChild = (kcalChildText.toIntOrNull() ?: settings.kcalChild).coerceIn(800, 5000)
    )

    CenteredContent(maxWidth = if (isLandscape()) 720.dp else 600.dp) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        Text("Настройки", style = MaterialTheme.typography.headlineSmall)

        vm.message?.let {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(it, Modifier.padding(12.dp), color = MaterialTheme.colorScheme.primary)
            }
        }

        // --- Оформление ---
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Оформление", style = MaterialTheme.typography.titleSmall)
                val themeOptions = listOf(
                    Triple("⚙️", "Как в системе", "system"),
                    Triple("☀️", "Светлая", "light"),
                    Triple("🌙", "Тёмная", "dark")
                )
                EmojiTilePicker(
                    items = themeOptions.map { (emoji, label, mode) ->
                        Triple(emoji, label, settings.themeMode == mode)
                    },
                    onToggle = { index ->
                        vm.save(settings.copy(themeMode = themeOptions[index].third))
                    },
                    tileWidth = 104.dp,
                    tileHeight = 88.dp
                )
            }
        }

        // --- План ---
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Параметры плана", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { budgetText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                    label = { Text("Бюджет, ₽") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = periodText,
                    onValueChange = { periodText = it.filter { c -> c.isDigit() } },
                    label = { Text("Период, дней") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = adultsText,
                        onValueChange = { adultsText = it.filter { c -> c.isDigit() } },
                        label = { Text("Взрослые") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = kidsText,
                        onValueChange = { kidsText = it.filter { c -> c.isDigit() } },
                        label = { Text("Дети") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("Приёмы пищи", style = MaterialTheme.typography.labelLarge)
                listOf("breakfast", "lunch", "dinner", "snack").forEach { cat ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = cat in settings.meals,
                            onCheckedChange = { checked ->
                                val meals = if (checked) settings.meals + cat else settings.meals - cat
                                vm.save(settings.copy(meals = meals))
                            }
                        )
                        Text(categoryLabel(cat))
                    }
                }
                Text("Аллергены", style = MaterialTheme.typography.labelLarge)
                ALLERGENS.forEach { (id, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = id in settings.allergens,
                            onCheckedChange = { checked ->
                                val a = if (checked) settings.allergens + id else settings.allergens - id
                                vm.save(settings.copy(allergens = a))
                            }
                        )
                        Text(label)
                    }
                }
                Text("Кухонные инструменты", style = MaterialTheme.typography.labelLarge)
                EquipmentPicker(
                    selected = settings.equipment,
                    onToggle = { id ->
                        val e = if (id in settings.equipment) settings.equipment - id
                        else settings.equipment + id
                        vm.save(settings.copy(equipment = e))
                    }
                )
                Text("Дни без плана", style = MaterialTheme.typography.labelLarge)
                Text(
                    "Снимите отметку с дней, когда не готовите (кафе, гости).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                DayPickerGrid(
                    dates = planDates(settings.startDate, settings.periodDays),
                    excluded = settings.excludedDates,
                    onToggle = { iso ->
                        val e = if (iso in settings.excludedDates) settings.excludedDates - iso
                        else settings.excludedDates + iso
                        vm.save(settings.copy(excludedDates = e))
                    }
                )

                ExposedDropdownMenuBox(
                    expanded = storeMenuExpanded,
                    onExpandedChange = { storeMenuExpanded = it }
                ) {
                    OutlinedTextField(
                        value = stores.firstOrNull { it.id == settings.storeId }?.name ?: settings.storeId,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Магазин") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(storeMenuExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = storeMenuExpanded,
                        onDismissRequest = { storeMenuExpanded = false }
                    ) {
                        stores.forEach { store ->
                            DropdownMenuItem(
                                text = { Text("${store.name} (коэф. ${store.coef})") },
                                onClick = {
                                    storeMenuExpanded = false
                                    vm.save(settings.copy(storeId = store.id))
                                }
                            )
                        }
                    }
                }

                Button(
                    onClick = { vm.regenerate(currentSettings()) },
                    enabled = !vm.busy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (vm.busy) CircularProgressIndicator(Modifier.padding(end = 8.dp))
                    Text("Сохранить и пересоздать план")
                }
            }
        }

        // --- Нормы калорий ---
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Нормы калорий (ккал/день)", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = kcalAdultText,
                        onValueChange = { kcalAdultText = it.filter { c -> c.isDigit() } },
                        label = { Text("Взрослый") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = kcalChildText,
                        onValueChange = { kcalChildText = it.filter { c -> c.isDigit() } },
                        label = { Text("Ребёнок") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedButton(
                    onClick = { vm.save(currentSettings()) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Сохранить нормы и параметры") }
            }
        }

        // --- Цены ---
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Обновление цен", style = MaterialTheme.typography.titleSmall)
                Text(
                    if (settings.pricesUpdatedAt.isBlank()) "Цены: встроенный снапшот (ещё не обновлялись)"
                    else "Цены обновлены: ${settings.pricesUpdatedAt}",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = urlText,
                    onValueChange = { urlText = it },
                    label = { Text("URL источника цен (prices.json)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { vm.savePricesUrl(urlText) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Сохранить URL") }
                    Button(
                        onClick = {
                            vm.savePricesUrl(urlText)
                            vm.updatePrices()
                        },
                        enabled = !vm.busy,
                        modifier = Modifier.weight(1f)
                    ) { Text("Обновить сейчас") }
                }
                Text(
                    "Обновление происходит автоматически раз в 7 дней. Без сети приложение " +
                            "работает на встроенных ценах.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // --- Данные ---
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Данные", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Сброс удалит план, настройки и отметки в списке покупок.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Сбросить все данные", color = MaterialTheme.colorScheme.error) }
            }
        }

        HorizontalDivider()
        Text(
            "Plan of Existence · цены ориентировочные, средние по РФ",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Сбросить все данные?") },
            text = { Text("План, настройки и отметки покупок будут удалены. Действие необратимо.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    vm.resetAll(onDone = onReset)
                }) { Text("Сбросить", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Отмена") }
            }
        )
    }
}
