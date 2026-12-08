package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BlockType
import com.example.model.GameSettingsState
import com.example.model.GraphicsSettingsState
import com.example.model.InventorySlot
import com.example.model.VoxelPos
import com.example.ui.components.VoxelBlockIcon
import com.example.ui.components.VoxelButton
import com.example.ui.game.Voxel3DGameCanvas
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberOak
import com.example.ui.theme.BevelDark
import com.example.ui.theme.BevelLight
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HealthRed
import com.example.ui.theme.HungerOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.InGameUiState
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GameScreen(
    gameState: InGameUiState,
    inventory: List<InventorySlot>,
    gameSettings: GameSettingsState,
    graphicsSettings: GraphicsSettingsState,
    onJoystickMove: (Float, Float) -> Unit,
    onCameraDrag: (Float, Float) -> Unit,
    onJump: () -> Unit,
    onAttack: () -> Unit,
    onBreakBlock: () -> Unit,
    onPlaceBlock: () -> Unit,
    onSelectHotbar: (Int) -> Unit,
    onOpenInventory: () -> Unit,
    onOpenCrafting: () -> Unit,
    onToggleMap: () -> Unit,
    onPauseChange: (Boolean) -> Unit,
    onSaveWorld: () -> Unit,
    onOpenSettings: () -> Unit,
    onExitToHome: () -> Unit
) {
    BackHandler {
        if (gameState.showMapOverlay) {
            onToggleMap()
        } else {
            onPauseChange(!gameState.isPaused)
        }
    }

    val heldItem = inventory.getOrNull(gameState.selectedHotbarIndex)?.item

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Live 3D Game Screen
        Voxel3DGameCanvas(
            state = gameState,
            heldItem = heldItem,
            fovDegrees = gameSettings.fov,
            graphics = graphicsSettings,
            onCameraDrag = onCameraDrag
        )

        // 2. Center Aim Crosshair
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(22.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(18.dp)
                    .height(2.5.dp)
                    .background(Color.White.copy(alpha = 0.85f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(2.5.dp)
                    .height(18.dp)
                    .background(Color.White.copy(alpha = 0.85f))
            )
        }

        // 3. Top HUD: Health, Hunger, Coordinates (Left) & Map, Inventory, Crafting, Pause Game (Right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Health & Hunger panel
            Surface(
                color = ObsidianBg.copy(alpha = 0.72f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BevelLight.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = gameState.worldName,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldGlow,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    HudStatMeter(
                        label = stringResource(id = R.string.hud_health),
                        value = gameState.health,
                        max = gameState.maxHealth,
                        icon = Icons.Filled.Favorite,
                        tint = HealthRed,
                        tag = "hud_health"
                    )
                    HudStatMeter(
                        label = stringResource(id = R.string.hud_hunger),
                        value = gameState.hunger,
                        max = gameState.maxHunger,
                        icon = Icons.Filled.Restaurant,
                        tint = HungerOrange,
                        tag = "hud_hunger"
                    )
                    if (gameSettings.showCoordinates) {
                        Text(
                            text = "XYZ: ${gameState.playerX.roundToInt()}, ${gameState.playerY.roundToInt()}, ${gameState.playerZ.roundToInt()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Top-Right Quick HUD Buttons: Inventory, Crafting, Map, Pause Game
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudTopActionChip(
                    label = stringResource(id = R.string.hud_inventory),
                    icon = Icons.Filled.Backpack,
                    accent = AmberOak,
                    onClick = onOpenInventory,
                    tag = "hud_inventory_button"
                )
                HudTopActionChip(
                    label = stringResource(id = R.string.hud_crafting),
                    icon = Icons.Filled.Construction,
                    accent = EmeraldPrimary,
                    onClick = onOpenCrafting,
                    tag = "hud_crafting_button"
                )
                HudTopActionChip(
                    label = stringResource(id = R.string.hud_map),
                    icon = Icons.Filled.Map,
                    accent = DiamondCyan,
                    onClick = onToggleMap,
                    tag = "hud_map_button"
                )
                HudTopActionChip(
                    label = stringResource(id = R.string.hud_pause_game),
                    icon = Icons.Filled.Pause,
                    accent = TextPrimary,
                    onClick = { onPauseChange(true) },
                    tag = "hud_pause_button"
                )
            }
        }

        // Action Toast Feedback Banner
        AnimatedVisibility(
            visible = gameState.actionBanner != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 104.dp)
        ) {
            Surface(
                color = ObsidianBg.copy(alpha = 0.85f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.6f))
            ) {
                Text(
                    text = gameState.actionBanner.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldGlow,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        // 4. Bottom HUD: Movement Joystick (Left), Hotbar (Center), Jump/Attack/Break Block/Place Block (Right)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // Movement Joystick
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    MovementJoystick(
                        onMove = onJoystickMove,
                        modifier = Modifier.testTag("movement_joystick")
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Move",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary
                    )
                }

                // Right Action Cluster: Attack, Break Block, Place Block, Jump
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HudActionButton(
                            label = stringResource(id = R.string.hud_break_block),
                            icon = Icons.Filled.Build,
                            color = AmberOak,
                            onClick = onBreakBlock,
                            tag = "break_block_button"
                        )
                        HudActionButton(
                            label = stringResource(id = R.string.hud_place_block),
                            icon = Icons.Filled.AddBox,
                            color = EmeraldPrimary,
                            onClick = onPlaceBlock,
                            tag = "place_block_button"
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HudActionButton(
                            label = stringResource(id = R.string.hud_attack),
                            icon = Icons.Filled.Gavel,
                            color = HealthRed,
                            onClick = onAttack,
                            tag = "attack_button"
                        )
                        HudActionButton(
                            label = stringResource(id = R.string.hud_jump),
                            icon = Icons.Filled.ArrowUpward,
                            color = DiamondCyan,
                            onClick = onJump,
                            tag = "jump_button"
                        )
                    }
                }
            }

            // 9-Slot Hotbar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    color = ObsidianBg.copy(alpha = 0.80f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.5.dp, BevelLight.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        for (i in 0 until 9) {
                            val slot = inventory.getOrNull(i)
                            val selected = gameState.selectedHotbarIndex == i
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (selected) SlateCard else SlateSurface.copy(alpha = 0.8f))
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) EmeraldPrimary else BevelLight.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .clickable { onSelectHotbar(i) }
                                    .testTag("hotbar_slot_$i"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (slot?.item != null) {
                                    VoxelBlockIcon(block = slot.item, size = 24.dp)
                                    if (slot.count > 1) {
                                        Text(
                                            text = slot.count.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(end = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Expandable Live Map Overlay
        if (gameState.showMapOverlay) {
            WorldMapOverlay(
                gameState = gameState,
                onClose = onToggleMap
            )
        }

        // 6. Pause Game Overlay
        if (gameState.isPaused) {
            PauseGameOverlay(
                worldName = gameState.worldName,
                hasUnsavedChanges = gameState.hasUnsavedChanges,
                onResume = { onPauseChange(false) },
                onSaveWorld = onSaveWorld,
                onInventory = {
                    onPauseChange(false)
                    onOpenInventory()
                },
                onCrafting = {
                    onPauseChange(false)
                    onOpenCrafting()
                },
                onSettings = onOpenSettings,
                onExitGame = onExitToHome
            )
        }
    }
}

@Composable
private fun HudStatMeter(
    label: String,
    value: Int,
    max: Int,
    icon: ImageVector,
    tint: Color,
    tag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "$label $value/$max",
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun HudTopActionChip(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        color = ObsidianBg.copy(alpha = 0.78f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HudActionButton(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        color = ObsidianBg.copy(alpha = 0.82f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, color.copy(alpha = 0.75f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun MovementJoystick(
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val outerRadiusPx = 115f
    var knobOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .size(112.dp)
            .background(ObsidianBg.copy(alpha = 0.52f), CircleShape)
            .border(2.dp, BevelLight.copy(alpha = 0.5f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    }
                ) { change, dragAmount ->
                    change.consume()
                    val next = knobOffset + dragAmount
                    val dist = hypot(next.x, next.y)
                    val clamped = if (dist > outerRadiusPx) {
                        Offset(next.x / dist * outerRadiusPx, next.y / dist * outerRadiusPx)
                    } else next
                    knobOffset = clamped
                    onMove(clamped.x / outerRadiusPx, clamped.y / outerRadiusPx)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt()) }
                .size(46.dp)
                .background(EmeraldPrimary.copy(alpha = 0.85f), CircleShape)
                .border(2.dp, EmeraldGlow, CircleShape)
        )
    }
}

@Composable
private fun WorldMapOverlay(
    gameState: InGameUiState,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.82f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            color = SlateSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, DiamondCyan.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("World Map", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text(
                            text = "${gameState.worldName} • Player (${gameState.playerX.roundToInt()}, ${gameState.playerZ.roundToInt()})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DiamondCyan
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onClose),
                        color = SlateElevated
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close Map",
                            tint = TextPrimary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                // Top-down voxel chunk map
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF101820))
                ) {
                    val gridSpan = 21f
                    val cellW = size.width / gridSpan
                    val cellH = size.height / gridSpan

                    for (x in -10..10) {
                        for (z in -10..10) {
                            val topBlock = gameState.worldBlocks.entries
                                .filter { it.key.x == x && it.key.z == z }
                                .maxByOrNull { it.key.y }?.value ?: continue
                            val px = (x + 10) * cellW
                            val pz = (z + 10) * cellH
                            drawRect(
                                color = topBlock.topColor,
                                topLeft = Offset(px, pz),
                                size = Size(cellW + 1f, cellH + 1f)
                            )
                        }
                    }

                    // Draw player arrow dot
                    val playerPx = (gameState.playerX + 10f) * cellW
                    val playerPz = (gameState.playerZ + 10f) * cellH
                    drawCircle(
                        color = Color.White,
                        radius = 10f,
                        center = Offset(playerPx, playerPz)
                    )
                    drawLine(
                        color = HealthRed,
                        start = Offset(playerPx, playerPz),
                        end = Offset(
                            playerPx + sin(gameState.yaw) * 20f,
                            playerPz + cos(gameState.yaw) * 20f
                        ),
                        strokeWidth = 4f
                    )
                }

                Text(
                    text = "Green: Grass • Blue: Water • Brown: Oak Trees • White Dot: Explorer",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun PauseGameOverlay(
    worldName: String,
    hasUnsavedChanges: Boolean,
    onResume: () -> Unit,
    onSaveWorld: () -> Unit,
    onInventory: () -> Unit,
    onCrafting: () -> Unit,
    onSettings: () -> Unit,
    onExitGame: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.80f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            color = SlateSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, EmeraldPrimary.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(id = R.string.hud_pause_game),
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Text(
                    text = if (hasUnsavedChanges) "$worldName • Unsaved edits" else "$worldName • All changes saved",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (hasUnsavedChanges) AmberGold else EmeraldGlow
                )
                Spacer(modifier = Modifier.height(4.dp))

                VoxelButton(
                    text = "Resume Game",
                    onClick = onResume,
                    icon = Icons.Filled.PlayArrow,
                    containerColor = EmeraldPrimary,
                    contentColor = BevelDark,
                    accentEdge = EmeraldGlow,
                    tag = "pause_resume_button",
                    modifier = Modifier.fillMaxWidth()
                )
                VoxelButton(
                    text = stringResource(id = R.string.screen_save_world),
                    onClick = onSaveWorld,
                    icon = Icons.Filled.Save,
                    containerColor = SlateElevated,
                    accentEdge = AmberGold,
                    tag = "pause_save_world_button",
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VoxelButton(
                        text = stringResource(id = R.string.screen_inventory),
                        onClick = onInventory,
                        icon = Icons.Filled.Backpack,
                        containerColor = SlateCard,
                        modifier = Modifier.weight(1f)
                    )
                    VoxelButton(
                        text = stringResource(id = R.string.hud_crafting),
                        onClick = onCrafting,
                        icon = Icons.Filled.Construction,
                        containerColor = SlateCard,
                        modifier = Modifier.weight(1f)
                    )
                }
                VoxelButton(
                    text = stringResource(id = R.string.screen_game_settings),
                    onClick = onSettings,
                    icon = Icons.Filled.Settings,
                    containerColor = SlateCard,
                    tag = "pause_settings_button",
                    modifier = Modifier.fillMaxWidth()
                )
                VoxelButton(
                    text = stringResource(id = R.string.screen_exit_game),
                    onClick = onExitGame,
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    containerColor = SlateElevated,
                    contentColor = HealthRed,
                    accentEdge = HealthRed.copy(alpha = 0.6f),
                    tag = "pause_exit_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
