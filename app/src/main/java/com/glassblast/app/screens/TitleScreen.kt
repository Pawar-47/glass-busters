package com.glassblast.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.glassblast.app.model.GAME_MODE_MAP
import com.glassblast.app.model.CellObstacle
import com.glassblast.app.model.GameMode
import com.glassblast.app.model.GameStats
import com.glassblast.app.model.ThemeMode
import com.glassblast.app.ui.ControlShape
import com.glassblast.app.ui.DisplayFont
import com.glassblast.app.ui.GameButton
import com.glassblast.app.ui.GameButtonSize
import com.glassblast.app.ui.GameButtonVariant
import com.glassblast.app.ui.GameIconButton
import com.glassblast.app.ui.GamePanel
import com.glassblast.app.ui.GameStatTile
import com.glassblast.app.ui.GlassBlastLogo
import com.glassblast.app.ui.GlassBlock
import com.glassblast.app.ui.GlassBottleToken
import com.glassblast.app.ui.IconGlyph
import com.glassblast.app.ui.Icons
import com.glassblast.app.ui.LocalPalette
import com.glassblast.app.ui.LogoSize
import com.glassblast.app.ui.ObstacleTile
import com.glassblast.app.ui.PanelShape
import com.glassblast.app.ui.Radii
import com.glassblast.app.ui.RainbowBombTile
import com.glassblast.app.ui.SansFont
import com.glassblast.app.ui.StatAccent

enum class EmblemSize { SMALL, MEDIUM }

@Composable
fun ModeEmblem(mode: GameMode, modifier: Modifier = Modifier, size: EmblemSize = EmblemSize.MEDIUM) {
    val dimension = if (size == EmblemSize.SMALL) 40.dp else 48.dp

    when (mode) {
        GameMode.QUEST -> Box(Modifier.size(dimension)) {
            GlassBottleToken(color = com.glassblast.app.model.GlassColor.GOLD, compact = true)
        }

        GameMode.BLITZ -> Box(Modifier.size(dimension).padding(2.dp)) {
            ObstacleTile(obstacle = CellObstacle.STOPWATCH)
        }

        GameMode.ALCHEMY -> Column(
            Modifier
                .size(dimension)
                .padding(2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    GlassBlock(color = com.glassblast.app.model.GlassColor.RUBY)
                }
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    GlassBlock(color = com.glassblast.app.model.GlassColor.AMETHYST)
                }
            }
            Row(
                Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    GlassBlock(color = com.glassblast.app.model.GlassColor.TURQUOISE)
                }
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    GlassBlock(color = com.glassblast.app.model.GlassColor.GOLD)
                }
            }
        }

        GameMode.VAULT -> Box(Modifier.size(dimension).padding(2.dp)) {
            ObstacleTile(obstacle = CellObstacle.SEAL1)
        }

        GameMode.CLASSIC -> Box(Modifier.size(dimension).padding(2.dp)) {
            RainbowBombTile()
        }
    }
}

