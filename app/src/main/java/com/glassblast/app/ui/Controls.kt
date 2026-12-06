package com.glassblast.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.glassblast.app.audio.soundEngine

/* ============================================================================
   GLASS BLAST — UNIFIED UI DESIGN SYSTEM
   Every screen uses these solid, saturated game primitives.
   ============================================================================ */

@Composable
fun GamePanel(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalPalette.current
    val shape = RoundedCornerShape(24)
    val lip = palette.panelLip
    val lipOffset = palette.panelLipOffset

    Box(
        modifier
            .drawBehind {
                val offset = lipOffset.toPx()
                val corner = CornerRadius(24.dp.toPx())
                drawRoundRect(
                    color = palette.panelAmbient,
                    topLeft = Offset(0f, offset + 6.dp.toPx()),
                    size = Size(size.width, size.height),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    color = lip,
                    topLeft = Offset(0f, offset),
                    size = Size(size.width, size.height),
                    cornerRadius = corner,
                )
            }
            .clip(shape)
            .background(if (elevated) palette.panelElevated else palette.panel, shape)
            .border(2.dp, palette.panelBorder, shape),
    ) {
        // Sizes to its content. fillMaxSize collapses to zero height inside a scrolling column, so
        // the card's content spilled past its background and overlapped the card below it.
        Box(
            Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRoundRect(
                        color = palette.panelHighlight,
                        topLeft = Offset(0f, 0f),
                        size = Size(size.width, 2.dp.toPx()),
                        cornerRadius = CornerRadius(24.dp.toPx()),
                    )
                },
        ) {
            content()
        }
    }
}

enum class GameButtonVariant { PRIMARY, SECONDARY, EMERALD, DANGER, NEUTRAL }
enum class GameButtonSize { SM, MD, LG }

private data class ButtonSkin(
    val brush: Brush,
    val border: Color,
    val lip: Color,
    val shadow: Color,
    val text: Color,
)

@Composable
private fun buttonSkin(variant: GameButtonVariant): ButtonSkin = when (variant) {
    GameButtonVariant.PRIMARY -> ButtonSkin(
        brush = Brush.verticalGradient(
            0f to Color(0xFFFFD43B),
            0.52f to Color(0xFFF59E0B),
            1f to Color(0xFFD97706),
        ),
        border = Color(0xFFFFF0A8),
        lip = Color(0xFF92400E),
        shadow = Color(0x5992400E),
        text = Color(0xFF1E1403),
    )
    GameButtonVariant.SECONDARY -> ButtonSkin(
        brush = Brush.verticalGradient(
            0f to Color(0xFF4C8DFF),
            0.55f to Color(0xFF2563EB),
            1f to Color(0xFF1D4ED8),
        ),
        border = Color(0xFF9CC2FF),
        lip = Color(0xFF1E3A8A),
        shadow = Color(0x592563EB),
        text = Color.White,
    )
    GameButtonVariant.EMERALD -> ButtonSkin(
        brush = Brush.verticalGradient(
            0f to Color(0xFF34E88A),
            0.55f to Color(0xFF10B981),
            1f to Color(0xFF059669),
        ),
        border = Color(0xFFA7F3D0),
        lip = Color(0xFF065F46),
        shadow = Color(0x5910B981),
        text = Color(0xFF03281C),
    )
    GameButtonVariant.DANGER -> ButtonSkin(
        brush = Brush.verticalGradient(
            0f to Color(0xFFFF5C7C),
            0.55f to Color(0xFFE11D48),
            1f to Color(0xFFBE123C),
        ),
        border = Color(0xFFFECDD3),
        lip = Color(0xFF881337),
        shadow = Color(0x59E11D48),
        text = Color.White,
    )
    GameButtonVariant.NEUTRAL -> ButtonSkin(
        brush = Brush.verticalGradient(
            0f to Color(0xFF33427A),
            0.55f to Color(0xFF232E5C),
            1f to Color(0xFF192145),
        ),
        border = Color(0xFF667CD1),
        lip = Color(0xFF0D1229),
        shadow = Color(0x52000000),
        text = Color.White,
    )
}

