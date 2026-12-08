package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BlockType
import com.example.ui.components.MindcraftTopBar
import com.example.ui.components.VoxelBlockIcon
import com.example.ui.components.VoxelButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BevelDark
import com.example.ui.theme.BevelLight
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HealthRed
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.InGameUiState
import kotlin.math.roundToInt

@Composable
fun SaveWorldScreen(
    gameState: InGameUiState,
    onSaveNow: () -> Unit,
    onResumeGame: () -> Unit,
    onExitToHome: () -> Unit,
    onBack: () -> Unit
) {
    var savedCompleted by remember { mutableStateOf(!gameState.hasUnsavedChanges) }

    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            MindcraftTopBar(
                title = stringResource(id = R.string.screen_save_world),
                subtitle = "Preserve terrain edits, inventory & position",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                color = SlateSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, if (savedCompleted) EmeraldPrimary.copy(alpha = 0.6f) else AmberGold.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (savedCompleted) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "World Saved",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(56.dp)
                        )
                    } else {
                        VoxelBlockIcon(block = BlockType.CHEST, size = 56.dp)
                    }

                    Text(
                        text = gameState.worldName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = if (savedCompleted) "All voxel blocks & player progress saved!" else "You have unsaved terrain & inventory changes.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (savedCompleted) EmeraldGlow else AmberGold
                    )
                    Text(
                        text = "Position: (${gameState.playerX.roundToInt()}, ${gameState.playerY.roundToInt()}, ${gameState.playerZ.roundToInt()}) • Health ${gameState.health}/20",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    VoxelButton(
                        text = if (savedCompleted) "Save Again" else "Save World Now",
                        onClick = {
                            onSaveNow()
                            savedCompleted = true
                        },
                        icon = Icons.Filled.Save,
                        containerColor = EmeraldPrimary,
                        contentColor = BevelDark,
                        accentEdge = EmeraldGlow,
                        tag = "confirm_save_world_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                    VoxelButton(
                        text = "Back to 3D Game Screen",
                        onClick = onResumeGame,
                        icon = Icons.Filled.PlayArrow,
                        containerColor = SlateElevated,
                        tag = "save_resume_game_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                    VoxelButton(
                        text = "Return to Home Screen",
                        onClick = onExitToHome,
                        icon = Icons.Filled.Home,
                        containerColor = SlateCard,
                        tag = "save_exit_home_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun ExitGameScreen(
    activeWorldName: String,
    hasUnsavedChanges: Boolean,
    fromInGame: Boolean,
    onSaveAndReturnHome: () -> Unit,
    onReturnHome: () -> Unit,
    onQuitApplication: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            MindcraftTopBar(
                title = stringResource(id = R.string.screen_exit_game),
                subtitle = "Confirm leaving session or closing Mindcraft 3D",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                color = SlateSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, HealthRed.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Exit Game",
                        tint = HealthRed,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Leave Mindcraft 3D?",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = if (fromInGame && hasUnsavedChanges) {
                            "World '$activeWorldName' has unsaved block changes."
                        } else {
                            "Choose whether to return to the Home Screen or close the game."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    if (fromInGame) {
                        VoxelButton(
                            text = "Save World & Exit to Home",
                            onClick = onSaveAndReturnHome,
                            icon = Icons.Filled.Save,
                            containerColor = EmeraldPrimary,
                            contentColor = BevelDark,
                            accentEdge = EmeraldGlow,
                            tag = "exit_save_home_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                        VoxelButton(
                            text = "Exit to Home Without Saving",
                            onClick = onReturnHome,
                            icon = Icons.Filled.Home,
                            containerColor = SlateElevated,
                            tag = "exit_home_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    VoxelButton(
                        text = "Cancel & Stay",
                        onClick = onBack,
                        icon = Icons.Filled.PlayArrow,
                        containerColor = SlateCard,
                        tag = "exit_cancel_button",
                        modifier = Modifier.fillMaxWidth()
                    )

                    VoxelButton(
                        text = "Quit Mindcraft 3D",
                        onClick = onQuitApplication,
                        icon = Icons.Filled.PowerSettingsNew,
                        containerColor = HealthRed.copy(alpha = 0.18f),
                        contentColor = HealthRed,
                        accentEdge = HealthRed.copy(alpha = 0.65f),
                        tag = "quit_app_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
