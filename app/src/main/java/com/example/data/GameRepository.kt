package com.example.data

import android.content.Context
import android.os.SystemClock
import com.example.game.levels.LevelGenerator
import com.example.game.levels.WorldsCatalog
import com.example.game.model.AchievementsMissionsCatalog
import com.example.game.model.CosmeticItem
import com.example.game.model.GameMode
import com.example.game.model.SkinsCatalog
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

class GameRepository(context: Context) {
    private val db = NeonPulseDatabase.getInstance(context)
    private val profileDao = db.profileDao()
    private val levelDao = db.levelProgressDao()
    private val cosmeticDao = db.cosmeticDao()
    private val achievementDao = db.achievementDao()
    private val missionDao = db.missionDao()
    private val customLevelDao = db.customLevelDao()

    val settingsStore = SettingsDataStore(context)

    val moshi: Moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    val profileFlow: Flow<PlayerProfileEntity> = profileDao.observeProfile().map { it ?: PlayerProfileEntity() }
    val levelProgressFlow: Flow<List<LevelProgressEntity>> = levelDao.observeAllProgress()
    val unlockedCosmeticsFlow: Flow<Set<String>> = cosmeticDao.observeUnlocked().map { list -> list.map { it.itemId }.toSet() }
    val achievementsFlow: Flow<List<AchievementEntity>> = achievementDao.observeAll()
    val missionsFlow: Flow<List<MissionEntity>> = missionDao.observeAll()
    val customLevelsFlow: Flow<List<CustomLevelEntity>> = customLevelDao.observeAll()

    suspend fun ensureInitialized() {
        val existingProfile = profileDao.getProfileOnce()
        val profile = existingProfile ?: PlayerProfileEntity().also { profileDao.upsertProfile(it) }

        // Seed default free cosmetics
        val defaultItems = SkinsCatalog.allItems.filter { it.price == 0 }.map {
            UnlockedCosmeticEntity(itemId = it.id, category = it.category.name)
        }
        cosmeticDao.unlockAll(defaultItems)

        // Seed 56 level progress entries
        val levelRows = LevelGenerator.allLevels.map { spec ->
            val unlockedByDefault = (spec.worldId == 1 && spec.levelNumber == 1) ||
                (spec.worldId == 11 && spec.levelNumber == 1)
            LevelProgressEntity(
                levelId = spec.levelId,
                worldId = spec.worldId,
                levelNumber = spec.levelNumber,
                unlocked = unlockedByDefault
            )
        }
        levelDao.insertAllIgnore(levelRows)

        // Seed 30 achievements
        val existingAch = achievementDao.getAllOnce().associateBy { it.achievementId }
        val achRows = AchievementsMissionsCatalog.achievements.map { def ->
            existingAch[def.id] ?: AchievementEntity(
                achievementId = def.id,
                progress = 0,
                target = def.target,
                unlocked = false
            )
        }
        achievementDao.upsertAll(achRows)

        refreshMissionsCycle(profile)
    }

    private suspend fun refreshMissionsCycle(profile: PlayerProfileEntity) {
        val nowMs = System.currentTimeMillis()
        val currentDay = TimeUnit.MILLISECONDS.toDays(nowMs)
        val currentWeek = currentDay / 7L
        val monotonicHours = TimeUnit.MILLISECONDS.toHours(SystemClock.elapsedRealtime())

        // Anti-tamper: only allow advancing day/week forward, never resetting backwards
        val safeDay = maxOf(currentDay, profile.lastMissionDayEpoch)
        val safeWeek = maxOf(currentWeek, profile.lastMissionWeekEpoch)
        val existingMissions = missionDao.getAllOnce().associateBy { it.missionId }
        val updates = mutableListOf<MissionEntity>()

        val dayAdvanced = safeDay > profile.lastMissionDayEpoch
        val weekAdvanced = safeWeek > profile.lastMissionWeekEpoch

        for (t in AchievementsMissionsCatalog.dailyMissions) {
            val prev = existingMissions[t.id]
            if (prev == null || dayAdvanced) {
                updates.add(
                    MissionEntity(
                        missionId = t.id,
                        isWeekly = false,
                        metricType = t.metricType,
                        target = t.target,
                        progress = 0,
                        rewardCrystals = t.rewardCrystals,
                        claimed = false,
                        cycleEpoch = safeDay
                    )
                )
            }
        }
        for (t in AchievementsMissionsCatalog.weeklyMissions) {
            val prev = existingMissions[t.id]
            if (prev == null || weekAdvanced) {
                updates.add(
                    MissionEntity(
                        missionId = t.id,
                        isWeekly = true,
                        metricType = t.metricType,
                        target = t.target,
                        progress = 0,
                        rewardCrystals = t.rewardCrystals,
                        claimed = false,
                        cycleEpoch = safeWeek
                    )
                )
            }
        }

        if (updates.isNotEmpty()) {
            missionDao.upsertAll(updates)
            profileDao.upsertProfile(
                profile.copy(
                    lastMissionDayEpoch = safeDay,
                    lastMissionWeekEpoch = safeWeek,
                    maxMonotonicHours = maxOf(profile.maxMonotonicHours, monotonicHours)
                )
            )
        }
    }

