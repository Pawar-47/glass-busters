import { GLASS_COLORS } from '../styles/tokens';
import type {
  AlchemyQuota,
  GameMode,
  GlassColor,
  GridCell,
  PieceShape,
  TrayPiece,
} from '../types/game';

export const GRID_SIZE = 8;

export const PIECE_SHAPES: PieceShape[] = [
  { id: 'dot-1', name: '1x1 Shard', matrix: [[1]] },
  { id: 'bar-2h', name: '2x1 Bar', matrix: [[1, 1]] },
  { id: 'bar-2v', name: '1x2 Bar', matrix: [[1], [1]] },
  { id: 'bar-3h', name: '3x1 Bar', matrix: [[1, 1, 1]] },
  { id: 'bar-3v', name: '1x3 Bar', matrix: [[1], [1], [1]] },
  { id: 'bar-4h', name: '4x1 Beam', matrix: [[1, 1, 1, 1]] },
  { id: 'bar-4v', name: '1x4 Beam', matrix: [[1], [1], [1], [1]] },
  { id: 'bar-5h', name: '5x1 Prism', matrix: [[1, 1, 1, 1, 1]] },
  { id: 'bar-5v', name: '1x5 Prism', matrix: [[1], [1], [1], [1], [1]] },
  {
    id: 'sq-2',
    name: '2x2 Cube',
    matrix: [
      [1, 1],
      [1, 1],
    ],
  },
  {
    id: 'sq-3',
    name: '3x3 Block',
    matrix: [
      [1, 1, 1],
      [1, 1, 1],
      [1, 1, 1],
    ],
  },
  {
    id: 'corner-2a',
    name: 'Mini L',
    matrix: [
      [1, 0],
      [1, 1],
    ],
  },
  {
    id: 'corner-2b',
    name: 'Mini J',
    matrix: [
      [0, 1],
      [1, 1],
    ],
  },
  {
    id: 'corner-2c',
    name: 'Mini Corner',
    matrix: [
      [1, 1],
      [1, 0],
    ],
  },
  {
    id: 'L-3a',
    name: 'L-Prism',
    matrix: [
      [1, 0],
      [1, 0],
      [1, 1],
    ],
  },
  {
    id: 'L-3b',
    name: 'J-Prism',
    matrix: [
      [0, 1],
      [0, 1],
      [1, 1],
    ],
  },
  {
    id: 'T-3',
    name: 'T-Crown',
    matrix: [
      [1, 1, 1],
      [0, 1, 0],
    ],
  },
  {
    id: 'Z-3',
    name: 'Z-Zig',
    matrix: [
      [1, 1, 0],
      [0, 1, 1],
    ],
  },
  {
    id: 'big-L',
    name: 'Grand Corner',
    matrix: [
      [1, 0, 0],
      [1, 0, 0],
      [1, 1, 1],
    ],
  },
];

let uidCounter = 1;
const nextUid = () => `piece-${uidCounter++}-${Math.random().toString(36).slice(2, 6)}`;

export function createEmptyGrid(): GridCell[][] {
  return Array.from({ length: GRID_SIZE }, () =>
    Array.from({ length: GRID_SIZE }, () => ({
      color: null,
      bottle: null,
      obstacle: 'none',
    }))
  );
}

export function cloneGrid(grid: GridCell[][]): GridCell[][] {
  return grid.map((row) => row.map((cell) => ({ ...cell })));
}

export function countPieceCells(shape: PieceShape): number {
  let count = 0;
  for (const row of shape.matrix) {
    for (const val of row) {
      if (val === 1) count++;
    }
  }
  return count;
}

export function isCellBlockedForPlacement(cell: GridCell): boolean {
  return (
    cell.color !== null ||
    cell.bottle !== null ||
    cell.obstacle === 'pillar' ||
    cell.obstacle === 'seal2' ||
    cell.obstacle === 'seal1' ||
    cell.obstacle === 'stopwatch'
  );
}

