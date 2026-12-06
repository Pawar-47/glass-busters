package com.glassblast.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import com.glassblast.app.audio.soundEngine
import com.glassblast.app.audio.voiceCelebrations
import com.glassblast.app.data.SettingsStore
import com.glassblast.app.engine.ClearedCell
import com.glassblast.app.engine.GRID_SIZE
import com.glassblast.app.engine.TrayOptions
import com.glassblast.app.engine.applyCascadePlacement
import com.glassblast.app.engine.applyHammerSmash
import com.glassblast.app.engine.applyPiecePlacement
import com.glassblast.app.engine.canPlacePiece
import com.glassblast.app.engine.countVaultRemainingTargets
import com.glassblast.app.engine.createBoardForMode
import com.glassblast.app.engine.generateTrayPieces
import com.glassblast.app.engine.hasAnyValidMove
import com.glassblast.app.engine.previewCascadeMatches
import com.glassblast.app.engine.previewPlacementClears
import com.glassblast.app.model.AlchemyQuota
import com.glassblast.app.model.BannerTone
import com.glassblast.app.model.ComboBanner
import com.glassblast.app.model.GameMode
import com.glassblast.app.model.GamePhase
import com.glassblast.app.model.GameSettings
import com.glassblast.app.model.GameStats
import com.glassblast.app.model.GlassColor
import com.glassblast.app.model.GridCell
import com.glassblast.app.model.ThemeMode
import com.glassblast.app.model.TrayPiece
import com.glassblast.app.ui.ShardController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

/**
 * The whole game state machine and ruleset, ported one-for-one from the original application.
 */
