import React from 'react';
import { X } from 'lucide-react';
import { soundEngine } from '../../audio/soundEngine';

/* ============================================================================
   GLASS BLAST — UNIFIED GLOBAL UI DESIGN SYSTEM
   Every screen (Title, HUD, Pause, Settings, Results) uses these exact solid
   saturated game primitives. Zero frosted-glass washout.
   ============================================================================ */

interface GamePanelProps {
  children: React.ReactNode;
  className?: string;
  elevated?: boolean;
}

export const GamePanel: React.FC<GamePanelProps> = ({
  children,
  className = '',
  elevated = false,
}) => {
  return (
    <div
      style={{
        backgroundColor: elevated ? 'var(--gb-panel-elevated)' : 'var(--gb-panel)',
        borderColor: 'var(--gb-panel-border)',
        boxShadow: `inset 0 2px 0 var(--gb-panel-highlight), var(--gb-panel-shadow)`,
        color: 'var(--gb-text)',
      }}
      className={`rounded-3xl border-2 ${className}`}
    >
      {children}
    </div>
  );
};

export type GameButtonVariant = 'primary' | 'secondary' | 'emerald' | 'danger' | 'neutral';
export type GameButtonSize = 'sm' | 'md' | 'lg';

interface GameButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: GameButtonVariant;
  size?: GameButtonSize;
  fullWidth?: boolean;
}

const BUTTON_STYLES: Record<
  GameButtonVariant,
  { bg: string; border: string; shadow: string; text: string; lip: string }
> = {
  primary: {
    bg: 'linear-gradient(180deg, #FFD43B 0%, #F59E0B 52%, #D97706 100%)',
    border: '#FFF0A8',
    lip: '#92400E',
    shadow: '0 4px 0 #92400E, 0 8px 18px rgba(217, 119, 6, 0.35)',
    text: '#1E1403',
  },
  secondary: {
    bg: 'linear-gradient(180deg, #4C8DFF 0%, #2563EB 55%, #1D4ED8 100%)',
    border: '#9CC2FF',
    lip: '#1E3A8A',
    shadow: '0 4px 0 #1E3A8A, 0 8px 18px rgba(37, 99, 235, 0.35)',
    text: '#FFFFFF',
  },
  emerald: {
    bg: 'linear-gradient(180deg, #34E88A 0%, #10B981 55%, #059669 100%)',
    border: '#A7F3D0',
    lip: '#065F46',
    shadow: '0 4px 0 #065F46, 0 8px 18px rgba(16, 185, 129, 0.35)',
    text: '#03281C',
  },
  danger: {
    bg: 'linear-gradient(180deg, #FF5C7C 0%, #E11D48 55%, #BE123C 100%)',
    border: '#FECDD3',
    lip: '#881337',
    shadow: '0 4px 0 #881337, 0 8px 18px rgba(225, 29, 72, 0.35)',
    text: '#FFFFFF',
  },
  neutral: {
    bg: 'linear-gradient(180deg, #33427A 0%, #232E5C 55%, #192145 100%)',
    border: '#667CD1',
    lip: '#0D1229',
    shadow: '0 4px 0 #0D1229, 0 6px 14px rgba(0, 0, 0, 0.32)',
    text: '#FFFFFF',
  },
};

const SIZE_CLASSES: Record<GameButtonSize, string> = {
  sm: 'h-10 px-3.5 text-sm rounded-xl gap-1.5',
  md: 'h-12 px-5 text-base rounded-2xl gap-2',
  lg: 'h-14 px-7 text-lg rounded-2xl gap-2.5',
};

export const GameButton: React.FC<GameButtonProps> = ({
  variant = 'primary',
  size = 'md',
  fullWidth = false,
  className = '',
  children,
  onClick,
  disabled,
  ...rest
}) => {
  const s = BUTTON_STYLES[variant];
  return (
    <button
      type="button"
      disabled={disabled}
      onClick={(e) => {
        if (!disabled) {
          soundEngine.playClick();
          onClick?.(e);
        }
      }}
      style={{
        background: s.bg,
        borderColor: s.border,
        color: s.text,
        boxShadow: disabled ? 'none' : s.shadow,
      }}
      className={`font-display relative inline-flex cursor-pointer items-center justify-center whitespace-nowrap shrink-0 border-t-2 border-x font-extrabold tracking-tight transition-transform duration-100 hover:brightness-105 active:translate-y-[3px] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-amber-400 disabled:cursor-not-allowed disabled:opacity-45 ${SIZE_CLASSES[size]} ${
        fullWidth ? 'w-full' : ''
      } ${className}`}
      {...rest}
    >
      {children}
    </button>
  );
};

interface GameIconButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  label: string;
  variant?: GameButtonVariant;
  compact?: boolean;
}

export const GameIconButton: React.FC<GameIconButtonProps> = ({
  label,
  variant = 'neutral',
  compact = false,
  className = '',
  children,
  onClick,
  ...rest
}) => {
  const s = BUTTON_STYLES[variant];
  return (
    <button
      type="button"
      aria-label={label}
      title={label}
      onClick={(e) => {
        soundEngine.playClick();
        onClick?.(e);
      }}
      style={{
        background: s.bg,
        borderColor: s.border,
        color: s.text,
        boxShadow: `0 3px 0 ${s.lip}, 0 6px 12px rgba(0, 0, 0, 0.28)`,
      }}
      className={`inline-flex shrink-0 cursor-pointer items-center justify-center border-t-2 border-x transition-transform duration-100 hover:brightness-110 active:translate-y-[2px] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-amber-400 ${
        compact ? 'h-9 w-9 rounded-xl' : 'h-11 w-11 rounded-xl'
      } ${className}`}
      {...rest}
    >
      {children}
    </button>
  );
};

