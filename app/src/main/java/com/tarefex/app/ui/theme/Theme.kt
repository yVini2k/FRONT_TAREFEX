package com.tarefex.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta do Figma
val Navy = Color(0xFF032347)
val Roxo = Color(0xFF571FB8)
val Lavanda = Color(0xFFFAF7FF)
val Azul = Color(0xFF048EF8)
val Ambar = Color(0xFFEDA629)
val Verde = Color(0xFF12C29B)
val TextoSuave = Color(0xFF6B7280)
val Borda = Color(0xFFE8E3F3)

private val Esquema = lightColorScheme(
    primary = Navy, onPrimary = Color.White,
    secondary = Roxo, tertiary = Azul,
    background = Lavanda, onBackground = Navy,
    surface = Color.White, onSurface = Navy
)

@Composable
fun TarefexTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Esquema, content = content)
}
