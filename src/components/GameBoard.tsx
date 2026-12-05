import React from 'react';
import { GRID_SIZE } from '../engine/puzzleLogic';
import { GlassBlock, GlassBottleToken, ObstacleTile } from './GlassBlock';
import type {
  ComboBanner,
  GlassColor,
  GridCell,
  PieceShape,
} from '../types/game';

interface GameBoardProps {
  boardRef: React.RefObject<HTMLDivElement | null>;
  boardSize: number;
  grid: GridCell[][];
  ghostPlacement: {
    row: number;
    col: number;
    shape: PieceShape;
    color: GlassColor;
    cellColors?: (GlassColor | null)[][];
    valid: boolean;
  } | null;
  previewRows: number[];
  previewCols: number[];
  alchemyPreviewCells: Set<string>;
  clearingCells: Set<string>;
  keyboardCursor: { row: number; col: number } | null;
  selectedPiecePresent: boolean;
  feverActive?: boolean;
  shaking: boolean;
  banner: ComboBanner | null;
  onCellClick: (row: number, col: number) => void;
}

export const GameBoard: React.FC<GameBoardProps> = ({
  boardRef,
  boardSize,
  grid,
  ghostPlacement,
  previewRows,
  previewCols,
  alchemyPreviewCells,
  clearingCells,
  keyboardCursor,
  selectedPiecePresent,
  feverActive = false,
  shaking,
  banner,
  onCellClick,
}) => {
  const previewRowSet = new Set(previewRows);
  const previewColSet = new Set(previewCols);

  const getGhostColor = (r: number, c: number): GlassColor | null => {
    if (!ghostPlacement) return null;
    const lr = r - ghostPlacement.row;
    const lc = c - ghostPlacement.col;
    if (
      lr < 0 ||
      lc < 0 ||
      lr >= ghostPlacement.shape.matrix.length ||
      lc >= ghostPlacement.shape.matrix[0].length
    ) {
      return null;
    }
    if (ghostPlacement.shape.matrix[lr][lc] !== 1) return null;
    return ghostPlacement.cellColors?.[lr]?.[lc] ?? ghostPlacement.color;
  };

  const framePad = Math.max(6, Math.round(boardSize * 0.022));
  const innerSize = boardSize - framePad * 2;
  const cellGap = Math.max(2, Math.round(innerSize * 0.009));

  return (
    <div className="relative z-10 flex items-center justify-center">
      {/* Ambient Radial Rim Glow behind Board Pedestal */}
      <div
        className="pointer-events-none absolute -inset-4 rounded-[34px] transition-opacity duration-300"
        style={{
          opacity: feverActive ? 1 : 0.85,
          background: feverActive
            ? 'radial-gradient(circle, rgba(251, 191, 36, 0.45) 0%, rgba(236, 72, 153, 0.25) 50%, transparent 74%)'
            : 'radial-gradient(circle, rgba(251, 191, 36, 0.24) 0%, rgba(59, 130, 246, 0.16) 50%, transparent 74%)',
        }}
        aria-hidden="true"
      />

      {/* Sculpted Dimensional Board Pedestal */}
      <div
        ref={boardRef}
        style={{
          width: boardSize,
          height: boardSize,
          padding: framePad,
          background: feverActive
            ? 'linear-gradient(180deg, #FDE047 0%, #F59E0B 50%, #D97706 100%)'
            : 'var(--gb-board-outer)',
          borderColor: feverActive ? '#FFFBEB' : 'var(--gb-board-bevel)',
          boxShadow: feverActive
            ? '0 10px 0 #92400E, 0 0 44px rgba(251, 191, 36, 0.65)'
            : 'var(--gb-board-shadow)',
        }}
        className={`relative shrink-0 rounded-[24px] border-t-2 border-x transition-shadow duration-200 ${
          shaking ? 'animate-gb-shake' : ''
        }`}
      >
        {/* Recessed Inner Crystal Grid Well */}
        <div
          style={{
            backgroundColor: 'var(--gb-board-inner)',
            gap: cellGap,
            padding: cellGap,
          }}
          className="relative grid h-full w-full grid-cols-8 grid-rows-8 rounded-[18px] shadow-[inset_0_4px_12px_rgba(0,0,0,0.65)]"
          role="grid"
          aria-label="8 by 8 Glass Blast puzzle grid"
        >
          {/* Line-Clear Illumination Beams */}
          {previewRows.map((r) => (
            <div
              key={`row-beam-${r}`}
              className="pointer-events-none absolute left-1 right-1 z-20 rounded-lg"
              style={{
                top: `calc(${(r / GRID_SIZE) * 100}% + 2px)`,
                height: `calc(${100 / GRID_SIZE}% - 4px)`,
                background:
                  'linear-gradient(90deg, rgba(255,215,64,0.12) 0%, rgba(255,235,130,0.42) 50%, rgba(255,215,64,0.12) 100%)',
                boxShadow: '0 0 18px rgba(255, 215, 64, 0.72)',
              }}
            />
          ))}
          {previewCols.map((c) => (
            <div
              key={`col-beam-${c}`}
              className="pointer-events-none absolute top-1 bottom-1 z-20 rounded-lg"
              style={{
                left: `calc(${(c / GRID_SIZE) * 100}% + 2px)`,
                width: `calc(${100 / GRID_SIZE}% - 4px)`,
                background:
                  'linear-gradient(180deg, rgba(255,215,64,0.12) 0%, rgba(255,235,130,0.42) 50%, rgba(255,215,64,0.12) 100%)',
                boxShadow: '0 0 18px rgba(255, 215, 64, 0.72)',
              }}
            />
          ))}

          {grid.map((rowArr, r) =>
            rowArr.map((cell, c) => {
              const key = `${r}-${c}`;
              const ghostColor = getGhostColor(r, c);
              const isHighlightClear =
                previewRowSet.has(r) ||
                previewColSet.has(c) ||
                alchemyPreviewCells.has(key);
              const isClearing = clearingCells.has(key);
              const isCursor =
                selectedPiecePresent &&
                keyboardCursor?.row === r &&
                keyboardCursor?.col === c;
              const obstacle = cell.obstacle ?? 'none';

              return (
                <button
                  key={key}
                  type="button"
                  data-grid-cell={key}
                  onClick={() => onCellClick(r, c)}
                  aria-label={`Row ${r + 1} Column ${c + 1}${
                    cell.color
                      ? ` ${cell.color} block`
                      : cell.bottle
                        ? ` ${cell.bottle} bottle`
                        : obstacle !== 'none'
                          ? ` ${obstacle}`
                          : ' empty'
                  }`}
                  style={{
                    backgroundColor: 'var(--gb-board-well)',
                    borderColor: isCursor
                      ? '#FDE047'
                      : 'var(--gb-board-well-edge)',
                  }}
                  className={`relative h-full w-full rounded-[20%] border transition-colors duration-100 focus:outline-none ${
                    selectedPiecePresent ? 'cursor-pointer' : 'cursor-default'
                  }`}
                >
                  <div
                    className="pointer-events-none absolute inset-0 rounded-[18%]"
                    style={{
                      boxShadow: 'inset 0 2px 4px rgba(0, 0, 0, 0.55)',
                    }}
                  />

                  {/* Mode Obstacles (Pillars, Seals, Stopwatch Crystals) */}
                  {obstacle !== 'none' && (
                    <div
                      className={`absolute inset-[1px] z-10 ${
                        isClearing ? 'animate-gb-clear' : ''
                      }`}
                    >
                      <ObstacleTile
                        obstacle={obstacle}
                        isHighlightClear={isHighlightClear}
                      />
                    </div>
                  )}

                  {/* Placed Colored Glass Block */}
                  {cell.color && (
                    <div
                      className={`absolute inset-[1px] z-10 ${
                        isClearing ? 'animate-gb-clear' : ''
                      }`}
                    >
                      <GlassBlock
                        color={cell.color}
                        justPlaced={cell.justPlaced}
                        isHighlightClear={isHighlightClear}
                      />
                    </div>
                  )}

                  {/* Collectible Ornate Glass Bottle */}
                  {cell.bottle && (
                    <div
                      className={`absolute inset-0 z-10 flex items-center justify-center ${
                        isClearing ? 'animate-gb-clear' : ''
                      }`}
                    >
                      <GlassBottleToken
                        color={cell.bottle}
                        isHighlightClear={isHighlightClear}
                      />
                    </div>
                  )}

                  {/* Valid / Invalid Ghost Preview */}
                  {ghostColor &&
                    !cell.color &&
                    !cell.bottle &&
                    obstacle === 'none' &&
                    ghostPlacement && (
                      <div className="pointer-events-none absolute inset-[1px] z-20">
                        {ghostPlacement.valid ? (
                          <GlassBlock
                            color={ghostColor}
                            isGhost
                            isHighlightClear={isHighlightClear}
                          />
                        ) : (
                          <div className="h-full w-full rounded-[22%] border-2 border-rose-400 bg-rose-500/45" />
                        )}
                      </div>
                    )}
                </button>
              );
            })
          )}
        </div>

        {/* Floating Golden Combo & Streak Announcement */}
        {banner && (
          <div
            key={banner.id}
            className="animate-gb-banner pointer-events-none absolute inset-x-0 top-[12%] z-30 flex flex-col items-center text-center"
          >
            <div
              className="font-display px-4 py-1 text-2xl font-black tracking-tight uppercase sm:text-3xl"
              style={{
                color: '#FFE566',
                WebkitTextStroke: '1.5px #451A03',
                textShadow:
                  '0 3px 0 #78350F, 0 6px 18px rgba(0,0,0,0.75), 0 0 22px rgba(251, 191, 36, 0.85)',
              }}
            >
              {banner.title}
            </div>
            {banner.subtitle && (
              <div
                className="font-display -mt-0.5 text-sm font-extrabold tracking-wide uppercase sm:text-base"
                style={{
                  color: '#FFFFFF',
                  textShadow: '0 2px 6px rgba(0,0,0,0.9)',
                }}
              >
                {banner.subtitle}
              </div>
            )}
            <div
              className="font-mono-num mt-0.5 text-base font-extrabold text-emerald-300"
              style={{ textShadow: '0 2px 6px rgba(0,0,0,0.9)' }}
            >
              +{banner.points}
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
