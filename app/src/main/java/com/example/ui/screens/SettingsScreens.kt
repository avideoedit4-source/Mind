package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AudioSettingsState
import com.example.model.GameSettingsState
import com.example.model.GraphicsSettingsState
import com.example.model.MindcraftCatalog
import com.example.ui.components.MindcraftTopBar
import com.example.ui.components.SettingsSliderRow
import com.example.ui.components.SettingsToggleRow
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberOak
import com.example.ui.theme.BevelDark
import com.example.ui.theme.BevelLight
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun SettingsHubScreen(
    onOpenGameSettings: () -> Unit,
    onOpenAudioSettings: () -> Unit,
    onOpenGraphicsSettings: () -> Unit,
    onOpenLanguageSettings: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            MindcraftTopBar(
                title = stringResource(id = R.string.home_settings),
                subtitle = "Customize Mindcraft 3D controls, audio & visuals",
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingsNavCard(
                    title = stringResource(id = R.string.screen_game_settings),
                    subtitle = "FOV, touch sensitivity, auto-jump, and coordinates",
                    icon = Icons.Filled.SportsEsports,
                    accent = EmeraldPrimary,
                    onClick = onOpenGameSettings,
                    tag = "nav_game_settings"
                )
                SettingsNavCard(
                    title = stringResource(id = R.string.screen_audio_settings),
                    subtitle = "Master volume, music, sound effects, and biome audio",
                    icon = Icons.Filled.VolumeUp,
                    accent = AmberOak,
                    onClick = onOpenAudioSettings,
                    tag = "nav_audio_settings"
                )
                SettingsNavCard(
                    title = stringResource(id = R.string.screen_graphics_settings),
                    subtitle = "Render distance, fancy clouds, smooth lighting, FPS",
                    icon = Icons.Filled.DisplaySettings,
                    accent = DiamondCyan,
                    onClick = onOpenGraphicsSettings,
                    tag = "nav_graphics_settings"
                )
                SettingsNavCard(
                    title = stringResource(id = R.string.screen_language_settings),
                    subtitle = "Interface & world text language preferences",
                    icon = Icons.Filled.Language,
                    accent = AmberGold,
                    onClick = onOpenLanguageSettings,
                    tag = "nav_language_settings"
                )
                SettingsNavCard(
                    title = stringResource(id = R.string.screen_privacy_policy),
                    subtitle = "Data protection, offline storage & multiplayer safety",
                    icon = Icons.Filled.PrivacyTip,
                    accent = BevelLight,
                    onClick = onOpenPrivacyPolicy,
                    tag = "nav_privacy_policy"
                )
            }
        }
    }
}

@Composable
private fun SettingsNavCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        color = SlateElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = SlateCard, shape = RoundedCornerShape(10.dp)) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open $title",
                tint = TextSecondary
            )
        }
    }
}

@Composable
fun GameSettingsScreen(
    state: GameSettingsState,
    onUpdate: (GameSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            MindcraftTopBar(
                title = stringResource(id = R.string.screen_game_settings),
                subtitle = "Controls, camera & gameplay behavior",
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
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)) {
                SettingsSliderRow(
                    title = "Field of View (FOV)",
                    subtitle = "Adjust 3D camera perspective angle",
                    valueText = "${state.fov.roundToInt()}°",
                    value = state.fov,
                    valueRange = 55f..95f,
                    onValueChange = { onUpdate(state.copy(fov = it)) },
                    testTag = "slider_fov"
                )
                SettingsSliderRow(
                    title = "Touch Sensitivity",
                    subtitle = "Camera drag look speed inside 3D Game Screen",
                    valueText = "${(state.touchSensitivity * 100).roundToInt()}%",
                    value = state.touchSensitivity,
                    valueRange = 0.4f..2.0f,
                    onValueChange = { onUpdate(state.copy(touchSensitivity = it)) },
                    testTag = "slider_sensitivity"
                )
                SettingsToggleRow(
                    title = "Auto-Jump",
                    subtitle = "Automatically climb 1-block ledges while walking",
                    checked = state.autoJump,
                    onCheckedChange = { onUpdate(state.copy(autoJump = it)) },
                    testTag = "toggle_auto_jump"
                )
                SettingsToggleRow(
                    title = "Show Coordinates",
                    subtitle = "Display live X, Y, Z position on the HUD",
                    checked = state.showCoordinates,
                    onCheckedChange = { onUpdate(state.copy(showCoordinates = it)) },
                    testTag = "toggle_coordinates"
                )
                SettingsToggleRow(
                    title = "Split Controls",
                    subtitle = "Keep center crosshair locked for block targeting",
                    checked = state.splitControls,
                    onCheckedChange = { onUpdate(state.copy(splitControls = it)) },
                    testTag = "toggle_split_controls"
                )
                SettingsToggleRow(
                    title = "Peaceful Health Regeneration",
                    subtitle = "Slowly recover Health hearts over time",
                    checked = state.peacefulRegen,
                    onCheckedChange = { onUpdate(state.copy(peacefulRegen = it)) },
                    testTag = "toggle_peaceful_regen"
                )
            }
        }
    }
}