    suspend fun recordRunOutcome(
        levelId: String,
        worldId: Int,
        levelNumber: Int,
        mode: GameMode,
        completed: Boolean,
        progressPercent: Int,
        score: Int,
        elapsedMs: Long,
        crystalsEarned: Int,
        jumps: Int,
        portals: Int,
        deathsInRun: Int,
        shieldSaved: Boolean,
        practiceUsed: Boolean,
        collectedRelicBit: Int
    ): Boolean {
        val profile = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        val levelRow = levelDao.getLevelOnce(levelId) ?: LevelProgressEntity(levelId, worldId, levelNumber, true)

        val isNewRecord = (mode != GameMode.ENDLESS_RUN && score > levelRow.bestScore) ||
            (mode == GameMode.ENDLESS_RUN && score > profile.bestEndlessScore)

        val perfect = completed && deathsInRun == 0 && mode != GameMode.PRACTICE
        val bonusReward = if (completed && !levelRow.completed) 25 else if (completed) 10 else 0
        val totalCrystalsDelta = crystalsEarned + bonusReward

        // Update level progress for campaign levels
        if (mode != GameMode.ENDLESS_RUN && worldId in 1..12) {
            val nextBestTime = when {
                !completed -> levelRow.bestTimeMs
                levelRow.bestTimeMs == 0L -> elapsedMs
                else -> minOf(levelRow.bestTimeMs, elapsedMs)
            }
            levelDao.upsertLevel(
                levelRow.copy(
                    unlocked = true,
                    completed = levelRow.completed || completed,
                    bestPercent = maxOf(levelRow.bestPercent, if (completed) 100 else progressPercent),
                    bestScore = maxOf(levelRow.bestScore, score),
                    bestTimeMs = nextBestTime,
                    attempts = levelRow.attempts + 1,
                    deaths = levelRow.deaths + deathsInRun,
                    crystalsCollected = levelRow.crystalsCollected + crystalsEarned,
                    perfectRun = levelRow.perfectRun || perfect,
                    practiceUses = levelRow.practiceUses + if (practiceUsed) 1 else 0
                )
            )

            // Unlock next level in sequence
            if (completed) {
                val nextId = when {
                    worldId in 1..10 && levelNumber < 5 -> "${worldId}_${levelNumber + 1}"
                    worldId in 1..9 && levelNumber == 5 -> "${worldId + 1}_1"
                    worldId == 11 && levelNumber < 5 -> "11_${levelNumber + 1}"
                    else -> null
                }
                if (nextId != null) {
                    val nextRow = levelDao.getLevelOnce(nextId)
                    if (nextRow != null && !nextRow.unlocked) {
                        levelDao.upsertLevel(nextRow.copy(unlocked = true))
                    }
                }
            }
        }

        // Update relics mask & Secret of Persia unlock
        var nextRelicMask = profile.secretPersiaRelicsMask
        if (collectedRelicBit in 0..4) {
            nextRelicMask = nextRelicMask or (1 shl collectedRelicBit)
            if (nextRelicMask == 0b11111) {
                val secretRow = levelDao.getLevelOnce("12_1")
                if (secretRow != null && !secretRow.unlocked) {
                    levelDao.upsertLevel(secretRow.copy(unlocked = true))
                }
            }
        }

        // Reward Persian Legend skin on completing Secret of Persia
        if (completed && levelId == "12_1") {
            cosmeticDao.unlockItem(UnlockedCosmeticEntity("skin_persian_legend", "SKIN"))
        }

        val updatedProfile = profile.copy(
            crystals = profile.crystals + totalCrystalsDelta,
            totalPlayTimeMs = profile.totalPlayTimeMs + elapsedMs,
            totalJumps = profile.totalJumps + jumps,
            totalAttempts = profile.totalAttempts + 1,
            totalDeaths = profile.totalDeaths + deathsInRun,
            totalCrystalsCollected = profile.totalCrystalsCollected + totalCrystalsDelta,
            perfectRuns = profile.perfectRuns + if (perfect) 1 else 0,
            bestEndlessScore = if (mode == GameMode.ENDLESS_RUN) maxOf(profile.bestEndlessScore, score) else profile.bestEndlessScore,
            bestEndlessTimeSec = if (mode == GameMode.ENDLESS_RUN) maxOf(profile.bestEndlessTimeSec, (elapsedMs / 1000L).toInt()) else profile.bestEndlessTimeSec,
            lastWorldId = if (worldId in 1..12) worldId else profile.lastWorldId,
            lastLevelNumber = if (worldId in 1..12) levelNumber else profile.lastLevelNumber,
            secretPersiaRelicsMask = nextRelicMask
        )
        profileDao.upsertProfile(updatedProfile)

        // Update missions & achievements
        advanceMissions(
            crystalsDelta = totalCrystalsDelta,
            jumpsDelta = jumps,
            stagesClearedDelta = if (completed) 1 else 0,
            portalsDelta = portals,
            endlessRunsDelta = if (mode == GameMode.ENDLESS_RUN) 1 else 0,
            newRecordsDelta = if (isNewRecord) 1 else 0,
            skinsDelta = 0
        )

        evaluateAchievements(
            profile = updatedProfile,
            completed = completed,
            levelId = levelId,
            mode = mode,
            shieldSaved = shieldSaved,
            practiceUsed = practiceUsed,
            portalsDelta = portals
        )

        return isNewRecord
    }

