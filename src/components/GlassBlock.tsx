import React from 'react';
import { GLASS_MATERIALS } from '../styles/tokens';
import type { CellObstacle, GlassColor } from '../types/game';

interface GlassBlockProps {
  color: GlassColor;
  size?: number | string;
  isGhost?: boolean;
  isHighlightClear?: boolean;
  justPlaced?: boolean;
  className?: string;
}

export const GlassBlock: React.FC<GlassBlockProps> = ({
  color,
  size = '100%',
  isGhost = false,
  isHighlightClear = false,
  justPlaced = false,
  className = '',
}) => {
  const mat = GLASS_MATERIALS[color];

  return (
    <div
      style={{
        width: size,
        height: size,
        background: mat.coreGradient,
        borderColor: isHighlightClear ? '#FFFDF0' : mat.outerBorder,
        boxShadow: isGhost
          ? `0 0 12px ${mat.glow}`
          : isHighlightClear
            ? `0 0 16px ${mat.glow}, 0 0 8px rgba(255,255,255,0.85), inset 0 0 10px rgba(255,255,255,0.65)`
            : `0 2px 5px rgba(0, 0, 0, 0.45), 0 0 10px ${mat.glow}`,
        opacity: isGhost ? 0.56 : 1,
      }}
      className={`relative overflow-hidden rounded-[22%] border-[1.5px] transition-transform duration-150 ${
        justPlaced ? 'animate-gb-pop' : ''
      } ${className}`}
    >
      {/* Outer Crystal Bevel Facets */}
      <div
        className="pointer-events-none absolute inset-0 rounded-[20%]"
        style={{
          borderTop: `2.5px solid ${mat.topBevel}`,
          borderLeft: `2px solid ${mat.leftBevel}`,
          borderRight: `2px solid ${mat.rightBevel}`,
          borderBottom: `3px solid ${mat.bottomBevel}`,
        }}
      />

      {/* Inner Chamfered Facet Window */}
      <div
        className="pointer-events-none absolute inset-[14%] rounded-[18%]"
        style={{
          background: mat.innerCore,
          boxShadow: `inset 0 1px 2px rgba(255,255,255,0.65), inset 0 -2px 4px rgba(0,0,0,0.45)`,
        }}
      />

      {/* Diagonal Glossy Specular Reflection Slash */}
      <div
        className="pointer-events-none absolute -top-[28%] -left-[18%] h-[78%] w-[135%] rotate-[-28deg]"
        style={{
          background:
            'linear-gradient(180deg, rgba(255,255,255,0.64) 0%, rgba(255,255,255,0.18) 58%, rgba(255,255,255,0) 100%)',
        }}
      />

      {/* Crisp Top-Left Specular Glint */}
      <div
        className="pointer-events-none absolute top-[12%] left-[14%] h-[16%] w-[30%] rounded-full"
        style={{
          background: 'linear-gradient(90deg, rgba(255,255,255,0.95), rgba(255,255,255,0.25))',
        }}
      />

      {/* Bottom Rim Caustic Bounce Light */}
      <div
        className="pointer-events-none absolute bottom-[10%] right-[14%] h-[10%] w-[44%] rounded-full"
        style={{
          background: mat.topBevel,
          opacity: 0.6,
        }}
      />

      {/* Line / Cluster Clear Ready Surge Overlay */}
      {isHighlightClear && (
        <div
          className="pointer-events-none absolute inset-0 rounded-[20%]"
          style={{
            background:
              'radial-gradient(circle, rgba(255,255,255,0.48) 0%, rgba(255,240,160,0.18) 70%, transparent 100%)',
          }}
        />
      )}
    </div>
  );
};

interface GlassBottleTokenProps {
  color: GlassColor;
  compact?: boolean;
  isHighlightClear?: boolean;
}

