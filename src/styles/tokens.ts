import type { GlassColor } from '../types/game';

export interface GlassMaterialSpec {
  id: GlassColor;
  label: string;
  outerBorder: string;
  coreGradient: string;
  topBevel: string;
  leftBevel: string;
  rightBevel: string;
  bottomBevel: string;
  innerCore: string;
  specular: string;
  glow: string;
  shardHex: string;
  shardHighlight: string;
  bottleLiquid: string;
  bottleCap: string;
}

export const GLASS_MATERIALS: Record<GlassColor, GlassMaterialSpec> = {
  ruby: {
    id: 'ruby',
    label: 'Ruby',
    outerBorder: '#5C0014',
    coreGradient: 'linear-gradient(145deg, #FF476F 0%, #E60039 48%, #990024 100%)',
    topBevel: '#FFB3C6',
    leftBevel: '#FF6B8B',
    rightBevel: '#8A0020',
    bottomBevel: '#5E0015',
    innerCore: 'radial-gradient(circle at 32% 30%, rgba(255, 225, 232, 0.72) 0%, rgba(255, 45, 92, 0.18) 55%, rgba(92, 0, 20, 0.45) 100%)',
    specular: '#FFFFFF',
    glow: 'rgba(255, 31, 75, 0.58)',
    shardHex: '#FF1F4B',
    shardHighlight: '#FFC2D1',
    bottleLiquid: '#FF2A58',
    bottleCap: '#FFD166',
  },
  sapphire: {
    id: 'sapphire',
    label: 'Sapphire',
    outerBorder: '#001B6B',
    coreGradient: 'linear-gradient(145deg, #4D94FF 0%, #0055FF 48%, #002999 100%)',
    topBevel: '#B3D1FF',
    leftBevel: '#66A3FF',
    rightBevel: '#002E99',
    bottomBevel: '#001A66',
    innerCore: 'radial-gradient(circle at 32% 30%, rgba(214, 235, 255, 0.74) 0%, rgba(26, 117, 255, 0.18) 55%, rgba(0, 27, 107, 0.48) 100%)',
    specular: '#FFFFFF',
    glow: 'rgba(41, 121, 255, 0.6)',
    shardHex: '#2979FF',
    shardHighlight: '#B8D7FF',
    bottleLiquid: '#1E6BFF',
    bottleCap: '#E2E8F0',
  },
  emerald: {
    id: 'emerald',
    label: 'Emerald',
    outerBorder: '#00421B',
    coreGradient: 'linear-gradient(145deg, #33FF99 0%, #00C853 48%, #00752F 100%)',
    topBevel: '#B8FFDB',
    leftBevel: '#4DFFAA',
    rightBevel: '#00702D',
    bottomBevel: '#00471B',
    innerCore: 'radial-gradient(circle at 32% 30%, rgba(224, 255, 238, 0.72) 0%, rgba(0, 230, 118, 0.16) 55%, rgba(0, 66, 27, 0.45) 100%)',
    specular: '#FFFFFF',
    glow: 'rgba(0, 230, 118, 0.56)',
    shardHex: '#00E676',
    shardHighlight: '#C2FFE0',
    bottleLiquid: '#00D664',
    bottleCap: '#FDE047',
  },
  gold: {
    id: 'gold',
    label: 'Golden Glass',
    outerBorder: '#733400',
    coreGradient: 'linear-gradient(145deg, #FFE866 0%, #FFAE00 48%, #CC6600 100%)',
    topBevel: '#FFF7BA',
    leftBevel: '#FFD447',
    rightBevel: '#B85900',
    bottomBevel: '#7A3800',
    innerCore: 'radial-gradient(circle at 32% 30%, rgba(255, 252, 224, 0.8) 0%, rgba(255, 196, 0, 0.2) 55%, rgba(115, 52, 0, 0.42) 100%)',
    specular: '#FFFFFF',
    glow: 'rgba(255, 193, 7, 0.62)',
    shardHex: '#FFCA28',
    shardHighlight: '#FFF6B8',
    bottleLiquid: '#FFB703',
    bottleCap: '#FFF1A8',
  },
  amethyst: {
    id: 'amethyst',
    label: 'Amethyst',
    outerBorder: '#3B0066',
    coreGradient: 'linear-gradient(145deg, #EA66FF 0%, #B000E6 48%, #630099 100%)',
    topBevel: '#F6C2FF',
    leftBevel: '#DF52FF',
    rightBevel: '#5E008F',
    bottomBevel: '#3A005E',
    innerCore: 'radial-gradient(circle at 32% 30%, rgba(251, 224, 255, 0.74) 0%, rgba(213, 0, 249, 0.2) 55%, rgba(59, 0, 102, 0.46) 100%)',
    specular: '#FFFFFF',
    glow: 'rgba(213, 0, 249, 0.56)',
    shardHex: '#D500F9',
    shardHighlight: '#F7C7FF',
    bottleLiquid: '#C400FF',
    bottleCap: '#FDE68A',
  },
  turquoise: {
    id: 'turquoise',
    label: 'Turquoise',
    outerBorder: '#00424F',
    coreGradient: 'linear-gradient(145deg, #52F4FF 0%, #00C4D4 48%, #006E80 100%)',
    topBevel: '#C2FCFF',
    leftBevel: '#47EFFF',
    rightBevel: '#00697A',
    bottomBevel: '#00414D',
    innerCore: 'radial-gradient(circle at 32% 30%, rgba(224, 254, 255, 0.76) 0%, rgba(0, 229, 255, 0.18) 55%, rgba(0, 66, 79, 0.45) 100%)',
    specular: '#FFFFFF',
    glow: 'rgba(0, 229, 255, 0.58)',
    shardHex: '#00E5FF',
    shardHighlight: '#C4FCFF',
    bottleLiquid: '#00D9F5',
    bottleCap: '#FFFFFF',
  },
};

export const GLASS_COLORS: GlassColor[] = [
  'ruby',
  'sapphire',
  'emerald',
  'gold',
  'amethyst',
  'turquoise',
];

export const STAGE_IMAGES = {
  title: '/src/assets/images/glass_blast_title_art_1796389244269.jpg',
  dark: '/src/assets/images/glass_blast_dark_stage_1796389245345.jpg',
  light: '/src/assets/images/glass_blast_light_stage_1796389244414.jpg',
} as const;