    suspend fun purchaseCosmetic(item: CosmeticItem): Result<Unit> {
        val profile = profileDao.getProfileOnce() ?: return Result.failure(IllegalStateException("Missing profile"))
        val owned = unlockedCosmeticsFlow.first()
        if (owned.contains(item.id)) {
            equipCosmetic(item)
            return Result.success(Unit)
        }
        if (item.id == "skin_persian_legend") {
            return Result.failure(IllegalStateException("Secret of Persia exclusive"))
        }
        if (profile.crystals < item.price) {
            return Result.failure(IllegalStateException("Insufficient crystals"))
        }
        profileDao.upsertProfile(profile.copy(crystals = profile.crystals - item.price))
        cosmeticDao.unlockItem(UnlockedCosmeticEntity(item.id, item.category.name))
        equipCosmetic(item)
        advanceMissions(0, 0, 0, 0, 0, 0, skinsDelta = 1)
        evaluateAchievements(profile.copy(crystals = profile.crystals - item.price), false, "", GameMode.CLASSIC, false, false, 0)
        return Result.success(Unit)
    }

    suspend fun equipCosmetic(item: CosmeticItem) {
        val profile = profileDao.getProfileOnce() ?: return
        val next = when (item.category) {
            com.example.game.model.CosmeticCategory.SKIN -> profile.copy(equippedSkinId = item.id)
            com.example.game.model.CosmeticCategory.TRAIL -> profile.copy(equippedTrailId = item.id)
            com.example.game.model.CosmeticCategory.JUMP -> profile.copy(equippedJumpEffectId = item.id)
            com.example.game.model.CosmeticCategory.DEATH -> profile.copy(equippedDeathEffectId = item.id)
            com.example.game.model.CosmeticCategory.VICTORY -> profile.copy(equippedVictoryEffectId = item.id)
            com.example.game.model.CosmeticCategory.COLOR_THEME -> profile.copy(equippedColorThemeId = item.id)
            com.example.game.model.CosmeticCategory.ANIMATION -> profile.copy(equippedAnimationId = item.id)
            com.example.game.model.CosmeticCategory.BACKGROUND -> profile.copy(equippedBgThemeId = item.id)
        }
        profileDao.upsertProfile(next)
    }