/**
 * Counts toward completing a row/col in line-clearing modes.
 * Pillars act as chamber dividers (non-pillar cells around them form the clearable segment).
 */
export function isCellFilledForLine(cell: GridCell): boolean {
  return (
    cell.color !== null ||
    cell.bottle !== null ||
    cell.obstacle === 'pillar' ||
    cell.obstacle === 'seal2' ||
    cell.obstacle === 'seal1' ||
    cell.obstacle === 'stopwatch'
  );
}

export function canPlacePiece(
  grid: GridCell[][],
  shape: PieceShape,
  startRow: number,
  startCol: number
): boolean {
  const rows = shape.matrix.length;
  const cols = shape.matrix[0].length;

  if (
    startRow < 0 ||
    startCol < 0 ||
    startRow + rows > GRID_SIZE ||
    startCol + cols > GRID_SIZE
  ) {
    return false;
  }

  for (let r = 0; r < rows; r++) {
    for (let c = 0; c < cols; c++) {
      if (shape.matrix[r][c] === 1) {
        if (isCellBlockedForPlacement(grid[startRow + r][startCol + c])) {
          return false;
        }
      }
    }
  }
  return true;
}

export function canPieceFitAnywhere(grid: GridCell[][], shape: PieceShape): boolean {
  const rows = shape.matrix.length;
  const cols = shape.matrix[0].length;
  for (let r = 0; r <= GRID_SIZE - rows; r++) {
    for (let c = 0; c <= GRID_SIZE - cols; c++) {
      if (canPlacePiece(grid, shape, r, c)) {
        return true;
      }
    }
  }
  return false;
}

export function hasAnyValidMove(grid: GridCell[][], tray: TrayPiece[]): boolean {
  return tray.some((p) => !p.used && canPieceFitAnywhere(grid, p.shape));
}

function randomColor(palette: GlassColor[] = GLASS_COLORS): GlassColor {
  return palette[Math.floor(Math.random() * palette.length)];
}

export function generateTrayPieces(
  grid: GridCell[][],
  mode: GameMode = 'quest',
  activePalette: GlassColor[] = GLASS_COLORS
): TrayPiece[] {
  if (mode === 'alchemy') {
    return generateAlchemyTray(grid, activePalette);
  }

  const pieces: TrayPiece[] = [];
  const smallShapes = PIECE_SHAPES.filter((s) => countPieceCells(s) <= 3);

  // In Time Blitz & Vault Breaker, bias slightly toward crisp 1-4 cell shapes for snappy flow
  const basePool =
    mode === 'blitz' || mode === 'vault'
      ? PIECE_SHAPES.filter((s) => s.id !== 'sq-3' && s.id !== 'big-L' && s.id !== 'bar-5h' && s.id !== 'bar-5v')
      : PIECE_SHAPES.filter((s) => s.id !== 'sq-3' && s.id !== 'big-L');

  for (let i = 0; i < 3; i++) {
    const pool =
      mode === 'quest' || mode === 'classic'
        ? Math.random() < 0.88
          ? basePool
          : PIECE_SHAPES
        : basePool;
    const shape = pool[Math.floor(Math.random() * pool.length)];
    pieces.push({
      uid: nextUid(),
      shape,
      color: randomColor(activePalette),
      used: false,
    });
  }

  // Fairness guarantee: ensure at least one piece fits if any small shape fits
  if (!hasAnyValidMove(grid, pieces)) {
    const fittingSmall = smallShapes.filter((s) => canPieceFitAnywhere(grid, s));
    if (fittingSmall.length > 0) {
      const picked = fittingSmall[Math.floor(Math.random() * fittingSmall.length)];
      pieces[0] = {
        uid: nextUid(),
        shape: picked,
        color: randomColor(activePalette),
        used: false,
      };
    }
  }

  return pieces;
}

/* ============================================================================
   COLOR ALCHEMY ENGINE (Cluster Match-4+ & Prismatic Catalyst)
   ============================================================================ */

