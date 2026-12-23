package com.pintarkey.ime.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PintarKeyLightColors = lightColorScheme(
    primary = Color(0xFF1A73E8),
    onPrimary = Color.White,
    surface = Color(0xFFF8FAFC),
    onSurface = Color(0xFF0F172A)
)

@Composable
fun PintarKeyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PintarKeyLightColors,
        content = content
    )
}
