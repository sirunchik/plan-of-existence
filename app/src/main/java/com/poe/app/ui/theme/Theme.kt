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

// Фирменная палитра: свежая зелень + тёплый янтарный акцент
private val GreenPrimary = Color(0xFF006B3F)
private val GreenOnPrimary = Color(0xFFFFFFFF)
private val GreenContainer = Color(0xFF9CF6C0)
private val GreenOnContainer = Color(0xFF00210F)
private val LeafSecondary = Color(0xFF4B6355)
private val LeafOnSecondary = Color(0xFFFFFFFF)
private val LeafContainer = Color(0xFFCEE9D8)
private val LeafOnContainer = Color(0xFF072018)
private val AmberTertiary = Color(0xFF7A5900)
private val AmberContainer = Color(0xFFFFDF9E)
private val AmberOnContainer = Color(0xFF261A00)

private val DarkPrimary = Color(0xFF80DAA5)
private val DarkOnPrimary = Color(0xFF003921)
private val DarkPrimaryContainer = Color(0xFF00522F)
private val DarkOnPrimaryContainer = Color(0xFF9CF6C0)
private val DarkSecondary = Color(0xFFB2CCBD)
private val DarkOnSecondary = Color(0xFF1E352A)
private val DarkSecondaryContainer = Color(0xFF344C3F)
private val DarkOnSecondaryContainer = Color(0xFFCEE9D8)
private val DarkTertiary = Color(0xFFEAC34E)
private val DarkTertiaryContainer = Color(0xFF5C4300)
private val DarkOnTertiaryContainer = Color(0xFFFFDF9E)

private val LightColors = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = GreenOnPrimary,
    primaryContainer = GreenContainer,
    onPrimaryContainer = GreenOnContainer,
    secondary = LeafSecondary,
    onSecondary = LeafOnSecondary,
    secondaryContainer = LeafContainer,
    onSecondaryContainer = LeafOnContainer,
    tertiary = AmberTertiary,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberOnContainer,
    background = Color(0xFFF7FAF5),
    onBackground = Color(0xFF181D19),
    surface = Color(0xFFF7FAF5),
    onSurface = Color(0xFF181D19),
    surfaceVariant = Color(0xFFDCE5DD),
    onSurfaceVariant = Color(0xFF414943),
    surfaceContainerLow = Color(0xFFF1F5F0),
    surfaceContainer = Color(0xFFEBEFE9),
    surfaceContainerHigh = Color(0xFFE5EAE3),
    outline = Color(0xFF717972),
    outlineVariant = Color(0xFFC0C9C1),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6)
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = Color(0xFF3E2E00),
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = Color(0xFF0F1511),
    onBackground = Color(0xFFE0E4DE),
    surface = Color(0xFF0F1511),
    onSurface = Color(0xFFE0E4DE),
    surfaceVariant = Color(0xFF414943),
    onSurfaceVariant = Color(0xFFC0C9C1),
    surfaceContainerLow = Color(0xFF171C18),
    surfaceContainer = Color(0xFF1B211C),
    surfaceContainerHigh = Color(0xFF262B26),
    outline = Color(0xFF8A938B),
    outlineVariant = Color(0xFF414943),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A)
)

private val PoeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

private val PoeTypography = Typography(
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