const ALCHEMY_SHAPES = PIECE_SHAPES.filter((s) => countPieceCells(s) <= 4 && s.id !== 'bar-4h' && s.id !== 'bar-4v');

export function generateAlchemyTray(
  grid: GridCell[][],
  palette: GlassColor[]
): TrayPiece[] {
  const pieces: TrayPiece[] = [];
  for (let i = 0; i < 3; i++) {
    const shape = ALCHEMY_SHAPES[Math.floor(Math.random() * ALCHEMY_SHAPES.length)];
    const primary = randomColor(palette);
    const secondary = randomColor(palette);
    const multiColor = countPieceCells(shape) >= 2 && Math.random() < 0.55;

    const cellColors: (GlassColor | null)[][] = shape.matrix.map((row, r) =>
      row.map((val, c) => {
        if (val !== 1) return null;
        if (!multiColor) return primary;
        return (r + c) % 2 === 0 ? primary : secondary;
      })
    );

    pieces.push({
      uid: nextUid(),
      shape,
      color: primary,
      cellColors,
      used: false,
    });
  }

  if (!hasAnyValidMove(grid, pieces)) {
    const dot = PIECE_SHAPES[0];
    if (canPieceFitAnywhere(grid, dot)) {
      const color = randomColor(palette);
      pieces[0] = {
        uid: nextUid(),
        shape: dot,
        color,
        cellColors: [[color]],
        used: false,
      };
    }
  }

  return pieces;
}

export interface AlchemySetup {
  grid: GridCell[][];
  quotas: AlchemyQuota[];
  activePalette: GlassColor[];
  movesLimit: number;
}

export function createAlchemyStage(stage: number): AlchemySetup {
  const grid = createEmptyGrid();
  const paletteCount = Math.min(3 + Math.floor((stage - 1) / 2), 5);
  // Rotate palette deterministically per stage
  const rotated = [...GLASS_COLORS.slice(stage % GLASS_COLORS.length), ...GLASS_COLORS.slice(0, stage % GLASS_COLORS.length)];
  const activePalette = rotated.slice(0, paletteCount);

  // Target quotas: 3 main colors from activePalette
  const targetPerColor = Math.min(8 + (stage - 1) * 2, 16);
  const quotas: AlchemyQuota[] = activePalette.slice(0, 3).map((color) => ({
    color,
    target: targetPerColor,
    cleared: 0,
  }));

  // Seed 10-14 scattered starter crystals without pre-forming clusters of 4
  const starterCount = Math.min(10 + stage, 16);
  let placed = 0;
  let tries = 0;
  while (placed < starterCount && tries < 120) {
    tries++;
    const r = 1 + Math.floor(Math.random() * (GRID_SIZE - 2));
    const c = 1 + Math.floor(Math.random() * (GRID_SIZE - 2));
    if (grid[r][c].color !== null) continue;
    const candidate = randomColor(activePalette);
    // Avoid creating 3+ adjacent same color at start
    let sameNeighbors = 0;
    for (const [dr, dc] of [[1, 0], [-1, 0], [0, 1], [0, -1]]) {
      if (grid[r + dr]?.[c + dc]?.color === candidate) sameNeighbors++;
    }
    if (sameNeighbors <= 1) {
      grid[r][c].color = candidate;
      placed++;
    }
  }

  const movesLimit = Math.max(18, 24 - Math.floor((stage - 1) / 2));
  return { grid, quotas, activePalette, movesLimit };
}

function findColorCluster(
  grid: GridCell[][],
  startR: number,
  startC: number,
  targetColor: GlassColor
): Array<[number, number]> {
  const visited = new Set<string>();
  const queue: Array<[number, number]> = [[startR, startC]];
  const cluster: Array<[number, number]> = [];
  visited.add(`${startR}-${startC}`);

  while (queue.length > 0) {
    const [r, c] = queue.shift()!;
    cluster.push([r, c]);

    for (const [dr, dc] of [[1, 0], [-1, 0], [0, 1], [0, -1]]) {
      const nr = r + dr;
      const nc = c + dc;
      const key = `${nr}-${nc}`;
      if (
        nr >= 0 &&
        nr < GRID_SIZE &&
        nc >= 0 &&
        nc < GRID_SIZE &&
        !visited.has(key) &&
        grid[nr][nc].color === targetColor
      ) {
        visited.add(key);
        queue.push([nr, nc]);
      }
    }
  }
  return cluster;
}

