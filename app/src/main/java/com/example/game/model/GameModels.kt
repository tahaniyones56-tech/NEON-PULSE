package com.example.game.model

import androidx.compose.ui.graphics.Color

enum class GameMode {
    CLASSIC,
    TIME_ATTACK,
    ENDLESS_RUN,
    CHALLENGE,
    PRECISION,
    PRACTICE
}

enum class Difficulty(val labelEn: String, val labelFa: String, val color: Color) {
    EASY("EASY", "آسان", Color(0xFF22FF88)),
    NORMAL("NORMAL", "معمولی", Color(0xFF00F0FF)),
    HARD("HARD", "سخت", Color(0xFFFFB800)),
    VERY_HARD("VERY HARD", "خیلی سخت", Color(0xFFFF6B2B)),
    INSANE("INSANE", "جنون‌آمیز", Color(0xFFFF2A85))
}

enum class ObstacleType(val isPlatform: Boolean = false, val isDeadly: Boolean = true) {
    ENERGY_SPIKE(false, true),
    ROTATING_BLADE(false, true),
    MOVING_WALL(false, true),
    LASER_GATE(false, true),
    ELECTRIC_FLOOR(false, true),
    FALLING_BLOCK(false, true),
    DISAPPEARING_PLATFORM(true, false),
    MOVING_PLATFORM(true, false),
    PLASMA_BARRIER(false, true),
    ROTATING_RING(false, true),
    ENERGY_TOWER(false, true),
    MAGNETIC_FIELD(false, false),       // alters pull gently
    GRAVITY_TRAP(false, false),         // sudden mini-lift
    DIGITAL_GATE(false, true),
    CRYSTAL_BARRIER(false, true),
    VERTICAL_LASER(false, true),
    HORIZONTAL_LASER(false, true),
    MOVING_CUBE(false, true),
    FALLING_CRYSTAL(false, true),
    ENERGY_WAVE(false, true),
    LIGHT_BRIDGE(true, false),          // safe solid bridge
    INVISIBLE_PLATFORM(true, false),    // reveals when close
    TIME_GATE(false, false),            // brief tempo shift
    SPEED_TRAP(false, false),           // brief speed pulse
    DIMENSION_BARRIER(false, true)
}

enum class PortalType(val labelEn: String, val color: Color) {
    GRAVITY_NORMAL("Gravity", Color(0xFF00F0FF)),
    GRAVITY_REVERSE("Reverse Gravity", Color(0xFFFFB800)),
    SPEED_BOOST("Speed Boost", Color(0xFFFF2A85)),
    SLOW_MOTION("Slow Motion", Color(0xFF64B5F6)),
    MINI("Mini Mode", Color(0xFFAA66FF)),
    GIANT("Giant Mode", Color(0xFFFF6B2B)),
    FLIGHT("Flight Mode", Color(0xFF22FF88)),
    DIMENSION("Dimension Shift", Color(0xFFE040FB)),
    ENERGY("Energy Surge", Color(0xFFFFEA00)),
    TELEPORT("Teleport", Color(0xFF00E5FF))
}

enum class SpecialAbility(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val descEn: String,
    val descFa: String,
    val durationSec: Float,
    val cooldownSec: Float,
    val costCrystals: Int,
    val color: Color
) {
    ENERGY_SHIELD(
        "ability_shield", "Energy Shield", "سپر انرژی",
        "Absorbs one fatal obstacle collision.", "محافظت در برابر یک برخورد کشنده.",
        6.0f, 10.0f, 0, Color(0xFF00F0FF)
    ),
    TIME_CONTROL(
        "ability_time", "Time Control", "کنترل زمان",
        "Slows obstacles and speed for 3.2 seconds.", "کاهش موقت سرعت زمان برای ۳.۲ ثانیه.",
        3.2f, 9.0f, 90, Color(0xFF64B5F6)
    ),
    DOUBLE_JUMP(
        "ability_double_jump", "Double Jump", "پرش دوگانه",
        "Grants an extra mid-air jump burst.", "امکان پرش دوم در هوا.",
        0.1f, 3.5f, 110, Color(0xFF22FF88)
    ),
    PHASE_SHIFT(
        "ability_phase", "Phase Shift", "عبور فازی",
        "Phase safely through barriers for 2.2 seconds.", "عبور از موانع سخت برای ۲.۲ ثانیه.",
        2.2f, 11.0f, 150, Color(0xFFE040FB)
    ),
    MAGNETIC_PULSE(
        "ability_magnet", "Magnetic Pulse", "پالس مغناطیسی",
        "Attracts nearby Crystals & Relics for 5 seconds.", "جذب کریستال‌های نزدیک برای ۵ ثانیه.",
        5.0f, 8.0f, 120, Color(0xFFFFB800)
    ),
    ENERGY_DASH(
        "ability_dash", "Energy Dash", "شتاب انرژی",
        "Invulnerable forward dash across hazards.", "حرکت سریع و ایمن به جلو.",
        0.42f, 6.5f, 140, Color(0xFFFF2A85)
    );

    companion object {
        fun fromId(id: String): SpecialAbility = entries.firstOrNull { it.id == id } ?: ENERGY_SHIELD
    }
}

data class LevelElement(
    val x: Float,          // world units (1 unit = cube width ~40dp virtual)
    val y: Float,          // units above ground (0f = floor)
    val width: Float = 1f,
    val height: Float = 1f,
    val obstacleType: ObstacleType? = null,
    val portalType: PortalType? = null,
    val isCrystal: Boolean = false,
    val isRelic: Boolean = false,
    val isCheckpoint: Boolean = false,
    val motionAmp: Float = 0f,
    val motionFreq: Float = 2f,
    val phaseOffset: Float = 0f
)

data class CulturalNote(
    val x: Float,
    val textEn: String,
    val textFa: String
)

data class WorldThemeSpec(
    val worldId: Int,
    val nameEn: String,
    val nameFa: String,
    val subtitleEn: String,
    val subtitleFa: String,
    val skyTop: Color,
    val skyBottom: Color,
    val primaryNeon: Color,
    val secondaryNeon: Color,
    val groundColor: Color,
    val unlockCostCrystals: Int = 0,
    val isIranianLegacy: Boolean = false,
    val isSecretWorld: Boolean = false
)

data class LevelSpec(
    val levelId: String,
    val worldId: Int,
    val levelNumber: Int,
    val nameEn: String,
    val nameFa: String,
    val difficulty: Difficulty,
    val baseSpeed: Float,        // units/sec
    val bpm: Int,
    val lengthUnits: Float,
    val parTimeSec: Float,
    val elements: List<LevelElement>,
    val culturalNotes: List<CulturalNote> = emptyList(),
    val relicBitIndex: Int = -1
)