export const GlassBottleToken: React.FC<GlassBottleTokenProps> = ({
  color,
  compact = false,
  isHighlightClear = false,
}) => {
  const uid = React.useId();
  const mat = GLASS_MATERIALS[color];
  const bodyGradId = `bottle-body-${color}-${uid}`;
  const glassGradId = `bottle-glass-${color}-${uid}`;

  return (
    <div
      className={`relative flex h-full w-full items-center justify-center ${
        compact ? '' : 'animate-gb-bottle'
      }`}
      style={{
        filter: isHighlightClear
          ? `drop-shadow(0 0 10px #FFFFFF) drop-shadow(0 0 14px ${mat.glow})`
          : `drop-shadow(0 3px 6px rgba(0,0,0,0.5)) drop-shadow(0 0 8px ${mat.glow})`,
      }}
    >
      <svg
        viewBox="0 0 48 48"
        className="h-[88%] w-[88%] overflow-visible"
        aria-label={`${mat.label} glass bottle`}
      >
        <defs>
          <linearGradient id={bodyGradId} x1="0" y1="0" x2="1" y2="1">
            <stop offset="0%" stopColor={mat.topBevel} stopOpacity="0.95" />
            <stop offset="45%" stopColor={mat.bottleLiquid} stopOpacity="0.98" />
            <stop offset="100%" stopColor={mat.outerBorder} stopOpacity="1" />
          </linearGradient>
          <linearGradient id={glassGradId} x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stopColor="#FFFFFF" stopOpacity="0.88" />
            <stop offset="35%" stopColor="#FFFFFF" stopOpacity="0.12" />
            <stop offset="100%" stopColor="#FFFFFF" stopOpacity="0.35" />
          </linearGradient>
        </defs>

        <path
          d="M19 4 L29 4 L27.5 9.5 L20.5 9.5 Z"
          fill={mat.bottleCap}
          stroke={mat.outerBorder}
          strokeWidth="1.5"
          strokeLinejoin="round"
        />
        <rect
          x="17"
          y="9"
          width="14"
          height="4"
          rx="2"
          fill={mat.topBevel}
          stroke={mat.outerBorder}
          strokeWidth="1.4"
        />
        <path
          d="M19.5 13 L28.5 13 L29.5 18 L18.5 18 Z"
          fill={`url(#${bodyGradId})`}
          stroke={mat.outerBorder}
          strokeWidth="1.6"
        />
        <path
          d="M18.5 18 C13 20 10 25.5 10 32 C10 38.5 14 43 24 43 C34 43 38 38.5 38 32 C38 25.5 35 20 29.5 18 Z"
          fill={`url(#${bodyGradId})`}
          stroke={mat.outerBorder}
          strokeWidth="2"
          strokeLinejoin="round"
        />
        <ellipse
          cx="24"
          cy="24.5"
          rx="10"
          ry="2.6"
          fill={mat.topBevel}
          opacity="0.72"
        />
        <path
          d="M19.5 19.5 C15 21.5 12.5 26 12.5 31.8 C12.5 36.8 15.8 40.5 24 40.5 C32.2 40.5 35.5 36.8 35.5 31.8"
          fill="none"
          stroke={`url(#${glassGradId})`}
          strokeWidth="2"
          strokeLinecap="round"
        />
        <path
          d="M15.5 23.5 C14 27 14 32 15.8 35.8"
          fill="none"
          stroke="#FFFFFF"
          strokeWidth="2.4"
          strokeLinecap="round"
          opacity="0.92"
        />
        <path
          d="M24 27.5 L25.6 31.4 L29.5 33 L25.6 34.6 L24 38.5 L22.4 34.6 L18.5 33 L22.4 31.4 Z"
          fill="#FFFFFF"
          opacity="0.78"
        />
      </svg>
    </div>
  );
};

interface ObstacleTileProps {
  obstacle: Exclude<CellObstacle, 'none'>;
  isHighlightClear?: boolean;
}

