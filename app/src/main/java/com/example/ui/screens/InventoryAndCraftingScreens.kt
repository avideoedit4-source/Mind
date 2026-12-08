package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BlockType
import com.example.model.CharacterSkin
import com.example.model.CraftingRecipe
import com.example.model.InventorySlot
import com.example.model.MindcraftCatalog
import com.example.ui.components.MindcraftTopBar
import com.example.ui.components.VoxelBlockIcon
import com.example.ui.components.VoxelButton
import com.example.ui.components.VoxelCharacterAvatar
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberOak
import com.example.ui.theme.BevelDark
import com.example.ui.theme.BevelLight
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.CraftingUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InventoryScreen(
    inventory: List<InventorySlot>,
    selectedSlotIndex: Int?,
    activeSkin: CharacterSkin,
    onSlotTapped: (Int) -> Unit,
    onOpenCraftingTable: () -> Unit,
    onBack: () -> Unit
) {
    val selectedItem = selectedSlotIndex?.let { inventory.getOrNull(it)?.item }

    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            MindcraftTopBar(
                title = stringResource(id = R.string.screen_inventory),
                subtitle = "Tap two slots to swap items or move to hotbar",
                onBack = onBack,
                actions = {
                    VoxelButton(
                        text = stringResource(id = R.string.hud_crafting),
                        onClick = onOpenCraftingTable,
                        icon = Icons.Filled.Construction,
                        containerColor = EmeraldPrimary,
                        contentColor = BevelDark,
                        accentEdge = EmeraldGlow,
                        tag = "inventory_open_crafting"
                    )
                }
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
                    .widthIn(max = 620.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Explorer Gear Header
                Surface(
                    color = SlateSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BevelLight.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VoxelCharacterAvatar(skin = activeSkin, size = 76.dp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(activeSkin.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(
                                text = selectedItem?.let { "Selected: ${it.displayName}" }
                                    ?: "Tap any slot to inspect or rearrange",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selectedItem != null) EmeraldGlow else TextSecondary
                            )
                        }
                    }
                }

                // Backpack Grid (Slots 9..26)
                Text("Backpack", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Surface(
                    color = SlateSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BevelLight.copy(alpha = 0.28f))
                ) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        inventory.drop(9).forEach { slot ->
                            InventoryGridSlot(
                                slot = slot,
                                isSelected = selectedSlotIndex == slot.index,
                                onClick = { onSlotTapped(slot.index) }
                            )
                        }
                    }
                }

                // Hotbar Grid (Slots 0..8)
                Text("Hotbar (Active In-Game Slots)", style = MaterialTheme.typography.titleLarge, color = AmberGold)
                Surface(
                    color = SlateSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, AmberGold.copy(alpha = 0.4f))
                ) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        inventory.take(9).forEach { slot ->
                            InventoryGridSlot(
                                slot = slot,
                                isSelected = selectedSlotIndex == slot.index,
                                onClick = { onSlotTapped(slot.index) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InventoryGridSlot(
    slot: InventorySlot,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) SlateCard else SlateElevated)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) EmeraldPrimary else BevelLight.copy(alpha = 0.3f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .testTag("inventory_slot_${slot.index}"),
        contentAlignment = Alignment.Center
    ) {
        if (slot.item != null) {
            VoxelBlockIcon(block = slot.item, size = 34.dp)
            if (slot.count > 1) {
                Text(
                    text = slot.count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 4.dp, bottom = 2.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CraftingTableScreen(
    craftingState: CraftingUiState,
    inventory: List<InventorySlot>,
    onSelectPaletteItem: (BlockType?) -> Unit,
    onToggleGridCell: (Int) -> Unit,
    onFillRecipe: (CraftingRecipe) -> Unit,
    onClearGrid: () -> Unit,
    onCraft: () -> Unit,
    onBack: () -> Unit
) {
    val paletteItems = listOf(
        BlockType.OAK_LOG,
        BlockType.OAK_PLANKS,
        BlockType.STICK,
        BlockType.COBBLESTONE,
        BlockType.STONE,
        BlockType.DIRT,
        BlockType.GOLD_ORE
    )

    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            MindcraftTopBar(
                title = stringResource(id = R.string.screen_crafting_table),
                subtitle = "Build tools, torches, planks, and utility blocks",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                // 3x3 Crafting Bench
                Surface(
                    color = SlateSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, AmberOak.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("3×3 Crafting Grid", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            IconButton(
                                onClick = onClearGrid,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = "Clear Grid",
                                    tint = TextSecondary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 3x3 Grid
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (row in 0 until 3) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        for (col in 0 until 3) {
                                            val idx = row * 3 + col
                                            val item = craftingState.gridSlots[idx]
                                            Box(
                                                modifier = Modifier
                                                    .size(54.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(SlateElevated)
                                                    .border(1.5.dp, BevelLight.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                                    .clickable { onToggleGridCell(idx) }
                                                    .testTag("craft_cell_$idx"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (item != null) {
                                                    VoxelBlockIcon(block = item, size = 34.dp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Result Output Box
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("OUTPUT", style = MaterialTheme.typography.labelSmall, color = AmberGold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SlateCard)
                                        .border(
                                            2.dp,
                                            if (craftingState.matchedRecipe != null) EmeraldPrimary else BevelLight.copy(alpha = 0.3f),
                                            RoundedCornerShape(10.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    craftingState.matchedRecipe?.let { recipe ->
                                        VoxelBlockIcon(block = recipe.output, size = 42.dp)
                                        Text(
                                            text = "x${recipe.outputCount}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldGlow,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(4.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                VoxelButton(
                                    text = "Craft",
                                    onClick = onCraft,
                                    containerColor = if (craftingState.matchedRecipe != null) EmeraldPrimary else SlateElevated,
                                    contentColor = if (craftingState.matchedRecipe != null) BevelDark else TextSecondary,
                                    accentEdge = if (craftingState.matchedRecipe != null) EmeraldGlow else BevelLight,
                                    tag = "craft_execute_button"
                                )
                            }
                        }

                        if (craftingState.craftFeedback != null) {
                            Text(
                                text = craftingState.craftFeedback,
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldGlow
                            )
                        }

                        // Material Brush Palette
                        Text("Tap material, then tap grid cells:", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            paletteItems.forEach { block ->
                                val count = inventory.filter { it.item == block }.sumOf { it.count }
                                val selected = craftingState.selectedPaletteItem == block
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectPaletteItem(block) },
                                    color = if (selected) SlateCard else SlateElevated,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) DiamondCyan else BevelLight.copy(alpha = 0.25f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        VoxelBlockIcon(block = block, size = 22.dp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "$count",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (count > 0) TextPrimary else TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text("Recipe Book (Tap to Auto-Fill)", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }

            items(MindcraftCatalog.craftingRecipes, key = { it.id }) { recipe ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onFillRecipe(recipe) },
                    color = SlateElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BevelLight.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VoxelBlockIcon(block = recipe.output, size = 36.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${recipe.output.displayName} x${recipe.outputCount}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = recipe.category,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.AutoFixHigh,
                            contentDescription = "Auto-fill ${recipe.output.displayName}",
                            tint = EmeraldPrimary
                        )
                    }
                }
            }
        }
    }
}
