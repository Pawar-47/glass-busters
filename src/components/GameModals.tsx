import React from 'react';
import {
  ArrowRight,
  BookOpen,
  Crown,
  Grid,
  Home,
  MessageSquareHeart,
  Moon,
  Play,
  RotateCcw,
  Settings,
  Smartphone,
  Sparkles,
  Sun,
  Volume2,
  Zap,
} from 'lucide-react';
import { GAME_MODE_MAP } from '../engine/modesMetadata';
import {
  GameButton,
  GameModal,
  GameStatTile,
  GameToggle,
} from './ui/GameUI';
import { GlassBlock, GlassBottleToken, ObstacleTile } from './GlassBlock';
import type { GameMode, GameSettings } from '../types/game';

interface PauseModalProps {
  open: boolean;
  score: number;
  level: number;
  mode: GameMode;
  onResume: () => void;
  onRestart: () => void;
  onSwitchMode: () => void;
  onOpenSettings: () => void;
  onOpenHelp: () => void;
  onQuitToTitle: () => void;
}

export const PauseModal: React.FC<PauseModalProps> = ({
  open,
  score,
  level,
  mode,
  onResume,
  onRestart,
  onSwitchMode,
  onOpenSettings,
  onOpenHelp,
  onQuitToTitle,
}) => {
  const modeInfo = GAME_MODE_MAP[mode];
  const stageText =
    mode === 'quest'
      ? `Level ${level}`
      : mode === 'alchemy'
        ? `Stage ${level}`
        : mode === 'vault'
          ? `Vault ${level}`
          : modeInfo.tagline;

  return (
    <GameModal
      open={open}
      title="Game Paused"
      subtitle={`${modeInfo.name} · ${stageText}`}
      onClose={onResume}
      accentHeader="sapphire"
    >
      <div className="mb-4">
        <GameStatTile label="Current Score" value={score.toLocaleString()} accent="gold" />
      </div>

      <div className="flex flex-col gap-2.5">
        <GameButton variant="primary" size="lg" fullWidth onClick={onResume}>
          <Play className="h-5 w-5 fill-current" />
          Resume Game
        </GameButton>
        <div className="grid grid-cols-2 gap-2.5">
          <GameButton variant="secondary" size="md" onClick={onRestart}>
            <RotateCcw className="h-4 w-4" />
            Restart
          </GameButton>
          <GameButton variant="secondary" size="md" onClick={onSwitchMode}>
            <Grid className="h-4 w-4" />
            Modes
          </GameButton>
        </div>
        <div className="grid grid-cols-2 gap-2.5">
          <GameButton variant="neutral" size="md" onClick={onOpenSettings}>
            <Settings className="h-4 w-4" />
            Settings
          </GameButton>
          <GameButton variant="neutral" size="md" onClick={onOpenHelp}>
            <BookOpen className="h-4 w-4" />
            Guide
          </GameButton>
        </div>
        <GameButton variant="danger" size="md" fullWidth onClick={onQuitToTitle}>
          <Home className="h-4 w-4" />
          Main Menu
        </GameButton>
      </div>
    </GameModal>
  );
};

interface SettingsModalProps {
  open: boolean;
  settings: GameSettings;
  onClose: () => void;
  onUpdate: (patch: Partial<GameSettings>) => void;
}

export const SettingsModal: React.FC<SettingsModalProps> = ({
  open,
  settings,
  onClose,
  onUpdate,
}) => {
  return (
    <GameModal
      open={open}
      title="Game Settings"
      subtitle="Customize lighting, voice celebrations, and audio"
      onClose={onClose}
      accentHeader="sapphire"
    >
      <div className="flex flex-col gap-2.5">
        <GameToggle
          label={settings.theme === 'dark' ? 'Obsidian Dark Theme' : 'Sunlit Light Theme'}
          description="Rich studio lighting & high-contrast solid surfaces"
          checked={settings.theme === 'light'}
          onChange={(isLight) => onUpdate({ theme: isLight ? 'light' : 'dark' })}
          icon={
            settings.theme === 'dark' ? (
              <Moon className="h-5 w-5" />
            ) : (
              <Sun className="h-5 w-5" />
            )
          }
        />

        <GameToggle
          label="Crystal Sound Effects"
          description="Glass chimes, shatter harmonics & fanfare"
          checked={settings.soundEnabled}
          onChange={(soundEnabled) => onUpdate({ soundEnabled })}
          icon={<Volume2 className="h-5 w-5" />}
        />

        <GameToggle
          label="Voice Celebrations"
          description="Encouraging offline voice praise on big streaks & clears"
          checked={settings.voiceEnabled}
          onChange={(voiceEnabled) => onUpdate({ voiceEnabled })}
          icon={<MessageSquareHeart className="h-5 w-5" />}
        />

        <GameToggle
          label="Haptic Vibration"
          description="Tactile pulse feedback on supported devices"
          checked={settings.hapticsEnabled}
          onChange={(hapticsEnabled) => onUpdate({ hapticsEnabled })}
          icon={<Smartphone className="h-5 w-5" />}
        />

        <GameToggle
          label="Impact Screen Shake"
          description="Subtle punch on multi-line glass blasts"
          checked={settings.shakeEnabled}
          onChange={(shakeEnabled) => onUpdate({ shakeEnabled })}
          icon={<Zap className="h-5 w-5" />}
        />
      </div>

      <div className="mt-4">
        <GameButton variant="primary" size="md" fullWidth onClick={onClose}>
          Done
        </GameButton>
      </div>
    </GameModal>
  );
};

