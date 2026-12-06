package com.glassblast.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.glassblast.app.audio.voiceCelebrations
import com.glassblast.app.model.GAME_MODE_MAP
import com.glassblast.app.model.CellObstacle
import com.glassblast.app.model.GameMode
import com.glassblast.app.model.GameSettings
import com.glassblast.app.model.ThemeMode
import com.glassblast.app.ui.ChipShape
import com.glassblast.app.ui.ControlShape
import com.glassblast.app.ui.DisplayFont
import com.glassblast.app.ui.GameButton
import com.glassblast.app.ui.GameButtonSize
import com.glassblast.app.ui.GameButtonVariant
import com.glassblast.app.ui.GameModal
import com.glassblast.app.ui.GameStatTile
import com.glassblast.app.ui.GameToggle
import com.glassblast.app.ui.GlassBlock
import com.glassblast.app.ui.GlassBottleToken
import com.glassblast.app.ui.IconGlyph
import com.glassblast.app.ui.Icons
import com.glassblast.app.ui.LocalPalette
import com.glassblast.app.ui.ModalAccent
import com.glassblast.app.ui.ObstacleTile
import com.glassblast.app.ui.RainbowBombTile
import com.glassblast.app.ui.SansFont
import com.glassblast.app.ui.StatAccent
import com.glassblast.app.ui.grouped

