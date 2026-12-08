package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.core.localization.AppLanguage
import com.example.game.model.GameMode
import com.example.game.model.SkinsCatalog
import com.example.ui.screens.AboutCreditsScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.LevelEditorScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MissionsAchievementsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopGarageScreen
import com.example.ui.screens.SplashIntroScreen
import com.example.ui.screens.StatsAnalyticsScreen
import com.example.ui.screens.WorldLevelSelectScreen
import com.example.ui.theme.NeonPulseTheme

object Routes {
    const val SPLASH = "splash"
    const val MAIN_MENU = "main_menu"
    const val WORLDS = "worlds"
    const val GAMEPLAY = "gameplay"
    const val GARAGE = "garage"
    const val SHOP = "shop"
    const val MISSIONS = "missions"
    const val ACHIEVEMENTS = "achievements"
    const val STATS = "stats"
    const val EDITOR = "editor"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val CREDITS = "credits"
}

@Composable
fun NeonPulseApp(viewModel: NeonPulseViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val activeSession by viewModel.activeSession.collectAsState()
    val isNewRecord by viewModel.lastRunNewRecord.collectAsState()
    val statusBanner by viewModel.statusBanner.collectAsState()

    val navController = rememberNavController()
    val isPersian = uiState.settings.language == AppLanguage.PERSIAN
    val themeAccent = SkinsCatalog.findById(uiState.profile.equippedColorThemeId).primaryColor

    NeonPulseTheme(
        isPersian = isPersian,
        uiScale = uiState.settings.uiScale,
        accentOverride = themeAccent
    ) {
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH
        ) {
            composable(Routes.SPLASH) {
                SplashIntroScreen(
                    uiState = uiState,
                    onFinished = {
                        navController.navigate(Routes.MAIN_MENU) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.MAIN_MENU) {
                MainMenuScreen(
                    uiState = uiState,
                    onPlayMode = { mode, levelId ->
                        viewModel.playClick()
                        if (mode == GameMode.ENDLESS_RUN) {
                            viewModel.startEndlessRun()
                        } else {
                            viewModel.startCampaignStage(levelId, mode)
                        }
                        navController.navigate(Routes.GAMEPLAY)
                    },
                    onOpenWorlds = { viewModel.playClick(); navController.navigate(Routes.WORLDS) },
                    onOpenGarage = { viewModel.playClick(); navController.navigate(Routes.GARAGE) },
                    onOpenShop = { viewModel.playClick(); navController.navigate(Routes.SHOP) },
                    onOpenMissions = { viewModel.playClick(); navController.navigate(Routes.MISSIONS) },
                    onOpenAchievements = { viewModel.playClick(); navController.navigate(Routes.ACHIEVEMENTS) },
                    onOpenStats = { viewModel.playClick(); navController.navigate(Routes.STATS) },
                    onOpenEditor = { viewModel.playClick(); navController.navigate(Routes.EDITOR) },
                    onOpenSettings = { viewModel.playClick(); navController.navigate(Routes.SETTINGS) },
                    onOpenAbout = { viewModel.playClick(); navController.navigate(Routes.ABOUT) },
                    onOpenCredits = { viewModel.playClick(); navController.navigate(Routes.CREDITS) }
                )
            }

            composable(Routes.WORLDS) {
                WorldLevelSelectScreen(
                    uiState = uiState,
                    onPlayLevel = { levelId, mode ->
                        viewModel.playClick()
                        viewModel.startCampaignStage(levelId, mode)
                        navController.navigate(Routes.GAMEPLAY)
                    },
                    onUnlockWorld = { worldId ->
                        viewModel.playClick()
                        viewModel.unlockWorldEarly(worldId)
                    },
                    onBack = {
                        viewModel.playClick()
                        navController.popBackStack()
                    }
                )
            }

            composable(Routes.GAMEPLAY) {
                val session = activeSession
                if (session != null) {
                    GameplayScreen(
                        uiState = uiState,
                        session = session,
                        engine = viewModel.gameEngine,
                        audioEngine = viewModel.audioEngine,
                        isNewRecord = isNewRecord,
                        onActivateAbility = { viewModel.onAbilityActivated() },
                        onRunEnded = { completed, deaths ->
                            viewModel.recordOutcome(completed, deaths)
                        },
                        onSwitchPractice = {
                            viewModel.playClick()
                            viewModel.switchActiveModeToPractice()
                        },
                        onOpenSettings = {
                            viewModel.playClick()
                            navController.navigate(Routes.SETTINGS)
                        },
                        onLevelSelect = {
                            viewModel.playClick()
                            viewModel.enterMenuMusic()
                            navController.navigate(Routes.WORLDS) {
                                popUpTo(Routes.MAIN_MENU) { inclusive = false }
                            }
                        },
                        onMainMenu = {
                            viewModel.playClick()
                            viewModel.enterMenuMusic()
                            navController.popBackStack(Routes.MAIN_MENU, inclusive = false)
                        },
                        onPlayNextLevel = { nextSpec ->
                            viewModel.playClick()
                            viewModel.startLevelSpec(nextSpec, session.mode, isCustom = false)
                        }
                    )
                }
            }

            composable(Routes.GARAGE) {
                ShopGarageScreen(
                    uiState = uiState,
                    initialShopMode = false,
                    statusBanner = statusBanner,
                    onDismissBanner = { viewModel.clearBanner() },
                    onPurchaseOrEquip = { viewModel.purchaseOrEquipCosmetic(it) },
                    onSelectAbility = { viewModel.unlockOrEquipAbility(it) },
                    onBack = { viewModel.playClick(); navController.popBackStack() }
                )
            }

            composable(Routes.SHOP) {
                ShopGarageScreen(
                    uiState = uiState,
                    initialShopMode = true,
                    statusBanner = statusBanner,
                    onDismissBanner = { viewModel.clearBanner() },
                    onPurchaseOrEquip = { viewModel.purchaseOrEquipCosmetic(it) },
                    onSelectAbility = { viewModel.unlockOrEquipAbility(it) },
                    onBack = { viewModel.playClick(); navController.popBackStack() }
                )
            }

            composable(Routes.MISSIONS) {
                MissionsAchievementsScreen(
                    uiState = uiState,
                    initialTabAchievements = false,
                    onClaimMission = { viewModel.claimMission(it) },
                    onBack = { viewModel.playClick(); navController.popBackStack() }
                )
            }

            composable(Routes.ACHIEVEMENTS) {
                MissionsAchievementsScreen(
                    uiState = uiState,
                    initialTabAchievements = true,
                    onClaimMission = { viewModel.claimMission(it) },
                    onBack = { viewModel.playClick(); navController.popBackStack() }
                )
            }

            composable(Routes.STATS) {
                StatsAnalyticsScreen(
                    uiState = uiState,
                    onBack = { viewModel.playClick(); navController.popBackStack() }
                )
            }

            composable(Routes.EDITOR) {
                LevelEditorScreen(
                    uiState = uiState,
                    onValidate = { viewModel.validateCustomLevel(it) },
                    onSave = { id, name, wId, bpm, els -> viewModel.saveCustomLevel(id, name, wId, bpm, els) },
                    onPlaytest = { spec ->
                        viewModel.playClick()
                        viewModel.startLevelSpec(spec, GameMode.CLASSIC, isCustom = true)
                        navController.navigate(Routes.GAMEPLAY)
                    },
                    onLoadEntity = { viewModel.loadCustomLevelSpec(it) },
                    onDeleteEntity = { viewModel.deleteCustomLevel(it) },
                    onBack = { viewModel.playClick(); navController.popBackStack() }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    uiState = uiState,
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onBack = { viewModel.playClick(); navController.popBackStack() }
                )
            }

            composable(Routes.ABOUT) {
                AboutCreditsScreen(
                    uiState = uiState,
                    showCreditsMode = false,
                    onBack = { viewModel.playClick(); navController.popBackStack() }
                )
            }

            composable(Routes.CREDITS) {
                AboutCreditsScreen(
                    uiState = uiState,
                    showCreditsMode = true,
                    onBack = { viewModel.playClick(); navController.popBackStack() }
                )
            }
        }
    }
}
