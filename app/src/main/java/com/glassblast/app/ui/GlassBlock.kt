package com.glassblast.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassblast.app.model.CellObstacle
import com.glassblast.app.model.GlassColor
import kotlin.math.max

/* ============================================================================
   STAINED-GLASS BLOCK  —  gradient core, bevel facets, specular slash, bloom
   ============================================================================ */

@Composable
fun GlassBlock(
    color: GlassColor,
    modifier: Modifier = Modifier,
    isGhost: Boolean = false,
    isHighlightClear: Boolean = false,
    justPlaced: Boolean = false,
) {
    val material = GLASS_MATERIALS.getValue(color)
    val scale = remember { Animatable(1f) }

    LaunchedEffect(justPlaced) {
        if (justPlaced) {
            scale.snapTo(1f)
            scale.animateTo(
                targetValue = 1f,
                animationSpec = keyframes {
                    durationMillis = 190
                    0.72f at 0
                    1.07f at 123
                    1f at 190
                },
            )
        }
    }

    Canvas(
        modifier.fillMaxSize().graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        },
    ) {
        drawGlassBlock(material, isGhost, isHighlightClear)
    }
}

private fun DrawScope.drawGlassBlock(
    material: GlassMaterial,
    ghost: Boolean,
    highlight: Boolean,
) {
    val w = size.minDimension
    if (w <= 0f) return

    val alpha = if (ghost) 0.56f else 1f
    val radius = w * 0.22f
    val shape = Path().apply { addRoundRect(RoundRect(0f, 0f, w, w, radius, radius)) }

    // Luminous bloom around the facet
    val bloomRadius = w * if (highlight) 0.95f else 0.78f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                material.glow.copy(
                    alpha = material.glow.alpha * (if (highlight) 0.95f else 0.5f),
                ),
                Color.Transparent,
            ),
            center = Offset(w / 2f, w / 2f),
            radius = bloomRadius,
        ),
        radius = bloomRadius,
        center = Offset(w / 2f, w / 2f),
        alpha = alpha,
    )

    // Crystalline drop shadow
    drawRoundRect(
        color = Color.Black,
        alpha = 0.45f * alpha,
        topLeft = Offset(0f, w * 0.045f),
        size = Size(w, w),
        cornerRadius = CornerRadius(radius),
    )

    // Core gradient
    drawPath(
        path = shape,
        brush = Brush.linearGradient(
            colors = listOf(material.coreTop, material.coreMid, material.coreBottom),
            start = Offset(0f, 0f),
            end = Offset(w, w),
        ),
        alpha = alpha,
    )

    // Outer facet border
    drawPath(
        path = shape,
        color = if (highlight) Color(0xFFFFFDF0) else material.outerBorder,
        alpha = alpha,
        style = Stroke(width = max(1f, w * 0.036f)),
    )

    // Per-side crystal bevels
    band(0f, 0f, w, w * 0.16f) {
        drawPath(
            shape,
            material.topBevel,
            alpha = alpha,
            style = Stroke(width = max(1f, w * 0.058f)),
        )
    }
    band(0f, 0f, w * 0.13f, w) {
        drawPath(
            shape,
            material.leftBevel,
            alpha = alpha,
            style = Stroke(width = max(1f, w * 0.045f)),
        )
    }
    band(w * 0.87f, 0f, w, w) {
        drawPath(
            shape,
            material.rightBevel,
            alpha = alpha,
            style = Stroke(width = max(1f, w * 0.045f)),
        )
    }
    band(0f, w * 0.86f, w, w) {
        drawPath(
            shape,
            material.bottomBevel,
            alpha = alpha,
            style = Stroke(width = max(1f, w * 0.067f)),
        )
    }

    // Inner chamfered facet window
    val inset = w * 0.14f
    val innerSize = w - inset * 2
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(
                material.innerCoreCenter,
                material.innerCoreMid,
                material.innerCoreEdge,
            ),
            center = Offset(inset + innerSize * 0.32f, inset + innerSize * 0.30f),
            radius = innerSize * 0.72f,
        ),
        topLeft = Offset(inset, inset),
        size = Size(innerSize, innerSize),
        cornerRadius = CornerRadius(innerSize * 0.18f),
        alpha = alpha,
    )

    // Diagonal glossy specular slash
    clipPath(shape) {
        withTransform({ rotate(-28f, pivot = Offset(w * 0.5f, w * 0.18f)) }) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xA3FFFFFF),
                        Color(0x2EFFFFFF),
                        Color(0x00FFFFFF),
                    ),
                    start = Offset(0f, -w * 0.30f),
                    end = Offset(0f, w * 0.50f),
                ),
                topLeft = Offset(-w * 0.18f, -w * 0.28f),
                size = Size(w * 1.35f, w * 0.78f),
                alpha = alpha,
            )
        }
    }

    // Crisp top-left specular glint
    drawOval(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xF2FFFFFF), Color(0x40FFFFFF)),
            start = Offset(w * 0.14f, 0f),
            end = Offset(w * 0.44f, 0f),
        ),
        topLeft = Offset(w * 0.14f, w * 0.12f),
        size = Size(w * 0.30f, w * 0.16f),
        alpha = alpha,
    )

    // Bottom rim caustic bounce light
    drawOval(
        color = material.topBevel,
        alpha = 0.6f * alpha,
        topLeft = Offset(w * 0.42f, w * 0.80f),
        size = Size(w * 0.44f, w * 0.10f),
    )

    if (highlight) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x7AFFFFFF), Color(0x2EFFF0A0), Color.Transparent),
                center = Offset(w / 2f, w / 2f),
                radius = w * 0.62f,
            ),
            radius = w * 0.62f,
            center = Offset(w / 2f, w / 2f),
        )
    }
}

