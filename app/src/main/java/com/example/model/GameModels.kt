package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberOak
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.DirtBrown
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GrassSide
import com.example.ui.theme.GrassTop
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.SandYellow
import com.example.ui.theme.StoneGray
import com.example.ui.theme.TorchFlame
import com.example.ui.theme.WaterBlue
import com.example.ui.theme.WoodPlank

enum class BlockType(
    val displayName: String,
    val topColor: Color,
    val sideColor: Color,
    val accentColor: Color,
    val isPlaceable: Boolean = true,
    val isSolid: Boolean = true,
    val isTool: Boolean = false
) {
    GRASS("Grass Block", GrassTop, DirtBrown, GrassSide),
    DIRT("Dirt", DirtBrown, Color(0xFF674328), Color(0xFF8C5F3C)),
    STONE("Stone", StoneGray, Color(0xFF666E75), Color(0xFF919AA3)),
    COBBLESTONE("Cobblestone", Color(0xFF72787E), Color(0xFF595F65), Color(0xFF8E959C)),
    OAK_LOG("Oak Log", Color(0xFFB5824B), Color(0xFF5D4026), Color(0xFF47301C)),
    OAK_PLANKS("Oak Planks", WoodPlank, Color(0xFFA8763F), Color(0xFFD8A66A)),
    LEAVES("Oak Leaves", LeafGreen, Color(0xFF2B6824), Color(0xFF479C3C)),
    SAND("Sand", SandYellow, Color(0xFFD1BE82), Color(0xFFF0E1AE)),
    WATER("Water", WaterBlue, Color(0xFF216BB5), Color(0xFF53A3F0), isPlaceable = true, isSolid = false),
    BRICK("Brick Block", Color(0xFFB24C3D), Color(0xFF91382B), Color(0xFFC9C4BC)),
    GOLD_ORE("Gold Ore", StoneGray, Color(0xFF666E75), AmberGold),
    DIAMOND_ORE("Diamond Ore", StoneGray, Color(0xFF666E75), DiamondCyan),
    CRAFTING_TABLE("Crafting Table", Color(0xFFC79052), Color(0xFF8B5D2E), Color(0xFF5E3C1B)),
    CHEST("Chest", Color(0xFFB87F3D), Color(0xFF8C5B24), AmberGold),
    TORCH("Torch", TorchFlame, Color(0xFF78512B), Color(0xFFFFE066), isSolid = false),
    STICK("Stick", Color(0xFF966335), Color(0xFF734922), Color(0xFFB8804A), isPlaceable = false, isSolid = false),
    WOOD_PICKAXE("Wooden Pickaxe", WoodPlank, Color(0xFF8A5D2E), Color(0xFFD8A66A), isPlaceable = false, isSolid = false, isTool = true),
    STONE_PICKAXE("Stone Pickaxe", StoneGray, Color(0xFF596066), Color(0xFFAEB6BF), isPlaceable = false, isSolid = false, isTool = true),
    DIAMOND_SWORD("Diamond Sword", DiamondCyan, Color(0xFF1AA8A1), Color(0xFF9DF7F2), isPlaceable = false, isSolid = false, isTool = true)
}

data class VoxelPos(val x: Int, val y: Int, val z: Int)

enum class GameMode(val label: String, val description: String) {
    SURVIVAL("Survival", "Gather resources, craft gear, manage Health & Hunger"),
    CREATIVE("Creative", "Unlimited blocks, instant mining, and free building"),
    ADVENTURE("Adventure", "Explore custom maps with balanced exploration rules")
}

enum class Difficulty(val label: String) {
    PEACEFUL("Peaceful"),
    EASY("Easy"),
    NORMAL("Normal"),
    HARD("Hard")
}

enum class WorldType(val label: String) {
    INFINITE("Infinite Hills"),
    FLAT("Super Flat"),
    SKY_ISLANDS("Sky Islands")
}

