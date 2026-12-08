package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.BlockType
import com.example.model.CharacterSkin
import com.example.ui.theme.BevelDark
import com.example.ui.theme.BevelLight
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun VoxelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String = text.lowercase().replace(" ", "_"),
    icon: ImageVector? = null,
    containerColor: Color = SlateCard,
    contentColor: Color = TextPrimary,
    accentEdge: Color = BevelLight,
    subtitle: String? = null
) {
    Surface(
        modifier = modifier
            .testTag(tag)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .drawBehind {
                // Crisp top/left highlight and bottom/right shadow bevel
                drawLine(
                    color = accentEdge.copy(alpha = 0.65f),
                    start = Offset(0f, 1.5f),
                    end = Offset(size.width, 1.5f),
                    strokeWidth = 3f
                )
                drawLine(
                    color = BevelDark.copy(alpha = 0.9f),
                    start = Offset(0f, size.height - 2f),
                    end = Offset(size.width, size.height - 2f),
                    strokeWidth = 4f
                )
            },
        color = containerColor,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.5.dp, accentEdge.copy(alpha = 0.45f)),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = text,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun MindcraftTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SlateSurface.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, BevelLight.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .testTag("back_button")
                    .minimumInteractiveComponentSize()
                    .background(SlateElevated, RoundedCornerShape(8.dp))
                    .border(1.dp, BevelLight.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            actions()
        }
    }
}

@Composable
fun VoxelBlockIcon(
    block: BlockType,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        if (block == BlockType.TORCH) {
            drawRect(
                color = block.sideColor,
                topLeft = Offset(w * 0.42f, h * 0.32f),
                size = Size(w * 0.16f, h * 0.56f)
            )
            drawRect(
                color = block.topColor,
                topLeft = Offset(w * 0.36f, h * 0.14f),
                size = Size(w * 0.28f, h * 0.22f)
            )
            return@Canvas
        }

        if (block == BlockType.STICK) {
            drawLine(
                color = block.topColor,
                start = Offset(w * 0.22f, h * 0.78f),
                end = Offset(w * 0.78f, h * 0.22f),
                strokeWidth = w * 0.14f
            )
            return@Canvas
        }

        if (block.isTool) {
            // Handle
            drawLine(
                color = Color(0xFF8C5B2C),
                start = Offset(w * 0.24f, h * 0.80f),
                end = Offset(w * 0.68f, h * 0.36f),
                strokeWidth = w * 0.12f
            )
            // Tool head
            drawRect(
                color = block.topColor,
                topLeft = Offset(w * 0.45f, h * 0.16f),
                size = Size(w * 0.38f, h * 0.24f)
            )
            drawRect(
                color = block.accentColor,
                topLeft = Offset(w * 0.62f, h * 0.22f),
                size = Size(w * 0.22f, h * 0.32f)
            )
            return@Canvas
        }

        // Isometric 3D cube projection
        val cx = w * 0.5f
        val topY = h * 0.10f
        val midTopY = h * 0.32f
        val midBotY = h * 0.70f
        val botY = h * 0.90f
        val leftX = w * 0.14f
        val rightX = w * 0.86f

        val topFace = Path().apply {
            moveTo(cx, topY)
            lineTo(rightX, midTopY)
            lineTo(cx, h * 0.52f)
            lineTo(leftX, midTopY)
            close()
        }
        val leftFace = Path().apply {
            moveTo(leftX, midTopY)
            lineTo(cx, h * 0.52f)
            lineTo(cx, botY)
            lineTo(leftX, midBotY)
            close()
        }
        val rightFace = Path().apply {
            moveTo(cx, h * 0.52f)
            lineTo(rightX, midTopY)
            lineTo(rightX, midBotY)
            lineTo(cx, botY)
            close()
        }

        drawPath(topFace, color = block.topColor)
        drawPath(leftFace, color = block.sideColor)
        drawPath(rightFace, color = block.sideColor.copy(alpha = 0.82f))

        // Ore / grass edge accent
        if (block == BlockType.GRASS) {
            drawLine(
                color = block.accentColor,
                start = Offset(leftX, midTopY + 3f),
                end = Offset(cx, h * 0.52f + 3f),
                strokeWidth = 5f
            )
        } else if (block == BlockType.DIAMOND_ORE || block == BlockType.GOLD_ORE || block == BlockType.CHEST) {
            drawRect(
                color = block.accentColor,
                topLeft = Offset(w * 0.26f, h * 0.50f),
                size = Size(w * 0.14f, h * 0.12f)
            )
            drawRect(
                color = block.accentColor,
                topLeft = Offset(w * 0.60f, h * 0.55f),
                size = Size(w * 0.12f, h * 0.12f)
            )
        }

        val outlineColor = Color.Black.copy(alpha = 0.35f)
        drawPath(topFace, color = outlineColor, style = Stroke(width = 1.6f))
        drawPath(leftFace, color = outlineColor, style = Stroke(width = 1.6f))
        drawPath(rightFace, color = outlineColor, style = Stroke(width = 1.6f))
    }
}

