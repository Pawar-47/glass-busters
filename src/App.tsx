import React, {
  useCallback,
  useEffect,
  useMemo,
  useRef,
  useState,
} from 'react';
import { soundEngine } from './audio/soundEngine';
import {
  type CelebrationTier,
  voiceCelebrations,
} from './audio/voiceCelebrations';
import { GameBoard } from './components/GameBoard';
import { GlassBlock } from './components/GlassBlock';
import {
  GameOverModal,
  HowToPlayModal,
  LevelClearModal,
  PauseModal,
  SettingsModal,
} from './components/GameModals';
import { ModeSelectScreen } from './components/ModeSelectScreen';
import { PieceTray } from './components/PieceTray';
import { ShardCanvas, type ShardCanvasHandle } from './components/ShardCanvas';
import { SplashScreen } from './components/SplashScreen';
import { StageBackdrop } from './components/StageBackdrop';
import { TitleScreen } from './components/TitleScreen';
import { TopHud } from './components/TopHud';
import { GLASS_COLORS } from './styles/tokens';
import {
  applyAlchemyPlacement,
  applyPiecePlacement,
  canPieceFitAnywhere,
  canPlacePiece,
  countVaultRemainingTargets,
  createBoardForMode,
  generateTrayPieces,
  GRID_SIZE,
  hasAnyValidMove,
  previewAlchemyMatches,
  previewPlacementClears,
} from './engine/puzzleLogic';
import type {
  AlchemyQuota,
  ComboBanner,
  GameMode,
  GameSettings,
  GameState,
  GameStats,
  GlassColor,
  GridCell,
  TrayPiece,
} from './types/game';

const SETTINGS_KEY = 'glass-blast-settings-v2';
const STATS_KEY = 'glass-blast-stats-v2';

const DEFAULT_SETTINGS: GameSettings = {
  theme: 'dark',
  soundEnabled: true,
  voiceEnabled: true,
  hapticsEnabled: true,
  shakeEnabled: true,
};

const DEFAULT_STATS: GameStats = {
  bestScoreQuest: 0,
  bestScoreBlitz: 0,
  bestScoreAlchemy: 0,
  bestScoreVault: 0,
  bestScoreClassic: 0,
  highestQuestLevel: 1,
  highestAlchemyStage: 1,
  highestVaultStage: 1,
  totalLinesCleared: 0,
  totalBottlesCollected: 0,
};

function loadSettings(): GameSettings {
  try {
    const raw = localStorage.getItem(SETTINGS_KEY);
    if (!raw) return DEFAULT_SETTINGS;
    return { ...DEFAULT_SETTINGS, ...JSON.parse(raw) };
  } catch {
    return DEFAULT_SETTINGS;
  }
}

function loadStats(): GameStats {
  try {
    const raw = localStorage.getItem(STATS_KEY);
    if (!raw) return DEFAULT_STATS;
    return { ...DEFAULT_STATS, ...JSON.parse(raw) };
  } catch {
    return DEFAULT_STATS;
  }
}

interface DragState {
  piece: TrayPiece;
  pointerX: number;
  pointerY: number;
  startX: number;
  startY: number;
  isTouch: boolean;
  hasMoved: boolean;
}