export function previewAlchemyMatches(
  grid: GridCell[][],
  piece: TrayPiece,
  startRow: number,
  startCol: number
): Set<string> {
  const virtual = cloneGrid(grid);
  const placedCoords: Array<[number, number, GlassColor]> = [];

  for (let r = 0; r < piece.shape.matrix.length; r++) {
    for (let c = 0; c < piece.shape.matrix[0].length; c++) {
      if (piece.shape.matrix[r][c] === 1) {
        const colColor = piece.cellColors?.[r]?.[c] ?? piece.color;
        virtual[startRow + r][startCol + c].color = colColor;
        placedCoords.push([startRow + r, startCol + c, colColor]);
      }
    }
  }

  const highlighted = new Set<string>();
  for (const [r, c, color] of placedCoords) {
    if (highlighted.has(`${r}-${c}`)) continue;
    const cluster = findColorCluster(virtual, r, c, color);
    if (cluster.length >= 4) {
      cluster.forEach(([cr, cc]) => highlighted.add(`${cr}-${cc}`));
    }
  }
  return highlighted;
}

export interface AlchemyOutcome {
  nextGrid: GridCell[][];
  clearedCells: Array<{ row: number; col: number; color: GlassColor; wasBottle: boolean }>;
  nextQuotas: AlchemyQuota[];
  clusterCount: number;
  maxClusterSize: number;
  triggeredNova: boolean;
  pointsEarned: number;
}

export function applyAlchemyPlacement(
  grid: GridCell[][],
  piece: TrayPiece,
  startRow: number,
  startCol: number,
  quotas: AlchemyQuota[],
  nextStreak: number
): AlchemyOutcome {
  const nextGrid = cloneGrid(grid);
  for (let r = 0; r < GRID_SIZE; r++) {
    for (let c = 0; c < GRID_SIZE; c++) {
      nextGrid[r][c].justPlaced = false;
      nextGrid[r][c].clearing = false;
    }
  }

  const placedCoords: Array<[number, number, GlassColor]> = [];
  for (let r = 0; r < piece.shape.matrix.length; r++) {
    for (let c = 0; c < piece.shape.matrix[0].length; c++) {
      if (piece.shape.matrix[r][c] === 1) {
        const cellColor = piece.cellColors?.[r]?.[c] ?? piece.color;
        nextGrid[startRow + r][startCol + c].color = cellColor;
        nextGrid[startRow + r][startCol + c].justPlaced = true;
        placedCoords.push([startRow + r, startCol + c, cellColor]);
      }
    }
  }

  const toClear = new Map<string, { row: number; col: number; color: GlassColor }>();
  let clusterCount = 0;
  let maxClusterSize = 0;
  let triggeredNova = false;

  for (const [r, c, color] of placedCoords) {
    if (toClear.has(`${r}-${c}`)) continue;
    const cluster = findColorCluster(nextGrid, r, c, color);
    if (cluster.length >= 4) {
      clusterCount++;
      maxClusterSize = Math.max(maxClusterSize, cluster.length);
      cluster.forEach(([cr, cc]) => {
        toClear.set(`${cr}-${cc}`, { row: cr, col: cc, color });
      });

      // Cluster of 6+ triggers a 3x3 Prismatic Nova around the placed anchor!
      if (cluster.length >= 6) {
        triggeredNova = true;
        for (let dr = -1; dr <= 1; dr++) {
          for (let dc = -1; dc <= 1; dc++) {
            const nr = r + dr;
            const nc = c + dc;
            if (nr >= 0 && nr < GRID_SIZE && nc >= 0 && nc < GRID_SIZE) {
              const adjColor = nextGrid[nr][nc].color;
              if (adjColor) {
                toClear.set(`${nr}-${nc}`, { row: nr, col: nc, color: adjColor });
              }
            }
          }
        }
      }
    }
  }

  const nextQuotas = quotas.map((q) => ({ ...q }));
  const clearedCells: Array<{ row: number; col: number; color: GlassColor; wasBottle: boolean }> = [];

  for (const item of toClear.values()) {
    clearedCells.push({
      row: item.row,
      col: item.col,
      color: item.color,
      wasBottle: triggeredNova,
    });
    nextGrid[item.row][item.col].color = null;
    nextGrid[item.row][item.col].justPlaced = false;

    const q = nextQuotas.find((entry) => entry.color === item.color);
    if (q) {
      q.cleared = Math.min(q.target, q.cleared + 1);
    }
  }

  const placementPoints = placedCoords.length * 10;
  const clusterPoints =
    clearedCells.length > 0
      ? clearedCells.length * 45 * Math.max(1, clusterCount) * Math.max(1, nextStreak) +
        (triggeredNova ? 250 : 0)
      : 0;

  return {
    nextGrid,
    clearedCells,
    nextQuotas,
    clusterCount,
    maxClusterSize,
    triggeredNova,
    pointsEarned: placementPoints + clusterPoints,
  };
}

