package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.data.CustomLevelEntity
import com.example.game.levels.LevelValidationResult
import com.example.game.levels.LevelValidator
import com.example.game.levels.WorldsCatalog
import com.example.game.model.Difficulty
import com.example.game.model.LevelElement
import com.example.game.model.LevelSpec
import com.example.game.model.ObstacleType
import com.example.game.model.PortalType
import com.example.ui.NeonPulseUiState
import com.example.ui.theme.DeepSpaceObsidian
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.PulseCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.ToxicEmerald

@Composable
fun LevelEditorScreen(
    uiState: NeonPulseUiState,
    onValidate: (LevelSpec) -> LevelValidationResult,
    onSave: (id: String, name: String, worldId: Int, bpm: Int, elements: List<LevelElement>) -> LevelValidationResult,
    onPlaytest: (LevelSpec) -> Unit,
    onLoadEntity: (CustomLevelEntity) -> LevelSpec,
    onDeleteEntity: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = uiState.strings
    val isFa = uiState.settings.language == AppLanguage.PERSIAN
    var levelName by remember { mutableStateOf("My Pulse Stage") }
    var worldId by remember { mutableIntStateOf(11) }
    var bpm by remember { mutableIntStateOf(128) }
    var cursorX by remember { mutableIntStateOf(18) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    val placedElements = remember {
        mutableStateListOf(
            LevelElement(18f, 0f, 0.9f, 0.9f, obstacleType = ObstacleType.ENERGY_SPIKE),
            LevelElement(26f, 1.6f, 3.6f, 0.45f, obstacleType = ObstacleType.LIGHT_BRIDGE),
            LevelElement(27.8f, 2.8f, isCrystal = true),
            LevelElement(35f, 1.4f, 1.2f, 2.4f, portalType = PortalType.SPEED_BOOST),
            LevelElement(43f, 0f, 0.9f, 1.0f, obstacleType = ObstacleType.ROTATING_BLADE),
            LevelElement(55f, 0.5f, isCheckpoint = true)
        )
    }

    fun buildCurrentSpec(): LevelSpec {
        val len = ((placedElements.maxOfOrNull { it.x } ?: 80f) + 25f).coerceAtLeast(80f)
        return LevelSpec(
            levelId = "custom_preview",
            worldId = worldId,
            levelNumber = 1,
            nameEn = levelName.ifBlank { "Custom Stage" },
            nameFa = levelName.ifBlank { "مرحله اختصاصی" },
            difficulty = Difficulty.NORMAL,
            baseSpeed = 9.0f,
            bpm = bpm,
            lengthUnits = len,
            parTimeSec = len / 9.0f,
            elements = placedElements.toList() + LevelElement(len - 2f, 1.2f, 1.6f, 2.8f, portalType = PortalType.ENERGY)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1128), DeepSpaceObsidian)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize().testTag("back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backLabel, tint = Color.White)
                    }
                    Text(strings.levelEditor, style = MaterialTheme.typography.headlineMedium, color = PulseCyan)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        val res = onValidate(buildCurrentSpec())
                        statusMsg = if (isFa) res.issueMessageFa else res.issueMessageEn
                    }, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(strings.editorValidate)
                    }
                    Button(
                        onClick = {
                            val id = "custom_${System.currentTimeMillis()}"
                            val res = onSave(id, levelName.ifBlank { "Custom Stage" }, worldId, bpm, placedElements.toList())
                            statusMsg = if (isFa) res.issueMessageFa else res.issueMessageEn
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ToxicEmerald, contentColor = DeepSpaceObsidian),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) { Text(strings.editorSave) }
                    Button(
                        onClick = {
                            val spec = buildCurrentSpec()
                            val res = LevelValidator.validateLevel(spec)
                            if (res.isValid) onPlaytest(spec)
                            else statusMsg = if (isFa) res.issueMessageFa else res.issueMessageEn
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PulseCyan, contentColor = DeepSpaceObsidian),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(strings.editorPlaytest)
                    }
                }
            }

            if (statusMsg != null) {
                Surface(color = Color(0xFF152244), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, SolarGold)) {
                    Text(statusMsg!!, style = MaterialTheme.typography.bodyMedium, color = SolarGold, modifier = Modifier.padding(10.dp))
                }
            }

            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Left Palette & Config
                Column(modifier = Modifier.weight(0.45f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = levelName,
                        onValueChange = { levelName = it },
                        label = { Text(strings.editorNewLevel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(WorldsCatalog.worlds.filter { !it.isSecretWorld }) { w ->
                            FilterChip(
                                selected = worldId == w.worldId,
                                onClick = { worldId = w.worldId },
                                label = { Text(if (isFa) w.nameFa else w.nameEn, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Text("Cursor X = ${cursorX}u  •  BPM = $bpm", style = MaterialTheme.typography.labelLarge, color = PulseCyan)

                    // Quick Object Placement Buttons
                    val palette = listOf(
                        "Spike" to LevelElement(cursorX.toFloat(), 0f, 0.9f, 0.9f, obstacleType = ObstacleType.ENERGY_SPIKE),
                        "Blade" to LevelElement(cursorX.toFloat(), 0f, 0.95f, 1.0f, obstacleType = ObstacleType.ROTATING_BLADE),
                        "Bridge" to LevelElement(cursorX.toFloat(), 1.6f, 3.6f, 0.45f, obstacleType = ObstacleType.LIGHT_BRIDGE),
                        "Laser" to LevelElement(cursorX.toFloat(), 2.8f, 0.8f, 2.2f, obstacleType = ObstacleType.LASER_GATE, motionAmp = 0.8f),
                        "Crystal" to LevelElement(cursorX.toFloat(), 2.2f, isCrystal = true),
                        "Flight Portal" to LevelElement(cursorX.toFloat(), 1.5f, 1.2f, 2.4f, portalType = PortalType.FLIGHT),
                        "Speed Portal" to LevelElement(cursorX.toFloat(), 1.5f, 1.2f, 2.4f, portalType = PortalType.SPEED_BOOST),
                        "Checkpoint" to LevelElement(cursorX.toFloat(), 0.5f, isCheckpoint = true)
                    )

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(palette.chunked(2)) { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                pair.forEach { (label, template) ->
                                    OutlinedButton(
                                        onClick = {
                                            placedElements.add(template.copy(x = cursorX.toFloat()))
                                            cursorX += 7
                                        },
                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null)
                                        Text(label, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }

                // Right Timeline + Saved Custom Stages
                Column(modifier = Modifier.weight(0.55f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Elements (${placedElements.size})", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        OutlinedButton(onClick = { placedElements.clear(); cursorX = 18 }) { Text(strings.editorClear) }
                    }
                    LazyColumn(modifier = Modifier.weight(0.55f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(placedElements) { el ->
                            val label = el.obstacleType?.name ?: el.portalType?.name ?: if (el.isCrystal) "CRYSTAL" else "CHECKPOINT"
                            Card(colors = CardDefaults.cardColors(containerColor = GlassPanelSurface)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("x=${el.x.toInt()}u • $label", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                    IconButton(onClick = { placedElements.remove(el) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Remove", tint = Color(0xFFFF3B5C))
                                    }
                                }
                            }
                        }
                    }

                    Text("Saved Custom Stages (${uiState.customLevels.size})", style = MaterialTheme.typography.titleMedium, color = ToxicEmerald)
                    LazyColumn(modifier = Modifier.weight(0.45f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(uiState.customLevels) { saved ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = GlassPanelSurface),
                                border = BorderStroke(1.dp, ToxicEmerald.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${saved.name} (${saved.bpm} BPM)", style = MaterialTheme.typography.bodyMedium, color = Color.White, modifier = Modifier.weight(1f))
                                    Row {
                                        IconButton(onClick = { onPlaytest(onLoadEntity(saved)) }) {
                                            Icon(Icons.Filled.PlayArrow, contentDescription = strings.editorPlaytest, tint = ToxicEmerald)
                                        }
                                        IconButton(onClick = { onDeleteEntity(saved.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color(0xFFFF3B5C))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
