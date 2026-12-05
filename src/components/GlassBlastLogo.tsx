import React, { useId } from 'react';

interface GlassBlastLogoProps {
  size?: 'splash' | 'hero' | 'compact';
  className?: string;
}

/**
 * Bespoke Glass Blast Brand Insignia & Dimensional Wordmark:
 * Features a faceted stained-glass hexagonal GB crest surrounded by
 * the 6 jewel colors + a glossy layered wordmark with specular lighting.
 */
export const GlassBlastLogo: React.FC<GlassBlastLogoProps> = ({
  size = 'hero',
  className = '',
}) => {
  const uid = useId();
  const crestSize =
    size === 'splash'
      ? 'h-24 w-24 sm:h-28 sm:w-28'
      : size === 'hero'
        ? 'h-16 w-16 sm:h-20 sm:w-20'
        : 'h-11 w-11';

  const wordWidth =
    size === 'splash'
      ? 'max-w-[320px] sm:max-w-[360px]'
      : size === 'hero'
        ? 'max-w-[270px] sm:max-w-[310px]'
        : 'max-w-[180px]';

  return (
    <div className={`flex flex-col items-center select-none ${className}`}>
      {/* Stained-Glass Hexagonal GB Crest */}
      <div
        className={`relative flex items-center justify-center ${crestSize}`}
        style={{
          filter:
            'drop-shadow(0 10px 20px rgba(0, 0, 0, 0.55)) drop-shadow(0 0 22px rgba(251, 191, 36, 0.42))',
        }}
      >
        <svg
          viewBox="0 0 120 120"
          className="h-full w-full overflow-visible"
          role="img"
          aria-label="Glass Blast Emblem"
        >
          <defs>
            <linearGradient id={`rim-${uid}`} x1="0" y1="0" x2="1" y2="1">
              <stop offset="0%" stopColor="#FFF7C2" />
              <stop offset="45%" stopColor="#F59E0B" />
              <stop offset="100%" stopColor="#92400E" />
            </linearGradient>
            <linearGradient id={`core-${uid}`} x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stopColor="#1E2B6B" />
              <stop offset="100%" stopColor="#090D24" />
            </linearGradient>
            <linearGradient id={`shine-${uid}`} x1="0" y1="0" x2="1" y2="1">
              <stop offset="0%" stopColor="#FFFFFF" stopOpacity="0.72" />
              <stop offset="50%" stopColor="#FFFFFF" stopOpacity="0.08" />
              <stop offset="100%" stopColor="#FFFFFF" stopOpacity="0" />
            </linearGradient>
          </defs>

          {/* Outer Gold Beveled Octagon Frame */}
          <polygon
            points="60,4 99,20 116,60 99,100 60,116 21,100 4,60 21,20"
            fill={`url(#rim-${uid})`}
            stroke="#3B1A02"
            strokeWidth="3"
          />

          {/* Recessed Royal Sanctum Interior */}
          <polygon
            points="60,12 93,26 108,60 93,94 60,108 27,94 12,60 27,26"
            fill={`url(#core-${uid})`}
            stroke="#FFE58F"
            strokeWidth="1.5"
          />

          {/* 6 Stained-Glass Jewel Facets Ring */}
          {/* Top-Left Ruby */}
          <polygon points="60,15 30,28 45,45 60,36" fill="#FF1F4B" opacity="0.92" stroke="#FFE4EA" strokeWidth="0.9" />
          {/* Top-Right Sapphire */}
          <polygon points="60,15 90,28 75,45 60,36" fill="#2979FF" opacity="0.92" stroke="#DBEAFE" strokeWidth="0.9" />
          {/* Mid-Right Turquoise */}
          <polygon points="90,28 104,60 85,60 75,45" fill="#00E5FF" opacity="0.9" stroke="#CFFAFE" strokeWidth="0.9" />
          {/* Bottom-Right Emerald */}
          <polygon points="104,60 90,92 60,105 60,84 85,60" fill="#00C853" opacity="0.9" stroke="#D1FAE5" strokeWidth="0.9" />
          {/* Bottom-Left Amethyst */}
          <polygon points="60,105 30,92 16,60 35,60 60,84" fill="#D500F9" opacity="0.9" stroke="#F3E8FF" strokeWidth="0.9" />
          {/* Mid-Left Gold */}
          <polygon points="16,60 30,28 45,45 35,60" fill="#FFAE00" opacity="0.94" stroke="#FEF3C7" strokeWidth="0.9" />

          {/* Inner Dark Gem Medallion */}
          <polygon
            points="60,28 84,42 84,78 60,92 36,78 36,42"
            fill="#0F173D"
            stroke="#FDE68A"
            strokeWidth="2.2"
          />

          {/* Stylized Monogram GB */}
          <text
            x="60"
            y="71"
            textAnchor="middle"
            fontFamily="Bricolage Grotesque, system-ui, sans-serif"
            fontWeight="800"
            fontSize="34"
            letterSpacing="-1.5"
            fill="#FFF7D6"
            stroke="#B45309"
            strokeWidth="2.5"
            paintOrder="stroke"
          >
            GB
          </text>

          {/* Top Glossy Specular Glass Sweep */}
          <polygon
            points="60,12 93,26 104,52 16,64 12,60 27,26"
            fill={`url(#shine-${uid})`}
          />

          {/* Top Crown Sparkle Star */}
          <path
            d="M60 4 L62.8 11.2 L70 14 L62.8 16.8 L60 24 L57.2 16.8 L50 14 L57.2 11.2 Z"
            fill="#FFFDF0"
          />
        </svg>
      </div>

      {/* Dimensional GLASS BLAST Wordmark */}
      <svg
        viewBox="0 0 440 82"
        className={`-mt-1.5 h-auto w-full ${wordWidth} drop-shadow-[0_6px_14px_rgba(0,0,0,0.68)]`}
        role="img"
        aria-label="Glass Blast"
      >
        <defs>
          <linearGradient id={`word-top-${uid}`} x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stopColor="#FFFFFF" />
            <stop offset="48%" stopColor="#FFE57F" />
            <stop offset="100%" stopColor="#F59E0B" />
          </linearGradient>
          <linearGradient id={`word-bar-${uid}`} x1="0" y1="0" x2="1" y2="0">
            <stop offset="0%" stopColor="#FF1F4B" />
            <stop offset="25%" stopColor="#FFAE00" />
            <stop offset="50%" stopColor="#00E676" />
            <stop offset="75%" stopColor="#00E5FF" />
            <stop offset="100%" stopColor="#D500F9" />
          </linearGradient>
        </defs>

        {/* Extruded 3D Shadow Layer */}
        <text
          x="220"
          y="55"
          textAnchor="middle"
          fontFamily="Bricolage Grotesque, system-ui, sans-serif"
          fontWeight="800"
          fontSize="56"
          letterSpacing="-1.5"
          fill="#0F172A"
          stroke="#090D24"
          strokeWidth="10"
          paintOrder="stroke"
          transform="translate(0, 4)"
        >
          GLASS BLAST
        </text>

        {/* Main Glossy Faceted Typography */}
        <text
          x="220"
          y="55"
          textAnchor="middle"
          fontFamily="Bricolage Grotesque, system-ui, sans-serif"
          fontWeight="800"
          fontSize="56"
          letterSpacing="-1.5"
          fill={`url(#word-top-${uid})`}
          stroke="#1E293B"
          strokeWidth="6"
          paintOrder="stroke"
        >
          GLASS BLAST
        </text>

        {/* Spectrum Prism Accent Bar */}
        <rect
          x="74"
          y="67"
          width="292"
          height="6"
          rx="3"
          fill={`url(#word-bar-${uid})`}
          stroke="#0F172A"
          strokeWidth="1.5"
        />
      </svg>
    </div>
  );
};
