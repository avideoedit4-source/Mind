package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.MindcraftRepository
import com.example.data.SettingsDataStore
import com.example.data.TerrainGenerator
import com.example.model.AudioSettingsState
import com.example.model.BlockType
import com.example.model.CraftingRecipe
import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.model.GameSettingsState
import com.example.model.GraphicsSettingsState
import com.example.model.MindcraftCatalog
import com.example.model.MobEntity
import com.example.model.VoxelPos
import com.example.model.WorldInfo
import com.example.model.WorldType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class InGameUiState(
    val activeWorldId: String = "world_emerald_valley",
    val worldName: String = "Emerald Valley",
    val gameMode: GameMode = GameMode.SURVIVAL,
    val health: Int = 20,
    val maxHealth: Int = 20,
    val hunger: Int = 18,
    val maxHunger: Int = 20,
    val playerX: Float = 0.5f,
    val playerY: Float = 4.0f,
    val playerZ: Float = 0.5f,
    val velocityY: Float = 0f,
    val isGrounded: Boolean = true,
    val yaw: Float = 0.35f,
    val pitch: Float = -0.18f,
    val selectedHotbarIndex: Int = 1,
    val worldBlocks: Map<VoxelPos, BlockType> = emptyMap(),
    val targetBreakPos: VoxelPos? = null,
    val targetPlacePos: VoxelPos? = null,
    val mobs: List<MobEntity> = emptyList(),
    val swingProgress: Float = 0f,
    val showMapOverlay: Boolean = false,
    val isPaused: Boolean = false,
    val actionBanner: String? = null,
    val dayProgress: Float = 0.25f,
    val hasUnsavedChanges: Boolean = false
)

data class CraftingUiState(
    val gridSlots: List<BlockType?> = List(9) { null },
    val selectedPaletteItem: BlockType? = BlockType.OAK_LOG,
    val matchedRecipe: CraftingRecipe? = null,
    val craftFeedback: String? = null
)

