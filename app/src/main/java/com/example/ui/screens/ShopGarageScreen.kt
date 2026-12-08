package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.game.model.CosmeticCategory
import com.example.game.model.CosmeticItem
import com.example.game.model.SkinsCatalog
import com.example.game.model.SpecialAbility
import com.example.game.renderer.PlayerCubeRenderer.drawPulseCube
import com.example.ui.NeonPulseUiState
import com.example.ui.theme.DeepSpaceObsidian
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.PulseCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.ToxicEmerald

@Composable
fun ShopGarageScreen(
    uiState: NeonPulseUiState,
    initialShopMode: Boolean,
    statusBanner: String?,
    onDismissBanner: () -> Unit,
    onPurchaseOrEquip: (CosmeticItem) -> Unit,
    onSelectAbility: (SpecialAbility) -> Unit,
    onBack: () -> Unit
) {
    val strings = uiState.strings
    val isFa = uiState.settings.language == AppLanguage.PERSIAN
    var selectedTab by remember { mutableStateOf(CosmeticCategory.SKIN) }
    var showAbilities by remember { mutableStateOf(false) }
    var previewItem by remember { mutableStateOf(uiState.equippedSkin) }
    var confirmItem by remember { mutableStateOf<CosmeticItem?>(null) }

    val inf = rememberInfiniteTransition(label = "preview")
    val spin by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4500), RepeatMode.Restart),
        label = "spin"
    )

    val filteredItems = remember(selectedTab) {
        SkinsCatalog.allItems.filter { it.category == selectedTab }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1024), DeepSpaceObsidian)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Header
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
                        text = if (initialShopMode) strings.shop else strings.garage,
                        style = MaterialTheme.typography.headlineMedium,
                        color = PulseCyan
                    )
                }
                Surface(
                    color = GlassPanelSurface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Diamond, contentDescription = null, tint = SolarGold, modifier = Modifier.size(16.dp))
                        Text("${uiState.profile.crystals}", style = MaterialTheme.typography.labelLarge, color = SolarGold)
                    }
                }
            }

            // Category Tabs
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = showAbilities,
                        onClick = { showAbilities = true },
                        leadingIcon = { Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(strings.activeAbility) }
                    )
                }
                items(CosmeticCategory.entries) { cat ->
                    FilterChip(
                        selected = !showAbilities && selectedTab == cat,
                        onClick = { showAbilities = false; selectedTab = cat },
                        label = { Text(if (isFa) cat.labelFa else cat.labelEn) }
                    )
                }
            }

            // Main Split: Left 3D Preview + Right Items Grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live 3D Cube Preview Panel
                Card(
                    modifier = Modifier
                        .weight(0.32f)
                        .fillMaxHeight(),
                    colors = CardDefaults.cardColors(containerColor = GlassPanelSurface),
                    border = BorderStroke(1.dp, previewItem.primaryColor.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.previewCube, style = MaterialTheme.typography.labelLarge, color = PulseCyan)
                        Canvas(modifier = Modifier.fillMaxWidth().weight(1f)) {
                            val skinToShow = if (previewItem.category == CosmeticCategory.SKIN) previewItem else uiState.equippedSkin.copy(
                                primaryColor = previewItem.primaryColor,
                                secondaryColor = previewItem.secondaryColor
                            )
                            drawPulseCube(
                                center = Offset(size.width * 0.5f, size.height * 0.5f),
                                sizePx = size.minDimension * 0.48f,
                                rotationDeg = spin,
                                skin = skinToShow,
                                beatPulse = 0.45f,
                                glowEnabled = true
                            )
                        }
                        Text(
                            text = if (isFa) previewItem.nameFa else previewItem.nameEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        val note = if (isFa) previewItem.unlockNoteFa else previewItem.unlockNoteEn
                        if (note != null) {
                            Text(note, style = MaterialTheme.typography.labelSmall, color = SolarGold)
                        }
                    }
                }

                // Items or Abilities Grid
                if (showAbilities) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.weight(0.68f).fillMaxHeight(),
                        contentPadding = PaddingValues(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(SpecialAbility.entries) { ability ->
                            val owned = ability.costCrystals == 0 || uiState.unlockedCosmetics.contains("ability_unlock_${ability.id}")
                            val equipped = uiState.profile.equippedAbilityId == ability.id
                            Card(
                                colors = CardDefaults.cardColors(containerColor = GlassPanelSurface),
                                border = BorderStroke(1.5.dp, if (equipped) ability.color else ability.color.copy(alpha = 0.35f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(if (isFa) ability.nameFa else ability.nameEn, style = MaterialTheme.typography.titleMedium, color = ability.color)
                                    Text(if (isFa) ability.descFa else ability.descEn, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f), maxLines = 2)
                                    Button(
                                        onClick = { onSelectAbility(ability) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (equipped) ToxicEmerald else ability.color,
                                            contentColor = DeepSpaceObsidian
                                        ),
                                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                    ) {
                                        Text(
                                            when {
                                                equipped -> strings.equipped
                                                owned -> strings.equip
                                                else -> "${strings.buy} (${ability.costCrystals})"
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.weight(0.68f).fillMaxHeight(),
                        contentPadding = PaddingValues(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredItems) { item ->
                            val isOwned = item.price == 0 || uiState.unlockedCosmetics.contains(item.id)
                            val isEquipped = when (item.category) {
                                CosmeticCategory.SKIN -> uiState.profile.equippedSkinId == item.id
                                CosmeticCategory.TRAIL -> uiState.profile.equippedTrailId == item.id
                                CosmeticCategory.JUMP -> uiState.profile.equippedJumpEffectId == item.id
                                CosmeticCategory.DEATH -> uiState.profile.equippedDeathEffectId == item.id
                                CosmeticCategory.VICTORY -> uiState.profile.equippedVictoryEffectId == item.id
                                CosmeticCategory.COLOR_THEME -> uiState.profile.equippedColorThemeId == item.id
                                CosmeticCategory.ANIMATION -> uiState.profile.equippedAnimationId == item.id
                                CosmeticCategory.BACKGROUND -> uiState.profile.equippedBgThemeId == item.id
                            }

                            Card(
                                onClick = { previewItem = item },
                                colors = CardDefaults.cardColors(containerColor = GlassPanelSurface),
                                border = BorderStroke(if (isEquipped) 2.dp else 1.dp, if (isEquipped) ToxicEmerald else item.primaryColor.copy(alpha = 0.45f)),
                                modifier = Modifier.testTag("cosmetic_${item.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .background(item.primaryColor, RoundedCornerShape(4.dp))
                                        )
                                        if (isEquipped) {
                                            Icon(Icons.Filled.Check, contentDescription = strings.equipped, tint = ToxicEmerald, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Text(
                                        text = if (isFa) item.nameFa else item.nameEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Button(
                                        onClick = {
                                            previewItem = item
                                            if (isOwned) {
                                                onPurchaseOrEquip(item)
                                            } else {
                                                confirmItem = item
                                            }
                                        },
                                        enabled = !isEquipped,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isOwned) PulseCyan else SolarGold,
                                            contentColor = DeepSpaceObsidian
                                        ),
                                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                    ) {
                                        Text(
                                            text = when {
                                                isEquipped -> strings.equipped
                                                isOwned -> strings.equip
                                                item.id == "skin_persian_legend" -> strings.locked
                                                else -> "${item.price}"
                                            },
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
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

    if (confirmItem != null) {
        val target = confirmItem!!
        AlertDialog(
            onDismissRequest = { confirmItem = null },
            title = { Text("${strings.confirmPurchase}: ${if (isFa) target.nameFa else target.nameEn}") },
            text = { Text("${strings.confirmPurchaseBody} (${target.price} ${strings.crystalsLabel})") },
            confirmButton = {
                Button(onClick = {
                    onPurchaseOrEquip(target)
                    confirmItem = null
                }) { Text(strings.confirm) }
            },
            dismissButton = {
                OutlinedButton(onClick = { confirmItem = null }) { Text(strings.cancel) }
            }
        )
    }

    if (statusBanner != null) {
        AlertDialog(
            onDismissRequest = onDismissBanner,
            title = { Text(strings.appTitle) },
            text = { Text(statusBanner) },
            confirmButton = {
                TextButton(onClick = onDismissBanner) { Text("OK") }
            }
        )
    }
}
