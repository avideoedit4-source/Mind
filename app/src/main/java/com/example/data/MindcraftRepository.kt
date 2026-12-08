package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.BlockType
import com.example.model.Difficulty
import com.example.model.FriendProfile
import com.example.model.GameMode
import com.example.model.InventorySlot
import com.example.model.MarketplaceItem
import com.example.model.MindcraftCatalog
import com.example.model.MobEntity
import com.example.model.MultiplayerServer
import com.example.model.VoxelPos
import com.example.model.WorldInfo
import com.example.model.WorldType
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EmeraldPrimary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

object TerrainGenerator {
    fun generateWorldBlocks(seedStr: String, worldType: WorldType): MutableMap<VoxelPos, BlockType> {
        val seed = seedStr.hashCode()
        val blocks = mutableMapOf<VoxelPos, BlockType>()
        val radius = 10

        for (x in -radius..radius) {
            for (z in -radius..radius) {
                val height = when (worldType) {
                    WorldType.FLAT -> 2
                    WorldType.SKY_ISLANDS -> {
                        val dist = x * x + z * z
                        if (dist < 28 || ((x - 7) * (x - 7) + (z - 6) * (z - 6) < 16)) 3 else -1
                    }
                    WorldType.INFINITE -> {
                        val wave = sin((x + (seed % 17)) * 0.35) + cos((z + (seed % 13)) * 0.35)
                        (2.3 + wave * 1.1).roundToInt().coerceIn(1, 5)
                    }
                }
                if (height < 0) continue

                for (y in 0..height) {
                    val block = when {
                        y == 0 -> BlockType.STONE
                        y == height && worldType == WorldType.INFINITE && height == 1 && (x + z) % 3 == 0 -> BlockType.SAND
                        y == height -> BlockType.GRASS
                        y == height - 1 -> BlockType.DIRT
                        else -> if ((x * 7 + y * 13 + z * 5 + seed) % 11 == 0) BlockType.DIAMOND_ORE else BlockType.STONE
                    }
                    blocks[VoxelPos(x, y, z)] = block
                }

                // Water pond in infinite terrain
                if (worldType == WorldType.INFINITE && x in 3..5 && z in -4..-2) {
                    blocks[VoxelPos(x, 2, z)] = BlockType.WATER
                    blocks.remove(VoxelPos(x, 3, z))
                }
            }
        }

        // Place a starter voxel oak tree & crafting table landmark
        val treeBaseY = (blocks.keys.filter { it.x == -3 && it.z == -4 }.maxOfOrNull { it.y } ?: 2) + 1
        for (ty in treeBaseY..(treeBaseY + 2)) {
            blocks[VoxelPos(-3, ty, -4)] = BlockType.OAK_LOG
        }
        for (lx in -4..-2) {
            for (lz in -5..-3) {
                blocks[VoxelPos(lx, treeBaseY + 3, lz)] = BlockType.LEAVES
                if (lx == -3 || lz == -4) {
                    blocks[VoxelPos(lx, treeBaseY + 4, lz)] = BlockType.LEAVES
                }
            }
        }

        // Second tree on the other side
        val tree2Y = (blocks.keys.filter { it.x == 5 && it.z == 4 }.maxOfOrNull { it.y } ?: 2) + 1
        for (ty in tree2Y..(tree2Y + 2)) {
            blocks[VoxelPos(5, ty, 4)] = BlockType.OAK_LOG
        }
        for (lx in 4..6) {
            for (lz in 3..5) {
                blocks[VoxelPos(lx, tree2Y + 3, lz)] = BlockType.LEAVES
            }
        }

        // Starter campsite blocks near spawn
        val baseCenterY = blocks.keys.filter { it.x == 2 && it.z == 2 }.maxOfOrNull { it.y } ?: 2
        blocks[VoxelPos(2, baseCenterY + 1, 2)] = BlockType.CRAFTING_TABLE
        blocks[VoxelPos(3, baseCenterY + 1, 2)] = BlockType.CHEST
        blocks[VoxelPos(2, baseCenterY + 2, 2)] = BlockType.TORCH

        return blocks
    }
}

