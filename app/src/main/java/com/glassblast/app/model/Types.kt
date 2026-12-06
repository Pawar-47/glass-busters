package com.glassblast.app.model

/** The six stained-glass jewel materials used by the board, tray and bottles. */
enum class GlassColor {
    RUBY,
    SAPPHIRE,
    EMERALD,
    GOLD,
    AMETHYST,
    TURQUOISE,
}

val GLASS_COLORS: List<GlassColor> = listOf(
    GlassColor.RUBY,
    GlassColor.SAPPHIRE,
    GlassColor.EMERALD,
    GlassColor.GOLD,
    GlassColor.AMETHYST,
    GlassColor.TURQUOISE,
)

/** The five stained-glass puzzle rulesets. */
enum class GameMode {
    QUEST,
    BLITZ,
    ALCHEMY,
    VAULT,
    CLASSIC,
}

/** Top level screen machine, mirroring the original SPLASH → TITLE_MENU → ... flow. */
enum class GamePhase {
    SPLASH,
    TITLE_MENU,
    MODE_SELECT,
    PLAYING,
    PAUSED,
    LEVEL_CLEAR,
    GAME_OVER,
}

enum class ThemeMode {
    DARK,
    LIGHT,
}

/** Mode-specific crystal tiles (Vault Siege / Fever Rush / lasers). */
enum class CellObstacle {
    NONE,
    PILLAR,
    SEAL2,
    SEAL1,
    STOPWATCH,
    LASER,
}

data class GridCell(
    val color: GlassColor? = null,
    val bottle: GlassColor? = null,
    val iceLocked: Boolean = false,
    val obstacle: CellObstacle = CellObstacle.NONE,
    val justPlaced: Boolean = false,
    val clearing: Boolean = false,
) {
    /** Mirrors isCellBlockedForPlacement() from the engine. */
    val isBlockedForPlacement: Boolean
        get() = color != null || bottle != null || obstacle != CellObstacle.NONE

    /** Mirrors isCellFilledForLine(): every obstacle type counts as a filled line cell. */
    val isFilledForLine: Boolean
        get() = color != null || bottle != null || obstacle != CellObstacle.NONE
}

data class PieceShape(
    val id: String,
    val name: String,
    val matrix: List<List<Int>>,
) {
    val rows: Int get() = matrix.size
    val cols: Int get() = matrix[0].size

    fun cellCount(): Int {
        var count = 0
        for (row in matrix) {
            for (value in row) {
                if (value == 1) count++
            }
        }
        return count
    }
}

data class TrayPiece(
    val uid: String,
    val shape: PieceShape,
    val color: GlassColor,
    val cellColors: List<List<GlassColor?>>? = null,
    val isRainbowBomb: Boolean = false,
    val used: Boolean = false,
) {
    /** Per-cell stained-glass color, defaulting to the piece color (Color Alchemy). */
    fun colorAt(row: Int, col: Int): GlassColor {
        val cell = cellColors?.getOrNull(row)?.getOrNull(col)
        return cell ?: color
    }
}

data class AlchemyQuota(
    val color: GlassColor,
    val target: Int,
    val cleared: Int = 0,
)

enum class BannerTone {
    GOLD,
    RUBY,
    SAPPHIRE,
    RAINBOW,
}

data class ComboBanner(
    val id: Long,
    val title: String,
    val subtitle: String?,
    val points: Int,
    val tone: BannerTone,
)

data class GameSettings(
    val theme: ThemeMode = ThemeMode.DARK,
    val soundEnabled: Boolean = true,
    val voiceEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val shakeEnabled: Boolean = true,
)

data class GameStats(
    val bestScoreQuest: Int = 0,
    val bestScoreBlitz: Int = 0,
    val bestScoreAlchemy: Int = 0,
    val bestScoreVault: Int = 0,
    val bestScoreClassic: Int = 0,
    val highestQuestLevel: Int = 1,
    val highestAlchemyStage: Int = 1,
    val highestVaultStage: Int = 1,
    val totalLinesCleared: Int = 0,
    val totalBottlesCollected: Int = 0,
) {
    fun bestScoreFor(mode: GameMode): Int = when (mode) {
        GameMode.QUEST -> bestScoreQuest
        GameMode.BLITZ -> bestScoreBlitz
        GameMode.ALCHEMY -> bestScoreAlchemy
        GameMode.VAULT -> bestScoreVault
        GameMode.CLASSIC -> bestScoreClassic
    }
}
