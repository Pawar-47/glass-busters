package com.glassblast.app.ui

import android.content.Context
import android.graphics.Typeface
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asComposePath
import androidx.core.content.res.ResourcesCompat
import com.glassblast.app.R

/**
 * Vector text rendering helpers.
 *
 * The original brand mark and "+8s" badge are SVG text with a gradient fill plus an outline stroke.
 * Compose cannot fill and stroke text in one pass, so the glyph outlines are extracted from the bundled
 * fonts and drawn as paths — exactly the same layered result.
 */
object TextPaths {
    private val typefaceCache = mutableMapOf<String, Typeface>()

    fun typeface(context: Context, style: TypefaceStyle): Typeface {
        val key = style.name
        typefaceCache[key]?.let { return it }
        val base = ResourcesCompat.getFont(context, style.fontRes) ?: Typeface.DEFAULT
        val weighted = Typeface.create(base, style.weight, false)
        typefaceCache[key] = weighted
        return weighted
    }

    /**
     * Builds the outline of [text] with its left edge at [x] and baseline at [baselineY].
     */
    fun textPath(
        context: Context,
        text: String,
        style: TypefaceStyle,
        textSizePx: Float,
        x: Float,
        baselineY: Float,
        letterSpacingPx: Float = 0f,
    ): Path {
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        paint.typeface = typeface(context, style)
        paint.textSize = textSizePx
        if (letterSpacingPx != 0f && textSizePx > 0f) {
            paint.letterSpacing = letterSpacingPx / textSizePx
        }
        val androidPath = android.graphics.Path()
        paint.getTextPath(text, 0, text.length, x, baselineY, androidPath)
        return androidPath.asComposePath()
    }

    fun measureWidth(
        context: Context,
        text: String,
        style: TypefaceStyle,
        textSizePx: Float,
        letterSpacingPx: Float = 0f,
    ): Float {
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        paint.typeface = typeface(context, style)
        paint.textSize = textSizePx
        if (letterSpacingPx != 0f && textSizePx > 0f) {
            paint.letterSpacing = letterSpacingPx / textSizePx
        }
        return paint.measureText(text)
    }
}

enum class TypefaceStyle(val fontRes: Int, val weight: Int) {
    DISPLAY_EXTRA_BOLD(R.font.bricolage_grotesque, 800),
    DISPLAY_BOLD(R.font.bricolage_grotesque, 700),
    SANS_EXTRA_BOLD(R.font.plus_jakarta_sans, 800),
    SANS_BOLD(R.font.plus_jakarta_sans, 700),
    MONO_BOLD(R.font.jetbrains_mono, 700),
    MONO_SEMI_BOLD(R.font.jetbrains_mono, 600),
}