class MindcraftRepository {

    private val _worlds = MutableStateFlow(
        listOf(
            WorldInfo(
                id = "world_emerald_valley",
                name = "Emerald Valley",
                seed = "4829104",
                gameMode = GameMode.SURVIVAL,
                difficulty = Difficulty.NORMAL,
                worldType = WorldType.INFINITE,
                bonusChest = true,
                lastPlayed = "Today, 1:40 PM",
                sizeMb = "18.4 MB"
            ),
            WorldInfo(
                id = "world_sky_citadel",
                name = "Sky Citadel",
                seed = "SKY900",
                gameMode = GameMode.CREATIVE,
                difficulty = Difficulty.PEACEFUL,
                worldType = WorldType.SKY_ISLANDS,
                bonusChest = false,
                lastPlayed = "Yesterday",
                sizeMb = "11.2 MB"
            ),
            WorldInfo(
                id = "world_redstone_lab",
                name = "Builder Sandbox",
                seed = "FLAT2026",
                gameMode = GameMode.CREATIVE,
                difficulty = Difficulty.PEACEFUL,
                worldType = WorldType.FLAT,
                bonusChest = true,
                lastPlayed = "3 days ago",
                sizeMb = "6.8 MB"
            )
        )
    )
    val worlds: StateFlow<List<WorldInfo>> = _worlds.asStateFlow()

    private val _selectedWorldId = MutableStateFlow("world_emerald_valley")
    val selectedWorldId: StateFlow<String> = _selectedWorldId.asStateFlow()

    private val _selectedSkinId = MutableStateFlow(MindcraftCatalog.defaultSkins.first().id)
    val selectedSkinId: StateFlow<String> = _selectedSkinId.asStateFlow()

    private val _inventory = MutableStateFlow(createStarterInventory())
    val inventory: StateFlow<List<InventorySlot>> = _inventory.asStateFlow()

    private val _servers = MutableStateFlow(
        listOf(
            MultiplayerServer("srv_1", "Emerald Realms SMP", "Alexia_Builder", 14, 24, 28, GameMode.SURVIVAL, false, "EMR-409"),
            MultiplayerServer("srv_2", "SkyBlock Arena", "SkyForge", 8, 16, 42, GameMode.ADVENTURE, false, "SKY-882"),
            MultiplayerServer("srv_3", "Local Wi-Fi Valley", "Bram_Miner", 2, 8, 9, GameMode.CREATIVE, true, "LAN-101")
        )
    )
    val servers: StateFlow<List<MultiplayerServer>> = _servers.asStateFlow()

    private val _friends = MutableStateFlow(
        listOf(
            FriendProfile("fr_1", "VoxelNova", true, "Playing in Emerald Realms SMP", EmeraldPrimary),
            FriendProfile("fr_2", "BrickMaster99", true, "Building in Sky Citadel", DiamondCyan),
            FriendProfile("fr_3", "OakCrafter", true, "Online in Lobby", AmberGold),
            FriendProfile("fr_4", "CanyonScout", false, "Last seen 2h ago", Color(0xFF7B8FA1))
        )
    )
    val friends: StateFlow<List<FriendProfile>> = _friends.asStateFlow()

    private val _mindcoins = MutableStateFlow(1250)
    val mindcoins: StateFlow<Int> = _mindcoins.asStateFlow()

    private val _marketplaceItems = MutableStateFlow(
        listOf(
            MarketplaceItem("mp_1", "Crystal Cavern Adventure", "VoxelCraft Studios", "World", 0, "4.9", owned = true, equipped = false, accentColor = DiamondCyan),
            MarketplaceItem("mp_2", "Emerald Horizon Shaders", "BlockWorks", "Texture Pack", 420, "4.8", owned = false, equipped = false, accentColor = EmeraldPrimary),
            MarketplaceItem("mp_3", "Ancient Sandstone Temple", "SandCraft", "Adventure Map", 560, "4.7", owned = false, equipped = false, accentColor = Color(0xFFD99B4E)),
            MarketplaceItem("mp_4", "Astral Knight Skin Bundle", "PixelForge", "Skin Pack", 310, "4.9", owned = true, equipped = true, accentColor = Color(0xFF8C52FF))
        )
    )
    val marketplaceItems: StateFlow<List<MarketplaceItem>> = _marketplaceItems.asStateFlow()

