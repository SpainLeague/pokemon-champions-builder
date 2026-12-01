package com.spainleague.pokemonbuilder.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF315D9B),
    secondary = Color(0xFF52657F),
    tertiary = Color(0xFF65558F)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA9C7FF),
    secondary = Color(0xFFB8C8E1),
    tertiary = Color(0xFFD0BCFF),
    background = Color(0xFF101318),
    surface = Color(0xFF191E25),
    surfaceVariant = Color(0xFF303640)
)

@Composable
fun PokemonBuilderTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = androidx.compose.material3.Typography(),
        content = content
    )
}