private fun DrawScope.band(l: Float, t: Float, r: Float, b: Float, block: DrawScope.() -> Unit) {
    clipPath(Path().apply { addRect(Rect(l, t, r, b)) }) {
        block()
    }
}

/* ============================================================================
   WILD RAINBOW PRISM BOMB
   ============================================================================ */

@Composable
fun RainbowBombTile(
    modifier: Modifier = Modifier,
    isGhost: Boolean = false,
) {
    val shape = RoundedCornerShape(26)
    val star = remember {
        PathParser().parsePathString(
            "M12 2 L14.5 9.5 L22 12 L14.5 14.5 L12 22 L9.5 14.5 L2 12 L9.5 9.5 Z",
        ).toPath()
    }

    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer { alpha = if (isGhost) 0.65f else 1f }
            .drawBehind {
                val radius = size.minDimension * 0.74f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x8CFFFFFF), Color(0x59FBBF24), Color.Transparent),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = radius,
                    ),
                    radius = radius,
                    center = Offset(size.width / 2f, size.height / 2f),
                )
            }
            .clip(shape)
            .background(
                Brush.sweepGradient(
                    listOf(
                        Color(0xFFFF1F4B),
                        Color(0xFFFFAE00),
                        Color(0xFF00E676),
                        Color(0xFF00E5FF),
                        Color(0xFF2979FF),
                        Color(0xFFD500F9),
                        Color(0xFFFF1F4B),
                    ),
                ),
                shape,
            )
            .border(2.dp, Color.White, shape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxSize(0.58f)
                .clip(RoundedCornerShape(50))
                .background(Color(0xBF0F172A), RoundedCornerShape(50))
                .border(1.dp, Color(0xCCFFFFFF), RoundedCornerShape(50)),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize(0.78f)) {
                val scale = size.minDimension / 24f
                withTransform({ scale(scale, scale, pivot = Offset.Zero) }) {
                    drawPath(star, Color(0xFFFFFDF0))
                }
            }
        }
    }
}

