package com.example.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioEngine
import com.example.audio.SfxType
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppStrings
import com.example.core.localization.stringsFor
import com.example.data.AchievementEntity
import com.example.data.CustomLevelEntity
import com.example.data.GameRepository
import com.example.data.GraphicsQuality
import com.example.data.LevelProgressEntity
import com.example.data.MissionEntity
import com.example.data.PlayerProfileEntity
import com.example.data.UserSettings
import com.example.game.engine.GameEngine
import com.example.game.levels.LevelGenerator
import com.example.game.levels.LevelValidationResult
import com.example.game.levels.LevelValidator
import com.example.game.model.CosmeticItem
import com.example.game.model.GameMode
import com.example.game.model.LevelElement
import com.example.game.model.LevelSpec
import com.example.game.model.SkinsCatalog
import com.example.game.model.SpecialAbility
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NeonPulseUiState(
    val initialized: Boolean = false,
    val profile: PlayerProfileEntity = PlayerProfileEntity(),
    val settings: UserSettings = UserSettings(),
    val strings: AppStrings = stringsFor(AppLanguage.ENGLISH),
    val levelProgress: Map<String, LevelProgressEntity> = emptyMap(),
    val unlockedCosmetics: Set<String> = emptySet(),
    val achievements: List<AchievementEntity> = emptyList(),
    val missions: List<MissionEntity> = emptyList(),
    val customLevels: List<CustomLevelEntity> = emptyList()
) {
    val equippedSkin: CosmeticItem get() = SkinsCatalog.findById(profile.equippedSkinId)
    val equippedTrail: CosmeticItem get() = SkinsCatalog.findById(profile.equippedTrailId)
    val equippedAbility: SpecialAbility get() = SpecialAbility.fromId(profile.equippedAbilityId)
    val overallPercent: Int
        get() {
            if (levelProgress.isEmpty()) return 0
            val sum = levelProgress.values.sumOf { it.bestPercent }
            return (sum / levelProgress.size.coerceAtLeast(1)).coerceIn(0, 100)
        }
    val completedCount: Int get() = levelProgress.values.count { it.completed }
    val unlockedAchievementsCount: Int get() = achievements.count { it.unlocked }
}

data class ActiveSessionInfo(
    val level: LevelSpec,
    val mode: GameMode,
    val isCustom: Boolean = false
)

class NeonPulseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(application)
    val audioEngine = AudioEngine()
    val gameEngine = GameEngine(audioEngine)

    private val initializedFlow = MutableStateFlow(false)

    val uiState: StateFlow<NeonPulseUiState> = combine(
        initializedFlow,
        repository.profileFlow,
        repository.settingsStore.settingsFlow,
        repository.levelProgressFlow,
        repository.unlockedCosmeticsFlow,
        repository.achievementsFlow,
        repository.missionsFlow,
        repository.customLevelsFlow
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val init = arr[0] as Boolean
        val profile = arr[1] as PlayerProfileEntity
        val settings = arr[2] as UserSettings
        val levels = (arr[3] as List<LevelProgressEntity>).associateBy { it.levelId }
        val cosmetics = arr[4] as Set<String>
        val achievements = arr[5] as List<AchievementEntity>
        val missions = arr[6] as List<MissionEntity>
        val customLevels = arr[7] as List<CustomLevelEntity>

        audioEngine.updateVolumes(
            musicVol = settings.musicVolume,
            sfxVol = settings.sfxVolume,
            muteMusic = settings.musicMuted,
            muteSfx = settings.sfxMuted
        )

        NeonPulseUiState(
            initialized = init,
            profile = profile,
            settings = settings,
            strings = stringsFor(settings.language),
            levelProgress = levels,
            unlockedCosmetics = cosmetics,
            achievements = achievements,
            missions = missions,
            customLevels = customLevels
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NeonPulseUiState()
    )

    private val _activeSession = MutableStateFlow<ActiveSessionInfo?>(null)
    val activeSession: StateFlow<ActiveSessionInfo?> = _activeSession

    private val _lastRunNewRecord = MutableStateFlow(false)
    val lastRunNewRecord: StateFlow<Boolean> = _lastRunNewRecord

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner

    init {
        audioEngine.start()
        audioEngine.setMenuMusic(play = true)
        viewModelScope.launch {
            repository.ensureInitialized()
            initializedFlow.value = true
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun playClick() = audioEngine.playSfx(SfxType.MENU_CLICK)

    fun enterMenuMusic() {
        audioEngine.setMenuMusic(play = true)
    }

    fun startCampaignStage(levelId: String, mode: GameMode) {
        val level = LevelGenerator.findLevel(levelId)
        startLevelSpec(level, mode, isCustom = false)
    }

    fun startEndlessRun() {
        val endlessSeedLevel = LevelGenerator.findLevel("1_1").copy(
            levelId = "endless",
            nameEn = "ENDLESS HORIZON",
            nameFa = "افق بی‌پایان",
            baseSpeed = 9.0f
        )
        startLevelSpec(endlessSeedLevel, GameMode.ENDLESS_RUN, isCustom = false)
    }

    fun startLevelSpec(level: LevelSpec, mode: GameMode, isCustom: Boolean) {
        val st = uiState.value
        val skin = st.equippedSkin
        _lastRunNewRecord.value = false
        _activeSession.value = ActiveSessionInfo(level, mode, isCustom)
        gameEngine.startRun(
            levelSpec = level,
            gameMode = mode,
            ability = st.equippedAbility,
            holdAutoJump = st.settings.holdToAutoJump,
            playerPrimary = skin.primaryColor,
            playerSecondary = skin.secondaryColor
        )
        audioEngine.setWorldMusic(level.worldId, play = true)
    }

    fun switchActiveModeToPractice() {
        val cur = _activeSession.value ?: return
        startLevelSpec(cur.level, GameMode.PRACTICE, cur.isCustom)
    }

    fun recordOutcome(completed: Boolean, deathsInRun: Int) {
        val session = _activeSession.value ?: return
        val t = gameEngine.currentTelemetry(uiState.value.settings.language == AppLanguage.PERSIAN)
        viewModelScope.launch {
            val newRec = repository.recordRunOutcome(
                levelId = session.level.levelId,
                worldId = session.level.worldId,
                levelNumber = session.level.levelNumber,
                mode = session.mode,
                completed = completed,
                progressPercent = t.progressPercent,
                score = t.score,
                elapsedMs = (t.elapsedSec * 1000f).toLong(),
                crystalsEarned = t.crystalsInRun,
                jumps = t.jumpsInRun,
                portals = t.portalsInRun,
                deathsInRun = deathsInRun,
                shieldSaved = false,
                practiceUsed = session.mode == GameMode.PRACTICE,
                collectedRelicBit = t.collectedRelicIndex
            )
            _lastRunNewRecord.value = newRec
        }
    }

    fun onAbilityActivated() {
        gameEngine.activateSpecialAbility()
        viewModelScope.launch { repository.recordAbilityActivation() }
    }

    fun purchaseOrEquipCosmetic(item: CosmeticItem) {
        viewModelScope.launch {
            val res = repository.purchaseCosmetic(item)
            if (res.isSuccess) {
                audioEngine.playSfx(SfxType.LEVEL_UNLOCK)
            } else {
                _statusBanner.value = item.unlockNoteEn ?: uiState.value.strings.insufficientCrystals
            }
        }
    }

    fun unlockOrEquipAbility(ability: SpecialAbility) {
        viewModelScope.launch {
            val res = repository.unlockOrEquipAbility(ability.id, ability.costCrystals)
            if (res.isSuccess) {
                audioEngine.playSfx(SfxType.ABILITY)
            } else {
                _statusBanner.value = uiState.value.strings.insufficientCrystals
            }
        }
    }

    fun unlockWorldEarly(worldId: Int) {
        viewModelScope.launch {
            val res = repository.unlockWorldEarly(worldId)
            if (res.isSuccess) {
                audioEngine.playSfx(SfxType.LEVEL_UNLOCK)
            } else {
                _statusBanner.value = uiState.value.strings.insufficientCrystals
            }
        }
    }

    fun claimMission(missionId: String) {
        viewModelScope.launch {
            val reward = repository.claimMission(missionId)
            if (reward > 0) {
                audioEngine.playSfx(SfxType.ACHIEVEMENT)
            }
        }
    }

    fun updateSettings(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch {
            repository.settingsStore.update(transform)
        }
    }

    // Custom Level Editor serialization
    private val elementListType = Types.newParameterizedType(List::class.java, LevelElement::class.java)
    private val elementsAdapter = repository.moshi.adapter<List<LevelElement>>(elementListType)

    fun validateCustomLevel(spec: LevelSpec): LevelValidationResult = LevelValidator.validateLevel(spec)

    fun saveCustomLevel(id: String, name: String, worldId: Int, bpm: Int, elements: List<LevelElement>): LevelValidationResult {
        val spec = LevelSpec(
            levelId = id,
            worldId = worldId,
            levelNumber = 1,
            nameEn = name,
            nameFa = name,
            difficulty = com.example.game.model.Difficulty.NORMAL,
            baseSpeed = 9.0f,
            bpm = bpm,
            lengthUnits = (elements.maxOfOrNull { it.x } ?: 120f) + 25f,
            parTimeSec = 16f,
            elements = elements
        )
        val validation = LevelValidator.validateLevel(spec)
        if (validation.isValid) {
            val json = elementsAdapter.toJson(elements)
            viewModelScope.launch {
                repository.saveCustomLevel(
                    CustomLevelEntity(
                        id = id,
                        name = name,
                        worldThemeId = worldId,
                        bpm = bpm,
                        speedMultiplier = 1.0f,
                        payloadJson = json,
                        validated = true
                    )
                )
                audioEngine.playSfx(SfxType.LEVEL_UNLOCK)
            }
        }
        return validation
    }

    fun loadCustomLevelSpec(entity: CustomLevelEntity): LevelSpec {
        val els = runCatching { elementsAdapter.fromJson(entity.payloadJson) }.getOrNull().orEmpty()
        return LevelSpec(
            levelId = entity.id,
            worldId = entity.worldThemeId,
            levelNumber = 1,
            nameEn = entity.name,
            nameFa = entity.name,
            difficulty = com.example.game.model.Difficulty.NORMAL,
            baseSpeed = 9.0f * entity.speedMultiplier,
            bpm = entity.bpm,
            lengthUnits = ((els.maxOfOrNull { it.x } ?: 100f) + 25f).coerceAtLeast(80f),
            parTimeSec = 15f,
            elements = els
        )
    }

    fun deleteCustomLevel(id: String) {
        viewModelScope.launch { repository.deleteCustomLevel(id) }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
