package com.example.game.engine

import androidx.compose.ui.graphics.Color
import com.example.audio.AudioEngine
import com.example.audio.SfxType
import com.example.game.model.Difficulty
import com.example.game.model.GameMode
import com.example.game.model.LevelElement
import com.example.game.model.LevelSpec
import com.example.game.model.ObstacleType
import com.example.game.model.PortalType
import com.example.game.model.SpecialAbility
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class RunPhase {
    PLAYING,
    PAUSED,
    CRASHED,
    VICTORY
}

data class TrailSample(
    val x: Float,
    val y: Float,
    val size: Float,
    val alpha: Float
)

data class RunTelemetry(
    val phase: RunPhase = RunPhase.PLAYING,
    val progressPercent: Int = 0,
    val elapsedSec: Float = 0f,
    val score: Int = 0,
    val crystalsInRun: Int = 0,
    val jumpsInRun: Int = 0,
    val portalsInRun: Int = 0,
    val attemptsInLevel: Int = 1,
    val isFlightMode: Boolean = false,
    val isReverseGravity: Boolean = false,
    val activeAbility: SpecialAbility = SpecialAbility.ENERGY_SHIELD,
    val abilityActiveRemaining: Float = 0f,
    val abilityCooldownRemaining: Float = 0f,
    val shieldReady: Boolean = false,
    val activeCulturalNoteEn: String? = null,
    val activeCulturalNoteFa: String? = null,
    val checkpointSavedFlash: Float = 0f,
    val collectedRelicIndex: Int = -1
)

class GameEngine(private val audioEngine: AudioEngine) {
    companion object {
        const val FIXED_DT = 1f / 120f
        const val GRAVITY = -42f
        const val JUMP_VEL = 14.8f
        const val FLIGHT_THRUST = 38f
        const val CEILING_Y = 8.6f
    }

    var level: LevelSpec = LevelSpec(
        levelId = "1_1", worldId = 1, levelNumber = 1,
        nameEn = "Bootstrap", nameFa = "آغاز", difficulty = Difficulty.EASY,
        baseSpeed = 8.5f, bpm = 128, lengthUnits = 160f, parTimeSec = 18f, elements = emptyList()
    )
        private set

    var mode: GameMode = GameMode.CLASSIC
        private set

    // Player physics state
    var playerX = 0f
        private set
    var playerY = 0f
        private set
    var playerVy = 0f
        private set
    var playerRotationDeg = 0f
        private set
    var playerScale = 1.0f
        private set
    var isGrounded = true
        private set
    var gravityDir = 1f // 1 = normal down, -1 = reversed up
        private set
    var speedMultiplier = 1.0f
        private set
    var isFlightMode = false
        private set
    var dimensionInvert = false
        private set

    // Camera state
    var cameraX = 0f
        private set
    var cameraY = 0f
        private set
    var cameraShake = 0f
        private set
    var cameraZoom = 1.0f
        private set

    // Timing & input
    private var accumulator = 0f
    var worldTime = 0f
        private set
    var elapsedPlaySec = 0f
        private set
    private var isTouchHeld = false
    private var jumpBufferTimer = 0f
    private var coyoteTimer = 0f
    private var invulnTimer = 0f
    private var holdToAutoJump = true

    // Abilities
    var equippedAbility: SpecialAbility = SpecialAbility.ENERGY_SHIELD
        private set
    private var abilityActiveTimer = 0f
    private var abilityCooldownTimer = 0f
    private var shieldUp = false
    private var doubleJumpAvailable = false
    private var timeControlFactor = 1.0f

    // Collections & elements
    private val runtimeElements = mutableListOf<LevelElement>()
    private val collectedCrystalIndices = HashSet<Int>()
    private val triggeredPortalIndices = HashSet<Int>()
    private val fallingOffsets = HashMap<Int, Float>()
    private val endlessGenerator = EndlessGenerator()

    // Practice checkpoint
    private var checkpointX = 0f
    private var checkpointY = 0f
    private var checkpointGravityDir = 1f
    private var checkpointFlight = false
    private var checkpointScale = 1.0f
    private var checkpointSpeed = 1.0f
    private var checkpointFlashTimer = 0f

