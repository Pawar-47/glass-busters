import type { GameMode } from '../types/game';

export interface GameModeInfo {
  id: GameMode;
  name: string;
  tagline: string;
  description: string;
  objective: string;
  badgeText: string;
  accentGradient: string;
  borderHex: string;
  shadowHex: string;
  iconBg: string;
  glowRgba: string;
}

export const GAME_MODES: GameModeInfo[] = [
  {
    id: 'quest',
    name: 'Bottle Quest',
    tagline: 'Signature Crystal Harvest',
    description:
      'Place luminous glass shapes on the 8x8 grid and shatter rows or columns across ornate elixir bottles to advance through escalating levels.',
    objective: 'Collect all crystal bottles on each board',
    badgeText: 'MAIN MODE',
    accentGradient: 'linear-gradient(135deg, #FBBF24 0%, #D97706 100%)',
    borderHex: '#FDE68A',
    shadowHex: '#92400E',
    iconBg: '#78350F',
    glowRgba: 'rgba(251, 191, 36, 0.35)',
  },
  {
    id: 'blitz',
    name: 'Time Blitz',
    tagline: '60-Second Arcade Rush',
    description:
      'Race a ticking 60-second clock! Every cleared line adds bonus seconds, stopwatch crystals grant +8s, and multi-line combos ignite 2x Prism Fever.',
    objective: 'Maximize score before the timer hits zero',
    badgeText: 'TIMED RUSH',
    accentGradient: 'linear-gradient(135deg, #22D3EE 0%, #0284C7 100%)',
    borderHex: '#A5F3FC',
    shadowHex: '#075985',
    iconBg: '#0C4A6E',
    glowRgba: 'rgba(34, 211, 238, 0.35)',
  },
  {
    id: 'alchemy',
    name: 'Color Alchemy',
    tagline: 'Cluster Match-4 Synthesis',
    description:
      'No line clears here — place stained-glass pieces to connect 4 or more matching colors! Clusters of 6+ unleash a 3x3 Prismatic Nova.',
    objective: 'Fulfill every color quota before moves run out',
    badgeText: 'COLOR PUZZLE',
    accentGradient: 'linear-gradient(135deg, #F472B6 0%, #9333EA 100%)',
    borderHex: '#F5D0FE',
    shadowHex: '#581C87',
    iconBg: '#4C1D95',
    glowRgba: 'rgba(217, 70, 239, 0.35)',
  },
  {
    id: 'vault',
    name: 'Vault Breaker',
    tagline: 'Limited-Moves Chamber Puzzle',
    description:
      'Solve engineered crystal chambers with strict move limits. Crack 2-hit armored seals, route around obsidian pillars, and claim hidden relics.',
    objective: 'Shatter all seals & relics within the move cap',
    badgeText: 'TACTICAL',
    accentGradient: 'linear-gradient(135deg, #34D399 0%, #059669 100%)',
    borderHex: '#A7F3D0',
    shadowHex: '#065F46',
    iconBg: '#064E3B',
    glowRgba: 'rgba(16, 185, 129, 0.35)',
  },
  {
    id: 'classic',
    name: 'Classic Endless',
    tagline: 'Pure Zen Block Survival',
    description:
      'Untimed 8x8 stained-glass puzzle purity. Keep the grid open, chain consecutive clears for soaring streaks, and chase your all-time high score.',
    objective: 'Survive as long as possible & build streaks',
    badgeText: 'ENDLESS',
    accentGradient: 'linear-gradient(135deg, #60A5FA 0%, #2563EB 100%)',
    borderHex: '#BFDBFE',
    shadowHex: '#1E3A8A',
    iconBg: '#1E3A8A',
    glowRgba: 'rgba(59, 130, 246, 0.35)',
  },
];

export const GAME_MODE_MAP: Record<GameMode, GameModeInfo> = Object.fromEntries(
  GAME_MODES.map((m) => [m.id, m])
) as Record<GameMode, GameModeInfo>;