export const ObstacleTile: React.FC<ObstacleTileProps> = ({
  obstacle,
  isHighlightClear = false,
}) => {
  if (obstacle === 'pillar') {
    return (
      <div
        className="relative h-full w-full overflow-hidden rounded-[22%] border-2"
        style={{
          background: 'linear-gradient(145deg, #334155 0%, #1E293B 55%, #0F172A 100%)',
          borderColor: '#64748B',
          boxShadow: 'inset 0 2px 3px rgba(255,255,255,0.28), 0 3px 6px rgba(0,0,0,0.6)',
        }}
        aria-label="Obsidian chamber pillar"
      >
        <div
          className="absolute inset-[18%] rounded-[14%] border border-amber-400/55"
          style={{
            background: 'linear-gradient(135deg, #1E293B 0%, #090E1C 100%)',
          }}
        />
        <div className="absolute inset-0 flex items-center justify-center">
          <div className="h-2.5 w-2.5 rotate-45 rounded-[2px] bg-amber-400/80 shadow-[0_0_6px_rgba(251,191,36,0.75)]" />
        </div>
      </div>
    );
  }

  if (obstacle === 'stopwatch') {
    return (
      <div
        className="animate-gb-bottle relative flex h-full w-full items-center justify-center rounded-[22%] border-2"
        style={{
          background: 'linear-gradient(145deg, #38BDF8 0%, #0284C7 55%, #075985 100%)',
          borderColor: isHighlightClear ? '#FFFFFF' : '#BAE6FD',
          boxShadow: isHighlightClear
            ? '0 0 18px #38BDF8, 0 0 10px #FFFFFF'
            : '0 0 12px rgba(56, 189, 248, 0.72), inset 0 2px 3px rgba(255,255,255,0.65)',
        }}
        aria-label="Bonus time crystal (+8 seconds)"
      >
        <svg viewBox="0 0 36 36" className="h-[78%] w-[78%]">
          <circle cx="18" cy="19" r="10.5" fill="#0F172A" stroke="#FDE047" strokeWidth="2.2" />
          <rect x="15" y="4.5" width="6" height="3.2" rx="1.2" fill="#FDE047" />
          <path d="M18 19 L18 13 M18 19 L22.5 21.5" stroke="#38BDF8" strokeWidth="2.4" strokeLinecap="round" />
          <text
            x="18"
            y="34"
            textAnchor="middle"
            fontSize="7"
            fontWeight="900"
            fill="#FFFDF0"
          >
            +8s
          </text>
        </svg>
      </div>
    );
  }

  // seal2 (intact armored quartz) or seal1 (cracked 1-hit quartz)
  const cracked = obstacle === 'seal1';
  return (
    <div
      className="relative h-full w-full overflow-hidden rounded-[22%] border-2"
      style={{
        background: cracked
          ? 'linear-gradient(145deg, #6EE7B7 0%, #059669 55%, #064E3B 100%)'
          : 'linear-gradient(145deg, #E2E8F0 0%, #64748B 55%, #334155 100%)',
        borderColor: isHighlightClear ? '#FEF08A' : cracked ? '#A7F3D0' : '#F8FAFC',
        boxShadow: isHighlightClear
          ? '0 0 16px rgba(253, 224, 71, 0.85)'
          : 'inset 0 2px 4px rgba(255,255,255,0.7), 0 3px 6px rgba(0,0,0,0.45)',
      }}
      aria-label={cracked ? 'Cracked crystal seal (1 hit left)' : 'Armored crystal seal (2 hits)'}
    >
      <svg viewBox="0 0 40 40" className="h-full w-full">
        {/* Shield Bevel */}
        <path
          d="M20 7 L31 12 L29 24 C28 29 24 33 20 35 C16 33 12 29 11 24 L9 12 Z"
          fill={cracked ? 'rgba(6, 78, 59, 0.55)' : 'rgba(15, 23, 42, 0.52)'}
          stroke={cracked ? '#FEF08A' : '#E2E8F0'}
          strokeWidth="2"
        />
        {cracked ? (
          /* Glowing Fracture Cracks */
          <path
            d="M12 10 L20 19 L16 26 L26 32 M27 11 L20 19"
            fill="none"
            stroke="#FEF08A"
            strokeWidth="2.4"
            strokeLinecap="round"
            strokeLinejoin="round"
          />
        ) : (
          /* Double-ring armored lock icon */
          <circle cx="20" cy="20" r="4.5" fill="#38BDF8" stroke="#FFFFFF" strokeWidth="1.6" />
        )}
      </svg>
    </div>
  );
};
