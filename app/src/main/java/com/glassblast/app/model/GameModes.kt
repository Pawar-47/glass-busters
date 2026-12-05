package com.glassblast.app.model

/**
 * Mode showcase metadata used by the title plaque and the Mode Select cards.
 * Gradient stop lists mirror the original CSS `linear-gradient(135deg, ...)`.
 */
data class GameModeInfo(
    val id: GameMode,
    val name: String,
    val tagline: String,
    val description: String,
    val objective: String,
    val badgeText: String,
    val gradientStart: Long,
    val gradientEnd: Long,
    val borderHex: Long,
    val glowRgba: Long,
    val darkHeaderText: Boolean,
)

val GAME_MODES: List<GameModeInfo> = listOf(
    GameModeInfo(
        id = GameMode.QUEST,
        name = "Bottle Quest",
        tagline = "Signature Crystal Harvest",
        description = "Place luminous glass shapes on the 8x8 grid and shatter rows or " +
            "columns across ornate elixir bottles to advance through escalating levels.",
        objective = "Collect all crystal bottles on each board",
        badgeText = "MAIN MODE",
        gradientStart = 0xFFFBBF24,
        gradientEnd = 0xFFD97706,
        borderHex = 0xFFFDE68A,
        glowRgba = 0x59FBBF24,
        darkHeaderText = true,
    ),
    GameModeInfo(
        id = GameMode.BLITZ,
        name = "Time Blitz",
        tagline = "60-Second Arcade Rush",
        description = "Race a ticking 60-second clock! Every cleared line adds bonus " +
            "seconds, stopwatch crystals grant +8s, and multi-line combos ignite 2x Prism Fever.",
        objective = "Maximize score before the timer hits zero",
        badgeText = "TIMED RUSH",
        gradientStart = 0xFF22D3EE,
        gradientEnd = 0xFF0284C7,
        borderHex = 0xFFA5F3FC,
        glowRgba = 0x5922D3EE,
        darkHeaderText = true,
    ),
    GameModeInfo(
        id = GameMode.ALCHEMY,
        name = "Color Alchemy",
        tagline = "Cluster Match-4 Synthesis",
        description = "No line clears here — place stained-glass pieces to connect 4 or " +
            "more matching colors! Clusters of 6+ unleash a 3x3 Prismatic Nova.",
        objective = "Fulfill every color quota before moves run out",
        badgeText = "COLOR PUZZLE",
        gradientStart = 0xFFF472B6,
        gradientEnd = 0xFF9333EA,
        borderHex = 0xFFF5D0FE,
        glowRgba = 0x59D946EF,
        darkHeaderText = false,
    ),
    GameModeInfo(
        id = GameMode.VAULT,
        name = "Vault Breaker",
        tagline = "Limited-Moves Chamber Puzzle",
        description = "Solve engineered crystal chambers with strict move limits. " +
            "Crack 2-hit armored seals, route around obsidian pillars, and claim hidden relics.",
        objective = "Shatter all seals & relics within the move cap",
        badgeText = "TACTICAL",
        gradientStart = 0xFF34D399,
        gradientEnd = 0xFF059669,
        borderHex = 0xFFA7F3D0,
        glowRgba = 0x5910B981,
        darkHeaderText = true,
    ),
    GameModeInfo(
        id = GameMode.CLASSIC,
        name = "Classic Endless",
        tagline = "Pure Zen Block Survival",
        description = "Untimed 8x8 stained-glass puzzle purity. Keep the grid open, " +
            "chain consecutive clears for soaring streaks, and chase your all-time high score.",
        objective = "Survive as long as possible & build streaks",
        badgeText = "ENDLESS",
        gradientStart = 0xFF60A5FA,
        gradientEnd = 0xFF2563EB,
        borderHex = 0xFFBFDBFE,
        glowRgba = 0x593B82F6,
        darkHeaderText = false,
    ),
)

val GAME_MODE_MAP: Map<GameMode, GameModeInfo> = GAME_MODES.associateBy { it.id }
