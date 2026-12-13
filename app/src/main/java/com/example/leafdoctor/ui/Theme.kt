package com.example.leafdoctor.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val GreenDark = Color(0xFF1B5E20)
val GreenMain = Color(0xFF2E7D32)
val GreenLight = Color(0xFF81C784)
val Bg = Color(0xFFF3F8F1)
val Warn = Color(0xFFE65100)

private val scheme = lightColorScheme(
    primary = GreenMain,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7EDD8),
    onPrimaryContainer = GreenDark,
    secondary = Color(0xFF558B2F),
    background = Bg,
    surface = Color.White,
    error = Color(0xFFC62828)
)

@Composable
fun LeafTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