@Composable
fun AudioSettingsScreen(
    state: AudioSettingsState,
    onUpdate: (AudioSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            MindcraftTopBar(
                title = stringResource(id = R.string.screen_audio_settings),
                subtitle = "Sound mixing & ambient biome audio",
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
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)) {
                SettingsSliderRow(
                    title = "Master Volume",
                    subtitle = "Overall game sound level",
                    valueText = "${(state.masterVolume * 100).roundToInt()}%",
                    value = state.masterVolume,
                    valueRange = 0f..1f,
                    onValueChange = { onUpdate(state.copy(masterVolume = it)) },
                    testTag = "slider_master_volume"
                )
                SettingsSliderRow(
                    title = "Music Volume",
                    subtitle = "Original Mindcraft 3D soundtrack",
                    valueText = "${(state.musicVolume * 100).roundToInt()}%",
                    value = state.musicVolume,
                    valueRange = 0f..1f,
                    onValueChange = { onUpdate(state.copy(musicVolume = it)) },
                    testTag = "slider_music_volume"
                )
                SettingsSliderRow(
                    title = "Sound Effects",
                    subtitle = "Block breaking, placing & tool swings",
                    valueText = "${(state.sfxVolume * 100).roundToInt()}%",
                    value = state.sfxVolume,
                    valueRange = 0f..1f,
                    onValueChange = { onUpdate(state.copy(sfxVolume = it)) },
                    testTag = "slider_sfx_volume"
                )
                SettingsToggleRow(
                    title = "Ambient Biomes",
                    subtitle = "Wind, water & forest atmosphere",
                    checked = state.ambientBiomes,
                    onCheckedChange = { onUpdate(state.copy(ambientBiomes = it)) },
                    testTag = "toggle_ambient_biomes"
                )
                SettingsToggleRow(
                    title = "Block Footsteps",
                    subtitle = "Distinct crunch sounds per block material",
                    checked = state.blockFootsteps,
                    onCheckedChange = { onUpdate(state.copy(blockFootsteps = it)) },
                    testTag = "toggle_footsteps"
                )
                SettingsToggleRow(
                    title = "UI Click Feedback",
                    subtitle = "Tactile click tones in menus",
                    checked = state.uiClicks,
                    onCheckedChange = { onUpdate(state.copy(uiClicks = it)) },
                    testTag = "toggle_ui_clicks"
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GraphicsSettingsScreen(
    state: GraphicsSettingsState,
    onUpdate: (GraphicsSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            MindcraftTopBar(
                title = stringResource(id = R.string.screen_graphics_settings),
                subtitle = "3D renderer distance, lighting & frame pacing",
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
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)) {
                SettingsSliderRow(
                    title = "Render Distance",
                    subtitle = "Visible 3D voxel radius around player",
                    valueText = "${state.renderDistanceChunks} Chunks",
                    value = state.renderDistanceChunks.toFloat(),
                    valueRange = 4f..12f,
                    onValueChange = { onUpdate(state.copy(renderDistanceChunks = it.roundToInt())) },
                    testTag = "slider_render_distance"
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    color = SlateElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BevelLight.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Max Frame Rate", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("Target refresh rate for 3D Game Screen", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        FlowRow(
                            modifier = Modifier.padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(30, 60, 90).forEach { fps ->
                                FilterChip(
                                    selected = state.maxFps == fps,
                                    onClick = { onUpdate(state.copy(maxFps = fps)) },
                                    label = { Text("$fps FPS") },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = BevelDark,
                                        containerColor = SlateCard,
                                        labelColor = TextPrimary
                                    )
                                )
                            }
                        }
                    }
                }

                SettingsToggleRow(
                    title = "Fancy Clouds",
                    subtitle = "Render volumetric voxel clouds in the 3D sky",
                    checked = state.fancyClouds,
                    onCheckedChange = { onUpdate(state.copy(fancyClouds = it)) },
                    testTag = "toggle_fancy_clouds"
                )
                SettingsToggleRow(
                    title = "Smooth Lighting",
                    subtitle = "Apply distance-based atmospheric block shading",
                    checked = state.smoothLighting,
                    onCheckedChange = { onUpdate(state.copy(smoothLighting = it)) },
                    testTag = "toggle_smooth_lighting"
                )
                SettingsToggleRow(
                    title = "Entity Shadows",
                    subtitle = "Draw grounded shadows beneath 3D creatures",
                    checked = state.entityShadows,
                    onCheckedChange = { onUpdate(state.copy(entityShadows = it)) },
                    testTag = "toggle_entity_shadows"
                )
                SettingsToggleRow(
                    title = "Anti-Aliasing",
                    subtitle = "Smooth diagonal block edges in 3D view",
                    checked = state.antiAliasing,
                    onCheckedChange = { onUpdate(state.copy(antiAliasing = it)) },
                    testTag = "toggle_aa"
                )
            }
        }
    }
}

