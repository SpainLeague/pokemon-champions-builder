package com.spainleague.pokemonbuilder.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Clásico conserva la identidad visual que ya tenía la aplicación.
private val ClassicLight = lightColorScheme(
    primary = Color(0xFF0B4F86), onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCDE6FF), onPrimaryContainer = Color(0xFF062E50),
    secondary = Color(0xFF365B7B), onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD5E5F3), onSecondaryContainer = Color(0xFF18354E),
    tertiary = Color(0xFF087F83), onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC5F0EC), onTertiaryContainer = Color(0xFF003B3D),
    background = Color(0xFFE9F0F7), onBackground = Color(0xFF132A40),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF132A40),
    surfaceDim = Color(0xFFD8E2EC), surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF7FAFE),
    surfaceContainer = Color(0xFFEEF4FA), surfaceContainerHigh = Color(0xFFE5EDF5),
    surfaceContainerHighest = Color(0xFFDCE7F1), surfaceVariant = Color(0xFFDCE7F2),
    onSurfaceVariant = Color(0xFF405A72), outline = Color(0xFF718BA3),
    outlineVariant = Color(0xFFBCCDDD), scrim = Color(0xFF000000)
)

private val ClassicDark = darkColorScheme(
    primary = Color(0xFF8CC8FF), onPrimary = Color(0xFF00365D),
    primaryContainer = Color(0xFF075184), onPrimaryContainer = Color(0xFFD5EAFF),
    secondary = Color(0xFFB5CDE5), onSecondary = Color(0xFF203A52),
    secondaryContainer = Color(0xFF304B65), onSecondaryContainer = Color(0xFFD8E9F8),
    tertiary = Color(0xFF75D7CE), onTertiary = Color(0xFF003735),
    tertiaryContainer = Color(0xFF075B59), onTertiaryContainer = Color(0xFFB5F2EB),
    background = Color(0xFF07111F), onBackground = Color(0xFFE8F2FC),
    surface = Color(0xFF0E1D2E), onSurface = Color(0xFFE8F2FC),
    surfaceDim = Color(0xFF07111F), surfaceBright = Color(0xFF263D55),
    surfaceContainerLowest = Color(0xFF091726), surfaceContainerLow = Color(0xFF102238),
    surfaceContainer = Color(0xFF142A41), surfaceContainerHigh = Color(0xFF1B344D),
    surfaceContainerHighest = Color(0xFF23405B), surfaceVariant = Color(0xFF1B3046),
    onSurfaceVariant = Color(0xFFC0D2E3), outline = Color(0xFF829CB5),
    outlineVariant = Color(0xFF344C64), inverseSurface = Color(0xFFE8F2FC),
    inverseOnSurface = Color(0xFF132A40), inversePrimary = Color(0xFF285F8C),
    scrim = Color(0xFF000000)
)

