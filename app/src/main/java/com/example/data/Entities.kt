package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val schemaVersion: Int = 1,
    val crystals: Int = 120,
    val equippedSkinId: String = "skin_neon_blue",
    val equippedTrailId: String = "trail_cyan_stream",
    val equippedJumpEffectId: String = "jump_pulse_ring",
    val equippedDeathEffectId: String = "death_neon_shatter",
    val equippedVictoryEffectId: String = "victory_star_nova",
    val equippedColorThemeId: String = "theme_cyber_cyan",
    val equippedAnimationId: String = "anim_gyro_spin",
    val equippedBgThemeId: String = "bg_default_world",
    val equippedAbilityId: String = "ability_shield",
    val totalPlayTimeMs: Long = 0L,
    val totalJumps: Long = 0L,
    val totalAttempts: Long = 0L,
    val totalDeaths: Long = 0L,
    val totalCrystalsCollected: Long = 0L,
    val perfectRuns: Int = 0,
    val bestEndlessScore: Int = 0,
    val bestEndlessTimeSec: Int = 0,
    val lastWorldId: Int = 1,
    val lastLevelNumber: Int = 1,
    val lastMissionDayEpoch: Long = 0L,
    val lastMissionWeekEpoch: Long = 0L,
    val maxMonotonicHours: Long = 0L,
    val secretPersiaRelicsMask: Int = 0
)

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelId: String,
    val worldId: Int,
    val levelNumber: Int,
    val unlocked: Boolean,
    val completed: Boolean = false,
    val bestPercent: Int = 0,
    val bestScore: Int = 0,
    val bestTimeMs: Long = 0L,
    val attempts: Int = 0,
    val deaths: Int = 0,
    val crystalsCollected: Int = 0,
    val perfectRun: Boolean = false,
    val practiceUses: Int = 0
)

@Entity(tableName = "unlocked_cosmetics")
data class UnlockedCosmeticEntity(
    @PrimaryKey val itemId: String,
    val category: String,
    val unlockedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val achievementId: String,
    val progress: Int = 0,
    val target: Int = 1,
    val unlocked: Boolean = false,
    val unlockedAtMs: Long = 0L
)

@Entity(tableName = "missions")
data class MissionEntity(
    @PrimaryKey val missionId: String,
    val isWeekly: Boolean,
    val metricType: String,
    val target: Int,
    val progress: Int = 0,
    val rewardCrystals: Int,
    val claimed: Boolean = false,
    val cycleEpoch: Long = 0L
)

@Entity(tableName = "custom_levels")
data class CustomLevelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val worldThemeId: Int,
    val bpm: Int,
    val speedMultiplier: Float,
    val payloadJson: String,
    val validated: Boolean,
    val createdAtMs: Long = System.currentTimeMillis()
)
