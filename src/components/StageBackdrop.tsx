import React, { useState } from 'react';
import { STAGE_IMAGES } from '../styles/tokens';
import type { ThemeMode } from '../types/game';

interface StageBackdropProps {
  theme: ThemeMode;
  variant?: 'stage' | 'title';
}

export const StageBackdrop: React.FC<StageBackdropProps> = ({
  theme,
  variant = 'stage',
}) => {
  const [imgFailed, setImgFailed] = useState(false);

  const src =
    variant === 'title'
      ? STAGE_IMAGES.title
      : theme === 'dark'
        ? STAGE_IMAGES.dark
        : STAGE_IMAGES.light;

  return (
    <div
      className="pointer-events-none fixed inset-0 z-0 overflow-hidden"
      aria-hidden="true"
    >
      {/* Rich CSS Studio Fallback Gradient */}
      <div
        className="absolute inset-0 transition-colors duration-300"
        style={{
          background:
            theme === 'dark'
              ? 'radial-gradient(circle at 50% 28%, #1E2B6B 0%, #0E1433 52%, #070A17 100%)'
              : 'radial-gradient(circle at 50% 24%, #FFFDF7 0%, #FCE9C5 52%, #F3D19B 100%)',
        }}
      />

      {/* Generated High-Fidelity Key Art / Arena Stage */}
      {!imgFailed && (
        <img
          src={src}
          alt=""
          referrerPolicy="no-referrer"
          onError={() => setImgFailed(true)}
          className={`h-full w-full object-cover transition-opacity duration-300 ${
            variant === 'title'
              ? theme === 'dark'
                ? 'opacity-90'
                : 'opacity-80'
              : theme === 'dark'
                ? 'opacity-70'
                : 'opacity-85'
          }`}
        />
      )}

      {/* Controlled Stage Scrim for Strong Board Separation */}
      <div
        className="absolute inset-0"
        style={{
          background:
            variant === 'title'
              ? theme === 'dark'
                ? 'linear-gradient(180deg, rgba(8,11,24,0.72) 0%, rgba(8,11,24,0.28) 42%, rgba(8,11,24,0.88) 100%)'
                : 'linear-gradient(180deg, rgba(255,248,232,0.82) 0%, rgba(255,248,232,0.28) 45%, rgba(251,238,215,0.92) 100%)'
              : 'var(--gb-stage-scrim)',
        }}
      />

      {/* Directional Volumetric Lighting Sweeps */}
      <div
        className="animate-gb-beam absolute -top-[20%] left-[8%] h-[110%] w-[36%] origin-top"
        style={{
          background:
            theme === 'dark'
              ? 'linear-gradient(180deg, rgba(255, 196, 84, 0.16) 0%, rgba(255, 196, 84, 0.04) 55%, transparent 100%)'
              : 'linear-gradient(180deg, rgba(255, 255, 255, 0.42) 0%, rgba(255, 224, 150, 0.12) 55%, transparent 100%)',
        }}
      />
      <div
        className="animate-gb-beam absolute -top-[18%] right-[10%] h-[110%] w-[30%] origin-top"
        style={{
          animationDelay: '-4.5s',
          background:
            theme === 'dark'
              ? 'linear-gradient(180deg, rgba(59, 130, 246, 0.18) 0%, rgba(56, 189, 248, 0.05) 55%, transparent 100%)'
              : 'linear-gradient(180deg, rgba(147, 197, 253, 0.22) 0%, rgba(255, 255, 255, 0.05) 55%, transparent 100%)',
        }}
      />
    </div>
  );
};
