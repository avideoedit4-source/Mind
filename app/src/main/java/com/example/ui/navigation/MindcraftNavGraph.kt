package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.model.MindcraftCatalog
import com.example.ui.screens.AudioSettingsScreen
import com.example.ui.screens.CharacterSelectionScreen
import com.example.ui.screens.CraftingTableScreen
import com.example.ui.screens.CreateNewWorldScreen
import com.example.ui.screens.ExitGameScreen
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.GameSettingsScreen
import com.example.ui.screens.GraphicsSettingsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.LanguageSettingsScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.MultiplayerScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.SaveWorldScreen
import com.example.ui.screens.SettingsHubScreen
import com.example.ui.screens.WorldSelectionScreen
import com.example.ui.viewmodel.MindcraftViewModel

object MindcraftRoutes {
    const val HOME = "home"
    const val GAME = "game_screen_3d"
    const val CREATE_NEW_WORLD = "create_new_world"
    const val WORLD_SELECTION = "world_selection"
    const val CHARACTER_SELECTION = "character_selection"
    const val INVENTORY = "inventory"
    const val CRAFTING_TABLE = "crafting_table"
    const val MULTIPLAYER = "multiplayer"
    const val FRIENDS = "friends"
    const val MARKETPLACE = "marketplace"
    const val SETTINGS = "settings"
    const val GAME_SETTINGS = "game_settings"
    const val AUDIO_SETTINGS = "audio_settings"
    const val GRAPHICS_SETTINGS = "graphics_settings"
    const val LANGUAGE_SETTINGS = "language_settings"
    const val PRIVACY_POLICY = "privacy_policy"
    const val SAVE_WORLD = "save_world"
    const val EXIT_GAME_HOME = "exit_game_home"
    const val EXIT_GAME_SESSION = "exit_game_session"
}