interface HowToPlayModalProps {
  open: boolean;
  onClose: () => void;
}

export const HowToPlayModal: React.FC<HowToPlayModalProps> = ({
  open,
  onClose,
}) => {
  return (
    <GameModal
      open={open}
      title="How to Play"
      subtitle="Master all five stained-glass puzzle modes"
      onClose={onClose}
      accentHeader="gold"
    >
      <div className="flex max-h-[58vh] flex-col gap-2.5 overflow-y-auto pr-1 text-sm">
        <div
          style={{
            backgroundColor: 'var(--gb-panel-alt)',
            borderColor: 'var(--gb-panel-border)',
          }}
          className="flex items-center gap-3 rounded-2xl border-2 p-3"
        >
          <div className="h-10 w-10 shrink-0">
            <GlassBottleToken color="gold" compact />
          </div>
          <div>
            <div className="font-display font-extrabold">Bottle Quest</div>
            <div style={{ color: 'var(--gb-text-muted)' }} className="text-xs">
              Shatter rows or columns across crystal bottles to harvest them and clear each level.
            </div>
          </div>
        </div>

        <div
          style={{
            backgroundColor: 'var(--gb-panel-alt)',
            borderColor: 'var(--gb-panel-border)',
          }}
          className="flex items-center gap-3 rounded-2xl border-2 p-3"
        >
          <div className="h-10 w-10 shrink-0">
            <ObstacleTile obstacle="stopwatch" />
          </div>
          <div>
            <div className="font-display font-extrabold">Time Blitz (60s)</div>
            <div style={{ color: 'var(--gb-text-muted)' }} className="text-xs">
              Clear lines for +4s bonus time, smash +8s stopwatch crystals, and trigger 2x Prism Fever!
            </div>
          </div>
        </div>

        <div
          style={{
            backgroundColor: 'var(--gb-panel-alt)',
            borderColor: 'var(--gb-panel-border)',
          }}
          className="flex items-center gap-3 rounded-2xl border-2 p-3"
        >
          <div className="grid h-10 w-10 shrink-0 grid-cols-2 grid-rows-2 gap-0.5">
            <GlassBlock color="ruby" />
            <GlassBlock color="amethyst" />
            <GlassBlock color="turquoise" />
            <GlassBlock color="gold" />
          </div>
          <div>
            <div className="font-display font-extrabold">Color Alchemy</div>
            <div style={{ color: 'var(--gb-text-muted)' }} className="text-xs">
              Connect 4+ touching same-color blocks to shatter clusters and fulfill color quotas. 6+ triggers a 3x3 Nova!
            </div>
          </div>
        </div>

        <div
          style={{
            backgroundColor: 'var(--gb-panel-alt)',
            borderColor: 'var(--gb-panel-border)',
          }}
          className="flex items-center gap-3 rounded-2xl border-2 p-3"
        >
          <div className="h-10 w-10 shrink-0">
            <ObstacleTile obstacle="seal1" />
          </div>
          <div>
            <div className="font-display font-extrabold">Vault Breaker</div>
            <div style={{ color: 'var(--gb-text-muted)' }} className="text-xs">
              Crack 2-hit armored seals and collect chamber relics before your moves run out.
            </div>
          </div>
        </div>
      </div>

      <div className="mt-4">
        <GameButton variant="primary" size="md" fullWidth onClick={onClose}>
          Got It
        </GameButton>
      </div>
    </GameModal>
  );
};

interface LevelClearModalProps {
  open: boolean;
  mode: GameMode;
  level: number;
  levelBonus: number;
  score: number;
  onNextLevel: () => void;
}

