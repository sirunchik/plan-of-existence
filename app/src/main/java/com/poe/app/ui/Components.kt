package com.poe.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun mealEmoji(category: String): String = when (category) {
    "breakfast" -> "🍳"
    "lunch" -> "🍲"
    "dinner" -> "🍽️"
    "snack" -> "🍎"
    else -> "🍴"
}

fun productEmoji(category: String): String = when (category) {
    "grains" -> "🌾"
    "meat" -> "🍗"
    "fish" -> "🐟"
    "dairy" -> "🥛"
    "vegetables" -> "🥕"
    "fruits" -> "🍎"
    "legumes_nuts" -> "🥜"
    "canned" -> "🥫"
    "frozen" -> "🧊"
    "pantry" -> "🍞"
    "sweets" -> "🍬"
    "drinks" -> "🧃"
    else -> "🛒"
}

/** Скруглённый тайл с эмодзи — как в референсах (иконки категорий). */
@Composable
fun IconTile(
    emoji: String,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    background: Color = MaterialTheme.colorScheme.primaryContainer
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = (size.value * 0.45).sp)
    }
}

/**
 * Кольцо бюджета: дуга прогресса и содержимое в центре.
 * progress — доля дуги (0..1), рисуется по часовой от верхней точки.
 */
@Composable
fun BudgetRing(
    progress: Float,
    modifier: Modifier = Modifier,
    ringSize: Dp = 190.dp,
    stroke: Dp = 16.dp,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    progressColor: Color = MaterialTheme.colorScheme.primary,
    center: @Composable () -> Unit
) {
    Box(modifier = modifier.size(ringSize), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val strokePx = stroke.toPx()
            val inset = strokePx / 2
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val topLeft = Offset(inset, inset)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            center()
        }
    }
}

fun ringProgressColor(remainingFraction: Float): Color = when {
    remainingFraction < 0f -> Color(0xFFBA1A1A)
    remainingFraction < 0.15f -> Color(0xFFF2A65A)
    else -> Color(0xFF4CAF6E)
}

@Composable
fun TextCentered(text: String, style: androidx.compose.ui.text.TextStyle, color: Color) {
    Text(text, style = style, color = color, textAlign = TextAlign.Center)
}
