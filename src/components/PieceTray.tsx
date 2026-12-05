import React from 'react';
import { Check, Lock } from 'lucide-react';
import { GLASS_MATERIALS } from '../styles/tokens';
import { GlassBlock } from './GlassBlock';
import type { TrayPiece } from '../types/game';

interface PieceTrayProps {
  tray: TrayPiece[];
  trayHeight: number;
  selectedUid: string | null;
  draggingUid: string | null;
  placeableMap: Record<string, boolean>;
  onStartDrag: (piece: TrayPiece, e: React.PointerEvent<HTMLButtonElement>) => void;
  onSelectPiece: (piece: TrayPiece) => void;
}

export const PieceTray: React.FC<PieceTrayProps> = ({
  tray,
  trayHeight,
  selectedUid,
  draggingUid,
  placeableMap,
  onStartDrag,
  onSelectPiece,
}) => {
  const maxPieceWidth = Math.max(24, Math.floor((trayHeight - 16) * 0.78));
  const miniCellSize = Math.max(10, Math.min(19, Math.floor(maxPieceWidth / 5.1)));

  return (
    <section
      className="relative z-20 mx-auto w-full max-w-[540px] shrink-0 px-2 pb-2 pt-1 sm:px-3"
      aria-label="Available glass pieces"
    >
      {/* Artisan Crystal Dock */}
      <div
        style={{
          height: trayHeight,
          background: 'var(--gb-tray-bg)',
          borderColor: 'var(--gb-tray-border)',
          boxShadow: 'var(--gb-tray-shadow)',
        }}
        className="relative grid grid-cols-3 gap-2 rounded-2xl border-2 p-2"
      >
        {/* Top Dock Specular Accent Line */}
        <div
          className="pointer-events-none absolute top-0 left-6 right-6 h-[2px] rounded-full opacity-75"
          style={{
            background:
              'linear-gradient(90deg, transparent 0%, #FDE68A 50%, transparent 100%)',
          }}
        />

        {tray.map((piece, idx) => {
          const isUsed = piece.used;
          const isDragging = draggingUid === piece.uid;
          const isSelected = selectedUid === piece.uid;
          const isPlaceable = placeableMap[piece.uid] ?? true;
          const rows = piece.shape.matrix.length;
          const cols = piece.shape.matrix[0].length;
          const mat = GLASS_MATERIALS[piece.color];

          const cellPx =
            Math.max(rows, cols) >= 5
              ? Math.max(9, miniCellSize - 2)
              : Math.max(rows, cols) <= 2
                ? miniCellSize + 4
                : miniCellSize;

          return (
            <button
              key={piece.uid}
              type="button"
              disabled={isUsed}
              onPointerDown={(e) => {
                if (!isUsed) onStartDrag(piece, e);
              }}
              onClick={() => {
                if (!isUsed) onSelectPiece(piece);
              }}
              aria-label={`Piece ${idx + 1}: ${piece.color} ${piece.shape.name}${
                isUsed
                  ? ' (placed)'
                  : isSelected
                    ? ' (selected)'
                    : !isPlaceable
                      ? ' (blocked)'
                      : ''
              }`}
              style={{
                background: isUsed
                  ? 'var(--gb-tray-slot)'
                  : isSelected
                    ? `radial-gradient(circle at 50% 45%, ${mat.glow} 0%, var(--gb-tray-slot) 82%)`
                    : `radial-gradient(circle at 50% 40%, rgba(255,255,255,0.08) 0%, var(--gb-tray-slot) 85%)`,
                borderColor: isSelected
                  ? '#FDE047'
                  : isDragging
                    ? mat.topBevel
                    : 'var(--gb-tray-slot-border)',
                boxShadow: isSelected
                  ? '0 0 0 2px #F59E0B, 0 6px 14px rgba(245, 158, 11, 0.35), inset 0 2px 6px rgba(0,0,0,0.28)'
                  : 'inset 0 3px 8px rgba(0,0,0,0.34)',
              }}
              className={`relative flex h-full w-full items-center justify-center rounded-xl border-2 transition-all duration-150 focus-visible:outline-2 focus-visible:outline-amber-400 ${
                isUsed
                  ? 'cursor-default opacity-45'
                  : isDragging
                    ? 'scale-95 border-dashed opacity-35'
                    : !isPlaceable
                      ? 'cursor-not-allowed opacity-45 grayscale-[45%]'
                      : isSelected
                        ? '-translate-y-0.5 cursor-grab scale-[1.03]'
                        : 'cursor-grab hover:scale-[1.03] active:cursor-grabbing'
              }`}
            >
              {/* Top-Right Socket State Badge */}
              {!isUsed && isSelected && (
                <span className="pointer-events-none absolute top-1 right-1 rounded bg-amber-400 px-1 py-0.2 text-[8px] font-black tracking-wide text-slate-950 uppercase">
                  Ready
                </span>
              )}
              {!isUsed && !isPlaceable && (
                <span
                  className="pointer-events-none absolute top-1 right-1 flex h-4 w-4 items-center justify-center rounded-md bg-rose-600 text-white"
                  title="No valid placement on board"
                >
                  <Lock className="h-2.5 w-2.5" />
                </span>
              )}

              {isUsed ? (
                <div className="flex h-7 w-7 items-center justify-center rounded-full border border-emerald-400/35 bg-emerald-500/15 text-emerald-400">
                  <Check className="h-3.5 w-3.5" />
                </div>
              ) : (
                <div
                  className="pointer-events-none grid"
                  style={{
                    gridTemplateColumns: `repeat(${cols}, ${cellPx}px)`,
                    gridTemplateRows: `repeat(${rows}, ${cellPx}px)`,
                    gap: 2,
                    filter: `drop-shadow(0 3px 5px rgba(0,0,0,0.4))`,
                  }}
                >
                  {piece.shape.matrix.map((rowArr, r) =>
                    rowArr.map((val, c) => {
                      const cellColor = piece.cellColors?.[r]?.[c] ?? piece.color;
                      return (
                        <div key={`${r}-${c}`} className="h-full w-full">
                          {val === 1 && <GlassBlock color={cellColor} />}
                        </div>
                      );
                    })
                  )}
                </div>
              )}
            </button>
          );
        })}
      </div>
    </section>
  );
};
