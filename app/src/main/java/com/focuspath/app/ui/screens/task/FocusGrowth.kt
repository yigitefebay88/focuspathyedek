package com.focuspath.app.ui.screens.task

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val SoilColor = Color(0xFF3A2A1E)
private val SeedColor = Color(0xFF6B4A2F)
private val StemColor = Color(0xFF4E7A3A)
private val LeafColor = Color(0xFF5FA84A)
private val TrunkColor = Color(0xFF6B4A2F)
private val CanopyColor = Color(0xFF4E9A3E)

private data class SproutPalette(
    val trunkDark: Color,
    val trunkLight: Color,
    val foliageDark: Color,
    val foliageMid: Color,
    val foliageLight: Color,
    val fruit: Color,
    val conifer: Boolean
)

private val SproutPalettes = listOf(
    SproutPalette(
        trunkDark = Color(0xFF4A3524),
        trunkLight = Color(0xFF7C5B3C),
        foliageDark = Color(0xFF2C6329),
        foliageMid = Color(0xFF3F8A38),
        foliageLight = Color(0xFF6BB84E),
        fruit = Color(0xFFD9482F),
        conifer = false
    ),
    SproutPalette(
        trunkDark = Color(0xFF5C4130),
        trunkLight = Color(0xFF8E6C50),
        foliageDark = Color(0xFFD07E9E),
        foliageMid = Color(0xFFF0A6C0),
        foliageLight = Color(0xFFFFC9DC),
        fruit = Color(0xFFFFE3EE),
        conifer = false
    ),
    SproutPalette(
        trunkDark = Color(0xFF3B2A1C),
        trunkLight = Color(0xFF6B4A2F),
        foliageDark = Color(0xFF1E4A29),
        foliageMid = Color(0xFF2C6B38),
        foliageLight = Color(0xFF3F8A46),
        fruit = Color(0xFF8A5A2B),
        conifer = true
    )
)

private val WiltFoliage = Color(0xFF9A8F4A)

private data class BranchSeg(
    val level: Int,
    val x0: Float,
    val y0: Float,
    val x1: Float,
    val y1: Float,
    val width: Float
)

private data class FoliageCluster(
    val x: Float,
    val y: Float,
    val radius: Float,
    val tone: Int,
    val level: Int
)

private data class FlutterLeaf(
    val x: Float,
    val y: Float,
    val rx: Float,
    val ry: Float,
    val tone: Int
)

private data class Blossom(
    val x: Float,
    val y: Float,
    val radius: Float
)

private data class FoliageTier(
    val y: Float,
    val halfWidth: Float,
    val height: Float,
    val level: Int
)

private data class GrassBlade(
    val x: Float,
    val height: Float,
    val lean: Float
)

private data class SproutLayout(
    val branches: List<BranchSeg>,
    val clusters: List<FoliageCluster>,
    val leaves: List<FlutterLeaf>,
    val blossoms: List<Blossom>,
    val tiers: List<FoliageTier>,
    val grass: List<GrassBlade>
)

private fun levelRamp(growth: Float, level: Int): Float {
    val threshold = when (level) {
        1 -> 0.25f
        2 -> 0.5f
        else -> 0.75f
    }
    return ((growth - threshold) / 0.18f).coerceIn(0f, 1f)
}