/* ============================================================================
   ORNATE CRYSTAL BOTTLE
   ============================================================================ */

private class BottleGeometry {
    val cap: Path = parse("M19 4 L29 4 L27.5 9.5 L20.5 9.5 Z")
    val collar: Path = parse(
        "M19 9h10a2 2 0 0 1 2 2v0a2 2 0 0 1-2 2H19a2 2 0 0 1-2-2v0a2 2 0 0 1 2-2z",
    )
    val neck: Path = parse("M19.5 13 L28.5 13 L29.5 18 L18.5 18 Z")
    val body: Path = parse(
        "M18.5 18 C13 20 10 25.5 10 32 C10 38.5 14 43 24 43 C34 43 38 38.5 38 32 " +
            "C38 25.5 35 20 29.5 18 Z",
    )
    val innerGlass: Path = parse(
        "M19.5 19.5 C15 21.5 12.5 26 12.5 31.8 C12.5 36.8 15.8 40.5 24 40.5 " +
            "C32.2 40.5 35.5 36.8 35.5 31.8",
    )
    val specular: Path = parse("M15.5 23.5 C14 27 14 32 15.8 35.8")
    val star: Path = parse(
        "M24 27.5 L25.6 31.4 L29.5 33 L25.6 34.6 L24 38.5 L22.4 34.6 L18.5 33 L22.4 31.4 Z",
    )

    private fun parse(data: String): Path = PathParser().parsePathString(data).toPath()
}

