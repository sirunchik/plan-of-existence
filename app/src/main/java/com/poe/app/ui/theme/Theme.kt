package com.poe.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Палитра по бренд-референсам Plan of Existence
val BrandGreen = Color(0xFF4CAF6E)
val BrandForest = Color(0xFF1F4D3A)
val BrandCream = Color(0xFFFAF3E3)
val BrandOrange = Color(0xFFF2A65A)
val BrandInk = Color(0xFF2E2E2E)

private val LightColors = lightColorScheme(
    primary = BrandGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDF2E3),
    onPrimaryContainer = BrandForest,
    secondary = BrandForest,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3EFE7),
    onSecondaryContainer = BrandForest,
    tertiary = BrandOrange,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFCEBD8),
    onTertiaryContainer = Color(0xFF6B3F0E),
    background = BrandCream,
    onBackground = BrandInk,
    surface = BrandCream,
    onSurface = BrandInk,
    surfaceVariant = Color(0xFFEFE6D2),
    onSurfaceVariant = Color(0xFF6B675C),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFFDF7),
    surfaceContainer = Color(0xFFF6EEDC),
    surfaceContainerHigh = Color(0xFFF0E6D0),
    outline = Color(0xFFB7AE99),
    outlineVariant = Color(0xFFDED5BF),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF5BD98A),          // mint green
    onPrimary = Color(0xFF06301A),
    primaryContainer = Color(0xFF1E5C43), // deep teal green
    onPrimaryContainer = Color(0xFFCDEFDD),
    secondary = Color(0xFF8FD3AC),
    onSecondary = Color(0xFF0B2E1D),
    secondaryContainer = Color(0xFF24473A),
    onSecondaryContainer = Color(0xFFD3EDDF),
    tertiary = Color(0xFFF5A851),         // warm amber
    onTertiary = Color(0xFF452B06),
    tertiaryContainer = Color(0xFF7A5218),
    onTertiaryContainer = Color(0xFFFCEBD8),
    background = Color(0xFF0C120E),
    onBackground = Color(0xFFF2F0E9),     // soft off-white
    surface = Color(0xFF0C120E),
    onSurface = Color(0xFFF2F0E9),
    surfaceVariant = Color(0xFF3B453E),
    onSurfaceVariant = Color(0xFFB9C4B9),
    surfaceContainerLowest = Color(0xFF080D0A),
    surfaceContainerLow = Color(0xFF1E2A26), // charcoal surface (карточки)
    surfaceContainer = Color(0xFF222E29),
    surfaceContainerHigh = Color(0xFF2A362F),
    outline = Color(0xFF84918A),
    outlineVariant = Color(0xFF3B453E),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A)
)

private val PoeShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

private val PoeTypography = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 36.sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp)
)

@Composable
fun PoeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = PoeShapes,
        typography = PoeTypography,
        content = content
    )
}
