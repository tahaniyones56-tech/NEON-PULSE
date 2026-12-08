package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.audio.AudioEngine
import com.example.core.localization.AppLanguage
import com.example.data.GraphicsQuality
import com.example.game.engine.GameEngine
import com.example.game.engine.RunPhase
import com.example.game.engine.RunTelemetry
import com.example.game.levels.WorldsCatalog
import com.example.game.model.GameMode
import com.example.game.model.LevelSpec
import com.example.game.renderer.GameCanvasRenderer.renderGameScene
import com.example.ui.ActiveSessionInfo
import com.example.ui.NeonPulseUiState
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.DeepSpaceObsidian
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.IsfahanTurquoise
import com.example.ui.theme.PulseCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.ToxicEmerald

@Composable
fun GameplayScreen(
    uiState: NeonPulseUiState,
    session: ActiveSessionInfo,
    engine: GameEngine,
    audioEngine: AudioEngine,
    isNewRecord: Boolean,
    onActivateAbility: () -> Unit,
    onRunEnded: (completed: Boolean, deathsInRun: Int) -> Unit,
    onSwitchPractice: () -> Unit,
    onOpenSettings: () -> Unit,
    onLevelSelect: () -> Unit,
    onMainMenu: () -> Unit,
    onPlayNextLevel: (LevelSpec) -> Unit
) {
    val strings = uiState.strings
    val isFa = uiState.settings.language == AppLanguage.PERSIAN
    val haptics = LocalHapticFeedback.current
    val world = remember(session.level.worldId) { WorldsCatalog.worldFor(session.level.worldId) }

    var frameTick by remember { mutableLongStateOf(0L) }
    var telemetry by remember { mutableStateOf(engine.currentTelemetry(isFa)) }
    var deathsThisSession by remember { mutableIntStateOf(0) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                engine.setPaused(true)
                audioEngine.pauseMusic()
                telemetry = engine.currentTelemetry(isFa)
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    BackHandler {
        if (telemetry.phase == RunPhase.PLAYING) {
            engine.setPaused(true)
            audioEngine.pauseMusic()
            telemetry = engine.currentTelemetry(isFa)
        } else {
            audioEngine.setMenuMusic(true)
            onLevelSelect()
        }
    }

    // 60+ FPS Render & Fixed-Step Simulation Loop
    LaunchedEffect(session.level.levelId, session.mode) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                val dt = if (lastNanos == 0L) 0.016f else ((nanos - lastNanos) / 1_000_000_000f)
                lastNanos = nanos

                val particleCap = when (uiState.settings.graphicsQuality) {
                    GraphicsQuality.LOW -> 45
                    GraphicsQuality.MEDIUM -> 100
                    GraphicsQuality.HIGH, GraphicsQuality.AUTO -> 180
                }
                engine.stepFrame(
                    frameDeltaSec = dt,
                    particleCap = particleCap,
                    screenShakeAllowed = uiState.settings.screenShakeEnabled && !uiState.settings.reducedMotion,
                    onCrash = {
                        deathsThisSession++
                        if (uiState.settings.vibrationIntensity > 0.1f) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        audioEngine.pauseMusic()
                        onRunEnded(false, 1)
                    },
                    onVictory = {
                        if (uiState.settings.vibrationIntensity > 0.1f) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        audioEngine.pauseMusic()
                        onRunEnded(true, 0)
                    }
                )
                telemetry = engine.currentTelemetry(isFa)
                frameTick = nanos
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepSpaceObsidian)
            .pointerInput(uiState.settings.splitAbilityControls) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val isLeftSplit = uiState.settings.splitAbilityControls && down.position.x < size.width * 0.28f
                    if (isLeftSplit && telemetry.phase == RunPhase.PLAYING) {
                        onActivateAbility()
                    } else if (telemetry.phase == RunPhase.PLAYING) {
                        engine.onTouchDown()
                        if (uiState.settings.vibrationIntensity > 0.35f) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                    do {
                        val event = awaitPointerEvent()
                    } while (event.changes.any { it.pressed })
                    engine.onTouchUp()
                }
            }
    ) {
        // Real-time 60 FPS Game Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Read frameTick to trigger synchronized redraws
            @Suppress("UNUSED_VARIABLE")
            val tick = frameTick
            renderGameScene(
                engine = engine,
                world = world,
                skin = uiState.equippedSkin,
                trailCosmetic = uiState.equippedTrail,
                beatPulse = audioEngine.pulseEnergy,
                quality = uiState.settings.graphicsQuality,
                reducedGlow = uiState.settings.reducedGlow,
                reducedMotion = uiState.settings.reducedMotion
            )
        }

        // Top HUD Overlay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Stage & Progress Bar
                Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                    if (!uiState.settings.minimalHud) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${if (isFa) session.level.nameFa else session.level.nameEn} • ${session.mode.name}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                            Text(
                                text = if (session.mode == GameMode.ENDLESS_RUN) "SCORE ${telemetry.score}" else "${telemetry.progressPercent}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = world.primaryNeon
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                    if (session.mode != GameMode.ENDLESS_RUN) {
                        LinearProgressIndicator(
                            progress = { (telemetry.progressPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = world.primaryNeon,
                            trackColor = Color.White.copy(alpha = 0.16f)
                        )
                    }
                }

                // Crystal Counter + Timer + Pause
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!uiState.settings.minimalHud) {
                        Surface(
                            color = GlassPanelSurface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Diamond, contentDescription = null, tint = SolarGold, modifier = Modifier.size(16.dp))
                                Text("${telemetry.crystalsInRun}", style = MaterialTheme.typography.labelLarge, color = SolarGold)
                            }
                        }
                        if (session.mode == GameMode.TIME_ATTACK || session.mode == GameMode.ENDLESS_RUN) {
                            Surface(color = GlassPanelSurface, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = String.format("%.1fs", telemetry.elapsedSec),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PulseCyan,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            engine.setPaused(true)
                            audioEngine.pauseMusic()
                            telemetry = engine.currentTelemetry(isFa)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .background(GlassPanelSurface, CircleShape)
                            .testTag("pause_button")
                    ) {
                        Icon(Icons.Filled.Pause, contentDescription = strings.pauseTitle, tint = Color.White)
                    }
                }
            }

            // Cultural Heritage Callout in Iranian Legacy & Secret of Persia
            val noteText = if (isFa) telemetry.activeCulturalNoteFa else telemetry.activeCulturalNoteEn
            AnimatedVisibility(visible = noteText != null, enter = fadeIn(), exit = fadeOut()) {
                if (noteText != null) {
                    Surface(
                        color = Color(0xCC06182B),
                        border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(
                            text = noteText,
                            style = MaterialTheme.typography.labelLarge,
                            color = BurnishedGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Subtle Iranian Attribution Banner in Iranian Legacy
            if (world.isIranianLegacy && telemetry.elapsedSec < 4.5f) {
                Text(
                    text = strings.iranianLegacyBanner.replace("\n", " • "),
                    style = MaterialTheme.typography.labelSmall,
                    color = IsfahanTurquoise.copy(alpha = 0.9f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Bottom Controls Helper + Special Ability + Practice Checkpoint Button
        if (telemetry.phase == RunPhase.PLAYING) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Special Ability FAB
                    val ready = telemetry.abilityCooldownRemaining <= 0.05f && telemetry.abilityActiveRemaining <= 0.05f
                    FloatingActionButton(
                        onClick = onActivateAbility,
                        containerColor = if (ready) telemetry.activeAbility.color else Color(0xFF1A223B),
                        contentColor = DeepSpaceObsidian,
                        modifier = Modifier.size(56.dp).testTag("ability_button")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.Bolt, contentDescription = telemetry.activeAbility.nameEn, tint = if (ready) DeepSpaceObsidian else Color.White)
                            if (!ready) {
                                Text(
                                    text = "${telemetry.abilityCooldownRemaining.toInt() + 1}s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    if (session.mode == GameMode.PRACTICE) {
                        FloatingActionButton(
                            onClick = { engine.dropCheckpoint() },
                            containerColor = ToxicEmerald,
                            contentColor = DeepSpaceObsidian,
                            modifier = Modifier.size(56.dp).testTag("checkpoint_button")
                        ) {
                            Icon(Icons.Filled.Flag, contentDescription = strings.checkpointSaved)
                        }
                    }
                }

                if (telemetry.elapsedSec < 3.5f) {
                    Surface(
                        color = GlassPanelSurface,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (telemetry.isFlightMode) strings.holdToFlyHint else strings.tapToJumpHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // PAUSE OVERLAY
        if (telemetry.phase == RunPhase.PAUSED) {
            GameOverlayModal(
                title = strings.pauseTitle,
                accent = PulseCyan
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            engine.setPaused(false)
                            audioEngine.resumeMusic()
                            telemetry = engine.currentTelemetry(isFa)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PulseCyan, contentColor = DeepSpaceObsidian),
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("resume_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(strings.resume)
                    }
                    OutlinedButton(
                        onClick = {
                            engine.retryFromCrash(useCheckpoint = false)
                            audioEngine.setWorldMusic(session.level.worldId, play = true)
                            telemetry = engine.currentTelemetry(isFa)
                        },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("restart_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(strings.restart)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onSwitchPractice, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Text(strings.practiceMode)
                    }
                    OutlinedButton(onClick = onOpenSettings, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Text(strings.settings)
                    }
                    OutlinedButton(onClick = { audioEngine.setMenuMusic(true); onLevelSelect() }, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Text(strings.levelSelect)
                    }
                    OutlinedButton(onClick = { audioEngine.setMenuMusic(true); onMainMenu() }, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Text(strings.mainMenu)
                    }
                }
            }
        }

        // CRASH / DEATH OVERLAY
        if (telemetry.phase == RunPhase.CRASHED) {
            GameOverlayModal(
                title = strings.crashTitle,
                accent = CyberMagenta
            ) {
                Text(
                    text = "${strings.progressLabel}: ${telemetry.progressPercent}%  •  ${strings.attemptsLabel}: ${telemetry.attemptsInLevel}  •  +${telemetry.crystalsInRun} ${strings.crystalsLabel}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            engine.retryFromCrash(useCheckpoint = session.mode == GameMode.PRACTICE)
                            audioEngine.setWorldMusic(session.level.worldId, play = true)
                            telemetry = engine.currentTelemetry(isFa)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberMagenta, contentColor = Color.White),
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("retry_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(strings.retry, fontWeight = FontWeight.Bold)
                    }
                    if (session.mode != GameMode.PRACTICE) {
                        OutlinedButton(onClick = onSwitchPractice, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Text(strings.practice)
                        }
                    }
                    OutlinedButton(
                        onClick = { audioEngine.setMenuMusic(true); onLevelSelect() },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(strings.levelSelect)
                    }
                }
            }
        }

        // VICTORY OVERLAY
        if (telemetry.phase == RunPhase.VICTORY) {
            val isPerfect = deathsThisSession == 0 && session.mode != GameMode.PRACTICE
            GameOverlayModal(
                title = strings.victoryTitle,
                accent = ToxicEmerald
            ) {
                Text(
                    text = "${strings.levelCompleted}: ${if (isFa) session.level.nameFa else session.level.nameEn}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("${strings.completionTime}: ${String.format("%.2fs", telemetry.elapsedSec)}", color = PulseCyan)
                    Text("${strings.bestScore}: ${telemetry.score}", color = SolarGold)
                    Text("${strings.attemptsLabel}: ${telemetry.attemptsInLevel}", color = Color.White)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (isPerfect) {
                        Surface(color = ToxicEmerald.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                            Text(strings.perfectRun, color = ToxicEmerald, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                    if (isNewRecord) {
                        Surface(color = SolarGold.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                            Text(strings.newRecord, color = SolarGold, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }
                Text(
                    text = "${strings.creatorName} • ${strings.madeInIran}",
                    style = MaterialTheme.typography.labelSmall,
                    color = IsfahanTurquoise
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val nextId = if (session.level.levelNumber < 5) "${session.level.worldId}_${session.level.levelNumber + 1}" else if (session.level.worldId < 10) "${session.level.worldId + 1}_1" else null
                    if (nextId != null && !session.isCustom) {
                        Button(
                            onClick = { onPlayNextLevel(com.example.game.levels.LevelGenerator.findLevel(nextId)) },
                            colors = ButtonDefaults.buttonColors(containerColor = ToxicEmerald, contentColor = DeepSpaceObsidian),
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("next_level_button")
                        ) {
                            Text(strings.nextLevel, fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedButton(
                        onClick = { audioEngine.setMenuMusic(true); onLevelSelect() },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(strings.levelSelect)
                    }
                    OutlinedButton(
                        onClick = { audioEngine.setMenuMusic(true); onMainMenu() },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(strings.mainMenu)
                    }
                }
            }
        }
    }
}

@Composable
private fun GameOverlayModal(
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = Color(0xEE0D1429),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(2.dp, accent),
            modifier = Modifier.padding(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(title, style = MaterialTheme.typography.headlineMedium, color = accent)
                content()
            }
        }
    }
}
