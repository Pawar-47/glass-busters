package com.glassblast.app.audio

import android.content.Context
import android.os.Handler
import android.os.Looper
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

// Priority female voice names across Android TTS engines
private val PREFERRED_FEMALE_PATTERNS = listOf(
    "microsoft aria",
    "microsoft jenny",
    "microsoft zira",
    "microsoft hazel",
    "samantha",
    "ava",
    "allison",
    "karen",
    "victoria",
    "google us english",
    "google uk english female",
    "serena",
    "tessa",
    "moira",
    "fiona",
    "kate",
    "en-us-x-sfg",
    "en-us-x-tpf",
    "en-us-x-iob",
    "en-gb-x-gba",
    "female",
    "woman",
)

private val LIKELY_MALE_PATTERN = Regex(
    "\\b(david|mark|alex|daniel|fred|george|thomas|guy|ryan|richard|james|oliver|arthur" +
        "|male|en-us-x-iom|en-us-x-tpd)\\b",
    RegexOption.IGNORE_CASE,
)

/**
 * Warm offline female voice announcements with the same phrase pools, cooldowns and
 * voice scoring as the original engine. The Android TTS engine needs no gesture unlock;
 * declarations stay for parity with the web implementation.
 */
class VoiceCelebrations {
    private var soundEnabled = true
    private var voiceEnabled = true
    private var tts: TextToSpeech? = null
    private var ready = false
    private var selectedVoice: Voice? = null
    private var unlocked = false
    private var lastSpokenAt = 0L
    private var lastTier = 1
    private val recentPhrases = mutableListOf<String>()
    private val handler = Handler(Looper.getMainLooper())
    private var pendingSpeak: Runnable? = null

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

    fun unlock() {
        resolveVoice()
        if (unlocked) return
        unlocked = true
        try {
            tts?.stop()
        } catch (_: Throwable) {
            // Engine not ready yet
        }
    }

    fun stop() {
        pendingSpeak?.let { handler.removeCallbacks(it) }
        pendingSpeak = null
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

        val englishVoices = voices.filter {
            it.locale?.language?.lowercase()?.startsWith("en") == true
        }
        val pool = if (englishVoices.isNotEmpty()) englishVoices else voices

        var best: Voice? = null
        var bestScore = -999

        for (voice in pool) {
            val nameLower = voice.name.lowercase()
            var score = 0
            if (!voice.isNetworkConnectionRequired) score += 25
            if (nameLower.contains("natural") || nameLower.contains("enhanced")) {
                score += 18
            }
            val matchIndex = PREFERRED_FEMALE_PATTERNS.indexOfFirst { nameLower.contains(it) }
            if (matchIndex != -1) {
                score += 120 - matchIndex * 2
            }
            if (LIKELY_MALE_PATTERN.containsMatchIn(nameLower)) {
                score -= 90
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
     * Plays an encouraging offline female voice celebration with a synchronized shimmer chime.
     * Respects cooldowns, avoids overlapping speech and only interrupts for a forced tier 4.
     */
    fun celebrate(
        tier: CelebrationTier,
        phrase: String? = null,
        force: Boolean = false,
    ): String? {
        if (!force && (!soundEnabled || !voiceEnabled)) return null

        val now = System.currentTimeMillis()
        val minCooldown = if (tier == 4) 1200L else 2200L

        if (!force && now - lastSpokenAt < minCooldown && !(tier == 4 && lastTier < 4)) {
            return null
        }

        val chosen = phrase ?: pickPhrase(tier)
        lastSpokenAt = now
        lastTier = max(lastTier, tier)

        if (soundEnabled) {
            soundEngine.playAchievementChime(tier)
        }

        val engine = tts ?: return chosen

        pendingSpeak?.let { handler.removeCallbacks(it) }
        pendingSpeak = null

        val speaking = try {
            engine.isSpeaking
        } catch (_: Throwable) {
            false
        }

        if (speaking) {
            if (tier < 4 && !force) {
                // Do not interrupt active speech with lower-tier praise
                return chosen
            }
            try {
                engine.stop()
            } catch (_: Throwable) {
                // Ignore engine stop races
            }
        }

        val runnable = Runnable {
            pendingSpeak = null
            speakNow(engine, chosen, tier)
        }
        // Wait 60ms after stopping before speaking again, as the original engine does
        pendingSpeak = runnable
        handler.postDelayed(runnable, 60)

        return chosen
    }

    private fun speakNow(engine: TextToSpeech, phrase: String, tier: Int) {
        try {
            resolveVoice()
            selectedVoice?.let { engine.voice = it }
            // Warm, cheerful, encouraging female pitch & cadence
            engine.setPitch(if (tier >= 3) 1.14f else 1.1f)
            engine.setSpeechRate(if (tier >= 3) 1.03f else 1.0f)
            engine.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "glass-blast-celebration")
        } catch (_: Throwable) {
            // The chime already provided feedback
        }
    }

    fun testVoice(): String {
        unlock()
        return celebrate(3, "Amazing! Keep it up!", force = true) ?: "Amazing! Keep it up!"
    }

    @Suppress("unused")
    private fun isReady(): Boolean = ready
}

val voiceCelebrations = VoiceCelebrations()