class GameController(
    context: Context,
    private val scope: CoroutineScope,
) {
    private val store = SettingsStore(context.applicationContext)

    private val initialSetup = createBoardForMode(GameMode.QUEST, 1)
    private val initialTray = generateTrayPieces(
        initialSetup.grid,
        GameMode.QUEST,
        initialSetup.activePalette,
    )

    var settings by mutableStateOf(store.loadSettings())
        private set
    var stats by mutableStateOf(store.loadStats())
        private set

    var phase by mutableStateOf(GamePhase.SPLASH)
    var mode by mutableStateOf(GameMode.QUEST)
        private set
    var returnToPhase by mutableStateOf(GamePhase.TITLE_MENU)
    var settingsOpen by mutableStateOf(false)
    var helpOpen by mutableStateOf(false)

    // Active run state
    var level by mutableStateOf(1)
        private set
    var score by mutableStateOf(0)
        private set
    var isNewBest by mutableStateOf(false)
        private set
    var gameOverReason by mutableStateOf("No remaining moves")
        private set

    var grid by mutableStateOf(initialSetup.grid)
        private set
    var tray by mutableStateOf(initialTray)
        private set
    var activePalette by mutableStateOf(initialSetup.activePalette)
        private set

    // Elixir Quest state
    var bottleGoal by mutableStateOf(initialSetup.bottleGoal)
        private set
    var bottlesCollectedInLevel by mutableStateOf(0)
        private set
    var levelBottleColors by mutableStateOf(extractBottleColors(initialSetup.grid))
        private set

    // Fever Rush 60 state
    var timeLeft by mutableStateOf(60.0)
        private set
    var feverTimeLeft by mutableStateOf(0.0)
        private set
    var feverCharge by mutableStateOf(0)
        private set

    // Prism Cascade & Vault Siege state
    var movesLeft by mutableStateOf(0)
        private set
    var alchemyQuotas by mutableStateOf<List<AlchemyQuota>>(emptyList())
        private set
    var vaultTotalTargets by mutableStateOf(0)
        private set

    // Power-ups & shared progression metrics
    var hammerCount by mutableStateOf(1)
        private set
    var hammerCharge by mutableStateOf(0)
        private set
    var hammerMode by mutableStateOf(false)
        private set

    var streak by mutableStateOf(0)
        private set
    var maxStreakInRun by mutableStateOf(0)
        private set
    var linesInRun by mutableStateOf(0)
        private set
    var bottlesInRun by mutableStateOf(0)
        private set
    var clearedInCurrentHand by mutableStateOf(false)
        private set
    var lastLevelBonus by mutableStateOf(0)
        private set

    // Visual FX state
    var clearingCells by mutableStateOf(emptySet<String>())
        private set
    var shaking by mutableStateOf(false)
        private set
    var banner by mutableStateOf<ComboBanner?>(null)
        private set
    var cascadeAnimating by mutableStateOf(false)
        private set

    // Interaction state
    var selectedUid by mutableStateOf<String?>(null)
    var keyboardCursor by mutableStateOf<Pair<Int, Int>?>(null)

    /** Board bounds in window coordinates, reported by the game stage for shard bursts. */
    var boardBounds by mutableStateOf(Rect.Zero)

    val shards = ShardController()

    private var bannerJob: Job? = null
    private var cascadeJob: Job? = null
    private var announcedNewBest = false
    private var classicClearCounter = 0
    private var pendingRainbowBomb = false

    val activeBestScore: Int
        get() = bestScoreFor(mode)

    val vaultRemaining: Int
        get() = if (mode == GameMode.VAULT) countVaultRemainingTargets(grid) else 0

    val supportsHammer: Boolean
        get() = mode == GameMode.QUEST || mode == GameMode.VAULT || mode == GameMode.CLASSIC

    fun bestScoreFor(mode: GameMode): Int = stats.bestScoreFor(mode)

    fun applySettings(settings: GameSettings) {
        this.settings = settings
        soundEngine.setEnabled(settings.soundEnabled)
        soundEngine.setHapticsEnabled(settings.hapticsEnabled)
        voiceCelebrations.setSettings(settings.soundEnabled, settings.voiceEnabled)
    }

    fun persistStats() {
        store.saveStats(stats)
    }

    fun persistSettings() {
        store.saveSettings(settings)
    }

    private fun clearCascadeTimers() {
        cascadeJob?.cancel()
        cascadeJob = null
        cascadeAnimating = false
    }

    fun startNewRun(targetMode: GameMode = mode) {
        clearCascadeTimers()
        voiceCelebrations.unlock()
        voiceCelebrations.stop()
        val setup = createBoardForMode(targetMode, 1)
        val newTray = generateTrayPieces(setup.grid, targetMode, setup.activePalette)

        mode = targetMode
        level = 1
        score = 0
        isNewBest = false
        announcedNewBest = false
        classicClearCounter = 0
        pendingRainbowBomb = false
        gameOverReason = "No remaining moves for current pieces"
        grid = setup.grid
        tray = newTray
        activePalette = setup.activePalette
        clearingCells = emptySet()

        bottleGoal = setup.bottleGoal
        bottlesCollectedInLevel = 0
        levelBottleColors = extractBottleColors(setup.grid)

        timeLeft = 60.0
        feverTimeLeft = 0.0
        feverCharge = 0

        movesLeft = setup.movesLimit
        alchemyQuotas = setup.quotas
        vaultTotalTargets = setup.sealsTotal

        val hammerSupported =
            targetMode == GameMode.QUEST || targetMode == GameMode.VAULT ||
                targetMode == GameMode.CLASSIC
        hammerCount = if (hammerSupported) 1 else 0
        hammerCharge = 0
        hammerMode = false

        streak = 0
        maxStreakInRun = 0
        linesInRun = 0
        bottlesInRun = 0
        clearedInCurrentHand = false
        selectedUid = null
        keyboardCursor = null
        banner = null
        phase = GamePhase.PLAYING
    }

    fun startNextLevel() {
        clearCascadeTimers()
        val nextLevel = level + 1
        val setup = createBoardForMode(mode, nextLevel)
        val nextTray = generateTrayPieces(setup.grid, mode, setup.activePalette)

        level = nextLevel
        grid = setup.grid
        tray = nextTray
        activePalette = setup.activePalette
        clearingCells = emptySet()
        bottleGoal = setup.bottleGoal
        bottlesCollectedInLevel = 0
        levelBottleColors = extractBottleColors(setup.grid)
        movesLeft = setup.movesLimit
        alchemyQuotas = setup.quotas
        vaultTotalTargets = setup.sealsTotal
        hammerMode = false
        clearedInCurrentHand = false
        selectedUid = null
        keyboardCursor = null
        phase = GamePhase.PLAYING

        stats = stats.copy(
            highestQuestLevel = if (mode == GameMode.QUEST) {
                max(stats.highestQuestLevel, nextLevel)
            } else {
                stats.highestQuestLevel
            },
            highestAlchemyStage = if (mode == GameMode.ALCHEMY) {
                max(stats.highestAlchemyStage, nextLevel)
            } else {
                stats.highestAlchemyStage
            },
            highestVaultStage = if (mode == GameMode.VAULT) {
                max(stats.highestVaultStage, nextLevel)
            } else {
                stats.highestVaultStage
            },
        )
    }

    fun updateSettings(patch: GameSettings) {
        applySettings(patch)
    }

    fun toggleTheme() {
        applySettings(
            settings.copy(
                theme = if (settings.theme == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK,
            ),
        )
    }

    fun toggleSound() {
        applySettings(settings.copy(soundEnabled = !settings.soundEnabled))
    }

    fun openSettings() {
        settingsOpen = true
    }

    fun closeSettings() {
        settingsOpen = false
    }

    fun openHelp() {
        helpOpen = true
    }

    fun closeHelp() {
        helpOpen = false
    }

    fun pause() {
        hammerMode = false
        voiceCelebrations.stop()
        if (phase == GamePhase.PLAYING) phase = GamePhase.PAUSED
    }

    fun resume() {
        if (phase == GamePhase.PAUSED) phase = GamePhase.PLAYING
    }

    fun quitToTitle() {
        clearCascadeTimers()
        hammerMode = false
        selectedUid = null
        phase = GamePhase.TITLE_MENU
    }

    fun showModeSelect(from: GamePhase) {
        returnToPhase = from
        phase = GamePhase.MODE_SELECT
    }

    fun toggleHammer() {
        if (hammerCount > 0) {
            selectedUid = null
            hammerMode = !hammerMode
        }
    }

    fun cancelHammer() {
        if (hammerMode) hammerMode = false
    }

    /** Fever Rush 60 countdown tick, called from the app frame loop. */
    fun updateBlitz(dt: Double) {
        if (phase != GamePhase.PLAYING || mode != GameMode.BLITZ || settingsOpen || helpOpen) {
            return
        }

        feverTimeLeft = max(0.0, feverTimeLeft - dt)
        val next = max(0.0, timeLeft - dt)
        if (next == 0.0 && timeLeft > 0) {
            soundEngine.playGameOver()
            gameOverReason = "60-second clock completed"
            phase = GamePhase.GAME_OVER
        }
        timeLeft = next
    }

    private fun showBanner(nextBanner: ComboBanner) {
        bannerJob?.cancel()
        banner = nextBanner
        bannerJob = scope.launch {
            delay(1450)
            banner = null
        }
    }

    private fun flashClearing(cells: List<ClearedCell>) {
        if (cells.isEmpty()) return
        val keys = cells.map { "${it.row}-${it.col}" }.toSet()
        clearingCells = keys
        spawnCellShards(cells)
        scope.launch {
            delay(240)
            clearingCells = emptySet()
        }
    }

    private fun shakeBoard(durationMs: Long = 230L) {
        shaking = true
        scope.launch {
            delay(durationMs)
            shaking = false
        }
    }

    private fun spawnCellShards(cells: List<ClearedCell>) {
        val rect = boardBounds
        if (rect.width <= 0f) return
        val pad = max(6f, rect.width * 0.022f)
        val step = (rect.width - pad * 2f) / GRID_SIZE

        for (cell in cells) {
            val cx = rect.left + pad + (cell.col + 0.5f) * step
            val cy = rect.top + pad + (cell.row + 0.5f) * step
            shards.burstCell(cx, cy, cell.color, cell.wasBottle)
        }
    }

    private fun updateBestScore(nextScore: Int, linesDelta: Int, bottlesDelta: Int) {
        val previousBest = bestScoreFor(mode)
        if (nextScore > previousBest) {
            isNewBest = true
            if (previousBest > 0 && !announcedNewBest) {
                announcedNewBest = true
                voiceCelebrations.celebrate(4, "Incredible!")
            }
        }

        stats = stats.copy(
            bestScoreQuest = if (mode == GameMode.QUEST) {
                max(stats.bestScoreQuest, nextScore)
            } else {
                stats.bestScoreQuest
            },
            bestScoreBlitz = if (mode == GameMode.BLITZ) {
                max(stats.bestScoreBlitz, nextScore)
            } else {
                stats.bestScoreBlitz
            },
            bestScoreAlchemy = if (mode == GameMode.ALCHEMY) {
                max(stats.bestScoreAlchemy, nextScore)
            } else {
                stats.bestScoreAlchemy
            },
            bestScoreVault = if (mode == GameMode.VAULT) {
                max(stats.bestScoreVault, nextScore)
            } else {
                stats.bestScoreVault
            },
            bestScoreClassic = if (mode == GameMode.CLASSIC) {
                max(stats.bestScoreClassic, nextScore)
            } else {
                stats.bestScoreClassic
            },
            totalLinesCleared = stats.totalLinesCleared + linesDelta,
            totalBottlesCollected = stats.totalBottlesCollected + bottlesDelta,
        )
    }

    private fun triggerVoiceForClear(
        magnitude: Int,
        nextStreak: Int,
        isMegaEvent: Boolean,
    ) {
        val tier = when {
            isMegaEvent || magnitude >= 4 || nextStreak >= 5 -> 4
            magnitude == 3 || nextStreak == 4 -> 3
            magnitude == 2 || nextStreak >= 2 -> 2
            else -> 1
        }
        voiceCelebrations.celebrate(tier)
    }

    fun commitPlacement(piece: TrayPiece, startRow: Int, startCol: Int): Boolean {
        if (cascadeAnimating) return false

        if (!canPlacePiece(grid, piece.shape, startRow, startCol)) {
            soundEngine.playInvalid()
            return false
        }

        hammerMode = false

        val cellCount = piece.shape.cellCount()

        // BRANCH A: PRISM CASCADE MODE (Gravity Drop + Multi-Wave Chain Avalanches)
        if (mode == GameMode.ALCHEMY) {
            val previewHits = previewCascadeMatches(grid, piece, startRow, startCol)
            val willMatch = previewHits.isNotEmpty()
            val nextStreak = if (willMatch) streak + 1 else streak

            val outcome = applyCascadePlacement(
                grid,
                piece,
                startRow,
                startCol,
                alchemyQuotas,
                nextStreak,
            )

            val nextMoves = max(0, movesLeft - 1)
            val updatedTrayAfterUse =
                tray.map { if (it.uid == piece.uid) it.copy(used = true) else it }
            val needTrayRefresh = updatedTrayAfterUse.all { it.used }

            val finalizeCascade: () -> Unit = finalize@{
                cascadeAnimating = false
                clearingCells = emptySet()
                grid = outcome.finalGrid
                alchemyQuotas = outcome.nextQuotas
                movesLeft = nextMoves

                if (outcome.waves.isNotEmpty()) {
                    streak = nextStreak
                    maxStreakInRun = max(maxStreakInRun, nextStreak)
                    linesInRun += outcome.totalCleared
                    clearedInCurrentHand = true
                }

                val nextScore = score + outcome.totalPoints
                score = nextScore
                updateBestScore(nextScore, outcome.totalCleared, 0)

                val allQuotasDone = outcome.nextQuotas.all { it.cleared >= it.target }
                if (allQuotasDone) {
                    val bonus = level * 350 + nextMoves * 40
                    lastLevelBonus = bonus
                    score = nextScore + bonus
                    updateBestScore(nextScore + bonus, 0, 0)
                    voiceCelebrations.celebrate(4, force = true)
                    scope.launch {
                        delay(240)
                        soundEngine.playLevelClear()
                        phase = GamePhase.LEVEL_CLEAR
                    }
                    selectedUid = null
                    return@finalize
                }

                if (nextMoves == 0) {
                    scope.launch {
                        delay(280)
                        soundEngine.playGameOver()
                        gameOverReason = "Out of cascade moves"
                        phase = GamePhase.GAME_OVER
                    }
                    selectedUid = null
                    return@finalize
                }

                var finalTray = updatedTrayAfterUse
                if (needTrayRefresh) {
                    if (outcome.waves.isEmpty() && !clearedInCurrentHand) {
                        streak = 0
                    }
                    clearedInCurrentHand = false
                    finalTray = generateTrayPieces(outcome.finalGrid, GameMode.ALCHEMY, activePalette)
                }
                tray = finalTray
                selectedUid = null

                if (!hasAnyValidMove(outcome.finalGrid, finalTray)) {
                    scope.launch {
                        delay(320)
                        soundEngine.playGameOver()
                        gameOverReason = "Board locked"
                        phase = GamePhase.GAME_OVER
                    }
                }
            }

            if (outcome.waves.isEmpty()) {
                soundEngine.playPlace(cellCount)
                finalizeCascade()
                return true
            }

            // Play sequential gravity cascade waves!
            clearCascadeTimers()
            cascadeAnimating = true
            tray = updatedTrayAfterUse
            selectedUid = null
            grid = outcome.settledInitialGrid
            soundEngine.playPlace(cellCount)

            val stepMs = 340L
            cascadeJob = scope.launch {
                outcome.waves.forEachIndexed { index, wave ->
                    delay(index * stepMs + 60)
                    grid = wave.gridBeforeClear
                    clearingCells = wave.clearedCells.map { "${it.row}-${it.col}" }.toSet()
                    spawnCellShards(wave.clearedCells)

                    soundEngine.playBlast(
                        max(1, wave.clusterCount + (wave.waveIndex - 1)),
                        max(1, nextStreak + wave.waveIndex - 1),
                    )

                    if (settings.shakeEnabled &&
                        (wave.triggeredNova || wave.waveIndex >= 2 || wave.clusterCount >= 2)
                    ) {
                        shaking = true
                        scope.launch {
                            delay(210)
                            shaking = false
                        }
                    }

                    val title = when {
                        wave.triggeredNova -> "PRISMATIC NOVA!"
                        wave.waveIndex >= 3 -> "MEGA CASCADE x${wave.waveIndex}!"
                        wave.waveIndex == 2 -> "CASCADE x2!"
                        wave.clusterCount >= 2 -> "DOUBLE ALCHEMY!"
                        wave.maxClusterSize >= 5 -> "GRAND CLUSTER!"
                        else -> "COLOR SHATTER!"
                    }
                    val subtitle = if (nextStreak >= 2) {
                        "STREAK x$nextStreak · ${wave.clearedCells.size} SHARDS"
                    } else {
                        "${wave.clearedCells.size} CRYSTALS"
                    }

                    showBanner(
                        ComboBanner(
                            id = System.currentTimeMillis() + wave.waveIndex,
                            title = title,
                            subtitle = subtitle,
                            points = wave.pointsEarned,
                            tone = if (wave.triggeredNova || wave.waveIndex >= 2) {
                                BannerTone.RAINBOW
                            } else {
                                BannerTone.GOLD
                            },
                        ),
                    )

                    triggerVoiceForClear(
                        if (wave.triggeredNova) {
                            4
                        } else {
                            wave.waveIndex + wave.clusterCount +
                                (if (wave.maxClusterSize >= 5) 1 else 0) - 1
                        },
                        nextStreak + wave.waveIndex - 1,
                        wave.triggeredNova || wave.waveIndex >= 3,
                    )

                    delay(200)
                    clearingCells = emptySet()
                    grid = wave.gridAfterGravity
                }

                delay(90)
                finalizeCascade()
            }
            return true
        }

        // BRANCH B: LINE-CLEARING MODES (Elixir Quest, Fever Rush 60, Vault Siege, Prism Zenith)
        val preview = previewPlacementClears(grid, piece, startRow, startCol)
        val willClearLines = piece.isRainbowBomb ||
            preview.rowsToClear.size + preview.colsToClear.size > 0
        val nextStreak = if (willClearLines) min(10, streak + 1) else streak

        val feverMult = if (mode == GameMode.BLITZ && feverTimeLeft > 0) 3 else 1
        val outcome = applyPiecePlacement(
            grid,
            piece,
            startRow,
            startCol,
            nextStreak,
            feverMult.toDouble(),
        )

        flashClearing(outcome.clearedCells)
        grid = outcome.nextGrid

        val totalLines = outcome.rowsCleared + outcome.colsCleared
        var triggeredFeverNow = false
        var addedTime = 0

        if (totalLines > 0 || piece.isRainbowBomb) {
            soundEngine.playBlast(max(1, totalLines), nextStreak)
            if (outcome.bottlesCollected > 0 || outcome.stopwatchesCollected > 0) {
                soundEngine.playBottleCollect()
            }
            if (settings.shakeEnabled &&
                (piece.isRainbowBomb || totalLines >= 2 || outcome.bottlesCollected > 0 ||
                    outcome.sealsBroken > 0 || outcome.lasersFired > 0)
            ) {
                shakeBoard()
            }

            // Fever Rush 60 time bonuses & 3x Fever Charge
            if (mode == GameMode.BLITZ) {
                addedTime = totalLines * 4 +
                    (if (totalLines >= 2) (totalLines - 1) * 2 else 0) +
                    outcome.stopwatchesCollected * 8 +
                    outcome.lasersFired * 2
                timeLeft = min(75.0, timeLeft + addedTime)

                if (feverTimeLeft <= 0) {
                    val chargeGain = totalLines + outcome.stopwatchesCollected
                    val nextCharge = feverCharge + chargeGain
                    if (nextCharge >= 4 || totalLines >= 2 || nextStreak >= 3) {
                        triggeredFeverNow = true
                        feverCharge = 0
                        feverTimeLeft = 8.0
                    } else {
                        feverCharge = nextCharge
                    }
                }
            }

            // Charge the Prism Hammer on Elixir Quest, Vault Siege and Prism Zenith
            if (mode == GameMode.QUEST || mode == GameMode.VAULT || mode == GameMode.CLASSIC) {
                val nextVal = hammerCharge + 1
                if (nextVal >= 3) {
                    hammerCount = min(2, hammerCount + 1)
                    hammerCharge = 0
                } else {
                    hammerCharge = nextVal
                }
            }

            // Track Rainbow Bomb progress in Prism Zenith
            if (mode == GameMode.CLASSIC) {
                classicClearCounter += 1
                if (classicClearCounter >= 4) {
                    classicClearCounter = 0
                    pendingRainbowBomb = true
                }
            }

            val lineLabel = when {
                piece.isRainbowBomb -> "RAINBOW BOMB!"
                triggeredFeverNow -> "3X FEVER FRENZY!"
                outcome.lasersFired > 0 -> "LASER CROSSFIRE!"
                totalLines >= 4 -> "MEGA PRISM BLAST!"
                totalLines == 3 -> "TRIPLE SHATTER!"
                totalLines == 2 -> "DOUBLE BLAST!"
                outcome.bottlesCollected > 0 ->
                    if (outcome.splashTriggered) "ELIXIR SPLASH!" else "BOTTLE HARVEST!"
                outcome.sealsBroken > 0 -> "SEAL SHATTERED!"
                else -> "CRYSTAL CLEAR!"
            }

            val subParts = mutableListOf<String>()
            if (nextStreak >= 2) subParts.add("STREAK x$nextStreak")
            if (addedTime > 0) subParts.add("+${addedTime}s TIME")
            if (outcome.bottlesCollected > 0) subParts.add("+${outcome.bottlesCollected} BOTTLE")
            if (outcome.sealsBroken > 0) subParts.add("+${outcome.sealsBroken} SEAL")
            if (outcome.lasersFired > 0) subParts.add("CROSS-BEAM")

            showBanner(
                ComboBanner(
                    id = System.currentTimeMillis(),
                    title = lineLabel,
                    subtitle = if (subParts.isNotEmpty()) subParts.joinToString(" · ") else null,
                    points = outcome.pointsEarned,
                    tone = if (piece.isRainbowBomb || totalLines >= 3 || triggeredFeverNow) {
                        BannerTone.RAINBOW
                    } else {
                        BannerTone.GOLD
                    },
                ),
            )

            triggerVoiceForClear(
                if (piece.isRainbowBomb) 4 else totalLines + outcome.lasersFired,
                nextStreak,
                piece.isRainbowBomb || totalLines >= 4 || triggeredFeverNow ||
                    outcome.stopwatchesCollected > 0 || outcome.lasersFired > 0 ||
                    (outcome.bottlesCollected > 0 && nextStreak >= 2),
            )

            streak = nextStreak
            maxStreakInRun = max(maxStreakInRun, nextStreak)
            linesInRun += max(1, totalLines)
            clearedInCurrentHand = true
        } else {
            soundEngine.playPlace(cellCount)
        }

        val nextScore = score + outcome.pointsEarned
        score = nextScore
        updateBestScore(nextScore, max(0, totalLines), outcome.bottlesCollected)

        val nextBottlesInLevel = bottlesCollectedInLevel + outcome.bottlesCollected
        bottlesCollectedInLevel = nextBottlesInLevel
        bottlesInRun += outcome.bottlesCollected

        // Elixir Quest win check
        if (mode == GameMode.QUEST && nextBottlesInLevel >= bottleGoal) {
            val levelBonus = level * 300
            lastLevelBonus = levelBonus
            score = nextScore + levelBonus
            updateBestScore(nextScore + levelBonus, 0, 0)
            voiceCelebrations.celebrate(4, force = true)
            scope.launch {
                delay(280)
                soundEngine.playLevelClear()
                phase = GamePhase.LEVEL_CLEAR
            }
            selectedUid = null
            return true
        }

        // Vault Siege moves & win check
        if (mode == GameMode.VAULT) {
            val nextMoves = max(0, movesLeft - 1)
            movesLeft = nextMoves
            val remainingTargets = countVaultRemainingTargets(outcome.nextGrid)

            if (remainingTargets == 0) {
                val bonus = level * 400 + nextMoves * 60
                lastLevelBonus = bonus
                score = nextScore + bonus
                updateBestScore(nextScore + bonus, 0, 0)
                voiceCelebrations.celebrate(4, force = true)
                scope.launch {
                    delay(280)
                    soundEngine.playLevelClear()
                    phase = GamePhase.LEVEL_CLEAR
                }
                selectedUid = null
                return true
            }

            if (nextMoves == 0) {
                scope.launch {
                    delay(340)
                    soundEngine.playGameOver()
                    gameOverReason = "Out of vault moves"
                    phase = GamePhase.GAME_OVER
                }
                selectedUid = null
                return true
            }
        }

        // Advance the tray
        var nextTray = tray.map { if (it.uid == piece.uid) it.copy(used = true) else it }
        if (nextTray.all { it.used }) {
            if (!willClearLines && !clearedInCurrentHand) {
                streak = 0
            }
            clearedInCurrentHand = false

            val shouldSpawnRainbow = mode == GameMode.CLASSIC && pendingRainbowBomb
            if (shouldSpawnRainbow) {
                pendingRainbowBomb = false
            }
            nextTray = generateTrayPieces(
                outcome.nextGrid,
                mode,
                activePalette,
                TrayOptions(
                    feverActive = mode == GameMode.BLITZ &&
                        (feverTimeLeft > 0 || triggeredFeverNow),
                    includeRainbowBomb = shouldSpawnRainbow,
                ),
            )
        }

        tray = nextTray
        selectedUid = null

        // Board lock check
        if (!hasAnyValidMove(outcome.nextGrid, nextTray)) {
            scope.launch {
                delay(360)
                soundEngine.playGameOver()
                gameOverReason = "No remaining moves for current pieces"
                phase = GamePhase.GAME_OVER
            }
        }

        return true
    }

    fun handleCellTap(row: Int, col: Int) {
        if (phase != GamePhase.PLAYING || cascadeAnimating) return

        if (hammerMode) {
            useHammer(row, col)
            return
        }

        val uid = selectedUid ?: return
        val piece = tray.firstOrNull { it.uid == uid && !it.used } ?: return

        val rows = piece.shape.rows
        val cols = piece.shape.cols
        val centeredRow = max(0, min(GRID_SIZE - rows, row - rows / 2))
        val centeredCol = max(0, min(GRID_SIZE - cols, col - cols / 2))

        if (canPlacePiece(grid, piece.shape, row, col)) {
            commitPlacement(piece, row, col)
        } else if (canPlacePiece(grid, piece.shape, centeredRow, centeredCol)) {
            commitPlacement(piece, centeredRow, centeredCol)
        } else {
            keyboardCursor = row to col
            soundEngine.playInvalid()
        }
    }

    private fun useHammer(row: Int, col: Int) {
        val result = applyHammerSmash(grid, row, col)
        if (!result.didHit) {
            soundEngine.playInvalid()
            return
        }
        voiceCelebrations.unlock()
        grid = result.nextGrid
        spawnCellShards(
            listOf(
                ClearedCell(row, col, result.smashedColor ?: GlassColor.GOLD, wasBottle = true),
            ),
        )
        soundEngine.playBlast(1, 2)
        if (settings.shakeEnabled) {
            shakeBoard(190)
        }
        hammerCount = max(0, hammerCount - 1)
        hammerMode = false

        val nextScore = score + 80
        score = nextScore
        updateBestScore(nextScore, 0, 0)

        showBanner(
            ComboBanner(
                id = System.currentTimeMillis(),
                title = "HAMMER SMASH!",
                subtitle = "BLOCKER SHATTERED",
                points = 80,
                tone = BannerTone.GOLD,
            ),
        )

        if (mode == GameMode.VAULT && countVaultRemainingTargets(result.nextGrid) == 0) {
            val bonus = level * 400 + movesLeft * 60
            lastLevelBonus = bonus
            score = nextScore + bonus
            updateBestScore(nextScore + bonus, 0, 0)
            voiceCelebrations.celebrate(4, force = true)
            scope.launch {
                delay(260)
                soundEngine.playLevelClear()
                phase = GamePhase.LEVEL_CLEAR
            }
        }
    }

    fun startDrag(piece: TrayPiece) {
        if (phase != GamePhase.PLAYING || cascadeAnimating) return
        voiceCelebrations.unlock()
        soundEngine.playPickup()
        hammerMode = false
    }

    fun selectPiece(piece: TrayPiece) {
        if (piece.used) return
        hammerMode = false
        selectedUid = if (selectedUid == piece.uid) null else piece.uid
        if (selectedUid != null && keyboardCursor == null) {
            keyboardCursor = 3 to 3
        }
    }

    fun isPlaceable(piece: TrayPiece): Boolean =
        !piece.used && com.glassblast.app.engine.canPieceFitAnywhere(grid, piece.shape)

    fun extractBottleColors(cells: List<List<GridCell>>): List<GlassColor> {
        val colors = mutableListOf<GlassColor>()
        for (r in 0 until GRID_SIZE) {
            for (c in 0 until GRID_SIZE) {
                cells[r][c].bottle?.let { colors.add(it) }
            }
        }
        return colors
    }
}
