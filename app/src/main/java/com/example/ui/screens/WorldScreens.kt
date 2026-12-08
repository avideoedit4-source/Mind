package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BlockType
import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.model.WorldInfo
import com.example.model.WorldType
import com.example.ui.components.MindcraftTopBar
import com.example.ui.components.SettingsToggleRow
import com.example.ui.components.VoxelBlockIcon
import com.example.ui.components.VoxelButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberOak
import com.example.ui.theme.BevelDark
import com.example.ui.theme.BevelLight
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HealthRed
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateNewWorldScreen(
    onBack: () -> Unit,
    onCreateAndPlay: (
        name: String,
        seed: String,
        mode: GameMode,
        difficulty: Difficulty,
        worldType: WorldType,
        bonusChest: Boolean
    ) -> Unit
) {
    var worldName by remember { mutableStateOf("Emerald Horizon") }
    var worldSeed by remember { mutableStateOf("847291") }
    var selectedMode by remember { mutableStateOf(GameMode.SURVIVAL) }
    var selectedDifficulty by remember { mutableStateOf(Difficulty.NORMAL) }
    var selectedWorldType by remember { mutableStateOf(WorldType.INFINITE) }
    var bonusChest by remember { mutableStateOf(true) }

    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            MindcraftTopBar(
                title = stringResource(id = R.string.screen_create_new_world),
                subtitle = "Configure terrain, seed, and survival rules",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    color = SlateSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BevelLight.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("World Identity", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        OutlinedTextField(
                            value = worldName,
                            onValueChange = { worldName = it },
                            label = { Text("World Name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("world_name_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldPrimary,
                                unfocusedBorderColor = BevelLight,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedLabelColor = EmeraldPrimary,
                                unfocusedLabelColor = TextSecondary
                            )
                        )
                        OutlinedTextField(
                            value = worldSeed,
                            onValueChange = { worldSeed = it },
                            label = { Text("World Seed") },
                            singleLine = true,
                            trailingIcon = {
                                IconButton(
                                    onClick = { worldSeed = (100000..999999).random().toString() },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Casino,
                                        contentDescription = "Randomize Seed",
                                        tint = EmeraldPrimary
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("world_seed_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldPrimary,
                                unfocusedBorderColor = BevelLight,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedLabelColor = EmeraldPrimary,
                                unfocusedLabelColor = TextSecondary
                            )
                        )
                    }
                }

                // Game Mode
                Surface(
                    color = SlateSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BevelLight.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Game Mode", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GameMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = selectedMode == mode,
                                    onClick = { selectedMode = mode },
                                    label = { Text(mode.label) },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = BevelDark,
                                        containerColor = SlateElevated,
                                        labelColor = TextPrimary
                                    )
                                )
                            }
                        }
                        Text(
                            text = selectedMode.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                // Difficulty & Terrain Type
                Surface(
                    color = SlateSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BevelLight.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Difficulty", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Difficulty.entries.forEach { diff ->
                                FilterChip(
                                    selected = selectedDifficulty == diff,
                                    onClick = { selectedDifficulty = diff },
                                    label = { Text(diff.label) },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AmberOak,
                                        selectedLabelColor = BevelDark,
                                        containerColor = SlateElevated,
                                        labelColor = TextPrimary
                                    )
                                )
                            }
                        }

                        Text("World Type", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WorldType.entries.forEach { type ->
                                FilterChip(
                                    selected = selectedWorldType == type,
                                    onClick = { selectedWorldType = type },
                                    label = { Text(type.label) },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DiamondCyan,
                                        selectedLabelColor = BevelDark,
                                        containerColor = SlateElevated,
                                        labelColor = TextPrimary
                                    )
                                )
                            }
                        }
                    }
                }

                SettingsToggleRow(
                    title = "Starting Bonus Chest",
                    subtitle = "Spawn a supply chest with starter wood, torches, and tools",
                    checked = bonusChest,
                    onCheckedChange = { bonusChest = it },
                    testTag = "bonus_chest_switch"
                )

                VoxelButton(
                    text = "Create & Launch World",
                    subtitle = "${selectedMode.label} • ${selectedWorldType.label} • ${selectedDifficulty.label}",
                    onClick = {
                        onCreateAndPlay(
                            worldName,
                            worldSeed,
                            selectedMode,
                            selectedDifficulty,
                            selectedWorldType,
                            bonusChest
                        )
                    },
                    icon = Icons.Filled.PlayArrow,
                    containerColor = EmeraldPrimary,
                    contentColor = BevelDark,
                    accentEdge = EmeraldGlow,
                    tag = "create_and_launch_button",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                )
            }
        }
    }
}