    fun selectWorld(worldId: String) {
        _selectedWorldId.value = worldId
    }

    fun createWorld(
        name: String,
        seed: String,
        gameMode: GameMode,
        difficulty: Difficulty,
        worldType: WorldType,
        bonusChest: Boolean
    ): WorldInfo {
        val cleanName = name.trim().ifEmpty { "New Block World" }
        val cleanSeed = seed.trim().ifEmpty { (100000..999999).random().toString() }
        val newWorld = WorldInfo(
            id = "world_${System.currentTimeMillis()}",
            name = cleanName,
            seed = cleanSeed,
            gameMode = gameMode,
            difficulty = difficulty,
            worldType = worldType,
            bonusChest = bonusChest,
            lastPlayed = "Just now",
            sizeMb = "4.2 MB"
        )
        _worlds.update { listOf(newWorld) + it }
        _selectedWorldId.value = newWorld.id
        return newWorld
    }

    fun deleteWorld(worldId: String) {
        _worlds.update { current ->
            val filtered = current.filterNot { it.id == worldId }
            if (filtered.isEmpty()) current else filtered
        }
        if (_selectedWorldId.value == worldId) {
            _selectedWorldId.value = _worlds.value.first().id
        }
    }

    fun saveWorldSnapshot(
        worldId: String,
        customBlocks: Map<VoxelPos, BlockType?>,
        playerX: Float,
        playerY: Float,
        playerZ: Float,
        health: Int,
        hunger: Int
    ) {
        _worlds.update { list ->
            list.map { world ->
                if (world.id == worldId) {
                    world.copy(
                        customBlocks = customBlocks,
                        savedPlayerX = playerX,
                        savedPlayerY = playerY,
                        savedPlayerZ = playerZ,
                        savedHealth = health,
                        savedHunger = hunger,
                        lastPlayed = "Saved just now"
                    )
                } else world
            }
        }
    }

    fun selectSkin(skinId: String) {
        _selectedSkinId.value = skinId
    }

    fun addItemToInventory(blockType: BlockType, amount: Int = 1) {
        _inventory.update { slots ->
            val mutable = slots.toMutableList()
            val existingIdx = mutable.indexOfFirst { it.item == blockType && it.count < 64 }
            if (existingIdx >= 0) {
                val slot = mutable[existingIdx]
                mutable[existingIdx] = slot.copy(count = (slot.count + amount).coerceAtMost(64))
            } else {
                val emptyIdx = mutable.indexOfFirst { it.item == null }
                if (emptyIdx >= 0) {
                    mutable[emptyIdx] = mutable[emptyIdx].copy(item = blockType, count = amount)
                }
            }
            mutable
        }
    }

    fun consumeItemFromSlot(slotIndex: Int, amount: Int = 1): Boolean {
        val current = _inventory.value
        val target = current.getOrNull(slotIndex) ?: return false
        if (target.item == null || target.count < amount) return false
        _inventory.update { slots ->
            slots.map { slot ->
                if (slot.index == slotIndex) {
                    val left = slot.count - amount
                    if (left <= 0) slot.copy(item = null, count = 0) else slot.copy(count = left)
                } else slot
            }
        }
        return true
    }

    fun consumeItemType(blockType: BlockType, amount: Int = 1): Boolean {
        val current = _inventory.value
        val total = current.filter { it.item == blockType }.sumOf { it.count }
        if (total < amount) return false
        var remaining = amount
        _inventory.update { slots ->
            slots.map { slot ->
                if (remaining > 0 && slot.item == blockType) {
                    val take = minOf(remaining, slot.count)
                    remaining -= take
                    val left = slot.count - take
                    if (left <= 0) slot.copy(item = null, count = 0) else slot.copy(count = left)
                } else slot
            }
        }
        return true
    }