    // Run stats & trail
    var phase: RunPhase = RunPhase.PLAYING
        private set
    private var attempts = 1
    private var deathsInLevel = 0
    private var crystalsInRun = 0
    private var jumpsInRun = 0
    private var portalsInRun = 0
    private var shieldSavesInRun = 0
    private var relicCollectedInRun = -1

    val particlePool = ParticlePool(180)
    val trailSamples = ArrayDeque<TrailSample>(24)
    private var trailSampleTimer = 0f

    var primaryColor: Color = Color(0xFF00F0FF)
    var secondaryColor: Color = Color(0xFFFF2A85)

    fun startRun(
        levelSpec: LevelSpec,
        gameMode: GameMode,
        ability: SpecialAbility,
        holdAutoJump: Boolean,
        playerPrimary: Color,
        playerSecondary: Color,
        keepAttemptCounter: Boolean = false
    ) {
        this.level = levelSpec
        this.mode = gameMode
        this.equippedAbility = ability
        this.holdToAutoJump = holdAutoJump
        this.primaryColor = playerPrimary
        this.secondaryColor = playerSecondary

        if (!keepAttemptCounter) {
            attempts = 1
            deathsInLevel = 0
        }
        resetToStart(clearCheckpoint = true)
    }

    fun retryFromCrash(useCheckpoint: Boolean) {
        attempts++
        if (useCheckpoint && mode == GameMode.PRACTICE && checkpointX > 1f) {
            respawnAtCheckpoint()
        } else {
            resetToStart(clearCheckpoint = false)
        }
    }

    private fun resetToStart(clearCheckpoint: Boolean) {
        phase = RunPhase.PLAYING
        playerX = 0f
        playerY = if (mode == GameMode.CHALLENGE && level.levelNumber % 2 == 0) CEILING_Y - 1f else 0f
        playerVy = 0f
        playerRotationDeg = 0f
        playerScale = if (mode == GameMode.CHALLENGE && level.levelNumber % 3 == 0) 0.72f else 1.0f
        gravityDir = if (mode == GameMode.CHALLENGE && level.levelNumber % 2 == 0) -1f else 1f
        speedMultiplier = when (mode) {
            GameMode.TIME_ATTACK -> 1.22f
            GameMode.PRECISION -> 1.08f
            GameMode.CHALLENGE -> 1.12f
            else -> 1.0f
        }
        isFlightMode = false
        dimensionInvert = false
        isGrounded = true
        accumulator = 0f
        worldTime = 0f
        elapsedPlaySec = 0f
        jumpBufferTimer = 0f
        coyoteTimer = 0f
        invulnTimer = 0f
        abilityActiveTimer = 0f
        abilityCooldownTimer = 0f
        shieldUp = false
        doubleJumpAvailable = false
        timeControlFactor = 1.0f
        crystalsInRun = 0
        jumpsInRun = 0
        portalsInRun = 0
        shieldSavesInRun = 0
        relicCollectedInRun = -1
        cameraX = 0f
        cameraY = 0f
        cameraShake = 0f
        cameraZoom = 1.0f

        collectedCrystalIndices.clear()
        triggeredPortalIndices.clear()
        fallingOffsets.clear()
        particlePool.clear()
        trailSamples.clear()

        runtimeElements.clear()
        if (mode == GameMode.ENDLESS_RUN) {
            endlessGenerator.reset()
            endlessGenerator.generateUpTo(50f, runtimeElements)
        } else {
            runtimeElements.addAll(level.elements)
        }

        if (clearCheckpoint) {
            checkpointX = 0f
            checkpointY = playerY
            checkpointGravityDir = gravityDir
            checkpointFlight = false
            checkpointScale = playerScale
            checkpointSpeed = speedMultiplier
        }
    }

    private fun respawnAtCheckpoint() {
        phase = RunPhase.PLAYING
        playerX = checkpointX
        playerY = checkpointY
        playerVy = 0f
        playerRotationDeg = 0f
        gravityDir = checkpointGravityDir
        isFlightMode = checkpointFlight
        playerScale = checkpointScale
        speedMultiplier = checkpointSpeed
        isGrounded = true
        invulnTimer = 0.6f
        cameraShake = 0f
        fallingOffsets.clear()
        particlePool.clear()
        trailSamples.clear()
    }

