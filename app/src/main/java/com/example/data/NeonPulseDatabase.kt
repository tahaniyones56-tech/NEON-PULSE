package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerProfileEntity::class,
        LevelProgressEntity::class,
        UnlockedCosmeticEntity::class,
        AchievementEntity::class,
        MissionEntity::class,
        CustomLevelEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NeonPulseDatabase : RoomDatabase() {
    abstract fun profileDao(): PlayerProfileDao
    abstract fun levelProgressDao(): LevelProgressDao
    abstract fun cosmeticDao(): CosmeticDao
    abstract fun achievementDao(): AchievementDao
    abstract fun missionDao(): MissionDao
    abstract fun customLevelDao(): CustomLevelDao

    companion object {
        @Volatile
        private var INSTANCE: NeonPulseDatabase? = null

        fun getInstance(context: Context): NeonPulseDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NeonPulseDatabase::class.java,
                    "neon_pulse_v1.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
