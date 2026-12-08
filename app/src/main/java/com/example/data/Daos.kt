package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerProfileDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)
}

@Dao
interface LevelProgressDao {
    @Query("SELECT * FROM level_progress ORDER BY worldId ASC, levelNumber ASC")
    fun observeAllProgress(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE levelId = :levelId")
    suspend fun getLevelOnce(levelId: String): LevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevel(progress: LevelProgressEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<LevelProgressEntity>)
}

@Dao
interface CosmeticDao {
    @Query("SELECT * FROM unlocked_cosmetics")
    fun observeUnlocked(): Flow<List<UnlockedCosmeticEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun unlockItem(item: UnlockedCosmeticEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun unlockAll(items: List<UnlockedCosmeticEntity>)
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements")
    fun observeAll(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAllOnce(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<AchievementEntity>)
}

@Dao
interface MissionDao {
    @Query("SELECT * FROM missions ORDER BY isWeekly ASC, missionId ASC")
    fun observeAll(): Flow<List<MissionEntity>>

    @Query("SELECT * FROM missions")
    suspend fun getAllOnce(): List<MissionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MissionEntity>)
}

@Dao
interface CustomLevelDao {
    @Query("SELECT * FROM custom_levels ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<CustomLevelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(level: CustomLevelEntity)

    @Query("DELETE FROM custom_levels WHERE id = :id")
    suspend fun deleteById(id: String)
}