    fun dropCheckpoint() {
        if (mode != GameMode.PRACTICE || phase != RunPhase.PLAYING) return
        checkpointX = playerX
        checkpointY = playerY
        checkpointGravityDir = gravityDir
        checkpointFlight = isFlightMode
        checkpointScale = playerScale
        checkpointSpeed = speedMultiplier
        checkpointFlashTimer = 1.4f
        audioEngine.playSfx(SfxType.LEVEL_UNLOCK)
        repeat(10) {
            particlePool.spawn(
                playerX, playerY + 0.5f,
                (it - 5) * 1.4f, 4.5f, 6f, 0.55f, Color(0xFF22FF88)
            )
        }
    }

    fun onTouchDown() {
        isTouchHeld = true
        if (phase != RunPhase.PLAYING) return
        if (!isFlightMode) {
            val coyoteLimit = if (mode == GameMode.PRECISION) 0.02f else 0.085f
            if (isGrounded || coyoteTimer > 0f) {
                executeJump()
            } else if (equippedAbility == SpecialAbility.DOUBLE_JUMP && doubleJumpAvailable) {
                doubleJumpAvailable = false
                abilityCooldownTimer = equippedAbility.cooldownSec
                executeJump(isDouble = true)
            } else {
                jumpBufferTimer = 0.13f
            }
        }
    }

    fun onTouchUp() {
        isTouchHeld = false
    }

    fun activateSpecialAbility() {
        if (phase != RunPhase.PLAYING) return
        if (abilityCooldownTimer > 0f || abilityActiveTimer > 0f) return
        when (equippedAbility) {
            SpecialAbility.ENERGY_SHIELD -> {
                shieldUp = true
                abilityActiveTimer = equippedAbility.durationSec
                abilityCooldownTimer = equippedAbility.cooldownSec
            }
            SpecialAbility.TIME_CONTROL -> {
                timeControlFactor = 0.58f
                abilityActiveTimer = equippedAbility.durationSec
                abilityCooldownTimer = equippedAbility.cooldownSec
            }
            SpecialAbility.DOUBLE_JUMP -> {
                if (!isGrounded) {
                    executeJump(isDouble = true)
                    abilityCooldownTimer = equippedAbility.cooldownSec
                } else {
                    doubleJumpAvailable = true
                    abilityCooldownTimer = equippedAbility.cooldownSec
                }
            }
            SpecialAbility.PHASE_SHIFT -> {
                abilityActiveTimer = equippedAbility.durationSec
                abilityCooldownTimer = equippedAbility.cooldownSec
            }
            SpecialAbility.MAGNETIC_PULSE -> {
                abilityActiveTimer = equippedAbility.durationSec
                abilityCooldownTimer = equippedAbility.cooldownSec
            }
            SpecialAbility.ENERGY_DASH -> {
                abilityActiveTimer = equippedAbility.durationSec
                abilityCooldownTimer = equippedAbility.cooldownSec
                playerVy = 0f
            }
        }
        audioEngine.playSfx(SfxType.ABILITY)
        repeat(14) { i ->
            val a = (i / 14f) * 2f * PI.toFloat()
            particlePool.spawn(
                playerX, playerY + 0.5f,
                cos(a) * 6f, sin(a) * 6f, 6f, 0.45f, equippedAbility.color
            )
        }
    }

    private fun executeJump(isDouble: Boolean = false) {
        playerVy = JUMP_VEL * gravityDir * (if (playerScale < 0.9f) 0.92f else 1f)
        isGrounded = false
        coyoteTimer = 0f
        jumpBufferTimer = 0f
        jumpsInRun++
        audioEngine.playSfx(SfxType.JUMP)
        val burstColor = if (isDouble) Color(0xFF22FF88) else primaryColor
        repeat(8) { idx ->
            particlePool.spawn(
                playerX - 0.2f + idx * 0.06f,
                playerY + (if (gravityDir > 0f) 0.05f else playerScale),
                -2.5f + idx * 0.4f,
                -gravityDir * (2.5f + (idx % 3)),
                5f,
                0.35f,
                burstColor
            )
        }
    }

    fun setPaused(paused: Boolean) {
        if (paused && phase == RunPhase.PLAYING) {
            phase = RunPhase.PAUSED
            isTouchHeld = false
        } else if (!paused && phase == RunPhase.PAUSED) {
            phase = RunPhase.PLAYING
        }
    }

