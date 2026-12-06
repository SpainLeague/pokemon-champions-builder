package com.spainleague.pokemonbuilder.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

// Spain League visual identity: crisp navy surfaces, brighter blue actions and a clear teal accent.
private val LightColors = lightColorScheme(
    primary = Color(0xFF0B4F86),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCDE6FF),
    onPrimaryContainer = Color(0xFF062E50),
    secondary = Color(0xFF365B7B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD5E5F3),
    onSecondaryContainer = Color(0xFF18354E),
    tertiary = Color(0xFF087F83),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC5F0EC),
    onTertiaryContainer = Color(0xFF003B3D),
    background = Color(0xFFE9F0F7),
    onBackground = Color(0xFF132A40),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF132A40),
    surfaceDim = Color(0xFFD8E2EC),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7FAFE),
    surfaceContainer = Color(0xFFEEF4FA),
    surfaceContainerHigh = Color(0xFFE5EDF5),
    surfaceContainerHighest = Color(0xFFDCE7F1),
    surfaceVariant = Color(0xFFDCE7F2),
    onSurfaceVariant = Color(0xFF405A72),
    outline = Color(0xFF718BA3),
    outlineVariant = Color(0xFFBCCDDD),
    scrim = Color(0xFF000000)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8CC8FF),
    onPrimary = Color(0xFF00365D),
    primaryContainer = Color(0xFF075184),
    onPrimaryContainer = Color(0xFFD5EAFF),
    secondary = Color(0xFFB5CDE5),
    onSecondary = Color(0xFF203A52),
    secondaryContainer = Color(0xFF304B65),
    onSecondaryContainer = Color(0xFFD8E9F8),
    tertiary = Color(0xFF75D7CE),
    onTertiary = Color(0xFF003735),
    tertiaryContainer = Color(0xFF075B59),
    onTertiaryContainer = Color(0xFFB5F2EB),
    background = Color(0xFF07111F),
    onBackground = Color(0xFFE8F2FC),
    surface = Color(0xFF0E1D2E),
    onSurface = Color(0xFFE8F2FC),
    surfaceDim = Color(0xFF07111F),
    surfaceBright = Color(0xFF263D55),
    surfaceContainerLowest = Color(0xFF091726),
    surfaceContainerLow = Color(0xFF102238),
    surfaceContainer = Color(0xFF142A41),
    surfaceContainerHigh = Color(0xFF1B344D),
    surfaceContainerHighest = Color(0xFF23405B),
    surfaceVariant = Color(0xFF1B3046),
    onSurfaceVariant = Color(0xFFC0D2E3),
    outline = Color(0xFF829CB5),
    outlineVariant = Color(0xFF344C64),
    inverseSurface = Color(0xFFE8F2FC),
    inverseOnSurface = Color(0xFF132A40),
    inversePrimary = Color(0xFF285F8C),
    scrim = Color(0xFF000000)
)

// More deliberate corner radii make cards, fields and controls feel like one finished design system.
private val SpainLeagueShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun PokemonBuilderTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = SpainLeagueShapes,
        // Keep the existing type scale so the redesign does not shift screen layouts.
        typography = androidx.compose.material3.Typography().let { base ->
            base.copy(
                headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.8).sp),
                headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.55).sp),
                headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.35).sp),
                titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.25).sp),
                titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
        },
        content = content
    )
}
