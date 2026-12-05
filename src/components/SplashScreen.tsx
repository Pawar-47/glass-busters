import React, { useEffect, useRef, useState } from 'react';
import { GlassBlastLogo } from './GlassBlastLogo';
import { GlassBlock, GlassBottleToken } from './GlassBlock';
import type { ThemeMode } from '../types/game';

interface SplashScreenProps {
  theme: ThemeMode;
  onComplete: () => void;
}

export const SplashScreen: React.FC<SplashScreenProps> = ({
  theme,
  onComplete,
}) => {
  const [exiting, setExiting] = useState(false);
  const completedRef = useRef(false);

  const finishSplash = () => {
    if (completedRef.current) return;
    completedRef.current = true;
    setExiting(true);
    window.setTimeout(() => {
      onComplete();
    }, 280);
  };

  useEffect(() => {
    const timer = window.setTimeout(() => {
      finishSplash();
    }, 1550);

    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Enter' || e.key === ' ' || e.key === 'Escape') {
        finishSplash();
      }
    };
    window.addEventListener('keydown', onKey);

    return () => {
      window.clearTimeout(timer);
      window.removeEventListener('keydown', onKey);
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  return (
    <div
      onClick={finishSplash}
      role="region"
      aria-label="Glass Blast launch screen"
      className={`relative z-30 flex h-[100dvh] w-full cursor-pointer flex-col items-center justify-between px-6 py-10 transition-opacity duration-300 ${
        exiting ? 'opacity-0' : 'opacity-100'
      }`}
      style={{
        paddingTop: 'max(2.5rem, env(safe-area-inset-top))',
        paddingBottom: 'max(2.5rem, env(safe-area-inset-bottom))',
      }}
    >
      {/* Top Studio Badge */}
      <div className="h-6" />

      {/* Center Brand Reveal */}
      <div className="animate-gb-pop flex flex-col items-center">
        {/* Decorative Crystal Orbitals */}
        <div className="mb-4 flex items-center gap-4">
          <div className="h-9 w-9 -rotate-12">
            <GlassBlock color="ruby" />
          </div>
          <div className="h-10 w-10 rotate-6">
            <GlassBottleToken color="turquoise" />
          </div>
          <div className="h-9 w-9 rotate-12">
            <GlassBlock color="emerald" />
          </div>
        </div>

        <GlassBlastLogo size="splash" />

        <p
          className="mt-3 text-center text-sm font-bold tracking-wide"
          style={{
            color: theme === 'dark' ? '#E2E8F0' : '#1E293B',
            textShadow:
              theme === 'dark'
                ? '0 2px 10px rgba(0,0,0,0.85)'
                : '0 1px 4px rgba(255,255,255,0.9)',
          }}
        >
          Luminous Stained-Glass Puzzle Arcade
        </p>
      </div>

      {/* Elegant Bottom Loading Prism Bar */}
      <div className="flex w-full max-w-[220px] flex-col items-center gap-2">
        <div
          style={{
            backgroundColor: 'var(--gb-panel-alt)',
            borderColor: 'var(--gb-panel-border)',
          }}
          className="h-2.5 w-full overflow-hidden rounded-full border"
        >
          <div
            className="h-full rounded-full"
            style={{
              width: '100%',
              background:
                'linear-gradient(90deg, #FF1F4B, #FFAE00, #00E676, #00E5FF, #D500F9)',
              transformOrigin: 'left center',
              animation: 'gb-splash-fill 1.45s cubic-bezier(0.22, 1, 0.36, 1) forwards',
            }}
          />
        </div>
        <span
          style={{ color: 'var(--gb-text-muted)' }}
          className="text-[11px] font-bold tracking-wider uppercase"
        >
          Tap anywhere to enter
        </span>
      </div>
    </div>
  );
};