private fun buttonTypography(size: GameButtonSize): TextStyle {
    val fontSize = when (size) {
        GameButtonSize.SM -> 14.sp
        GameButtonSize.MD -> 16.sp
        GameButtonSize.LG -> 18.sp
    }
    return TextStyle(
        fontFamily = DisplayFont,
        fontSize = fontSize,
        fontWeight = FontWeight.ExtraBold,
        color = Color.Unspecified,
        letterSpacing = (-0.025).em,
    )
}

@Composable
fun GameButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: GameButtonVariant = GameButtonVariant.PRIMARY,
    size: GameButtonSize = GameButtonSize.MD,
    fullWidth: Boolean = false,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val skin = buttonSkin(variant)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val height = when (size) {
        GameButtonSize.SM -> 40.dp
        GameButtonSize.MD -> 48.dp
        GameButtonSize.LG -> 56.dp
    }
    val horizontalPadding = when (size) {
        GameButtonSize.SM -> 14.dp
        GameButtonSize.MD -> 20.dp
        GameButtonSize.LG -> 28.dp
    }
    val gap = when (size) {
        GameButtonSize.SM -> 6.dp
        GameButtonSize.MD -> 8.dp
        GameButtonSize.LG -> 10.dp
    }
    val radius = when (size) {
        GameButtonSize.SM -> 12.dp
        GameButtonSize.LG -> 16.dp
        else -> 16.dp
    }
    val shape = RoundedCornerShape(radius)

    Box(
        modifier
            .height(height)
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .offset(y = if (pressed && enabled) 3.dp else 0.dp)
            .drawBehind {
                if (!enabled) return@drawBehind
                val lipOffset = 4.dp.toPx()
                val corner = CornerRadius(radius.toPx())
                drawRoundRect(
                    color = skin.shadow,
                    topLeft = Offset(0f, lipOffset + 5.dp.toPx()),
                    size = Size(this.size.width, this.size.height),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    color = skin.lip,
                    topLeft = Offset(0f, lipOffset),
                    size = Size(this.size.width, this.size.height),
                    cornerRadius = corner,
                )
            }
            .clip(shape)
            .background(skin.brush, shape)
            .border(2.dp, skin.border, shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
            ) {
                soundEngine.playClick()
                onClick()
            },
    ) {
        CompositionLocalProvider(
            LocalContentColor provides skin.text,
            LocalTextStyle provides buttonTypography(size),
        ) {
            Row(
                Modifier.fillMaxSize().padding(horizontal = horizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                content()
            }
        }
    }
}

@Composable
fun GameIconButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: GameButtonVariant = GameButtonVariant.NEUTRAL,
    compact: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val skin = buttonSkin(variant)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val size = if (compact) 36.dp else 44.dp
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier
            .size(size)
            .offset(y = if (pressed) 2.dp else 0.dp)
            .drawBehind {
                val corner = CornerRadius(12.dp.toPx())
                drawRoundRect(
                    color = skin.shadow,
                    topLeft = Offset(0f, 3.dp.toPx() + 4.dp.toPx()),
                    size = Size(this.size.width, this.size.height),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    color = skin.lip,
                    topLeft = Offset(0f, 3.dp.toPx()),
                    size = Size(this.size.width, this.size.height),
                    cornerRadius = corner,
                )
            }
            .clip(shape)
            .background(skin.brush, shape)
            .border(2.dp, skin.border, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
            ) {
                soundEngine.playClick()
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides skin.text) {
            content()
        }
    }
}

enum class StatAccent { GOLD, SAPPHIRE, EMERALD }