@Composable
fun LanguageSettingsScreen(
    selectedLanguageCode: String,
    onSelectLanguage: (String) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            MindcraftTopBar(
                title = stringResource(id = R.string.screen_language_settings),
                subtitle = "Select English regional formatting",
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
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MindcraftCatalog.supportedLanguages.forEach { lang ->
                    val selected = lang.code == selectedLanguageCode
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectLanguage(lang.code) }
                            .testTag("lang_option_${lang.code}"),
                        color = if (selected) SlateCard else SlateElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) EmeraldPrimary else BevelLight.copy(alpha = 0.25f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(lang.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                Text("${lang.region} • ${lang.code}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Active Language",
                                    tint = EmeraldPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            MindcraftTopBar(
                title = stringResource(id = R.string.screen_privacy_policy),
                subtitle = "Mindcraft 3D Player Privacy & Data Transparency",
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
                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PolicySection(
                    title = "1. Local Preferences & Worlds",
                    body = "Mindcraft 3D stores your Game Settings, Audio Settings, Graphics Settings, and Language preferences directly on your device. No third-party ad trackers or behavioral analytics SDKs are included."
                )
                PolicySection(
                    title = "2. Multiplayer & Friends",
                    body = "When joining LAN worlds or sharing Realm join codes with Friends, only your chosen explorer GamerTag and active character skin are shared inside the active session."
                )
                PolicySection(
                    title = "3. Device Permissions",
                    body = "Mindcraft 3D follows least-privilege Android permissions and does not request access to your contacts, microphone, camera, or external photo library."
                )
                PolicySection(
                    title = "4. Player Control",
                    body = "You can delete any saved world or clear local app preferences at any time directly from World Selection or your Android system settings."
                )
            }
        }
    }
}

@Composable
private fun PolicySection(title: String, body: String) {
    Surface(
        color = SlateSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BevelLight.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = EmeraldPrimary)
            Text(body, style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
        }
    }
}