    fun stepFrame(
        frameDeltaSec: Float,
        particleCap: Int,
        screenShakeAllowed: Boolean,
        onCrash: () -> Unit,
        onVictory: () -> Unit
    ) {
        val clampedDelta = frameDeltaSec.coerceIn(0f, 0.05f)
        if (cameraShake > 0f) {
            cameraShake = (cameraShake - clampedDelta * 3.8f).coerceAtLeast(0f)
        }
        if (checkpointFlashTimer > 0f) {
            checkpointFlashTimer = (checkpointFlashTimer - clampedDelta).coerceAtLeast(0f)
        }

        particlePool.update(clampedDelta, particleCap)

        if (phase != RunPhase.PLAYING) return

        accumulator += clampedDelta
        while (accumulator >= FIXED_DT) {
            accumulator -= FIXED_DT
            val diedOrWon = stepPhysics(FIXED_DT, screenShakeAllowed, onCrash, onVictory)
            if (diedOrWon) break
        }

        // Smooth camera follow with generous lookahead
        val targetCamX = playerX + 5.2f
        cameraX += (targetCamX - cameraX) * (clampedDelta * 12f).coerceAtMost(1f)
        val targetCamY = (playerY - 1.2f).coerceIn(0f, 4.5f)
        cameraY += (targetCamY - cameraY) * (clampedDelta * 6f).coerceAtMost(1f)
        val targetZoom = when {
            isFlightMode -> 0.94f
            speedMultiplier > 1.25f -> 0.96f
            else -> 1.0f
        }
        cameraZoom += (targetZoom - cameraZoom) * (clampedDelta * 4f).coerceAtMost(1f)
    }