data class WorldInfo(
    val id: String,
    val name: String,
    val seed: String,
    val gameMode: GameMode,
    val difficulty: Difficulty,
    val worldType: WorldType,
    val bonusChest: Boolean,
    val lastPlayed: String,
    val sizeMb: String,
    val customBlocks: Map<VoxelPos, BlockType?> = emptyMap(),
    val savedPlayerX: Float = 0.5f,
    val savedPlayerY: Float = 4.0f,
    val savedPlayerZ: Float = 0.5f,
    val savedHealth: Int = 20,
    val savedHunger: Int = 20
)

data class InventorySlot(
    val index: Int,
    val item: BlockType? = null,
    val count: Int = 0
)

data class CraftingRecipe(
    val id: String,
    val output: BlockType,
    val outputCount: Int,
    val pattern: List<BlockType?>, // 9 slots (3x3)
    val category: String
)

data class CharacterSkin(
    val id: String,
    val name: String,
    val title: String,
    val tunicColor: Color,
    val pantsColor: Color,
    val hairColor: Color,
    val skinTone: Color,
    val accentColor: Color,
    val unlocked: Boolean = true
)

data class MultiplayerServer(
    val id: String,
    val name: String,
    val hostName: String,
    val playersOnline: Int,
    val maxPlayers: Int,
    val pingMs: Int,
    val gameMode: GameMode,
    val isLan: Boolean,
    val joinCode: String
)

data class FriendProfile(
    val id: String,
    val gamerTag: String,
    val isOnline: Boolean,
    val activity: String,
    val avatarColor: Color,
    val invited: Boolean = false
)

data class MarketplaceItem(
    val id: String,
    val title: String,
    val creator: String,
    val category: String,
    val priceCoins: Int,
    val rating: String,
    val owned: Boolean,
    val equipped: Boolean,
    val accentColor: Color
)

data class MobEntity(
    val id: String,
    val name: String,
    val x: Float,
    val y: Float,
    val z: Float,
    val color: Color,
    val accentColor: Color,
    val health: Int,
    val maxHealth: Int,
    val heading: Float = 0f
)

data class GameSettingsState(
    val fov: Float = 72f,
    val touchSensitivity: Float = 1.0f,
    val autoJump: Boolean = true,
    val showCoordinates: Boolean = true,
    val splitControls: Boolean = false,
    val peacefulRegen: Boolean = true
)

data class AudioSettingsState(
    val masterVolume: Float = 0.85f,
    val musicVolume: Float = 0.65f,
    val sfxVolume: Float = 0.90f,
    val ambientBiomes: Boolean = true,
    val blockFootsteps: Boolean = true,
    val uiClicks: Boolean = true
)

data class GraphicsSettingsState(
    val renderDistanceChunks: Int = 8,
    val fancyClouds: Boolean = true,
    val smoothLighting: Boolean = true,
    val entityShadows: Boolean = true,
    val maxFps: Int = 60,
    val antiAliasing: Boolean = true
)

data class LanguageOption(
    val code: String,
    val name: String,
    val region: String
)

object MindcraftCatalog {
    val supportedLanguages = listOf(
        LanguageOption("en-US", "English (United States)", "Default"),
        LanguageOption("en-GB", "English (United Kingdom)", "Commonwealth"),
        LanguageOption("en-CA", "English (Canada)", "North America"),
        LanguageOption("en-AU", "English (Australia)", "Oceania"),
        LanguageOption("en-IN", "English (India)", "South Asia")
    )

