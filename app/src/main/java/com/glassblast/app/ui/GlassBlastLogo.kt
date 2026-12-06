package com.glassblast.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

enum class LogoSize { SPLASH, HERO, COMPACT }

/**
 * The stained-glass GB crest and dimensional wordmark, drawn from the original vector artwork.
 */
@Composable
fun GlassBlastLogo(size: LogoSize, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val wide = LocalConfiguration.current.screenWidthDp >= 640
    val geometry = remember { CrestGeometry() }

    val crestSize = when (size) {
        LogoSize.SPLASH -> if (wide) 112.dp else 96.dp
        LogoSize.HERO -> if (wide) 80.dp else 64.dp
        LogoSize.COMPACT -> 44.dp
    }

    val wordMaxWidth = when (size) {
        LogoSize.SPLASH -> if (wide) 360.dp else 320.dp
        LogoSize.HERO -> if (wide) 310.dp else 270.dp
        LogoSize.COMPACT -> 180.dp
    }

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.size(crestSize)) {
            drawCrest(context, geometry)
        }

        Canvas(
            Modifier
                .widthIn(max = wordMaxWidth)
                .fillMaxWidth()
                .aspectRatio(440f / 82f)
                .offset(y = (-2).dp),
        ) {
            drawWordmark(context)
        }
    }
}

private class Facet(val path: Path, val fill: Color, val stroke: Color)

private class CrestGeometry {
    private fun parse(data: String): Path = PathParser().parsePathString(data).toPath()

    val outer: Path = parse("M60 4 L99 20 L116 60 L99 100 L60 116 L21 100 L4 60 L21 20 Z")
    val inner: Path = parse("M60 12 L93 26 L108 60 L93 94 L60 108 L27 94 L12 60 L27 26 Z")

    val facets: List<Facet> = listOf(
        Facet(
            parse("M60 15 L30 28 L45 45 L60 36"),
            Color(0xEBFF1F4B),
            Color(0xE6FFE4EA),
        ),
        Facet(
            parse("M60 15 L90 28 L75 45 L60 36"),
            Color(0xEB2979FF),
            Color(0xE6DBEAFE),
        ),
        Facet(
            parse("M90 28 L104 60 L85 60 L75 45"),
            Color(0xE600E5FF),
            Color(0xE6CFFAFE),
        ),
        Facet(
            parse("M104 60 L90 92 L60 105 L60 84 L85 60"),
            Color(0xE600C853),
            Color(0xE6D1FAE5),
        ),
        Facet(
            parse("M60 105 L30 92 L16 60 L35 60 L60 84"),
            Color(0xE6D500F9),
            Color(0xE6F3E8FF),
        ),
        Facet(
            parse("M16 60 L30 28 L45 45 L35 60"),
            Color(0xF0FFAE00),
            Color(0xE6FEF3C7),
        ),
    )

    val medallion: Path = parse("M60 28 L84 42 L84 78 L60 92 L36 78 L36 42 Z")
    val shine: Path = parse("M60 12 L93 26 L104 52 L16 64 L12 60 L27 26 Z")
    val star: Path = parse("M60 4 L62.8 11.2 L70 14 L62.8 16.8 L60 24 L57.2 16.8 L50 14 L57.2 11.2 Z")
}

