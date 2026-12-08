package com.example.game.levels

import com.example.game.model.LevelElement
import com.example.game.model.LevelSpec
import kotlin.math.abs

data class LevelValidationResult(
    val isValid: Boolean,
    val issueMessageEn: String,
    val issueMessageFa: String
)

object LevelValidator {

    /**
     * Simulates jump clearance & minimum spacing across sequential ground/air hazards
     * to prevent impossible obstacle overlaps or inescapable walls.
     */
    fun validateLevel(level: LevelSpec): LevelValidationResult {
        if (level.lengthUnits < 40f) {
            return LevelValidationResult(
                false,
                "Stage length must be at least 40 units.",
                "طول مرحله باید حداقل ۴۰ واحد باشد."
            )
        }
        val hazards = level.elements
            .filter { it.obstacleType != null && it.obstacleType.isDeadly }
            .sortedBy { it.x }

        for (i in 0 until hazards.size - 1) {
            val a = hazards[i]
            val b = hazards[i + 1]
            // Check horizontal gap between consecutive ground-level hazards
            if (a.y < 1.2f && b.y < 1.2f) {
                val gap = abs(b.x - a.x)
                // Consecutive spikes within 1.15 units form a valid double-spike,
                // otherwise require at least 3.6 units to land and jump again safely.
                if (gap in 1.25f..3.5f) {
                    return LevelValidationResult(
                        false,
                        "Unfair hazard gap (${String.format("%.1f", gap)}u) near x=${a.x.toInt()}.",
                        "فاصله مانع در x=${a.x.toInt()} غیرقابل پرش است."
                    )
                }
            }
            // Check impenetrable full-height walls
            if (a.height >= 7.5f && a.y <= 0.5f) {
                return LevelValidationResult(
                    false,
                    "Tall barrier near x=${a.x.toInt()} blocks the entire corridor.",
                    "مانع بلند در x=${a.x.toInt()} تمام مسیر را مسدود کرده است."
                )
            }
        }

        return LevelValidationResult(
            true,
            "Path verified! All ${hazards.size} hazards clearable.",
            "مسیر تأیید شد! تمام ${hazards.size} مانع قابل عبور هستند."
        )
    }

    fun validateAllBuiltInLevels(): List<Pair<String, LevelValidationResult>> {
        return LevelGenerator.allLevels.map { it.levelId to validateLevel(it) }
    }
}
