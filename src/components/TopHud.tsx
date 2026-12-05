import React from 'react';
import {
  Check,
  Clock,
  Crown,
  Flame,
  Infinity as InfinityIcon,
  Moon,
  Pause,
  Shield,
  Sparkles,
  Sun,
  Volume2,
  VolumeX,
  Zap,
} from 'lucide-react';
import { GLASS_MATERIALS } from '../styles/tokens';
import { GameIconButton } from './ui/GameUI';
import { GlassBottleToken } from './GlassBlock';
import type {
  AlchemyQuota,
  GameMode,
  GlassColor,
  ThemeMode,
} from '../types/game';

interface TopHudProps {
  score: number;
  bestScore: number;
  mode: GameMode;
  level: number;
  bottlesCollectedInLevel: number;
  bottleGoal: number;
  levelBottleColors: GlassColor[];
  timeLeft: number;
  feverTimeLeft: number;
  movesLeft: number;
  vaultRemainingTargets: number;
  vaultTotalTargets: number;
  alchemyQuotas: AlchemyQuota[];
  streak: number;
  theme: ThemeMode;
  soundEnabled: boolean;
  onToggleTheme: () => void;
  onToggleSound: () => void;
  onPause: () => void;
}

export const TopHud: React.FC<TopHudProps> = ({
  score,
  bestScore,
  mode,
  level,
  bottlesCollectedInLevel,
  bottleGoal,
  levelBottleColors,
  timeLeft,
  feverTimeLeft,
  movesLeft,
  vaultRemainingTargets,
  vaultTotalTargets,
  alchemyQuotas,
  streak,
  theme,
  soundEnabled,
  onToggleTheme,
  onToggleSound,
  onPause,
}) => {
  const ModeBadgeIcon =
    mode === 'quest'
      ? Sparkles
      : mode === 'blitz'
        ? Clock
        : mode === 'alchemy'
          ? Sparkles
          : mode === 'vault'
            ? Shield
            : InfinityIcon;

  const modeBadgeColor =
    mode === 'quest'
      ? '#FBBF24'
      : mode === 'blitz'
        ? '#22D3EE'
        : mode === 'alchemy'
          ? '#F472B6'
          : mode === 'vault'
            ? '#34D399'
            : '#60A5FA';

  const isLowTime = mode === 'blitz' && timeLeft <= 10;
  const isFever = mode === 'blitz' && feverTimeLeft > 0;

  return (
    <header
      className="relative z-20 mx-auto flex w-full max-w-[540px] shrink-0 items-center justify-between gap-2 px-2 pt-2 pb-1 sm:px-3"
      aria-label="Game scoreboard"
    >
      {/* Expressive Game Scoreboard Plaque */}
      <div
        style={{
          background: 'var(--gb-plaque-bg)',
          borderColor: isFever ? '#FDE047' : 'var(--gb-plaque-border)',
          boxShadow: isFever
            ? '0 4px 0 #92400E, 0 0 22px rgba(251, 191, 36, 0.55)'
            : 'var(--gb-plaque-shadow)',
          color: 'var(--gb-plaque-text)',
        }}
        className="flex min-w-0 flex-1 items-center justify-between gap-2 rounded-2xl border-2 px-2.5 py-1.5 sm:px-3.5"
      >
        {/* Left: Score + Mode Crest */}
        <div className="flex items-center gap-2 min-w-0">
          <div
            style={{
              backgroundColor: 'rgba(15, 23, 42, 0.45)',
              borderColor: modeBadgeColor,
              color: modeBadgeColor,
            }}
            className="hidden h-9 w-9 shrink-0 items-center justify-center rounded-xl border-2 min-[380px]:flex"
            aria-hidden="true"
          >
            <ModeBadgeIcon className="h-4 w-4" />
          </div>

          <div className="flex flex-col leading-none min-w-0">
            <div className="flex items-center gap-1">
              <span
                style={{ color: 'var(--gb-plaque-sub)' }}
                className="text-[10px] font-extrabold tracking-wider uppercase"
              >
                Score
              </span>
              {isFever && (
                <span className="inline-flex items-center gap-0.5 rounded bg-amber-400 px-1 py-0.2 text-[9px] font-black text-slate-950">
                  <Zap className="h-2.5 w-2.5 fill-current" />
                  2X
                </span>
              )}
            </div>
            <span className="font-display font-mono-num truncate text-[19px] font-extrabold tracking-tight text-white sm:text-[25px]">
              {score.toLocaleString()}
            </span>
          </div>
        </div>

        {/* Center: Mode-Specific Objective Gauge */}
        {mode === 'quest' && (
          <div className="flex flex-col items-center leading-none">
            <div className="flex items-center gap-1">
              <span
                style={{ color: 'var(--gb-plaque-sub)' }}
                className="text-[10px] font-extrabold tracking-wider uppercase"
              >
                Lv {level}
              </span>
              {streak >= 2 && (
                <span className="inline-flex items-center gap-0.5 rounded bg-amber-400 px-1 py-0.2 text-[9px] font-black text-slate-950">
                  <Flame className="h-2.5 w-2.5 fill-current" />
                  x{streak}
                </span>
              )}
            </div>
            <div className="mt-0.5 flex items-center gap-1 min-[430px]:hidden">
              <div className="h-4 w-4">
                <GlassBottleToken color={levelBottleColors[0] ?? 'turquoise'} compact />
              </div>
              <span className="font-mono-num text-xs font-extrabold text-white">
                {bottlesCollectedInLevel}/{bottleGoal}
              </span>
            </div>
            <div
              className="mt-1 hidden items-center gap-1 min-[430px]:flex"
              aria-label={`${bottlesCollectedInLevel} of ${bottleGoal} bottles collected`}
            >
              {Array.from({ length: bottleGoal }).map((_, idx) => {
                const collected = idx < bottlesCollectedInLevel;
                const color = levelBottleColors[idx] ?? 'turquoise';
                return (
                  <div
                    key={idx}
                    className={`h-4.5 w-4.5 transition-transform duration-200 ${
                      collected ? 'scale-110 opacity-100' : 'opacity-40 grayscale-[45%]'
                    }`}
                  >
                    <GlassBottleToken color={color} compact />
                  </div>
                );
              })}
            </div>
          </div>
        )}

        {mode === 'blitz' && (
          <div className="flex flex-col items-center leading-none min-w-[78px]">
            <div className="flex items-center gap-1">
              <Clock
                className={`h-3 w-3 ${
                  isLowTime ? 'text-rose-400' : 'text-cyan-300'
                }`}
              />
              <span
                className={`font-display font-mono-num text-base font-black sm:text-lg ${
                  isLowTime ? 'text-rose-300' : 'text-cyan-200'
                }`}
              >
                {timeLeft.toFixed(1)}s
              </span>
            </div>
            <div className="mt-1 h-1.5 w-20 overflow-hidden rounded-full bg-slate-950/70">
              <div
                className="h-full rounded-full transition-all duration-100"
                style={{
                  width: `${Math.min(100, Math.max(0, (timeLeft / 60) * 100))}%`,
                  background: isLowTime
                    ? '#FB7185'
                    : isFever
                      ? '#FDE047'
                      : '#22D3EE',
                }}
              />
            </div>
          </div>
        )}

        {mode === 'alchemy' && (
          <div className="flex flex-col items-center leading-none">
            <div className="flex items-center gap-1.5 text-[10px] font-extrabold tracking-wide uppercase">
              <span style={{ color: 'var(--gb-plaque-sub)' }}>Stg {level}</span>
              <span className="text-slate-300">·</span>
              <span
                className={`font-mono-num ${
                  movesLeft <= 4 ? 'text-rose-300' : 'text-emerald-300'
                }`}
              >
                {movesLeft} mv
              </span>
            </div>
            <div className="mt-1 flex items-center gap-1.5">
              {alchemyQuotas.map((q) => {
                const done = q.cleared >= q.target;
                const mat = GLASS_MATERIALS[q.color];
                return (
                  <div
                    key={q.color}
                    className="flex items-center gap-0.5 rounded-md bg-slate-950/55 px-1 py-0.5"
                  >
                    <span
                      className="inline-block h-2.5 w-2.5 rounded-[3px] border border-white/60"
                      style={{ background: mat.coreGradient }}
                    />
                    <span className="font-mono-num text-[10px] font-bold text-white">
                      {done ? <Check className="h-2.5 w-2.5 text-emerald-400" /> : `${q.cleared}/${q.target}`}
                    </span>
                  </div>
                );
              })}
            </div>
          </div>
        )}

        {mode === 'vault' && (
          <div className="flex flex-col items-center leading-none">
            <span
              style={{ color: 'var(--gb-plaque-sub)' }}
              className="text-[10px] font-extrabold tracking-wider uppercase"
            >
              Vault {level}
            </span>
            <div className="mt-0.5 flex items-center gap-2 text-xs font-extrabold">
              <span
                className={`font-mono-num ${
                  movesLeft <= 4 ? 'text-rose-300' : 'text-emerald-300'
                }`}
              >
                {movesLeft} mv
              </span>
              <span className="text-slate-400">·</span>
              <span className="font-mono-num text-amber-200">
                {vaultTotalTargets - vaultRemainingTargets}/{vaultTotalTargets}
              </span>
            </div>
          </div>
        )}

        {mode === 'classic' && (
          <div className="flex flex-col items-center leading-none">
            <span
              style={{ color: 'var(--gb-plaque-sub)' }}
              className="text-[10px] font-extrabold tracking-wider uppercase"
            >
              Streak
            </span>
            <div className="mt-0.5 flex items-center gap-1">
              <Flame
                className={`h-4 w-4 ${
                  streak >= 2
                    ? 'fill-amber-400 text-amber-300'
                    : 'text-slate-400'
                }`}
              />
              <span className="font-display font-mono-num text-base font-extrabold text-white">
                x{Math.max(1, streak)}
              </span>
            </div>
          </div>
        )}

        {/* Right: Best Score */}
        <div className="flex flex-col items-end leading-none">
          <span
            style={{ color: 'var(--gb-plaque-sub)' }}
            className="inline-flex items-center gap-1 text-[10px] font-extrabold tracking-wider uppercase"
          >
            <Crown className="h-3 w-3 fill-amber-400 text-amber-300" />
            Best
          </span>
          <span className="font-display font-mono-num text-sm font-extrabold text-amber-200 sm:text-lg">
            {bestScore.toLocaleString()}
          </span>
        </div>
      </div>

      {/* Compact Action Buttons */}
      <div className="flex shrink-0 items-center gap-1.5">
        <GameIconButton
          compact
          variant="neutral"
          label={theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme'}
          onClick={onToggleTheme}
        >
          {theme === 'dark' ? (
            <Sun className="h-4 w-4 text-amber-300" />
          ) : (
            <Moon className="h-4 w-4 text-sky-200" />
          )}
        </GameIconButton>

        <GameIconButton
          compact
          variant="neutral"
          label={soundEnabled ? 'Mute sound' : 'Enable sound'}
          onClick={onToggleSound}
        >
          {soundEnabled ? (
            <Volume2 className="h-4 w-4 text-emerald-300" />
          ) : (
            <VolumeX className="h-4 w-4 text-rose-300" />
          )}
        </GameIconButton>

        <GameIconButton
          compact
          variant="secondary"
          label="Pause game"
          onClick={onPause}
        >
          <Pause className="h-4 w-4 fill-current" />
        </GameIconButton>
      </div>
    </header>
  );
};
