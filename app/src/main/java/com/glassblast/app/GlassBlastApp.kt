package com.glassblast.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.glassblast.app.audio.soundEngine
import com.glassblast.app.audio.voiceCelebrations
import com.glassblast.app.model.GameMode
import com.glassblast.app.model.GamePhase
import com.glassblast.app.screens.GameOverModal
import com.glassblast.app.screens.GameStage
import com.glassblast.app.screens.HowToPlayModal
import com.glassblast.app.screens.LevelClearModal
import com.glassblast.app.screens.ModeSelectScreen
import com.glassblast.app.screens.PauseModal
import com.glassblast.app.screens.SettingsModal
import com.glassblast.app.screens.SplashScreen
import com.glassblast.app.screens.TitleScreen
import com.glassblast.app.ui.BackdropVariant
import com.glassblast.app.ui.LocalPalette
import com.glassblast.app.ui.ShardOverlay
import com.glassblast.app.ui.StageBackdrop
import com.glassblast.app.ui.paletteFor
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min

@Composable
fun GlassBlastApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val controller = remember { GameController(context, scope) }
    val palette = paletteFor(controller.settings.theme)

    LaunchedEffect(Unit) {
        soundEngine.init(context)
        voiceCelebrations.init(context)
        soundEngine.setEnabled(controller.settings.soundEnabled)
        soundEngine.setHapticsEnabled(controller.settings.hapticsEnabled)
        voiceCelebrations.setSettings(
            controller.settings.soundEnabled,
            controller.settings.voiceEnabled,
        )
    }

    LaunchedEffect(controller.settings) {
        controller.persistSettings()
        soundEngine.setEnabled(controller.settings.soundEnabled)
        soundEngine.setHapticsEnabled(controller.settings.hapticsEnabled)
        voiceCelebrations.setSettings(
            controller.settings.soundEnabled,
            controller.settings.voiceEnabled,
        )
    }

    LaunchedEffect(controller.stats) {
        controller.persistStats()
    }

    // Keep the transparent system bars legible on both the dark and sunlit themes
    val view = LocalView.current
    val theme = controller.settings.theme
    LaunchedEffect(theme) {
        val window = (view.context as? android.app.Activity)?.window ?: return@LaunchedEffect
        val bars = WindowCompat.getInsetsController(window, view)
        val light = theme == com.glassblast.app.model.ThemeMode.LIGHT
        bars.isAppearanceLightStatusBars = light
        bars.isAppearanceLightNavigationBars = light
    }

    // Time Blitz countdown loop
    LaunchedEffect(controller.phase, controller.mode) {
        if (controller.phase != GamePhase.PLAYING || controller.mode != GameMode.BLITZ) {
            return@LaunchedEffect
        }
        var last = System.nanoTime()
        while (controller.phase == GamePhase.PLAYING &&
            controller.mode == GameMode.BLITZ
        ) {
            delay(100)
            val now = System.nanoTime()
            val dt = min((now - last) / 1_000_000_000.0, 0.25)
            last = now
            controller.updateBlitz(dt)
        }
    }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(controller.phase) {
        if (controller.phase == GamePhase.PLAYING) {
            try {
                focusRequester.requestFocus()
            } catch (_: Throwable) {
                // Focus not attached yet
            }
        }
    }

    // Android back gesture mirrors the in-game navigation instead of closing the app
    BackHandler(enabled = controller.settingsOpen || controller.helpOpen) {
        controller.closeSettings()
        controller.closeHelp()
    }
    BackHandler(
        enabled = !controller.settingsOpen && !controller.helpOpen &&
            controller.phase == GamePhase.PLAYING,
    ) {
        controller.pause()
    }
    BackHandler(
        enabled = !controller.settingsOpen && !controller.helpOpen &&
            controller.phase == GamePhase.PAUSED,
    ) {
        controller.quitToTitle()
    }
    BackHandler(
        enabled = !controller.settingsOpen && !controller.helpOpen &&
            controller.phase == GamePhase.MODE_SELECT,
    ) {
        controller.phase = controller.returnToPhase
    }

    CompositionLocalProvider(LocalPalette provides palette) {
        Box(Modifier.fillMaxSize().background(palette.bg)) {
            val backdropVariant = when (controller.phase) {
                GamePhase.SPLASH,
                GamePhase.TITLE_MENU,
                GamePhase.MODE_SELECT,
                -> BackdropVariant.TITLE

                else -> BackdropVariant.STAGE
            }

            StageBackdrop(
                theme = controller.settings.theme,
                variant = backdropVariant,
            )

            when (controller.phase) {
                GamePhase.SPLASH -> SplashScreen(
                    theme = controller.settings.theme,
                    onComplete = { controller.phase = GamePhase.TITLE_MENU },
                )

                GamePhase.TITLE_MENU -> TitleScreen(
                    mode = controller.mode,
                    stats = controller.stats,
                    theme = controller.settings.theme,
                    onStartGame = { controller.startNewRun(controller.mode) },
                    onOpenModeSelect = { controller.showModeSelect(GamePhase.TITLE_MENU) },
                    onOpenSettings = { controller.openSettings() },
                    onOpenHelp = { controller.openHelp() },
                    onToggleTheme = { controller.toggleTheme() },
                )

                GamePhase.MODE_SELECT -> ModeSelectScreen(
                    currentMode = controller.mode,
                    stats = controller.stats,
                    onSelectAndPlay = { selected -> controller.startNewRun(selected) },
                    onBack = { controller.phase = controller.returnToPhase },
                    onOpenSettings = { controller.openSettings() },
                )

                else -> {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .focusRequester(focusRequester)
                            .focusable()
                            .onPreviewKeyEvent { event -> handleKey(controller, event) },
                    ) {
                        GameStage(
                            controller = controller,
                            onPause = { controller.pause() },
                            onToggleTheme = { controller.toggleTheme() },
                            onToggleSound = { controller.toggleSound() },
                        )
                    }

                    PauseModal(
                        open = controller.phase == GamePhase.PAUSED &&
                            !controller.settingsOpen &&
                            !controller.helpOpen,
                        score = controller.score,
                        level = controller.level,
                        mode = controller.mode,
                        onResume = { controller.resume() },
                        onRestart = { controller.startNewRun(controller.mode) },
                        onSwitchMode = { controller.showModeSelect(GamePhase.PAUSED) },
                        onOpenSettings = { controller.openSettings() },
                        onOpenHelp = { controller.openHelp() },
                        onQuitToTitle = { controller.quitToTitle() },
                    )

                    LevelClearModal(
                        open = controller.phase == GamePhase.LEVEL_CLEAR,
                        mode = controller.mode,
                        level = controller.level,
                        levelBonus = controller.lastLevelBonus,
                        score = controller.score,
                        onNextLevel = { controller.startNextLevel() },
                    )

                    GameOverModal(
                        open = controller.phase == GamePhase.GAME_OVER,
                        reason = controller.gameOverReason,
                        score = controller.score,
                        bestScore = controller.activeBestScore,
                        isNewBest = controller.isNewBest,
                        mode = controller.mode,
                        level = controller.level,
                        linesCleared = controller.linesInRun,
                        bottlesCollected = controller.bottlesInRun,
                        maxStreak = controller.maxStreakInRun,
                        onPlayAgain = { controller.startNewRun(controller.mode) },
                        onSwitchMode = { controller.showModeSelect(GamePhase.TITLE_MENU) },
                        onMainMenu = { controller.quitToTitle() },
                    )
                }
            }

            // Crystal shard bursts sit above the board but below dialogs
            ShardOverlay(controller = controller.shards)

            SettingsModal(
                open = controller.settingsOpen,
                settings = controller.settings,
                onClose = { controller.closeSettings() },
                onUpdate = { controller.updateSettings(it) },
            )

            HowToPlayModal(
                open = controller.helpOpen,
                onClose = { controller.closeHelp() },
            )
        }
    }
}

