package br.com.solarclean.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Identidade visual do SolarClean (as mesmas cores do site: css/style.css)
val Navy = Color(0xFF0A2540)
val Blue = Color(0xFF1B5E96)
val Yellow = Color(0xFFF5A800)
val YellowSoft = Color(0xFFFFF4D6)
val Pale = Color(0xFFF4F7FA)
val Muted = Color(0xFF52667A)     // cinza com contraste mínimo 4.5:1 (WCAG AA) sobre o fundo
val Success = Color(0xFF1E7B47)
val SuccessSoft = Color(0xFFE3F4EA)
val Danger = Color(0xFFB3261E)
val DangerSoft = Color(0xFFFCE8E6)
val InfoSoft = Color(0xFFE6F0F9)

@Composable
fun SolarCleanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Navy,
            onPrimary = Color.White,
            secondary = Yellow,
            onSecondary = Navy,
            background = Pale,
            surface = Color.White,
            error = Danger
        ),
        content = content
    )
}
