package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CharacterSkin
import com.example.model.WorldInfo
import com.example.ui.components.VoxelBlockIcon
import com.example.ui.components.VoxelButton
import com.example.ui.components.VoxelCharacterAvatar
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberOak
import com.example.ui.theme.BevelDark
import com.example.ui.theme.BevelLight
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HealthRed
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.model.BlockType

@Composable
fun HomeScreen(
    activeWorld: WorldInfo,
    activeSkin: CharacterSkin,
    mindcoins: Int,
    onPlayGame: () -> Unit,
    onCreateNewWorld: () -> Unit,
    onSelectWorld: () -> Unit,
    onMultiplayer: () -> Unit,
    onCharacter: () -> Unit,
    onMarketplace: () -> Unit,
    onSettings: () -> Unit,
    onExitGame: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Panoramic voxel landscape backdrop
        Image(
            painter = painterResource(id = R.drawable.img_home_backdrop),
            contentDescription = "Mindcraft 3D voxel landscape backdrop",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Rich atmospheric gradient scrim for crisp foreground legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.72f),
                            ObsidianBg.copy(alpha = 0.42f),
                            ObsidianBg.copy(alpha = 0.88f),
                            ObsidianBg.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            val isWide = maxWidth >= 680.dp

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        HomeTitleHeader(activeWorld, activeSkin, mindcoins)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeMenuGrid(
                            activeWorld = activeWorld,
                            onPlayGame = onPlayGame,
                            onCreateNewWorld = onCreateNewWorld,
                            onSelectWorld = onSelectWorld,
                            onMultiplayer = onMultiplayer,
                            onCharacter = onCharacter,
                            onMarketplace = onMarketplace,
                            onSettings = onSettings,
                            onExitGame = onExitGame
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 560.dp)
                        .align(Alignment.Center)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    HomeTitleHeader(activeWorld, activeSkin, mindcoins)

                    Spacer(modifier = Modifier.height(16.dp))

                    HomeMenuGrid(
                        activeWorld = activeWorld,
                        onPlayGame = onPlayGame,
                        onCreateNewWorld = onCreateNewWorld,
                        onSelectWorld = onSelectWorld,
                        onMultiplayer = onMultiplayer,
                        onCharacter = onCharacter,
                        onMarketplace = onMarketplace,
                        onSettings = onSettings,
                        onExitGame = onExitGame
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTitleHeader(
    activeWorld: WorldInfo,
    activeSkin: CharacterSkin,
    mindcoins: Int
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Top status strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = SlateSurface.copy(alpha = 0.85f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BevelLight.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VoxelCharacterAvatar(skin = activeSkin, size = 34.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = activeSkin.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = activeSkin.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldGlow
                        )
                    }
                }
            }

            Surface(
                color = SlateSurface.copy(alpha = 0.85f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VoxelBlockIcon(block = BlockType.GOLD_ORE, size = 20.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$mindcoins MC",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberGold
                    )
                }
            }
        }

        // Brand emblem card
        Surface(
            color = SlateSurface.copy(alpha = 0.72f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, EmeraldPrimary.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VoxelBlockIcon(block = BlockType.GRASS, size = 56.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = stringResource(id = R.string.app_name).uppercase(),
                        style = MaterialTheme.typography.displayLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "ORIGINAL 3D BLOCK WORLD SANDBOX",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldGlow
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeMenuGrid(
    activeWorld: WorldInfo,
    onPlayGame: () -> Unit,
    onCreateNewWorld: () -> Unit,
    onSelectWorld: () -> Unit,
    onMultiplayer: () -> Unit,
    onCharacter: () -> Unit,
    onMarketplace: () -> Unit,
    onSettings: () -> Unit,
    onExitGame: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Primary Play Game CTA
        VoxelButton(
            text = stringResource(id = R.string.home_play_game),
            subtitle = "Active World: ${activeWorld.name} • ${activeWorld.gameMode.label}",
            onClick = onPlayGame,
            icon = Icons.Filled.PlayArrow,
            containerColor = EmeraldPrimary,
            contentColor = BevelDark,
            accentEdge = EmeraldGlow,
            tag = "play_game_button",
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
        )

        // World creation & selection row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VoxelButton(
                text = stringResource(id = R.string.home_create_new_world),
                onClick = onCreateNewWorld,
                icon = Icons.Filled.AddBox,
                containerColor = SlateElevated,
                accentEdge = EmeraldPrimary,
                tag = "create_new_world_button",
                modifier = Modifier.weight(1f)
            )
            VoxelButton(
                text = stringResource(id = R.string.home_select_world),
                onClick = onSelectWorld,
                icon = Icons.Filled.FolderOpen,
                containerColor = SlateElevated,
                accentEdge = AmberOak,
                tag = "select_world_button",
                modifier = Modifier.weight(1f)
            )
        }

        // Multiplayer & Character row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VoxelButton(
                text = stringResource(id = R.string.home_multiplayer),
                onClick = onMultiplayer,
                icon = Icons.Filled.Groups,
                containerColor = SlateCard,
                accentEdge = DiamondCyan,
                tag = "multiplayer_button",
                modifier = Modifier.weight(1f)
            )
            VoxelButton(
                text = stringResource(id = R.string.home_character),
                onClick = onCharacter,
                icon = Icons.Filled.Face,
                containerColor = SlateCard,
                accentEdge = EmeraldGlow,
                tag = "character_button",
                modifier = Modifier.weight(1f)
            )
        }

        // Marketplace & Settings row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VoxelButton(
                text = stringResource(id = R.string.home_marketplace),
                onClick = onMarketplace,
                icon = Icons.Filled.Storefront,
                containerColor = SlateCard,
                accentEdge = AmberGold,
                tag = "marketplace_button",
                modifier = Modifier.weight(1f)
            )
            VoxelButton(
                text = stringResource(id = R.string.home_settings),
                onClick = onSettings,
                icon = Icons.Filled.Settings,
                containerColor = SlateCard,
                accentEdge = BevelLight,
                tag = "settings_button",
                modifier = Modifier.weight(1f)
            )
        }

        // Exit Game button
        VoxelButton(
            text = stringResource(id = R.string.home_exit_game),
            onClick = onExitGame,
            icon = Icons.AutoMirrored.Filled.ExitToApp,
            containerColor = SlateSurface.copy(alpha = 0.92f),
            contentColor = HealthRed,
            accentEdge = HealthRed.copy(alpha = 0.6f),
            tag = "exit_game_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}
