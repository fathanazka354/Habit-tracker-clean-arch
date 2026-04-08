// ── Theme.kt ─────────────────────────────────────────────────
package com.afresto.habittrackercompose.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

fun categoryColor(category: String): Color = when (category) {
    "HEALTH"       -> Color(0xFF43A047)
    "FITNESS"      -> Color(0xFFE53935)
    "LEARNING"     -> Color(0xFF1E88E5)
    "MINDFULNESS"  -> Color(0xFF8E24AA)
    "PRODUCTIVITY" -> Color(0xFFFB8C00)
    else           -> Color(0xFF546E7A)
}

private val LightColors = lightColorScheme(
    primary          = Color(0xFF6650A4),
    primaryContainer = Color(0xFFEADDFF),
    secondary        = Color(0xFF00897B),
    background       = Color(0xFFFFFBFE),
    surface          = Color(0xFFFFFBFE)
)

@Composable
fun HabitTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}
