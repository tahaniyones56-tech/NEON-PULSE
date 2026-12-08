package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.game.levels.LevelGenerator
import com.example.game.model.GameMode
import com.example.game.renderer.PlayerCubeRenderer.drawPulseCube
import com.example.ui.NeonPulseUiState
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.DeepSpaceObsidian
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.IsfahanTurquoise
import com.example.ui.theme.PulseCyan
import com.example.ui.theme.SolarGold
import kotlinx.coroutines.delay

@Composable
fun SplashIntroScreen(
    uiState: NeonPulseUiState,
    onFinished: () -> Unit
) {
    val strings = uiState.strings
    val progress = remember { Animatable(0f) }
    var stage by remember { mutableIntStateOf(0) }
    val tip = remember { strings.loadingTips.random() }

    LaunchedEffect(Unit) {
        stage = 1
        delay(900)
        stage = 2
        delay(900)
        stage = 3
        delay(900)
        stage = 4
        progress.animateTo(1f, animationSpec = tween(1600, easing = FastOutSlowInEasing))
        delay(350)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF131D42), DeepSpaceObsidian),
                    radius = 1200f
                )
            )
            .clickable {
                if (stage >= 2) onFinished()
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedVisibility(visible = stage >= 1, enter = fadeIn() + scaleIn()) {
                Text(
                    text = "NEON PULSE",
                    style = MaterialTheme.typography.displayLarge,
                    color = PulseCyan
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            AnimatedVisibility(visible = stage >= 2, enter = fadeIn()) {
                Text(
                    text = strings.createdBy,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            AnimatedVisibility(visible = stage >= 3, enter = fadeIn() + scaleIn()) {
                Text(
                    text = strings.creatorName,
                    style = MaterialTheme.typography.headlineLarge,
                    color = BurnishedGold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            AnimatedVisibility(visible = stage >= 4, enter = fadeIn()) {
                Text(
                    text = strings.madeInIran,
                    style = MaterialTheme.typography.titleMedium,
                    color = IsfahanTurquoise
                )
            }
            Spacer(modifier = Modifier.height(28.dp))
            LinearProgressIndicator(
                progress = { progress.value.coerceIn(0.08f, 1f) },
                modifier = Modifier
                    .width(280.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = PulseCyan,
                trackColor = Color(0xFF1A2548)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "${strings.loadingTipPrefix}: $tip",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MainMenuScreen(
    uiState: NeonPulseUiState,
    onPlayMode: (GameMode, String) -> Unit,
    onOpenWorlds: () -> Unit,
    onOpenGarage: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenMissions: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenEditor: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenCredits: () -> Unit
) {
    val strings = uiState.strings
    val isFa = uiState.settings.language.code == "fa"
    var showModePicker by remember { mutableStateOf(false) }

    val inf = rememberInfiniteTransition(label = "menu_bg")
    val drift by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(8000), RepeatMode.Restart),
        label = "drift"
    )
    val bob by inf.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Reverse),
        label = "bob"
    )

    val lastLevelId = "${uiState.profile.lastWorldId}_${uiState.profile.lastLevelNumber}"
    val lastSpec = remember(lastLevelId) { LevelGenerator.findLevel(lastLevelId) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Living Animated Cyber-City + Floating Cube Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                Brush.verticalGradient(listOf(Color(0xFF060918), Color(0xFF0F1938), Color(0xFF070913))),
                size = size
            )

            // Slowly drifting futuristic city silhouettes
            val span = 220f
            val off = -(drift * span)
            var x = off - span
            var idx = 0
            while (x < w + span) {
                val bh = h * (0.28f + ((idx * 37) % 5) * 0.08f)
                drawRect(
                    color = Color(0xFF0C1532),
                    topLeft = Offset(x, h * 0.82f - bh),
                    size = Size(82f, bh)
                )
                drawRect(
                    color = PulseCyan.copy(alpha = 0.25f),
                    topLeft = Offset(x, h * 0.82f - bh),
                    size = Size(82f, bh),
                    style = Stroke(1.5f)
                )
                x += 102f
                idx++
            }

            // Neon floor horizon
            drawLine(
                color = PulseCyan.copy(alpha = 0.7f),
                start = Offset(0f, h * 0.82f),
                end = Offset(w, h * 0.82f),
                strokeWidth = 2.5f
            )

            // Floating Stars
            for (i in 0 until 26) {
                val sx = ((i * 197f + drift * 60f) % w)
                val sy = ((i * 73f) % (h * 0.65f))
                drawCircle(Color.White.copy(alpha = 0.35f), radius = 1.8f, center = Offset(sx, sy))
            }

            // Center-left living PULSE Cube showcase
            val cubeCenter = Offset(w * 0.23f, h * 0.50f + bob)
            drawPulseCube(
                center = cubeCenter,
                sizePx = (h * 0.22f).coerceIn(72f, 136f),
                rotationDeg = drift * 360f,
                skin = uiState.equippedSkin,
                beatPulse = 0.45f,
                glowEnabled = !uiState.settings.reducedGlow,
                shadowY = h * 0.82f
            )
        }

        // Foreground Responsive Landscape Layout
        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Left Hero Identity & Primary Play Column
            Column(
                modifier = Modifier
                    .weight(0.44f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "NEON PULSE",
                            style = MaterialTheme.typography.headlineLarge,
                            color = PulseCyan
                        )
                        Surface(
                            color = GlassPanelSurface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Diamond, contentDescription = strings.crystalsLabel, tint = SolarGold, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${uiState.profile.crystals}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SolarGold
                                )
                            }
                        }
                    }
                    Text(
                        text = "${strings.creatorName} • ${strings.madeInIran}",
                        style = MaterialTheme.typography.labelSmall,
                        color = IsfahanTurquoise
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Quick Telemetry Card + Play CTA
                Card(
                    colors = CardDefaults.cardColors(containerColor = GlassPanelSurface),
                    border = BorderStroke(1.dp, PulseCyan.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(strings.lastStageLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    if (isFa) lastSpec.nameFa else lastSpec.nameEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(strings.progressLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${uiState.overallPercent}%", style = MaterialTheme.typography.titleMedium, color = PulseCyan)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "${strings.bestRecordLabel}: ${uiState.profile.bestEndlessScore}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BurnishedGold
                            )
                            Text(
                                uiState.equippedSkin.let { if (isFa) it.nameFa else it.nameEn },
                                style = MaterialTheme.typography.labelSmall,
                                color = uiState.equippedSkin.primaryColor
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { showModePicker = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("play_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = PulseCyan, contentColor = DeepSpaceObsidian)
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(strings.play, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onPlayMode(GameMode.CLASSIC, lastLevelId) },
                                border = BorderStroke(1.dp, CyberMagenta),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("continue_button")
                            ) {
                                Text(strings.continueLast, color = CyberMagenta)
                            }
                        }
                    }
                }
            }

            // Right Navigation Grid (All Requested Main Menu Destinations)
            Column(
                modifier = Modifier
                    .weight(0.56f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                val navItems = listOf(
                    MenuNavItem(strings.worlds, Icons.Filled.Public, IsfahanTurquoise, "nav_worlds", onOpenWorlds),
                    MenuNavItem(strings.levels, Icons.Filled.Layers, PulseCyan, "nav_levels", onOpenWorlds),
                    MenuNavItem(strings.garage, Icons.Filled.Palette, CyberMagenta, "nav_garage", onOpenGarage),
                    MenuNavItem(strings.shop, Icons.Filled.ShoppingBag, SolarGold, "nav_shop", onOpenShop),
                    MenuNavItem(strings.missions, Icons.Filled.Flag, Color(0xFF22FF88), "nav_missions", onOpenMissions),
                    MenuNavItem(strings.achievements, Icons.Filled.EmojiEvents, BurnishedGold, "nav_achievements", onOpenAchievements),
                    MenuNavItem(strings.stats, Icons.Filled.BarChart, Color(0xFF64B5F6), "nav_stats", onOpenStats),
                    MenuNavItem(strings.levelEditor, Icons.Filled.Build, Color(0xFFE040FB), "nav_editor", onOpenEditor),
                    MenuNavItem(strings.settings, Icons.Filled.Settings, Color(0xFFB0BEC5), "nav_settings", onOpenSettings),
                    MenuNavItem(strings.about, Icons.Filled.Info, IsfahanTurquoise, "nav_about", onOpenAbout),
                    MenuNavItem(strings.credits, Icons.Filled.Verified, BurnishedGold, "nav_credits", onOpenCredits)
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(navItems) { item ->
                        Card(
                            onClick = item.onClick,
                            modifier = Modifier
                                .height(68.dp)
                                .testTag(item.tag),
                            colors = CardDefaults.cardColors(containerColor = GlassPanelSurface),
                            border = BorderStroke(1.dp, item.accent.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(item.icon, contentDescription = item.title, tint = item.accent, modifier = Modifier.size(22.dp))
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showModePicker) {
        Dialog(onDismissRequest = { showModePicker = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF0E1428),
                border = BorderStroke(1.5.dp, PulseCyan.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.selectMode, style = MaterialTheme.typography.titleLarge, color = PulseCyan)
                    val modes = listOf(
                        Triple(GameMode.CLASSIC, strings.modeClassic, strings.modeClassicDesc),
                        Triple(GameMode.TIME_ATTACK, strings.modeTimeAttack, strings.modeTimeAttackDesc),
                        Triple(GameMode.ENDLESS_RUN, strings.modeEndless, strings.modeEndlessDesc),
                        Triple(GameMode.CHALLENGE, strings.modeChallenge, strings.modeChallengeDesc),
                        Triple(GameMode.PRECISION, strings.modePrecision, strings.modePrecisionDesc),
                        Triple(GameMode.PRACTICE, strings.modePractice, strings.modePracticeDesc)
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(230.dp)
                    ) {
                        items(modes) { (mode, title, desc) ->
                            Card(
                                onClick = {
                                    showModePicker = false
                                    onPlayMode(mode, lastLevelId)
                                },
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF172040)),
                                border = BorderStroke(1.dp, PulseCyan.copy(alpha = 0.4f)),
                                modifier = Modifier.testTag("mode_${mode.name.lowercase()}")
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = PulseCyan, modifier = Modifier.size(16.dp))
                                        Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(desc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class MenuNavItem(
    val title: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String,
    val onClick: () -> Unit
)