    fun swapSlots(fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex) return
        _inventory.update { slots ->
            val mutable = slots.toMutableList()
            val a = mutable[fromIndex]
            val b = mutable[toIndex]
            mutable[fromIndex] = a.copy(item = b.item, count = b.count)
            mutable[toIndex] = b.copy(item = a.item, count = a.count)
            mutable
        }
    }

    fun toggleFriendInvite(friendId: String) {
        _friends.update { list ->
            list.map { if (it.id == friendId) it.copy(invited = !it.invited) else it }
        }
    }

    fun addFriend(gamerTag: String) {
        val clean = gamerTag.trim()
        if (clean.isEmpty()) return
        val newFriend = FriendProfile(
            id = "fr_${System.currentTimeMillis()}",
            gamerTag = clean,
            isOnline = true,
            activity = "Ready to join Mindcraft 3D",
            avatarColor = EmeraldPrimary
        )
        _friends.update { listOf(newFriend) + it }
    }

    fun addMultiplayerServer(name: String, code: String) {
        val cleanName = name.trim().ifEmpty { "Custom Realm" }
        val cleanCode = code.trim().ifEmpty { "M3D-${(100..999).random()}" }
        _servers.update {
            listOf(
                MultiplayerServer(
                    id = "srv_${System.currentTimeMillis()}",
                    name = cleanName,
                    hostName = "Custom Host",
                    playersOnline = 1,
                    maxPlayers = 10,
                    pingMs = 24,
                    gameMode = GameMode.SURVIVAL,
                    isLan = false,
                    joinCode = cleanCode
                )
            ) + it
        }
    }

    fun unlockOrEquipMarketplaceItem(itemId: String) {
        val item = _marketplaceItems.value.find { it.id == itemId } ?: return
        if (!item.owned) {
            if (_mindcoins.value < item.priceCoins) return
            _mindcoins.update { it - item.priceCoins }
            _marketplaceItems.update { list ->
                list.map { if (it.id == itemId) it.copy(owned = true, equipped = true) else it }
            }
        } else {
            _marketplaceItems.update { list ->
                list.map { if (it.id == itemId) it.copy(equipped = !it.equipped) else it }
            }
        }
    }

    fun createStarterMobs(): List<MobEntity> = listOf(
        MobEntity("mob_sheep", "Woolly Sheep", -2.5f, 3.0f, 3.5f, Color(0xFFF2F4F7), Color(0xFFD1B7A1), 10, 10, 0.8f),
        MobEntity("mob_slime", "Emerald Slime", 4.5f, 3.0f, -2.5f, EmeraldPrimary, Color(0xFF1F6E3D), 12, 12, 2.2f),
        MobEntity("mob_golem", "Stone Sprout", -4.5f, 3.0f, -1.5f, Color(0xFF8C96A0), DiamondCyan, 16, 16, 4.1f)
    )

    private fun createStarterInventory(): List<InventorySlot> {
        val starter = listOf(
            BlockType.WOOD_PICKAXE to 1,
            BlockType.GRASS to 24,
            BlockType.OAK_PLANKS to 16,
            BlockType.COBBLESTONE to 18,
            BlockType.OAK_LOG to 8,
            BlockType.TORCH to 12,
            BlockType.BRICK to 10,
            BlockType.DIAMOND_SWORD to 1,
            BlockType.SAND to 14,
            BlockType.DIRT to 20,
            BlockType.STONE to 16,
            BlockType.GOLD_ORE to 4,
            BlockType.STICK to 6
        )
        return List(27) { idx ->
            val pair = starter.getOrNull(idx)
            InventorySlot(index = idx, item = pair?.first, count = pair?.second ?: 0)
        }
    }
}