export default function App() {
  const [settings, setSettings] = useState<GameSettings>(loadSettings);
  const [stats, setStats] = useState<GameStats>(loadStats);

  const [gameState, setGameState] = useState<GameState>('SPLASH');
  const [mode, setMode] = useState<GameMode>('quest');
  const [returnToState, setReturnToState] = useState<'TITLE_MENU' | 'PAUSED'>('TITLE_MENU');
  const [settingsOpen, setSettingsOpen] = useState(false);
  const [helpOpen, setHelpOpen] = useState(false);

  // Active Run State
  const [level, setLevel] = useState(1);
  const [score, setScore] = useState(0);
  const [isNewBest, setIsNewBest] = useState(false);
  const [gameOverReason, setGameOverReason] = useState('No remaining moves');

  const [grid, setGrid] = useState<GridCell[][]>(() => createBoardForMode('quest', 1).grid);
  const [tray, setTray] = useState<TrayPiece[]>(() =>
    generateTrayPieces(createBoardForMode('quest', 1).grid, 'quest')
  );
  const [activePalette, setActivePalette] = useState<GlassColor[]>(GLASS_COLORS);

  // Quest state
  const [bottleGoal, setBottleGoal] = useState(2);
  const [bottlesCollectedInLevel, setBottlesCollectedInLevel] = useState(0);
  const [levelBottleColors, setLevelBottleColors] = useState<GlassColor[]>([]);

  // Blitz state
  const [timeLeft, setTimeLeft] = useState(60);
  const [feverTimeLeft, setFeverTimeLeft] = useState(0);

  // Alchemy & Vault state
  const [movesLeft, setMovesLeft] = useState(0);
  const [alchemyQuotas, setAlchemyQuotas] = useState<AlchemyQuota[]>([]);
  const [vaultTotalTargets, setVaultTotalTargets] = useState(0);

  // Shared progression & combo metrics
  const [streak, setStreak] = useState(0);
  const [maxStreakInRun, setMaxStreakInRun] = useState(0);
  const [linesInRun, setLinesInRun] = useState(0);
  const [bottlesInRun, setBottlesInRun] = useState(0);
  const [clearedInCurrentHand, setClearedInCurrentHand] = useState(false);
  const [lastLevelBonus, setLastLevelBonus] = useState(0);
  const announcedNewBestRef = useRef(false);

  // Visual FX State
  const [clearingCells, setClearingCells] = useState<Set<string>>(new Set());
  const [shaking, setShaking] = useState(false);
  const [banner, setBanner] = useState<ComboBanner | null>(null);

  // Interaction State
  const [selectedUid, setSelectedUid] = useState<string | null>(null);
  const [keyboardCursor, setKeyboardCursor] = useState<{ row: number; col: number } | null>(null);
  const [dragState, setDragState] = useState<DragState | null>(null);

  // Viewport Sizing
  const [viewport, setViewport] = useState<{ width: number; height: number }>(() => ({
    width: typeof window !== 'undefined' ? window.innerWidth : 390,
    height: typeof window !== 'undefined' ? window.innerHeight : 844,
  }));

  const boardRef = useRef<HTMLDivElement | null>(null);
  const shardRef = useRef<ShardCanvasHandle | null>(null);
  const bannerTimerRef = useRef<number | null>(null);

  useEffect(() => {
    document.documentElement.classList.toggle('dark', settings.theme === 'dark');
    try {
      localStorage.setItem(SETTINGS_KEY, JSON.stringify(settings));
    } catch {
      // Ignore storage errors
    }
    soundEngine.setEnabled(settings.soundEnabled);
    soundEngine.setHapticsEnabled(settings.hapticsEnabled);
    voiceCelebrations.setSettings(settings.soundEnabled, settings.voiceEnabled);
  }, [settings]);

  useEffect(() => {
    try {
      localStorage.setItem(STATS_KEY, JSON.stringify(stats));
    } catch {
      // Ignore storage errors
    }
  }, [stats]);

  useEffect(() => {
    const onResize = () => {
      setViewport({ width: window.innerWidth, height: window.innerHeight });
    };
    window.addEventListener('resize', onResize);
    return () => window.removeEventListener('resize', onResize);
  }, []);

  // Time Blitz countdown loop
  useEffect(() => {
    if (
      gameState !== 'PLAYING' ||
      mode !== 'blitz' ||
      settingsOpen ||
      helpOpen
    ) {
      return;
    }

    let lastTick = performance.now();
    const interval = window.setInterval(() => {
      const now = performance.now();
      const dt = Math.min((now - lastTick) / 1000, 0.25);
      lastTick = now;

      setFeverTimeLeft((f) => Math.max(0, f - dt));
      setTimeLeft((prev) => {
        const next = Math.max(0, prev - dt);
        if (next === 0 && prev > 0) {
          soundEngine.playGameOver();
          setGameOverReason('60-second clock completed');
          setGameState('GAME_OVER');
        }
        return next;
      });
    }, 100);

    return () => window.clearInterval(interval);
  }, [gameState, mode, settingsOpen, helpOpen]);

  const layout = useMemo(() => {
    const isCompactH = viewport.height < 700;
    const isDesktop = viewport.width >= 768 && viewport.height >= 760;

    const hudHeight = isCompactH ? 58 : 66;
    const trayHeight = isCompactH ? 104 : isDesktop ? 128 : 114;
    const verticalSlack = isCompactH ? 14 : 24;
    const horizontalGutter = viewport.width < 460 ? 12 : 28;

    const maxAvailW = viewport.width - horizontalGutter;
    const maxAvailH = viewport.height - hudHeight - trayHeight - verticalSlack;
    const maxCap = isDesktop ? 520 : 480;

    const boardSize = Math.max(
      260,
      Math.min(Math.floor(maxAvailW), Math.floor(maxAvailH), maxCap)
    );

    const framePad = Math.max(6, Math.round(boardSize * 0.022));
    const cellSize = (boardSize - framePad * 2) / GRID_SIZE;

    return { boardSize, trayHeight, cellSize };
  }, [viewport]);

  const getBestScoreForMode = useCallback(
    (m: GameMode): number => {
      switch (m) {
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
    },
    [stats]
  );

  const activeBestScore = getBestScoreForMode(mode);

  const extractBottleColors = (g: GridCell[][]): GlassColor[] => {
    const colors: GlassColor[] = [];
    for (let r = 0; r < GRID_SIZE; r++) {
      for (let c = 0; c < GRID_SIZE; c++) {
        if (g[r][c].bottle) colors.push(g[r][c].bottle!);
      }
    }
    return colors;
  };

  const startNewRun = useCallback(
    (targetMode: GameMode = mode) => {
      voiceCelebrations.stop();
      const setup = createBoardForMode(targetMode, 1);
      const initialTray = generateTrayPieces(
        setup.grid,
        targetMode,
        setup.activePalette
      );

      setMode(targetMode);
      setLevel(1);
      setScore(0);
      setIsNewBest(false);
      announcedNewBestRef.current = false;
      setGameOverReason('No remaining moves for current pieces');
      setGrid(setup.grid);
      setTray(initialTray);
      setActivePalette(setup.activePalette);

      setBottleGoal(setup.bottleGoal);
      setBottlesCollectedInLevel(0);
      setLevelBottleColors(extractBottleColors(setup.grid));

      setTimeLeft(60);
      setFeverTimeLeft(0);

      setMovesLeft(setup.movesLimit);
      setAlchemyQuotas(setup.quotas);
      setVaultTotalTargets(setup.sealsTotal);

      setStreak(0);
      setMaxStreakInRun(0);
      setLinesInRun(0);
      setBottlesInRun(0);
      setClearedInCurrentHand(false);
      setSelectedUid(null);
      setKeyboardCursor(null);
      setDragState(null);
      setBanner(null);
      setGameState('PLAYING');
    },
    [mode]
  );

  const startNextLevel = useCallback(() => {
    const nextLv = level + 1;
    const setup = createBoardForMode(mode, nextLv);
    const nextTray = generateTrayPieces(setup.grid, mode, setup.activePalette);

    setLevel(nextLv);
    setGrid(setup.grid);
    setTray(nextTray);
    setActivePalette(setup.activePalette);
    setBottleGoal(setup.bottleGoal);
    setBottlesCollectedInLevel(0);
    setLevelBottleColors(extractBottleColors(setup.grid));
    setMovesLeft(setup.movesLimit);
    setAlchemyQuotas(setup.quotas);
    setVaultTotalTargets(setup.sealsTotal);
    setClearedInCurrentHand(false);
    setSelectedUid(null);
    setKeyboardCursor(null);
    setDragState(null);
    setGameState('PLAYING');

    setStats((prev) => ({
      ...prev,
      highestQuestLevel:
        mode === 'quest'
          ? Math.max(prev.highestQuestLevel, nextLv)
          : prev.highestQuestLevel,
      highestAlchemyStage:
        mode === 'alchemy'
          ? Math.max(prev.highestAlchemyStage, nextLv)
          : prev.highestAlchemyStage,
      highestVaultStage:
        mode === 'vault'
          ? Math.max(prev.highestVaultStage, nextLv)
          : prev.highestVaultStage,
    }));
  }, [level, mode]);

  const showBanner = useCallback((nextBanner: ComboBanner) => {
    if (bannerTimerRef.current) {
      window.clearTimeout(bannerTimerRef.current);
    }
    setBanner(nextBanner);
    bannerTimerRef.current = window.setTimeout(() => {
      setBanner(null);
    }, 1450);
  }, []);

  const spawnCellShards = useCallback(
    (cells: Array<{ row: number; col: number; color: GlassColor; wasBottle: boolean }>) => {
      const boardEl = boardRef.current;
      const shardApi = shardRef.current;
      if (!boardEl || !shardApi) return;

      const rect = boardEl.getBoundingClientRect();
      const pad = Math.max(6, Math.round(rect.width * 0.022));
      const inner = rect.width - pad * 2;
      const step = inner / GRID_SIZE;

      cells.forEach((cell) => {
        const cx = rect.left + pad + (cell.col + 0.5) * step;
        const cy = rect.top + pad + (cell.row + 0.5) * step;
        shardApi.burstCell(cx, cy, cell.color, cell.wasBottle);
      });
    },
    []
  );

  const updateBestScore = useCallback(
    (nextScore: number, linesDelta: number, bottlesDelta: number) => {
      const prevBest = getBestScoreForMode(mode);
      if (nextScore > prevBest) {
        setIsNewBest(true);
        if (prevBest > 0 && !announcedNewBestRef.current) {
          announcedNewBestRef.current = true;
          voiceCelebrations.celebrate(4, 'Incredible!');
        }
      }

      setStats((prev) => ({
        ...prev,
        bestScoreQuest:
          mode === 'quest' ? Math.max(prev.bestScoreQuest, nextScore) : prev.bestScoreQuest,
        bestScoreBlitz:
          mode === 'blitz' ? Math.max(prev.bestScoreBlitz, nextScore) : prev.bestScoreBlitz,
        bestScoreAlchemy:
          mode === 'alchemy'
            ? Math.max(prev.bestScoreAlchemy, nextScore)
            : prev.bestScoreAlchemy,
        bestScoreVault:
          mode === 'vault' ? Math.max(prev.bestScoreVault, nextScore) : prev.bestScoreVault,
        bestScoreClassic:
          mode === 'classic'
            ? Math.max(prev.bestScoreClassic, nextScore)
            : prev.bestScoreClassic,
        totalLinesCleared: prev.totalLinesCleared + linesDelta,
        totalBottlesCollected: prev.totalBottlesCollected + bottlesDelta,
      }));
    },
    [getBestScoreForMode, mode]
  );

  const triggerVoiceForClear = useCallback(
    (magnitude: number, nextStreak: number, isMegaEvent: boolean) => {
      let tier: CelebrationTier | null = null;
      if (isMegaEvent || magnitude >= 4 || nextStreak >= 5) {
        tier = 4;
      } else if (magnitude === 3 || nextStreak === 4) {
        tier = 3;
      } else if (magnitude === 2 || nextStreak === 3) {
        tier = 2;
      } else if (magnitude === 1 && nextStreak === 2) {
        tier = 1;
      }
      if (tier) {
        voiceCelebrations.celebrate(tier);
      }
    },
    []
  );

  const commitPlacement = useCallback(
    (piece: TrayPiece, startRow: number, startCol: number) => {
      if (!canPlacePiece(grid, piece.shape, startRow, startCol)) {
        soundEngine.playInvalid();
        return false;
      }

      const cellCount = piece.shape.matrix
        .flat()
        .reduce((acc, v) => acc + v, 0);

      // BRANCH A: COLOR ALCHEMY MODE (Match-4+ clusters & Prismatic Nova)
      if (mode === 'alchemy') {
        const previewHits = previewAlchemyMatches(grid, piece, startRow, startCol);
        const willMatch = previewHits.size > 0;
        const nextStreak = willMatch ? streak + 1 : streak;

        const outcome = applyAlchemyPlacement(
          grid,
          piece,
          startRow,
          startCol,
          alchemyQuotas,
          nextStreak
        );

        if (outcome.clearedCells.length > 0) {
          const keys = new Set(
            outcome.clearedCells.map((c) => `${c.row}-${c.col}`)
          );
          setClearingCells(keys);
          spawnCellShards(outcome.clearedCells);
          window.setTimeout(() => setClearingCells(new Set()), 240);
        }

        setGrid(outcome.nextGrid);
        setAlchemyQuotas(outcome.nextQuotas);

        if (outcome.clearedCells.length > 0) {
          soundEngine.playBlast(Math.max(1, outcome.clusterCount), nextStreak);
          if (settings.shakeEnabled && (outcome.triggeredNova || outcome.clusterCount >= 2)) {
            setShaking(true);
            window.setTimeout(() => setShaking(false), 230);
          }

          const title = outcome.triggeredNova
            ? 'PRISMATIC NOVA!'
            : outcome.clusterCount >= 2
              ? 'DOUBLE ALCHEMY!'
              : outcome.maxClusterSize >= 5
                ? 'GRAND CLUSTER!'
                : 'COLOR SHATTER!';
          const subtitle =
            nextStreak >= 2
              ? `STREAK x${nextStreak} · ${outcome.clearedCells.length} SHARDS`
              : `${outcome.clearedCells.length} CRYSTALS`;

          showBanner({
            id: `${Date.now()}`,
            title,
            subtitle,
            points: outcome.pointsEarned,
            tone: outcome.triggeredNova ? 'rainbow' : 'gold',
          });

          triggerVoiceForClear(
            outcome.triggeredNova ? 4 : outcome.clusterCount + (outcome.maxClusterSize >= 5 ? 1 : 0),
            nextStreak,
            outcome.triggeredNova
          );

          setStreak(nextStreak);
          setMaxStreakInRun((m) => Math.max(m, nextStreak));
          setLinesInRun((l) => l + outcome.clearedCells.length);
          setClearedInCurrentHand(true);
        } else {
          soundEngine.playPlace(cellCount);
        }

        const nextScore = score + outcome.pointsEarned;
        setScore(nextScore);
        updateBestScore(nextScore, outcome.clearedCells.length, 0);

        const nextMoves = Math.max(0, movesLeft - 1);
        setMovesLeft(nextMoves);

        // Check Alchemy Win Condition FIRST
        const allQuotasDone = outcome.nextQuotas.every((q) => q.cleared >= q.target);
        if (allQuotasDone) {
          const bonus = level * 350 + nextMoves * 40;
          setLastLevelBonus(bonus);
          setScore((s) => s + bonus);
          updateBestScore(nextScore + bonus, 0, 0);
          window.setTimeout(() => {
            soundEngine.playLevelClear();
            voiceCelebrations.celebrate(4);
            setGameState('LEVEL_CLEAR');
          }, 280);
          setSelectedUid(null);
          return true;
        }

        if (nextMoves === 0) {
          window.setTimeout(() => {
            soundEngine.playGameOver();
            setGameOverReason('Out of alchemy moves');
            setGameState('GAME_OVER');
          }, 340);
          setSelectedUid(null);
          return true;
        }

        let nextTray = tray.map((p) =>
          p.uid === piece.uid ? { ...p, used: true } : p
        );
        if (nextTray.every((p) => p.used)) {
          if (!willMatch && !clearedInCurrentHand) setStreak(0);
          setClearedInCurrentHand(false);
          nextTray = generateTrayPieces(outcome.nextGrid, 'alchemy', activePalette);
        }
        setTray(nextTray);
        setSelectedUid(null);

        if (!hasAnyValidMove(outcome.nextGrid, nextTray)) {
          window.setTimeout(() => {
            soundEngine.playGameOver();
            setGameOverReason('Board locked');
            setGameState('GAME_OVER');
          }, 360);
        }
        return true;
      }

      // BRANCH B: LINE-CLEARING MODES (Quest, Blitz, Vault, Classic)
      const preview = previewPlacementClears(grid, piece.shape, startRow, startCol);
      const willClearLines =
        preview.rowsToClear.length + preview.colsToClear.length > 0;
      const nextStreak = willClearLines ? streak + 1 : streak;

      const feverMult = mode === 'blitz' && feverTimeLeft > 0 ? 2 : 1;
      const outcome = applyPiecePlacement(
        grid,
        piece,
        startRow,
        startCol,
        nextStreak,
        feverMult
      );

      if (outcome.clearedCells.length > 0) {
        const keys = new Set(
          outcome.clearedCells.map((c) => `${c.row}-${c.col}`)
        );
        setClearingCells(keys);
        spawnCellShards(outcome.clearedCells);
        window.setTimeout(() => {
          setClearingCells(new Set());
        }, 240);
      }

      setGrid(outcome.nextGrid);

      const totalLines = outcome.rowsCleared + outcome.colsCleared;
      if (totalLines > 0) {
        soundEngine.playBlast(totalLines, nextStreak);
        if (outcome.bottlesCollected > 0 || outcome.stopwatchesCollected > 0) {
          soundEngine.playBottleCollect();
        }
        if (
          settings.shakeEnabled &&
          (totalLines >= 2 || outcome.bottlesCollected > 0 || outcome.sealsBroken > 0)
        ) {
          setShaking(true);
          window.setTimeout(() => setShaking(false), 230);
        }

        // Time Blitz time bonuses & Prism Fever trigger
        let addedTime = 0;
        let triggeredFever = false;
        if (mode === 'blitz') {
          addedTime =
            totalLines * 4 +
            (totalLines >= 2 ? (totalLines - 1) * 2 : 0) +
            outcome.stopwatchesCollected * 8;
          setTimeLeft((t) => Math.min(75, t + addedTime));
          if (totalLines >= 2 || nextStreak >= 3) {
            triggeredFever = true;
            setFeverTimeLeft(6);
          }
        }

        const lineLabel =
          totalLines >= 4
            ? 'MEGA PRISM BLAST!'
            : totalLines === 3
              ? 'TRIPLE SHATTER!'
              : totalLines === 2
                ? 'DOUBLE BLAST!'
                : triggeredFever
                  ? 'PRISM FEVER 2X!'
                  : outcome.bottlesCollected > 0
                    ? 'BOTTLE HARVEST!'
                    : outcome.sealsBroken > 0
                      ? 'SEAL SHATTERED!'
                      : 'CRYSTAL CLEAR!';

        const subParts: string[] = [];
        if (nextStreak >= 2) subParts.push(`STREAK x${nextStreak}`);
        if (addedTime > 0) subParts.push(`+${addedTime}s TIME`);
        if (outcome.bottlesCollected > 0)
          subParts.push(`+${outcome.bottlesCollected} BOTTLE`);
        if (outcome.sealsBroken > 0)
          subParts.push(`+${outcome.sealsBroken} SEAL`);

        showBanner({
          id: `${Date.now()}`,
          title: lineLabel,
          subtitle: subParts.length > 0 ? subParts.join(' · ') : undefined,
          points: outcome.pointsEarned,
          tone: totalLines >= 3 ? 'rainbow' : 'gold',
        });

        triggerVoiceForClear(
          totalLines,
          nextStreak,
          totalLines >= 4 || triggeredFever || outcome.bottlesCollected > 0 && nextStreak >= 3
        );
        if (totalLines === 1 && nextStreak < 2 && (outcome.bottlesCollected > 0 || outcome.stopwatchesCollected > 0)) {
          voiceCelebrations.celebrate(1);
        }

        setStreak(nextStreak);
        setMaxStreakInRun((m) => Math.max(m, nextStreak));
        setLinesInRun((l) => l + totalLines);
        setClearedInCurrentHand(true);
      } else {
        soundEngine.playPlace(cellCount);
      }

      const nextScore = score + outcome.pointsEarned;
      setScore(nextScore);
      updateBestScore(nextScore, totalLines, outcome.bottlesCollected);

      const nextBottlesInLevel =
        bottlesCollectedInLevel + outcome.bottlesCollected;
      setBottlesCollectedInLevel(nextBottlesInLevel);
      setBottlesInRun((b) => b + outcome.bottlesCollected);

      // Quest Win Check
      if (mode === 'quest' && nextBottlesInLevel >= bottleGoal) {
        const lvBonus = level * 300;
        setLastLevelBonus(lvBonus);
        setScore((s) => s + lvBonus);
        updateBestScore(nextScore + lvBonus, 0, 0);
        window.setTimeout(() => {
          soundEngine.playLevelClear();
          voiceCelebrations.celebrate(4);
          setGameState('LEVEL_CLEAR');
        }, 280);
        setSelectedUid(null);
        return true;
      }

      // Vault Breaker Moves & Win Check
      if (mode === 'vault') {
        const nextMoves = Math.max(0, movesLeft - 1);
        setMovesLeft(nextMoves);
        const remainingTargets = countVaultRemainingTargets(outcome.nextGrid);

        if (remainingTargets === 0) {
          const bonus = level * 400 + nextMoves * 60;
          setLastLevelBonus(bonus);
          setScore((s) => s + bonus);
          updateBestScore(nextScore + bonus, 0, 0);
          window.setTimeout(() => {
            soundEngine.playLevelClear();
            voiceCelebrations.celebrate(4);
            setGameState('LEVEL_CLEAR');
          }, 280);
          setSelectedUid(null);
          return true;
        }

        if (nextMoves === 0) {
          window.setTimeout(() => {
            soundEngine.playGameOver();
            setGameOverReason('Out of vault moves');
            setGameState('GAME_OVER');
          }, 340);
          setSelectedUid(null);
          return true;
        }
      }

      // Advance Tray
      let nextTray = tray.map((p) =>
        p.uid === piece.uid ? { ...p, used: true } : p
      );
      if (nextTray.every((p) => p.used)) {
        if (!willClearLines && !clearedInCurrentHand) {
          setStreak(0);
        }
        setClearedInCurrentHand(false);
        nextTray = generateTrayPieces(outcome.nextGrid, mode, activePalette);
      }

      setTray(nextTray);
      setSelectedUid(null);

      // Check Board Lock
      if (!hasAnyValidMove(outcome.nextGrid, nextTray)) {
        window.setTimeout(() => {
          soundEngine.playGameOver();
          setGameOverReason('No remaining moves for current pieces');
          setGameState('GAME_OVER');
        }, 360);
      }

      return true;
    },
    [
      grid,
      mode,
      streak,
      alchemyQuotas,
      score,
      movesLeft,
      level,
      tray,
      clearedInCurrentHand,
      activePalette,
      feverTimeLeft,
      bottlesCollectedInLevel,
      bottleGoal,
      settings.shakeEnabled,
      spawnCellShards,
      showBanner,
      triggerVoiceForClear,
      updateBestScore,
    ]
  );

  const getGridTargetFromPointer = useCallback(
    (drag: DragState): { row: number; col: number } | null => {
      const boardEl = boardRef.current;
      if (!boardEl) return null;

      const rect = boardEl.getBoundingClientRect();
      const pad = Math.max(6, Math.round(rect.width * 0.022));
      const inner = rect.width - pad * 2;
      const step = inner / GRID_SIZE;

      const liftY = drag.isTouch ? Math.round(step * 1.65) : 0;
      const visualCenterX = drag.pointerX;
      const visualCenterY = drag.pointerY - liftY;

      const pieceRows = drag.piece.shape.matrix.length;
      const pieceCols = drag.piece.shape.matrix[0].length;

      const topLeftX = visualCenterX - (pieceCols * step) / 2;
      const topLeftY = visualCenterY - (pieceRows * step) / 2;

      const col = Math.round((topLeftX - (rect.left + pad)) / step);
      const row = Math.round((topLeftY - (rect.top + pad)) / step);

      if (
        row < -1 ||
        col < -1 ||
        row + pieceRows > GRID_SIZE + 1 ||
        col + pieceCols > GRID_SIZE + 1
      ) {
        return null;
      }

      const clampedRow = Math.max(0, Math.min(GRID_SIZE - pieceRows, row));
      const clampedCol = Math.max(0, Math.min(GRID_SIZE - pieceCols, col));

      if (
        visualCenterX < rect.left - step * 0.6 ||
        visualCenterX > rect.right + step * 0.6 ||
        visualCenterY < rect.top - step * 0.6 ||
        visualCenterY > rect.bottom + step * 0.6
      ) {
        return null;
      }

      return { row: clampedRow, col: clampedCol };
    },
    []
  );

  useEffect(() => {
    if (!dragState) return;

    const handleMove = (e: PointerEvent) => {
      const dist = Math.hypot(
        e.clientX - dragState.startX,
        e.clientY - dragState.startY
      );
      setDragState((prev) =>
        prev
          ? {
              ...prev,
              pointerX: e.clientX,
              pointerY: e.clientY,
              hasMoved: prev.hasMoved || dist > 8,
            }
          : null
      );
    };

    const handleUp = () => {
      if (dragState.hasMoved) {
        const target = getGridTargetFromPointer(dragState);
        if (target) {
          commitPlacement(dragState.piece, target.row, target.col);
        }
      } else {
        setSelectedUid((prev) =>
          prev === dragState.piece.uid ? null : dragState.piece.uid
        );
        setKeyboardCursor((cur) => cur ?? { row: 3, col: 3 });
      }
      setDragState(null);
    };

    window.addEventListener('pointermove', handleMove);
    window.addEventListener('pointerup', handleUp);
    window.addEventListener('pointercancel', handleUp);

    return () => {
      window.removeEventListener('pointermove', handleMove);
      window.removeEventListener('pointerup', handleUp);
      window.removeEventListener('pointercancel', handleUp);
    };
  }, [dragState, getGridTargetFromPointer, commitPlacement]);

  // Keyboard shortcuts
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (settingsOpen || helpOpen) {
        if (e.key === 'Escape') {
          setSettingsOpen(false);
          setHelpOpen(false);
        }
        return;
      }

      if (gameState === 'TITLE_MENU') {
        if (e.key === 'Enter' || e.key === ' ') {
          e.preventDefault();
          startNewRun(mode);
        }
        return;
      }

      if (gameState === 'MODE_SELECT' && e.key === 'Escape') {
        e.preventDefault();
        setGameState('TITLE_MENU');
        return;
      }

      if (gameState === 'PLAYING') {
        if (e.key === 'Escape' || e.key === 'p' || e.key === 'P') {
          e.preventDefault();
          setGameState('PAUSED');
          return;
        }
        if (e.key === '1' || e.key === '2' || e.key === '3') {
          const piece = tray[Number(e.key) - 1];
          if (piece && !piece.used) {
            soundEngine.playPickup();
            setSelectedUid(piece.uid);
            setKeyboardCursor((c) => c ?? { row: 3, col: 3 });
          }
          return;
        }
        if (selectedUid && keyboardCursor) {
          if (e.key === 'ArrowUp') {
            e.preventDefault();
            setKeyboardCursor((c) =>
              c ? { ...c, row: Math.max(0, c.row - 1) } : null
            );
          } else if (e.key === 'ArrowDown') {
            e.preventDefault();
            setKeyboardCursor((c) =>
              c ? { ...c, row: Math.min(GRID_SIZE - 1, c.row + 1) } : null
            );
          } else if (e.key === 'ArrowLeft') {
            e.preventDefault();
            setKeyboardCursor((c) =>
              c ? { ...c, col: Math.max(0, c.col - 1) } : null
            );
          } else if (e.key === 'ArrowRight') {
            e.preventDefault();
            setKeyboardCursor((c) =>
              c ? { ...c, col: Math.min(GRID_SIZE - 1, c.col + 1) } : null
            );
          } else if (e.key === 'Enter' || e.key === ' ') {
            e.preventDefault();
            const piece = tray.find((p) => p.uid === selectedUid && !p.used);
            if (piece) {
              commitPlacement(piece, keyboardCursor.row, keyboardCursor.col);
            }
          }
        }
      } else if (gameState === 'PAUSED' && (e.key === 'Escape' || e.key === 'p')) {
        e.preventDefault();
        setGameState('PLAYING');
      }
    };

    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [
    gameState,
    settingsOpen,
    helpOpen,
    mode,
    tray,
    selectedUid,
    keyboardCursor,
    startNewRun,
    commitPlacement,
  ]);

  const ghostPlacement = useMemo(() => {
    if (dragState && dragState.hasMoved) {
      const target = getGridTargetFromPointer(dragState);
      if (!target) return null;
      const valid = canPlacePiece(
        grid,
        dragState.piece.shape,
        target.row,
        target.col
      );
      return {
        piece: dragState.piece,
        row: target.row,
        col: target.col,
        shape: dragState.piece.shape,
        color: dragState.piece.color,
        cellColors: dragState.piece.cellColors,
        valid,
      };
    }

    if (selectedUid && keyboardCursor) {
      const piece = tray.find((p) => p.uid === selectedUid && !p.used);
      if (!piece) return null;
      const valid = canPlacePiece(
        grid,
        piece.shape,
        keyboardCursor.row,
        keyboardCursor.col
      );
      return {
        piece,
        row: keyboardCursor.row,
        col: keyboardCursor.col,
        shape: piece.shape,
        color: piece.color,
        cellColors: piece.cellColors,
        valid,
      };
    }

    return null;
  }, [dragState, selectedUid, keyboardCursor, grid, tray, getGridTargetFromPointer]);

  const clearPreview = useMemo(() => {
    if (!ghostPlacement || !ghostPlacement.valid || mode === 'alchemy') {
      return { rowsToClear: [] as number[], colsToClear: [] as number[] };
    }
    const res = previewPlacementClears(
      grid,
      ghostPlacement.shape,
      ghostPlacement.row,
      ghostPlacement.col
    );
    return { rowsToClear: res.rowsToClear, colsToClear: res.colsToClear };
  }, [ghostPlacement, grid, mode]);

  const alchemyPreviewCells = useMemo(() => {
    if (!ghostPlacement || !ghostPlacement.valid || mode !== 'alchemy') {
      return new Set<string>();
    }
    return previewAlchemyMatches(
      grid,
      ghostPlacement.piece,
      ghostPlacement.row,
      ghostPlacement.col
    );
  }, [ghostPlacement, grid, mode]);

  const placeableMap = useMemo(() => {
    const map: Record<string, boolean> = {};
    for (const p of tray) {
      map[p.uid] = !p.used && canPieceFitAnywhere(grid, p.shape);
    }
    return map;
  }, [tray, grid]);

  const vaultRemaining = useMemo(
    () => (mode === 'vault' ? countVaultRemainingTargets(grid) : 0),
    [mode, grid]
  );

  const handleStartDrag = useCallback(
    (piece: TrayPiece, e: React.PointerEvent<HTMLButtonElement>) => {
      if (gameState !== 'PLAYING') return;
      soundEngine.playPickup();
      setDragState({
        piece,
        pointerX: e.clientX,
        pointerY: e.clientY,
        startX: e.clientX,
        startY: e.clientY,
        isTouch: e.pointerType === 'touch',
        hasMoved: false,
      });
    },
    [gameState]
  );

  const handleCellClick = useCallback(
    (row: number, col: number) => {
      if (gameState !== 'PLAYING' || !selectedUid) return;
      const piece = tray.find((p) => p.uid === selectedUid && !p.used);
      if (!piece) return;

      const rows = piece.shape.matrix.length;
      const cols = piece.shape.matrix[0].length;
      const centeredRow = Math.max(
        0,
        Math.min(GRID_SIZE - rows, row - Math.floor(rows / 2))
      );
      const centeredCol = Math.max(
        0,
        Math.min(GRID_SIZE - cols, col - Math.floor(cols / 2))
      );

      if (canPlacePiece(grid, piece.shape, row, col)) {
        commitPlacement(piece, row, col);
      } else if (canPlacePiece(grid, piece.shape, centeredRow, centeredCol)) {
        commitPlacement(piece, centeredRow, centeredCol);
      } else {
        setKeyboardCursor({ row, col });
        soundEngine.playInvalid();
      }
    },
    [gameState, selectedUid, tray, grid, commitPlacement]
  );

  const updateSettings = useCallback((patch: Partial<GameSettings>) => {
    setSettings((prev) => ({ ...prev, ...patch }));
  }, []);

  const toggleTheme = useCallback(() => {
    setSettings((prev) => ({
      ...prev,
      theme: prev.theme === 'dark' ? 'light' : 'dark',
    }));
  }, []);

  const toggleSound = useCallback(() => {
    setSettings((prev) => ({
      ...prev,
      soundEnabled: !prev.soundEnabled,
    }));
  }, []);

  const backdropVariant =
    gameState === 'SPLASH' || gameState === 'TITLE_MENU' || gameState === 'MODE_SELECT'
      ? 'title'
      : 'stage';

  return (
    <main className="relative flex h-[100dvh] w-full flex-col overflow-hidden">
      <StageBackdrop theme={settings.theme} variant={backdropVariant} />
      <ShardCanvas ref={shardRef} />

      {gameState === 'SPLASH' && (
        <SplashScreen
          theme={settings.theme}
          onComplete={() => setGameState('TITLE_MENU')}
        />
      )}

      {gameState === 'TITLE_MENU' && (
        <TitleScreen
          mode={mode}
          stats={stats}
          theme={settings.theme}
          onStartGame={() => startNewRun(mode)}
          onOpenModeSelect={() => {
            setReturnToState('TITLE_MENU');
            setGameState('MODE_SELECT');
          }}
          onOpenSettings={() => setSettingsOpen(true)}
          onOpenHelp={() => setHelpOpen(true)}
          onToggleTheme={toggleTheme}
        />
      )}

      {gameState === 'MODE_SELECT' && (
        <ModeSelectScreen
          currentMode={mode}
          stats={stats}
          onSelectAndPlay={(selectedMode) => startNewRun(selectedMode)}
          onBack={() => setGameState(returnToState)}
          onOpenSettings={() => setSettingsOpen(true)}
        />
      )}

      {gameState !== 'SPLASH' &&
        gameState !== 'TITLE_MENU' &&
        gameState !== 'MODE_SELECT' && (
          <div
            className="relative z-10 flex h-full w-full flex-col items-center justify-between"
            style={{
              paddingTop: 'env(safe-area-inset-top)',
              paddingBottom: 'env(safe-area-inset-bottom)',
            }}
          >
            <TopHud
              score={score}
              bestScore={activeBestScore}
              mode={mode}
              level={level}
              bottlesCollectedInLevel={bottlesCollectedInLevel}
              bottleGoal={bottleGoal}
              levelBottleColors={levelBottleColors}
              timeLeft={timeLeft}
              feverTimeLeft={feverTimeLeft}
              movesLeft={movesLeft}
              vaultRemainingTargets={vaultRemaining}
              vaultTotalTargets={vaultTotalTargets}
              alchemyQuotas={alchemyQuotas}
              streak={streak}
              theme={settings.theme}
              soundEnabled={settings.soundEnabled}
              onToggleTheme={toggleTheme}
              onToggleSound={toggleSound}
              onPause={() => {
                voiceCelebrations.stop();
                setGameState('PAUSED');
              }}
            />

            <div className="flex min-h-0 flex-1 w-full items-center justify-center px-1">
              <GameBoard
                boardRef={boardRef}
                boardSize={layout.boardSize}
                grid={grid}
                ghostPlacement={ghostPlacement}
                previewRows={clearPreview.rowsToClear}
                previewCols={clearPreview.colsToClear}
                alchemyPreviewCells={alchemyPreviewCells}
                clearingCells={clearingCells}
                keyboardCursor={keyboardCursor}
                selectedPiecePresent={selectedUid !== null}
                feverActive={mode === 'blitz' && feverTimeLeft > 0}
                shaking={shaking}
                banner={banner}
                onCellClick={handleCellClick}
              />
            </div>

            <PieceTray
              tray={tray}
              trayHeight={layout.trayHeight}
              selectedUid={selectedUid}
              draggingUid={dragState?.hasMoved ? dragState.piece.uid : null}
              placeableMap={placeableMap}
              onStartDrag={handleStartDrag}
              onSelectPiece={(piece) => {
                setSelectedUid((prev) => (prev === piece.uid ? null : piece.uid));
              }}
            />
          </div>
        )}

      {/* Floating Full-Scale Dragged Glass Piece */}
      {dragState && dragState.hasMoved && (
        <div
          className="pointer-events-none fixed z-50"
          style={{
            left: dragState.pointerX,
            top:
              dragState.pointerY -
              (dragState.isTouch ? Math.round(layout.cellSize * 1.65) : 0),
            transform: 'translate(-50%, -50%) scale(1.04)',
            filter: 'drop-shadow(0 16px 24px rgba(0, 0, 0, 0.55))',
          }}
          aria-hidden="true"
        >
          <div
            className="grid"
            style={{
              gridTemplateColumns: `repeat(${dragState.piece.shape.matrix[0].length}, ${Math.round(
                layout.cellSize * 0.94
              )}px)`,
              gridTemplateRows: `repeat(${dragState.piece.shape.matrix.length}, ${Math.round(
                layout.cellSize * 0.94
              )}px)`,
              gap: 3,
            }}
          >
            {dragState.piece.shape.matrix.map((rowArr, r) =>
              rowArr.map((val, c) => {
                const cellColor =
                  dragState.piece.cellColors?.[r]?.[c] ?? dragState.piece.color;
                return (
                  <div key={`${r}-${c}`} className="h-full w-full">
                    {val === 1 && <GlassBlock color={cellColor} />}
                  </div>
                );
              })
            )}
          </div>
        </div>
      )}

      <PauseModal
        open={gameState === 'PAUSED' && !settingsOpen && !helpOpen}
        score={score}
        level={level}
        mode={mode}
        onResume={() => setGameState('PLAYING')}
        onRestart={() => startNewRun(mode)}
        onSwitchMode={() => {
          setReturnToState('PAUSED');
          setGameState('MODE_SELECT');
        }}
        onOpenSettings={() => setSettingsOpen(true)}
        onOpenHelp={() => setHelpOpen(true)}
        onQuitToTitle={() => {
          voiceCelebrations.stop();
          setDragState(null);
          setSelectedUid(null);
          setGameState('TITLE_MENU');
        }}
      />

      <LevelClearModal
        open={gameState === 'LEVEL_CLEAR'}
        mode={mode}
        level={level}
        levelBonus={lastLevelBonus}
        score={score}
        onNextLevel={startNextLevel}
      />

      <GameOverModal
        open={gameState === 'GAME_OVER'}
        reason={gameOverReason}
        score={score}
        bestScore={activeBestScore}
        isNewBest={isNewBest}
        mode={mode}
        level={level}
        linesCleared={linesInRun}
        bottlesCollected={bottlesInRun}
        maxStreak={maxStreakInRun}
        onPlayAgain={() => startNewRun(mode)}
        onSwitchMode={() => {
          setReturnToState('TITLE_MENU');
          setGameState('MODE_SELECT');
        }}
        onMainMenu={() => {
          voiceCelebrations.stop();
          setDragState(null);
          setSelectedUid(null);
          setGameState('TITLE_MENU');
        }}
      />

      <SettingsModal
        open={settingsOpen}
        settings={settings}
        onClose={() => setSettingsOpen(false)}
        onUpdate={updateSettings}
      />

      <HowToPlayModal
        open={helpOpen}
        onClose={() => setHelpOpen(false)}
      />
    </main>
  );
}
