package com.example.game.renderer

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.IsfahanTurquoise
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.PersepolisSandstone
import com.example.ui.theme.PersianJade
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object IranianArchitectureRenderer {

    fun DrawScope.drawIranianLegacyBackdrop(
        levelNumber: Int,
        isSecretPersia: Boolean,
        cameraX: Float,
        groundY: Float,
        beatPulse: Float,
        worldTime: Float,
        detailLevel: Int // 0 = low, 1 = medium, 2 = high
    ) {
        val w = size.width
        val h = size.height

        // Animated Girih geometric tilework frieze in upper sky
        if (detailLevel >= 1) {
            drawGirihLatticeOverlay(w, groundY, cameraX, beatPulse, isSecretPersia)
        }

        when {
            isSecretPersia -> drawSecretPersiaMonuments(w, h, groundY, cameraX, beatPulse, worldTime)
            levelNumber == 1 -> drawNaqshEJahanIsfahan(w, groundY, cameraX, beatPulse, detailLevel)
            levelNumber == 2 -> drawSiosepolAndKhaju(w, groundY, cameraX, beatPulse, detailLevel)
            levelNumber == 3 -> drawPersepolisMonuments(w, groundY, cameraX, beatPulse, detailLevel)
            levelNumber == 4 -> drawPersianGarden(w, groundY, cameraX, beatPulse, detailLevel)
            else -> drawGateOfCivilization(w, groundY, cameraX, beatPulse, detailLevel)
        }
    }

    private fun DrawScope.drawGirihLatticeOverlay(
        w: Float,
        groundY: Float,
        cameraX: Float,
        beatPulse: Float,
        isSecret: Boolean
    ) {
        val step = 110f
        val offset = -(cameraX * 9f) % step
        val color = if (isSecret) BurnishedGold.copy(alpha = 0.14f + beatPulse * 0.08f)
        else IsfahanTurquoise.copy(alpha = 0.10f + beatPulse * 0.07f)

        var x = offset - step
        while (x < w + step) {
            val cy = groundY * 0.24f
            for (rot in 0..1) {
                rotate(degrees = rot * 45f, pivot = Offset(x, cy)) {
                    drawRect(
                        color = color,
                        topLeft = Offset(x - 24f, cy - 24f),
                        size = Size(48f, 48f),
                        style = Stroke(width = 1.6f)
                    )
                }
            }
            x += step
        }
    }

    private fun DrawScope.drawNaqshEJahanIsfahan(
        w: Float,
        groundY: Float,
        cameraX: Float,
        beatPulse: Float,
        detailLevel: Int
    ) {
        // Parallax arcade silhouettes + iconic turquoise Persian domes & minarets
        val span = 480f
        val offset = -(cameraX * 14f) % span
        var x = offset - span
        while (x < w + span) {
            // Safavid two-tier iwan arcades
            for (archIdx in 0..4) {
                val ax = x + archIdx * 62f
                drawPointedArch(
                    baseCenter = Offset(ax + 30f, groundY),
                    width = 48f,
                    height = 88f,
                    fillColor = Color(0xFF0B2742),
                    strokeColor = IsfahanTurquoise.copy(alpha = 0.45f + beatPulse * 0.2f)
                )
            }

            // Iconic Shah / Sheikh Lotfollah Turquoise Dome
            val domeX = x + 310f
            val domeW = 148f
            val domeH = 142f
            val baseTop = groundY - 120f
            drawRect(
                color = Color(0xFF0A2138),
                topLeft = Offset(domeX - domeW * 0.56f, baseTop),
                size = Size(domeW * 1.12f, 120f)
            )
            // Pointed Persian onion dome path
            val domePath = Path().apply {
                moveTo(domeX - domeW * 0.46f, baseTop)
                cubicTo(
                    domeX - domeW * 0.52f, baseTop - domeH * 0.55f,
                    domeX - domeW * 0.14f, baseTop - domeH * 0.82f,
                    domeX, baseTop - domeH
                )
                cubicTo(
                    domeX + domeW * 0.14f, baseTop - domeH * 0.82f,
                    domeX + domeW * 0.52f, baseTop - domeH * 0.55f,
                    domeX + domeW * 0.46f, baseTop
                )
                close()
            }
            drawPath(
                domePath,
                brush = Brush.verticalGradient(
                    colors = listOf(IsfahanTurquoise.copy(alpha = 0.85f), LapisBlue.copy(alpha = 0.72f))
                )
            )
            drawPath(domePath, color = BurnishedGold.copy(alpha = 0.7f + beatPulse * 0.25f), style = Stroke(2.2f))

            // Twin flanking minarets
            for (side in listOf(-1f, 1f)) {
                val mx = domeX + side * (domeW * 0.62f)
                drawRect(
                    color = Color(0xFF0E2D4D),
                    topLeft = Offset(mx - 10f, baseTop - 135f),
                    size = Size(20f, 255f)
                )
                drawLine(
                    color = BurnishedGold.copy(alpha = 0.8f),
                    start = Offset(mx, baseTop - 135f),
                    end = Offset(mx, baseTop - 154f),
                    strokeWidth = 3f
                )
            }

            // Luminous reflection pool shimmer on floor horizon
            if (detailLevel >= 1) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, IsfahanTurquoise.copy(alpha = 0.24f), Color.Transparent),
                        startX = x + 40f,
                        endX = x + 280f
                    ),
                    topLeft = Offset(x + 40f, groundY - 8f),
                    size = Size(240f, 8f)
                )
            }

            x += span
        }
    }

    private fun DrawScope.drawSiosepolAndKhaju(
        w: Float,
        groundY: Float,
        cameraX: Float,
        beatPulse: Float,
        detailLevel: Int
    ) {
        val archSpan = 96f
        val offset = -(cameraX * 20f) % archSpan
        val bridgeTop = groundY - 145f

        // Upper deck of Si-o-se-pol
        drawRect(
            color = Color(0xFF10243E),
            topLeft = Offset(0f, bridgeTop),
            size = Size(w, 26f)
        )
        drawLine(
            color = BurnishedGold.copy(alpha = 0.75f + beatPulse * 0.2f),
            start = Offset(0f, bridgeTop),
            end = Offset(w, bridgeTop),
            strokeWidth = 2.6f
        )

        var x = offset - archSpan
        while (x < w + archSpan) {
            // Pier
            drawRect(
                color = Color(0xFF0C1B30),
                topLeft = Offset(x, bridgeTop + 26f),
                size = Size(20f, 119f)
            )
            // Pointed Persian bridge arch
            drawPointedArch(
                baseCenter = Offset(x + 58f, groundY),
                width = 64f,
                height = 104f,
                fillColor = Color(0xFF071324).copy(alpha = 0.65f),
                strokeColor = IsfahanTurquoise.copy(alpha = 0.85f)
            )
            // Upper small Khaju gallery arch
            if (detailLevel >= 1) {
                drawPointedArch(
                    baseCenter = Offset(x + 58f, bridgeTop + 26f),
                    width = 30f,
                    height = 24f,
                    fillColor = BurnishedGold.copy(alpha = 0.22f + beatPulse * 0.18f),
                    strokeColor = BurnishedGold.copy(alpha = 0.7f)
                )
            }
            x += archSpan
        }
    }

    private fun DrawScope.drawPersepolisMonuments(
        w: Float,
        groundY: Float,
        cameraX: Float,
        beatPulse: Float,
        detailLevel: Int
    ) {
        val span = 380f
        val offset = -(cameraX * 16f) % span
        var x = offset - span
        while (x < w + span) {
            // Apadana monumental stone terrace & stairs
            drawRect(
                color = PersepolisSandstone.copy(alpha = 0.14f),
                topLeft = Offset(x + 20f, groundY - 36f),
                size = Size(290f, 36f)
            )
            // Fluted Persepolis Columns
            for (c in 0..2) {
                val cx = x + 65f + c * 90f
                val colTop = groundY - 230f
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(PersepolisSandstone.copy(alpha = 0.34f), Color(0xFF282018).copy(alpha = 0.55f))
                    ),
                    topLeft = Offset(cx - 12f, colTop),
                    size = Size(24f, 194f)
                )
                // Glowing energy flute lines
                drawLine(
                    color = BurnishedGold.copy(alpha = 0.5f + beatPulse * 0.35f),
                    start = Offset(cx, colTop),
                    end = Offset(cx, groundY - 36f),
                    strokeWidth = 2f
                )
                // Twin-Bull / Griffin Capital Crown
                drawRect(
                    color = BurnishedGold.copy(alpha = 0.55f),
                    topLeft = Offset(cx - 24f, colTop - 16f),
                    size = Size(48f, 16f)
                )
                if (detailLevel >= 1) {
                    drawCircle(
                        color = IsfahanTurquoise.copy(alpha = 0.8f),
                        radius = 5f,
                        center = Offset(cx - 18f, colTop - 14f)
                    )
                    drawCircle(
                        color = IsfahanTurquoise.copy(alpha = 0.8f),
                        radius = 5f,
                        center = Offset(cx + 18f, colTop - 14f)
                    )
                }
            }
            x += span
        }
    }

    private fun DrawScope.drawPersianGarden(
        w: Float,
        groundY: Float,
        cameraX: Float,
        beatPulse: Float,
        detailLevel: Int
    ) {
        val span = 340f
        val offset = -(cameraX * 15f) % span
        var x = offset - span
        while (x < w + span) {
            // Symmetrical Cypress Trees (Sarv-e Naz)
            for (dx in listOf(45f, 265f)) {
                val tx = x + dx
                val cypress = Path().apply {
                    moveTo(tx, groundY - 195f)
                    cubicTo(tx + 28f, groundY - 120f, tx + 24f, groundY - 30f, tx + 10f, groundY - 16f)
                    lineTo(tx - 10f, groundY - 16f)
                    cubicTo(tx - 24f, groundY - 30f, tx - 28f, groundY - 120f, tx, groundY - 195f)
                    close()
                }
                drawPath(cypress, color = PersianJade.copy(alpha = 0.42f))
                drawPath(cypress, color = IsfahanTurquoise.copy(alpha = 0.55f), style = Stroke(1.6f))
            }

            // Central Garden Pavilion (Kushk) with Muqarnas glow
            val px = x + 155f
            drawRect(
                color = Color(0xFF0E2A38),
                topLeft = Offset(px - 52f, groundY - 115f),
                size = Size(104f, 115f)
            )
            drawPointedArch(
                baseCenter = Offset(px, groundY),
                width = 56f,
                height = 84f,
                fillColor = BurnishedGold.copy(alpha = 0.22f + beatPulse * 0.16f),
                strokeColor = BurnishedGold.copy(alpha = 0.85f)
            )
            // Symmetrical fountain jet
            if (detailLevel >= 1) {
                drawLine(
                    color = IsfahanTurquoise.copy(alpha = 0.7f),
                    start = Offset(px, groundY),
                    end = Offset(px, groundY - 45f - beatPulse * 14f),
                    strokeWidth = 3f
                )
            }
            x += span
        }
    }

    private fun DrawScope.drawGateOfCivilization(
        w: Float,
        groundY: Float,
        cameraX: Float,
        beatPulse: Float,
        detailLevel: Int
    ) {
        val span = 520f
        val offset = -(cameraX * 14f) % span
        var x = offset - span
        while (x < w + span) {
            // Azadi Tower inspired monument
            val ax = x + 140f
            val azadiPath = Path().apply {
                moveTo(ax - 75f, groundY)
                lineTo(ax - 32f, groundY - 165f)
                lineTo(ax + 32f, groundY - 165f)
                lineTo(ax + 75f, groundY)
                lineTo(ax + 30f, groundY)
                cubicTo(ax + 24f, groundY - 76f, ax - 24f, groundY - 76f, ax - 30f, groundY)
                close()
            }
            drawPath(
                azadiPath,
                brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.26f), IsfahanTurquoise.copy(alpha = 0.22f)))
            )
            drawPath(azadiPath, color = IsfahanTurquoise.copy(alpha = 0.8f + beatPulse * 0.2f), style = Stroke(2.2f))

            // Milad Tower spire in far skyline
            val mx = x + 360f
            drawLine(
                color = LapisBlue.copy(alpha = 0.65f),
                start = Offset(mx, groundY),
                end = Offset(mx, groundY - 260f),
                strokeWidth = 8f
            )
            drawRect(
                color = BurnishedGold.copy(alpha = 0.7f),
                topLeft = Offset(mx - 26f, groundY - 205f),
                size = Size(52f, 22f)
            )
            if (detailLevel >= 1) {
                drawCircle(
                    color = BurnishedGold.copy(alpha = 0.65f + beatPulse * 0.3f),
                    radius = 6f,
                    center = Offset(mx, groundY - 264f)
                )
            }
            x += span
        }
    }

    private fun DrawScope.drawSecretPersiaMonuments(
        w: Float,
        h: Float,
        groundY: Float,
        cameraX: Float,
        beatPulse: Float,
        worldTime: Float
    ) {
        // Rotating cosmic Persian Mandala in sky
        val sunCenter = Offset(w * 0.72f, groundY * 0.34f)
        rotate(degrees = worldTime * 14f, pivot = sunCenter) {
            for (i in 0 until 8) {
                val angle = i * 45f
                rotate(degrees = angle, pivot = sunCenter) {
                    drawRect(
                        color = BurnishedGold.copy(alpha = 0.22f + beatPulse * 0.14f),
                        topLeft = Offset(sunCenter.x - 65f, sunCenter.y - 65f),
                        size = Size(130f, 130f),
                        style = Stroke(width = 2f)
                    )
                }
            }
        }
        drawNaqshEJahanIsfahan(w, groundY, cameraX * 0.8f, beatPulse, 2)
    }

    private fun DrawScope.drawPointedArch(
        baseCenter: Offset,
        width: Float,
        height: Float,
        fillColor: Color,
        strokeColor: Color
    ) {
        val hw = width * 0.5f
        val path = Path().apply {
            moveTo(baseCenter.x - hw, baseCenter.y)
            lineTo(baseCenter.x - hw, baseCenter.y - height * 0.55f)
            quadraticTo(
                baseCenter.x - hw * 0.75f,
                baseCenter.y - height * 0.92f,
                baseCenter.x,
                baseCenter.y - height
            )
            quadraticTo(
                baseCenter.x + hw * 0.75f,
                baseCenter.y - height * 0.92f,
                baseCenter.x + hw,
                baseCenter.y - height * 0.55f
            )
            lineTo(baseCenter.x + hw, baseCenter.y)
            close()
        }
        drawPath(path, color = fillColor)
        drawPath(path, color = strokeColor, style = Stroke(width = 2f))
    }
}
