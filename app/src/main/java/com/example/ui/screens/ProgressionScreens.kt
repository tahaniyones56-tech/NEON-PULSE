package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.game.levels.LevelGenerator
import com.example.game.model.AchievementsMissionsCatalog
import com.example.ui.NeonPulseUiState
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DeepSpaceObsidian
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.PulseCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.ToxicEmerald

@Composable
fun MissionsAchievementsScreen(
    uiState: NeonPulseUiState,
    initialTabAchievements: Boolean,
    onClaimMission: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = uiState.strings
    val isFa = uiState.settings.language == AppLanguage.PERSIAN
    var showAchievements by remember { mutableStateOf(initialTabAchievements) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1128), DeepSpaceObsidian)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize().testTag("back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backLabel, tint = Color.White)
                    }
                    Text(
                        text = if (showAchievements) "${strings.achievements} (${uiState.unlockedAchievementsCount}/30)" else strings.missions,
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (showAchievements) BurnishedGold else ToxicEmerald
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showAchievements,
                        onClick = { showAchievements = false },
                        label = { Text(strings.missions) }
                    )
                    FilterChip(
                        selected = showAchievements,
                        onClick = { showAchievements = true },
                        label = { Text(strings.achievements) }
                    )
                }
            }

            if (!showAchievements) {
                val daily = uiState.missions.filter { !it.isWeekly }
                val weekly = uiState.missions.filter { it.isWeekly }
                val templates = (AchievementsMissionsCatalog.dailyMissions + AchievementsMissionsCatalog.weeklyMissions)
                    .associateBy { it.id }

                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.dailyMissions, style = MaterialTheme.typography.titleLarge, color = PulseCyan)
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(daily) { m ->
                                val t = templates[m.missionId]
                                val title = if (isFa) (t?.titleFa ?: m.missionId) else (t?.titleEn ?: m.missionId)
                                MissionCard(
                                    title = title,
                                    progress = m.progress,
                                    target = m.target,
                                    reward = m.rewardCrystals,
                                    claimed = m.claimed,
                                    claimLabel = strings.claimReward,
                                    claimedLabel = strings.claimed,
                                    onClaim = { onClaimMission(m.missionId) }
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.weeklyMissions, style = MaterialTheme.typography.titleLarge, color = SolarGold)
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(weekly) { m ->
                                val t = templates[m.missionId]
                                val title = if (isFa) (t?.titleFa ?: m.missionId) else (t?.titleEn ?: m.missionId)
                                MissionCard(
                                    title = title,
                                    progress = m.progress,
                                    target = m.target,
                                    reward = m.rewardCrystals,
                                    claimed = m.claimed,
                                    claimLabel = strings.claimReward,
                                    claimedLabel = strings.claimed,
                                    onClaim = { onClaimMission(m.missionId) }
                                )
                            }
                        }
                    }
                }
            } else {
                val defs = AchievementsMissionsCatalog.achievements.associateBy { it.id }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.achievements) { a ->
                        val d = defs[a.achievementId]
                        Card(
                            colors = CardDefaults.cardColors(containerColor = GlassPanelSurface),
                            border = BorderStroke(1.dp, if (a.unlocked) BurnishedGold else Color.White.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (a.unlocked) Icons.Filled.CheckCircle else Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = if (a.unlocked) BurnishedGold else Color.Gray,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isFa) (d?.titleFa ?: a.achievementId) else (d?.titleEn ?: a.achievementId),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (a.unlocked) BurnishedGold else Color.White
                                    )
                                    Text(
                                        text = if (isFa) (d?.descFa ?: "") else (d?.descEn ?: ""),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { (a.progress.toFloat() / a.target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                                        color = if (a.unlocked) BurnishedGold else PulseCyan
                                    )
                                }
                                Text(
                                    "+${d?.rewardCrystals ?: 0}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SolarGold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MissionCard(
    title: String,
    progress: Int,
    target: Int,
    reward: Int,
    claimed: Boolean,
    claimLabel: String,
    claimedLabel: String,
    onClaim: () -> Unit
) {
    val ready = progress >= target && !claimed
    Card(
        colors = CardDefaults.cardColors(containerColor = GlassPanelSurface),
        border = BorderStroke(1.dp, if (ready) ToxicEmerald else Color.White.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text("$progress / $target", style = MaterialTheme.typography.labelSmall, color = PulseCyan)
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (progress.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                    color = ToxicEmerald
                )
            }
            Button(
                onClick = onClaim,
                enabled = ready,
                colors = ButtonDefaults.buttonColors(containerColor = ToxicEmerald, contentColor = DeepSpaceObsidian),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                if (claimed) {
                    Text(claimedLabel)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.Diamond, contentDescription = null, modifier = Modifier.size(14.dp))
                        Text("$claimLabel +$reward")
                    }
                }
            }
        }
    }
}

@Composable
fun StatsAnalyticsScreen(
    uiState: NeonPulseUiState,
    onBack: () -> Unit
) {
    val strings = uiState.strings
    val isFa = uiState.settings.language == AppLanguage.PERSIAN
    val p = uiState.profile
    val levels = uiState.levelProgress.values
    val mostPlayed = levels.maxByOrNull { it.attempts }
    val mostPlayedSpec = mostPlayed?.let { LevelGenerator.findLevel(it.levelId) }
    val practiceSum = levels.sumOf { it.practiceUses }

    val mins = (p.totalPlayTimeMs / 60000L)
    val secs = (p.totalPlayTimeMs / 1000L) % 60L

    val rows = listOf(
        strings.totalPlayTime to "${mins}m ${secs}s",
        strings.totalJumps to "${p.totalJumps}",
        strings.totalAttempts to "${p.totalAttempts}",
        strings.totalDeaths to "${p.totalDeaths}",
        strings.totalCrystals to "${p.totalCrystalsCollected}",
        strings.completedLevels to "${uiState.completedCount} / ${LevelGenerator.allLevels.size}",
        strings.perfectRunsLabel to "${p.perfectRuns}",
        strings.bestEndlessLabel to "${p.bestEndlessScore}",
        strings.totalAchievementsLabel to "${uiState.unlockedAchievementsCount} / 30",
        strings.mostPlayedStage to (mostPlayedSpec?.let { if (isFa) it.nameFa else it.nameEn } ?: "-"),
        strings.avgProgressLabel to "${uiState.overallPercent}%",
        strings.practiceCountLabel to "$practiceSum"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1128), DeepSpaceObsidian)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize().testTag("back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backLabel, tint = Color.White)
                }
                Text(strings.stats, style = MaterialTheme.typography.headlineMedium, color = PulseCyan)
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(rows) { (label, value) ->
                    Surface(
                        color = GlassPanelSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PulseCyan.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(value, style = MaterialTheme.typography.titleLarge, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