@Composable
fun PauseModal(
    open: Boolean,
    score: Int,
    level: Int,
    mode: GameMode,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onSwitchMode: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHelp: () -> Unit,
    onQuitToTitle: () -> Unit,
) {
    val modeInfo = GAME_MODE_MAP.getValue(mode)
    val stageText = when (mode) {
        GameMode.QUEST -> "Level $level"
        GameMode.ALCHEMY -> "Stage $level"
        GameMode.VAULT -> "Vault $level"
        else -> modeInfo.tagline
    }

    GameModal(
        open = open,
        title = "Game Paused",
        subtitle = "${modeInfo.name} · $stageText",
        onClose = onResume,
        accentHeader = ModalAccent.SAPPHIRE,
    ) {
        Box(Modifier.fillMaxWidth()) {
            GameStatTile(
                label = "Current Score",
                value = score.grouped(),
                accent = StatAccent.GOLD,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.height(16.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            GameButton(
                onClick = onResume,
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
                    text = "Resume Game",
                    style = TextStyle(
                        fontFamily = DisplayFont,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1E1403),
                    ),
                )
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GameButton(
                    onClick = onRestart,
                    variant = GameButtonVariant.SECONDARY,
                    size = GameButtonSize.MD,
                    modifier = Modifier.weight(1f),
                ) {
                    IconGlyph(icon = Icons.RotateCcw, tint = Color.White, iconSize = 16.dp)
                    Text(
                        text = "Restart",
                        style = TextStyle(
                            fontFamily = DisplayFont,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        ),
                    )
                }
                GameButton(
                    onClick = onSwitchMode,
                    variant = GameButtonVariant.SECONDARY,
                    size = GameButtonSize.MD,
                    modifier = Modifier.weight(1f),
                ) {
                    IconGlyph(icon = Icons.Grid, tint = Color.White, iconSize = 16.dp)
                    Text(
                        text = "Modes",
                        style = TextStyle(
                            fontFamily = DisplayFont,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        ),
                    )
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GameButton(
                    onClick = onOpenSettings,
                    variant = GameButtonVariant.NEUTRAL,
                    size = GameButtonSize.MD,
                    modifier = Modifier.weight(1f),
                ) {
                    IconGlyph(icon = Icons.Settings, tint = Color.White, iconSize = 16.dp)
                    Text(
                        text = "Settings",
                        style = TextStyle(
                            fontFamily = DisplayFont,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        ),
                    )
                }
                GameButton(
                    onClick = onOpenHelp,
                    variant = GameButtonVariant.NEUTRAL,
                    size = GameButtonSize.MD,
                    modifier = Modifier.weight(1f),
                ) {
                    IconGlyph(icon = Icons.BookOpen, tint = Color.White, iconSize = 16.dp)
                    Text(
                        text = "Guide",
                        style = TextStyle(
                            fontFamily = DisplayFont,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        ),
                    )
                }
            }

            GameButton(
                onClick = onQuitToTitle,
                variant = GameButtonVariant.DANGER,
                size = GameButtonSize.MD,
                fullWidth = true,
            ) {
                IconGlyph(icon = Icons.House, tint = Color.White, iconSize = 16.dp)
                Text(
                    text = "Main Menu",
                    style = TextStyle(
                        fontFamily = DisplayFont,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    ),
                )
            }
        }
    }
}

@Composable
fun SettingsModal(
    open: Boolean,
    settings: GameSettings,
    onClose: () -> Unit,
    onUpdate: (GameSettings) -> Unit,
) {
    val isDark = settings.theme == ThemeMode.DARK

    GameModal(
        open = open,
        title = "Game Settings",
        subtitle = "Customize lighting, audio, and tactile feedback",
        onClose = onClose,
        accentHeader = ModalAccent.SAPPHIRE,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            GameToggle(
                label = if (isDark) "Obsidian Dark Theme" else "Sunlit Light Theme",
                description = "Rich studio lighting & high-contrast solid surfaces",
                checked = isDark,
                onChange = { dark ->
                    onUpdate(
                        settings.copy(
                            theme = if (dark) ThemeMode.DARK else ThemeMode.LIGHT,
                        ),
                    )
                },
                icon = {
                    IconGlyph(
                        icon = if (isDark) Icons.Moon else Icons.Sun,
                        tint = LocalPalette.current.textAccent,
                        iconSize = 20.dp,
                    )
                },
            )

            GameToggle(
                label = "Crystal Sound Effects",
                description = "Glass chimes, shatter harmonics & fanfare",
                checked = settings.soundEnabled,
                onChange = { onUpdate(settings.copy(soundEnabled = it)) },
                icon = {
                    IconGlyph(
                        icon = Icons.Volume2,
                        tint = LocalPalette.current.textAccent,
                        iconSize = 20.dp,
                    )
                },
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                GameToggle(
                    label = "Voice Celebrations",
                    description = "Warm offline female praise on clears, streaks & milestones",
                    checked = settings.voiceEnabled,
                    onChange = { enabled ->
                        onUpdate(settings.copy(voiceEnabled = enabled))
                        if (enabled) {
                            voiceCelebrations.unlock()
                            voiceCelebrations.celebrate(1, "Nice job!", force = true)
                        }
                    },
                    icon = {
                        IconGlyph(
                            icon = Icons.MessageSquareHeart,
                            tint = LocalPalette.current.textAccent,
                            iconSize = 20.dp,
                        )
                    },
                )
                if (settings.voiceEnabled) {
                    Box(
                        Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        GameButton(
                            onClick = { voiceCelebrations.testVoice() },
                            variant = GameButtonVariant.NEUTRAL,
                            size = GameButtonSize.SM,
                        ) {
                            Text(
                                text = "Test Voice Celebration",
                                style = TextStyle(
                                    fontFamily = SansFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LocalPalette.current.textAccent,
                                ),
                            )
                        }
                    }
                }
            }

            GameToggle(
                label = "Haptic Vibration",
                description = "Tactile pulse feedback on supported devices",
                checked = settings.hapticsEnabled,
                onChange = { onUpdate(settings.copy(hapticsEnabled = it)) },
                icon = {
                    IconGlyph(
                        icon = Icons.Smartphone,
                        tint = LocalPalette.current.textAccent,
                        iconSize = 20.dp,
                    )
                },
            )

            GameToggle(
                label = "Impact Screen Shake",
                description = "Subtle punch on multi-line glass blasts",
                checked = settings.shakeEnabled,
                onChange = { onUpdate(settings.copy(shakeEnabled = it)) },
                icon = {
                    IconGlyph(
                        icon = Icons.Zap,
                        tint = LocalPalette.current.textAccent,
                        iconSize = 20.dp,
                    )
                },
            )
        }

        Spacer(Modifier.height(16.dp))

        GameButton(
            onClick = onClose,
            variant = GameButtonVariant.PRIMARY,
            size = GameButtonSize.MD,
            fullWidth = true,
        ) {
            Text(
                text = "Done",
                style = TextStyle(
                    fontFamily = DisplayFont,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1E1403),
                ),
            )
        }
    }
}