    private fun stepPhysics(
        dt: Float,
        screenShakeAllowed: Boolean,
        onCrash: () -> Unit,
        onVictory: () -> Unit
    ): Boolean {
        val simScale = if (abilityActiveTimer > 0f && equippedAbility == SpecialAbility.TIME_CONTROL) {
            timeControlFactor
        } else {
            1.0f
        }
        val effDt = dt * simScale
        worldTime += effDt
        elapsedPlaySec += dt

        if (invulnTimer > 0f) invulnTimer = (invulnTimer - dt).coerceAtLeast(0f)
        if (jumpBufferTimer > 0f) jumpBufferTimer = (jumpBufferTimer - dt).coerceAtLeast(0f)
        if (coyoteTimer > 0f) coyoteTimer = (coyoteTimer - dt).coerceAtLeast(0f)
        if (abilityCooldownTimer > 0f) abilityCooldownTimer = (abilityCooldownTimer - dt).coerceAtLeast(0f)
        if (abilityActiveTimer > 0f) {
            abilityActiveTimer = (abilityActiveTimer - dt).coerceAtLeast(0f)
            if (abilityActiveTimer == 0f) {
                shieldUp = false
                timeControlFactor = 1.0f
            }
        }

        // Endless chunk streaming + difficulty scaling
        if (mode == GameMode.ENDLESS_RUN) {
            endlessGenerator.generateUpTo(playerX + 45f, runtimeElements)
            speedMultiplier = (1.0f + (playerX / 650f)).coerceAtMost(1.65f)
        }

        // Dash boost
        val dashFactor = if (abilityActiveTimer > 0f && equippedAbility == SpecialAbility.ENERGY_DASH) 1.85f else 1.0f
        val vx = level.baseSpeed * speedMultiplier * dashFactor
        playerX += vx * effDt

        // Vertical motion
        if (abilityActiveTimer > 0f && equippedAbility == SpecialAbility.ENERGY_DASH) {
            playerVy = 0f
        } else if (isFlightMode) {
            val accel = if (isTouchHeld) FLIGHT_THRUST * gravityDir else -FLIGHT_THRUST * 0.72f * gravityDir
            playerVy = (playerVy + accel * effDt).coerceIn(-11f, 11f)
            playerY += playerVy * effDt
            playerRotationDeg = (-playerVy * 2.2f).coerceIn(-28f, 28f)
        } else {
            playerVy += GRAVITY * gravityDir * effDt
            playerY += playerVy * effDt
            if (!isGrounded) {
                playerRotationDeg += 340f * gravityDir * effDt
            } else {
                // Snap cube cleanly to nearest 90 degrees on ground
                val nearest = kotlin.math.round(playerRotationDeg / 90f) * 90f
                playerRotationDeg += (nearest - playerRotationDeg) * 0.35f
            }
        }

        // Trail recording
        trailSampleTimer += dt
        if (trailSampleTimer >= 0.025f) {
            trailSampleTimer = 0f
            if (trailSamples.size >= 22) trailSamples.removeFirst()
            trailSamples.addLast(TrailSample(playerX, playerY + playerScale * 0.5f, playerScale, 0.9f))
        }

        // Ground & ceiling containment
        val wasGrounded = isGrounded
        isGrounded = false
        if (gravityDir > 0f) {
            if (playerY <= 0f) {
                playerY = 0f
                if (playerVy < 0f) playerVy = 0f
                isGrounded = true
                if (!wasGrounded && !isFlightMode) audioEngine.playSfx(SfxType.LAND)
            } else if (playerY + playerScale >= CEILING_Y) {
                playerY = CEILING_Y - playerScale
                if (playerVy > 0f) playerVy = 0f
            }
        } else {
            if (playerY + playerScale >= CEILING_Y) {
                playerY = CEILING_Y - playerScale
                if (playerVy > 0f) playerVy = 0f
                isGrounded = true
                if (!wasGrounded && !isFlightMode) audioEngine.playSfx(SfxType.LAND)
            } else if (playerY <= 0f) {
                playerY = 0f
                if (playerVy < 0f) playerVy = 0f
            }
        }

        // Check platforms & obstacles
        val hitInset = if (mode == GameMode.PRECISION) 0.12f else 0.22f
        val pLeft = playerX - playerScale * (0.5f - hitInset * 0.5f)
        val pRight = playerX + playerScale * (0.5f - hitInset * 0.5f)
        val pBottom = playerY + playerScale * (hitInset * 0.4f)
        val pTop = playerY + playerScale * (1f - hitInset * 0.4f)

        val magnetActive = abilityActiveTimer > 0f && equippedAbility == SpecialAbility.MAGNETIC_PULSE
        val phaseActive = (abilityActiveTimer > 0f && (equippedAbility == SpecialAbility.PHASE_SHIFT || equippedAbility == SpecialAbility.ENERGY_DASH)) || invulnTimer > 0f

        for (idx in runtimeElements.indices) {
            val el = runtimeElements[idx]
            if (abs(el.x - playerX) > 22f) continue

            // Crystals & Relics
            if (el.isCrystal || el.isRelic) {
                if (collectedCrystalIndices.contains(idx)) continue
                val dist = hypot(el.x - playerX, el.y - (playerY + playerScale * 0.5f))
                val collectRadius = if (magnetActive) 6.5f else (playerScale * 0.85f)
                if (dist <= collectRadius) {
                    collectedCrystalIndices.add(idx)
                    crystalsInRun += if (el.isRelic) 10 else 1
                    if (el.isRelic && level.relicBitIndex >= 0) {
                        relicCollectedInRun = level.relicBitIndex
                    }
                    audioEngine.playSfx(SfxType.CRYSTAL)
                    repeat(8) { p ->
                        particlePool.spawn(
                            el.x, el.y,
                            cos(p * 0.8f) * 4f, sin(p * 0.8f) * 4f,
                            5f, 0.35f, if (el.isRelic) Color(0xFFF4C430) else Color(0xFF00F0FF)
                        )
                    }
                }
                continue
            }

            // Portals
            val portal = el.portalType
            if (portal != null) {
                if (!triggeredPortalIndices.contains(idx)) {
                    val hLeft = el.x - el.width * 0.5f
                    val hRight = el.x + el.width * 0.5f
                    val hBottom = el.y
                    val hTop = el.y + el.height
                    if (pRight >= hLeft && pLeft <= hRight && pTop >= hBottom && pBottom <= hTop) {
                        triggeredPortalIndices.add(idx)
                        applyPortal(portal)
                    }
                }
                continue
            }

            // Obstacles & Platforms
            val obs = el.obstacleType ?: continue
            val (ox, oy) = dynamicObstaclePos(idx, el, worldTime, playerX)

            if (obs == ObstacleType.DISAPPEARING_PLATFORM) {
                val cycle = (worldTime + el.phaseOffset) % 2.8f
                if (cycle > 2.1f) continue // vanished briefly
            }

            val oLeft = ox - el.width * 0.5f
            val oRight = ox + el.width * 0.5f
            val oBottom = oy
            val oTop = oy + el.height

            if (obs.isPlatform) {
                if (pRight > oLeft && pLeft < oRight) {
                    if (gravityDir > 0f && playerVy <= 0f && playerY >= oTop - 0.42f && playerY <= oTop + 0.12f) {
                        playerY = oTop
                        playerVy = 0f
                        isGrounded = true
                    } else if (gravityDir < 0f && playerVy >= 0f && (playerY + playerScale) <= oBottom + 0.42f && (playerY + playerScale) >= oBottom - 0.12f) {
                        playerY = oBottom - playerScale
                        playerVy = 0f
                        isGrounded = true
                    }
                }
                continue
            }

            // Environmental fields (non-lethal)
            if (!obs.isDeadly) {
                if (pRight > oLeft && pLeft < oRight && pTop > oBottom && pBottom < oTop) {
                    when (obs) {
                        ObstacleType.MAGNETIC_FIELD -> playerVy += 18f * gravityDir * effDt
                        ObstacleType.GRAVITY_TRAP -> playerVy = 11f * gravityDir
                        ObstacleType.TIME_GATE -> speedMultiplier = 0.85f
                        ObstacleType.SPEED_TRAP -> speedMultiplier = 1.25f
                        else -> Unit
                    }
                }
                continue
            }

            // Deadly obstacle hitbox (forgiving inner shrink)
            val shrinkX = if (obs == ObstacleType.ENERGY_SPIKE || obs == ObstacleType.ROTATING_BLADE) 0.22f else 0.10f
            val shrinkY = if (obs == ObstacleType.ENERGY_SPIKE) 0.24f else 0.10f
            val dLeft = oLeft + el.width * shrinkX
            val dRight = oRight - el.width * shrinkX
            val dBottom = oBottom + el.height * shrinkY
            val dTop = oTop - el.height * shrinkY

            if (pRight > dLeft && pLeft < dRight && pTop > dBottom && pBottom < dTop) {
                if (phaseActive) continue
                if (shieldUp) {
                    shieldUp = false
                    abilityActiveTimer = 0f
                    invulnTimer = 0.85f
                    shieldSavesInRun++
                    if (screenShakeAllowed) cameraShake = 0.45f
                    audioEngine.playSfx(SfxType.COLLISION)
                    repeat(14) { i ->
                        val a = i * (2f * PI.toFloat() / 14f)
                        particlePool.spawn(playerX, playerY + 0.5f, cos(a) * 8f, sin(a) * 8f, 7f, 0.45f, Color(0xFF00F0FF))
                    }
                    continue
                }

                // Crash!
                phase = RunPhase.CRASHED
                deathsInLevel++
                isTouchHeld = false
                if (screenShakeAllowed) cameraShake = 0.85f
                audioEngine.playSfx(SfxType.COLLISION)
                audioEngine.playSfx(SfxType.DEATH)
                repeat(28) { i ->
                    val a = i * (2f * PI.toFloat() / 28f)
                    val spd = 4f + (i % 5) * 2.2f
                    particlePool.spawn(
                        playerX, playerY + playerScale * 0.5f,
                        cos(a) * spd, sin(a) * spd,
                        7f, 0.7f, if (i % 2 == 0) primaryColor else Color(0xFFFF3B5C)
                    )
                }
                onCrash()
                return true
            }
        }

        // Ground-dependent jump refresh & input buffer
        if (isGrounded) {
            coyoteTimer = 0.085f
            if (equippedAbility == SpecialAbility.DOUBLE_JUMP) {
                doubleJumpAvailable = true
            }
            if (!isFlightMode && (jumpBufferTimer > 0f || (holdToAutoJump && isTouchHeld))) {
                executeJump()
            }
        }

        // Victory gate check (non-endless)
        if (mode != GameMode.ENDLESS_RUN && playerX >= level.lengthUnits) {
            phase = RunPhase.VICTORY
            isTouchHeld = false
            audioEngine.playSfx(SfxType.VICTORY)
            repeat(32) { i ->
                val a = i * (2f * PI.toFloat() / 32f)
                particlePool.spawn(
                    playerX, playerY + 0.5f,
                    cos(a) * 9f, sin(a) * 9f,
                    7f, 0.9f, if (i % 2 == 0) Color(0xFF22FF88) else Color(0xFFF4C430)
                )
            }
            onVictory()
            return true
        }

        return false
    }

