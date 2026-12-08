package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FriendProfile
import com.example.model.MultiplayerServer
import com.example.ui.components.MindcraftTopBar
import com.example.ui.components.SettingsToggleRow
import com.example.ui.components.VoxelButton
import com.example.ui.theme.AmberGold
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

@Composable
fun MultiplayerScreen(
    servers: List<MultiplayerServer>,
    hostWorldEnabled: Boolean,
    onToggleHostWorld: (Boolean) -> Unit,
    onAddServer: (String, String) -> Unit,
    onJoinServer: (MultiplayerServer) -> Unit,
    onOpenFriends: () -> Unit,
    onBack: () -> Unit
) {
    var joinCode by remember { mutableStateOf("") }

    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            MindcraftTopBar(
                title = stringResource(id = R.string.screen_multiplayer),
                subtitle = "LAN worlds, Realms & friend sessions",
                onBack = onBack,
                actions = {
                    VoxelButton(
                        text = stringResource(id = R.string.screen_friends),
                        onClick = onOpenFriends,
                        icon = Icons.Filled.Groups,
                        containerColor = DiamondCyan,
                        contentColor = BevelDark,
                        accentEdge = EmeraldGlow,
                        tag = "open_friends_button"
                    )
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
            item {
                SettingsToggleRow(
                    title = "Host Local Multiplayer World",
                    subtitle = if (hostWorldEnabled) "Visible to LAN & Friends (Code: M3D-742)" else "Share your active world on local Wi-Fi",
                    checked = hostWorldEnabled,
                    onCheckedChange = onToggleHostWorld,
                    testTag = "host_world_switch"
                )
            }

            item {
                Surface(
                    color = SlateSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BevelLight.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Join by Realm Code", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = joinCode,
                                onValueChange = { joinCode = it },
                                placeholder = { Text("Enter code e.g. EMR-409") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("join_code_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = DiamondCyan,
                                    unfocusedBorderColor = BevelLight,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                )
                            )
                            VoxelButton(
                                text = "Add",
                                onClick = {
                                    onAddServer("Realm ${joinCode.ifBlank { "Custom" }}", joinCode)
                                    joinCode = ""
                                },
                                icon = Icons.Filled.Add,
                                containerColor = EmeraldPrimary,
                                contentColor = BevelDark,
                                accentEdge = EmeraldGlow,
                                tag = "add_server_button"
                            )
                        }
                    }
                }
            }

            item {
                Text("Available Servers & LAN Worlds", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }

            items(servers, key = { it.id }) { server ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SlateElevated,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (server.isLan) EmeraldPrimary.copy(alpha = 0.45f) else BevelLight.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = SlateCard,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = if (server.isLan) Icons.Filled.Wifi else Icons.Filled.Groups,
                                contentDescription = server.name,
                                tint = if (server.isLan) EmeraldPrimary else DiamondCyan,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(server.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(
                                text = "Host: ${server.hostName} • ${server.gameMode.label}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = "${server.playersOnline}/${server.maxPlayers} Players • ${server.pingMs}ms • Code ${server.joinCode}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberGold
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        VoxelButton(
                            text = "Join",
                            onClick = { onJoinServer(server) },
                            icon = Icons.Filled.PlayArrow,
                            containerColor = EmeraldPrimary,
                            contentColor = BevelDark,
                            accentEdge = EmeraldGlow,
                            tag = "join_server_${server.id}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FriendsScreen(
    friends: List<FriendProfile>,
    onToggleInvite: (String) -> Unit,
    onAddFriend: (String) -> Unit,
    onJoinFriendWorld: (FriendProfile) -> Unit,
    onBack: () -> Unit
) {
    var gamerTag by remember { mutableStateOf("") }

    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            MindcraftTopBar(
                title = stringResource(id = R.string.screen_friends),
                subtitle = "${friends.count { it.isOnline }} friends online",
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    color = SlateSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BevelLight.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = gamerTag,
                            onValueChange = { gamerTag = it },
                            placeholder = { Text("Add friend by GamerTag") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_friend_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldPrimary,
                                unfocusedBorderColor = BevelLight,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                        VoxelButton(
                            text = "Add",
                            onClick = {
                                onAddFriend(gamerTag)
                                gamerTag = ""
                            },
                            icon = Icons.Filled.GroupAdd,
                            containerColor = EmeraldPrimary,
                            contentColor = BevelDark,
                            accentEdge = EmeraldGlow,
                            tag = "add_friend_button"
                        )
                    }
                }
            }

            items(friends, key = { it.id }) { friend ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SlateElevated,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BevelLight.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(friend.avatarColor.copy(alpha = 0.22f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .background(if (friend.isOnline) EmeraldPrimary else TextSecondary, CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(friend.gamerTag, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(friend.activity, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                        if (friend.isOnline) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                VoxelButton(
                                    text = if (friend.invited) "Invited" else "Invite",
                                    onClick = { onToggleInvite(friend.id) },
                                    containerColor = if (friend.invited) SlateCard else SlateSurface,
                                    accentEdge = if (friend.invited) EmeraldPrimary else BevelLight
                                )
                                VoxelButton(
                                    text = "Join",
                                    onClick = { onJoinFriendWorld(friend) },
                                    containerColor = EmeraldPrimary,
                                    contentColor = BevelDark,
                                    accentEdge = EmeraldGlow
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
