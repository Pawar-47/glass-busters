package com.glassblast.app.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.glassblast.app.R
import com.glassblast.app.model.ThemeMode

enum class BackdropVariant { TITLE, STAGE }

/**
 * Cinematic studio backdrop: the key art stage with a colour scrim and two slowly swaying
 * volumetric light sweeps. Reproduces the original layered backdrop exactly.
 */
@Composable
fun StageBackdrop(
    theme: ThemeMode,
    variant: BackdropVariant,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPalette.current
    val dark = theme == ThemeMode.DARK

    val imageRes = when (variant) {
        BackdropVariant.TITLE -> R.drawable.stage_title
        BackdropVariant.STAGE ->
            if (dark) R.drawable.stage_dark else R.drawable.stage_light
    }

    val imageAlpha = when (variant) {
        BackdropVariant.TITLE -> if (dark) 0.90f else 0.80f
        BackdropVariant.STAGE -> if (dark) 0.70f else 0.85f
    }

    val transition = rememberInfiniteTransition(label = "stage-light")
    val sway = transition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.62f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "sway",
    )
    val rotation = transition.animateFloat(
        initialValue = -14f,
        targetValue = -11f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "rotation",
    )
    val swaySecond = transition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.62f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(4500),
        ),
        label = "sway-second",
    )
    val rotationSecond = transition.animateFloat(
        initialValue = -14f,
        targetValue = -11f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(4500),
        ),
        label = "rotation-second",
    )

    val amberBeam = if (dark) {
        listOf(Color(0x29FFC454), Color(0x0AFFC454), Color.Transparent)
    } else {
        listOf(Color(0x6BFFFFFF), Color(0x1FFFE096), Color.Transparent)
    }
    val sapphireBeam = if (dark) {
        listOf(Color(0x2E3B82F6), Color(0x0D38BDF8), Color.Transparent)
    } else {
        listOf(Color(0x3893C5FD), Color(0x0DFFFFFF), Color.Transparent)
    }

    Box(modifier.fillMaxSize().clipToBounds()) {
        // Rich studio fallback gradient behind the key art
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = if (dark) {
                            listOf(Color(0xFF1E2B6B), Color(0xFF0E1433), Color(0xFF070A17))
                        } else {
                            listOf(Color(0xFFFFFDF7), Color(0xFFFCE9C5), Color(0xFFF3D19B))
                        },
                        center = Offset(0.5f, if (dark) 0.28f else 0.24f),
                        radius = 0.85f,
                    ),
                ),
        )

        Image(
            painter = painterResource(id = imageRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = imageAlpha,
            modifier = Modifier.fillMaxSize(),
        )

        // Controlled stage scrim for strong board separation
        if (variant == BackdropVariant.TITLE) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to if (dark) Color(0xB8080B18) else Color(0xD1FFF8E8),
                            0.45f to if (dark) Color(0x47080B18) else Color(0x47FFF8E8),
                            1f to if (dark) Color(0xE0080B18) else Color(0xEBFBEED7),
                        ),
                    ),
            )
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            0f to palette.scrimCenter,
                            1f to palette.scrimEdge,
                            center = Offset(0.5f, 0.44f),
                            radius = 0.75f,
                        ),
                    ),
            )
        }

        // Directional volumetric lighting sweeps
        BoxWithConstraints(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .width(maxWidth * 0.36f)
                    .height(maxHeight * 1.10f)
                    .offset(x = maxWidth * 0.08f, y = -maxHeight * 0.20f)
                    .graphicsLayer {
                        rotationZ = rotation.value
                        transformOrigin = TransformOrigin(0f, 0f)
                        alpha = sway.value
                    }
                    .background(Brush.verticalGradient(amberBeam)),
            )
            Box(
                Modifier
                    .width(maxWidth * 0.30f)
                    .height(maxHeight * 1.10f)
                    .offset(x = maxWidth * 0.60f, y = -maxHeight * 0.18f)
                    .graphicsLayer {
                        rotationZ = rotationSecond.value
                        transformOrigin = TransformOrigin(1f, 0f)
                        alpha = swaySecond.value
                    }
                    .background(Brush.verticalGradient(sapphireBeam)),
            )
        }
    }
}
