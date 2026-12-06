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
fun SpainLeagueBackdrop(visualTheme: String = "classic") {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val isLight = colors.background.luminance() > 0.5f
    val base = colors.background

    Box(
        modifier = Modifier.fillMaxSize().background(
            when (visualTheme) {
                "minimal" -> Brush.verticalGradient(listOf(base, base))
                "gaming" -> Brush.verticalGradient(
                    listOf(if (isLight) Color(0xFFF0EAFB) else Color(0xFF090912), base,
                        if (isLight) Color(0xFFE9E4F6) else Color(0xFF12101E))
                )
                "neon" -> Brush.verticalGradient(
                    listOf(Color(0xFF05070D), Color(0xFF090E19), Color(0xFF100914))
                )
                "pastel" -> Brush.linearGradient(
                    listOf(if (isLight) Color(0xFFFFEAF2) else Color(0xFF302532), base,
                        if (isLight) Color(0xFFE9F4FF) else Color(0xFF252A38))
                )
                else -> Brush.verticalGradient(listOf(base, base, base))
            }
        )
    ) {
        if (visualTheme != "minimal") {
            Canvas(Modifier.fillMaxSize()) {
                val short = size.minDimension
                when (visualTheme) {
                    "gaming" -> {
                        val grid = if (isLight) Color(0xFF7951B8) else Color(0xFF9A72E8)
                        val step = 30.dp.toPx()
                        for (x in 0..(size.width / step).toInt()) {
                            drawLine(grid.copy(alpha = 0.10f), Offset(x * step, 0f), Offset(x * step, size.height), 1.dp.toPx())
                        }
                        for (y in 0..(size.height / step).toInt()) {
                            drawLine(grid.copy(alpha = 0.10f), Offset(0f, y * step), Offset(size.width, y * step), 1.dp.toPx())
                        }
                        drawCircle(Color(0xFFB05CFF).copy(alpha = 0.10f), short * 0.55f,
                            Offset(size.width * 1.02f, size.height * 0.08f), style = Stroke(2.dp.toPx()))
                        drawCircle(Color(0xFF40DDE4).copy(alpha = 0.08f), short * 0.38f,
                            Offset(-size.width * 0.10f, size.height * 0.90f), style = Stroke(2.dp.toPx()))
                    }
                    "neon" -> {
                        val red = Color(0xFFFF1744)
                        val blue = Color(0xFF00B8FF)
                        val step = 34.dp.toPx()
                        for (x in 0..(size.width / step).toInt()) {
                            drawLine(blue.copy(alpha = 0.045f), Offset(x * step, 0f), Offset(x * step, size.height), 0.8.dp.toPx())
                        }
                        for (y in 0..(size.height / step).toInt()) {
                            drawLine(red.copy(alpha = 0.035f), Offset(0f, y * step), Offset(size.width, y * step), 0.8.dp.toPx())
                        }
                        drawCircle(red.copy(alpha = 0.10f), short * 0.58f,
                            Offset(size.width * 1.04f, size.height * 0.08f), style = Stroke(2.4.dp.toPx()))
                        drawCircle(blue.copy(alpha = 0.11f), short * 0.46f,
                            Offset(-size.width * 0.12f, size.height * 0.88f), style = Stroke(2.4.dp.toPx()))
                        drawCircle(red.copy(alpha = 0.055f), short * 0.24f,
                            Offset(size.width * 0.82f, size.height * 0.66f), style = Stroke(1.2.dp.toPx()))
                    }
                    "pastel" -> {
                        val pink = if (isLight) Color(0xFFF2BBD2) else Color(0xFF79516A)
                        val blue = if (isLight) Color(0xFFB9DDF3) else Color(0xFF465E78)
                        drawCircle(pink.copy(alpha = 0.30f), short * 0.48f, Offset(size.width * 1.02f, size.height * 0.05f))
                        drawCircle(blue.copy(alpha = 0.27f), short * 0.42f, Offset(-size.width * 0.10f, size.height * 0.88f))
                        drawCircle(Color.White.copy(alpha = if (isLight) 0.42f else 0.035f), short * 0.18f,
                            Offset(size.width * 0.94f, size.height * 0.72f))
                    }
                    else -> {
                        val upper = if (isLight) Color(0xFFD49A52) else Color(0xFF542B50)
                        val lower = if (isLight) Color(0xFFB97855) else Color(0xFF38234F)
                        drawCircle(upper.copy(alpha = if (isLight) 0.22f else 0.56f), short * 0.62f,
                            Offset(size.width * 1.04f, size.height * 0.06f))
                        drawCircle(lower.copy(alpha = if (isLight) 0.18f else 0.48f), short * 0.48f,
                            Offset(-size.width * 0.12f, size.height * 0.86f))
                        drawCircle((if (isLight) Color(0xFFB77D38) else Color(0xFF21152F)).copy(alpha = 0.20f),
                            short * 0.76f, Offset(size.width * 0.98f, size.height * 0.98f), style = Stroke(1.2.dp.toPx()))
                    }
                }
            }
        }
    }
}
