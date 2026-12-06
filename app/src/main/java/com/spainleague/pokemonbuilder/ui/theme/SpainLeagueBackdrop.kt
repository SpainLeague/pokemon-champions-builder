package com.spainleague.pokemonbuilder.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp

@Composable
// Decorative backgrounds for the selectable visual themes.
fun SpainLeagueBackdrop(visualTheme: String = "classic") {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val isLight = colors.background.luminance() > 0.5f
    val base = colors.background
    Box(Modifier.fillMaxSize().background(when (visualTheme) {
        "minimal" -> Brush.verticalGradient(listOf(base, base))
        "gaming" -> Brush.verticalGradient(listOf(if (isLight) Color(0xFFF0EAFB) else Color(0xFF090912), base, if (isLight) Color(0xFFE9E4F6) else Color(0xFF12101E)))
        "neon" -> Brush.verticalGradient(listOf(Color(0xFF05070D), Color(0xFF090E19), Color(0xFF100914)))
        "pokemon" -> Brush.verticalGradient(listOf(if (isLight) Color(0xFFFFF7D8) else Color(0xFF101A2B), base, if (isLight) Color(0xFFE5F0FA) else Color(0xFF14233A)))
        "pikachu" -> Brush.verticalGradient(listOf(if (isLight) Color(0xFFFFF2A8) else Color(0xFF211D12), base, if (isLight) Color(0xFFFFF9DE) else Color(0xFF352A16)))
        "safari" -> Brush.verticalGradient(listOf(if (isLight) Color(0xFFDCE6C2) else Color(0xFF18251A), base, if (isLight) Color(0xFFE7D8B8) else Color(0xFF2B3020)))
        "pastel" -> Brush.linearGradient(listOf(if (isLight) Color(0xFFFFEAF2) else Color(0xFF302532), base, if (isLight) Color(0xFFE9F4FF) else Color(0xFF252A38)))
        else -> Brush.verticalGradient(listOf(base, base, base))
    })) {
        if (visualTheme != "minimal") Canvas(Modifier.fillMaxSize()) {
            val short = size.minDimension
            when (visualTheme) {
                "pokemon" -> {
                    // Original retro monster sprites: a dense, subdued 8-bit collage.
                    val sprites = listOf(
                        listOf("....YY....", "...YYYY...", "..YBYYBY..", ".YYYYYYYY.", "YYYYYYYYYY", "YYWYYYYWYY", ".YYYYYYYY.", "..YYYYYY..", "...Y..Y...", "..YY..YY.."),
                        listOf("...GGG....", "..GGGGG...", ".GGWGGGW..", "GGGGGGGGG.", "GGGGGGGGGG", ".GGGGGGGG.", "..GGGGGG..", "...GGGG...", "..GG..GG..."),
                        listOf("....RR....", "...RRRR...", "..RWRRRW..", ".RRRRRRRR.", "RRRRRRRRRR", ".RRRRRRRR.", "..RRRRRR..", "...R..R...", "..RR..RR..."),
                        listOf("...BBBB...", "..BBBBBB..", ".BBWWWWBB.", "BBBBBBBBBB", "BBBWBBBWBB", ".BBBBBBBB.", "..BBBBBB..", "...BB.BB..."),
                        listOf("....GG....", "..GGGGGG..", ".GGGGGGGG.", "GGGWWGGGGG", "GGGGGGGGGG", "..GGGGGG..", "...GGGG...", "..GG..GG..."),
                        listOf("..RR..RR..", ".RRRRRRRR.", "RRWWRRWWRR", "RRRRRRRRRR", ".RRRRRRRR.", "..RRRRRR..", "...RRRR...", "..RR..RR..."),
                        listOf("...BBBB...", "..BBBBBBB.", ".BBWWWWBB.", "BBBBBBBBBB", "BBBWWWWBBB", ".BBBBBBBB.", "..BBBBBB..", "...BB.BB..."),
                        listOf("....YYYY..", "...YYYYYY.", "..YYYYYYYY", ".YYBYYYYYY.", "YYYYYYYYYY", ".YYYYYYYY.", "..YYYYYY..", "...YY.YY...")
                    )
                    val places = listOf(
                        Triple(0.03f,0.06f,0.105f), Triple(0.35f,0.04f,0.082f), Triple(0.72f,0.09f,0.10f),
                        Triple(0.15f,0.24f,0.082f), Triple(0.52f,0.22f,0.105f), Triple(0.84f,0.30f,0.078f),
                        Triple(0.02f,0.43f,0.09f), Triple(0.32f,0.39f,0.105f), Triple(0.68f,0.46f,0.09f),
                        Triple(0.88f,0.55f,0.105f), Triple(0.12f,0.64f,0.10f), Triple(0.43f,0.62f,0.08f),
                        Triple(0.72f,0.70f,0.105f), Triple(0.02f,0.83f,0.085f), Triple(0.32f,0.86f,0.10f),
                        Triple(0.57f,0.90f,0.082f), Triple(0.84f,0.88f,0.09f)
                    )
                    val shades = listOf(Color(0xFFFFD83D), Color(0xFF4D9DE0), Color(0xFFE94B55), Color(0xFF62B85A))
                    places.forEachIndexed { i, p ->
                        drawPixelSprite(sprites[i % sprites.size], size.width*p.first, size.height*p.second, short*p.third/10f, shades[i % shades.size].copy(alpha=0.23f))
                    }
                    val step=24.dp.toPx()
                    for (x in 0..(size.width/step).toInt()) drawLine(Color(0xFF7895B8).copy(alpha=0.025f), Offset(x*step,0f), Offset(x*step,size.height), 0.6.dp.toPx())
                    for (y in 0..(size.height/step).toInt()) drawLine(Color(0xFF7895B8).copy(alpha=0.025f), Offset(0f,y*step), Offset(size.width,y*step), 0.6.dp.toPx())
                    // Small, quiet corner mark; not a claim of ownership over Pokémon IP.
                    drawContext.canvas.nativeCanvas.drawText("©", size.width-18.dp.toPx(), size.height-12.dp.toPx(), android.graphics.Paint().apply {
                        color = android.graphics.Color.argb(75, 190, 205, 225)
                        textSize = 10.dp.toPx()
                        isAntiAlias = true
                    })
                }
                "pikachu" -> {
                    val pikachu=listOf("....Y...Y....","...YY...YY...","...YY...YY...","..YYYYYYYYY..",".YYYYYYYYYYY.",".YBYYYYYYYBY.",".YYYYYYYYYYY.","..YYYYYYYYY..","...YYYYYYY....","....YYYYY.....","...YY.YY......","..YY...YY.....")
                    drawPixelSprite(pikachu,size.width*0.60f,size.height*0.10f,short*0.032f,Color(0xFFFFD928).copy(alpha=0.24f))
                    drawCircle(Color(0xFFE94B4B).copy(alpha=0.18f),short*0.07f,Offset(size.width*0.70f,size.height*0.31f))
                    drawCircle(Color(0xFFE94B4B).copy(alpha=0.18f),short*0.07f,Offset(size.width*0.88f,size.height*0.31f))
                    val bolt=Path().apply { moveTo(size.width*0.12f,size.height*0.12f); lineTo(size.width*0.22f,size.height*0.12f); lineTo(size.width*0.16f,size.height*0.25f); lineTo(size.width*0.25f,size.height*0.25f); lineTo(size.width*0.08f,size.height*0.48f); lineTo(size.width*0.13f,size.height*0.30f); lineTo(size.width*0.05f,size.height*0.30f); close() }
                    drawPath(bolt,Color(0xFFFFD928).copy(alpha=0.22f))
                    drawCircle(Color(0xFFFFD928).copy(alpha=0.10f),short*0.34f,Offset(size.width*0.84f,size.height*0.78f),style=Stroke(2.dp.toPx()))
                }
                "safari" -> {
                    val tree=if(isLight) Color(0xFF557B3D) else Color(0xFF8DA66A)
                    val leaves=if(isLight) Color(0xFF789653) else Color(0xFF536F43)
                    val soil=if(isLight) Color(0xFFB58B5B) else Color(0xFF806345)
                    val water=if(isLight) Color(0xFF77AFA5) else Color(0xFF3D7770)
                    drawCircle(leaves.copy(alpha=0.24f),short*0.30f,Offset(size.width*0.12f,size.height*0.16f))
                    drawCircle(tree.copy(alpha=0.20f),short*0.34f,Offset(size.width*0.92f,size.height*0.28f))
                    drawCircle(leaves.copy(alpha=0.18f),short*0.25f,Offset(size.width*0.75f,size.height*0.66f))
                    drawRect(soil.copy(alpha=0.13f),Offset(0f,size.height*0.72f),Size(size.width,size.height*0.28f))
                    drawOval(water.copy(alpha=0.20f),Offset(size.width*0.30f,size.height*0.72f),Size(size.width*0.52f,size.height*0.17f))
                    listOf(0.08f,0.30f,0.66f,0.90f).forEach { x ->
                        drawRect(soil.copy(alpha=0.20f),Offset(size.width*x,size.height*0.23f),Size(short*0.025f,short*0.25f))
                        drawCircle(tree.copy(alpha=0.18f),short*0.11f,Offset(size.width*x+short*0.012f,size.height*0.20f))
                    }
                    for (i in 0..22) { val x=size.width*i/22f; drawLine(tree.copy(alpha=0.15f),Offset(x,size.height*0.92f),Offset(x+short*0.025f,size.height*0.82f),1.4.dp.toPx()) }
                }
                "gaming" -> {
                    val grid=if(isLight) Color(0xFF7951B8) else Color(0xFF9A72E8); val step=30.dp.toPx()
                    for(x in 0..(size.width/step).toInt()) drawLine(grid.copy(alpha=0.10f),Offset(x*step,0f),Offset(x*step,size.height),1.dp.toPx())
                    for(y in 0..(size.height/step).toInt()) drawLine(grid.copy(alpha=0.10f),Offset(0f,y*step),Offset(size.width,y*step),1.dp.toPx())
                    drawCircle(Color(0xFFB05CFF).copy(alpha=0.10f),short*0.55f,Offset(size.width*1.02f,size.height*0.08f),style=Stroke(2.dp.toPx()))
                    drawCircle(Color(0xFF40DDE4).copy(alpha=0.08f),short*0.38f,Offset(-size.width*0.10f,size.height*0.90f),style=Stroke(2.dp.toPx()))
                }
                "neon" -> {
                    val red=Color(0xFFFF1744); val blue=Color(0xFF00B8FF); val step=34.dp.toPx()
                    for(x in 0..(size.width/step).toInt()) drawLine(blue.copy(alpha=0.045f),Offset(x*step,0f),Offset(x*step,size.height),0.8.dp.toPx())
                    for(y in 0..(size.height/step).toInt()) drawLine(red.copy(alpha=0.035f),Offset(0f,y*step),Offset(size.width,y*step),0.8.dp.toPx())
                    drawCircle(red.copy(alpha=0.10f),short*0.58f,Offset(size.width*1.04f,size.height*0.08f),style=Stroke(2.4.dp.toPx()))
                    drawCircle(blue.copy(alpha=0.11f),short*0.46f,Offset(-size.width*0.12f,size.height*0.88f),style=Stroke(2.4.dp.toPx()))
                    drawCircle(red.copy(alpha=0.055f),short*0.24f,Offset(size.width*0.82f,size.height*0.66f),style=Stroke(1.2.dp.toPx()))
                }
                "pastel" -> {
                    val pink=if(isLight) Color(0xFFF2BBD2) else Color(0xFF79516A); val blue=if(isLight) Color(0xFFB9DDF3) else Color(0xFF465E78)
                    drawCircle(pink.copy(alpha=0.30f),short*0.48f,Offset(size.width*1.02f,size.height*0.05f))
                    drawCircle(blue.copy(alpha=0.27f),short*0.42f,Offset(-size.width*0.10f,size.height*0.88f))
                    drawCircle(Color.White.copy(alpha=if (isLight) 0.42f else 0.035f),short*0.18f,Offset(size.width*0.94f,size.height*0.72f))
                }
                else -> {
                    val upper=if(isLight) Color(0xFFD49A52) else Color(0xFF542B50); val lower=if(isLight) Color(0xFFB97855) else Color(0xFF38234F)
                    drawCircle(upper.copy(alpha=if (isLight) 0.22f else 0.56f),short*0.62f,Offset(size.width*1.04f,size.height*0.06f))
                    drawCircle(lower.copy(alpha=if (isLight) 0.18f else 0.48f),short*0.48f,Offset(-size.width*0.12f,size.height*0.86f))
                    drawCircle((if(isLight) Color(0xFFB77D38) else Color(0xFF21152F)).copy(alpha=0.20f),short*0.76f,Offset(size.width*0.98f,size.height*0.98f),style=Stroke(1.2.dp.toPx()))
                }
            }
        }
    }
}

private fun DrawScope.drawPixelSprite(pattern: List<String>, left: Float, top: Float, pixel: Float, tint: Color) {
    val colors=mapOf('Y' to Color(0xFFFFD83D),'B' to Color(0xFF4D9DE0),'R' to Color(0xFFE94B55),'G' to Color(0xFF62B85A),'W' to Color.White)
    pattern.forEachIndexed { row,line -> line.forEachIndexed { col,char ->
        if(char!='.') { val color=colors[char] ?: tint; drawRect(color.copy(alpha=tint.alpha),Offset(left+col*pixel,top+row*pixel),Size(pixel,pixel)) }
    } }
}
