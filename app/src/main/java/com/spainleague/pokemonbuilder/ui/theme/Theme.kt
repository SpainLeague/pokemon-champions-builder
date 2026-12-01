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
    primary = Color(0xFFB5CCFF),
    onPrimary = Color(0xFF172E50),
    primaryContainer = Color(0xFF29466F),
    onPrimaryContainer = Color(0xFFDCE7FF),
    secondary = Color(0xFFB9C9E3),
    onSecondary = Color(0xFF263448),
    secondaryContainer = Color(0xFF3B4B63),
    onSecondaryContainer = Color(0xFFDCE6F5),
    tertiary = Color(0xFFD2C0F5),
    onTertiary = Color(0xFF35264F),
    tertiaryContainer = Color(0xFF4D3D68),
    onTertiaryContainer = Color(0xFFEBDDFF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF10151D),
    onBackground = Color(0xFFE5EAF2),
    surface = Color(0xFF171E28),
    onSurface = Color(0xFFE5EAF2),
    surfaceVariant = Color(0xFF293544),
    onSurfaceVariant = Color(0xFFC0CAD8),
    outline = Color(0xFF8996A8),
    outlineVariant = Color(0xFF414D5D),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE1E7F0),
    inverseOnSurface = Color(0xFF252B34),
    inversePrimary = Color(0xFF456A9D)
)

@Composable
fun PokemonBuilderTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = androidx.compose.material3.Typography(),
        content = content
    )
}
