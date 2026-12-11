package com.sunkar.relatfinder.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RelatLightColors = lightColorScheme(
    primary = Color(0xFF1E56A0),          // Насыщенный синий для главных кнопок и акцентов
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E6FF),
    onPrimaryContainer = Color(0xFF06214A),
    secondary = Color(0xFF0D9488),        // Бирюзовый/изумрудный акцент
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF042F2E),
    background = Color(0xFFF6F8FC),       // Мягкий светлый фон вместо холодного серого
    onBackground = Color(0xFF111827),
    surface = Color(0xFFF6F8FC),
    onSurface = Color(0xFF111827),
    surfaceContainerLow = Color.White,
    surfaceContainerHigh = Color(0xFFEAF0F9),
    outlineVariant = Color(0xFFD1DCEB)
)

@Composable
fun RelatFinderTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RelatLightColors,
        content = content
    )
}