@Composable
fun TitleScreen(
    mode: GameMode,
    stats: GameStats,
    theme: ThemeMode,
    onStartGame: () -> Unit,
    onOpenModeSelect: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHelp: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val modeInfo = GAME_MODE_MAP.getValue(mode)
    val palette = LocalPalette.current

    val activeBest = stats.bestScoreFor(mode)

    val secondaryLabel = when (mode) {
        GameMode.QUEST -> "Top Level"
        GameMode.ALCHEMY -> "Top Stage"
        GameMode.VAULT -> "Top Vault"
        GameMode.BLITZ -> "Time Limit"
        GameMode.CLASSIC -> "Lines Blasted"
    }

    val secondaryValue = when (mode) {
        GameMode.QUEST -> "Lv ${stats.highestQuestLevel}"
        GameMode.ALCHEMY -> "Stg ${stats.highestAlchemyStage}"
        GameMode.VAULT -> "Vlt ${stats.highestVaultStage}"
        GameMode.BLITZ -> "60.0s"
        GameMode.CLASSIC -> stats.totalLinesCleared.toString()
    }

    Column(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Top utility row
        Row(
            Modifier.widthIn(max = 448.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GameIconButton(
                    label = if (theme == ThemeMode.DARK) {
                        "Switch to light theme"
                    } else {
                        "Switch to dark theme"
                    },
                    variant = GameButtonVariant.NEUTRAL,
                    onClick = onToggleTheme,
                ) {
                    IconGlyph(
                        icon = if (theme == ThemeMode.DARK) Icons.Sun else Icons.Moon,
                        tint = if (theme == ThemeMode.DARK) Color(0xFFFCD34D) else Color(0xFFBAE6FD),
                        iconSize = 20.dp,
                    )
                }
                GameIconButton(
                    label = "How to play",
                    variant = GameButtonVariant.NEUTRAL,
                    onClick = onOpenHelp,
                ) {
                    IconGlyph(icon = Icons.BookOpen, tint = Color(0xFFBAE6FD), iconSize = 20.dp)
                }
                GameIconButton(
                    label = "Settings",
                    variant = GameButtonVariant.NEUTRAL,
                    onClick = onOpenSettings,
                ) {
                    IconGlyph(icon = Icons.Settings, tint = Color(0xFFFDE68A), iconSize = 20.dp)
                }
            }
        }

        // Center brand identity
        Column(
            Modifier.widthIn(max = 448.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GlassBlastLogo(size = LogoSize.HERO)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Five luminous stained-glass puzzle experiences",
                style = TextStyle(
                    fontFamily = SansFont,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (theme == ThemeMode.DARK) Color(0xFFE2E8F0) else Color(0xFF1E293B),
                    textAlign = TextAlign.Center,
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = if (theme == ThemeMode.DARK) Color(0xD9000000) else Color(0xE6FFFFFF),
                        offset = Offset(0f, 2f),
                        blurRadius = 8f,
                    ),
                ),
            )
        }

        // Bottom launch panel
        GamePanel(
            elevated = true,
            modifier = Modifier
                .widthIn(max = 448.dp)
                .fillMaxWidth(),
        ) {
            Column(Modifier.padding(16.dp)) {
                // Selected mode showcase plaque
                Box(
                    Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            drawRoundRect(
                                color = Color(modeInfo.glowRgba),
                                topLeft = Offset(0f, 6.dp.toPx()),
                                size = Size(size.width, size.height),
                                cornerRadius = CornerRadius(Radii.panel.toPx()),
                            )
                        }
                        .clip(PanelShape)
                        .background(palette.panelAlt, PanelShape)
                        .border(2.dp, Color(modeInfo.borderHex), PanelShape)
                        .clickable(
                            interactionSource = androidx.compose.runtime.remember {
                                MutableInteractionSource()
                            },
                            indication = null,
                        ) { onOpenModeSelect() }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ModeEmblem(mode = mode, size = EmblemSize.MEDIUM)

                        Column(Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                IconGlyph(
                                    icon = modeIcon(mode),
                                    tint = Color(0xFFFBBF24),
                                    iconSize = 14.dp,
                                )
                                Text(
                                    text = modeInfo.name,
                                    style = TextStyle(
                                        fontFamily = DisplayFont,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = palette.text,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = modeInfo.tagline,
                                style = TextStyle(
                                    fontFamily = SansFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textMuted,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Box(
                            Modifier
                                .clip(ControlShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(modeInfo.gradientStart), Color(modeInfo.gradientEnd)),
                                    ),
                                    ControlShape,
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = "SWITCH",
                                style = TextStyle(
                                    fontFamily = DisplayFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = when (mode) {
                                        GameMode.QUEST, GameMode.VAULT -> Color(0xFF0F172A)
                                        else -> Color.White
                                    },
                                    letterSpacing = 0.05.em,
                                ),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GameStatTile(
                        label = "Best Score",
                        value = com.glassblast.app.ui.groupedOf(activeBest),
                        accent = StatAccent.GOLD,
                        modifier = Modifier.weight(1f),
                    )
                    GameStatTile(
                        label = secondaryLabel,
                        value = if (mode == GameMode.CLASSIC) {
                            com.glassblast.app.ui.groupedOf(stats.totalLinesCleared)
                        } else {
                            secondaryValue
                        },
                        accent = StatAccent.EMERALD,
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GameButton(
                        onClick = onStartGame,
                        variant = GameButtonVariant.PRIMARY,
                        size = GameButtonSize.LG,
                        fullWidth = true,
                    ) {
                        IconGlyph(
                            icon = Icons.Play,
                            tint = Color(0xFF1E1403),
                            iconSize = 20.dp,
                            filled = true,
                        )
                        Text(
                            text = "Play ${modeInfo.name}",
                            style = TextStyle(
                                fontFamily = DisplayFont,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF1E1403),
                            ),
                        )
                    }

                    GameButton(
                        onClick = onOpenModeSelect,
                        variant = GameButtonVariant.SECONDARY,
                        size = GameButtonSize.MD,
                        fullWidth = true,
                    ) {
                        IconGlyph(icon = Icons.Grid, tint = Color.White, iconSize = 16.dp)
                        Text(
                            text = "Explore All 5 Game Modes",
                            style = TextStyle(
                                fontFamily = DisplayFont,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                            ),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconGlyph(icon = Icons.Crown, tint = Color(0xFFF59E0B), iconSize = 14.dp)
                    Text(
                        text = modeInfo.objective,
                        style = TextStyle(
                            fontFamily = SansFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textMuted,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

internal fun modeIcon(mode: GameMode) = when (mode) {
    GameMode.QUEST -> Icons.Sparkles
    GameMode.BLITZ -> Icons.Clock
    GameMode.ALCHEMY -> Icons.Layers
    GameMode.VAULT -> Icons.Shield
    GameMode.CLASSIC -> Icons.Infinity
}
