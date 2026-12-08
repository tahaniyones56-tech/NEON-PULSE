package com.example.game.engine

import com.example.game.model.LevelElement
import com.example.game.model.ObstacleType
import com.example.game.model.PortalType
import kotlin.random.Random

class EndlessGenerator(private val seed: Int = 2026) {
    private val rng = Random(seed)
    private var nextChunkX = 18f
    private var chunkCount = 0

    fun reset() {
        nextChunkX = 18f
        chunkCount = 0
    }

    fun generateUpTo(targetX: Float, outElements: MutableList<LevelElement>) {
        while (nextChunkX < targetX) {
            appendChunk(outElements)
        }
    }

    private fun appendChunk(out: MutableList<LevelElement>) {
        val difficultyTier = (chunkCount / 4).coerceAtMost(5)
        val x = nextChunkX
        val pattern = chunkCount % 7

        when (pattern) {
            0 -> {
                // Classic Spike Rhythm + Crystals
                out.add(LevelElement(x + 2f, 0f, 0.9f, 0.9f, obstacleType = ObstacleType.ENERGY_SPIKE))
                out.add(LevelElement(x + 2f, 2.2f, isCrystal = true))
                out.add(LevelElement(x + 8.5f, 0f, 0.9f, 0.9f, obstacleType = ObstacleType.ENERGY_SPIKE))
                if (difficultyTier >= 2) {
                    out.add(LevelElement(x + 9.4f, 0f, 0.9f, 0.9f, obstacleType = ObstacleType.ENERGY_SPIKE))
                }
                out.add(LevelElement(x + 14f, 1.8f, isCrystal = true))
            }
            1 -> {
                // Light Bridge Elevation
                out.add(LevelElement(x + 2f, 1.5f, 3.8f, 0.45f, obstacleType = ObstacleType.LIGHT_BRIDGE))
                out.add(LevelElement(x + 3.6f, 2.7f, isCrystal = true))
                out.add(LevelElement(x + 4.5f, 0f, 3.6f, 0.35f, obstacleType = ObstacleType.ELECTRIC_FLOOR))
                out.add(LevelElement(x + 10f, 0f, 0.9f, 1.0f, obstacleType = ObstacleType.ROTATING_BLADE))
            }
            2 -> {
                // Moving Platform & Rotating Ring
                out.add(LevelElement(x + 2f, 2.2f, 3.0f, 0.45f, obstacleType = ObstacleType.MOVING_PLATFORM, motionAmp = 0.9f, motionFreq = 2.0f))
                out.add(LevelElement(x + 3.5f, 4.0f, isCrystal = true))
                out.add(LevelElement(x + 8.5f, 1.4f, 1.1f, 1.1f, obstacleType = ObstacleType.ROTATING_RING))
                out.add(LevelElement(x + 13.5f, 0f, 0.9f, 0.9f, obstacleType = ObstacleType.ENERGY_SPIKE))
            }
            3 -> {
                // Portal Moment (Speed / Gravity / Flight cycle)
                val portal = when (chunkCount % 4) {
                    0 -> PortalType.SPEED_BOOST
                    1 -> PortalType.MINI
                    2 -> PortalType.FLIGHT
                    else -> PortalType.DIMENSION
                }
                out.add(LevelElement(x + 1.5f, 1.5f, 1.2f, 2.4f, portalType = portal))
                if (portal == PortalType.FLIGHT) {
                    out.add(LevelElement(x + 7f, 0f, 1.0f, 2.2f, obstacleType = ObstacleType.ENERGY_TOWER))
                    out.add(LevelElement(x + 7f, 4.4f, isCrystal = true))
                    out.add(LevelElement(x + 12.5f, 6.2f, 1.0f, 2.8f, obstacleType = ObstacleType.VERTICAL_LASER))
                    out.add(LevelElement(x + 16f, 1.5f, 1.2f, 2.4f, portalType = PortalType.DIMENSION))
                } else {
                    out.add(LevelElement(x + 7f, 0f, 0.9f, 0.9f, obstacleType = ObstacleType.CRYSTAL_BARRIER))
                    out.add(LevelElement(x + 7f, 2.4f, isCrystal = true))
                    out.add(LevelElement(x + 13f, 2.4f, 1.0f, 1.0f, obstacleType = ObstacleType.MOVING_CUBE, motionAmp = 1.1f, motionFreq = 2.2f))
                }
            }
            4 -> {
                // Laser Gate & Falling Crystal
                out.add(LevelElement(x + 2.5f, 2.5f, 0.8f, 2.6f, obstacleType = ObstacleType.LASER_GATE, motionAmp = 1.2f, motionFreq = 1.8f))
                out.add(LevelElement(x + 8.5f, 5.2f, 0.9f, 1.0f, obstacleType = ObstacleType.FALLING_CRYSTAL))
                out.add(LevelElement(x + 13f, 1.3f, isCrystal = true))
            }
            5 -> {
                // Disappearing Platforms over Plasma
                out.add(LevelElement(x + 1.5f, 1.4f, 2.8f, 0.45f, obstacleType = ObstacleType.DISAPPEARING_PLATFORM))
                out.add(LevelElement(x + 5.8f, 2.4f, 2.8f, 0.45f, obstacleType = ObstacleType.LIGHT_BRIDGE))
                out.add(LevelElement(x + 3.5f, 0f, 5.5f, 0.35f, obstacleType = ObstacleType.ELECTRIC_FLOOR))
                out.add(LevelElement(x + 7.2f, 3.8f, isCrystal = true))
                out.add(LevelElement(x + 12.5f, 0f, 0.9f, 0.9f, obstacleType = ObstacleType.ENERGY_SPIKE))
            }
            else -> {
                // Energy Wave & Speed Boost Finale
                out.add(LevelElement(x + 2f, 1.8f, 1.2f, 2.2f, portalType = PortalType.ENERGY))
                out.add(LevelElement(x + 7.5f, 0f, 1.0f, 1.3f, obstacleType = ObstacleType.ENERGY_WAVE))
                out.add(LevelElement(x + 7.5f, 2.7f, isCrystal = true))
                out.add(LevelElement(x + 13.5f, 0f, 0.9f, 0.9f, obstacleType = ObstacleType.PLASMA_BARRIER))
            }
        }

        // Occasional crystal bonus
        if (rng.nextFloat() < 0.6f) {
            out.add(LevelElement(x + 15.5f, 1.2f, isCrystal = true))
        }

        nextChunkX += if (pattern == 3) 20f else 18f
        chunkCount++
    }
}