    suspend fun unlockOrEquipAbility(abilityId: String, cost: Int): Result<Unit> {
        val profile = profileDao.getProfileOnce() ?: return Result.failure(IllegalStateException("Missing profile"))
        val key = "ability_unlock_$abilityId"
        val owned = unlockedCosmeticsFlow.first()
        if (cost == 0 || owned.contains(key)) {
            profileDao.upsertProfile(profile.copy(equippedAbilityId = abilityId))
            return Result.success(Unit)
        }
        if (profile.crystals < cost) return Result.failure(IllegalStateException("Insufficient crystals"))
        profileDao.upsertProfile(profile.copy(crystals = profile.crystals - cost, equippedAbilityId = abilityId))
        cosmeticDao.unlockItem(UnlockedCosmeticEntity(key, "ABILITY"))
        return Result.success(Unit)
    }

    suspend fun unlockWorldEarly(worldId: Int): Result<Unit> {
        val world = WorldsCatalog.worldFor(worldId)
        val profile = profileDao.getProfileOnce() ?: return Result.failure(IllegalStateException("Missing profile"))
        if (profile.crystals < world.unlockCostCrystals) {
            return Result.failure(IllegalStateException("Insufficient crystals"))
        }
        profileDao.upsertProfile(profile.copy(crystals = profile.crystals - world.unlockCostCrystals))
        val firstLevelId = "${worldId}_1"
        val row = levelDao.getLevelOnce(firstLevelId) ?: LevelProgressEntity(firstLevelId, worldId, 1, true)
        levelDao.upsertLevel(row.copy(unlocked = true))
        return Result.success(Unit)
    }

    suspend fun claimMission(missionId: String): Int {
        val missions = missionDao.getAllOnce()
        val m = missions.firstOrNull { it.missionId == missionId } ?: return 0
        if (m.claimed || m.progress < m.target) return 0
        missionDao.upsertAll(listOf(m.copy(claimed = true)))
        val profile = profileDao.getProfileOnce() ?: return 0
        profileDao.upsertProfile(
            profile.copy(
                crystals = profile.crystals + m.rewardCrystals,
                totalCrystalsCollected = profile.totalCrystalsCollected + m.rewardCrystals
            )
        )
        return m.rewardCrystals
    }

    suspend fun saveCustomLevel(entity: CustomLevelEntity) {
        customLevelDao.upsert(entity)
        val list = achievementDao.getAllOnce().toMutableList()
        val idx = list.indexOfFirst { it.achievementId == "ach_editor_creator" }
        if (idx >= 0 && !list[idx].unlocked) {
            list[idx] = list[idx].copy(progress = 1, unlocked = true, unlockedAtMs = System.currentTimeMillis())
            achievementDao.upsertAll(list)
        }
    }

    suspend fun deleteCustomLevel(id: String) = customLevelDao.deleteById(id)

    suspend fun recordAbilityActivation() {
        val list = achievementDao.getAllOnce().toMutableList()
        val idx = list.indexOfFirst { it.achievementId == "ach_ability_adept" }
        if (idx >= 0) {
            val cur = list[idx]
            val next = (cur.progress + 1).coerceAtMost(cur.target)
            list[idx] = cur.copy(progress = next, unlocked = cur.unlocked || next >= cur.target)
            achievementDao.upsertAll(list)
        }
    }

    private suspend fun advanceMissions(
        crystalsDelta: Int,
        jumpsDelta: Int,
        stagesClearedDelta: Int,
        portalsDelta: Int,
        endlessRunsDelta: Int,
        newRecordsDelta: Int,
        skinsDelta: Int
    ) {
        val current = missionDao.getAllOnce()
        val updated = current.map { m ->
            if (m.claimed) m
            else {
                val inc = when (m.metricType) {
                    "CRYSTALS" -> crystalsDelta
                    "JUMPS" -> jumpsDelta
                    "STAGES_CLEARED" -> stagesClearedDelta
                    "PORTALS" -> portalsDelta
                    "ENDLESS_RUNS" -> endlessRunsDelta
                    "NEW_RECORDS" -> newRecordsDelta
                    "SKINS_UNLOCKED" -> skinsDelta
                    else -> 0
                }
                m.copy(progress = (m.progress + inc).coerceAtMost(m.target))
            }
        }
        missionDao.upsertAll(updated)
    }