private fun buildSproutLayout(species: Int): SproutLayout {
    val rnd = Random(species * 7919 + 13)
    val branches = ArrayList<BranchSeg>(32)
    val clusters = ArrayList<FoliageCluster>(44)
    val leaves = ArrayList<FlutterLeaf>(16)
    val blossoms = ArrayList<Blossom>(10)
    val tiers = ArrayList<FoliageTier>(4)
    val conifer = SproutPalettes[species].conifer
    val trunkTop = 0.40f

    fun grow(x: Float, y: Float, angle: Float, len: Float, level: Int, width: Float) {
        if (branches.size >= 30) return
        val ex = x + sin(angle) * len
        val ey = y + cos(angle) * len
        branches.add(BranchSeg(level, x, y, ex, ey, width))
        if (level >= 3) return
        val childLen = len * 0.7f
        val childWidth = width * 0.62f
        for (i in 0 until 2) {
            val sign = if (i == 0) -1f else 1f
            val delta = sign * (0.44f + rnd.nextFloat() * 0.26f)
            grow(ex, ey, (angle + delta).coerceIn(-1.15f, 1.15f), childLen, level + 1, childWidth)
        }
    }

    if (!conifer) {
        grow(0f, trunkTop, -0.52f, 0.30f, 1, 0.055f)
        grow(0f, trunkTop, 0.52f, 0.30f, 1, 0.055f)
    }

    if (conifer) {
        tiers.add(FoliageTier(0.26f, 0.30f, 0.28f, 1))
        tiers.add(FoliageTier(0.46f, 0.24f, 0.24f, 2))
        tiers.add(FoliageTier(0.64f, 0.17f, 0.22f, 3))
        repeat(6) {
            val t = tiers[rnd.nextInt(tiers.size)]
            blossoms.add(
                Blossom(
                    x = (rnd.nextFloat() - 0.5f) * t.halfWidth * 1.4f,
                    y = t.y + rnd.nextFloat() * t.height * 0.5f,
                    radius = 0.016f + rnd.nextFloat() * 0.006f
                )
            )
        }
    } else {
        branches.forEach { b ->
            if (b.level >= 2) {
                clusters.add(
                    FoliageCluster(
                        x = b.x1,
                        y = b.y1,
                        radius = 0.095f + rnd.nextFloat() * 0.035f,
                        tone = rnd.nextInt(3),
                        level = b.level
                    )
                )
            }
        }
        branches.forEach { b ->
            if (b.level == 1) {
                clusters.add(
                    FoliageCluster(
                        x = b.x0 + (b.x1 - b.x0) * 0.7f,
                        y = b.y0 + (b.y1 - b.y0) * 0.7f,
                        radius = 0.085f,
                        tone = 2,
                        level = 1
                    )
                )
            }
        }
        clusters.add(FoliageCluster(0f, trunkTop + 0.30f, 0.11f, 1, 3))
        clusters.sortWith(compareBy({ it.y }, { it.tone }))

        repeat(14) {
            val c = clusters[rnd.nextInt(clusters.size)]
            val a = rnd.nextFloat() * 6.2832f
            val d = c.radius * (0.9f + rnd.nextFloat() * 0.45f)
            leaves.add(
                FlutterLeaf(
                    x = c.x + cos(a) * d,
                    y = c.y + sin(a) * d,
                    rx = 0.028f + rnd.nextFloat() * 0.012f,
                    ry = 0.014f + rnd.nextFloat() * 0.006f,
                    tone = rnd.nextInt(3)
                )
            )
        }

        repeat(8) {
            val c = clusters[rnd.nextInt(clusters.size)]
            val a = rnd.nextFloat() * 6.2832f
            val d = c.radius * rnd.nextFloat() * 0.75f
            blossoms.add(
                Blossom(
                    x = c.x + cos(a) * d,
                    y = c.y + sin(a) * d,
                    radius = 0.016f + rnd.nextFloat() * 0.008f
                )
            )
        }
    }

    val grass = List(5) {
        GrassBlade(
            x = -0.24f + it * 0.12f + rnd.nextFloat() * 0.04f,
            height = 0.05f + rnd.nextFloat() * 0.04f,
            lean = (rnd.nextFloat() - 0.5f) * 0.04f
        )
    }

    return SproutLayout(branches, clusters, leaves, blossoms, tiers, grass)
}