private fun handleKey(controller: GameController, event: KeyEvent): Boolean {
    if (event.type != KeyEventType.KeyDown) return false

    val native = event.nativeKeyEvent
    val code = native.keyCode

    if (controller.settingsOpen || controller.helpOpen) {
        if (code == android.view.KeyEvent.KEYCODE_ESCAPE) {
            controller.closeSettings()
            controller.closeHelp()
            return true
        }
        return false
    }

    if (controller.phase == GamePhase.TITLE_MENU) {
        if (code == android.view.KeyEvent.KEYCODE_ENTER ||
            code == android.view.KeyEvent.KEYCODE_SPACE
        ) {
            controller.startNewRun(controller.mode)
            return true
        }
        return false
    }

    if (controller.phase == GamePhase.MODE_SELECT &&
        code == android.view.KeyEvent.KEYCODE_ESCAPE
    ) {
        controller.phase = controller.returnToPhase
        return true
    }

    if (controller.phase == GamePhase.PLAYING) {
        when (code) {
            android.view.KeyEvent.KEYCODE_ESCAPE,
            android.view.KeyEvent.KEYCODE_P,
            -> {
                controller.pause()
                return true
            }

            android.view.KeyEvent.KEYCODE_1,
            android.view.KeyEvent.KEYCODE_2,
            android.view.KeyEvent.KEYCODE_3,
            -> {
                val index = code - android.view.KeyEvent.KEYCODE_1
                val piece = controller.tray.getOrNull(index)
                if (piece != null && !piece.used) {
                    soundEngine.playPickup()
                    controller.cancelHammer()
                    controller.selectedUid = piece.uid
                    if (controller.keyboardCursor == null) {
                        controller.keyboardCursor = 3 to 3
                    }
                }
                return true
            }

            android.view.KeyEvent.KEYCODE_DPAD_UP -> return moveCursor(controller, -1, 0)
            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> return moveCursor(controller, 1, 0)
            android.view.KeyEvent.KEYCODE_DPAD_LEFT -> return moveCursor(controller, 0, -1)
            android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> return moveCursor(controller, 0, 1)

            android.view.KeyEvent.KEYCODE_ENTER,
            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
            android.view.KeyEvent.KEYCODE_SPACE,
            -> {
                val uid = controller.selectedUid ?: return false
                val piece = controller.tray.firstOrNull { it.uid == uid && !it.used }
                    ?: return false
                val cursor = controller.keyboardCursor ?: (3 to 3)
                controller.commitPlacement(piece, cursor.first, cursor.second)
                return true
            }
        }
    } else if (controller.phase == GamePhase.PAUSED &&
        code == android.view.KeyEvent.KEYCODE_ESCAPE
    ) {
        controller.resume()
        return true
    }

    return false
}

private fun moveCursor(controller: GameController, deltaRow: Int, deltaCol: Int): Boolean {
    if (controller.selectedUid == null) return false
    val cursor = controller.keyboardCursor ?: (3 to 3)
    val row = max(0, min(7, cursor.first + deltaRow))
    val col = max(0, min(7, cursor.second + deltaCol))
    controller.keyboardCursor = row to col
    return true
}