    private fun applyPortal(portal: PortalType) {
        portalsInRun++
        audioEngine.playSfx(SfxType.PORTAL)
        when (portal) {
            PortalType.GRAVITY_NORMAL -> {
                gravityDir = 1f
                isFlightMode = false
            }
            PortalType.GRAVITY_REVERSE -> {
                gravityDir = -1f
                isFlightMode = false
                playerVy = 2f
            }
            PortalType.SPEED_BOOST -> speedMultiplier = 1.32f
            PortalType.SLOW_MOTION -> speedMultiplier = 0.78f
            PortalType.MINI -> playerScale = 0.68f
            PortalType.GIANT -> playerScale = 1.35f
            PortalType.FLIGHT -> {
                isFlightMode = true
                playerVy = 0f
            }
            PortalType.DIMENSION -> {
                isFlightMode = false
                gravityDir = 1f
                dimensionInvert = !dimensionInvert
            }
            PortalType.ENERGY -> {
                abilityCooldownTimer = 0f
                crystalsInRun += 2
            }
            PortalType.TELEPORT -> {
                playerY = (playerY + 2.8f).coerceAtMost(CEILING_Y - 1.5f)
                playerVy = 0f
            }
        }
        repeat(16) { i ->
            val a = i * (2f * PI.toFloat() / 16f)
            particlePool.spawn(playerX, playerY + 0.5f, cos(a) * 7f, sin(a) * 7f, 6f, 0.5f, portal.color)
        }
    }

