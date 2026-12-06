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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawLine
import androidx.compose.ui.graphics.drawscope.drawCircle

@Composable
fun SpainLeagueBackdrop() {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colors.background,
                        colors.surfaceContainerLow,
                        colors.background
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val shortSide = size.minDimension
            drawCircle(
                color = colors.primary.copy(alpha = 0.095f),
                radius = shortSide * 0.62f,
                center = Offset(size.width * 1.04f, size.height * 0.06f)
            )
            drawCircle(
                color = colors.tertiary.copy(alpha = 0.075f),
                radius = shortSide * 0.48f,
                center = Offset(-size.width * 0.12f, size.height * 0.86f)
            )
            drawCircle(
                color = colors.primary.copy(alpha = 0.035f),
                radius = shortSide * 0.76f,
                center = Offset(size.width * 0.98f, size.height * 0.98f),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }
    }
}