@Composable
fun HowToPlayModal(open: Boolean, onClose: () -> Unit) {
    val palette = LocalPalette.current

    GameModal(
        open = open,
        title = "How to Play",
        subtitle = "Master all five stained-glass puzzle modes",
        onClose = onClose,
        accentHeader = ModalAccent.GOLD,
    ) {
        Column(
            Modifier
                .height(460.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HelpRow(
                title = "Elixir Quest",
                body = "Harvest bottles to trigger + elixir splashes, thaw frozen cases, " +
                    "and smash blockers with your Prism Hammer.",
                icon = {
                    GlassBottleToken(
                        color = com.glassblast.app.model.GlassColor.GOLD,
                        compact = true,
                    )
                },
                accent = Color(0xFFFDE68A),
            )
            HelpRow(
                title = "Prism Cascade",
                body = "Gravity drops blocks downward! Link 4+ matching colors to shatter " +
                    "clusters, ignite multi-wave cascades, and blast 6+ 3x3 Novas.",
                icon = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Box(Modifier.weight(1f).height(18.dp)) {
                                GlassBlock(color = com.glassblast.app.model.GlassColor.RUBY)
                            }
                            Box(Modifier.weight(1f).height(18.dp)) {
                                GlassBlock(color = com.glassblast.app.model.GlassColor.AMETHYST)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Box(Modifier.weight(1f).height(18.dp)) {
                                GlassBlock(color = com.glassblast.app.model.GlassColor.TURQUOISE)
                            }
                            Box(Modifier.weight(1f).height(18.dp)) {
                                GlassBlock(color = com.glassblast.app.model.GlassColor.GOLD)
                            }
                        }
                    }
                },
                accent = palette.panelBorder,
            )
            HelpRow(
                title = "Fever Rush 60",
                body = "Beat the 60s clock! Grab +8s stopwatches, fire Cross-Lasers, and " +
                    "fill the Fever gauge for 3x Score Frenzy!",
                icon = { ObstacleTile(obstacle = CellObstacle.STOPWATCH) },
                accent = palette.panelBorder,
            )
            HelpRow(
                title = "Vault Siege",
                body = "Aim Cross-Lasers and lines around obsidian pillars to crack 2-hit " +
                    "armored seals and relics before moves expire.",
                icon = { ObstacleTile(obstacle = CellObstacle.SEAL1) },
                accent = palette.panelBorder,
            )
            HelpRow(
                title = "Prism Zenith",
                body = "Endless survival! Build 10x streaks, earn Prism Hammers, and detonate " +
                    "Wild Rainbow Bombs for 3x3 + cross blasts.",
                icon = { RainbowBombTile() },
                accent = palette.panelBorder,
            )
        }

        Spacer(Modifier.height(16.dp))

        GameButton(
            onClick = onClose,
            variant = GameButtonVariant.PRIMARY,
            size = GameButtonSize.MD,
            fullWidth = true,
        ) {
            Text(
                text = "Got It",
                style = TextStyle(
                    fontFamily = DisplayFont,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1E1403),
                ),
            )
        }
    }
}

@Composable
private fun HelpRow(
    title: String,
    body: String,
    icon: @Composable () -> Unit,
    accent: Color,
) {
    val palette = LocalPalette.current

    Row(
        Modifier
            .fillMaxWidth()
            .background(palette.panelAlt, ControlShape)
            .border(2.dp, accent, ControlShape)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
            icon()
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = DisplayFont,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.text,
                ),
            )
            Text(
                text = body,
                style = TextStyle(
                    fontFamily = SansFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textMuted,
                    lineHeight = 17.sp,
                ),
            )
        }
    }
}

@Composable
fun LevelClearModal(
    open: Boolean,
    mode: GameMode,
    level: Int,
    levelBonus: Int,
    score: Int,
    onNextLevel: () -> Unit,
) {
    val title = when (mode) {
        GameMode.ALCHEMY -> "Stage $level Synthesized"
        GameMode.VAULT -> "Vault $level Unlocked"
        else -> "Level $level Cleared"
    }
    val subtitle = when (mode) {
        GameMode.ALCHEMY -> "All cascade crystal quotas fulfilled"
        GameMode.VAULT -> "Every fortress seal & relic shattered"
        else -> "All elixir bottles uncorked"
    }

    GameModal(
        open = open,
        title = title,
        subtitle = subtitle,
        accentHeader = ModalAccent.EMERALD,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(48.dp)) {
                GlassBottleToken(color = com.glassblast.app.model.GlassColor.RUBY)
            }
            Spacer(Modifier.width(12.dp))
            Box(Modifier.size(56.dp)) {
                GlassBottleToken(color = com.glassblast.app.model.GlassColor.GOLD)
            }
            Spacer(Modifier.width(12.dp))
            Box(Modifier.size(48.dp)) {
                GlassBottleToken(color = com.glassblast.app.model.GlassColor.TURQUOISE)
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GameStatTile(
                label = "Stage Bonus",
                value = "+$levelBonus",
                accent = StatAccent.EMERALD,
                modifier = Modifier.weight(1f),
            )
            GameStatTile(
                label = "Total Score",
                value = score.grouped(),
                accent = StatAccent.GOLD,
                modifier = Modifier.weight(1f),
            )
        }

        GameButton(
            onClick = onNextLevel,
            variant = GameButtonVariant.PRIMARY,
            size = GameButtonSize.LG,
            fullWidth = true,
        ) {
            IconGlyph(icon = Icons.Sparkles, tint = Color(0xFF1E1403), iconSize = 20.dp)
            Text(
                text = when (mode) {
                    GameMode.VAULT -> "Start Vault ${level + 1}"
                    GameMode.ALCHEMY -> "Start Stage ${level + 1}"
                    else -> "Start Level ${level + 1}"
                },
                style = TextStyle(
                    fontFamily = DisplayFont,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1E1403),
                ),
            )
            IconGlyph(icon = Icons.ArrowRight, tint = Color(0xFF1E1403), iconSize = 20.dp)
        }
    }
}