@Composable
fun VoxelCharacterAvatar(
    skin: CharacterSkin,
    modifier: Modifier = Modifier,
    size: Dp = 110.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Subtle platform pedestal
        drawRect(
            brush = Brush.horizontalGradient(listOf(EmeraldDark, EmeraldPrimary)),
            topLeft = Offset(w * 0.20f, h * 0.88f),
            size = Size(w * 0.60f, h * 0.08f)
        )

        // Legs
        drawRect(skin.pantsColor, Offset(w * 0.36f, h * 0.62f), Size(w * 0.13f, h * 0.26f))
        drawRect(skin.pantsColor.copy(alpha = 0.85f), Offset(w * 0.51f, h * 0.62f), Size(w * 0.13f, h * 0.26f))

        // Arms
        drawRect(skin.tunicColor.copy(alpha = 0.88f), Offset(w * 0.23f, h * 0.34f), Size(w * 0.11f, h * 0.26f))
        drawRect(skin.tunicColor.copy(alpha = 0.88f), Offset(w * 0.66f, h * 0.34f), Size(w * 0.11f, h * 0.26f))
        // Hands
        drawRect(skin.skinTone, Offset(w * 0.23f, h * 0.56f), Size(w * 0.11f, h * 0.07f))
        drawRect(skin.skinTone, Offset(w * 0.66f, h * 0.56f), Size(w * 0.11f, h * 0.07f))

        // Torso
        drawRect(skin.tunicColor, Offset(w * 0.35f, h * 0.34f), Size(w * 0.30f, h * 0.29f))
        drawRect(skin.accentColor, Offset(w * 0.35f, h * 0.57f), Size(w * 0.30f, h * 0.05f))

        // Head
        drawRect(skin.skinTone, Offset(w * 0.37f, h * 0.10f), Size(w * 0.26f, h * 0.23f))
        // Hair
        drawRect(skin.hairColor, Offset(w * 0.37f, h * 0.08f), Size(w * 0.26f, h * 0.08f))
        // Eyes
        drawRect(Color(0xFF1A2026), Offset(w * 0.42f, h * 0.20f), Size(w * 0.05f, h * 0.05f))
        drawRect(Color(0xFF1A2026), Offset(w * 0.53f, h * 0.20f), Size(w * 0.05f, h * 0.05f))
    }
}

@Composable
fun SettingsSliderRow(
    title: String,
    subtitle: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        color = SlateElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BevelLight.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag),
                colors = SliderDefaults.colors(
                    thumbColor = EmeraldPrimary,
                    activeTrackColor = EmeraldPrimary,
                    inactiveTrackColor = SlateCard
                )
            )
        }
    }
}

@Composable
fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) },
        color = SlateElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BevelLight.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = BevelDark,
                    checkedTrackColor = EmeraldPrimary,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = SlateCard
                )
            )
        }
    }
}
