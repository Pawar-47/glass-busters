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
        name = "Elixir Quest",
        tagline = "Bottle Splash & Prism Hammer",
        description = "Harvest ornate crystal bottles to unleash + shaped elixir splashes! " +
            "Thaw frozen bottle cases, charge your Prism Hammer to smash blockers, and " +
            "conquer endless levels.",
        objective = "Uncork every elixir bottle on each board",
        badgeText = "SIGNATURE",
        gradientStart = 0xFFFBBF24,
        gradientEnd = 0xFFD97706,
        borderHex = 0xFFFDE68A,
        glowRgba = 0x59FBBF24,
        darkHeaderText = true,
    ),
    GameModeInfo(
        id = GameMode.ALCHEMY,
        name = "Prism Cascade",
        tagline = "Gravity Drop & Chain Avalanches",
        description = "True gravity physics! Dropped glass pieces tumble down to stack. " +
            "Connect 4+ matching colors to shatter clusters and trigger multi-wave " +
            "cascading chain reactions!",
        objective = "Complete all color quotas before moves run out",
        badgeText = "GRAVITY CHAIN",
        gradientStart = 0xFFF472B6,
        gradientEnd = 0xFF9333EA,
        borderHex = 0xFFF5D0FE,
        glowRgba = 0x59D946EF,
        darkHeaderText = false,
    ),
    GameModeInfo(
        id = GameMode.BLITZ,
        name = "Fever Rush 60",
        tagline = "Timed Blitz · 3x Fever Frenzy",
        description = "Beat the 60-second clock! Smash +8s stopwatch crystals and " +
            "Cross-Laser Prisms. Fill your Fever Gauge to ignite 3x Score Frenzy with " +
            "rapid-fit power shapes!",
        objective = "Chain fast clears before the clock hits zero",
        badgeText = "TIMED FRENZY",
        gradientStart = 0xFF22D3EE,
        gradientEnd = 0xFF0284C7,
        borderHex = 0xFFA5F3FC,
        glowRgba = 0x5922D3EE,
        darkHeaderText = true,
    ),
    GameModeInfo(
        id = GameMode.VAULT,
        name = "Vault Siege",
        tagline = "Crystal Beams & Fortress Seals",
        description = "Outsmart engineered fortress chambers within strict move limits. " +
            "Fire piercing Cross-Lasers through obsidian pillars to crack 2-hit armored " +
            "seals and relics.",
        objective = "Shatter all fortress seals & relics in time",
        badgeText = "TACTICAL",
        gradientStart = 0xFF34D399,
        gradientEnd = 0xFF059669,
        borderHex = 0xFFA7F3D0,
        glowRgba = 0x5910B981,
        darkHeaderText = true,
    ),
    GameModeInfo(
        id = GameMode.CLASSIC,
        name = "Prism Zenith",
        tagline = "Endless Survival & Rainbow Bombs",
        description = "High-stakes endless survival! Build streaks up to 10x, earn clutch " +
            "Prism Hammers, and unleash Wild Rainbow Bombs that obliterate 3x3 clusters " +
            "anywhere on the grid.",
        objective = "Master streaks & chase the all-time record",
        badgeText = "ENDLESS PRO",
        gradientStart = 0xFF60A5FA,
        gradientEnd = 0xFF2563EB,
        borderHex = 0xFFBFDBFE,
        glowRgba = 0x593B82F6,
        darkHeaderText = false,
    ),
)

val GAME_MODE_MAP: Map<GameMode, GameModeInfo> = GAME_MODES.associateBy { it.id }