/* ============================================================================
   LEVEL & BOARD SETUPS FOR QUEST, BLITZ, VAULT, CLASSIC
   ============================================================================ */

export interface ModeBoardSetup {
  grid: GridCell[][];
  bottleGoal: number;
  sealsTotal: number;
  movesLimit: number;
  quotas: AlchemyQuota[];
  activePalette: GlassColor[];
}

const VAULT_TEMPLATES: Array<{
  pillars: Array<[number, number]>;
  seals: Array<[number, number]>;
  bottles: Array<[number, number]>;
  moves: number;
}> = [
  {
    pillars: [
      [0, 0], [0, 7], [7, 0], [7, 7],
    ],
    seals: [
      [2, 3], [2, 4], [5, 3], [5, 4],
    ],
    bottles: [
      [3, 2], [4, 5],
    ],
    moves: 16,
  },
  {
    pillars: [
      [3, 3], [3, 4], [4, 3], [4, 4],
    ],
    seals: [
      [1, 3], [1, 4], [6, 3], [6, 4], [3, 1], [4, 6],
    ],
    bottles: [
      [2, 2], [5, 5],
    ],
    moves: 18,
  },
  {
    pillars: [
      [1, 1], [1, 6], [6, 1], [6, 6],
    ],
    seals: [
      [2, 4], [3, 2], [4, 5], [5, 3], [3, 5], [4, 2],
    ],
    bottles: [
      [0, 4], [7, 3], [3, 3],
    ],
    moves: 18,
  },
  {
    pillars: [
      [2, 2], [2, 5], [5, 2], [5, 5], [0, 3], [7, 4],
    ],
    seals: [
      [1, 3], [1, 4], [3, 1], [4, 6], [6, 3], [6, 4], [3, 4], [4, 3],
    ],
    bottles: [
      [0, 0], [7, 7], [3, 3],
    ],
    moves: 20,
  },
];

export function countVaultRemainingTargets(grid: GridCell[][]): number {
  let count = 0;
  for (let r = 0; r < GRID_SIZE; r++) {
    for (let c = 0; c < GRID_SIZE; c++) {
      const cell = grid[r][c];
      if (cell.bottle !== null || cell.obstacle === 'seal2' || cell.obstacle === 'seal1') {
        count++;
      }
    }
  }
  return count;
}

