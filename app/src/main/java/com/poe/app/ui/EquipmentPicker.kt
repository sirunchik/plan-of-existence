package com.poe.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poe.app.data.model.EQUIPMENT_CATALOG
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Сетка инструментов: тап по «рисованной» иконке — выбранная подсвечивается свечением. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EquipmentPicker(
    selected: Set<String>,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        EQUIPMENT_CATALOG.forEach { eq ->
            val isSelected = eq.id in selected
            GlowTile(selected = isSelected, onClick = { onToggle(eq.id) }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    EquipmentIcon(
                        eq.id,
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        Modifier.height(38.dp).width(38.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        eq.label,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Выбор дней планирования — недельная сетка: 7 колонок, даты строго по порядку.
 * Отмеченный день — планируем; снятый — свободный (кафе, гости).
 */
@Composable
fun DayPickerGrid(
    dates: List<LocalDate>,
    excluded: Set<String>,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val fmt = DateTimeFormatter.ISO_LOCAL_DATE
    val dowFmt = DateTimeFormatter.ofPattern("EE", Locale("ru"))
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        dates.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                week.forEach { date ->
                    val iso = date.format(fmt)
                    val planned = iso !in excluded
                    GlowTile(
                        selected = planned,
                        onClick = { onToggle(iso) },
                        modifier = Modifier.weight(1f),
                        width = Dp_Unspecified,
                        height = 62.dp
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                date.format(dowFmt).replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (planned) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "${date.dayOfMonth}",
                                fontSize = 16.sp,
                                style = MaterialTheme.typography.titleSmall,
                                textDecoration = if (planned) null else TextDecoration.LineThrough,
                                color = if (planned) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                // добиваем последнюю неделю пустыми ячейками, чтобы колонки не «плыли»
                repeat(7 - week.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

// GlowTile принимает Dp; для ячеек недели ширину задаёт weight, поэтому передаём 0 и
// переопределяем через modifier — helper-заглушка:
private val Dp_Unspecified = 0.dp

/** Даты периода планирования. */
fun planDates(startIso: String, days: Int): List<LocalDate> {
    val start = try {
        if (startIso.isBlank()) LocalDate.now() else LocalDate.parse(startIso)
    } catch (e: Exception) {
        LocalDate.now()
    }
    return (0 until days.coerceAtLeast(0)).map { start.plusDays(it.toLong()) }
}