export const LevelClearModal: React.FC<LevelClearModalProps> = ({
  open,
  mode,
  level,
  levelBonus,
  score,
  onNextLevel,
}) => {
  const title =
    mode === 'alchemy'
      ? `Stage ${level} Synthesized`
      : mode === 'vault'
        ? `Vault ${level} Unlocked`
        : `Level ${level} Cleared`;

  const subtitle =
    mode === 'alchemy'
      ? 'All stained-glass quotas fulfilled'
      : mode === 'vault'
        ? 'Every armored seal & relic shattered'
        : 'All crystal bottles harvested';

  return (
    <GameModal
      open={open}
      title={title}
      subtitle={subtitle}
      accentHeader="emerald"
    >
      <div className="mb-4 flex justify-center gap-3">
        <div className="h-12 w-12">
          <GlassBottleToken color="ruby" />
        </div>
        <div className="h-14 w-14">
          <GlassBottleToken color="gold" />
        </div>
        <div className="h-12 w-12">
          <GlassBottleToken color="turquoise" />
        </div>
      </div>

      <div className="mb-4 grid grid-cols-2 gap-2.5">
        <GameStatTile label="Stage Bonus" value={`+${levelBonus}`} accent="emerald" />
        <GameStatTile label="Total Score" value={score.toLocaleString()} accent="gold" />
      </div>

      <GameButton variant="primary" size="lg" fullWidth onClick={onNextLevel}>
        <Sparkles className="h-5 w-5" />
        Start {mode === 'vault' ? `Vault ${level + 1}` : mode === 'alchemy' ? `Stage ${level + 1}` : `Level ${level + 1}`}
        <ArrowRight className="h-5 w-5" />
      </GameButton>
    </GameModal>
  );
};

interface GameOverModalProps {
  open: boolean;
  reason: string;
  score: number;
  bestScore: number;
  isNewBest: boolean;
  mode: GameMode;
  level: number;
  linesCleared: number;
  bottlesCollected: number;
  maxStreak: number;
  onPlayAgain: () => void;
  onSwitchMode: () => void;
  onMainMenu: () => void;
}

export const GameOverModal: React.FC<GameOverModalProps> = ({
  open,
  reason,
  score,
  bestScore,
  isNewBest,
  mode,
  level,
  linesCleared,
  bottlesCollected,
  maxStreak,
  onPlayAgain,
  onSwitchMode,
  onMainMenu,
}) => {
  const modeInfo = GAME_MODE_MAP[mode];
  const title = isNewBest
    ? 'New High Score!'
    : mode === 'blitz'
      ? "Time's Up!"
      : mode === 'vault' || mode === 'alchemy'
        ? 'Out of Moves'
        : 'Board Locked';

  return (
    <GameModal
      open={open}
      title={title}
      subtitle={`${modeInfo.name} · ${reason}`}
      accentHeader={isNewBest ? 'gold' : 'ruby'}
    >
      <div className="mb-4 text-center">
        {isNewBest && (
          <div className="mb-2 inline-flex items-center gap-1.5 rounded-xl bg-amber-400 px-3 py-1 text-xs font-black tracking-wide text-slate-950 uppercase">
            <Crown className="h-4 w-4 fill-current" />
            New Personal Record
          </div>
        )}
        <div
          style={{ color: 'var(--gb-text-muted)' }}
          className="text-xs font-bold uppercase tracking-wider"
        >
          Final Score
        </div>
        <div
          style={{ color: 'var(--gb-text-accent)' }}
          className="font-display font-mono-num text-4xl font-black"
        >
          {score.toLocaleString()}
        </div>
      </div>

      <div className="mb-4 grid grid-cols-2 gap-2.5">
        <GameStatTile label="Best Score" value={bestScore.toLocaleString()} accent="gold" />
        <GameStatTile
          label={
            mode === 'quest'
              ? 'Level Reached'
              : mode === 'alchemy'
                ? 'Stage Reached'
                : mode === 'vault'
                  ? 'Vault Reached'
                  : 'Best Streak'
          }
          value={
            mode === 'quest' || mode === 'alchemy' || mode === 'vault'
              ? `${level}`
              : `x${Math.max(1, maxStreak)}`
          }
          accent="sapphire"
        />
        <GameStatTile
          label={mode === 'alchemy' ? 'Crystals Cleared' : 'Lines Blasted'}
          value={linesCleared}
          accent="emerald"
        />
        <GameStatTile
          label={mode === 'quest' ? 'Bottles Won' : 'Peak Streak'}
          value={mode === 'quest' ? bottlesCollected : `x${Math.max(1, maxStreak)}`}
          accent="gold"
        />
      </div>

      <div className="flex flex-col gap-2.5">
        <GameButton variant="primary" size="lg" fullWidth onClick={onPlayAgain}>
          <RotateCcw className="h-5 w-5" />
          Play Again
        </GameButton>
        <div className="grid grid-cols-2 gap-2.5">
          <GameButton variant="secondary" size="md" onClick={onSwitchMode}>
            <Grid className="h-4 w-4" />
            Modes
          </GameButton>
          <GameButton variant="neutral" size="md" onClick={onMainMenu}>
            <Home className="h-4 w-4" />
            Home
          </GameButton>
        </div>
      </div>
    </GameModal>
  );
};