export function spawnStopwatchOnGrid(grid: GridCell[][]): GridCell[][] {
  const next = cloneGrid(grid);
  const empties: Array<[number, number]> = [];
  for (let r = 0; r < GRID_SIZE; r++) {
    for (let c = 0; c < GRID_SIZE; c++) {
      if (!isCellBlockedForPlacement(next[r][c])) {
        empties.push([r, c]);
      }
    }
  }
  if (empties.length > 0) {
    const [r, c] = empties[Math.floor(Math.random() * empties.length)];
    next[r][c].obstacle = 'stopwatch';
  }
  return next;
}

export function createBoardForMode(mode: GameMode, stage: number): ModeBoardSetup {
  if (mode === 'classic') {
    return {
      grid: createEmptyGrid(),
      bottleGoal: 0,
      sealsTotal: 0,
      movesLimit: 0,
      quotas: [],
      activePalette: GLASS_COLORS,
    };
  }

  if (mode === 'blitz') {
    let grid = createEmptyGrid();
    // Place 2 stopwatch crystals on distinct rows/cols for instant +8s excitement
    grid[2][2].obstacle = 'stopwatch';
    grid[5][5].obstacle = 'stopwatch';
    // Sprinkle 4 decorative blocks so quick clears happen early
    grid[2][0].color = 'ruby';
    grid[2][7].color = 'turquoise';
    grid[5][1].color = 'gold';
    grid[5][6].color = 'sapphire';
    return {
      grid,
      bottleGoal: 0,
      sealsTotal: 0,
      movesLimit: 0,
      quotas: [],
      activePalette: GLASS_COLORS,
    };
  }

  if (mode === 'alchemy') {
    const setup = createAlchemyStage(stage);
    return {
      grid: setup.grid,
      bottleGoal: 0,
      sealsTotal: 0,
      movesLimit: setup.movesLimit,
      quotas: setup.quotas,
      activePalette: setup.activePalette,
    };
  }

  if (mode === 'vault') {
    const grid = createEmptyGrid();
    const tpl = VAULT_TEMPLATES[(stage - 1) % VAULT_TEMPLATES.length];
    for (const [r, c] of tpl.pillars) {
      grid[r][c].obstacle = 'pillar';
    }
    for (const [r, c] of tpl.seals) {
      grid[r][c].obstacle = 'seal2';
    }
    tpl.bottles.forEach(([r, c], idx) => {
      grid[r][c].bottle = GLASS_COLORS[(stage + idx) % GLASS_COLORS.length];
    });
    return {
      grid,
      bottleGoal: tpl.bottles.length,
      sealsTotal: countVaultRemainingTargets(grid),
      movesLimit: tpl.moves + (stage > 4 ? 2 : 0),
      quotas: [],
      activePalette: GLASS_COLORS,
    };
  }

  // Bottle Quest (Main Mode)
  const grid = createEmptyGrid();
  const bottleGoal = Math.min(2 + Math.floor((stage - 1) / 2), 5);
  const candidates: Array<[number, number]> = [];
  for (let r = 1; r < GRID_SIZE - 1; r++) {
    for (let c = 1; c < GRID_SIZE - 1; c++) {
      candidates.push([r, c]);
    }
  }

  for (let i = candidates.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [candidates[i], candidates[j]] = [candidates[j], candidates[i]];
  }

  const chosenCols = new Set<number>();
  const chosenRows = new Set<number>();
  let placedBottles = 0;

  for (const [r, c] of candidates) {
    if (placedBottles >= bottleGoal) break;
    if (placedBottles < 4 && (chosenRows.has(r) || chosenCols.has(c))) continue;
    grid[r][c].bottle = GLASS_COLORS[(stage + placedBottles) % GLASS_COLORS.length];
    chosenRows.add(r);
    chosenCols.add(c);
    placedBottles++;
  }

  for (const [r, c] of candidates) {
    if (placedBottles >= bottleGoal) break;
    if (grid[r][c].bottle === null) {
      grid[r][c].bottle = GLASS_COLORS[(stage + placedBottles) % GLASS_COLORS.length];
      placedBottles++;
    }
  }

  const starterBlocks = Math.min(Math.max(0, (stage - 1) * 2), 8);
  let added = 0;
  let attempts = 0;
  while (added < starterBlocks && attempts < 60) {
    attempts++;
    const r = Math.floor(Math.random() * GRID_SIZE);
    const c = Math.floor(Math.random() * GRID_SIZE);
    if (!isCellBlockedForPlacement(grid[r][c])) {
      grid[r][c].color = randomColor();
      added++;
    }
  }

  return {
    grid,
    bottleGoal,
    sealsTotal: 0,
    movesLimit: 0,
    quotas: [],
    activePalette: GLASS_COLORS,
  };
}

