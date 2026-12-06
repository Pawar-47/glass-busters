package com.glassblast.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Stroke-based vector icon set. Every path is taken unchanged from the icon library used by the
 * original interface, so the glyphs are pixel-identical. Circles and rounded rectangles from the
 * source are expressed as equivalent path data.
 */
data class LucideIcon(val id: String, val paths: List<String>)

private fun circle(cx: Float, cy: Float, r: Float): String =
    "M${cx - r} ${cy}a$r $r 0 1 0 ${2 * r} 0a$r $r 0 1 0 ${-2 * r} 0"

private fun roundRectPath(x: Float, y: Float, w: Float, h: Float, r: Float): String {
    val innerW = w - 2 * r
    val innerH = h - 2 * r
    return "M${x + r} ${y}h$innerW" +
        "a$r $r 0 0 1 $r $r" +
        "v$innerH" +
        "a$r $r 0 0 1 ${-r} $r" +
        "h${-innerW}" +
        "a$r $r 0 0 1 ${-r} ${-r}" +
        "v${-innerH}" +
        "a$r $r 0 0 1 $r ${-r}z"
}

object Icons {
    val Sparkles = LucideIcon(
        "sparkles",
        listOf(
            "M11.017 2.814a1 1 0 0 1 1.966 0l1.051 5.558a2 2 0 0 0 1.594 1.594l5.558 1.051a1 1 0 0 1 0 1.966" +
                "l-5.558 1.051a2 2 0 0 0-1.594 1.594l-1.051 5.558a1 1 0 0 1-1.966 0l-1.051-5.558" +
                "a2 2 0 0 0-1.594-1.594l-5.558-1.051a1 1 0 0 1 0-1.966l5.558-1.051" +
                "a2 2 0 0 0 1.594-1.594z",
            "M20 2v4",
            "M22 4h-4",
            circle(4f, 20f, 2f),
        ),
    )

    val Clock = LucideIcon(
        "clock",
        listOf(
            circle(12f, 12f, 10f),
            "M12 6v6l4 2",
        ),
    )

    val Layers = LucideIcon(
        "layers",
        listOf(
            "M12.83 2.18a2 2 0 0 0-1.66 0L2.6 6.08a1 1 0 0 0 0 1.83l8.58 3.91a2 2 0 0 0 1.66 0l8.58-3.9" +
                "a1 1 0 0 0 0-1.83z",
            "M2 12a1 1 0 0 0 .58.91l8.6 3.91a2 2 0 0 0 1.65 0l8.58-3.9A1 1 0 0 0 22 12",
            "M2 17a1 1 0 0 0 .58.91l8.6 3.91a2 2 0 0 0 1.65 0l8.58-3.9A1 1 0 0 0 22 17",
        ),
    )

    val Shield = LucideIcon(
        "shield",
        listOf(
            "M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1" +
                "c2 0 4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z",
        ),
    )

    val Infinity = LucideIcon(
        "infinity",
        listOf(
            "M6 16c5 0 7-8 12-8a4 4 0 0 1 0 8c-5 0-7-8-12-8a4 4 0 1 0 0 8",
        ),
    )

    val Sun = LucideIcon(
        "sun",
        listOf(
            circle(12f, 12f, 4f),
            "M12 2v2",
            "M12 20v2",
            "m4.93 4.93 1.41 1.41",
            "m17.66 17.66 1.41 1.41",
            "M2 12h2",
            "M20 12h2",
            "m6.34 17.66-1.41 1.41",
            "m19.07 4.93-1.41 1.41",
        ),
    )

    val Moon = LucideIcon(
        "moon",
        listOf(
            "M20.985 12.486a9 9 0 1 1-9.473-9.472c.405-.022.617.46.402.803a6 6 0 0 0 8.268 8.268" +
                "c.344-.215.825-.004.803.401",
        ),
    )