    private suspend fun evaluateAchievements(
        profile: PlayerProfileEntity,
        completed: Boolean,
        levelId: String,
        mode: GameMode,
        shieldSaved: Boolean,
        practiceUsed: Boolean,
        portalsDelta: Int
    ) {
        val allLevels = levelDao.observeAllProgress().first()
        val completedCount = allLevels.count { it.completed }
        val completedWorlds = allLevels.filter { it.completed }.map { it.worldId }.distinct().count()
        val ownedSkins = unlockedCosmeticsFlow.first().count { it.startsWith("skin_") }
        val relicCount = Integer.bitCount(profile.secretPersiaRelicsMask)

        val current = achievementDao.getAllOnce()
        var bonusCrystals = 0
        val updated = current.map { a ->
            val nextProg = when (a.achievementId) {
                "ach_first_jump" -> if (profile.totalJumps >= 1) 1 else 0
                "ach_first_victory" -> if (completedCount >= 1) 1 else 0
                "ach_perfect_run" -> if (profile.perfectRuns >= 1) 1 else 0
                "ach_crystal_hunter", "ach_crystal_tycoon" -> profile.totalCrystalsCollected.toInt()
                "ach_master_jumper", "ach_1000_jumps" -> profile.totalJumps.toInt()
                "ach_speed_demon" -> if (completed && mode == GameMode.TIME_ATTACK) 1 else a.progress
                "ach_endless_survivor", "ach_endless_legend" -> profile.bestEndlessScore
                "ach_portal_master" -> a.progress + portalsDelta
                "ach_world_explorer", "ach_all_worlds" -> completedWorlds
                "ach_skin_collector", "ach_skin_master" -> ownedSkins
                "ach_no_failure" -> profile.perfectRuns
                "ach_perfect_timing" -> if (completed && mode == GameMode.PRECISION) 1 else a.progress
                "ach_100_attempts" -> profile.totalAttempts.toInt()
                "ach_practice_scholar" -> a.progress + if (practiceUsed) 1 else 0
                "ach_shield_saver" -> if (shieldSaved) 1 else a.progress
                "ach_challenger" -> if (completed && mode == GameMode.CHALLENGE) 1 else a.progress
                "ach_isfahan_visitor" -> if (allLevels.any { it.levelId == "11_1" && it.completed }) 1 else 0
                "ach_bridge_runner" -> if (allLevels.any { it.levelId == "11_2" && it.completed }) 1 else 0
                "ach_persepolis_hero" -> if (allLevels.any { it.levelId == "11_3" && it.completed }) 1 else 0
                "ach_garden_keeper" -> if (allLevels.any { it.levelId == "11_4" && it.completed }) 1 else 0
                "ach_persian_relics" -> relicCount
                "ach_secret_persia" -> if (allLevels.any { it.levelId == "12_1" && it.completed }) 1 else 0
                "ach_ultimate_player" -> completedCount
                else -> a.progress
            }.coerceAtMost(a.target)

            val nowUnlocked = a.unlocked || (nextProg >= a.target)
            if (nowUnlocked && !a.unlocked) {
                val def = AchievementsMissionsCatalog.achievements.firstOrNull { it.id == a.achievementId }
                bonusCrystals += def?.rewardCrystals ?: 0
            }
            a.copy(
                progress = nextProg,
                unlocked = nowUnlocked,
                unlockedAtMs = if (nowUnlocked && a.unlockedAtMs == 0L) System.currentTimeMillis() else a.unlockedAtMs
            )
        }
        achievementDao.upsertAll(updated)
        if (bonusCrystals > 0) {
            val latest = profileDao.getProfileOnce() ?: profile
            profileDao.upsertProfile(latest.copy(crystals = latest.crystals + bonusCrystals))
        }
    }
}
