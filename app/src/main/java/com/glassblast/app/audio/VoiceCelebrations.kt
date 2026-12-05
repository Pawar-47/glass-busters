package com.glassblast.app.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import java.util.Locale
import kotlin.math.max

typealias CelebrationTier = Int

private val PHRASE_POOLS: Map<Int, List<String>> = mapOf(
    1 to listOf("Nice job!", "Well done!", "Great move!"),
    2 to listOf("Awesome!", "Excellent!", "Keep it up!"),
    3 to listOf("Amazing!", "Fantastic!", "Brilliant!"),
    4 to listOf("Incredible!", "You're on fire!", "Unstoppable!"),
)

// Curated local female English voices across Android devices
private val PREFERRED_FEMALE_VOICES = listOf(
    "samantha",
    "ava",
    "allison",
    "karen",
    "victoria",
    "microsoft aria",
    "microsoft jenny",
    "microsoft zira",
    "google us english",
    "google uk english female",
    "serena",
    "tessa",
    "moira",
    "fiona",
    "kate",
    "female",
    "woman",
)

private val MALE_VOICE_PATTERN =
    Regex("\\b(david|mark|alex|daniel|fred|george|thomas|guy|ryan|male)\\b", RegexOption.IGNORE_CASE)

/**
 * Warm offline female voice announcements played on major clears, mirrored from the original
 * SpeechSynthesis engine (same phrase pools, cooldown rules and voice scoring).
 */
class VoiceCelebrations {
    private var soundEnabled = true
    private var voiceEnabled = true
    private var tts: TextToSpeech? = null
    private var ready = false
    private var selectedVoice: Voice? = null
    private var lastSpokenAt = 0L
    private var lastTier = 1
    private val recentPhrases = mutableListOf<String>()

    fun init(context: Context) {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ready = true
                try {
                    tts?.language = Locale.US
                } catch (_: Throwable) {
                    // Keep the default locale when US is unavailable
                }
                resolveVoice()
            }
        }
    }

    fun setSettings(soundEnabled: Boolean, voiceEnabled: Boolean) {
        this.soundEnabled = soundEnabled
        this.voiceEnabled = voiceEnabled
        if (!soundEnabled || !voiceEnabled) {
            stop()
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Throwable) {
            // Voice not initialised
        }
    }

    private fun resolveVoice() {
        val engine = tts ?: return
        val voices = try {
            engine.voices
        } catch (_: Throwable) {
            null
        } ?: return

        if (voices.isEmpty()) return

        val englishVoices = voices.filter { it.locale?.language?.lowercase()?.startsWith("en") == true }
        val pool = if (englishVoices.isNotEmpty()) englishVoices else voices

        var best: Voice? = null
        var bestScore = -1

        for (voice in pool) {
            val nameLower = voice.name.lowercase()
            var score = 0
            // Prefer local offline voices first
            if (!voice.isNetworkConnectionRequired) score += 20
            if (nameLower.contains("natural") || nameLower.contains("enhanced")) {
                score += 15
            }
            val matchIndex = PREFERRED_FEMALE_VOICES.indexOfFirst { nameLower.contains(it) }
            if (matchIndex != -1) {
                score += 100 - matchIndex
            }
            // Avoid obviously male voices when female alternatives exist
            if (MALE_VOICE_PATTERN.containsMatchIn(nameLower)) {
                score -= 60
            }
            if (score > bestScore) {
                bestScore = score
                best = voice
            }
        }

        selectedVoice = best
    }

    private fun pickPhrase(tier: Int): String {
        val pool = PHRASE_POOLS[tier] ?: PHRASE_POOLS.getValue(1)
        val fresh = pool.filter { it !in recentPhrases }
        val candidates = if (fresh.isNotEmpty()) fresh else pool
        val chosen = candidates.random()
        recentPhrases.add(chosen)
        while (recentPhrases.size > 3) recentPhrases.removeAt(0)
        return chosen
    }

    /**
     * Announces an achievement using a warm offline female voice + musical shimmer chime.
     * Prevents overlapping speech, respects cooldowns and skips duplicate phrases.
     */
    fun celebrate(tier: CelebrationTier, customPhrase: String? = null): String? {
        if (!soundEnabled || !voiceEnabled) return null

        val now = System.currentTimeMillis()
        val minCooldown = if (tier == 4) 1200L else 2800L

        // Prevent rapid-fire overlap unless a Tier 4 milestone overrides a lower tier
        if (now - lastSpokenAt < minCooldown && !(tier == 4 && lastTier < 4)) {
            return null
        }

        val phrase = customPhrase ?: pickPhrase(tier)
        lastSpokenAt = now
        lastTier = max(lastTier, tier)

        // Play warm crystalline shimmer chime synchronised with the announcement
        soundEngine.playAchievementChime(tier)

        val engine = tts
        if (engine != null && ready) {
            try {
                engine.stop()
                if (selectedVoice == null) resolveVoice()
                selectedVoice?.let { engine.voice = it }
                engine.setPitch(if (tier >= 3) 1.1f else 1.06f)
                engine.setSpeechRate(if (tier >= 3) 1.05f else 1.02f)
                engine.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "glass-blast-celebration")
            } catch (_: Throwable) {
                // Fallback chime already played above
            }
        }

        return phrase
    }
}

val voiceCelebrations = VoiceCelebrations()