export interface LinePreviewResult {
  rowsToClear: number[];
  colsToClear: number[];
  bottlesToHarvest: Array<{ row: number; col: number; color: GlassColor }>;
}

/**
 * Predicts which rows/columns (and bottles inside them) would clear if a piece is placed at (startRow, startCol)
 */
export function previewPlacementClears(
  grid: GridCell[][],
  shape: PieceShape,
  startRow: number,
  startCol: number
): LinePreviewResult {
  const virtualFilled: boolean[][] = grid.map((row) =>
    row.map((cell) => isCellFilledForLine(cell))
  );

  for (let r = 0; r < shape.matrix.length; r++) {
    for (let c = 0; c < shape.matrix[0].length; c++) {
      if (shape.matrix[r][c] === 1) {
        virtualFilled[startRow + r][startCol + c] = true;
      }
    }
  }

  const rowsToClear: number[] = [];
  const colsToClear: number[] = [];

  for (let r = 0; r < GRID_SIZE; r++) {
    // Only clear a row if it isn't 100% pillars and every cell is filled
    if (
      virtualFilled[r].every(Boolean) &&
      grid[r].some((cell) => cell.obstacle !== 'pillar')
    ) {
      rowsToClear.push(r);
    }
  }

  for (let c = 0; c < GRID_SIZE; c++) {
    let full = true;
    let hasNonPillar = false;
    for (let r = 0; r < GRID_SIZE; r++) {
      if (grid[r][c].obstacle !== 'pillar') hasNonPillar = true;
      if (!virtualFilled[r][c]) {
        full = false;
        break;
      }
    }
    if (full && hasNonPillar) colsToClear.push(c);
  }

  const rowSet = new Set(rowsToClear);
  const colSet = new Set(colsToClear);
  const bottlesToHarvest: Array<{ row: number; col: number; color: GlassColor }> = [];

  if (rowSet.size > 0 || colSet.size > 0) {
    for (let r = 0; r < GRID_SIZE; r++) {
      for (let c = 0; c < GRID_SIZE; c++) {
        if ((rowSet.has(r) || colSet.has(c)) && grid[r][c].bottle) {
          bottlesToHarvest.push({
            row: r,
            col: c,
            color: grid[r][c].bottle!,
          });
        }
      }
    }
  }

  return { rowsToClear, colsToClear, bottlesToHarvest };
}

export interface PlacementOutcome {
  nextGrid: GridCell[][];
  clearedCells: Array<{ row: number; col: number; color: GlassColor; wasBottle: boolean }>;
  rowsCleared: number;
  colsCleared: number;
  bottlesCollected: number;
  stopwatchesCollected: number;
  sealsBroken: number;
  pointsEarned: number;
}

