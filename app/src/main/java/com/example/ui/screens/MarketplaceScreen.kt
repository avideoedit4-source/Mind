package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BlockType
import com.example.model.MarketplaceItem
import com.example.ui.components.MindcraftTopBar
import com.example.ui.components.VoxelBlockIcon
import com.example.ui.components.VoxelButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BevelDark
import com.example.ui.theme.BevelLight
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MarketplaceScreen(
    mindcoins: Int,
    items: List<MarketplaceItem>,
    onUnlockOrEquip: (String) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            MindcraftTopBar(
                title = stringResource(id = R.string.screen_marketplace),
                subtitle = "Worlds, texture packs & skin bundles",
                onBack = onBack,
                actions = {
                    Surface(
                        color = SlateElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VoxelBlockIcon(block = BlockType.GOLD_ORE, size = 18.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$mindcoins MC",
                                style = MaterialTheme.typography.labelLarge,
                                color = AmberGold
                            )
                        }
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
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, AmberGold.copy(alpha = 0.45f))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_marketplace_banner),
                            contentDescription = "Featured Marketplace Banner",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(ObsidianBg.copy(alpha = 0.1f), ObsidianBg.copy(alpha = 0.92f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "FEATURED EXPANSION",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberGold
                            )
                            Text(
                                text = "Crystal Cavern Adventure",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Explore glowing geodes and ancient sandstone temples",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            items(items, key = { it.id }) { item ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SlateElevated,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, item.accentColor.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = SlateCard,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BevelLight.copy(alpha = 0.3f))
                        ) {
                            Box(modifier = Modifier.padding(10.dp)) {
                                VoxelBlockIcon(
                                    block = when (item.category) {
                                        "Texture Pack" -> BlockType.GRASS
                                        "Adventure Map" -> BlockType.SAND
                                        "Skin Pack" -> BlockType.DIAMOND_ORE
                                        else -> BlockType.CHEST
                                    },
                                    size = 38.dp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = item.accentColor
                            )
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "by ${item.creator}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "Rating",
                                    tint = AmberGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = item.rating,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberGold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        val buttonText = when {
                            item.equipped -> "Equipped"
                            item.owned -> "Equip"
                            item.priceCoins == 0 -> "Free"
                            else -> "${item.priceCoins} MC"
                        }
                        VoxelButton(
                            text = buttonText,
                            onClick = { onUnlockOrEquip(item.id) },
                            containerColor = if (item.equipped) EmeraldPrimary else SlateCard,
                            contentColor = if (item.equipped) BevelDark else TextPrimary,
                            accentEdge = if (item.equipped) EmeraldGlow else AmberGold,
                            tag = "marketplace_item_${item.id}"
                        )
                    }
                }
            }
        }
    }
}
