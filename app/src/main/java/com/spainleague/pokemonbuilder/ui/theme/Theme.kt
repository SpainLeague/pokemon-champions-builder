package com.spainleague.pokemonbuilder.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

// Spain League palette: deep navy surfaces, clear blue accents and a restrained teal secondary.
private val LightColors = lightColorScheme(
    primary = Color(0xFF174A7A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD4E7FF),
    onPrimaryContainer = Color(0xFF092E50),
    secondary = Color(0xFF42617D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE9F5),
    onSecondaryContainer = Color(0xFF1D354B),
    tertiary = Color(0xFF276B70),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCDEDEA),
    onTertiaryContainer = Color(0xFF073B3E),
    background = Color(0xFFF4F7FB),
    onBackground = Color(0xFF172536),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF172536),
    surfaceVariant = Color(0xFFE8EEF5),
    onSurfaceVariant = Color(0xFF46576A),
    outline = Color(0xFF77889A),
    outlineVariant = Color(0xFFC9D4DF),
    scrim = Color(0xFF000000)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA9CFFF),
    onPrimary = Color(0xFF06365C),
    primaryContainer = Color(0xFF174D78),
    onPrimaryContainer = Color(0xFFD7EAFF),
    secondary = Color(0xFFB6CBE0),
    onSecondary = Color(0xFF20394F),
    secondaryContainer = Color(0xFF344F68),
    onSecondaryContainer = Color(0xFFD8E8F7),
    tertiary = Color(0xFF91D4D0),
    onTertiary = Color(0xFF003738),
    tertiaryContainer = Color(0xFF15575A),
    onTertiaryContainer = Color(0xFFB1EFEB),
    background = Color(0xFF0A111B),
    onBackground = Color(0xFFE4EDF7),
    surface = Color(0xFF101B29),
    onSurface = Color(0xFFE4EDF7),
    surfaceVariant = Color(0xFF253447),
    onSurfaceVariant = Color(0xFFC0CEDD),
    outline = Color(0xFF8295A9),
    outlineVariant = Color(0xFF3B4D61),
    inverseSurface = Color(0xFFE4EDF7),
    inverseOnSurface = Color(0xFF172536),
    inversePrimary = Color(0xFF315F8A),
    scrim = Color(0xFF000000)
)

private val SpainLeagueShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp)
)

@Composable
fun PokemonBuilderTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = SpainLeagueShapes,
        // Keep the existing type scale so the redesign does not shift screen layouts.
        typography = androidx.compose.material3.Typography(),
        content = content
    )
}
