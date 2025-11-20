package com.example.fittraincv_v01

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// --- ЦВЕТА ---
val TealPrimary = Color(0xFF00ADB5)
val DarkBackground = Color(0xFF222831)
val LightText = Color(0xFFEEEEEE)

// --- ТЕМНАЯ СХЕМА ---
private val CustomDarkColorScheme = darkColorScheme(
    primary = TealPrimary,
    onPrimary = Color.Black,
    background = DarkBackground,
    onBackground = LightText,
    surface = DarkBackground.copy(alpha = 0.95f), // Слегка светлее для поверхностей
    onSurface = LightText,
    secondary = TealPrimary.copy(alpha = 0.8f)
)

// --- ГЛАВНАЯ ФУНКЦИЯ ТЕМЫ ---
@Composable
fun FitTrainCV_v01Theme(
    content: @Composable () -> Unit
) {
    // В нашем случае используем только темную схему
    val colorScheme = CustomDarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaterialTheme.typography, // Используйте стандартную типографику
        content = content
    )
}
