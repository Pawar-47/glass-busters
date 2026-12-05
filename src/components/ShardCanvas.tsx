import React, { useEffect, useImperativeHandle, useRef } from 'react';
import { GLASS_MATERIALS } from '../styles/tokens';
import type { GlassColor, ShardParticle, ShockwaveRing } from '../types/game';

export interface ShardCanvasHandle {
  burstCell: (x: number, y: number, color: GlassColor, heavy?: boolean) => void;
  burstLine: (
    x: number,
    y: number,
    width: number,
    height: number,
    color: GlassColor
  ) => void;
}

export const ShardCanvas = React.forwardRef<ShardCanvasHandle>((_, ref) => {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const particlesRef = useRef<ShardParticle[]>([]);
  const ringsRef = useRef<ShockwaveRing[]>([]);
  const rafRef = useRef<number | null>(null);

  useImperativeHandle(ref, () => ({
    burstCell(x, y, color, heavy = false) {
      const mat = GLASS_MATERIALS[color];
      const count = heavy ? 16 : 9;
      for (let i = 0; i < count; i++) {
        const angle = (Math.PI * 2 * i) / count + (Math.random() - 0.5) * 0.5;
        const speed = (heavy ? 180 : 120) + Math.random() * 200;
        particlesRef.current.push({
          x,
          y,
          vx: Math.cos(angle) * speed,
          vy: Math.sin(angle) * speed - 75,
          size: (heavy ? 7 : 5) + Math.random() * 6,
          rotation: Math.random() * Math.PI * 2,
          vr: (Math.random() - 0.5) * 14,
          life: 0,
          maxLife: 0.45 + Math.random() * 0.35,
          color: mat.shardHex,
          highlight: mat.shardHighlight,
          type: i % 3 === 0 ? 'spark' : 'shard',
        });
      }
      if (heavy) {
        ringsRef.current.push({
          x,
          y,
          radius: 8,
          maxRadius: 72,
          life: 0,
          maxLife: 0.42,
          color: mat.shardHighlight,
        });
      }
    },
    burstLine(x, y, width, height, color) {
      const mat = GLASS_MATERIALS[color];
      ringsRef.current.push({
        x: x + width / 2,
        y: y + height / 2,
        radius: 12,
        maxRadius: Math.max(width, height) * 0.55,
        life: 0,
        maxLife: 0.38,
        color: mat.shardHighlight,
      });
    },
  }));

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;

    const resize = () => {
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      canvas.width = Math.floor(window.innerWidth * dpr);
      canvas.height = Math.floor(window.innerHeight * dpr);
      canvas.style.width = `${window.innerWidth}px`;
      canvas.style.height = `${window.innerHeight}px`;
      const ctx = canvas.getContext('2d');
      if (ctx) ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    };

    resize();
    window.addEventListener('resize', resize);

    let last = performance.now();
    const tick = (now: number) => {
      const dt = Math.min((now - last) / 1000, 0.05);
      last = now;

      const ctx = canvas.getContext('2d');
      if (ctx) {
        ctx.clearRect(0, 0, window.innerWidth, window.innerHeight);

        // Draw expanding shockwave rings
        const nextRings: ShockwaveRing[] = [];
        for (const r of ringsRef.current) {
          r.life += dt;
          if (r.life < r.maxLife) {
            const t = r.life / r.maxLife;
            const curR = r.radius + (r.maxRadius - r.radius) * (1 - Math.pow(1 - t, 3));
            ctx.save();
            ctx.globalAlpha = (1 - t) * 0.72;
            ctx.strokeStyle = r.color;
            ctx.lineWidth = 3 * (1 - t) + 1;
            ctx.beginPath();
            ctx.arc(r.x, r.y, curR, 0, Math.PI * 2);
            ctx.stroke();
            ctx.restore();
            nextRings.push(r);
          }
        }
        ringsRef.current = nextRings;

        // Draw crystalline shards & sparks
        const nextParticles: ShardParticle[] = [];
        for (const p of particlesRef.current) {
          p.life += dt;
          if (p.life < p.maxLife) {
            p.vy += 520 * dt; // Gravity
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.rotation += p.vr * dt;
            const alpha = 1 - Math.pow(p.life / p.maxLife, 1.8);

            ctx.save();
            ctx.translate(p.x, p.y);
            ctx.rotate(p.rotation);
            ctx.globalAlpha = alpha;

            if (p.type === 'spark') {
              ctx.fillStyle = '#FFFFFF';
              ctx.beginPath();
              ctx.arc(0, 0, p.size * 0.35, 0, Math.PI * 2);
              ctx.fill();
            } else {
              // Faceted triangular glass shard
              ctx.fillStyle = p.color;
              ctx.beginPath();
              ctx.moveTo(0, -p.size);
              ctx.lineTo(p.size * 0.78, p.size * 0.65);
              ctx.lineTo(-p.size * 0.65, p.size * 0.5);
              ctx.closePath();
              ctx.fill();

              // Bright glass edge highlight
              ctx.strokeStyle = p.highlight;
              ctx.lineWidth = 1.2;
              ctx.stroke();
            }

            ctx.restore();
            nextParticles.push(p);
          }
        }
        particlesRef.current = nextParticles;
      }

      rafRef.current = requestAnimationFrame(tick);
    };

    rafRef.current = requestAnimationFrame(tick);

    return () => {
      window.removeEventListener('resize', resize);
      if (rafRef.current !== null) cancelAnimationFrame(rafRef.current);
    };
  }, []);

  return (
    <canvas
      ref={canvasRef}
      className="pointer-events-none fixed inset-0 z-40"
      aria-hidden="true"
    />
  );
});

ShardCanvas.displayName = 'ShardCanvas';
