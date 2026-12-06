package com.spainleague.pokemonbuilder.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

@Composable
fun SpainLeagueBackdrop() {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val isLight = colors.background.luminance() > 0.5f

    // Keep the decorative circles clearly behind the cards: muted slate in light
    // mode and deep ink tones in dark mode, never the same accent colors as surfaces.
    val upperOrb = if (isLight) Color(0xFF52677D) else Color(0xFF020914)
    val lowerOrb = if (isLight) Color(0xFF667C83) else Color(0xFF03121B)
    val ring = if (isLight) Color(0xFF3D536A) else Color(0xFF000711)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colors.background,
                        colors.background,
                        colors.background
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val shortSide = size.minDimension
            drawCircle(
                color = upperOrb.copy(alpha = if (isLight) 0.105f else 0.48f),
                radius = shortSide * 0.62f,
                center = Offset(size.width * 1.04f, size.height * 0.06f)
            )
            drawCircle(
                color = lowerOrb.copy(alpha = if (isLight) 0.085f else 0.42f),
                radius = shortSide * 0.48f,
                center = Offset(-size.width * 0.12f, size.height * 0.86f)
            )
            drawCircle(
                color = ring.copy(alpha = if (isLight) 0.12f else 0.34f),
                radius = shortSide * 0.76f,
                center = Offset(size.width * 0.98f, size.height * 0.98f),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }
    }
}
