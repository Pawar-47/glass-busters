import React from 'react';
import {
  BookOpen,
  Clock,
  Crown,
  Grid,
  Infinity as InfinityIcon,
  Layers,
  Moon,
  Play,
  Settings,
  Shield,
  Sparkles,
  Sun,
} from 'lucide-react';
import { GAME_MODE_MAP } from '../engine/modesMetadata';
import { GlassBlastLogo } from './GlassBlastLogo';
import { GlassBlock, GlassBottleToken, ObstacleTile } from './GlassBlock';
import {
  GameButton,
  GameIconButton,
  GamePanel,
  GameStatTile,
} from './ui/GameUI';
import type { GameMode, GameStats, ThemeMode } from '../types/game';

interface TitleScreenProps {
  mode: GameMode;
  stats: GameStats;
  theme: ThemeMode;
  onStartGame: () => void;
  onOpenModeSelect: () => void;
  onOpenSettings: () => void;
  onOpenHelp: () => void;
  onToggleTheme: () => void;
}

export const ModeEmblem: React.FC<{ mode: GameMode; size?: 'sm' | 'md' }> = ({
  mode,
  size = 'md',
}) => {
  const dim = size === 'sm' ? 'h-10 w-10' : 'h-12 w-12';
  if (mode === 'quest') {
    return (
      <div className={dim}>
        <GlassBottleToken color="gold" compact />
      </div>
    );
  }
  if (mode === 'blitz') {
    return (
      <div className={`${dim} p-0.5`}>
        <ObstacleTile obstacle="stopwatch" />
      </div>
    );
  }
  if (mode === 'alchemy') {
    return (
      <div className={`${dim} grid grid-cols-2 grid-rows-2 gap-0.5 p-0.5`}>
        <GlassBlock color="ruby" />
        <GlassBlock color="amethyst" />
        <GlassBlock color="turquoise" />
        <GlassBlock color="gold" />
      </div>
    );
  }
  if (mode === 'vault') {
    return (
      <div className={`${dim} p-0.5`}>
        <ObstacleTile obstacle="seal1" />
      </div>
    );
  }
  return (
    <div className={`${dim} p-0.5`}>
      <GlassBlock color="sapphire" />
    </div>
  );
};

