package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.localization.AppLanguage
import com.example.game.levels.LevelGenerator
import com.example.game.levels.WorldsCatalog
import com.example.game.model.GameMode
import com.example.ui.NeonPulseUiState
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DeepSpaceObsidian
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.IsfahanTurquoise
import com.example.ui.theme.PulseCyan
import com.example.ui.theme.SolarGold

@Composable
fun WorldLevelSelectScreen(
    uiState: NeonPulseUiState,
    onPlayLevel: (String, GameMode) -> Unit,
    onUnlockWorld: (Int) -> Unit,
    onBack: () -> Unit
) {
    val strings = uiState.strings
    val isFa = uiState.settings.language == AppLanguage.PERSIAN
    var selectedWorldId by remember { mutableIntStateOf(uiState.profile.lastWorldId.coerceIn(1, 12)) }
    var selectedMode by remember { mutableStateOf(GameMode.CLASSIC) }

    val selectedWorld = remember(selectedWorldId) { WorldsCatalog.worldFor(selectedWorldId) }
    val worldLevels = remember(selectedWorldId) { LevelGenerator.levelsForWorld(selectedWorldId) }
    val relicCount = Integer.bitCount(uiState.profile.secretPersiaRelicsMask)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(selectedWorld.skyTop, DeepSpaceObsidian)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Top Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize().testTag("back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backLabel, tint = Color.White)
                    }
                    Text(strings.worlds, style = MaterialTheme.typography.headlineMedium, color = selectedWorld.primaryNeon)
                }

                // Mode Switcher Chips
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf(
                        GameMode.CLASSIC to strings.modeClassic,
                        GameMode.TIME_ATTACK to strings.modeTimeAttack,
                        GameMode.CHALLENGE to strings.modeChallenge,
                        GameMode.PRECISION to strings.modePrecision,
                        GameMode.PRACTICE to strings.modePractice
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                    Surface(
                        color = GlassPanelSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Diamond, contentDescription = null, tint = SolarGold, modifier = Modifier.size(16.dp))
                            Text("${uiState.profile.crystals}", style = MaterialTheme.typography.labelLarge, color = SolarGold)
                        }
                    }
                }
            }

            // World Cards Strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(WorldsCatalog.worlds) { world ->
                    val wLevels = LevelGenerator.levelsForWorld(world.worldId)
                    val progList = wLevels.mapNotNull { uiState.levelProgress[it.levelId] }
                    val unlocked = progList.any { it.unlocked }
                    val pct = if (progList.isEmpty()) 0 else progList.sumOf { it.bestPercent } / progList.size
                    val isSelected = world.worldId == selectedWorldId

                    val bannerRes = when (world.worldId) {
                        1 -> R.drawable.img_world_neon_city
                        11 -> R.drawable.img_world_iranian_legacy
                        12 -> R.drawable.img_world_secret_persia
                        else -> null
                    }

                    Card(
                        onClick = { selectedWorldId = world.worldId },
                        modifier = Modifier
                            .width(210.dp)
                            .height(112.dp)
                            .testTag("world_card_${world.worldId}"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = if (isSelected) 2.2.dp else 1.dp,
                            color = if (isSelected) world.primaryNeon else world.primaryNeon.copy(alpha = 0.35f)
                        ),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0E162E))
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (bannerRes != null) {
                                Image(
                                    painter = painterResource(id = bannerRes),
                                    contentDescription = world.nameEn,
                                    contentScale = ContentScale.Crop,
                                    alpha = 0.42f,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Brush.linearGradient(listOf(world.skyTop, world.skyBottom)))
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (world.worldId <= 10) "WORLD ${world.worldId}" else if (world.worldId == 11) "IRANIAN LEGACY" else "SECRET",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = world.secondaryNeon
                                    )
                                    Icon(
                                        imageVector = if (unlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                                        contentDescription = if (unlocked) strings.unlocked else strings.locked,
                                        tint = if (unlocked) world.primaryNeon else Color.White.copy(alpha = 0.6f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = if (isFa) world.nameFa else world.nameEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { (pct / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp)),
                                        color = world.primaryNeon,
                                        trackColor = Color.White.copy(alpha = 0.15f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // World Detail Banner + Stage List
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // World Info Panel
                Card(
                    modifier = Modifier
                        .weight(0.36f)
                        .fillMaxHeight(),
                    colors = CardDefaults.cardColors(containerColor = GlassPanelSurface),
                    border = BorderStroke(1.dp, selectedWorld.primaryNeon.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                if (isFa) selectedWorld.nameFa else selectedWorld.nameEn,
                                style = MaterialTheme.typography.titleLarge,
                                color = selectedWorld.primaryNeon
                            )
                            Text(
                                if (isFa) selectedWorld.subtitleFa else selectedWorld.subtitleEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (selectedWorld.isIranianLegacy) {
                                Surface(
                                    color = IsfahanTurquoise.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = if (selectedWorld.isSecretWorld) strings.secretPersiaHint else "Persian Relics: $relicCount / 5",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BurnishedGold
                                        )
                                    }
                                }
                            }
                        }

                        val firstUnlocked = uiState.levelProgress[worldLevels.first().levelId]?.unlocked == true
                        if (!firstUnlocked && !selectedWorld.isSecretWorld && selectedWorld.unlockCostCrystals > 0) {
                            OutlinedButton(
                                onClick = { onUnlockWorld(selectedWorld.worldId) },
                                border = BorderStroke(1.dp, SolarGold),
                                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                            ) {
                                Text("${strings.unlockWithCrystals} (${selectedWorld.unlockCostCrystals})", color = SolarGold)
                            }
                        }
                    }
                }

                // Levels List
                LazyColumn(
                    modifier = Modifier
                        .weight(0.64f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(worldLevels) { spec ->
                        val prog = uiState.levelProgress[spec.levelId]
                        val isUnlocked = prog?.unlocked == true
                        val bestPct = prog?.bestPercent ?: 0
                        val bestScore = prog?.bestScore ?: 0

                        Card(
                            colors = CardDefaults.cardColors(containerColor = GlassPanelSurface),
                            border = BorderStroke(1.dp, if (isUnlocked) spec.difficulty.color.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.15f)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            "${spec.levelNumber}. ${if (isFa) spec.nameFa else spec.nameEn}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isUnlocked) Color.White else Color.Gray
                                        )
                                        Surface(
                                            color = spec.difficulty.color.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = if (isFa) spec.difficulty.labelFa else spec.difficulty.labelEn,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = spec.difficulty.color,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "${strings.progressLabel}: $bestPct%  •  ${strings.bestScore}: $bestScore  •  ${spec.bpm} BPM",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Button(
                                    onClick = { onPlayLevel(spec.levelId, selectedMode) },
                                    enabled = isUnlocked,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = selectedWorld.primaryNeon,
                                        contentColor = DeepSpaceObsidian
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("play_level_${spec.levelId}")
                                ) {
                                    Icon(
                                        if (isUnlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                                        contentDescription = if (isUnlocked) strings.play else strings.locked
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
