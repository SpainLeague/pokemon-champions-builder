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
import androidx.compose.ui.unit.dp

@Composable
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
                    val sprites = listOf(
                        listOf("...YY....", "..YYYY...", ".YBYYY...", "YYYYYYYY.", ".YYYYYY..", "..Y..Y...", ".Y....Y.."),
                        listOf("..GGG....", ".GGGGG...", "GGWGGGG..", "GGGGGGG..", ".GGGGG...", "..GGG....", ".G...G..."),
                        listOf("...RR....", "..RRRR...", ".RWWRR...", "RRRRRRR..", ".RRRRR...", "..R.R....", ".R...R..."),
                        listOf("..BBBB...", ".BBBBBB..", "BBWWBBB..", "BBBBBBBB.", ".BBBBBB..", "..B..B...")
                    )
                    val shades = listOf(Color(0xFFFFD83D), Color(0xFF4D9DE0), Color(0xFFE94B55), Color(0xFF62B85A))
                    val places = listOf(Triple(.04f,.12f,.18f), Triple(.68f,.25f,.15f), Triple(.18f,.66f,.16f), Triple(.72f,.78f,.20f), Triple(.47f,.43f,.11f))
                    places.forEachIndexed { i, p -> drawPixelSprite(sprites[i % sprites.size], size.width*p.first, size.height*p.second, short*p.third/9f, shades[i % shades.size].copy(alpha=.20f)) }
                    val step=22.dp.toPx()
                    for (x in 0..(size.width/step).toInt()) drawLine(Color(0xFF55799D).copy(alpha=.035f), Offset(x*step,0f), Offset(x*step,size.height), .7.dp.toPx())
                    for (y in 0..(size.height/step).toInt()) drawLine(Color(0xFF55799D).copy(alpha=.035f), Offset(0f,y*step), Offset(size.width,y*step), .7.dp.toPx())
                }
                "pikachu" -> {
                    val pikachu=listOf("....Y...Y....","...YY...YY...","...YY...YY...","..YYYYYYYYY..",".YYYYYYYYYYY.",".YBYYYYYYYBY.",".YYYYYYYYYYY.","..YYYYYYYYY..","...YYYYYYY....","....YYYYY.....","...YY.YY......","..YY...YY.....")
                    drawPixelSprite(pikachu,size.width*.60f,size.height*.10f,short*.032f,Color(0xFFFFD928).copy(alpha=.24f))
                    drawCircle(Color(0xFFE94B4B).copy(alpha=.18f),short*.07f,Offset(size.width*.70f,size.height*.31f))
                    drawCircle(Color(0xFFE94B4B).copy(alpha=.18f),short*.07f,Offset(size.width*.88f,size.height*.31f))
                    val bolt=Path().apply { moveTo(size.width*.12f,size.height*.12f); lineTo(size.width*.22f,size.height*.12f); lineTo(size.width*.16f,size.height*.25f); lineTo(size.width*.25f,size.height*.25f); lineTo(size.width*.08f,size.height*.48f); lineTo(size.width*.13f,size.height*.30f); lineTo(size.width*.05f,size.height*.30f); close() }
                    drawPath(bolt,Color(0xFFFFD928).copy(alpha=.22f))
                    drawCircle(Color(0xFFFFD928).copy(alpha=.10f),short*.34f,Offset(size.width*.84f,size.height*.78f),style=Stroke(2.dp.toPx()))
                }
                "safari" -> {
                    val tree=if(isLight) Color(0xFF557B3D) else Color(0xFF8DA66A)
                    val leaves=if(isLight) Color(0xFF789653) else Color(0xFF536F43)
                    val soil=if(isLight) Color(0xFFB58B5B) else Color(0xFF806345)
                    val water=if(isLight) Color(0xFF77AFA5) else Color(0xFF3D7770)
                    drawCircle(leaves.copy(alpha=.24f),short*.30f,Offset(size.width*.12f,size.height*.16f))
                    drawCircle(tree.copy(alpha=.20f),short*.34f,Offset(size.width*.92f,size.height*.28f))
                    drawCircle(leaves.copy(alpha=.18f),short*.25f,Offset(size.width*.75f,size.height*.66f))
                    drawRect(soil.copy(alpha=.13f),Offset(0f,size.height*.72f),Size(size.width,size.height*.28f))
                    drawOval(water.copy(alpha=.20f),Offset(size.width*.30f,size.height*.72f),Size(size.width*.52f,size.height*.17f))
                    listOf(.08f,.30f,.66f,.90f).forEach { x ->
                        drawRect(soil.copy(alpha=.20f),Offset(size.width*x,size.height*.23f),Size(short*.025f,short*.25f))
                        drawCircle(tree.copy(alpha=.18f),short*.11f,Offset(size.width*x+short*.012f,size.height*.20f))
                    }
                    for(i in 0..22) { val x=size.width*i/22f; drawLine(tree.copy(alpha=.15f),Offset(x,size.height*.92f),Offset(x+short*.025f,size.height*.82f),1.4.dp.toPx()) }
                }
                "gaming" -> {
                    val grid=if(isLight) Color(0xFF7951B8) else Color(0xFF9A72E8); val step=30.dp.toPx()
                    for(x in 0..(size.width/step).toInt()) drawLine(grid.copy(alpha=.10f),Offset(x*step,0f),Offset(x*step,size.height),1.dp.toPx())
                    for(y in 0..(size.height/step).toInt()) drawLine(grid.copy(alpha=.10f),Offset(0f,y*step),Offset(size.width,y*step),1.dp.toPx())
                    drawCircle(Color(0xFFB05CFF).copy(alpha=.10f),short*.55f,Offset(size.width*1.02f,size.height*.08f),style=Stroke(2.dp.toPx()))
                    drawCircle(Color(0xFF40DDE4).copy(alpha=.08f),short*.38f,Offset(-size.width*.10f,size.height*.90f),style=Stroke(2.dp.toPx()))
                }
                "neon" -> {
                    val red=Color(0xFFFF1744); val blue=Color(0xFF00B8FF); val step=34.dp.toPx()
                    for(x in 0..(size.width/step).toInt()) drawLine(blue.copy(alpha=.045f),Offset(x*step,0f),Offset(x*step,size.height),.8.dp.toPx())
                    for(y in 0..(size.height/step).toInt()) drawLine(red.copy(alpha=.035f),Offset(0f,y*step),Offset(size.width,y*step),.8.dp.toPx())
                    drawCircle(red.copy(alpha=.10f),short*.58f,Offset(size.width*1.04f,size.height*.08f),style=Stroke(2.4.dp.toPx()))
                    drawCircle(blue.copy(alpha=.11f),short*.46f,Offset(-size.width*.12f,size.height*.88f),style=Stroke(2.4.dp.toPx()))
                    drawCircle(red.copy(alpha=.055f),short*.24f,Offset(size.width*.82f,size.height*.66f),style=Stroke(1.2.dp.toPx()))
                }
                "pastel" -> {
                    val pink=if(isLight) Color(0xFFF2BBD2) else Color(0xFF79516A); val blue=if(isLight) Color(0xFFB9DDF3) else Color(0xFF465E78)
                    drawCircle(pink.copy(alpha=.30f),short*.48f,Offset(size.width*1.02f,size.height*.05f))
                    drawCircle(blue.copy(alpha=.27f),short*.42f,Offset(-size.width*.10f,size.height*.88f))
                    drawCircle(Color.White.copy(alpha=if (isLight) .42f else .035f),short*.18f,Offset(size.width*.94f,size.height*.72f))
                }
                else -> {
                    val upper=if(isLight) Color(0xFFD49A52) else Color(0xFF542B50); val lower=if(isLight) Color(0xFFB97855) else Color(0xFF38234F)
                    drawCircle(upper.copy(alpha=if (isLight) .22f else .56f),short*.62f,Offset(size.width*1.04f,size.height*.06f))
                    drawCircle(lower.copy(alpha=if (isLight) .18f else .48f),short*.48f,Offset(-size.width*.12f,size.height*.86f))
                    drawCircle((if(isLight) Color(0xFFB77D38) else Color(0xFF21152F)).copy(alpha=.20f),short*.76f,Offset(size.width*.98f,size.height*.98f),style=Stroke(1.2.dp.toPx()))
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