    val BookOpen = LucideIcon(
        "book-open",
        listOf(
            "M12 5v16",
            "M20.001 19A2 2 0 0 0 22 17V5a2 2 0 0 0-1.999-2L16 3.002A5 5 0 0 0 12 5a5 5 0 0 0-4-2H4" +
                "a2 2 0 0 0-2 2v12a2 2 0 0 0 1.999 2H8a5 5 0 0 1 4 2 5 5 0 0 1 4-2z",
        ),
    )

    val Settings = LucideIcon(
        "settings",
        listOf(
            "M9.671 4.136a2.34 2.34 0 0 1 4.659 0 2.34 2.34 0 0 0 3.319 1.915 2.34 2.34 0 0 1 2.33 4.033" +
                " 2.34 2.34 0 0 0 0 3.831 2.34 2.34 0 0 1-2.33 4.033 2.34 2.34 0 0 0-3.319 1.915" +
                " 2.34 2.34 0 0 1-4.659 0 2.34 2.34 0 0 0-3.32-1.915 2.34 2.34 0 0 1-2.33-4.033" +
                " 2.34 2.34 0 0 0 0-3.831A2.34 2.34 0 0 1 6.35 6.051a2.34 2.34 0 0 0 3.319-1.915",
            circle(12f, 12f, 3f),
        ),
    )

    val Play = LucideIcon(
        "play",
        listOf(
            "M5 5a2 2 0 0 1 3.008-1.728l11.997 6.998a2 2 0 0 1 .003 3.458l-12 7A2 2 0 0 1 5 19z",
        ),
    )

    val Grid = LucideIcon(
        "grid-3x3",
        listOf(
            roundRectPath(3f, 3f, 18f, 18f, 2f),
            "M3 9h18",
            "M3 15h18",
            "M9 3v18",
            "M15 3v18",
        ),
    )

    val Crown = LucideIcon(
        "crown",
        listOf(
            "M11.562 3.266a.5.5 0 0 1 .876 0L15.39 8.87a1 1 0 0 0 1.516.294L21.183 5.5a.5.5 0 0 1 .798.519" +
                "l-2.834 10.246a1 1 0 0 1-.956.734H5.81a1 1 0 0 1-.957-.734L2.02 6.02a.5.5 0 0 1 .798-.519" +
                "l4.276 3.664a1 1 0 0 0 1.516-.294z",
            "M5 21h14",
        ),
    )

    val Check = LucideIcon("check", listOf("M20 6 9 17l-5-5"))

    val Lock = LucideIcon(
        "lock",
        listOf(
            roundRectPath(3f, 11f, 18f, 11f, 2f),
            "M7 11V7a5 5 0 0 1 10 0v4",
        ),
    )

    val Pause = LucideIcon(
        "pause",
        listOf(
            roundRectPath(14f, 3f, 5f, 18f, 1f),
            roundRectPath(5f, 3f, 5f, 18f, 1f),
        ),
    )

    val Volume2 = LucideIcon(
        "volume-2",
        listOf(
            "M11 4.702a.705.705 0 0 0-1.203-.498L6.413 7.587A1.4 1.4 0 0 1 5.416 8H3a1 1 0 0 0-1 1v6" +
                "a1 1 0 0 0 1 1h2.416a1.4 1.4 0 0 1 .997.413l3.383 3.384A.705.705 0 0 0 11 19.298z",
            "M16 9a5 5 0 0 1 0 6",
            "M19.364 18.364a9 9 0 0 0 0-12.728",
        ),
    )

    val VolumeX = LucideIcon(
        "volume-x",
        listOf(
            "M11 4.702a.7.7 0 0 0-1.203-.498L6.413 7.587A1.4 1.4 0 0 1 5.416 8H3a1 1 0 0 0-1 1v6" +
                "a1 1 0 0 0 1 1h2.416a1.4 1.4 0 0 1 .997.413l3.383 3.384A.7.7 0 0 0 11 19.298z",
            "m16.5 14.5 5-5",
            "m16.5 9.5 5 5",
        ),
    )