export function applyPiecePlacement(
  grid: GridCell[][],
  piece: TrayPiece,
  startRow: number,
  startCol: number,
  nextStreak: number,
  scoreMultiplier = 1
): PlacementOutcome {
  let nextGrid = cloneGrid(grid);
  for (let r = 0; r < GRID_SIZE; r++) {
    for (let c = 0; c < GRID_SIZE; c++) {
      nextGrid[r][c].justPlaced = false;
      nextGrid[r][c].clearing = false;
    }
  }

  let placedCellCount = 0;
  for (let r = 0; r < piece.shape.matrix.length; r++) {
    for (let c = 0; c < piece.shape.matrix[0].length; c++) {
      if (piece.shape.matrix[r][c] === 1) {
        nextGrid[startRow + r][startCol + c].color = piece.color;
        nextGrid[startRow + r][startCol + c].justPlaced = true;
        placedCellCount++;
      }
    }
  }

  const fullRows: number[] = [];
  const fullCols: number[] = [];

  for (let r = 0; r < GRID_SIZE; r++) {
    if (
      nextGrid[r].every(isCellFilledForLine) &&
      nextGrid[r].some((cell) => cell.obstacle !== 'pillar')
    ) {
      fullRows.push(r);
    }
  }

  for (let c = 0; c < GRID_SIZE; c++) {
    let allFull = true;
    let hasNonPillar = false;
    for (let r = 0; r < GRID_SIZE; r++) {
      if (nextGrid[r][c].obstacle !== 'pillar') hasNonPillar = true;
      if (!isCellFilledForLine(nextGrid[r][c])) {
        allFull = false;
        break;
      }
    }
    if (allFull && hasNonPillar) fullCols.push(c);
  }

  const rowSet = new Set(fullRows);
  const colSet = new Set(fullCols);
  const clearedCells: Array<{
    row: number;
    col: number;
    color: GlassColor;
    wasBottle: boolean;
  }> = [];
  let bottlesCollected = 0;
  let stopwatchesCollected = 0;
  let sealsBroken = 0;

  if (rowSet.size > 0 || colSet.size > 0) {
    for (let r = 0; r < GRID_SIZE; r++) {
      for (let c = 0; c < GRID_SIZE; c++) {
        if (rowSet.has(r) || colSet.has(c)) {
          const cell = nextGrid[r][c];
          if (cell.obstacle === 'pillar') continue;

          if (cell.obstacle === 'seal2') {
            // Crack 2-hit armored seal down to 1-hit
            nextGrid[r][c].obstacle = 'seal1';
            clearedCells.push({
              row: r,
              col: c,
              color: 'turquoise',
              wasBottle: false,
            });
            continue;
          }

          if (cell.obstacle === 'seal1') {
            sealsBroken++;
            nextGrid[r][c].obstacle = 'none';
            clearedCells.push({
              row: r,
              col: c,
              color: 'emerald',
              wasBottle: true,
            });
            continue;
          }

          const wasStopwatch = cell.obstacle === 'stopwatch';
          if (wasStopwatch) {
            stopwatchesCollected++;
            nextGrid[r][c].obstacle = 'none';
          }

          const wasBottle = cell.bottle !== null;
          const cellColor = wasStopwatch
            ? 'turquoise'
            : cell.bottle ?? cell.color ?? piece.color;
          if (wasBottle) bottlesCollected++;

          clearedCells.push({
            row: r,
            col: c,
            color: cellColor,
            wasBottle: wasBottle || wasStopwatch,
          });
          nextGrid[r][c].color = null;
          nextGrid[r][c].bottle = null;
          nextGrid[r][c].justPlaced = false;
        }
      }
    }
  }

  // Respawn stopwatch crystals in Blitz if one was collected
  for (let i = 0; i < stopwatchesCollected; i++) {
    nextGrid = spawnStopwatchOnGrid(nextGrid);
  }

  const totalLines = fullRows.length + fullCols.length;
  const placementPoints = placedCellCount * 10;
  const lineBonus =
    totalLines > 0
      ? totalLines * 100 * totalLines * Math.max(1, nextStreak)
      : 0;
  const bottleBonus = bottlesCollected * 250 + sealsBroken * 150 + stopwatchesCollected * 150;

  return {
    nextGrid,
    clearedCells,
    rowsCleared: fullRows.length,
    colsCleared: fullCols.length,
    bottlesCollected,
    stopwatchesCollected,
    sealsBroken,
    pointsEarned: Math.round((placementPoints + lineBonus + bottleBonus) * scoreMultiplier),
  };
}