@Composable
fun GlassBottleToken(
    color: GlassColor,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    iceLocked: Boolean = false,
    isHighlightClear: Boolean = false,
) {
    val material = GLASS_MATERIALS.getValue(color)
    val geometry = remember(color) { BottleGeometry() }
    val transition = rememberInfiniteTransition(label = "bottle")
    val bob = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2600,
                easing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f),
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bob",
    )

    val phase = if (compact) 0.5f else bob.value

    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(
            Modifier
                .fillMaxSize(0.88f)
                .graphicsLayer {
                    rotationZ = -2f + 4f * phase
                    translationY = -3.dp.toPx() * phase
                },
        ) {
            drawBottle(material, geometry, isHighlightClear)
        }

        // Frozen casing overlay: one hit thaws the bottle before it can be harvested
        if (iceLocked) {
            Box(
                Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(22))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0x85A5F3FC),
                                Color(0x4038BDF8),
                                Color(0x8FE0F2FE),
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(1f, 1f),
                        ),
                    )
                    .border(2.dp, Color(0xFFA5F3FC), RoundedCornerShape(22)),
            ) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp)
                        .clip(RoundedCornerShape(4))
                        .background(Color(0xD9062B45), RoundedCornerShape(4))
                        .padding(horizontal = 4.dp),
                ) {
                    Text(
                        "ICE",
                        style = TextStyle(
                            fontFamily = MonoFont,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFA5F3FC),
                        ),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawBottle(
    material: GlassMaterial,
    geometry: BottleGeometry,
    highlight: Boolean,
) {
    val w = size.minDimension
    if (w <= 0f) return
    val scale = w / 48f

    // Blade glow / drop shadow around the whole bottle
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                material.glow.copy(alpha = if (highlight) 0.85f else 0.45f),
                Color.Transparent,
            ),
            center = Offset(w / 2f, w / 2f),
            radius = w * 0.55f,
        ),
        radius = w * 0.55f,
        center = Offset(w / 2f, w / 2f),
    )

    withTransform({ scale(scale, scale, pivot = Offset.Zero) }) {
        val bodyBrush = Brush.linearGradient(
            colors = listOf(
                material.topBevel.copy(alpha = 0.95f),
                material.bottleLiquid.copy(alpha = 0.98f),
                material.outerBorder,
            ),
            start = Offset(0f, 0f),
            end = Offset(48f, 48f),
        )
        val glassBrush = Brush.linearGradient(
            colors = listOf(
                Color(0xE0FFFFFF),
                Color(0x1FFFFFFF),
                Color(0x59FFFFFF),
            ),
            start = Offset(0f, 0f),
            end = Offset(0f, 44f),
        )

        drawPath(geometry.cap, material.bottleCap)
        drawPath(
            geometry.cap,
            material.outerBorder,
            style = Stroke(width = 1.5f, join = StrokeJoin.Round),
        )

        drawPath(geometry.collar, material.topBevel)
        drawPath(
            geometry.collar,
            material.outerBorder,
            style = Stroke(width = 1.4f, join = StrokeJoin.Round),
        )

        drawPath(geometry.neck, bodyBrush)
        drawPath(
            geometry.neck,
            material.outerBorder,
            style = Stroke(width = 1.6f, join = StrokeJoin.Round),
        )

        drawPath(geometry.body, bodyBrush)
        drawPath(
            geometry.body,
            material.outerBorder,
            style = Stroke(width = 2f, join = StrokeJoin.Round),
        )

        drawOval(
            color = material.topBevel,
            alpha = 0.72f,
            topLeft = Offset(24f - 10f, 24.5f - 2.6f),
            size = Size(20f, 5.2f),
        )

        drawPath(
            geometry.innerGlass,
            glassBrush,
            style = Stroke(width = 2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawPath(
            geometry.specular,
            Color(0xEBFFFFFF),
            style = Stroke(width = 2.4f, cap = StrokeCap.Round),
        )
        drawPath(geometry.star, Color(0xC7FFFFFF))
    }
}

/* ============================================================================
   MODE OBSTACLES — obsidian pillars, crystal seals, bonus-time stopwatches
   ============================================================================ */

private class StopwatchGeometry {
    val face: Path = PathParser()
        .parsePathString("M7.5 19a10.5 10.5 0 1 0 21 0a10.5 10.5 0 1 0-21 0")
        .toPath()
    val crown: Path = PathParser()
        .parsePathString(
            "M16.2 4.5h3.6a1.2 1.2 0 0 1 1.2 1.2v0.8a1.2 1.2 0 0 1-1.2 1.2h-3.6" +
                "a1.2 1.2 0 0 1-1.2-1.2v-0.8a1.2 1.2 0 0 1 1.2-1.2z",
        )
        .toPath()
    val handLong: Path = PathParser().parsePathString("M18 19 L18 13").toPath()
    val handShort: Path = PathParser().parsePathString("M18 19 L22.5 21.5").toPath()
}

private class SealGeometry {
    val shield: Path = PathParser()
        .parsePathString("M20 7 L31 12 L29 24 C28 29 24 33 20 35 C16 33 12 29 11 24 L9 12 Z")
        .toPath()
    val cracks: Path = PathParser()
        .parsePathString("M12 10 L20 19 L16 26 L26 32 M27 11 L20 19")
        .toPath()
    val lockRing: Path = PathParser()
        .parsePathString("M15.5 20a4.5 4.5 0 1 0 9 0a4.5 4.5 0 1 0-9 0")
        .toPath()
}

@Composable
fun ObstacleTile(
    obstacle: CellObstacle,
    modifier: Modifier = Modifier,
    isHighlightClear: Boolean = false,
) {
    val context = LocalContext.current
    when (obstacle) {
        CellObstacle.PILLAR -> Canvas(modifier.fillMaxSize()) { drawPillar() }

        CellObstacle.LASER -> {
            val geometry = remember { LaserGeometry() }
            Box(
                modifier.fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFF472B6), Color(0xFF9333EA), Color(0xFF4C1D95)),
                        ),
                        RoundedCornerShape(22),
                    )
                    .border(
                        2.dp,
                        if (isHighlightClear) Color(0xFFFFFFFF) else Color(0xFFF5D0FE),
                        RoundedCornerShape(22),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize(0.82f)) {
                    drawLaser(geometry, isHighlightClear)
                }
            }
        }

        CellObstacle.STOPWATCH -> {
            val geometry = remember { StopwatchGeometry() }
            Box(
                modifier.fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF075985)),
                        ),
                        RoundedCornerShape(22),
                    )
                    .border(
                        2.dp,
                        if (isHighlightClear) Color(0xFFFFFFFF) else Color(0xFFBAE6FD),
                        RoundedCornerShape(22),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize(0.78f)) {
                    drawStopwatch(geometry, context, isHighlightClear)
                }
            }
        }

        CellObstacle.SEAL1, CellObstacle.SEAL2 -> {
            val geometry = remember { SealGeometry() }
            val cracked = obstacle == CellObstacle.SEAL1
            Box(
                modifier.fillMaxSize()
                    .background(
                        if (cracked) {
                            Brush.linearGradient(
                                listOf(Color(0xFF6EE7B7), Color(0xFF059669), Color(0xFF064E3B)),
                            )
                        } else {
                            Brush.linearGradient(
                                listOf(Color(0xFFE2E8F0), Color(0xFF64748B), Color(0xFF334155)),
                            )
                        },
                        RoundedCornerShape(22),
                    )
                    .border(
                        2.dp,
                        when {
                            isHighlightClear -> Color(0xFFFEF08A)
                            cracked -> Color(0xFFA7F3D0)
                            else -> Color(0xFFF8FAFC)
                        },
                        RoundedCornerShape(22),
                    ),
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    drawSeal(geometry, cracked, isHighlightClear)
                }
            }
        }

        CellObstacle.NONE -> Unit
    }
}