export const TitleScreen: React.FC<TitleScreenProps> = ({
  mode,
  stats,
  theme,
  onStartGame,
  onOpenModeSelect,
  onOpenSettings,
  onOpenHelp,
  onToggleTheme,
}) => {
  const modeInfo = GAME_MODE_MAP[mode];

  const activeBest =
    mode === 'quest'
      ? stats.bestScoreQuest
      : mode === 'blitz'
        ? stats.bestScoreBlitz
        : mode === 'alchemy'
          ? stats.bestScoreAlchemy
          : mode === 'vault'
            ? stats.bestScoreVault
            : stats.bestScoreClassic;

  const secondaryLabel =
    mode === 'quest'
      ? 'Top Level'
      : mode === 'alchemy'
        ? 'Top Stage'
        : mode === 'vault'
          ? 'Top Vault'
          : mode === 'blitz'
            ? 'Time Limit'
            : 'Lines Blasted';

  const secondaryValue =
    mode === 'quest'
      ? `Lv ${stats.highestQuestLevel}`
      : mode === 'alchemy'
        ? `Stg ${stats.highestAlchemyStage}`
        : mode === 'vault'
          ? `Vlt ${stats.highestVaultStage}`
          : mode === 'blitz'
            ? '60.0s'
            : stats.totalLinesCleared.toLocaleString();

  const ModeIcon =
    mode === 'quest'
      ? Sparkles
      : mode === 'blitz'
        ? Clock
        : mode === 'alchemy'
          ? Layers
          : mode === 'vault'
            ? Shield
            : InfinityIcon;

  return (
    <div
      className="relative z-10 flex h-full w-full flex-col items-center justify-between px-4 py-4 sm:py-6"
      style={{
        paddingTop: 'max(1rem, env(safe-area-inset-top))',
        paddingBottom: 'max(1rem, env(safe-area-inset-bottom))',
      }}
    >
      {/* Top Utility Row */}
      <div className="flex w-full max-w-md items-center justify-end gap-2">
        <GameIconButton
          variant="neutral"
          label={theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme'}
          onClick={onToggleTheme}
        >
          {theme === 'dark' ? (
            <Sun className="h-5 w-5 text-amber-300" />
          ) : (
            <Moon className="h-5 w-5 text-sky-200" />
          )}
        </GameIconButton>
        <GameIconButton
          variant="neutral"
          label="How to play"
          onClick={onOpenHelp}
        >
          <BookOpen className="h-5 w-5 text-sky-200" />
        </GameIconButton>
        <GameIconButton
          variant="neutral"
          label="Settings"
          onClick={onOpenSettings}
        >
          <Settings className="h-5 w-5 text-amber-200" />
        </GameIconButton>
      </div>

      {/* Center Brand Identity */}
      <div className="flex w-full max-w-md flex-col items-center text-center">
        <GlassBlastLogo size="hero" />
        <p
          className="mt-1.5 text-sm font-bold tracking-wide"
          style={{
            color: theme === 'dark' ? '#E2E8F0' : '#1E293B',
            textShadow:
              theme === 'dark'
                ? '0 2px 8px rgba(0,0,0,0.85)'
                : '0 1px 4px rgba(255,255,255,0.9)',
          }}
        >
          Five luminous stained-glass puzzle experiences
        </p>
      </div>

      {/* Bottom Launch Panel */}
      <GamePanel elevated className="w-full max-w-md p-4 sm:p-5">
        {/* Selected Mode Showcase Plaque (Clickable to switch mode) */}
        <button
          type="button"
          onClick={onOpenModeSelect}
          style={{
            backgroundColor: 'var(--gb-panel-alt)',
            borderColor: modeInfo.borderHex,
            boxShadow: `inset 0 1px 0 rgba(255,255,255,0.18), 0 4px 12px ${modeInfo.glowRgba}`,
          }}
          className="flex w-full cursor-pointer items-center justify-between gap-3 rounded-2xl border-2 px-3.5 py-3 text-left transition-transform duration-150 hover:scale-[1.01] active:scale-[0.99]"
        >
          <div className="flex items-center gap-3 min-w-0">
            <ModeEmblem mode={mode} size="md" />
            <div className="min-w-0">
              <div className="flex items-center gap-1.5">
                <ModeIcon className="h-3.5 w-3.5 shrink-0 text-amber-400" />
                <span className="font-display truncate text-base font-extrabold leading-tight">
                  {modeInfo.name}
                </span>
              </div>
              <div
                style={{ color: 'var(--gb-text-muted)' }}
                className="mt-0.5 truncate text-xs font-semibold"
              >
                {modeInfo.tagline}
              </div>
            </div>
          </div>

          <span
            style={{
              background: modeInfo.accentGradient,
              color: mode === 'quest' || mode === 'vault' ? '#0F172A' : '#FFFFFF',
            }}
            className="shrink-0 rounded-xl px-2.5 py-1.5 text-[11px] font-black tracking-wide uppercase"
          >
            Switch
          </span>
        </button>

        {/* Stats Row */}
        <div className="mt-3 grid grid-cols-2 gap-2.5">
          <GameStatTile
            label="Best Score"
            value={activeBest.toLocaleString()}
            accent="gold"
          />
          <GameStatTile
            label={secondaryLabel}
            value={secondaryValue}
            accent="emerald"
          />
        </div>

        {/* Primary & Secondary CTAs */}
        <div className="mt-3.5 flex flex-col gap-2.5">
          <GameButton
            variant="primary"
            size="lg"
            fullWidth
            onClick={onStartGame}
          >
            <Play className="h-5 w-5 fill-current" />
            Play {modeInfo.name}
          </GameButton>

          <GameButton
            variant="secondary"
            size="md"
            fullWidth
            onClick={onOpenModeSelect}
          >
            <Grid className="h-4 w-4" />
            Explore All 5 Game Modes
          </GameButton>
        </div>

        {/* Concise Control Hint */}
        <div
          style={{ color: 'var(--gb-text-muted)' }}
          className="mt-3 flex items-center justify-center gap-1.5 text-center text-xs font-semibold"
        >
          <Crown className="h-3.5 w-3.5 shrink-0 text-amber-500" />
          <span className="truncate">{modeInfo.objective}</span>
        </div>
      </GamePanel>
    </div>
  );
};