@Composable
fun SessionSprout(
    progress: Float,
    running: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    wilt: Float = 0f,
    species: Int = 0
) {
    val p = progress.coerceIn(0f, 1f)
    val wiltAmount = wilt.coerceIn(0f, 1f)
    val growth = ((p - 0.15f) / 0.85f).coerceIn(0f, 1f)
    val speciesIndex = ((species % 3) + 3) % 3
    val palette = SproutPalettes[speciesIndex]
    val layout = remember(speciesIndex) { buildSproutLayout(speciesIndex) }
    val trunkPath = remember { Path() }
    val sway = rememberInfiniteTransition(label = "sproutSway").animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sway"
    )

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                rotationZ = sway.value * 2.2f * (if (running) 1f else 0f)
                transformOrigin = TransformOrigin(0.5f, 0.86f)
                alpha = 1f - wiltAmount * 0.55f
            }
    ) {
        val w = this.size.width
        val h = this.size.height
        val groundY = h * 0.86f
        val cx = w / 2f
        val treeH = h * (0.24f + 0.46f * growth) * (1f - wiltAmount * 0.35f)
        val wiltShift = wiltAmount * treeH * 0.12f

        drawOval(
            color = Color(0x33000000),
            topLeft = Offset(cx - w * 0.33f, groundY - h * 0.030f),
            size = Size(w * 0.66f, h * 0.062f)
        )
        drawOval(
            color = SoilColor,
            topLeft = Offset(cx - w * 0.30f, groundY - h * 0.045f),
            size = Size(w * 0.60f, h * 0.095f)
        )
        layout.grass.forEach { g ->
            val gx = cx + g.x * w
            drawLine(
                color = StemColor,
                start = Offset(gx, groundY + h * 0.005f),
                end = Offset(gx + g.lean * w, groundY - g.height * h),
                strokeWidth = w * 0.012f,
                cap = StrokeCap.Round
            )
        }

        if (p < 0.15f) {
            drawOval(
                color = SeedColor,
                topLeft = Offset(cx - w * 0.05f, groundY - h * 0.10f),
                size = Size(w * 0.10f, h * 0.09f)
            )
            return@Canvas
        }

        val trunkTopY = groundY - 0.40f * treeH
        val baseHalf = treeH * 0.075f
        val topHalf = treeH * 0.042f

        trunkPath.reset()
        trunkPath.moveTo(cx - baseHalf * 1.55f, groundY)
        trunkPath.lineTo(cx - baseHalf, groundY - treeH * 0.055f)
        trunkPath.lineTo(cx - topHalf, trunkTopY)
        trunkPath.lineTo(cx + topHalf, trunkTopY)
        trunkPath.lineTo(cx + baseHalf, groundY - treeH * 0.055f)
        trunkPath.lineTo(cx + baseHalf * 1.55f, groundY)
        trunkPath.close()
        drawPath(path = trunkPath, color = palette.trunkDark)

        trunkPath.reset()
        trunkPath.moveTo(cx - baseHalf * 1.45f, groundY)
        trunkPath.lineTo(cx - baseHalf * 0.95f, groundY - treeH * 0.055f)
        trunkPath.lineTo(cx - topHalf * 0.95f, trunkTopY)
        trunkPath.lineTo(cx - topHalf * 0.05f, trunkTopY)
        trunkPath.lineTo(cx - baseHalf * 0.10f, groundY - treeH * 0.055f)
        trunkPath.lineTo(cx - baseHalf * 0.25f, groundY)
        trunkPath.close()
        drawPath(path = trunkPath, color = palette.trunkLight)

        val branchColor = lerp(palette.trunkDark, palette.trunkLight, 0.35f)
        layout.branches.forEach { seg ->
            val ramp = levelRamp(growth, seg.level)
            if (ramp <= 0f) return@forEach
            val droop = wiltAmount * 0.30f * seg.level
            val dc = cos(droop)
            val ds = sin(droop)
            val dx = (seg.x1 - seg.x0) * treeH * ramp
            val dy = -(seg.y1 - seg.y0) * treeH * ramp
            val sx = cx + seg.x0 * treeH
            val sy = groundY - seg.y0 * treeH
            drawLine(
                color = if (seg.level == 1) palette.trunkDark else branchColor,
                start = Offset(sx, sy),
                end = Offset(sx + dx * dc - dy * ds, sy + dx * ds + dy * dc),
                strokeWidth = seg.width * treeH * (0.55f + 0.45f * ramp),
                cap = StrokeCap.Round
            )
        }

        layout.tiers.forEach { tier ->
            val ramp = levelRamp(growth, tier.level)
            if (ramp <= 0f) return@forEach
            trunkPath.reset()
            trunkPath.moveTo(cx, groundY - (tier.y + tier.height) * treeH)
            trunkPath.lineTo(cx - tier.halfWidth * treeH * ramp, groundY - tier.y * treeH)
            trunkPath.lineTo(cx + tier.halfWidth * treeH * ramp, groundY - tier.y * treeH)
            trunkPath.close()
            drawPath(path = trunkPath, color = lerp(palette.foliageDark, WiltFoliage, wiltAmount * 0.7f))
        }

        val crownShrink = 1f - wiltAmount * 0.18f
        val crownSpread = 1f - wiltAmount * 0.15f
        layout.clusters.forEach { cl ->
            val ramp = levelRamp(growth, cl.level)
            if (ramp <= 0f) return@forEach
            val cr = cl.radius * treeH * (0.55f + 0.45f * growth) * crownShrink * ramp
            val px = cx + cl.x * treeH * crownSpread
            val py = groundY - cl.y * treeH + wiltShift * cl.y
            val base = when (cl.tone) {
                0 -> palette.foliageDark
                1 -> palette.foliageMid
                else -> palette.foliageLight
            }
            val col = lerp(base, WiltFoliage, wiltAmount * 0.7f)
            drawCircle(color = col, radius = cr, center = Offset(px, py))
            drawCircle(
                color = lerp(col, Color.White, 0.22f),
                radius = cr * 0.42f,
                center = Offset(px - cr * 0.30f, py - cr * 0.32f)
            )
        }

        layout.leaves.forEach { lf ->
            val ramp = levelRamp(growth, 2)
            if (ramp <= 0f) return@forEach
            val px = cx + lf.x * treeH * crownSpread
            val py = groundY - lf.y * treeH + wiltShift * lf.y
            val base = when (lf.tone) {
                0 -> palette.foliageDark
                1 -> palette.foliageMid
                else -> palette.foliageLight
            }
            drawOval(
                color = lerp(base, WiltFoliage, wiltAmount * 0.7f),
                topLeft = Offset(px - lf.rx * treeH * ramp, py - lf.ry * treeH * ramp),
                size = Size(lf.rx * treeH * 2f * ramp, lf.ry * treeH * 2f * ramp)
            )
        }

        if (growth > 0.9f) {
            val bloomRamp = ((growth - 0.9f) / 0.1f).coerceIn(0f, 1f)
            layout.blossoms.forEach { b ->
                val px = cx + b.x * treeH * crownSpread
                val py = groundY - b.y * treeH + wiltShift * b.y
                drawCircle(
                    color = accent.copy(alpha = 0.35f * bloomRamp),
                    radius = b.radius * treeH * 2.2f,
                    center = Offset(px, py)
                )
                drawCircle(
                    color = palette.fruit,
                    radius = b.radius * treeH * bloomRamp,
                    center = Offset(px, py)
                )
            }
        }
    }
}

