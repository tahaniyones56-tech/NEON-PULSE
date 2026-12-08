package com.example.game.renderer

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.GraphicsQuality
import com.example.game.engine.GameEngine
import com.example.game.model.CosmeticItem
import com.example.game.model.ObstacleType
import com.example.game.model.PortalType
import com.example.game.model.WorldThemeSpec
import com.example.game.renderer.IranianArchitectureRenderer.drawIranianLegacyBackdrop
import com.example.game.renderer.PlayerCubeRenderer.drawPulseCube
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object GameCanvasRenderer {

    fun DrawScope.renderGameScene(
        engine: GameEngine,
        world: WorldThemeSpec,
        skin: CosmeticItem,
        trailCosmetic: CosmeticItem,
        beatPulse: Float,
        quality: GraphicsQuality,
        reducedGlow: Boolean,
        reducedMotion: Boolean
    ) {
        val w = size.width
        val h = size.height
        val detail = when (quality) {
            GraphicsQuality.LOW -> 0
            GraphicsQuality.MEDIUM -> 1
            GraphicsQuality.HIGH, GraphicsQuality.AUTO -> 2
        }
        val glowOn = !reducedGlow && detail >= 1

        // Screen shake offset
        val shakeMag = engine.cameraShake * 18f
        val shakeX = if (shakeMag > 0.2f) sin(engine.worldTime * 68f) * shakeMag else 0f
        val shakeY = if (shakeMag > 0.2f) cos(engine.worldTime * 54f) * shakeMag else 0f

        // Sky gradient
        val skyTop = if (engine.dimensionInvert) world.skyBottom else world.skyTop
        val skyBottom = if (engine.dimensionInvert) world.skyTop else world.skyBottom
        drawRect(
            brush = Brush.verticalGradient(colors = listOf(skyTop, skyBottom)),
            size = Size(w, h)
        )

        // Coordinate projection: 1 world unit in px scaled smoothly to screen height
        val unitPx = (h / 10.6f) * engine.cameraZoom
        val groundY = h * 0.80f + engine.cameraY * unitPx * 0.22f + shakeY
        val playerScreenX = w * 0.26f
        val camOffsetX = engine.cameraX - 5.2f

        fun worldToScreenX(wx: Float): Float = playerScreenX + (wx - camOffsetX) * unitPx + shakeX
        fun worldToScreenY(wy: Float): Float = groundY - wy * unitPx

        // Starfield / ambient dots
        if (!reducedMotion) {
            val starCount = if (detail == 0) 14 else if (detail == 1) 28 else 46
            for (i in 0 until starCount) {
                val sx = (((i * 173f) - engine.cameraX * (4f + (i % 3) * 3f)) % w + w) % w
                val sy = ((i * 89f) % (groundY * 0.85f))
                drawCircle(
                    color = Color.White.copy(alpha = 0.25f + (i % 4) * 0.12f),
                    radius = if (i % 5 == 0) 2.5f else 1.4f,
                    center = Offset(sx, sy)
                )
            }
        }

        // Multi-layer world backdrop
        if (world.isIranianLegacy) {
            drawIranianLegacyBackdrop(
                levelNumber = engine.level.levelNumber,
                isSecretPersia = world.isSecretWorld,
                cameraX = engine.cameraX,
                groundY = groundY,
                beatPulse = if (reducedMotion) 0.1f else beatPulse,
                worldTime = engine.worldTime,
                detailLevel = detail
            )
        } else {
            drawSciFiWorldBackdrop(
                world = world,
                cameraX = engine.cameraX,
                groundY = groundY,
                beatPulse = if (reducedMotion) 0.1f else beatPulse,
                worldTime = engine.worldTime,
                detailLevel = detail
            )
        }

        // Beat light rays on High quality
        if (detail >= 2 && glowOn && !reducedMotion) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, world.primaryNeon.copy(alpha = 0.08f + beatPulse * 0.08f)),
                    startY = groundY - 120f,
                    endY = groundY
                ),
                topLeft = Offset(0f, groundY - 120f),
                size = Size(w, 120f)
            )
        }

        // Ground & Ceiling Rails
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(world.groundColor, Color.Black)
            ),
            topLeft = Offset(0f, groundY),
            size = Size(w, h - groundY)
        )
        // Scrolling Neon Floor Grid
        val gridStep = unitPx * 1.5f
        val gridStart = -(camOffsetX * unitPx) % gridStep
        var gx = gridStart - gridStep
        while (gx < w + gridStep) {
            drawLine(
                color = world.primaryNeon.copy(alpha = 0.24f),
                start = Offset(gx, groundY),
                end = Offset(gx - 38f, h),
                strokeWidth = 1.6f
            )
            gx += gridStep
        }
        drawLine(
            color = world.primaryNeon.copy(alpha = 0.9f),
            start = Offset(0f, groundY),
            end = Offset(w, groundY),
            strokeWidth = 3.2f
        )

        // Ceiling line (visible in reverse gravity / flight)
        val ceilY = worldToScreenY(GameEngine.CEILING_Y)
        if (ceilY > 0f) {
            drawLine(
                color = world.secondaryNeon.copy(alpha = 0.5f),
                start = Offset(0f, ceilY),
                end = Offset(w, ceilY),
                strokeWidth = 2.4f
            )
        }

        // Draw level elements within visible viewport
        val elements = engine.snapshotElements()
        for (idx in elements.indices) {
            val el = elements[idx]
            if (el.x < camOffsetX - 10f || el.x > camOffsetX + 26f) continue

            if (el.isCheckpoint) {
                val cx = worldToScreenX(el.x)
                val cy = worldToScreenY(el.y)
                drawLine(Color(0xFF22FF88).copy(alpha = 0.7f), Offset(cx, groundY), Offset(cx, cy - unitPx), strokeWidth = 2.5f)
                drawCircle(Color(0xFF22FF88), radius = unitPx * 0.22f, center = Offset(cx, cy - unitPx))
                continue
            }

            if (el.isCrystal || el.isRelic) {
                if (engine.isCrystalCollected(idx)) continue
                val cx = worldToScreenX(el.x)
                val bob = sin(engine.worldTime * 4.5f + el.x) * 6f
                val cy = worldToScreenY(el.y) + bob
                val cColor = if (el.isRelic) Color(0xFFF4C430) else Color(0xFF00F0FF)
                val r = unitPx * (if (el.isRelic) 0.48f else 0.34f)
                if (glowOn) {
                    drawCircle(cColor.copy(alpha = 0.24f), radius = r * 1.7f, center = Offset(cx, cy))
                }
                val diamond = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r * 0.78f, cy)
                    lineTo(cx, cy + r)
                    lineTo(cx - r * 0.78f, cy)
                    close()
                }
                drawPath(diamond, color = cColor)
                drawPath(diamond, color = Color.White, style = Stroke(2f))
                continue
            }

            if (el.portalType != null) {
                drawPortal(
                    center = Offset(worldToScreenX(el.x), worldToScreenY(el.y + el.height * 0.5f)),
                    widthPx = el.width * unitPx,
                    heightPx = el.height * unitPx,
                    portal = el.portalType,
                    worldTime = engine.worldTime,
                    glowOn = glowOn
                )
                continue
            }

            val obs = el.obstacleType ?: continue
            if (obs == ObstacleType.DISAPPEARING_PLATFORM) {
                val cycle = (engine.worldTime + el.phaseOffset) % 2.8f
                if (cycle > 2.1f) continue
            }

            val (ox, oy) = engine.dynamicObstaclePos(idx, el, engine.worldTime, engine.playerX)
            val left = worldToScreenX(ox - el.width * 0.5f)
            val bottom = worldToScreenY(oy)
            val widthPx = el.width * unitPx
            val heightPx = el.height * unitPx
            val top = bottom - heightPx

            drawObstacle(
                type = obs,
                topLeft = Offset(left, top),
                size = Size(widthPx, heightPx),
                world = world,
                worldTime = engine.worldTime,
                playerDist = abs(ox - engine.playerX),
                beatPulse = beatPulse,
                glowOn = glowOn
            )
        }

        // Motion trail behind player
        for (sample in engine.trailSamples) {
            val sx = worldToScreenX(sample.x)
            val sy = worldToScreenY(sample.y)
            drawCircle(
                color = trailCosmetic.primaryColor.copy(alpha = 0.22f),
                radius = sample.size * unitPx * 0.34f,
                center = Offset(sx, sy)
            )
        }

        // Player Cube
        val pCenter = Offset(
            worldToScreenX(engine.playerX),
            worldToScreenY(engine.playerY + engine.playerScale * 0.5f)
        )
        val pSizePx = engine.playerScale * unitPx
        drawPulseCube(
            center = pCenter,
            sizePx = pSizePx,
            rotationDeg = engine.playerRotationDeg,
            skin = skin,
            beatPulse = beatPulse,
            glowEnabled = glowOn,
            isShielded = engine.currentTelemetry(false).shieldReady,
            isPhasing = engine.currentTelemetry(false).abilityActiveRemaining > 0f &&
                engine.equippedAbility == com.example.game.model.SpecialAbility.PHASE_SHIFT,
            isFlightMode = engine.isFlightMode,
            shadowY = if (engine.gravityDir > 0f) groundY else null
        )

        // Pooled Particles
        for (p in engine.particlePool.particles) {
            if (!p.active) continue
            val alpha = (1f - p.life / p.maxLife).coerceIn(0f, 1f)
            drawCircle(
                color = p.color.copy(alpha = alpha),
                radius = p.size,
                center = Offset(worldToScreenX(p.x), worldToScreenY(p.y))
            )
        }
    }

    private fun DrawScope.drawSciFiWorldBackdrop(
        world: WorldThemeSpec,
        cameraX: Float,
        groundY: Float,
        beatPulse: Float,
        worldTime: Float,
        detailLevel: Int
    ) {
        val w = size.width
        val span = 320f
        val offset = -(cameraX * 14f) % span
        var x = offset - span
        var idx = 0
        while (x < w + span) {
            val bHeight = 95f + ((idx * 53) % 130)
            val bWidth = 68f + ((idx * 29) % 42)
            drawRect(
                color = world.groundColor.copy(alpha = 0.72f),
                topLeft = Offset(x, groundY - bHeight),
                size = Size(bWidth, bHeight)
            )
            drawRect(
                color = world.primaryNeon.copy(alpha = 0.35f + beatPulse * 0.25f),
                topLeft = Offset(x, groundY - bHeight),
                size = Size(bWidth, bHeight),
                style = Stroke(width = 1.6f)
            )
            if (detailLevel >= 1) {
                // Lit neon window strips
                drawLine(
                    color = world.secondaryNeon.copy(alpha = 0.55f),
                    start = Offset(x + 12f, groundY - bHeight + 18f),
                    end = Offset(x + bWidth - 12f, groundY - bHeight + 18f),
                    strokeWidth = 3f
                )
            }
            x += span * 0.45f
            idx++
        }

        // World-specific atmospheric accent
        if (detailLevel >= 2 && (world.worldId == 9 || world.worldId == 10 || world.worldId == 5)) {
            val orbCenter = Offset(w * 0.78f, groundY * 0.28f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(world.secondaryNeon.copy(alpha = 0.45f), Color.Transparent),
                    center = orbCenter,
                    radius = 90f + beatPulse * 25f
                ),
                radius = 90f + beatPulse * 25f,
                center = orbCenter
            )
        }
    }

    private fun DrawScope.drawPortal(
        center: Offset,
        widthPx: Float,
        heightPx: Float,
        portal: PortalType,
        worldTime: Float,
        glowOn: Boolean
    ) {
        if (glowOn) {
            drawOval(
                color = portal.color.copy(alpha = 0.22f),
                topLeft = Offset(center.x - widthPx * 0.8f, center.y - heightPx * 0.65f),
                size = Size(widthPx * 1.6f, heightPx * 1.3f)
            )
        }
        drawOval(
            color = portal.color.copy(alpha = 0.88f),
            topLeft = Offset(center.x - widthPx * 0.45f, center.y - heightPx * 0.5f),
            size = Size(widthPx * 0.9f, heightPx),
            style = Stroke(width = 4.5f)
        )
        rotate(degrees = worldTime * 140f, pivot = center) {
            drawOval(
                color = Color.White.copy(alpha = 0.8f),
                topLeft = Offset(center.x - widthPx * 0.28f, center.y - heightPx * 0.34f),
                size = Size(widthPx * 0.56f, heightPx * 0.68f),
                style = Stroke(width = 2.4f)
            )
        }
    }

    private fun DrawScope.drawObstacle(
        type: ObstacleType,
        topLeft: Offset,
        size: Size,
        world: WorldThemeSpec,
        worldTime: Float,
        playerDist: Float,
        beatPulse: Float,
        glowOn: Boolean
    ) {
        val center = Offset(topLeft.x + size.width * 0.5f, topLeft.y + size.height * 0.5f)
        when (type) {
            ObstacleType.ENERGY_SPIKE, ObstacleType.CRYSTAL_BARRIER, ObstacleType.FALLING_CRYSTAL -> {
                val p = Path().apply {
                    moveTo(center.x, topLeft.y)
                    lineTo(topLeft.x + size.width, topLeft.y + size.height)
                    lineTo(topLeft.x, topLeft.y + size.height)
                    close()
                }
                val fill = if (type == ObstacleType.CRYSTAL_BARRIER) Color(0xFF00E5FF) else Color(0xFFFF3B5C)
                drawPath(p, color = fill.copy(alpha = 0.85f))
                drawPath(p, color = Color.White, style = Stroke(2.2f))
            }
            ObstacleType.ROTATING_BLADE, ObstacleType.ROTATING_RING -> {
                val r = size.minDimension * 0.48f
                rotate(degrees = worldTime * 240f, pivot = center) {
                    val color = if (type == ObstacleType.ROTATING_BLADE) Color(0xFFFF2A85) else Color(0xFFFFB800)
                    drawCircle(color = color.copy(alpha = 0.3f), radius = r, center = center)
                    drawCircle(color = color, radius = r, center = center, style = Stroke(3.5f))
                    for (i in 0 until 4) {
                        val a = i * 90f * (PI / 180f).toFloat()
                        drawLine(
                            color = Color.White,
                            start = center,
                            end = Offset(center.x + cos(a) * r, center.y + sin(a) * r),
                            strokeWidth = 2.6f
                        )
                    }
                }
            }
            ObstacleType.LIGHT_BRIDGE, ObstacleType.MOVING_PLATFORM, ObstacleType.DISAPPEARING_PLATFORM, ObstacleType.INVISIBLE_PLATFORM -> {
                val alpha = if (type == ObstacleType.INVISIBLE_PLATFORM) {
                    (1f - (playerDist / 8f)).coerceIn(0.15f, 0.95f)
                } else 0.92f
                val platColor = when (type) {
                    ObstacleType.LIGHT_BRIDGE -> world.primaryNeon
                    ObstacleType.DISAPPEARING_PLATFORM -> Color(0xFFFFB800)
                    else -> Color(0xFF64FFDA)
                }
                drawRoundRect(
                    color = platColor.copy(alpha = alpha * 0.45f),
                    topLeft = topLeft,
                    size = size,
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = alpha),
                    topLeft = topLeft,
                    size = size,
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(2.2f)
                )
            }
            ObstacleType.LASER_GATE, ObstacleType.VERTICAL_LASER, ObstacleType.HORIZONTAL_LASER, ObstacleType.ELECTRIC_FLOOR -> {
                val laserColor = if (type == ObstacleType.ELECTRIC_FLOOR) Color(0xFFFFEA00) else Color(0xFFFF1744)
                if (glowOn) {
                    drawRect(laserColor.copy(alpha = 0.25f + beatPulse * 0.2f), topLeft, size)
                }
                drawRect(laserColor.copy(alpha = 0.85f), topLeft, size)
                drawRect(Color.White, topLeft, size, style = Stroke(1.8f))
            }
            ObstacleType.MAGNETIC_FIELD, ObstacleType.GRAVITY_TRAP, ObstacleType.TIME_GATE, ObstacleType.SPEED_TRAP -> {
                val zoneColor = when (type) {
                    ObstacleType.MAGNETIC_FIELD -> Color(0xFFFFB800)
                    ObstacleType.GRAVITY_TRAP -> Color(0xFFE040FB)
                    ObstacleType.TIME_GATE -> Color(0xFF64B5F6)
                    else -> Color(0xFF22FF88)
                }
                drawRoundRect(
                    color = zoneColor.copy(alpha = 0.18f),
                    topLeft = topLeft,
                    size = size,
                    cornerRadius = CornerRadius(12f)
                )
                drawRoundRect(
                    color = zoneColor.copy(alpha = 0.7f),
                    topLeft = topLeft,
                    size = size,
                    cornerRadius = CornerRadius(12f),
                    style = Stroke(2f)
                )
            }
            else -> {
                // Moving Wall, Plasma Barrier, Energy Tower, Digital Gate, Moving Cube, Falling Block, Energy Wave, Dimension Barrier
                val blockColor = when (type) {
                    ObstacleType.PLASMA_BARRIER, ObstacleType.DIMENSION_BARRIER -> Color(0xFFE040FB)
                    ObstacleType.ENERGY_WAVE -> Color(0xFF00E5FF)
                    else -> world.secondaryNeon
                }
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(blockColor.copy(alpha = 0.88f), Color(0xFF1A0E2E))),
                    topLeft = topLeft,
                    size = size,
                    cornerRadius = CornerRadius(6f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.9f),
                    topLeft = topLeft,
                    size = size,
                    cornerRadius = CornerRadius(6f),
                    style = Stroke(2.2f)
                )
            }
        }
    }
}
