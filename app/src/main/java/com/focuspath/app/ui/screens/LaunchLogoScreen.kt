package com.focuspath.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focuspath.app.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class Spark(
    val angleDeg: Float,
    val startRadius: Float,
    val dotSize: Float,
    val delay: Float
)

@Composable
fun LaunchLogoScreen(glowColor: Color, onFinished: () -> Unit) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    val enter = remember { Animatable(0f) }
    val arc = remember { Animatable(0f) }
    val sparks = remember { Animatable(0f) }
    val textProgress = remember { Animatable(0f) }
    val shine = remember { Animatable(-1f) }
    val screenAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch { enter.animateTo(1f, tween(760, easing = FastOutSlowInEasing)) }
        launch { arc.animateTo(1f, tween(1900, easing = FastOutSlowInEasing)) }
        launch { sparks.animateTo(1f, tween(1700, easing = LinearEasing)) }
        launch {
            delay(340)
            textProgress.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        }
        launch {
            delay(820)
            repeat(2) {
                shine.snapTo(-1f)
                shine.animateTo(2f, tween(880, easing = FastOutSlowInEasing))
            }
        }
        delay(2300)
        launch { exitScale.animateTo(1.06f, tween(420, easing = FastOutSlowInEasing)) }
        screenAlpha.animateTo(0f, tween(420))
        currentOnFinished()
    }

    val infinite = rememberInfiniteTransition(label = "launchGlow")
    val glowScale by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glowScale"
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.30f,
        targetValue = 0.62f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glowAlpha"
    )
    val ripple by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing)),
        label = "ripple"
    )

    val sparkList = remember {
        val rnd = java.util.Random(7L)
        List(26) {
            Spark(
                angleDeg = rnd.nextFloat() * 360f,
                startRadius = 1.15f + rnd.nextFloat() * 0.55f,
                dotSize = 1.1f + rnd.nextFloat() * 1.7f,
                delay = rnd.nextFloat() * 0.45f
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = screenAlpha.value }
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A0F0D), Color(0xFF121212), Color(0xFF0A0F0D))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor.copy(alpha = 0.10f), Color.Transparent),
                    center = center,
                    radius = size.minDimension * 0.75f
                ),
                radius = size.minDimension * 0.75f
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                scaleX = exitScale.value
                scaleY = exitScale.value
            }
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(280.dp)) {
                Canvas(
                    modifier = Modifier
                        .size(280.dp)
                        .graphicsLayer {
                            scaleX = glowScale
                            scaleY = glowScale
                            alpha = glowAlpha * enter.value
                        }
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glowColor.copy(alpha = 0.50f),
                                glowColor.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension / 2f
                        )
                    )
                }

                Canvas(
                    modifier = Modifier
                        .size(280.dp)
                        .graphicsLayer { alpha = enter.value }
                ) {
                    val base = size.minDimension / 2f
                    repeat(3) { i ->
                        val p = (ripple + i / 3f) % 1f
                        drawCircle(
                            color = glowColor.copy(alpha = (1f - p) * 0.30f),
                            radius = base * (0.30f + p * 0.62f),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }

                Canvas(
                    modifier = Modifier
                        .size(280.dp)
                        .graphicsLayer { alpha = enter.value }
                ) {
                    val r = 78.dp.toPx()
                    val topLeft = Offset(center.x - r, center.y - r)
                    val arcSize = Size(r * 2f, r * 2f)
                    drawArc(
                        color = glowColor.copy(alpha = 0.16f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(
                                glowColor.copy(alpha = 0.15f),
                                glowColor,
                                Color.White.copy(alpha = 0.9f),
                                glowColor,
                                glowColor.copy(alpha = 0.15f)
                            )
                        ),
                        startAngle = -90f,
                        sweepAngle = 360f * arc.value,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                    if (arc.value > 0.02f) {
                        val head = (-90f + 360f * arc.value) * PI.toFloat() / 180f
                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = 2.6.dp.toPx(),
                            center = Offset(
                                center.x + cos(head) * r,
                                center.y + sin(head) * r
                            )
                        )
                    }
                }

                Canvas(
                    modifier = Modifier
                        .size(280.dp)
                        .graphicsLayer { alpha = enter.value }
                ) {
                    val base = size.minDimension / 2f
                    sparkList.forEach { spark ->
                        val span = (1f - spark.delay).coerceAtLeast(0.01f)
                        val lp = ((sparks.value - spark.delay) / span).coerceIn(0f, 1f)
                        if (lp > 0f && lp < 1f) {
                            val radius = base * (spark.startRadius - (spark.startRadius - 0.45f) * lp)
                            val rad = spark.angleDeg * PI.toFloat() / 180f
                            drawCircle(
                                color = glowColor.copy(alpha = sin(PI.toFloat() * lp) * 0.55f),
                                radius = spark.dotSize.dp.toPx(),
                                center = Offset(
                                    center.x + cos(rad) * radius,
                                    center.y + sin(rad) * radius
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .graphicsLayer {
                            val s = 0.82f + 0.18f * enter.value
                            scaleX = s
                            scaleY = s
                            alpha = enter.value
                            rotationZ = -6f * (1f - enter.value)
                        }
                        .clip(RoundedCornerShape(28.dp))
                        .drawWithContent {
                            drawContent()
                            val p = shine.value
                            if (p > -1f && p < 2f) {
                                val w = size.width
                                val x = p * w
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.38f),
                                            Color.Transparent
                                        ),
                                        start = Offset(x - w * 0.4f, 0f),
                                        end = Offset(x, size.height)
                                    )
                                )
                            }
                            val bloom = sin(PI.toFloat() * enter.value.coerceIn(0f, 1f))
                            if (bloom > 0.01f) {
                                drawRect(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = bloom * 0.30f),
                                            Color.Transparent
                                        ),
                                        center = center,
                                        radius = size.minDimension * 0.75f
                                    )
                                )
                            }
                        }
                ) {
                    Image(
                        painter = painterResource(R.mipmap.ic_launcherr),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(Modifier.height(26.dp))

            Text(
                text = "FocusPath",
                color = Color.White,
                modifier = Modifier.graphicsLayer { alpha = textProgress.value },
                style = TextStyle(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (7f - 5f * textProgress.value).sp,
                    shadow = Shadow(glowColor.copy(alpha = 0.85f), blurRadius = 26f)
                )
            )
        }
    }
}