private fun DrawScope.drawCrest(context: android.content.Context, geometry: CrestGeometry) {
    val w = size.minDimension
    if (w <= 0f) return
    val scale = w / 120f

    // Golden aura behind the emblem
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x6BFBBF24), Color(0x1AFBBF24), Color.Transparent),
            center = Offset(w / 2f, w / 2f),
            radius = w * 0.72f,
        ),
        radius = w * 0.72f,
        center = Offset(w / 2f, w / 2f),
    )

    withTransform({ scale(scale, scale, pivot = Offset.Zero) }) {
        drawPath(
            geometry.outer,
            Brush.linearGradient(
                colors = listOf(Color(0xFFFFF7C2), Color(0xFFF59E0B), Color(0xFF92400E)),
                start = Offset(4f, 4f),
                end = Offset(116f, 116f),
            ),
        )
        drawPath(geometry.outer, Color(0xFF3B1A02), style = Stroke(width = 3f))

        drawPath(
            geometry.inner,
            Brush.verticalGradient(listOf(Color(0xFF1E2B6B), Color(0xFF090D24))),
        )
        drawPath(geometry.inner, Color(0xFFFFE58F), style = Stroke(width = 1.5f))

        for (facet in geometry.facets) {
            drawPath(facet.path, facet.fill)
            drawPath(facet.path, facet.stroke, style = Stroke(width = 0.9f))
        }

        drawPath(geometry.medallion, Color(0xFF0F173D))
        drawPath(geometry.medallion, Color(0xFFFDE68A), style = Stroke(width = 2.2f))

        // Stylised GB monogram
        val glyphWidth = TextPaths.measureWidth(
            context = context,
            text = "GB",
            style = TypefaceStyle.DISPLAY_EXTRA_BOLD,
            textSizePx = 34f,
            letterSpacingPx = -1.5f,
        )
        val glyph = TextPaths.textPath(
            context = context,
            text = "GB",
            style = TypefaceStyle.DISPLAY_EXTRA_BOLD,
            textSizePx = 34f,
            x = 60f - glyphWidth / 2f,
            baselineY = 71f,
            letterSpacingPx = -1.5f,
        )
        // Outline is painted first, then the fill on top (the original uses paint-order: stroke)
        drawPath(glyph, Color(0xFFB45309), style = Stroke(width = 2.5f))
        drawPath(glyph, Color(0xFFFFF7D6))

        // Top glossy specular sweep
        drawPath(
            geometry.shine,
            Brush.linearGradient(
                colors = listOf(
                    Color(0xB8FFFFFF),
                    Color(0x14FFFFFF),
                    Color(0x00FFFFFF),
                ),
                start = Offset(12f, 12f),
                end = Offset(104f, 64f),
            ),
        )

        // Crown sparkle
        drawPath(geometry.star, Color(0xFFFFFDF0))
    }
}

private fun DrawScope.drawWordmark(context: android.content.Context) {
    val w = size.width
    if (w <= 0f) return
    val scale = w / 440f

    val text = "GLASS BLAST"
    val fontSize = 56f * scale
    val letterSpacing = -1.5f * scale

    val textWidth = TextPaths.measureWidth(
        context = context,
        text = text,
        style = TypefaceStyle.DISPLAY_EXTRA_BOLD,
        textSizePx = fontSize,
        letterSpacingPx = letterSpacing,
    )
    val x = 220f * scale - textWidth / 2f

    // Extruded dark layer beneath the letters
    val shadow = TextPaths.textPath(
        context = context,
        text = text,
        style = TypefaceStyle.DISPLAY_EXTRA_BOLD,
        textSizePx = fontSize,
        x = x,
        baselineY = 59f * scale,
        letterSpacingPx = letterSpacing,
    )
    drawPath(shadow, Color(0xFF090D24), style = Stroke(width = 10f * scale))
    drawPath(shadow, Color(0xFF0F172A))

    // Main glossy faceted typography
    val main = TextPaths.textPath(
        context = context,
        text = text,
        style = TypefaceStyle.DISPLAY_EXTRA_BOLD,
        textSizePx = fontSize,
        x = x,
        baselineY = 55f * scale,
        letterSpacingPx = letterSpacing,
    )
    drawPath(main, Color(0xFF1E293B), style = Stroke(width = 6f * scale))
    drawPath(
        main,
        Brush.linearGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFFFE57F), Color(0xFFF59E0B)),
            start = Offset(0f, 14f * scale),
            end = Offset(0f, 66f * scale),
        ),
    )

    // Spectrum prism accent bar
    val barTopLeft = Offset(74f * scale, 67f * scale)
    val barSize = Size(292f * scale, 6f * scale)
    val barCorner = CornerRadius(3f * scale)

    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFF1F4B),
                Color(0xFFFFAE00),
                Color(0xFF00E676),
                Color(0xFF00E5FF),
                Color(0xFFD500F9),
            ),
            start = Offset(74f * scale, 0f),
            end = Offset(366f * scale, 0f),
        ),
        topLeft = barTopLeft,
        size = barSize,
        cornerRadius = barCorner,
    )
    drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = barTopLeft,
        size = barSize,
        cornerRadius = barCorner,
        style = Stroke(width = 1.5f * scale),
    )
}