private fun DrawScope.drawPillar() {
    val w = size.minDimension
    if (w <= 0f) return
    val radius = w * 0.22f

    drawRoundRect(
        brush = Brush.linearGradient(
            listOf(Color(0xFF334155), Color(0xFF1E293B), Color(0xFF0F172A)),
            start = Offset(0f, 0f),
            end = Offset(w, w),
        ),
        size = Size(w, w),
        cornerRadius = CornerRadius(radius),
    )
    drawRoundRect(
        color = Color(0xFF64748B),
        style = Stroke(width = max(1f, w * 0.045f)),
        size = Size(w, w),
        cornerRadius = CornerRadius(radius),
    )

    val inset = w * 0.18f
    val innerSize = w - inset * 2
    drawRoundRect(
        brush = Brush.linearGradient(
            listOf(Color(0xFF1E293B), Color(0xFF090E1C)),
            start = Offset(inset, inset),
            end = Offset(w - inset, w - inset),
        ),
        topLeft = Offset(inset, inset),
        size = Size(innerSize, innerSize),
        cornerRadius = CornerRadius(innerSize * 0.14f),
    )
    drawRoundRect(
        color = Color(0x8CFBBF24),
        style = Stroke(width = max(1f, w * 0.022f)),
        topLeft = Offset(inset, inset),
        size = Size(innerSize, innerSize),
        cornerRadius = CornerRadius(innerSize * 0.14f),
    )

    // Amber chamber core diamond
    val d = w * 0.11f
    val cx = w / 2f
    val cy = w / 2f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xB3FBBF24), Color.Transparent),
            center = Offset(cx, cy),
            radius = w * 0.34f,
        ),
        radius = w * 0.34f,
        center = Offset(cx, cy),
    )
    drawPath(
        Path().apply {
            moveTo(cx, cy - d)
            lineTo(cx + d, cy)
            lineTo(cx, cy + d)
            lineTo(cx - d, cy)
            close()
        },
        Color(0xCCFBBF24),
    )
}

