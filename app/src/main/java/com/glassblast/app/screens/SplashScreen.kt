package com.glassblast.app.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.glassblast.app.model.GlassColor
import com.glassblast.app.model.ThemeMode
import com.glassblast.app.ui.DisplayFont
import com.glassblast.app.ui.GlassBlastLogo
import com.glassblast.app.ui.GlassBlock
import com.glassblast.app.ui.GlassBottleToken
import com.glassblast.app.ui.LocalPalette
import com.glassblast.app.ui.LogoSize
import com.glassblast.app.ui.SansFont
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(theme: ThemeMode, onComplete: () -> Unit) {
    val palette = LocalPalette.current
    val scope = rememberCoroutineScope()
    var exiting by remember { mutableStateOf(false) }
    var completed by remember { mutableStateOf(false) }

    val fade by animateFloatAsState(
        targetValue = if (exiting) 0f else 1f,
        animationSpec = tween(300),
        label = "splash-fade",
    )

    val pop = remember { Animatable(0f) }
    val barFill by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(
            durationMillis = 1450,
            easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f),
        ),
        label = "splash-bar",
    )

    val finish: () -> Unit = {
        if (!completed) {
            completed = true
            exiting = true
            scope.launch {
                delay(280)
                onComplete()
            }
        }
    }

    LaunchedEffect(Unit) {
        pop.animateTo(
            targetValue = 1f,
            animationSpec = keyframes {
                durationMillis = 190
                0.72f at 0
                1.07f at 123
                1f at 190
            },
        )
    }

    LaunchedEffect(Unit) {
        delay(1550)
        finish()
    }

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = fade }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { finish() }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 40.dp),
    ) {
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Spacer(Modifier.height(24.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .graphicsLayer {
                            scaleX = pop.value
                            scaleY = pop.value
                        },
                ) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .graphicsLayer { rotationZ = -12f },
                    ) {
                        GlassBlock(color = GlassColor.RUBY)
                    }

                    Box(
                        Modifier
                            .size(40.dp)
                            .graphicsLayer { rotationZ = 6f },
                    ) {
                        GlassBottleToken(color = GlassColor.TURQUOISE)
                    }

                    Box(
                        Modifier
                            .size(36.dp)
                            .graphicsLayer { rotationZ = 12f },
                    ) {
                        GlassBlock(color = GlassColor.EMERALD)
                    }
                }

                GlassBlastLogo(size = LogoSize.SPLASH)

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Luminous Stained-Glass Puzzle Arcade",
                    style = TextStyle(
                        fontFamily = SansFont,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = if (theme == ThemeMode.DARK) Color(0xFFE2E8F0) else Color(0xFF1E293B),
                        shadow = Shadow(
                            color = if (theme == ThemeMode.DARK) Color(0xCC000000) else Color(0xD9FFFFFF),
                            offset = Offset(0f, 2f),
                            blurRadius = 10f,
                        ),
                    ),
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.width(220.dp),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(palette.panelAlt, RoundedCornerShape(50)),
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = barFill
                                transformOrigin = TransformOrigin(0f, 0.5f)
                            }
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFFFF1F4B),
                                        Color(0xFFFFAE00),
                                        Color(0xFF00E676),
                                        Color(0xFF00E5FF),
                                        Color(0xFFD500F9),
                                    ),
                                ),
                                RoundedCornerShape(50),
                            ),
                    )
                }

                Text(
                    text = "TAP ANYWHERE TO ENTER",
                    style = TextStyle(
                        fontFamily = DisplayFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.05.em,
                        color = palette.textMuted,
                    ),
                )
            }
        }
    }
}