    val defaultSkins = listOf(
        CharacterSkin(
            id = "ranger",
            name = "Alexia",
            title = "Emerald Ranger",
            tunicColor = EmeraldPrimary,
            pantsColor = Color(0xFF2B4157),
            hairColor = Color(0xFFB55D28),
            skinTone = Color(0xFFEBC09C),
            accentColor = AmberGold
        ),
        CharacterSkin(
            id = "miner",
            name = "Bram",
            title = "Deepcore Miner",
            tunicColor = Color(0xFF2D7BB6),
            pantsColor = Color(0xFF393E46),
            hairColor = Color(0xFF3B281B),
            skinTone = Color(0xFFD6A078),
            accentColor = DiamondCyan
        ),
        CharacterSkin(
            id = "architect",
            name = "Sora",
            title = "Sky Architect",
            tunicColor = Color(0xFF8C52FF),
            pantsColor = Color(0xFF232931),
            hairColor = Color(0xFF1F242D),
            skinTone = Color(0xFFF3CFB3),
            accentColor = Color(0xFF7AF2AC)
        ),
        CharacterSkin(
            id = "knight",
            name = "Kael",
            title = "Obsidian Sentinel",
            tunicColor = Color(0xFFB83B5E),
            pantsColor = Color(0xFF2B2E38),
            hairColor = Color(0xFFD4A74A),
            skinTone = Color(0xFFC98A63),
            accentColor = AmberOak
        )
    )

    val craftingRecipes = listOf(
        CraftingRecipe(
            id = "oak_planks",
            output = BlockType.OAK_PLANKS,
            outputCount = 4,
            pattern = listOf(
                null, null, null,
                null, BlockType.OAK_LOG, null,
                null, null, null
            ),
            category = "Blocks"
        ),
        CraftingRecipe(
            id = "sticks",
            output = BlockType.STICK,
            outputCount = 4,
            pattern = listOf(
                null, null, null,
                null, BlockType.OAK_PLANKS, null,
                null, BlockType.OAK_PLANKS, null
            ),
            category = "Materials"
        ),
        CraftingRecipe(
            id = "crafting_table",
            output = BlockType.CRAFTING_TABLE,
            outputCount = 1,
            pattern = listOf(
                BlockType.OAK_PLANKS, BlockType.OAK_PLANKS, null,
                BlockType.OAK_PLANKS, BlockType.OAK_PLANKS, null,
                null, null, null
            ),
            category = "Utility"
        ),
        CraftingRecipe(
            id = "wood_pickaxe",
            output = BlockType.WOOD_PICKAXE,
            outputCount = 1,
            pattern = listOf(
                BlockType.OAK_PLANKS, BlockType.OAK_PLANKS, BlockType.OAK_PLANKS,
                null, BlockType.STICK, null,
                null, BlockType.STICK, null
            ),
            category = "Tools"
        ),
        CraftingRecipe(
            id = "stone_pickaxe",
            output = BlockType.STONE_PICKAXE,
            outputCount = 1,
            pattern = listOf(
                BlockType.COBBLESTONE, BlockType.COBBLESTONE, BlockType.COBBLESTONE,
                null, BlockType.STICK, null,
                null, BlockType.STICK, null
            ),
            category = "Tools"
        ),
        CraftingRecipe(
            id = "torch",
            output = BlockType.TORCH,
            outputCount = 4,
            pattern = listOf(
                null, null, null,
                null, BlockType.GOLD_ORE, null,
                null, BlockType.STICK, null
            ),
            category = "Lighting"
        ),
        CraftingRecipe(
            id = "chest",
            output = BlockType.CHEST,
            outputCount = 1,
            pattern = listOf(
                BlockType.OAK_PLANKS, BlockType.OAK_PLANKS, BlockType.OAK_PLANKS,
                BlockType.OAK_PLANKS, null, BlockType.OAK_PLANKS,
                BlockType.OAK_PLANKS, BlockType.OAK_PLANKS, BlockType.OAK_PLANKS
            ),
            category = "Utility"
        ),
        CraftingRecipe(
            id = "brick",
            output = BlockType.BRICK,
            outputCount = 2,
            pattern = listOf(
                BlockType.DIRT, BlockType.STONE, null,
                BlockType.STONE, BlockType.DIRT, null,
                null, null, null
            ),
            category = "Blocks"
        )
    )
}