    fun dynamicObstaclePos(idx: Int, el: LevelElement, time: Float, pX: Float): Pair<Float, Float> {
        return when (el.obstacleType) {
            ObstacleType.MOVING_PLATFORM, ObstacleType.MOVING_WALL, ObstacleType.LASER_GATE -> {
                val dy = sin(time * el.motionFreq + el.phaseOffset) * el.motionAmp
                el.x to (el.y + dy).coerceAtLeast(0f)
            }
            ObstacleType.MOVING_CUBE -> {
                val dx = cos(time * el.motionFreq + el.phaseOffset) * el.motionAmp
                (el.x + dx) to el.y
            }
            ObstacleType.FALLING_BLOCK, ObstacleType.FALLING_CRYSTAL -> {
                val triggered = fallingOffsets[idx] ?: if (el.x - pX < 6.5f) 0.01f else 0f
                val nextOffset = if (triggered > 0f) (triggered + 0.055f).coerceAtMost(el.y) else 0f
                if (nextOffset > 0f) fallingOffsets[idx] = nextOffset
                el.x to (el.y - nextOffset).coerceAtLeast(0f)
            }
            else -> el.x to el.y
        }
    }

    fun snapshotElements(): List<LevelElement> = runtimeElements

    fun isCrystalCollected(index: Int): Boolean = collectedCrystalIndices.contains(index)

    fun currentTelemetry(isPersian: Boolean): RunTelemetry {
        val progress = if (mode == GameMode.ENDLESS_RUN) {
            ((playerX / 100f) * 10f).toInt().coerceAtLeast(0)
        } else {
            ((playerX / level.lengthUnits) * 100f).toInt().coerceIn(0, 100)
        }
        val activeNote = level.culturalNotes.firstOrNull { abs(playerX - it.x) < 11f }
        val score = (playerX * 10f).toInt() + crystalsInRun * 25
        return RunTelemetry(
            phase = phase,
            progressPercent = progress,
            elapsedSec = elapsedPlaySec,
            score = score,
            crystalsInRun = crystalsInRun,
            jumpsInRun = jumpsInRun,
            portalsInRun = portalsInRun,
            attemptsInLevel = attempts,
            isFlightMode = isFlightMode,
            isReverseGravity = gravityDir < 0f,
            activeAbility = equippedAbility,
            abilityActiveRemaining = abilityActiveTimer,
            abilityCooldownRemaining = abilityCooldownTimer,
            shieldReady = shieldUp,
            activeCulturalNoteEn = activeNote?.textEn,
            activeCulturalNoteFa = activeNote?.textFa,
            checkpointSavedFlash = checkpointFlashTimer,
            collectedRelicIndex = relicCollectedInRun
        )
    }

    private fun hypot(dx: Float, dy: Float): Float = sqrt(dx * dx + dy * dy)
}
