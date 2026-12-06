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
    "neon" -> darkColorScheme(
        primary = Color(0xFFFF334F), onPrimary = Color(0xFF260008),
        primaryContainer = Color(0xFF7F1025), onPrimaryContainer = Color(0xFFFFDCE1),
        secondary = Color(0xFF27C9FF), onSecondary = Color(0xFF001C28),
        secondaryContainer = Color(0xFF07516B), onSecondaryContainer = Color(0xFFBDEEFF),
        tertiary = Color(0xFFFF526D), onTertiary = Color(0xFF31000A),
        background = Color(0xFF070A12), onBackground = Color(0xFFF4F7FF),
        surface = Color(0xFF0D1220), onSurface = Color(0xFFF4F7FF),
        surfaceVariant = Color(0xFF171F30), onSurfaceVariant = Color(0xFFC5D4E8),
        outline = Color(0xFF42627E), outlineVariant = Color(0xFF263B52),
        surfaceContainerLowest = Color(0xFF080D17), surfaceContainerLow = Color(0xFF0D1524),
        surfaceContainer = Color(0xFF111B2C), surfaceContainerHigh = Color(0xFF172338),
        surfaceContainerHighest = Color(0xFF1E2C43),
        scrim = Color(0xFF000000)
    )
    "pokemon" -> if (dark) darkColorScheme(
        primary = Color(0xFFFFD83D), onPrimary = Color(0xFF342600), primaryContainer = Color(0xFF735A08), onPrimaryContainer = Color(0xFFFFF1B8),
        secondary = Color(0xFF4D9DE0), onSecondary = Color(0xFF062B4D), secondaryContainer = Color(0xFF245A88), onSecondaryContainer = Color(0xFFD8ECFF),
        tertiary = Color(0xFFE94B55), onTertiary = Color.White, background = Color(0xFF101A2B), onBackground = Color(0xFFF8F4E8),
        surface = Color(0xFF17243A), onSurface = Color(0xFFF8F4E8), surfaceVariant = Color(0xFF263750), onSurfaceVariant = Color(0xFFD5E0ED), outline = Color(0xFF7189A4)
    ) else lightColorScheme(
        primary = Color(0xFFE2A900), onPrimary = Color(0xFF261B00), primaryContainer = Color(0xFFFFE28A), onPrimaryContainer = Color(0xFF493500),
        secondary = Color(0xFF286CA8), onSecondary = Color.White, secondaryContainer = Color(0xFFD6EAFE), onSecondaryContainer = Color(0xFF123A60),
        tertiary = Color(0xFFD83D49), onTertiary = Color.White, background = Color(0xFFFFF8E7), onBackground = Color(0xFF29251A),
        surface = Color(0xFFFFFDF7), onSurface = Color(0xFF29251A), surfaceVariant = Color(0xFFF4EBD1), onSurfaceVariant = Color(0xFF5F563E), outline = Color(0xFFAA986B)
    )
    "pikachu" -> if (dark) darkColorScheme(
        primary = Color(0xFFFFD928), onPrimary = Color(0xFF332800), primaryContainer = Color(0xFF725A00), onPrimaryContainer = Color(0xFFFFF0A8),
        secondary = Color(0xFFE94B4B), onSecondary = Color.White, secondaryContainer = Color(0xFF762727), onSecondaryContainer = Color(0xFFFFDAD6),
        tertiary = Color(0xFFFFB52E), onTertiary = Color(0xFF3D2500), background = Color(0xFF211D12), onBackground = Color(0xFFFFF8E5),
        surface = Color(0xFF302A19), onSurface = Color(0xFFFFF8E5), surfaceVariant = Color(0xFF48402A), onSurfaceVariant = Color(0xFFE9DDB8), outline = Color(0xFF9B8750)
    ) else lightColorScheme(
        primary = Color(0xFFE8B900), onPrimary = Color(0xFF2C2200), primaryContainer = Color(0xFFFFE36E), onPrimaryContainer = Color(0xFF453400),
        secondary = Color(0xFFD83D42), onSecondary = Color.White, secondaryContainer = Color(0xFFFFDAD8), onSecondaryContainer = Color(0xFF5F1118),
        tertiary = Color(0xFFB66A00), onTertiary = Color.White, background = Color(0xFFFFF7D8), onBackground = Color(0xFF2A2516),
        surface = Color(0xFFFFFDF3), onSurface = Color(0xFF2A2516), surfaceVariant = Color(0xFFF4E9BD), onSurfaceVariant = Color(0xFF5E5432), outline = Color(0xFFAA9550)
    )
    "safari" -> if (dark) darkColorScheme(
        primary = Color(0xFFA8C66C), onPrimary = Color(0xFF1E3210), primaryContainer = Color(0xFF40582A), onPrimaryContainer = Color(0xFFE0F0BE),
        secondary = Color(0xFFC69B63), onSecondary = Color(0xFF39240A), secondaryContainer = Color(0xFF5B4224), onSecondaryContainer = Color(0xFFF3DDBB),
        tertiary = Color(0xFF75B8A0), onTertiary = Color(0xFF07382C), background = Color(0xFF18251A), onBackground = Color(0xFFF0EBDD),
        surface = Color(0xFF243426), onSurface = Color(0xFFF0EBDD), surfaceVariant = Color(0xFF394A38), onSurfaceVariant = Color(0xFFD7DDC8), outline = Color(0xFF829477)
    ) else lightColorScheme(
        primary = Color(0xFF54783A), onPrimary = Color.White, primaryContainer = Color(0xFFD8E8B9), onPrimaryContainer = Color(0xFF263D16),
        secondary = Color(0xFF91663A), onSecondary = Color.White, secondaryContainer = Color(0xFFF1DFC4), onSecondaryContainer = Color(0xFF3B2813),
        tertiary = Color(0xFF3E806D), onTertiary = Color.White, background = Color(0xFFF0EEDC), onBackground = Color(0xFF292D20),
        surface = Color(0xFFFFFDF3), onSurface = Color(0xFF292D20), surfaceVariant = Color(0xFFE2E5D0), onSurfaceVariant = Color(0xFF4F5944), outline = Color(0xFF899574)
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
    "neon" -> Shapes(
        small = RoundedCornerShape(5.dp),
        medium = RoundedCornerShape(10.dp),
        large = RoundedCornerShape(16.dp)
    )
    "pokemon" -> Shapes(small = RoundedCornerShape(8.dp), medium = RoundedCornerShape(14.dp), large = RoundedCornerShape(20.dp))
    "pikachu" -> Shapes(small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(18.dp), large = RoundedCornerShape(26.dp))
    "safari" -> Shapes(small = RoundedCornerShape(7.dp), medium = RoundedCornerShape(13.dp), large = RoundedCornerShape(19.dp))
    "pastel" -> Shapes(
        small = RoundedCornerShape(16.dp),
        medium = RoundedCornerShape(22.dp),
        large = RoundedCornerShape(30.dp)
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
            val pokemonStyle = visualTheme == "pokemon"
            base.copy(
                headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.Black, letterSpacing = if (pokemonStyle) 0.7.sp else (-0.8).sp),
                headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = if (pokemonStyle) 0.45.sp else (-0.55).sp),
                headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = if (pokemonStyle) 0.3.sp else (-0.35).sp),
                titleLarge = base.titleLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = if (pokemonStyle) 0.25.sp else (-0.25).sp),
                titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
        },
        content = content
    )
}
