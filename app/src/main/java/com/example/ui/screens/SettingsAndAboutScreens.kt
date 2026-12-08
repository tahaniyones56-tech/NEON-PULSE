package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.data.GraphicsQuality
import com.example.data.UserSettings
import com.example.ui.NeonPulseUiState
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DeepSpaceObsidian
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.IsfahanTurquoise
import com.example.ui.theme.PulseCyan

@Composable
fun SettingsScreen(
    uiState: NeonPulseUiState,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onBack: () -> Unit
) {
    val strings = uiState.strings
    val s = uiState.settings

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1128), DeepSpaceObsidian)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize().testTag("back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backLabel, tint = Color.White)
                }
                Text(strings.settings, style = MaterialTheme.typography.headlineMedium, color = PulseCyan)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Left Column: Audio + Graphics + Language
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSection(title = strings.languageLabel) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = s.language == lang,
                                    onClick = { onUpdateSettings { it.copy(language = lang) } },
                                    label = { Text(lang.displayName) },
                                    modifier = Modifier.testTag("lang_${lang.code}")
                                )
                            }
                        }
                    }

                    SettingsSection(title = strings.audioSettings) {
                        Text("${strings.musicVolume}: ${(s.musicVolume * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Slider(
                            value = s.musicVolume,
                            onValueChange = { v -> onUpdateSettings { it.copy(musicVolume = v) } },
                            colors = SliderDefaults.colors(thumbColor = PulseCyan, activeTrackColor = PulseCyan)
                        )
                        ToggleRow(strings.muteMusic, s.musicMuted) { v -> onUpdateSettings { it.copy(musicMuted = v) } }
                        Text("${strings.sfxVolume}: ${(s.sfxVolume * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Slider(
                            value = s.sfxVolume,
                            onValueChange = { v -> onUpdateSettings { it.copy(sfxVolume = v) } },
                            colors = SliderDefaults.colors(thumbColor = PulseCyan, activeTrackColor = PulseCyan)
                        )
                        ToggleRow(strings.muteSfx, s.sfxMuted) { v -> onUpdateSettings { it.copy(sfxMuted = v) } }
                    }

                    SettingsSection(title = strings.graphicsQuality) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                GraphicsQuality.AUTO to strings.qualityAuto,
                                GraphicsQuality.LOW to strings.qualityLow,
                                GraphicsQuality.MEDIUM to strings.qualityMedium,
                                GraphicsQuality.HIGH to strings.qualityHigh
                            ).forEach { (q, lbl) ->
                                FilterChip(
                                    selected = s.graphicsQuality == q,
                                    onClick = { onUpdateSettings { it.copy(graphicsQuality = q) } },
                                    label = { Text(lbl, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }

                // Right Column: Touch Controls + Accessibility
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSection(title = strings.controlsSettings) {
                        ToggleRow(strings.holdAutoJump, s.holdToAutoJump) { v -> onUpdateSettings { it.copy(holdToAutoJump = v) } }
                        ToggleRow(strings.splitAbilityControls, s.splitAbilityControls) { v -> onUpdateSettings { it.copy(splitAbilityControls = v) } }
                        Text("${strings.vibrationStrength}: ${(s.vibrationIntensity * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Slider(
                            value = s.vibrationIntensity,
                            onValueChange = { v -> onUpdateSettings { it.copy(vibrationIntensity = v) } },
                            colors = SliderDefaults.colors(thumbColor = IsfahanTurquoise, activeTrackColor = IsfahanTurquoise)
                        )
                    }

                    SettingsSection(title = strings.accessibility) {
                        ToggleRow(strings.screenShake, s.screenShakeEnabled) { v -> onUpdateSettings { it.copy(screenShakeEnabled = v) } }
                        ToggleRow(strings.reducedGlow, s.reducedGlow) { v -> onUpdateSettings { it.copy(reducedGlow = v) } }
                        ToggleRow(strings.reducedMotion, s.reducedMotion) { v -> onUpdateSettings { it.copy(reducedMotion = v) } }
                        ToggleRow(strings.minimalHud, s.minimalHud) { v -> onUpdateSettings { it.copy(minimalHud = v) } }
                        Text("${strings.uiScaleLabel}: ${String.format("%.2fx", s.uiScale)}", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Slider(
                            value = s.uiScale,
                            valueRange = 0.88f..1.20f,
                            onValueChange = { v -> onUpdateSettings { it.copy(uiScale = v) } },
                            colors = SliderDefaults.colors(thumbColor = BurnishedGold, activeTrackColor = BurnishedGold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = GlassPanelSurface),
        border = BorderStroke(1.dp, PulseCyan.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = PulseCyan)
            content()
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.White, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun AboutCreditsScreen(
    uiState: NeonPulseUiState,
    showCreditsMode: Boolean,
    onBack: () -> Unit
) {
    val strings = uiState.strings
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF071526), DeepSpaceObsidian)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize().testTag("back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backLabel, tint = Color.White)
                }
                Text(
                    text = if (showCreditsMode) strings.credits else strings.about,
                    style = MaterialTheme.typography.headlineMedium,
                    color = BurnishedGold
                )
            }

            if (!showCreditsMode) {
                Surface(
                    color = GlassPanelSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, IsfahanTurquoise.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(strings.aboutHeading, style = MaterialTheme.typography.headlineMedium, color = PulseCyan)
                        Text(strings.creatorName, style = MaterialTheme.typography.titleLarge, color = BurnishedGold)
                        Text(strings.aboutBody, style = MaterialTheme.typography.bodyLarge, color = Color.White)
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            color = IsfahanTurquoise.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = strings.iranianLegacyBanner,
                                style = MaterialTheme.typography.titleMedium,
                                color = BurnishedGold,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            } else {
                Surface(
                    color = GlassPanelSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, BurnishedGold.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val creditRows = listOf(
                            "GAME TITLE" to "NEON PULSE",
                            strings.creditsRoleCreator to "YOUNES TAHANI (یونس تهانی)",
                            strings.creditsRoleCountry to "IRAN \uD83C\uDDEE\uD83C\uDDF7",
                            strings.creditsRolePlatform to "ANDROID",
                            strings.creditsRoleGenre to "2D RHYTHM PLATFORMER",
                            strings.creditsRoleVersion to "1.0.0",
                            strings.creditsRoleProject to "INDEPENDENT GAME"
                        )
                        creditRows.forEach { (k, v) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(k, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(v, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(strings.creditsTechTitle, style = MaterialTheme.typography.titleMedium, color = PulseCyan)
                        Text(strings.creditsTechBody, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
                    }
                }
            }
        }
    }
}