@Composable
fun WorldSelectionScreen(
    worlds: List<WorldInfo>,
    selectedWorldId: String,
    onBack: () -> Unit,
    onSelectWorld: (String) -> Unit,
    onPlayWorld: (WorldInfo) -> Unit,
    onCreateNewWorld: () -> Unit,
    onDeleteWorld: (String) -> Unit
) {
    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            MindcraftTopBar(
                title = stringResource(id = R.string.screen_world_selection),
                subtitle = "${worlds.size} saved voxel worlds",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = onCreateNewWorld,
                        modifier = Modifier
                            .testTag("world_selection_create_btn")
                            .minimumInteractiveComponentSize()
                            .background(EmeraldPrimary, RoundedCornerShape(8.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Create New World",
                            tint = BevelDark
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Featured preview banner
            item {
                val active = worlds.find { it.id == selectedWorldId } ?: worlds.first()
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(168.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, EmeraldPrimary.copy(alpha = 0.55f))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_world_valley),
                            contentDescription = "World Preview",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(ObsidianBg.copy(alpha = 0.15f), ObsidianBg.copy(alpha = 0.90f))
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ACTIVE WORLD",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldGlow
                                )
                                Text(
                                    text = active.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${active.gameMode.label} • Seed ${active.seed}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                            VoxelButton(
                                text = "Play",
                                onClick = { onPlayWorld(active) },
                                icon = Icons.Filled.PlayArrow,
                                containerColor = EmeraldPrimary,
                                contentColor = BevelDark,
                                accentEdge = EmeraldGlow,
                                tag = "play_active_world_button"
                            )
                        }
                    }
                }
            }

            items(worlds, key = { it.id }) { world ->
                val isSelected = world.id == selectedWorldId
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectWorld(world.id) }
                        .testTag("world_card_${world.id}"),
                    color = if (isSelected) SlateCard else SlateElevated,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) EmeraldPrimary else BevelLight.copy(alpha = 0.25f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VoxelBlockIcon(
                            block = when (world.worldType) {
                                WorldType.INFINITE -> BlockType.GRASS
                                WorldType.FLAT -> BlockType.OAK_PLANKS
                                WorldType.SKY_ISLANDS -> BlockType.DIAMOND_ORE
                            },
                            size = 44.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = world.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                                if (isSelected) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = EmeraldPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${world.gameMode.label} • ${world.difficulty.label} • ${world.worldType.label}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = "Last played: ${world.lastPlayed} • ${world.sizeMb}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberGold
                            )
                        }
                        if (worlds.size > 1) {
                            IconButton(
                                onClick = { onDeleteWorld(world.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete World",
                                    tint = HealthRed
                                )
                            }
                        }
                        IconButton(
                            onClick = { onPlayWorld(world) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .background(EmeraldPrimary, RoundedCornerShape(8.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Launch ${world.name}",
                                tint = BevelDark
                            )
                        }
                    }
                }
            }

            item {
                VoxelButton(
                    text = stringResource(id = R.string.home_create_new_world),
                    subtitle = "Generate a fresh voxel world with custom seed",
                    onClick = onCreateNewWorld,
                    icon = Icons.Filled.Public,
                    containerColor = SlateSurface,
                    accentEdge = EmeraldPrimary,
                    tag = "world_list_create_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
