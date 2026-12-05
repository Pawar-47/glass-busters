import React from 'react';
import { ArrowLeft, Crown, Play, Settings } from 'lucide-react';
import { GAME_MODES } from '../engine/modesMetadata';
import { ModeEmblem } from './TitleScreen';
import { GameButton, GameIconButton, GamePanel } from './ui/GameUI';
import type { GameMode, GameStats } from '../types/game';

interface ModeSelectScreenProps {
  currentMode: GameMode;
  stats: GameStats;
  onSelectAndPlay: (mode: GameMode) => void;
  onBack: () => void;
  onOpenSettings: () => void;
}

export const ModeSelectScreen: React.FC<ModeSelectScreenProps> = ({
  currentMode,
  stats,
  onSelectAndPlay,
  onBack,
  onOpenSettings,
}) => {
  const getBestForMode = (mode: GameMode): number => {
    switch (mode) {
      case 'quest':
        return stats.bestScoreQuest;
      case 'blitz':
        return stats.bestScoreBlitz;
      case 'alchemy':
        return stats.bestScoreAlchemy;
      case 'vault':
        return stats.bestScoreVault;
      case 'classic':
        return stats.bestScoreClassic;
    }
  };

  return (
    <div
      className="relative z-10 flex h-full w-full flex-col overflow-hidden"
      style={{
        paddingTop: 'max(0.75rem, env(safe-area-inset-top))',
        paddingBottom: 'max(0.75rem, env(safe-area-inset-bottom))',
      }}
    >
      {/* Top Navigation Bar */}
      <header className="mx-auto flex w-full max-w-3xl shrink-0 items-center justify-between gap-3 px-4 py-2">
        <GameIconButton
          variant="neutral"
          label="Back to home"
          onClick={onBack}
        >
          <ArrowLeft className="h-5 w-5" />
        </GameIconButton>

        <div className="text-center">
          <h1 className="font-display text-xl font-extrabold tracking-tight sm:text-2xl">
            Select Game Mode
          </h1>
          <p
            style={{ color: 'var(--gb-text-muted)' }}
            className="text-xs font-semibold"
          >
            Five distinct stained-glass puzzle rulesets
          </p>
        </div>

        <GameIconButton
          variant="neutral"
          label="Settings"
          onClick={onOpenSettings}
        >
          <Settings className="h-5 w-5 text-amber-200" />
        </GameIconButton>
      </header>

      {/* Scrollable Mode Cards Grid */}
      <div className="min-h-0 flex-1 overflow-y-auto px-4 pb-6 pt-2">
        <div className="mx-auto grid w-full max-w-3xl grid-cols-1 gap-3.5 md:grid-cols-2">
          {GAME_MODES.map((m, index) => {
            const isActive = m.id === currentMode;
            const best = getBestForMode(m.id);
            const isFullWidthFeatured = index === 0;

            return (
              <GamePanel
                key={m.id}
                elevated
                className={`flex flex-col justify-between overflow-hidden transition-transform duration-150 ${
                  isFullWidthFeatured ? 'md:col-span-2' : ''
                }`}
              >
                {/* Colorful Mode Header Strip */}
                <div
                  style={{
                    background: m.accentGradient,
                    color:
                      m.id === 'quest' || m.id === 'vault' || m.id === 'blitz'
                        ? '#0F172A'
                        : '#FFFFFF',
                    borderBottomColor: 'var(--gb-panel-border)',
                  }}
                  className="flex items-center justify-between border-b-2 px-4 py-2"
                >
                  <span className="font-display text-xs font-black tracking-wider uppercase">
                    {m.badgeText}
                  </span>
                  {isActive && (
                    <span className="rounded-md bg-black/20 px-2 py-0.5 text-[10px] font-black tracking-wide uppercase">
                      Last Played
                    </span>
                  )}
                </div>

                {/* Card Body */}
                <div className="flex flex-1 flex-col justify-between gap-3 p-4">
                  <div className="flex items-start gap-3.5">
                    <div
                      style={{
                        backgroundColor: 'var(--gb-panel-alt)',
                        borderColor: m.borderHex,
                        boxShadow: `0 4px 12px ${m.glowRgba}`,
                      }}
                      className="flex h-15 w-15 shrink-0 items-center justify-center rounded-2xl border-2"
                    >
                      <ModeEmblem mode={m.id} size="md" />
                    </div>

                    <div className="min-w-0 flex-1">
                      <h2 className="font-display text-lg font-extrabold leading-tight">
                        {m.name}
                      </h2>
                      <div
                        style={{ color: 'var(--gb-text-accent)' }}
                        className="text-xs font-bold"
                      >
                        {m.tagline}
                      </div>
                      <p
                        style={{ color: 'var(--gb-text-muted)' }}
                        className="mt-1.5 text-xs leading-relaxed font-medium"
                      >
                        {m.description}
                      </p>
                    </div>
                  </div>

                  {/* Objective & Best Score Footer */}
                  <div className="flex flex-wrap items-center justify-between gap-2 pt-1">
                    <div
                      style={{
                        backgroundColor: 'var(--gb-panel-alt)',
                        borderColor: 'var(--gb-panel-border)',
                      }}
                      className="flex items-center gap-1.5 rounded-xl border px-2.5 py-1.5 text-xs font-bold"
                    >
                      <Crown className="h-3.5 w-3.5 text-amber-400" />
                      <span style={{ color: 'var(--gb-text-muted)' }}>Best:</span>
                      <span className="font-mono-num font-extrabold">
                        {best.toLocaleString()}
                      </span>
                    </div>

                    <GameButton
                      variant={m.id === 'quest' ? 'primary' : 'secondary'}
                      size="sm"
                      onClick={() => onSelectAndPlay(m.id)}
                    >
                      <Play className="h-3.5 w-3.5 fill-current" />
                      Play {m.name}
                    </GameButton>
                  </div>
                </div>
              </GamePanel>
            );
          })}
        </div>
      </div>
    </div>
  );
};