private fun DrawScope.drawStopwatch(
    geometry: StopwatchGeometry,
    context: android.content.Context,
    highlight: Boolean,
) {
    val w = size.minDimension
    if (w <= 0f) return
    val scale = w / 36f

    // Glow halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xB838BDF8).copy(alpha = if (highlight) 0.9f else 0.55f),
                Color.Transparent,
            ),
            center = Offset(w / 2f, w / 2f),
            radius = w * 0.55f,
        ),
        radius = w * 0.55f,
        center = Offset(w / 2f, w / 2f),
    )

    withTransform({ scale(scale, scale, pivot = Offset.Zero) }) {
        drawPath(geometry.face, Color(0xFF0F172A))
        drawPath(
            geometry.face,
            Color(0xFFFDE047),
            style = Stroke(width = 2.2f),
        )
        drawPath(geometry.crown, Color(0xFFFDE047))
        drawPath(
            geometry.handLong,
            Color(0xFF38BDF8),
            style = Stroke(width = 2.4f, cap = StrokeCap.Round),
        )
        drawPath(
            geometry.handShort,
            Color(0xFF38BDF8),
            style = Stroke(width = 2.4f, cap = StrokeCap.Round),
        )
    }

    // "+8s" bonus label
    val fontSize = 7f * scale
    val textWidth = TextPaths.measureWidth(
        context = context,
        text = "+8s",
        style = TypefaceStyle.SANS_EXTRA_BOLD,
        textSizePx = fontSize,
    )
    val label = TextPaths.textPath(
        context = context,
        text = "+8s",
        style = TypefaceStyle.SANS_EXTRA_BOLD,
        textSizePx = fontSize,
        x = 18f * scale - textWidth / 2f,
        baselineY = 34f * scale,
    )
    drawPath(label, Color(0xFFFFFDF0))
}

private class LaserGeometry {
    private fun parse(data: String): Path = PathParser().parsePathString(data).toPath()

    val beams: Path = parse("M18 3 L18 33 M3 18 L33 18")
    val diamond: Path = parse("M18 8 L28 18 L18 28 L8 18 Z")
    val core: Path = parse("M14.5 18a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0-7 0")
}

private fun DrawScope.drawLaser(geometry: LaserGeometry, highlight: Boolean) {
    val w = size.minDimension
    if (w <= 0f) return
    val scale = w / 36f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xB8D946EF).copy(alpha = if (highlight) 0.9f else 0.55f),
                Color.Transparent,
            ),
            center = Offset(w / 2f, w / 2f),
            radius = w * 0.55f,
        ),
        radius = w * 0.55f,
        center = Offset(w / 2f, w / 2f),
    )

    withTransform({ scale(scale, scale, pivot = Offset.Zero) }) {
        drawPath(
            geometry.beams,
            Color(0xFFFDE047),
            style = Stroke(width = 3.2f, cap = StrokeCap.Round),
        )
        drawPath(geometry.diamond, Color(0xFFFAE8FF))
        drawPath(geometry.diamond, Color(0xFF581C87), style = Stroke(width = 2f))
        drawPath(geometry.core, Color(0xFFF59E0B))
    }
}

private fun DrawScope.drawSeal(
    geometry: SealGeometry,
    cracked: Boolean,
    highlight: Boolean,
) {
    val w = size.minDimension
    if (w <= 0f) return
    val scale = w / 40f

    withTransform({ scale(scale, scale, pivot = Offset.Zero) }) {
        drawPath(
            geometry.shield,
            if (cracked) Color(0x8C064E3B) else Color(0x850F172A),
        )
        drawPath(
            geometry.shield,
            if (cracked) Color(0xFFFEF08A) else Color(0xFFE2E8F0),
            style = Stroke(width = 2f, join = StrokeJoin.Round),
        )

        if (cracked) {
            drawPath(
                geometry.cracks,
                Color(0xFFFEF08A),
                style = Stroke(width = 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        } else {
            drawPath(geometry.lockRing, Color(0xFF38BDF8))
            drawPath(
                geometry.lockRing,
                if (highlight) Color(0xFFFFFFFF) else Color(0xFFFFFFFF),
                style = Stroke(width = 1.6f),
            )
        }
    }
}
