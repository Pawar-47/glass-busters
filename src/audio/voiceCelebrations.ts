import { soundEngine } from './soundEngine';

export type CelebrationTier = 1 | 2 | 3 | 4;

const PHRASE_POOLS: Record<CelebrationTier, string[]> = {
  1: ['Nice job!', 'Well done!', 'Great move!'],
  2: ['Awesome!', 'Excellent!', 'Keep it up!'],
  3: ['Amazing!', 'Fantastic!', 'Brilliant!'],
  4: ['Incredible!', "You're on fire!", 'Unstoppable!'],
};

// Curated local female English voices across Android, iOS, macOS, Windows, ChromeOS
const PREFERRED_FEMALE_VOICES = [
  'samantha',
  'ava',
  'allison',
  'karen',
  'victoria',
  'microsoft aria',
  'microsoft jenny',
  'microsoft zira',
  'google us english',
  'google uk english female',
  'serena',
  'tessa',
  'moira',
  'fiona',
  'kate',
  'female',
  'woman',
];

class VoiceCelebrationEngine {
  private soundEnabled = true;
  private voiceEnabled = true;
  private selectedVoice: SpeechSynthesisVoice | null = null;
  private voicesLoaded = false;
  private lastSpokenAt = 0;
  private lastTier: CelebrationTier = 1;
  private recentPhrases: string[] = [];

  constructor() {
    if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
      this.resolveVoice();
      window.speechSynthesis.addEventListener?.('voiceschanged', () => {
        this.resolveVoice();
      });
    }
  }

  public setSettings(soundEnabled: boolean, voiceEnabled: boolean) {
    this.soundEnabled = soundEnabled;
    this.voiceEnabled = voiceEnabled;
    if (!soundEnabled || !voiceEnabled) {
      this.stop();
    }
  }

  public stop() {
    if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
      try {
        window.speechSynthesis.cancel();
      } catch {
        // Ignore if unsupported
      }
    }
  }

  private resolveVoice() {
    if (typeof window === 'undefined' || !('speechSynthesis' in window)) return;
    try {
      const voices = window.speechSynthesis.getVoices();
      if (!voices || voices.length === 0) return;
      this.voicesLoaded = true;

      const englishVoices = voices.filter((v) =>
        v.lang.toLowerCase().startsWith('en')
      );
      const pool = englishVoices.length > 0 ? englishVoices : voices;

      // Prefer local offline female voices first
      let best: SpeechSynthesisVoice | null = null;
      let bestScore = -1;

      for (const voice of pool) {
        const nameLower = voice.name.toLowerCase();
        let score = 0;
        if (voice.localService) score += 20;
        if (nameLower.includes('natural') || nameLower.includes('enhanced')) {
          score += 15;
        }
        const matchIndex = PREFERRED_FEMALE_VOICES.findIndex((kw) =>
          nameLower.includes(kw)
        );
        if (matchIndex !== -1) {
          score += 100 - matchIndex;
        }
        // Avoid obviously male voices if female alternatives exist
        if (
          /\b(david|mark|alex|daniel|fred|george|thomas|guy|ryan|male)\b/i.test(
            nameLower
          )
        ) {
          score -= 60;
        }
        if (score > bestScore) {
          bestScore = score;
          best = voice;
        }
      }

      this.selectedVoice = best;
    } catch {
      // Ignore voice enumeration failures
    }
  }

  private pickPhrase(tier: CelebrationTier): string {
    const pool = PHRASE_POOLS[tier];
    const fresh = pool.filter((p) => !this.recentPhrases.includes(p));
    const candidates = fresh.length > 0 ? fresh : pool;
    const chosen = candidates[Math.floor(Math.random() * candidates.length)];
    this.recentPhrases = [...this.recentPhrases.slice(-2), chosen];
    return chosen;
  }

  /**
   * Announces an achievement using a warm offline female voice + musical shimmer chime.
   * Prevents overlapping speech, respects cooldowns, and skips duplicate phrases.
   */
  public celebrate(tier: CelebrationTier, customPhrase?: string): string | null {
    if (!this.soundEnabled || !this.voiceEnabled) return null;

    const now = Date.now();
    const minCooldown = tier === 4 ? 1200 : 2800;

    // Prevent rapid-fire overlap unless a Tier 4 major milestone overrides a lower tier
    if (now - this.lastSpokenAt < minCooldown && !(tier === 4 && this.lastTier < 4)) {
      return null;
    }

    const phrase = customPhrase ?? this.pickPhrase(tier);
    this.lastSpokenAt = now;
    this.lastTier = tier;

    // Play warm crystalline shimmer chime synchronized with the announcement
    soundEngine.playAchievementChime(tier);

    if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
      try {
        if (!this.voicesLoaded) this.resolveVoice();
        // Cancel queued speech so announcements never pile up
        window.speechSynthesis.cancel();

        const utter = new SpeechSynthesisUtterance(phrase);
        if (this.selectedVoice) {
          utter.voice = this.selectedVoice;
        }
        utter.lang = this.selectedVoice?.lang || 'en-US';
        // Warm, upbeat, natural cadence
        utter.pitch = tier >= 3 ? 1.1 : 1.06;
        utter.rate = tier >= 3 ? 1.05 : 1.02;
        utter.volume = 0.88;

        window.speechSynthesis.speak(utter);
      } catch {
        // Fallback chime already played above
      }
    }

    return phrase;
  }
}

export const voiceCelebrations = new VoiceCelebrationEngine();