@Composable
fun GameOverModal(
    open: Boolean,
    reason: String,
    score: Int,
    bestScore: Int,
    isNewBest: Boolean,
    mode: GameMode,
    level: Int,
    linesCleared: Int,
    bottlesCollected: Int,
    maxStreak: Int,
    onPlayAgain: () -> Unit,
    onSwitchMode: () -> Unit,
    onMainMenu: () -> Unit,
) {
    val palette = LocalPalette.current
    val modeInfo = GAME_MODE_MAP.getValue(mode)

    val title = when {
        isNewBest -> "New High Score!"
        mode == GameMode.BLITZ -> "Time's Up!"
        mode == GameMode.VAULT || mode == GameMode.ALCHEMY -> "Out of Moves"
        else -> "Board Locked"
    }

    GameModal(
        open = open,
        title = title,
        subtitle = "${modeInfo.name} · $reason",
        accentHeader = if (isNewBest) ModalAccent.GOLD else ModalAccent.RUBY,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (isNewBest) {
                Row(
                    Modifier
                        .padding(bottom = 8.dp)
                        .background(Color(0xFFFBBF24), ChipShape)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    IconGlyph(
                        icon = Icons.Crown,
                        tint = Color(0xFF0F172A),
                        iconSize = 14.dp,
                        filled = true,
                    )
                    Text(
                        text = "NEW PERSONAL RECORD",
                        style = TextStyle(
                            fontFamily = SansFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.05.em,
                            color = Color(0xFF0F172A),
                        ),
                    )
                }
            }

            Text(
                text = "FINAL SCORE",
                style = TextStyle(
                    fontFamily = SansFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.08.em,
                    color = palette.textMuted,
                ),
            )
            Text(
                text = score.grouped(),
                style = TextStyle(
                    fontFamily = com.glassblast.app.ui.MonoFont,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    color = palette.textAccent,
                ),
            )
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GameStatTile(
                label = "Best Score",
                value = bestScore.grouped(),
                accent = StatAccent.GOLD,
                modifier = Modifier.weight(1f),
            )
            GameStatTile(
                label = when (mode) {
                    GameMode.QUEST -> "Level Reached"
                    GameMode.ALCHEMY -> "Stage Reached"
                    GameMode.VAULT -> "Vault Reached"
                    else -> "Best Streak"
                },
                value = when (mode) {
                    GameMode.QUEST, GameMode.ALCHEMY, GameMode.VAULT -> level.toString()
                    else -> "x${maxOf(1, maxStreak)}"
                },
                accent = StatAccent.SAPPHIRE,
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GameStatTile(
                label = if (mode == GameMode.ALCHEMY) "Crystals Cleared" else "Lines Blasted",
                value = linesCleared.toString(),
                accent = StatAccent.EMERALD,
                modifier = Modifier.weight(1f),
            )
            GameStatTile(
                label = if (mode == GameMode.QUEST) "Bottles Won" else "Peak Streak",
                value = if (mode == GameMode.QUEST) {
                    bottlesCollected.toString()
                } else {
                    "x${maxOf(1, maxStreak)}"
                },
                accent = StatAccent.GOLD,
                modifier = Modifier.weight(1f),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            GameButton(
                onClick = onPlayAgain,
                variant = GameButtonVariant.PRIMARY,
                size = GameButtonSize.LG,
                fullWidth = true,
            ) {
                IconGlyph(icon = Icons.RotateCcw, tint = Color(0xFF1E1403), iconSize = 20.dp)
                Text(
                    text = "Play Again",
                    style = TextStyle(
                        fontFamily = DisplayFont,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1E1403),
                    ),
                )
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GameButton(
                    onClick = onSwitchMode,
                    variant = GameButtonVariant.SECONDARY,
                    size = GameButtonSize.MD,
                    modifier = Modifier.weight(1f),
                ) {
                    IconGlyph(icon = Icons.Grid, tint = Color.White, iconSize = 16.dp)
                    Text(
                        text = "Modes",
                        style = TextStyle(
                            fontFamily = DisplayFont,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        ),
                    )
                }
                GameButton(
                    onClick = onMainMenu,
                    variant = GameButtonVariant.NEUTRAL,
                    size = GameButtonSize.MD,
                    modifier = Modifier.weight(1f),
                ) {
                    IconGlyph(icon = Icons.House, tint = Color.White, iconSize = 16.dp)
                    Text(
                        text = "Home",
                        style = TextStyle(
                            fontFamily = DisplayFont,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        ),
                    )
                }
            }
        }
    }
}