class MindcraftViewModel(
    private val repository: MindcraftRepository,
    private val settingsStore: SettingsDataStore
) : ViewModel() {

    val worlds = repository.worlds
    val selectedWorldId = repository.selectedWorldId
    val selectedSkinId = repository.selectedSkinId
    val inventory = repository.inventory
    val servers = repository.servers
    val friends = repository.friends
    val mindcoins = repository.mindcoins
    val marketplaceItems = repository.marketplaceItems

    val gameSettings: StateFlow<GameSettingsState> = settingsStore.gameSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GameSettingsState())

    val audioSettings: StateFlow<AudioSettingsState> = settingsStore.audioSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AudioSettingsState())

    val graphicsSettings: StateFlow<GraphicsSettingsState> = settingsStore.graphicsSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GraphicsSettingsState())

    val languageCode: StateFlow<String> = settingsStore.languageCode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "en-US")

    private val _inGameState = MutableStateFlow(InGameUiState())
    val inGameState: StateFlow<InGameUiState> = _inGameState.asStateFlow()

    private val _craftingState = MutableStateFlow(CraftingUiState())
    val craftingState: StateFlow<CraftingUiState> = _craftingState.asStateFlow()

    private val _selectedInventorySlot = MutableStateFlow<Int?>(null)
    val selectedInventorySlot: StateFlow<Int?> = _selectedInventorySlot.asStateFlow()

    private val _hostWorldEnabled = MutableStateFlow(false)
    val hostWorldEnabled: StateFlow<Boolean> = _hostWorldEnabled.asStateFlow()

    private var joystickX = 0f
    private var joystickY = 0f
    private var simulationJob: Job? = null
    private var bannerJob: Job? = null
    private var customBlockOverrides = mutableMapOf<VoxelPos, BlockType?>()

    init {
        loadWorldIntoSession(worlds.value.first())
    }

    fun selectWorld(worldId: String) {
        repository.selectWorld(worldId)
    }

    fun startSelectedWorld() {
        val world = worlds.value.find { it.id == selectedWorldId.value } ?: worlds.value.first()
        loadWorldIntoSession(world)
    }

    fun createAndStartWorld(
        name: String,
        seed: String,
        gameMode: GameMode,
        difficulty: Difficulty,
        worldType: WorldType,
        bonusChest: Boolean
    ) {
        val world = repository.createWorld(name, seed, gameMode, difficulty, worldType, bonusChest)
        loadWorldIntoSession(world)
    }

    fun deleteWorld(worldId: String) {
        repository.deleteWorld(worldId)
    }

    fun loadWorldIntoSession(world: WorldInfo) {
        val baseBlocks = TerrainGenerator.generateWorldBlocks(world.seed, world.worldType)
        customBlockOverrides = world.customBlocks.toMutableMap()
        customBlockOverrides.forEach { (pos, block) ->
            if (block == null) baseBlocks.remove(pos) else baseBlocks[pos] = block
        }
        val spawnGround = findSurfaceY(baseBlocks, world.savedPlayerX, world.savedPlayerZ)
        val startY = maxOf(world.savedPlayerY, spawnGround)

        _inGameState.value = InGameUiState(
            activeWorldId = world.id,
            worldName = world.name,
            gameMode = world.gameMode,
            health = world.savedHealth,
            hunger = world.savedHunger,
            playerX = world.savedPlayerX,
            playerY = startY,
            playerZ = world.savedPlayerZ,
            worldBlocks = baseBlocks,
            mobs = repository.createStarterMobs(),
            isPaused = false,
            showMapOverlay = false,
            hasUnsavedChanges = false
        )
        recomputeRaycast()
        startSimulationLoop()
    }

    fun setGamePaused(paused: Boolean) {
        _inGameState.update { it.copy(isPaused = paused) }
    }

    fun toggleMapOverlay() {
        _inGameState.update { it.copy(showMapOverlay = !it.showMapOverlay) }
    }

    fun updateJoystick(dx: Float, dy: Float) {
        joystickX = dx.coerceIn(-1f, 1f)
        joystickY = dy.coerceIn(-1f, 1f)
    }

    fun rotateCamera(deltaYaw: Float, deltaPitch: Float) {
        val sens = gameSettings.value.touchSensitivity
        _inGameState.update { state ->
            state.copy(
                yaw = state.yaw + deltaYaw * 0.0055f * sens,
                pitch = (state.pitch + deltaPitch * 0.0045f * sens).coerceIn(-1.15f, 1.15f)
            )
        }
        recomputeRaycast()
    }

    fun jump() {
        _inGameState.update { state ->
            if (state.isGrounded) {
                state.copy(velocityY = 0.24f, isGrounded = false)
            } else state
        }
    }

    fun selectHotbarSlot(index: Int) {
        _inGameState.update { it.copy(selectedHotbarIndex = index.coerceIn(0, 8)) }
    }

    fun attack() {
        triggerSwing()
        val state = _inGameState.value
        val lookX = sin(state.yaw) * cos(state.pitch)
        val lookZ = cos(state.yaw) * cos(state.pitch)

        var hitMobName: String? = null
        val updatedMobs = state.mobs.mapNotNull { mob ->
            val dx = mob.x - state.playerX
            val dy = mob.y - state.playerY
            val dz = mob.z - state.playerZ
            val dist = sqrt(dx * dx + dy * dy + dz * dz)
            val dot = if (dist > 0.01f) (dx * lookX + dz * lookZ) / dist else 1f
            if (dist < 4.5f && dot > 0.45f) {
                hitMobName = mob.name
                val remaining = mob.health - 4
                if (remaining <= 0) {
                    repository.addItemToInventory(BlockType.OAK_PLANKS, 1)
                    null
                } else {
                    mob.copy(
                        health = remaining,
                        x = (mob.x + lookX * 0.8f).coerceIn(-9f, 9f),
                        z = (mob.z + lookZ * 0.8f).coerceIn(-9f, 9f)
                    )
                }
            } else mob
        }

        if (hitMobName != null) {
            _inGameState.update { it.copy(mobs = updatedMobs, hasUnsavedChanges = true) }
            showActionBanner("Hit $hitMobName!")
        } else {
            showActionBanner("Swing!")
        }
    }

    fun breakTargetedBlock() {
        triggerSwing()
        val state = _inGameState.value
        val target = state.targetBreakPos ?: run {
            showActionBanner("Aim crosshair at a block to break")
            return
        }
        if (target.y <= 0) {
            showActionBanner("Bedrock layer cannot be broken")
            return
        }
        val broken = state.worldBlocks[target] ?: return
        val newBlocks = state.worldBlocks.toMutableMap()
        newBlocks.remove(target)
        customBlockOverrides[target] = null

        if (state.gameMode != GameMode.CREATIVE) {
            repository.addItemToInventory(broken, 1)
        }
        _inGameState.update {
            it.copy(
                worldBlocks = newBlocks,
                hunger = if (it.gameMode == GameMode.SURVIVAL) (it.hunger - 1).coerceAtLeast(4) else it.hunger,
                hasUnsavedChanges = true
            )
        }
        recomputeRaycast()
        showActionBanner("Collected ${broken.displayName}")
    }

    fun placeBlockAtTarget() {
        triggerSwing()
        val state = _inGameState.value
        val placePos = state.targetPlacePos ?: run {
            showActionBanner("Aim at a block face to place")
            return
        }
        val selectedSlot = inventory.value.getOrNull(state.selectedHotbarIndex)
        val blockToPlace = selectedSlot?.item
        if (blockToPlace == null || !blockToPlace.isPlaceable) {
            showActionBanner("Select a placeable block in your hotbar")
            return
        }
        // Prevent placing inside player's body
        val px = floor(state.playerX).toInt()
        val pz = floor(state.playerZ).toInt()
        val py = floor(state.playerY).toInt()
        if (placePos.x == px && placePos.z == pz && (placePos.y == py || placePos.y == py + 1)) {
            showActionBanner("Step back to place block")
            return
        }

        if (state.gameMode != GameMode.CREATIVE) {
            val consumed = repository.consumeItemFromSlot(state.selectedHotbarIndex, 1)
            if (!consumed) {
                showActionBanner("Out of ${blockToPlace.displayName}")
                return
            }
        }

        val newBlocks = state.worldBlocks.toMutableMap()
        newBlocks[placePos] = blockToPlace
        customBlockOverrides[placePos] = blockToPlace

        _inGameState.update {
            it.copy(
                worldBlocks = newBlocks,
                hasUnsavedChanges = true
            )
        }
        recomputeRaycast()
        showActionBanner("Placed ${blockToPlace.displayName}")
    }

    fun saveActiveWorld() {
        val state = _inGameState.value
        repository.saveWorldSnapshot(
            worldId = state.activeWorldId,
            customBlocks = customBlockOverrides.toMap(),
            playerX = state.playerX,
            playerY = state.playerY,
            playerZ = state.playerZ,
            health = state.health,
            hunger = state.hunger
        )
        _inGameState.update { it.copy(hasUnsavedChanges = false) }
        showActionBanner("World saved!")
    }

    fun onInventorySlotTapped(slotIndex: Int) {
        val current = _selectedInventorySlot.value
        if (current == null) {
            _selectedInventorySlot.value = slotIndex
        } else {
            repository.swapSlots(current, slotIndex)
            _selectedInventorySlot.value = null
        }
    }

    fun clearInventorySelection() {
        _selectedInventorySlot.value = null
    }

    fun selectCraftingPaletteItem(item: BlockType?) {
        _craftingState.update { it.copy(selectedPaletteItem = item, craftFeedback = null) }
    }

    fun toggleCraftingGridCell(index: Int) {
        _craftingState.update { state ->
            val updated = state.gridSlots.toMutableList()
            updated[index] = if (updated[index] == state.selectedPaletteItem) null else state.selectedPaletteItem
            val matched = findMatchingRecipe(updated)
            state.copy(gridSlots = updated, matchedRecipe = matched, craftFeedback = null)
        }
    }

    fun fillCraftingRecipe(recipe: CraftingRecipe) {
        _craftingState.update { state ->
            state.copy(
                gridSlots = recipe.pattern,
                matchedRecipe = recipe,
                craftFeedback = null
            )
        }
    }

    fun clearCraftingGrid() {
        _craftingState.update {
            it.copy(gridSlots = List(9) { null }, matchedRecipe = null, craftFeedback = null)
        }
    }

    fun craftCurrentRecipe() {
        val state = _craftingState.value
        val recipe = state.matchedRecipe ?: return

        // Verify inventory has required ingredients
        val requiredCounts = recipe.pattern.filterNotNull().groupingBy { it }.eachCount()
        val inv = inventory.value
        val missing = requiredCounts.entries.firstOrNull { (block, needed) ->
            inv.filter { it.item == block }.sumOf { it.count } < needed
        }
        if (missing != null) {
            _craftingState.update {
                it.copy(craftFeedback = "Need ${missing.value}x ${missing.key.displayName} in Inventory")
            }
            return
        }

        requiredCounts.forEach { (block, needed) ->
            repository.consumeItemType(block, needed)
        }
        repository.addItemToInventory(recipe.output, recipe.outputCount)
        _craftingState.update {
            it.copy(craftFeedback = "Crafted ${recipe.outputCount}x ${recipe.output.displayName}!")
        }
    }

    fun selectSkin(skinId: String) {
        repository.selectSkin(skinId)
    }

    fun toggleHostWorld(enabled: Boolean) {
        _hostWorldEnabled.value = enabled
    }

    fun addServer(name: String, code: String) {
        repository.addMultiplayerServer(name, code)
    }

    fun toggleFriendInvite(friendId: String) {
        repository.toggleFriendInvite(friendId)
    }

    fun addFriend(gamerTag: String) {
        repository.addFriend(gamerTag)
    }

    fun unlockOrEquipMarketplaceItem(itemId: String) {
        repository.unlockOrEquipMarketplaceItem(itemId)
    }

    fun updateGameSettings(newState: GameSettingsState) {
        viewModelScope.launch { settingsStore.updateGameSettings(newState) }
    }

    fun updateAudioSettings(newState: AudioSettingsState) {
        viewModelScope.launch { settingsStore.updateAudioSettings(newState) }
    }

    fun updateGraphicsSettings(newState: GraphicsSettingsState) {
        viewModelScope.launch { settingsStore.updateGraphicsSettings(newState) }
    }

    fun updateLanguage(code: String) {
        viewModelScope.launch { settingsStore.updateLanguage(code) }
    }

    fun stopSimulationLoop() {
        simulationJob?.cancel()
        simulationJob = null
    }

    private fun startSimulationLoop() {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            var tick = 0
            while (true) {
                delay(33L) // ~30Hz simulation step
                val state = _inGameState.value
                if (!state.isPaused) {
                    tick++
                    stepPhysics(tick)
                }
            }
        }
    }

    private fun stepPhysics(tick: Int) {
        _inGameState.update { state ->
            val forward = -joystickY
            val strafe = joystickX
            val speed = 0.14f

            val sinY = sin(state.yaw)
            val cosY = cos(state.yaw)

            val moveDx = (forward * sinY + strafe * cosY) * speed
            val moveDz = (forward * cosY - strafe * sinY) * speed

            var nextX = (state.playerX + moveDx).coerceIn(-9.5f, 9.5f)
            var nextZ = (state.playerZ + moveDz).coerceIn(-9.5f, 9.5f)

            val currentGround = findSurfaceY(state.worldBlocks, state.playerX, state.playerZ)
            val targetGround = findSurfaceY(state.worldBlocks, nextX, nextZ)

            var nextY = state.playerY
            var nextVy = state.velocityY
            var grounded = state.isGrounded

            // Auto-jump or block collision check
            if (targetGround - state.playerY > 1.15f) {
                nextX = state.playerX
                nextZ = state.playerZ
            } else if (targetGround - state.playerY > 0.1f && gameSettings.value.autoJump && grounded) {
                nextVy = 0.20f
                grounded = false
            }

            val resolvedGround = findSurfaceY(state.worldBlocks, nextX, nextZ)
            nextVy -= 0.022f
            nextY += nextVy

            if (nextY <= resolvedGround) {
                nextY = resolvedGround
                nextVy = 0f
                grounded = true
            } else {
                grounded = false
            }

            // Gentle mob wander every few ticks
            val updatedMobs = if (tick % 4 == 0) {
                state.mobs.mapIndexed { idx, mob ->
                    val angle = mob.heading + sin((tick + idx * 19) * 0.05f) * 0.15f
                    val mx = (mob.x + sin(angle) * 0.04f).coerceIn(-8.5f, 8.5f)
                    val mz = (mob.z + cos(angle) * 0.04f).coerceIn(-8.5f, 8.5f)
                    val my = findSurfaceY(state.worldBlocks, mx, mz)
                    mob.copy(x = mx, y = my, z = mz, heading = angle)
                }
            } else state.mobs

            val nextSwing = (state.swingProgress - 0.15f).coerceAtLeast(0f)
            val nextDay = (state.dayProgress + 0.00025f) % 1.0f

            // Peaceful regen
            val nextHealth = if (tick % 90 == 0 && gameSettings.value.peacefulRegen && state.health < state.maxHealth) {
                (state.health + 1).coerceAtMost(state.maxHealth)
            } else state.health

            state.copy(
                playerX = nextX,
                playerY = nextY,
                playerZ = nextZ,
                velocityY = nextVy,
                isGrounded = grounded,
                mobs = updatedMobs,
                swingProgress = nextSwing,
                dayProgress = nextDay,
                health = nextHealth
            )
        }
        recomputeRaycast()
    }

    private fun findSurfaceY(blocks: Map<VoxelPos, BlockType>, x: Float, z: Float): Float {
        val bx = floor(x).toInt()
        val bz = floor(z).toInt()
        val topSolidY = blocks.entries
            .filter { it.key.x == bx && it.key.z == bz && it.value.isSolid }
            .maxOfOrNull { it.key.y } ?: 0
        return (topSolidY + 1).toFloat()
    }

    private fun recomputeRaycast() {
        val state = _inGameState.value
        val eyeX = state.playerX
        val eyeY = state.playerY + 1.45f
        val eyeZ = state.playerZ

        val cosPitch = cos(state.pitch)
        val dirX = sin(state.yaw) * cosPitch
        val dirY = sin(state.pitch)
        val dirZ = cos(state.yaw) * cosPitch

        var prevEmpty: VoxelPos? = null
        var hitPos: VoxelPos? = null

        var t = 0.2f
        while (t <= 5.5f) {
            val rx = floor(eyeX + dirX * t).toInt()
            val ry = floor(eyeY + dirY * t).toInt()
            val rz = floor(eyeZ + dirZ * t).toInt()
            val pos = VoxelPos(rx, ry, rz)
            val block = state.worldBlocks[pos]
            if (block != null && block != BlockType.WATER) {
                hitPos = pos
                break
            } else {
                prevEmpty = pos
            }
            t += 0.12f
        }

        _inGameState.update {
            it.copy(
                targetBreakPos = hitPos,
                targetPlacePos = if (hitPos != null) prevEmpty else null
            )
        }
    }

    private fun triggerSwing() {
        _inGameState.update { it.copy(swingProgress = 1f) }
    }

    private fun showActionBanner(message: String) {
        bannerJob?.cancel()
        _inGameState.update { it.copy(actionBanner = message) }
        bannerJob = viewModelScope.launch {
            delay(1800L)
            _inGameState.update { it.copy(actionBanner = null) }
        }
    }

    private fun findMatchingRecipe(grid: List<BlockType?>): CraftingRecipe? {
        return MindcraftCatalog.craftingRecipes.firstOrNull { recipe ->
            if (recipe.id == "oak_planks") {
                val nonNull = grid.filterNotNull()
                nonNull.size == 1 && nonNull.first() == BlockType.OAK_LOG
            } else {
                recipe.pattern == grid
            }
        }
    }

    class Factory(
        private val repository: MindcraftRepository,
        private val settingsStore: SettingsDataStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MindcraftViewModel(repository, settingsStore) as T
        }
    }
}
