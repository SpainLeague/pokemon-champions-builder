package com.spainleague.pokemonbuilder.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.FilterQuality
import coil.compose.rememberAsyncImagePainter
import androidx.compose.ui.layout.ContentScale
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
        "safari" -> Brush.verticalGradient(listOf(if (isLight) Color(0xFFDCE6C2) else Color(0xFF18251A), base, if (isLight) Color(0xFFE7D8B8) else Color(0xFF2B3020)))
        "pastel" -> Brush.linearGradient(listOf(if (isLight) Color(0xFFFFEAF2) else Color(0xFF302532), base, if (isLight) Color(0xFFE9F4FF) else Color(0xFF252A38)))
        else -> Brush.verticalGradient(listOf(base, base, base))
    })) {
        if (visualTheme == "pikachu") {
            Image(
                painter = rememberAsyncImagePainter(
                    model = "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSKo_uZ07P1qL5Ae5cLQdPtAyFbEDlhg-aH-2yjY5s1hw&s"
                ),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.High
            )
        }
        if (visualTheme != "minimal" && visualTheme != "pikachu") Canvas(Modifier.fillMaxSize()) {
            val short = size.minDimension
            when (visualTheme) {
                "safari" -> {
                    // Layered Safari landscape: distant hills, dense canopy, a winding pond and tall grass.
                    val canopy = if (isLight) Color(0xFF547B3D) else Color(0xFF78945D)
                    val deepLeaf = if (isLight) Color(0xFF385C32) else Color(0xFF405C3B)
                    val freshLeaf = if (isLight) Color(0xFF91A95A) else Color(0xFF617D49)
                    val trunk = if (isLight) Color(0xFF987044) else Color(0xFF76583D)
                    val earth = if (isLight) Color(0xFFC0A071) else Color(0xFF786044)
                    val pond = if (isLight) Color(0xFF70AAA4) else Color(0xFF397B78)
                    val sky = if (isLight) Color(0xFFB9D2B0) else Color(0xFF314A3B)
                    // Hazy distant clearing and rolling hills.
                    drawRect(sky.copy(alpha=0.16f), Offset(0f, size.height*0.30f), Size(size.width, size.height*0.42f))
                    val hills = Path().apply {
                        moveTo(0f, size.height*0.58f)
                        cubicTo(size.width*0.22f,size.height*0.39f,size.width*0.34f,size.height*0.57f,size.width*0.52f,size.height*0.48f)
                        cubicTo(size.width*0.72f,size.height*0.37f,size.width*0.82f,size.height*0.54f,size.width,size.height*0.43f)
                        lineTo(size.width,size.height*0.78f); lineTo(0f,size.height*0.78f); close()
                    }
                    drawPath(hills, freshLeaf.copy(alpha=0.15f))
                    // Tree trunks and broad overlapping crowns frame the scene.
                    listOf(0.04f,0.22f,0.78f,0.96f).forEachIndexed { i,x ->
                        val trunkW=short*(if(i%2==0) 0.055f else 0.038f)
                        drawRect(trunk.copy(alpha=0.22f), Offset(size.width*x, size.height*(0.12f+(i%2)*0.07f)), Size(trunkW,size.height*0.58f))
                        val cx=size.width*x+trunkW*0.5f
                        drawCircle(deepLeaf.copy(alpha=0.20f),short*(if(i%2==0) 0.24f else 0.19f),Offset(cx,size.height*0.13f))
                        drawCircle(canopy.copy(alpha=0.19f),short*0.20f,Offset(cx+short*0.10f,size.height*0.19f))
                        drawCircle(freshLeaf.copy(alpha=0.16f),short*0.16f,Offset(cx-short*0.09f,size.height*0.23f))
                    }
                    // Low foreground earth and a calm, curved water feature.
                    drawRect(earth.copy(alpha=0.14f),Offset(0f,size.height*0.76f),Size(size.width,size.height*0.24f))
                    val waterPath=Path().apply {
                        moveTo(size.width*0.28f,size.height*0.80f)
                        cubicTo(size.width*0.42f,size.height*0.68f,size.width*0.57f,size.height*0.91f,size.width*0.75f,size.height*0.77f)
                        cubicTo(size.width*0.83f,size.height*0.73f,size.width*0.87f,size.height*0.82f,size.width*0.92f,size.height*0.87f)
                        cubicTo(size.width*0.70f,size.height*0.99f,size.width*0.43f,size.height*0.91f,size.width*0.28f,size.height*0.80f)
                        close()
                    }
                    drawPath(waterPath,pond.copy(alpha=0.20f))
                    drawLine(Color.White.copy(alpha=0.10f),Offset(size.width*0.40f,size.height*0.81f),Offset(size.width*0.61f,size.height*0.82f),2.dp.toPx())
                    drawLine(Color.White.copy(alpha=0.08f),Offset(size.width*0.57f,size.height*0.86f),Offset(size.width*0.73f,size.height*0.84f),1.4.dp.toPx())
                    // Tall grass blades across the lower edge.
                    for(i in 0..34) {
                        val x=size.width*i/34f
                        val h=short*(0.045f+((i*7)%5)*0.012f)
                        drawLine(deepLeaf.copy(alpha=0.18f),Offset(x,size.height),Offset(x-short*0.018f,size.height-h),1.5.dp.toPx())
                        drawLine(canopy.copy(alpha=0.16f),Offset(x+short*0.012f,size.height),Offset(x+short*0.025f,size.height-h*0.72f),1.2.dp.toPx())
                    }
                    // A few soft foliage silhouettes in the foreground corners.
                    drawCircle(deepLeaf.copy(alpha=0.12f),short*0.23f,Offset(-short*0.06f,size.height*0.72f))
                    drawCircle(canopy.copy(alpha=0.12f),short*0.25f,Offset(size.width+short*0.07f,size.height*0.72f))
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
        Box(
            Modifier.fillMaxSize().background(
                if (isLight) Color.White.copy(alpha = 0.22f)
                else Color.Black.copy(alpha = 0.28f)
            )
        )
    }
}