interface GameStatTileProps {
  label: string;
  value: string | number;
  accent?: 'gold' | 'sapphire' | 'emerald';
  className?: string;
}

export const GameStatTile: React.FC<GameStatTileProps> = ({
  label,
  value,
  accent = 'sapphire',
  className = '',
}) => {
  const accentColor =
    accent === 'gold'
      ? '#FBBF24'
      : accent === 'emerald'
        ? '#34D399'
        : '#60A5FA';

  return (
    <div
      style={{
        backgroundColor: 'var(--gb-panel-alt)',
        borderColor: 'var(--gb-panel-border)',
      }}
      className={`flex flex-col items-center justify-center rounded-2xl border-2 px-3 py-2.5 text-center ${className}`}
    >
      <span
        style={{ color: 'var(--gb-text-muted)' }}
        className="text-[11px] font-bold tracking-wide uppercase"
      >
        {label}
      </span>
      <span
        style={{ color: accent === 'gold' ? accentColor : 'var(--gb-text)' }}
        className="font-display font-mono-num mt-0.5 text-2xl leading-none font-extrabold"
      >
        {value}
      </span>
    </div>
  );
};

interface GameToggleProps {
  label: string;
  description?: string;
  checked: boolean;
  onChange: (next: boolean) => void;
  icon?: React.ReactNode;
}

export const GameToggle: React.FC<GameToggleProps> = ({
  label,
  description,
  checked,
  onChange,
  icon,
}) => {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      onClick={() => {
        soundEngine.playClick();
        onChange(!checked);
      }}
      style={{
        backgroundColor: 'var(--gb-panel-alt)',
        borderColor: 'var(--gb-panel-border)',
      }}
      className="flex w-full cursor-pointer items-center justify-between gap-3 rounded-2xl border-2 px-4 py-3 text-left transition-transform duration-100 active:scale-[0.99]"
    >
      <div className="flex items-center gap-3 min-w-0">
        {icon && (
          <div
            style={{
              backgroundColor: 'var(--gb-panel)',
              borderColor: 'var(--gb-panel-border)',
              color: 'var(--gb-text-accent)',
            }}
            className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl border-2"
          >
            {icon}
          </div>
        )}
        <div className="min-w-0">
          <div className="text-sm font-bold leading-tight">{label}</div>
          {description && (
            <div
              style={{ color: 'var(--gb-text-muted)' }}
              className="mt-0.5 text-xs leading-snug"
            >
              {description}
            </div>
          )}
        </div>
      </div>

      <div
        style={{
          background: checked
            ? 'linear-gradient(180deg, #34E88A 0%, #059669 100%)'
            : '#475569',
          borderColor: checked ? '#A7F3D0' : '#334155',
        }}
        className="relative h-7 w-13 shrink-0 rounded-full border-2 transition-colors duration-150"
      >
        <span
          className={`block h-5 w-5 rounded-full bg-white shadow-md transition-transform duration-150 ${
            checked ? 'translate-x-6' : 'translate-x-0.5'
          } mt-[2px]`}
        />
      </div>
    </button>
  );
};

interface GameModalProps {
  open: boolean;
  title: string;
  subtitle?: string;
  onClose?: () => void;
  children: React.ReactNode;
  accentHeader?: 'gold' | 'sapphire' | 'ruby' | 'emerald';
}

export const GameModal: React.FC<GameModalProps> = ({
  open,
  title,
  subtitle,
  onClose,
  children,
  accentHeader = 'sapphire',
}) => {
  if (!open) return null;

  const headerGrad =
    accentHeader === 'gold'
      ? 'linear-gradient(180deg, #FBBF24 0%, #D97706 100%)'
      : accentHeader === 'ruby'
        ? 'linear-gradient(180deg, #FB7185 0%, #E11D48 100%)'
        : accentHeader === 'emerald'
          ? 'linear-gradient(180deg, #34D399 0%, #059669 100%)'
          : 'linear-gradient(180deg, #3B82F6 0%, #1D4ED8 100%)';

  const headerText =
    accentHeader === 'gold' || accentHeader === 'emerald'
      ? '#1E1403'
      : '#FFFFFF';

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4"
      style={{ backgroundColor: 'rgba(5, 8, 22, 0.78)' }}
      role="dialog"
      aria-modal="true"
    >
      <GamePanel
        elevated
        className="animate-gb-pop relative w-full max-w-sm overflow-hidden"
      >
        {/* Bold Solid Game Header Banner */}
        <div
          style={{
            background: headerGrad,
            color: headerText,
            borderBottomColor: 'var(--gb-panel-border)',
          }}
          className="relative flex items-center justify-between border-b-2 px-5 py-3.5"
        >
          <div>
            <h2 className="font-display text-xl font-extrabold tracking-tight leading-tight">
              {title}
            </h2>
            {subtitle && (
              <p className="text-xs font-bold opacity-85">{subtitle}</p>
            )}
          </div>
          {onClose && (
            <button
              type="button"
              onClick={() => {
                soundEngine.playClick();
                onClose();
              }}
              aria-label="Close dialog"
              className="flex h-9 w-9 cursor-pointer items-center justify-center rounded-xl bg-black/20 text-current transition-colors hover:bg-black/30"
            >
              <X className="h-5 w-5" />
            </button>
          )}
        </div>

        <div className="p-5">{children}</div>
      </GamePanel>
    </div>
  );
};