@Composable
fun FocusRobot(
    running: Boolean,
    progress: Float,
    accent: Color,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    celebrating: Boolean = false
) {
    val p = progress.coerceIn(0f, 1f)
    val bob by rememberInfiniteTransition(label = "robotBob").animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(if (celebrating) 420 else 1600, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bob"
    )
    val blink by rememberInfiniteTransition(label = "robotBlink").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3400, easing = androidx.compose.animation.core.LinearEasing)),
        label = "blink"
    )
    val sparkle by rememberInfiniteTransition(label = "robotSparkle").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sparkle"
    )
    val bobAmount = if (running || celebrating) bob else 0f
    val eyesClosed = (!running && !celebrating) || (!celebrating && blink > 0.94f)

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val shell = Color(0xFFF2F4F6)
        val shellShade = Color(0xFFD3D9DF)
        val screen = Color(0xFF16233A)
        val bobY = bobAmount * h * (if (celebrating) 0.045f else 0.018f)

        val headW = w * 0.56f
        val headH = h * 0.36f
        val headTop = h * 0.18f + bobY
        val headLeft = cx - headW / 2f

        val antennaDx = headW * 0.26f
        listOf(-antennaDx, antennaDx).forEach { dx ->
            drawLine(
                color = shellShade,
                start = Offset(cx + dx, headTop + h * 0.01f),
                end = Offset(cx + dx * 1.18f, headTop - h * 0.10f),
                strokeWidth = w * 0.022f,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = if (running || celebrating) accent else accent.copy(alpha = 0.45f),
                radius = w * 0.036f,
                center = Offset(cx + dx * 1.18f, headTop - h * 0.11f)
            )
        }

        drawRoundRect(
            color = shell,
            topLeft = Offset(headLeft, headTop),
            size = Size(headW, headH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.13f, w * 0.13f)
        )
        drawRoundRect(
            color = shellShade.copy(alpha = 0.55f),
            topLeft = Offset(headLeft, headTop + headH * 0.72f),
            size = Size(headW, headH * 0.28f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.13f, w * 0.13f)
        )

        val screenW = headW * 0.78f
        val screenH = headH * 0.70f
        drawRoundRect(
            color = screen,
            topLeft = Offset(cx - screenW / 2f, headTop + headH * 0.15f),
            size = Size(screenW, screenH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.09f, w * 0.09f)
        )

        val eyeY = headTop + headH * 0.44f
        val eyeDx = screenW * 0.22f
        if (celebrating) {
            listOf(-eyeDx, eyeDx).forEach { dx ->
                drawArc(
                    color = accent,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx + dx - w * 0.050f, eyeY - w * 0.030f),
                    size = Size(w * 0.100f, w * 0.075f),
                    style = Stroke(width = w * 0.026f, cap = StrokeCap.Round)
                )
            }
        } else if (eyesClosed) {
            listOf(-eyeDx, eyeDx).forEach { dx ->
                drawLine(
                    color = accent.copy(alpha = 0.85f),
                    start = Offset(cx + dx - w * 0.045f, eyeY),
                    end = Offset(cx + dx + w * 0.045f, eyeY),
                    strokeWidth = w * 0.026f,
                    cap = StrokeCap.Round
                )
            }
        } else {
            listOf(-eyeDx, eyeDx).forEach { dx ->
                drawCircle(
                    color = accent.copy(alpha = 0.22f),
                    radius = w * 0.075f,
                    center = Offset(cx + dx, eyeY)
                )
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(cx + dx - w * 0.040f, eyeY - w * 0.048f),
                    size = Size(w * 0.080f, w * 0.096f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.040f, w * 0.040f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.9f),
                    radius = w * 0.016f,
                    center = Offset(cx + dx + w * 0.014f, eyeY - h * 0.014f)
                )
            }
        }

        val mouthY = eyeY + headH * 0.20f
        if (celebrating) {
            drawArc(
                color = accent,
                startAngle = 10f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.090f, mouthY - w * 0.070f),
                size = Size(w * 0.180f, w * 0.140f),
                style = Stroke(width = w * 0.026f, cap = StrokeCap.Round)
            )
        } else {
            drawArc(
                color = accent.copy(alpha = if (eyesClosed) 0.45f else 0.95f),
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.075f, mouthY - w * 0.055f),
                size = Size(w * 0.150f, w * 0.110f),
                style = Stroke(width = w * 0.022f, cap = StrokeCap.Round)
            )
        }

        val bodyTop = headTop + headH + h * 0.02f
        val bodyW = w * 0.48f
        val bodyH = h * 0.28f
        drawRoundRect(
            color = shell,
            topLeft = Offset(cx - bodyW / 2f, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.09f, w * 0.09f)
        )

        val panelW = bodyW * 0.46f
        val panelH = bodyH * 0.52f
        val panelLeft = cx - panelW / 2f
        val panelTop = bodyTop + bodyH * 0.12f
        drawRoundRect(
            color = screen,
            topLeft = Offset(panelLeft, panelTop),
            size = Size(panelW, panelH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.05f, w * 0.05f)
        )

        val fLeft = cx - panelW * 0.22f
        val fTop = panelTop + panelH * 0.22f
        val fH = panelH * 0.56f
        val fStroke = w * 0.020f
        drawLine(
            color = accent,
            start = Offset(fLeft, fTop),
            end = Offset(fLeft, fTop + fH),
            strokeWidth = fStroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = accent,
            start = Offset(fLeft, fTop),
            end = Offset(fLeft + panelW * 0.30f, fTop),
            strokeWidth = fStroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = accent,
            start = Offset(fLeft, fTop + fH * 0.46f),
            end = Offset(fLeft + panelW * 0.22f, fTop + fH * 0.46f),
            strokeWidth = fStroke,
            cap = StrokeCap.Round
        )

        val chargeW = bodyW * 0.62f
        val chargeH = h * 0.030f
        val chargeLeft = cx - chargeW / 2f
        val chargeTop = bodyTop + bodyH * 0.76f
        drawRoundRect(
            color = shellShade,
            topLeft = Offset(chargeLeft, chargeTop),
            size = Size(chargeW, chargeH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(chargeH / 2f, chargeH / 2f)
        )
        if (p > 0.01f) {
            drawRoundRect(
                color = accent,
                topLeft = Offset(chargeLeft, chargeTop),
                size = Size(chargeW * p, chargeH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(chargeH / 2f, chargeH / 2f)
            )
        }

        val armW = w * 0.075f
        val armH = bodyH * 0.62f
        listOf(-1f, 1f).forEach { side ->
            val armLeft = if (side < 0) cx - bodyW / 2f - armW * 0.55f else cx + bodyW / 2f - armW * 0.45f
            if (celebrating) {
                val pivotX = if (side < 0) armLeft + armW / 2f else armLeft + armW / 2f
                val pivotY = bodyTop + bodyH * 0.16f + armH * 0.5f
                val liftX = pivotX + side * armW * 1.6f
                val liftY = pivotY - armH * 0.95f
                drawLine(
                    color = shell,
                    start = Offset(pivotX, pivotY),
                    end = Offset(liftX, liftY),
                    strokeWidth = armW,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = accent,
                    radius = w * 0.024f,
                    center = Offset(liftX, liftY)
                )
            } else {
                drawRoundRect(
                    color = shell,
                    topLeft = Offset(armLeft, bodyTop + bodyH * 0.16f),
                    size = Size(armW, armH),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(armW / 2f, armW / 2f)
                )
                drawCircle(
                    color = accent.copy(alpha = if (running) 0.9f else 0.4f),
                    radius = w * 0.020f,
                    center = Offset(armLeft + armW / 2f, bodyTop + bodyH * 0.16f + armH * 0.5f)
                )
            }
        }

        val footW = bodyW * 0.30f
        val footH = h * 0.045f
        listOf(-1f, 1f).forEach { side ->
            val footLeft = if (side < 0) cx - bodyW * 0.34f else cx + bodyW * 0.04f
            drawRoundRect(
                color = shellShade,
                topLeft = Offset(footLeft, bodyTop + bodyH + h * 0.012f),
                size = Size(footW, footH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(footH / 2f, footH / 2f)
            )
        }

        if (celebrating) {
            val s = 0.55f + 0.45f * sparkle
            listOf(
                Offset(cx - headW * 0.72f, headTop + h * 0.02f),
                Offset(cx + headW * 0.74f, headTop + h * 0.06f),
                Offset(cx - headW * 0.62f, headTop - h * 0.10f),
                Offset(cx + headW * 0.66f, headTop - h * 0.06f)
            ).forEach { c ->
                drawCircle(
                    color = accent.copy(alpha = 0.85f * s),
                    radius = w * 0.022f * s,
                    center = c
                )
            }
        }

        if (!running && !celebrating) {
            val zAlpha = 0.45f + 0.35f * ((bob + 1f) / 2f)
            drawCircle(
                color = accent.copy(alpha = zAlpha),
                radius = w * 0.022f,
                center = Offset(cx + headW * 0.62f, headTop - h * 0.02f)
            )
            drawCircle(
                color = accent.copy(alpha = zAlpha * 0.7f),
                radius = w * 0.016f,
                center = Offset(cx + headW * 0.78f, headTop - h * 0.09f)
            )
        }
    }
}
