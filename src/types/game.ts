export type GlassColor =
  | 'ruby'
  | 'sapphire'
  | 'emerald'
  | 'gold'
  | 'amethyst'
  | 'turquoise';

export type GameMode =
  | 'quest'
  | 'blitz'
  | 'alchemy'
  | 'vault'
  | 'classic';

export type GameState =
  | 'SPLASH'
  | 'TITLE_MENU'
  | 'MODE_SELECT'
  | 'PLAYING'
  | 'PAUSED'
  | 'LEVEL_CLEAR'
  | 'GAME_OVER';

export type ThemeMode = 'dark' | 'light';

export type CellObstacle = 'none' | 'pillar' | 'seal2' | 'seal1' | 'stopwatch';

export interface GridCell {
  color: GlassColor | null;
  bottle: GlassColor | null; // Collectible ornate glass bottle (Quest)
  obstacle?: CellObstacle; // Mode-specific crystal tiles (Vault / Blitz)
  justPlaced?: boolean;
  clearing?: boolean;
  catalyst?: boolean; // Prismatic Catalyst bomb (Alchemy)
}

export interface PieceShape {
  id: string;
  name: string;
  matrix: number[][]; // 1 = filled, 0 = empty
}

export interface TrayPiece {
  uid: string;
  shape: PieceShape;
  color: GlassColor;
  cellColors?: (GlassColor | null)[][]; // Optional per-cell stained-glass colors (Alchemy)
  used: boolean;
}

export interface AlchemyQuota {
  color: GlassColor;
  target: number;
  cleared: number;
}

export interface ComboBanner {
  id: string;
  title: string;
  subtitle?: string;
  points: number;
  tone: 'gold' | 'ruby' | 'sapphire' | 'rainbow';
}

export interface ShardParticle {
  x: number;
  y: number;
  vx: number;
  vy: number;
  size: number;
  rotation: number;
  vr: number;
  life: number;
  maxLife: number;
  color: string;
  highlight: string;
  type: 'shard' | 'spark';
}

export interface ShockwaveRing {
  x: number;
  y: number;
  radius: number;
  maxRadius: number;
  life: number;
  maxLife: number;
  color: string;
}

export interface GameSettings {
  theme: ThemeMode;
  soundEnabled: boolean;
  voiceEnabled: boolean;
  hapticsEnabled: boolean;
  shakeEnabled: boolean;
}

export interface GameStats {
  bestScoreQuest: number;
  bestScoreBlitz: number;
  bestScoreAlchemy: number;
  bestScoreVault: number;
  bestScoreClassic: number;
  highestQuestLevel: number;
  highestAlchemyStage: number;
  highestVaultStage: number;
  totalLinesCleared: number;
  totalBottlesCollected: number;
}
