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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poe.app.ui.theme.BrandForest
import com.poe.app.ui.theme.BrandGreen

/**
 * Базовый «светящийся» тайл выбора: выбранный подсвечивается свечением,
 * рамкой и пружинным увеличением. Основа всех селекторов приложения.
 */
@Composable
fun GlowTile(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 104.dp,
    height: Dp = 96.dp,
    selectedContainer: Color = MaterialTheme.colorScheme.primaryContainer,
    selectedBorder: Color = MaterialTheme.colorScheme.primary,
    content: @Composable () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) selectedContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        animationSpec = tween(250), label = "tileBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) selectedBorder else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(250), label = "tileBorder"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tileScale"
    )

    val sizedModifier = if (width > 0.dp) {
        Modifier.size(width = width, height = height)
    } else {
        Modifier.fillMaxWidth().height(height)
    }

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(
                elevation = if (selected) 10.dp else 0.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = selectedBorder,
                spotColor = selectedBorder
            )
            .then(sizedModifier)
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .border(2.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/** Тайл с эмодзи и подписью — универсальный селектор. */
@Composable
fun EmojiTile(
    emoji: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 104.dp,
    height: Dp = 96.dp,
    selectedContainer: Color = MaterialTheme.colorScheme.primaryContainer,
    selectedBorder: Color = MaterialTheme.colorScheme.primary
) {
    GlowTile(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        width = width,
        height = height,
        selectedContainer = selectedContainer,
        selectedBorder = selectedBorder
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 30.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Сетка эмодзи-тайлов с переносом строк. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmojiTilePicker(
    items: List<Triple<String, String, Boolean>>, // (id-emoji, label, selected)
    onToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
    tileWidth: Dp = 104.dp,
    tileHeight: Dp = 96.dp,
    selectedContainer: Color = MaterialTheme.colorScheme.primaryContainer,
    selectedBorder: Color = MaterialTheme.colorScheme.primary
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items.forEachIndexed { index, (emoji, label, selected) ->
            EmojiTile(
                emoji = emoji,
                label = label,
                selected = selected,
                onClick = { onToggle(index) },
                width = tileWidth,
                height = tileHeight,
                selectedContainer = selectedContainer,
                selectedBorder = selectedBorder
            )
        }
    }
}

/** Главная кнопка с фирменным градиентом. */
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: (@Composable () -> Unit)? = null
) {
    val brush = Brush.horizontalGradient(listOf(BrandGreen, BrandForest))
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(50))
            .background(if (enabled) brush else Brush.horizontalGradient(
                listOf(Color.Gray.copy(alpha = 0.4f), Color.Gray.copy(alpha = 0.4f))
            ))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            content?.invoke()
            Text(
                text,
                color = Color.White,
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}