    val Zap = LucideIcon(
        "zap",
        listOf(
            "M15.914 4a1.5 1.5 0 0 0-2.474-1.561l-9 9A1.5 1.5 0 0 0 5.5 14h4.002a.5.5 0 0 1 .471.666" +
                "L8.086 20a1.5 1.5 0 0 0 2.475 1.56l9-9A1.5 1.5 0 0 0 18.5 10h-3.997a.5.5 0 0 1-.472-.667z",
        ),
    )

    val Flame = LucideIcon(
        "flame",
        listOf(
            "M12 3q1 4 4 6.5t3 5.5a1 1 0 0 1-14 0 5 5 0 0 1 1-3 1 1 0 0 0 5 0c0-2-1.5-3-1.5-5q0-2 2.5-4",
        ),
    )

    val Hammer = LucideIcon(
        "hammer",
        listOf(
            "m15 12-9.373 9.373a1 1 0 0 1-3.001-3L12 9",
            "m18 15 4-4",
            "m21.5 11.5-1.914-1.914A2 2 0 0 1 19 8.172v-.344a2 2 0 0 0-.586-1.414l-1.657-1.657" +
                "A6 6 0 0 0 12.516 3H9l1.243 1.243A6 6 0 0 1 12 8.485V10l2 2h1.172" +
                "a2 2 0 0 1 1.414.586L18.5 14.5",
        ),
    )

    val ArrowLeft = LucideIcon(
        "arrow-left",
        listOf(
            "m12 19-7-7 7-7",
            "M19 12H5",
        ),
    )

    val ArrowRight = LucideIcon(
        "arrow-right",
        listOf(
            "M5 12h14",
            "m12 5 7 7-7 7",
        ),
    )

    val RotateCcw = LucideIcon(
        "rotate-ccw",
        listOf(
            "M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8",
            "M3 3v5h5",
        ),
    )

    val House = LucideIcon(
        "house",
        listOf(
            "M15 21v-8a1 1 0 0 0-1-1h-4a1 1 0 0 0-1 1v8",
            "M3 10a2 2 0 0 1 .709-1.528l7-6a2 2 0 0 1 2.582 0l7 6A2 2 0 0 1 21 10v9a2 2 0 0 1-2 2H5" +
                "a2 2 0 0 1-2-2z",
        ),
    )

    val Smartphone = LucideIcon(
        "smartphone",
        listOf(
            roundRectPath(6f, 2f, 12f, 20f, 2f),
            "M12 18h.01",
        ),
    )

    val MessageSquareHeart = LucideIcon(
        "message-square-heart",
        listOf(
            "M22 17a2 2 0 0 1-2 2H6.828a2 2 0 0 0-1.414.586l-2.202 2.202A.71.71 0 0 1 2 21.286V5a2 2 0 0 1 2-2" +
                "h16a2 2 0 0 1 2 2z",
            "M7.5 9.5c0 .687.265 1.383.697 1.844l3.009 3.264a1.14 1.14 0 0 0 .407.314 1 1 0 0 0 .783-.004" +
                " 1.14 1.14 0 0 0 .398-.31l3.008-3.264A2.77 2.77 0 0 0 16.5 9.5 2.5 2.5 0 0 0 12 8" +
                "a2.5 2.5 0 0 0-4.5 1.5",
        ),
    )

    val X = LucideIcon(
        "x",
        listOf(
            "M18 6 6 18",
            "m6 6 12 12",
        ),
    )
}

@Composable
fun IconGlyph(
    icon: LucideIcon,
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    iconSize: Dp = 16.dp,
    filled: Boolean = false,
    fillTint: Color = tint,
    strokeUnits: Float = 2f,
) {
    val cached = remember(icon.id) { mutableMapOf<String, Path>() }
    Canvas(modifier.size(iconSize)) {
        val scale = this.size.minDimension / 24f
        withTransform({ scale(scale, scale, pivot = Offset.Zero) }) {
            for (pathData in icon.paths) {
                val path = cached.getOrPut(pathData) {
                    PathParser().parsePathString(pathData).toPath()
                }
                if (filled) {
                    drawPath(path, fillTint, style = Fill)
                }
                drawPath(
                    path = path,
                    color = tint,
                    style = Stroke(
                        width = strokeUnits,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }
    }
}
