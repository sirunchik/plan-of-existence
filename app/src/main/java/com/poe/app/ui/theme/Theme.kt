package com.poe.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Green = Color(0xFF2E7D32)
private val GreenDark = Color(0xFF81C784)
private val Amber = Color(0xFFF9A825)

private val LightColors = lightColorScheme(
    primary = Green,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF0B2E0E),
    secondary = Color(0xFF558B2F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCEDC8),
    onSecondaryContainer = Color(0xFF1A2E05),
    tertiary = Amber,
    surface = Color(0xFFFBFDF8),
    background = Color(0xFFF6F8F3),
    surfaceVariant = Color(0xFFDEE5DA),
    error = Color(0xFFBA1A1A)
)

private val DarkColors = darkColorScheme(
    primary = GreenDark,
    onPrimary = Color(0xFF00390A),
    primaryContainer = Color(0xFF005313),
    onPrimaryContainer = Color(0xFFA5F0A8),
    secondary = Color(0xFFAFD08B),
    onSecondary = Color(0xFF1C3700),
    secondaryContainer = Color(0xFF334F17),
    onSecondaryContainer = Color(0xFFCBECA6),
    tertiary = Color(0xFFFFD54F),
    surface = Color(0xFF101510),
    background = Color(0xFF0E130E),
    surfaceVariant = Color(0xFF414941),
    error = Color(0xFFFFB4AB)
)

@Composable
fun PoeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