private fun palette(theme: String, dark: Boolean): ColorScheme = when (theme) {
    "minimal" -> if (dark) darkColorScheme(
        primary = Color(0xFFD1D5DB), onPrimary = Color(0xFF20242A),
        secondary = Color(0xFFB8C0CA), onSecondary = Color(0xFF252A31),
        tertiary = Color(0xFFA8B5C4), onTertiary = Color(0xFF1D2732),
        background = Color(0xFF17191D), onBackground = Color(0xFFF0F1F3),
        surface = Color(0xFF202328), onSurface = Color(0xFFF0F1F3),
        surfaceVariant = Color(0xFF30343A), onSurfaceVariant = Color(0xFFC5CAD1),
        outline = Color(0xFF737A84)
    ) else lightColorScheme(
        primary = Color(0xFF394553), onPrimary = Color.White,
        primaryContainer = Color(0xFFDCE3EA), onPrimaryContainer = Color(0xFF202B36),
        secondary = Color(0xFF596675), onSecondary = Color.White,
        tertiary = Color(0xFF647C80), onTertiary = Color.White,
        background = Color(0xFFF4F5F6), onBackground = Color(0xFF24282D),
        surface = Color.White, onSurface = Color(0xFF24282D),
        surfaceVariant = Color(0xFFE8EAED), onSurfaceVariant = Color(0xFF59616A),
        outline = Color(0xFF89919A)
    )
    "gaming" -> if (dark) darkColorScheme(
        primary = Color(0xFFB58AFF), onPrimary = Color(0xFF28104A),
        primaryContainer = Color(0xFF4D287A), onPrimaryContainer = Color(0xFFEBDDFF),
        secondary = Color(0xFF72E4E8), onSecondary = Color(0xFF003638),
        secondaryContainer = Color(0xFF15575B), onSecondaryContainer = Color(0xFFB9F7F7),
        tertiary = Color(0xFFFF79B8), onTertiary = Color(0xFF4A1030),
        background = Color(0xFF101019), onBackground = Color(0xFFF4F0FF),
        surface = Color(0xFF191925), onSurface = Color(0xFFF4F0FF),
        surfaceVariant = Color(0xFF29283A), onSurfaceVariant = Color(0xFFD0C8E6),
        outline = Color(0xFF81749E)
    ) else lightColorScheme(
        primary = Color(0xFF6235A0), onPrimary = Color.White,
        primaryContainer = Color(0xFFE9D9FF), onPrimaryContainer = Color(0xFF32115E),
        secondary = Color(0xFF087F83), onSecondary = Color.White,
        secondaryContainer = Color(0xFFC9F4F2), onSecondaryContainer = Color(0xFF003D40),
        tertiary = Color(0xFFB52D70), onTertiary = Color.White,
        background = Color(0xFFF4F0FA), onBackground = Color(0xFF251B35),
        surface = Color(0xFFFFFFFF), onSurface = Color(0xFF251B35),
        surfaceVariant = Color(0xFFECE4F6), onSurfaceVariant = Color(0xFF58486D),
        outline = Color(0xFF9382A8)
    )
    "pastel" -> if (dark) darkColorScheme(
        primary = Color(0xFFE4B6D0), onPrimary = Color(0xFF48283D),
        primaryContainer = Color(0xFF69445B), onPrimaryContainer = Color(0xFFFFE5F3),
        secondary = Color(0xFFB7D7EF), onSecondary = Color(0xFF243C50),
        secondaryContainer = Color(0xFF3B596F), onSecondaryContainer = Color(0xFFDCEFFF),
        tertiary = Color(0xFFC5DDB5), onTertiary = Color(0xFF2C4024),
        background = Color(0xFF211E27), onBackground = Color(0xFFF7EEF4),
        surface = Color(0xFF2C2732), onSurface = Color(0xFFF7EEF4),
        surfaceVariant = Color(0xFF413746), onSurfaceVariant = Color(0xFFE2D2DE),
        outline = Color(0xFF958394)
    ) else lightColorScheme(
        primary = Color(0xFF9B5D82), onPrimary = Color.White,
        primaryContainer = Color(0xFFF5DCEB), onPrimaryContainer = Color(0xFF51263F),
        secondary = Color(0xFF527F9F), onSecondary = Color.White,
        secondaryContainer = Color(0xFFDCEFFA), onSecondaryContainer = Color(0xFF203D52),
        tertiary = Color(0xFF64865A), onTertiary = Color.White,
        tertiaryContainer = Color(0xFFE0EFD8), onTertiaryContainer = Color(0xFF263F20),
        background = Color(0xFFFFF5F8), onBackground = Color(0xFF382A33),
        surface = Color(0xFFFFFFFF), onSurface = Color(0xFF382A33),
        surfaceVariant = Color(0xFFF6E8EF), onSurfaceVariant = Color(0xFF66515E),
        outline = Color(0xFFB69AAA)
    )
    "neon" -> darkColorScheme(
        primary = Color(0xFFFF1744), onPrimary = Color(0xFF260008),
        primaryContainer = Color(0xFF690D25), onPrimaryContainer = Color(0xFFFFD9E0),
        secondary = Color(0xFF00B8FF), onSecondary = Color(0xFF001D2A),
        secondaryContainer = Color(0xFF004B68), onSecondaryContainer = Color(0xFFBDEBFF),
        tertiary = Color(0xFFFF4D8D), onTertiary = Color(0xFF350018),
        tertiaryContainer = Color(0xFF681A3B), onTertiaryContainer = Color(0xFFFFD9E7),
        background = Color(0xFF070A12), onBackground = Color(0xFFEAF4FF),
        surface = Color(0xFF0D1320), onSurface = Color(0xFFEAF4FF),
        surfaceDim = Color(0xFF05070D), surfaceBright = Color(0xFF202C40),
        surfaceContainerLowest = Color(0xFF080D17), surfaceContainerLow = Color(0xFF0D1523),
        surfaceContainer = Color(0xFF111C2D), surfaceContainerHigh = Color(0xFF17253A),
        surfaceContainerHighest = Color(0xFF203149), surfaceVariant = Color(0xFF17243A),
        onSurfaceVariant = Color(0xFFC0D9EF), outline = Color(0xFF3C7899),
        outlineVariant = Color(0xFF263D58), inverseSurface = Color(0xFFEAF4FF),
        inverseOnSurface = Color(0xFF132033), inversePrimary = Color(0xFFB0002C),
        scrim = Color(0xFF000000)
    )
    else -> if (dark) ClassicDark else ClassicLight
}

private fun shapesFor(theme: String) = when (theme) {
    "minimal" -> Shapes(
        small = RoundedCornerShape(4.dp),
        medium = RoundedCornerShape(8.dp),
        large = RoundedCornerShape(10.dp)
    )
    "gaming" -> Shapes(
        small = RoundedCornerShape(4.dp),
        medium = RoundedCornerShape(9.dp),
        large = RoundedCornerShape(14.dp)
    )
    "pastel" -> Shapes(
        small = RoundedCornerShape(16.dp),
        medium = RoundedCornerShape(22.dp),
        large = RoundedCornerShape(30.dp)
    )
    "neon" -> Shapes(
        small = RoundedCornerShape(4.dp),
        medium = RoundedCornerShape(9.dp),
        large = RoundedCornerShape(14.dp)
    )
    else -> Shapes(
        small = RoundedCornerShape(10.dp),
        medium = RoundedCornerShape(18.dp),
        large = RoundedCornerShape(24.dp)
    )
}

@Composable
fun PokemonBuilderTheme(
    darkTheme: Boolean,
    visualTheme: String = "classic",
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = palette(visualTheme, darkTheme),
        shapes = shapesFor(visualTheme),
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