@Composable
fun GameStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: StatAccent = StatAccent.SAPPHIRE,
) {
    val palette = LocalPalette.current
    val shape = RoundedCornerShape(16)
    val accentColor = when (accent) {
        StatAccent.GOLD -> Color(0xFFFBBF24)
        StatAccent.EMERALD -> Color(0xFF34D399)
        StatAccent.SAPPHIRE -> Color(0xFF60A5FA)
    }

    Column(
        modifier
            .background(palette.panelAlt, shape)
            .border(2.dp, palette.panelBorder, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label.uppercase(),
            style = TextStyle(
                fontFamily = SansFont,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textMuted,
                letterSpacing = 0.05.em,
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = TextStyle(
                fontFamily = MonoFont,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (accent == StatAccent.GOLD) accentColor else palette.text,
            ),
            maxLines = 1,
        )
    }
}

@Composable
fun GameToggle(
    label: String,
    description: String?,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
) {
    val palette = LocalPalette.current
    val shape = RoundedCornerShape(16)
    val knob = animateDpAsState(
        targetValue = if (checked) 24.dp else 2.dp,
        label = "toggle-knob",
    )

    Row(
        modifier
            .fillMaxWidth()
            .background(palette.panelAlt, shape)
            .border(2.dp, palette.panelBorder, shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                soundEngine.playClick()
                onChange(!checked)
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                Modifier
                    .padding(end = 12.dp)
                    .size(40.dp)
                    .background(palette.panel, RoundedCornerShape(12))
                    .border(2.dp, palette.panelBorder, RoundedCornerShape(12)),
                contentAlignment = Alignment.Center,
            ) {
                CompositionLocalProvider(LocalContentColor provides palette.textAccent) {
                    icon()
                }
            }
        }

        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = SansFont,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.text,
                ),
                maxLines = 1,
            )
            if (description != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = description,
                    style = TextStyle(
                        fontFamily = SansFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.textMuted,
                        lineHeight = 16.sp,
                    ),
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Box(
            Modifier
                .width(52.dp)
                .height(28.dp)
                .background(
                    if (checked) {
                        Brush.verticalGradient(listOf(Color(0xFF34E88A), Color(0xFF059669)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFF475569), Color(0xFF475569)))
                    },
                    RoundedCornerShape(50),
                )
                .border(
                    2.dp,
                    if (checked) Color(0xFFA7F3D0) else Color(0xFF334155),
                    RoundedCornerShape(50),
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                Modifier
                    .offset(x = knob.value)
                    .size(20.dp)
                    .background(Color.White, CircleShape),
            )
        }
    }
}

enum class ModalAccent { GOLD, SAPPHIRE, RUBY, EMERALD }

@Composable
fun GameModal(
    open: Boolean,
    title: String,
    subtitle: String? = null,
    onClose: (() -> Unit)? = null,
    accentHeader: ModalAccent = ModalAccent.SAPPHIRE,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!open) return

    val palette = LocalPalette.current
    val pop = remember { Animatable(0f) }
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

    val headerBrush = when (accentHeader) {
        ModalAccent.GOLD -> Brush.verticalGradient(
            listOf(Color(0xFFFBBF24), Color(0xFFD97706)),
        )
        ModalAccent.RUBY -> Brush.verticalGradient(
            listOf(Color(0xFFFB7185), Color(0xFFE11D48)),
        )
        ModalAccent.EMERALD -> Brush.verticalGradient(
            listOf(Color(0xFF34D399), Color(0xFF059669)),
        )
        ModalAccent.SAPPHIRE -> Brush.verticalGradient(
            listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)),
        )
    }
    val headerText = when (accentHeader) {
        ModalAccent.GOLD, ModalAccent.EMERALD -> Color(0xFF1E1403)
        else -> Color.White
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xC7050816))
            .pointerInput(Unit) {
                detectTapGestures { /* swallow background taps */ }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.padding(16.dp)) {
            GamePanel(
                elevated = true,
                modifier = Modifier
                    .widthIn(max = 384.dp)
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = pop.value
                        scaleY = pop.value
                    },
            ) {
                Column {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(headerBrush)
                            .drawBehind {
                                drawRect(
                                    color = palette.panelBorder,
                                    topLeft = Offset(0f, size.height - 2.dp.toPx()),
                                    size = Size(size.width, 2.dp.toPx()),
                                )
                            }
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = TextStyle(
                                    fontFamily = DisplayFont,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = headerText,
                                ),
                            )
                            if (subtitle != null) {
                                Text(
                                    text = subtitle,
                                    style = TextStyle(
                                        fontFamily = SansFont,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = headerText.copy(alpha = 0.85f),
                                    ),
                                )
                            }
                        }

                        if (onClose != null) {
                            Box(
                                Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(12))
                                    .background(Color(0x33000000), RoundedCornerShape(12))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                    ) {
                                        soundEngine.playClick()
                                        onClose()
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                IconGlyph(
                                    icon = Icons.X,
                                    tint = headerText,
                                    iconSize = 20.dp,
                                )
                            }
                        }
                    }

                    Column(Modifier.padding(20.dp)) {
                        content()
                    }
                }
            }
        }
    }
}

/** The modal card is a fixed max width of 384dp, like the original dialog. */
