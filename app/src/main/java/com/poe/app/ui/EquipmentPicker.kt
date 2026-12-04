package com.poe.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.poe.app.data.model.EQUIPMENT_CATALOG
import com.poe.app.data.model.Equipment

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
            EquipmentTile(eq, eq.id in selected) { onToggle(eq.id) }
        }
    }
}

@Composable
private fun EquipmentTile(eq: Equipment, isSelected: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerLow,
        animationSpec = tween(250), label = "eqBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(250), label = "eqBorder"
    )
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(250), label = "eqIcon"
    )
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "eqScale"
    )

    Column(
        modifier = Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(
                elevation = if (isSelected) 10.dp else 0.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = MaterialTheme.colorScheme.primary,
                spotColor = MaterialTheme.colorScheme.primary
            )
            .size(width = 104.dp, height = 98.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .border(2.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        EquipmentIcon(eq.id, iconColor, Modifier.size(38.dp))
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

/** Компактный выбор дней планирования: чип на каждый день периода. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DayPickerChips(
    dates: List<java.time.LocalDate>,
    excluded: Set<String>,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val fmt = java.time.format.DateTimeFormatter.ISO_LOCAL_DATE
    val dowFmt = java.time.format.DateTimeFormatter.ofPattern("EE", java.util.Locale("ru"))
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        dates.forEach { date ->
            val iso = date.format(fmt)
            val enabled = iso !in excluded
            androidx.compose.material3.FilterChip(
                selected = enabled,
                onClick = { onToggle(iso) },
                label = {
                    Text(
                        "${date.format(dowFmt)} ${date.dayOfMonth}".replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            )
        }
    }
}

/** Даты периода планирования. */
fun planDates(startIso: String, days: Int): List<java.time.LocalDate> {
    val start = try {
        if (startIso.isBlank()) java.time.LocalDate.now() else java.time.LocalDate.parse(startIso)
    } catch (e: Exception) {
        java.time.LocalDate.now()
    }
    return (0 until days.coerceAtLeast(0)).map { start.plusDays(it.toLong()) }
}