@Composable
fun MindcraftNavGraph(
    viewModel: MindcraftViewModel,
    onQuitApplication: () -> Unit
) {
    val navController = rememberNavController()

    val worlds by viewModel.worlds.collectAsStateWithLifecycle()
    val selectedWorldId by viewModel.selectedWorldId.collectAsStateWithLifecycle()
    val selectedSkinId by viewModel.selectedSkinId.collectAsStateWithLifecycle()
    val inventory by viewModel.inventory.collectAsStateWithLifecycle()
    val selectedInventorySlot by viewModel.selectedInventorySlot.collectAsStateWithLifecycle()
    val servers by viewModel.servers.collectAsStateWithLifecycle()
    val friends by viewModel.friends.collectAsStateWithLifecycle()
    val mindcoins by viewModel.mindcoins.collectAsStateWithLifecycle()
    val marketplaceItems by viewModel.marketplaceItems.collectAsStateWithLifecycle()
    val hostWorldEnabled by viewModel.hostWorldEnabled.collectAsStateWithLifecycle()
    val inGameState by viewModel.inGameState.collectAsStateWithLifecycle()
    val craftingState by viewModel.craftingState.collectAsStateWithLifecycle()
    val gameSettings by viewModel.gameSettings.collectAsStateWithLifecycle()
    val audioSettings by viewModel.audioSettings.collectAsStateWithLifecycle()
    val graphicsSettings by viewModel.graphicsSettings.collectAsStateWithLifecycle()
    val languageCode by viewModel.languageCode.collectAsStateWithLifecycle()

    val activeWorld = worlds.find { it.id == selectedWorldId } ?: worlds.first()
    val activeSkin = MindcraftCatalog.defaultSkins.find { it.id == selectedSkinId }
        ?: MindcraftCatalog.defaultSkins.first()

    NavHost(
        navController = navController,
        startDestination = MindcraftRoutes.HOME
    ) {
        composable(MindcraftRoutes.HOME) {
            HomeScreen(
                activeWorld = activeWorld,
                activeSkin = activeSkin,
                mindcoins = mindcoins,
                onPlayGame = {
                    viewModel.startSelectedWorld()
                    navController.navigate(MindcraftRoutes.GAME)
                },
                onCreateNewWorld = { navController.navigate(MindcraftRoutes.CREATE_NEW_WORLD) },
                onSelectWorld = { navController.navigate(MindcraftRoutes.WORLD_SELECTION) },
                onMultiplayer = { navController.navigate(MindcraftRoutes.MULTIPLAYER) },
                onCharacter = { navController.navigate(MindcraftRoutes.CHARACTER_SELECTION) },
                onMarketplace = { navController.navigate(MindcraftRoutes.MARKETPLACE) },
                onSettings = { navController.navigate(MindcraftRoutes.SETTINGS) },
                onExitGame = { navController.navigate(MindcraftRoutes.EXIT_GAME_HOME) }
            )
        }

        composable(MindcraftRoutes.GAME) {
            GameScreen(
                gameState = inGameState,
                inventory = inventory,
                gameSettings = gameSettings,
                graphicsSettings = graphicsSettings,
                onJoystickMove = viewModel::updateJoystick,
                onCameraDrag = viewModel::rotateCamera,
                onJump = viewModel::jump,
                onAttack = viewModel::attack,
                onBreakBlock = viewModel::breakTargetedBlock,
                onPlaceBlock = viewModel::placeBlockAtTarget,
                onSelectHotbar = viewModel::selectHotbarSlot,
                onOpenInventory = {
                    viewModel.clearInventorySelection()
                    navController.navigate(MindcraftRoutes.INVENTORY)
                },
                onOpenCrafting = { navController.navigate(MindcraftRoutes.CRAFTING_TABLE) },
                onToggleMap = viewModel::toggleMapOverlay,
                onPauseChange = viewModel::setGamePaused,
                onSaveWorld = {
                    viewModel.saveActiveWorld()
                    navController.navigate(MindcraftRoutes.SAVE_WORLD)
                },
                onOpenSettings = { navController.navigate(MindcraftRoutes.GAME_SETTINGS) },
                onExitToHome = { navController.navigate(MindcraftRoutes.EXIT_GAME_SESSION) }
            )
        }

        composable(MindcraftRoutes.CREATE_NEW_WORLD) {
            CreateNewWorldScreen(
                onBack = { navController.popBackStack() },
                onCreateAndPlay = { name, seed, mode, difficulty, worldType, bonusChest ->
                    viewModel.createAndStartWorld(name, seed, mode, difficulty, worldType, bonusChest)
                    navController.navigate(MindcraftRoutes.GAME) {
                        popUpTo(MindcraftRoutes.HOME)
                    }
                }
            )
        }

        composable(MindcraftRoutes.WORLD_SELECTION) {
            WorldSelectionScreen(
                worlds = worlds,
                selectedWorldId = selectedWorldId,
                onBack = { navController.popBackStack() },
                onSelectWorld = viewModel::selectWorld,
                onPlayWorld = { world ->
                    viewModel.selectWorld(world.id)
                    viewModel.loadWorldIntoSession(world)
                    navController.navigate(MindcraftRoutes.GAME) {
                        popUpTo(MindcraftRoutes.HOME)
                    }
                },
                onCreateNewWorld = { navController.navigate(MindcraftRoutes.CREATE_NEW_WORLD) },
                onDeleteWorld = viewModel::deleteWorld
            )
        }

        composable(MindcraftRoutes.CHARACTER_SELECTION) {
            CharacterSelectionScreen(
                selectedSkinId = selectedSkinId,
                onSelectSkin = viewModel::selectSkin,
                onBack = { navController.popBackStack() }
            )
        }

        composable(MindcraftRoutes.INVENTORY) {
            InventoryScreen(
                inventory = inventory,
                selectedSlotIndex = selectedInventorySlot,
                activeSkin = activeSkin,
                onSlotTapped = viewModel::onInventorySlotTapped,
                onOpenCraftingTable = { navController.navigate(MindcraftRoutes.CRAFTING_TABLE) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(MindcraftRoutes.CRAFTING_TABLE) {
            CraftingTableScreen(
                craftingState = craftingState,
                inventory = inventory,
                onSelectPaletteItem = viewModel::selectCraftingPaletteItem,
                onToggleGridCell = viewModel::toggleCraftingGridCell,
                onFillRecipe = viewModel::fillCraftingRecipe,
                onClearGrid = viewModel::clearCraftingGrid,
                onCraft = viewModel::craftCurrentRecipe,
                onBack = { navController.popBackStack() }
            )
        }

        composable(MindcraftRoutes.MULTIPLAYER) {
            MultiplayerScreen(
                servers = servers,
                hostWorldEnabled = hostWorldEnabled,
                onToggleHostWorld = viewModel::toggleHostWorld,
                onAddServer = viewModel::addServer,
                onJoinServer = {
                    viewModel.startSelectedWorld()
                    navController.navigate(MindcraftRoutes.GAME) {
                        popUpTo(MindcraftRoutes.HOME)
                    }
                },
                onOpenFriends = { navController.navigate(MindcraftRoutes.FRIENDS) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(MindcraftRoutes.FRIENDS) {
            FriendsScreen(
                friends = friends,
                onToggleInvite = viewModel::toggleFriendInvite,
                onAddFriend = viewModel::addFriend,
                onJoinFriendWorld = {
                    viewModel.startSelectedWorld()
                    navController.navigate(MindcraftRoutes.GAME) {
                        popUpTo(MindcraftRoutes.HOME)
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(MindcraftRoutes.MARKETPLACE) {
            MarketplaceScreen(
                mindcoins = mindcoins,
                items = marketplaceItems,
                onUnlockOrEquip = viewModel::unlockOrEquipMarketplaceItem,
                onBack = { navController.popBackStack() }
            )
        }

        composable(MindcraftRoutes.SETTINGS) {
            SettingsHubScreen(
                onOpenGameSettings = { navController.navigate(MindcraftRoutes.GAME_SETTINGS) },
                onOpenAudioSettings = { navController.navigate(MindcraftRoutes.AUDIO_SETTINGS) },
                onOpenGraphicsSettings = { navController.navigate(MindcraftRoutes.GRAPHICS_SETTINGS) },
                onOpenLanguageSettings = { navController.navigate(MindcraftRoutes.LANGUAGE_SETTINGS) },
                onOpenPrivacyPolicy = { navController.navigate(MindcraftRoutes.PRIVACY_POLICY) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(MindcraftRoutes.GAME_SETTINGS) {
            GameSettingsScreen(
                state = gameSettings,
                onUpdate = viewModel::updateGameSettings,
                onBack = { navController.popBackStack() }
            )
        }

        composable(MindcraftRoutes.AUDIO_SETTINGS) {
            AudioSettingsScreen(
                state = audioSettings,
                onUpdate = viewModel::updateAudioSettings,
                onBack = { navController.popBackStack() }
            )
        }

        composable(MindcraftRoutes.GRAPHICS_SETTINGS) {
            GraphicsSettingsScreen(
                state = graphicsSettings,
                onUpdate = viewModel::updateGraphicsSettings,
                onBack = { navController.popBackStack() }
            )
        }

        composable(MindcraftRoutes.LANGUAGE_SETTINGS) {
            LanguageSettingsScreen(
                selectedLanguageCode = languageCode,
                onSelectLanguage = viewModel::updateLanguage,
                onBack = { navController.popBackStack() }
            )
        }

        composable(MindcraftRoutes.PRIVACY_POLICY) {
            PrivacyPolicyScreen(onBack = { navController.popBackStack() })
        }

        composable(MindcraftRoutes.SAVE_WORLD) {
            SaveWorldScreen(
                gameState = inGameState,
                onSaveNow = viewModel::saveActiveWorld,
                onResumeGame = {
                    viewModel.setGamePaused(false)
                    navController.popBackStack(MindcraftRoutes.GAME, inclusive = false)
                },
                onExitToHome = {
                    viewModel.stopSimulationLoop()
                    navController.popBackStack(MindcraftRoutes.HOME, inclusive = false)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(MindcraftRoutes.EXIT_GAME_HOME) {
            ExitGameScreen(
                activeWorldName = activeWorld.name,
                hasUnsavedChanges = false,
                fromInGame = false,
                onSaveAndReturnHome = {},
                onReturnHome = { navController.popBackStack(MindcraftRoutes.HOME, inclusive = false) },
                onQuitApplication = onQuitApplication,
                onBack = { navController.popBackStack() }
            )
        }

        composable(MindcraftRoutes.EXIT_GAME_SESSION) {
            ExitGameScreen(
                activeWorldName = inGameState.worldName,
                hasUnsavedChanges = inGameState.hasUnsavedChanges,
                fromInGame = true,
                onSaveAndReturnHome = {
                    viewModel.saveActiveWorld()
                    viewModel.stopSimulationLoop()
                    navController.popBackStack(MindcraftRoutes.HOME, inclusive = false)
                },
                onReturnHome = {
                    viewModel.stopSimulationLoop()
                    navController.popBackStack(MindcraftRoutes.HOME, inclusive = false)
                },
                onQuitApplication = {
                    viewModel.saveActiveWorld()
                    onQuitApplication()
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
