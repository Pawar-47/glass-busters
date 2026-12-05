package com.glassblast.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.glassblast.app.model.GlassColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/** A single faceted glass shard or white spark thrown out of a shattered cell. */
class ShardParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val size: Float,
    var rotation: Float,
    val vr: Float,
    var life: Float = 0f,
    val maxLife: Float,
    val color: Color,
    val highlight: Color,
    val isSpark: Boolean,
)

/** An expanding shockwave ring for heavy crystal bursts. */
class ShockwaveRing(
    val x: Float,
    val y: Float,
    val radius: Float,
    val maxRadius: Float,
    var life: Float = 0f,
    val maxLife: Float,
    val color: Color,
)

/**
 * Particle system for shattered glass. Positions are in window/root coordinates, matching the
 * original canvas overlay that spawned shards at every cleared board cell.
 */
class ShardController {
    val particles = mutableListOf<ShardParticle>()
    val rings = mutableListOf<ShockwaveRing>()

    var frame by mutableIntStateOf(0)
        private set

    var active by mutableStateOf(false)
        private set

    fun burstCell(x: Float, y: Float, color: GlassColor, heavy: Boolean = false) {
        val material = GLASS_MATERIALS.getValue(color)
        val count = if (heavy) 16 else 9
        for (i in 0 until count) {
            val angle = (PI * 2 * i / count + (Random.nextFloat() - 0.5) * 0.5).toFloat()
            val speed = (if (heavy) 180f else 120f) + Random.nextFloat() * 200f
            particles.add(
                ShardParticle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 75f,
                    size = (if (heavy) 7f else 5f) + Random.nextFloat() * 6f,
                    rotation = Random.nextFloat() * (PI.toFloat() * 2f),
                    vr = (Random.nextFloat() - 0.5f) * 14f,
                    maxLife = 0.45f + Random.nextFloat() * 0.35f,
                    color = material.shardHex,
                    highlight = material.shardHighlight,
                    isSpark = i % 3 == 0,
                ),
            )
        }
        if (heavy) {
            rings.add(
                ShockwaveRing(
                    x = x,
                    y = y,
                    radius = 8f,
                    maxRadius = 72f,
                    maxLife = 0.42f,
                    color = material.shardHighlight,
                ),
            )
        }
        active = true
    }

    fun burstLine(x: Float, y: Float, width: Float, height: Float, color: GlassColor) {
        val material = GLASS_MATERIALS.getValue(color)
        rings.add(
            ShockwaveRing(
                x = x + width / 2f,
                y = y + height / 2f,
                radius = 12f,
                maxRadius = maxOf(width, height) * 0.55f,
                maxLife = 0.38f,
                color = material.shardHighlight,
            ),
        )
        active = true
    }

    fun tick(dt: Float) {
        if (rings.isNotEmpty()) {
            val iterator = rings.iterator()
            while (iterator.hasNext()) {
                val ring = iterator.next()
                ring.life += dt
                if (ring.life >= ring.maxLife) iterator.remove()
            }
        }

        if (particles.isNotEmpty()) {
            val iterator = particles.iterator()
            while (iterator.hasNext()) {
                val particle = iterator.next()
                particle.life += dt
                if (particle.life >= particle.maxLife) {
                    iterator.remove()
                    continue
                }
                particle.vy += 520f * dt // Gravity
                particle.x += particle.vx * dt
                particle.y += particle.vy * dt
                particle.rotation += particle.vr * dt
            }
        }

        frame++
        if (particles.isEmpty() && rings.isEmpty()) {
            active = false
        }
    }
}

@Composable
fun ShardOverlay(controller: ShardController, modifier: Modifier = Modifier) {
    val triangle = Path().apply {
        moveTo(0f, -1f)
        lineTo(0.78f, 0.65f)
        lineTo(-0.65f, 0.5f)
        close()
    }

    Canvas(modifier.fillMaxSize()) {
        // Observe the frame counter so the canvas redraws with the particle simulation
        controller.frame

        for (ring in controller.rings) {
            val t = (ring.life / ring.maxLife).coerceIn(0f, 1f)
            val radius =
                ring.radius + (ring.maxRadius - ring.radius) * (1f - (1f - t).pow(3f))
            drawCircle(
                color = ring.color.copy(alpha = (1f - t) * 0.72f),
                radius = radius,
                center = Offset(ring.x, ring.y),
                style = Stroke(width = 3f * (1f - t) + 1f),
            )
        }

        for (particle in controller.particles) {
            val t = (particle.life / particle.maxLife).coerceIn(0f, 1f)
            val alpha = 1f - t.pow(1.8f)
            withTransform({
                translate(particle.x, particle.y)
                rotate(
                    degrees = (particle.rotation * 180f / PI.toFloat()) % 360f,
                    pivot = Offset.Zero,
                )
            }) {
                if (particle.isSpark) {
                    drawCircle(
                        color = Color.White,
                        radius = particle.size * 0.35f,
                        alpha = alpha,
                    )
                } else {
                    withTransform({ scale(particle.size, particle.size, pivot = Offset.Zero) }) {
                        drawPath(triangle, particle.color, alpha = alpha)
                        drawPath(
                            triangle,
                            particle.highlight,
                            alpha = alpha,
                            style = Stroke(width = 1.2f / particle.size),
                        )
                    }
                }
            }
        }
    }

    LaunchedEffect(controller.active) {
        if (!controller.active) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (controller.active) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1_000_000_000.0).toFloat().coerceAtMost(0.05f)
            last = now
            controller.tick(dt)
        }
    }
}

/** Unused helper retained for parity with sub-pixel rounding in the original shard maths. */
internal fun roundToInt(value: Float): Int = floor(value + 0.5f).toInt()
