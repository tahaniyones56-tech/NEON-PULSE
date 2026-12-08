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
import com.example.game.model.CosmeticItem
import com.example.game.model.SkinPattern
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object PlayerCubeRenderer {

    fun DrawScope.drawPulseCube(
        center: Offset,
        sizePx: Float,
        rotationDeg: Float,
        skin: CosmeticItem,
        beatPulse: Float,
        glowEnabled: Boolean,
        isShielded: Boolean = false,
        isPhasing: Boolean = false,
        isFlightMode: Boolean = false,
        shadowY: Float? = null
    ) {
        val alphaMul = if (isPhasing) 0.55f else 1.0f

        // Dynamic ground shadow
        if (shadowY != null && shadowY > center.y) {
            val heightRatio = (1f - ((shadowY - center.y) / (sizePx * 6f))).coerceIn(0.25f, 1f)
            drawOval(
                color = Color.Black.copy(alpha = 0.45f * heightRatio),
                topLeft = Offset(center.x - sizePx * 0.48f * heightRatio, shadowY - sizePx * 0.08f),
                size = Size(sizePx * 0.96f * heightRatio, sizePx * 0.16f)
            )
        }

        // Outer neon bloom halo
        if (glowEnabled) {
            val glowRadius = sizePx * (0.9f + beatPulse * 0.18f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        skin.primaryColor.copy(alpha = 0.34f * alphaMul),
                        skin.secondaryColor.copy(alpha = 0.10f * alphaMul),
                        Color.Transparent
                    ),
                    center = center,
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = center
            )
        }

        // Shield bubble
        if (isShielded) {
            drawCircle(
                color = Color(0xFF00F0FF).copy(alpha = 0.20f),
                radius = sizePx * 0.85f,
                center = center
            )
            drawCircle(
                color = Color(0xFF00F0FF).copy(alpha = 0.85f),
                radius = sizePx * 0.85f,
                center = center,
                style = Stroke(width = 3f)
            )
        }

        rotate(degrees = rotationDeg, pivot = center) {
            val half = sizePx * 0.5f
            val topLeft = Offset(center.x - half, center.y - half)
            val corner = CornerRadius(sizePx * 0.16f, sizePx * 0.16f)

            // 3D depth back bevel
            val depthOffset = sizePx * 0.11f
            drawRoundRect(
                color = skin.secondaryColor.copy(alpha = 0.55f * alphaMul),
                topLeft = Offset(topLeft.x - depthOffset, topLeft.y - depthOffset * 0.6f),
                size = Size(sizePx, sizePx),
                cornerRadius = corner
            )

            // Glassy body gradient
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        skin.primaryColor.copy(alpha = 0.85f * alphaMul),
                        skin.secondaryColor.copy(alpha = 0.72f * alphaMul)
                    ),
                    start = topLeft,
                    end = Offset(center.x + half, center.y + half)
                ),
                topLeft = topLeft,
                size = Size(sizePx, sizePx),
                cornerRadius = corner
            )

            // Specular glass reflection streak
            val streakPath = Path().apply {
                moveTo(topLeft.x + sizePx * 0.12f, topLeft.y + sizePx * 0.08f)
                lineTo(topLeft.x + sizePx * 0.65f, topLeft.y + sizePx * 0.08f)
                lineTo(topLeft.x + sizePx * 0.25f, topLeft.y + sizePx * 0.48f)
                lineTo(topLeft.x + sizePx * 0.08f, topLeft.y + sizePx * 0.30f)
                close()
            }
            drawPath(streakPath, color = Color.White.copy(alpha = 0.28f * alphaMul))

            // Skin-specific internal art pattern
            when (skin.pattern) {
                SkinPattern.CIRCUIT_GRID -> {
                    drawLine(
                        color = skin.coreColor.copy(alpha = 0.7f * alphaMul),
                        start = Offset(center.x - half * 0.6f, center.y),
                        end = Offset(center.x + half * 0.6f, center.y),
                        strokeWidth = 2.2f
                    )
                    drawLine(
                        color = skin.coreColor.copy(alpha = 0.7f * alphaMul),
                        start = Offset(center.x, center.y - half * 0.6f),
                        end = Offset(center.x, center.y + half * 0.6f),
                        strokeWidth = 2.2f
                    )
                }
                SkinPattern.PRISM_CORE -> {
                    val diamond = Path().apply {
                        moveTo(center.x, center.y - half * 0.62f)
                        lineTo(center.x + half * 0.62f, center.y)
                        lineTo(center.x, center.y + half * 0.62f)
                        lineTo(center.x - half * 0.62f, center.y)
                        close()
                    }
                    drawPath(diamond, color = skin.coreColor.copy(alpha = 0.75f * alphaMul), style = Stroke(2.5f))
                }
                SkinPattern.PLASMA_RINGS -> {
                    drawCircle(
                        color = skin.coreColor.copy(alpha = 0.8f * alphaMul),
                        radius = sizePx * 0.28f,
                        center = center,
                        style = Stroke(width = 2.5f)
                    )
                }
                SkinPattern.ROYAL_GIRIH -> {
                    // Authentic 8-pointed Persian Shamsa geometric star inside cube
                    for (sq in 0..1) {
                        rotate(degrees = sq * 45f, pivot = center) {
                            val r = sizePx * 0.28f
                            drawRect(
                                color = skin.secondaryColor.copy(alpha = 0.9f * alphaMul),
                                topLeft = Offset(center.x - r, center.y - r),
                                size = Size(r * 2f, r * 2f),
                                style = Stroke(width = 2.2f)
                            )
                        }
                    }
                }
                SkinPattern.HEX_MATRIX -> {
                    val hex = Path().apply {
                        for (i in 0 until 6) {
                            val a = (i * 60f) * (PI / 180f).toFloat()
                            val px = center.x + cos(a) * sizePx * 0.28f
                            val py = center.y + sin(a) * sizePx * 0.28f
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(hex, color = skin.coreColor.copy(alpha = 0.85f * alphaMul), style = Stroke(2.2f))
                }
                SkinPattern.FLAME_SHARD -> {
                    val flame = Path().apply {
                        moveTo(center.x, center.y - half * 0.6f)
                        lineTo(center.x + half * 0.45f, center.y + half * 0.35f)
                        lineTo(center.x, center.y + half * 0.15f)
                        lineTo(center.x - half * 0.45f, center.y + half * 0.35f)
                        close()
                    }
                    drawPath(flame, color = skin.coreColor.copy(alpha = 0.8f * alphaMul))
                }
                SkinPattern.STAR_NEBULA -> {
                    drawCircle(skin.coreColor.copy(alpha = 0.5f * alphaMul), radius = sizePx * 0.26f, center = center)
                    drawCircle(Color.White.copy(alpha = 0.9f * alphaMul), radius = sizePx * 0.08f, center = Offset(center.x - half * 0.3f, center.y - half * 0.25f))
                }
                SkinPattern.CLASSIC_GLASS -> {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.4f * alphaMul),
                        topLeft = Offset(center.x - half * 0.52f, center.y - half * 0.52f),
                        size = Size(sizePx * 0.52f, sizePx * 0.52f),
                        cornerRadius = CornerRadius(sizePx * 0.08f),
                        style = Stroke(width = 1.8f)
                    )
                }
            }

            // Inner glowing pulse core
            val coreR = sizePx * (0.14f + beatPulse * 0.05f)
            drawCircle(
                color = skin.coreColor.copy(alpha = 0.95f * alphaMul),
                radius = coreR,
                center = center
            )

            // Crisp neon outer border
            drawRoundRect(
                color = Color.White.copy(alpha = 0.9f * alphaMul),
                topLeft = topLeft,
                size = Size(sizePx, sizePx),
                cornerRadius = corner,
                style = Stroke(width = 2.6f)
            )

            // Flight wing fins when inside Flight Portal
            if (isFlightMode) {
                val wing = Path().apply {
                    moveTo(center.x - half, center.y)
                    lineTo(center.x - half - sizePx * 0.38f, center.y - sizePx * 0.22f)
                    lineTo(center.x - half - sizePx * 0.18f, center.y + sizePx * 0.24f)
                    close()
                }
                drawPath(wing, color = Color(0xFF22FF88).copy(alpha = 0.9f))
            }
        }
    }
}
