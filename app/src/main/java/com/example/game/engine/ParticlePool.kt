package com.example.game.engine

import androidx.compose.ui.graphics.Color

data class Particle(
    var active: Boolean = false,
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var size: Float = 4f,
    var life: Float = 0f,
    var maxLife: Float = 1f,
    var color: Color = Color.Cyan
)

class ParticlePool(private val capacity: Int = 180) {
    val particles = Array(capacity) { Particle() }
    private var cursor = 0

    fun spawn(
        x: Float,
        y: Float,
        vx: Float,
        vy: Float,
        size: Float,
        maxLife: Float,
        color: Color
    ) {
        val p = particles[cursor]
        cursor = (cursor + 1) % capacity
        p.active = true
        p.x = x
        p.y = y
        p.vx = vx
        p.vy = vy
        p.size = size
        p.life = 0f
        p.maxLife = maxLife.coerceAtLeast(0.05f)
        p.color = color
    }

    fun update(dt: Float, activeCap: Int = capacity) {
        val limit = activeCap.coerceAtMost(capacity)
        for (i in 0 until capacity) {
            val p = particles[i]
            if (!p.active) continue
            if (i >= limit) {
                p.active = false
                continue
            }
            p.life += dt
            if (p.life >= p.maxLife) {
                p.active = false
            } else {
                p.x += p.vx * dt
                p.y += p.vy * dt
                p.vy -= 2.5f * dt
            }
        }
    }

    fun clear() {
        for (p in particles) p.active = false
    }
}
