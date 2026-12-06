package com.glassblast.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.glassblast.app.model.GAME_MODES
import com.glassblast.app.model.GameMode
import com.glassblast.app.model.GameStats
import com.glassblast.app.ui.ControlShape
import com.glassblast.app.ui.DisplayFont
import com.glassblast.app.ui.GameButton
import com.glassblast.app.ui.GameButtonSize
import com.glassblast.app.ui.GameButtonVariant
import com.glassblast.app.ui.GameIconButton
import com.glassblast.app.ui.GamePanel
import com.glassblast.app.ui.IconGlyph
import com.glassblast.app.ui.Icons
import com.glassblast.app.ui.LocalPalette
import com.glassblast.app.ui.PanelShape
import com.glassblast.app.ui.SansFont
import com.glassblast.app.ui.grouped

@Composable
fun ModeSelectScreen(
    currentMode: GameMode,
    stats: GameStats,
    onSelectAndPlay: (GameMode) -> Unit,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val palette = LocalPalette.current

    Column(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Row(
            Modifier
                .widthIn(max = 768.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameIconButton(
                label = "Back to home",
                variant = GameButtonVariant.NEUTRAL,
                onClick = onBack,
            ) {
                IconGlyph(icon = Icons.ArrowLeft, tint = Color.White, iconSize = 20.dp)
            }

            Column(
                Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Select Game Mode",
                    style = TextStyle(
                        fontFamily = DisplayFont,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.text,
                        textAlign = TextAlign.Center,
                        letterSpacing = (-0.025).em,
                    ),
                )
                Text(
                    text = "Five distinct stained-glass puzzle rulesets",
                    style = TextStyle(
                        fontFamily = SansFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textMuted,
                        textAlign = TextAlign.Center,
                    ),
                )
            }

            GameIconButton(
                label = "Settings",
                variant = GameButtonVariant.NEUTRAL,
                onClick = onOpenSettings,
            ) {
                IconGlyph(icon = Icons.Settings, tint = Color(0xFFFDE68A), iconSize = 20.dp)
            }
        }

        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    Modifier.widthIn(max = 768.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    for (modeInfo in GAME_MODES) {
                        val isActive = modeInfo.id == currentMode
                        val best = stats.bestScoreFor(modeInfo.id)
                        val headerTextColor =
                            if (modeInfo.darkHeaderText) Color(0xFF0F172A) else Color.White

                        GamePanel(elevated = true, modifier = Modifier.fillMaxWidth()) {
                            Column {
                                // Colorful mode header strip
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    Color(modeInfo.gradientStart),
                                                    Color(modeInfo.gradientEnd),
                                                ),
                                            ),
                                        )
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = modeInfo.badgeText,
                                        style = TextStyle(
                                            fontFamily = DisplayFont,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 0.06.em,
                                            color = headerTextColor,
                                        ),
                                    )
                                    if (isActive) {
                                        Box(
                                            Modifier
                                                .background(
                                                    Color(0x33000000),
                                                    RoundedCornerShape(6.dp),
                                                )
                                                .padding(horizontal = 8.dp, vertical = 2.dp),
                                        ) {
                                            Text(
                                                text = "LAST PLAYED",
                                                style = TextStyle(
                                                    fontFamily = SansFont,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Black,
                                                    letterSpacing = 0.04.em,
                                                    color = headerTextColor,
                                                ),
                                            )
                                        }
                                    }
                                }

                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(2.dp)
                                        .background(palette.panelBorder),
                                )

                                Column(
                                    Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Box(
                                            Modifier
                                                .size(60.dp)
                                                .background(
                                                    palette.panelAlt,
                                                    PanelShape,
                                                )
                                                .border(
                                                    2.dp,
                                                    Color(modeInfo.borderHex),
                                                    PanelShape,
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            ModeEmblem(
                                                mode = modeInfo.id,
                                                size = EmblemSize.MEDIUM,
                                            )
                                        }

                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                text = modeInfo.name,
                                                style = TextStyle(
                                                    fontFamily = DisplayFont,
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = palette.text,
                                                    letterSpacing = (-0.025).em,
                                                ),
                                            )
                                            Text(
                                                text = modeInfo.tagline,
                                                style = TextStyle(
                                                    fontFamily = SansFont,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.textAccent,
                                                ),
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = modeInfo.description,
                                                style = TextStyle(
                                                    fontFamily = SansFont,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = palette.textMuted,
                                                    lineHeight = 18.sp,
                                                ),
                                            )
                                        }
                                    }

                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            Modifier
                                                .background(
                                                    palette.panelAlt,
                                                    ControlShape,
                                                )
                                                .border(
                                                    1.dp,
                                                    palette.panelBorder,
                                                    ControlShape,
                                                )
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            IconGlyph(
                                                icon = Icons.Crown,
                                                tint = Color(0xFFFBBF24),
                                                iconSize = 14.dp,
                                            )
                                            Text(
                                                text = "Best:",
                                                style = TextStyle(
                                                    fontFamily = SansFont,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.textMuted,
                                                ),
                                            )
                                            Text(
                                                text = best.grouped(),
                                                style = TextStyle(
                                                    fontFamily = com.glassblast.app.ui.MonoFont,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = palette.text,
                                                ),
                                            )
                                        }

                                        GameButton(
                                            onClick = { onSelectAndPlay(modeInfo.id) },
                                            variant = if (modeInfo.id == GameMode.QUEST) {
                                                GameButtonVariant.PRIMARY
                                            } else {
                                                GameButtonVariant.SECONDARY
                                            },
                                            size = GameButtonSize.SM,
                                        ) {
                                            IconGlyph(
                                                icon = Icons.Play,
                                                tint = if (modeInfo.id == GameMode.QUEST) {
                                                    Color(0xFF1E1403)
                                                } else {
                                                    Color.White
                                                },
                                                iconSize = 14.dp,
                                                filled = true,
                                            )
                                            Text(
                                                text = "Play ${modeInfo.name}",
                                                style = TextStyle(
                                                    fontFamily = DisplayFont,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (modeInfo.id == GameMode.QUEST) {
                                                        Color(0xFF1E1403)
                                                    } else {
                                                        Color.White
                                                    },
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
