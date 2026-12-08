package com.example.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import com.example.model.BlockType
import com.example.model.GraphicsSettingsState
import com.example.model.MobEntity
import com.example.model.VoxelPos
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.SkyDayHorizon
import com.example.ui.theme.SkyDayTop
import com.example.ui.viewmodel.InGameUiState
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

private data class ProjectedBlock(
    val pos: VoxelPos,
    val block: BlockType,
    val distSq: Float
)

@Composable
fun Voxel3DGameCanvas(
    state: InGameUiState,
    heldItem: BlockType?,
    fovDegrees: Float,
    graphics: GraphicsSettingsState,
    onCameraDrag: (dx: Float, dy: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("3d_game_screen")
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onCameraDrag(dragAmount.x, -dragAmount.y)
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val focal = (w * 0.5f) / tan(Math.toRadians((fovDegrees * 0.5f).toDouble())).toFloat().coerceAtLeast(0.35f)

        val camX = state.playerX
        val camY = state.playerY + 1.45f
        val camZ = state.playerZ
        val sinY = sin(state.yaw)
        val cosY = cos(state.yaw)
        val sinP = sin(state.pitch)
        val cosP = cos(state.pitch)

        // 1. Sky & Horizon
        val horizonY = (h * 0.5f + sinP * h * 0.65f).coerceIn(-h * 0.5f, h * 1.5f)
        val sunFactor = (0.65f + 0.35f * sin(state.dayProgress * 6.283f)).coerceIn(0.25f, 1.0f)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    SkyDayTop.copy(alpha = sunFactor),
                    SkyDayHorizon.copy(alpha = (sunFactor + 0.15f).coerceAtMost(1f)),
                    Color(0xFF284735)
                )
            ),
            size = size
        )

        // Sun / Moon voxel disc
        val sunScreenX = w * 0.5f - sinY * w * 0.35f
        val sunScreenY = (horizonY - h * 0.32f).coerceIn(40f, h * 0.5f)
        drawRect(
            color = Color(0xFFFFF3B0),
            topLeft = Offset(sunScreenX - 24f, sunScreenY - 24f),
            size = Size(48f, 48f)
        )

        // Fancy blocky clouds
        if (graphics.fancyClouds) {
            val cloudOffset = ((state.dayProgress * 800f) % (w + 300f)) - 150f
            for (i in 0..3) {
                val cx = (cloudOffset + i * (w * 0.34f) - state.yaw * 140f) % (w + 260f) - 100f
                val cy = (horizonY - h * (0.28f - (i % 2) * 0.08f)).coerceAtLeast(20f)
                drawRect(
                    color = Color.White.copy(alpha = 0.72f),
                    topLeft = Offset(cx, cy),
                    size = Size(120f + (i % 2) * 40f, 22f)
                )
                drawRect(
                    color = Color(0xFFDCEBF5).copy(alpha = 0.65f),
                    topLeft = Offset(cx + 16f, cy + 20f),
                    size = Size(88f, 8f)
                )
            }
        }

        // Helper for 3D world point -> 2D screen projection
        fun project(wx: Float, wy: Float, wz: Float): Pair<Offset, Float>? {
            val dx = wx - camX
            val dy = wy - camY
            val dz = wz - camZ

            // Yaw rotation around Y
            val rx = dx * cosY - dz * sinY
            val rz1 = dx * sinY + dz * cosY

            // Pitch rotation around X
            val ry = dy * cosP - rz1 * sinP
            val rz = dy * sinP + rz1 * cosP

            if (rz <= 0.22f) return null
            val sx = w * 0.5f + (rx / rz) * focal
            val sy = h * 0.5f - (ry / rz) * focal
            return Offset(sx, sy) to rz
        }

        // 2. Collect visible blocks within render distance
        val maxRange = graphics.renderDistanceChunks.coerceIn(4, 12) + 2f
        val maxRangeSq = maxRange * maxRange

        val visibleBlocks = ArrayList<ProjectedBlock>(512)
        for ((pos, block) in state.worldBlocks) {
            val dx = (pos.x + 0.5f) - camX
            val dy = (pos.y + 0.5f) - camY
            val dz = (pos.z + 0.5f) - camZ
            val distSq = dx * dx + dy * dy + dz * dz
            if (distSq > maxRangeSq) continue

            // Quick forward check against camera forward vector
            val forwardDot = dx * (sinY * cosP) + dy * sinP + dz * (cosY * cosP)
            if (forwardDot < -1.3f) continue

            // Occlusion culling: skip interior blocks surrounded on all 6 sides by solid blocks
            val fullyHidden =
                state.worldBlocks[VoxelPos(pos.x + 1, pos.y, pos.z)]?.isSolid == true &&
                state.worldBlocks[VoxelPos(pos.x - 1, pos.y, pos.z)]?.isSolid == true &&
                state.worldBlocks[VoxelPos(pos.x, pos.y + 1, pos.z)]?.isSolid == true &&
                state.worldBlocks[VoxelPos(pos.x, pos.y - 1, pos.z)]?.isSolid == true &&
                state.worldBlocks[VoxelPos(pos.x, pos.y, pos.z + 1)]?.isSolid == true &&
                state.worldBlocks[VoxelPos(pos.x, pos.y, pos.z - 1)]?.isSolid == true
            if (fullyHidden) continue

            visibleBlocks.add(ProjectedBlock(pos, block, distSq))
        }

        // Painter's algorithm sort: farthest to nearest
        visibleBlocks.sortByDescending { it.distSq }

        // 3. Draw 3D voxel blocks
        for (item in visibleBlocks) {
            val p = item.pos
            val x0 = p.x.toFloat()
            val x1 = x0 + 1f
            val y0 = p.y.toFloat()
            val y1 = if (item.block == BlockType.WATER) y0 + 0.85f else y0 + 1f
            val z0 = p.z.toFloat()
            val z1 = z0 + 1f

            if (item.block == BlockType.TORCH) {
                drawTorch3D(x0 + 0.5f, y0, z0 + 0.5f, ::project)
                continue
            }

            // Project 8 corners
            val c000 = project(x0, y0, z0)?.first
            val c100 = project(x1, y0, z0)?.first
            val c110 = project(x1, y1, z0)?.first
            val c010 = project(x0, y1, z0)?.first
            val c001 = project(x0, y0, z1)?.first
            val c101 = project(x1, y0, z1)?.first
            val c111 = project(x1, y1, z1)?.first
            val c011 = project(x0, y1, z1)?.first

            val shadeFactor = if (graphics.smoothLighting) {
                (1f - (item.distSq / (maxRangeSq * 1.4f))).coerceIn(0.45f, 1f)
            } else 1f

            val isTarget = state.targetBreakPos == p

            // Draw only visible faces relative to camera
            if (camY > y1 && c010 != null && c110 != null && c111 != null && c011 != null) {
                drawQuad(
                    c010, c110, c111, c011,
                    item.block.topColor.darken(1f - shadeFactor * 0.95f),
                    isTarget
                )
            } else if (camY < y0 && c000 != null && c100 != null && c101 != null && c001 != null) {
                drawQuad(
                    c000, c100, c101, c001,
                    item.block.sideColor.darken(0.35f),
                    isTarget
                )
            }

            if (camZ < z0 && c000 != null && c100 != null && c110 != null && c010 != null) {
                drawQuad(
                    c000, c100, c110, c010,
                    item.block.sideColor.darken(0.15f + (1f - shadeFactor) * 0.4f),
                    isTarget
                )
            } else if (camZ > z1 && c001 != null && c101 != null && c111 != null && c011 != null) {
                drawQuad(
                    c001, c101, c111, c011,
                    item.block.sideColor.darken(0.20f + (1f - shadeFactor) * 0.4f),
                    isTarget
                )
            }

            if (camX < x0 && c000 != null && c001 != null && c011 != null && c010 != null) {
                drawQuad(
                    c000, c001, c011, c010,
                    item.block.sideColor.darken(0.28f + (1f - shadeFactor) * 0.4f),
                    isTarget
                )
            } else if (camX > x1 && c100 != null && c101 != null && c111 != null && c110 != null) {
                drawQuad(
                    c100, c101, c111, c110,
                    item.block.sideColor.darken(0.24f + (1f - shadeFactor) * 0.4f),
                    isTarget
                )
            }
        }

        // 4. Draw 3D Mobs
        state.mobs
            .sortedByDescending {
                val dx = it.x - camX
                val dz = it.z - camZ
                dx * dx + dz * dz
            }
            .forEach { mob ->
                drawMob3D(mob, graphics.entityShadows, ::project)
            }

        // 5. First-person held item / voxel hand in bottom-right
        drawHeldItemOverlay(heldItem, state.swingProgress, w, h)
    }
}

private fun DrawScope.drawQuad(
    p0: Offset,
    p1: Offset,
    p2: Offset,
    p3: Offset,
    fillColor: Color,
    highlighted: Boolean
) {
    // Skip absurdly stretched vertices near camera clipping plane
    val maxSpan = size.maxDimension * 2.4f
    if (abs(p0.x - p2.x) > maxSpan || abs(p0.y - p2.y) > maxSpan) return

    val path = Path().apply {
        moveTo(p0.x, p0.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        lineTo(p3.x, p3.y)
        close()
    }
    drawPath(path, color = fillColor)
    drawPath(
        path = path,
        color = if (highlighted) DiamondCyan else Color.Black.copy(alpha = 0.22f),
        style = Stroke(width = if (highlighted) 4.5f else 1.4f)
    )
}

private fun DrawScope.drawTorch3D(
    cx: Float,
    y0: Float,
    cz: Float,
    project: (Float, Float, Float) -> Pair<Offset, Float>?
) {
    val base = project(cx, y0, cz)?.first ?: return
    val top = project(cx, y0 + 0.65f, cz)?.first ?: return
    drawLine(
        color = Color(0xFF7D532B),
        start = base,
        end = top,
        strokeWidth = 10f
    )
    drawCircle(
        color = Color(0xFFFFD147),
        radius = 12f,
        center = top
    )
}

private fun DrawScope.drawMob3D(
    mob: MobEntity,
    showShadow: Boolean,
    project: (Float, Float, Float) -> Pair<Offset, Float>?
) {
    val centerProj = project(mob.x, mob.y + 0.55f, mob.z) ?: return
    val (pos, depth) = centerProj
    if (depth > 14f) return

    val scale = (280f / depth).coerceIn(18f, 110f)
    if (showShadow) {
        drawOval(
            color = Color.Black.copy(alpha = 0.30f),
            topLeft = Offset(pos.x - scale * 0.45f, pos.y + scale * 0.42f),
            size = Size(scale * 0.9f, scale * 0.26f)
        )
    }

    // Body cube
    drawRect(
        color = mob.color,
        topLeft = Offset(pos.x - scale * 0.42f, pos.y - scale * 0.25f),
        size = Size(scale * 0.84f, scale * 0.68f)
    )
    drawRect(
        color = Color.Black.copy(alpha = 0.35f),
        topLeft = Offset(pos.x - scale * 0.42f, pos.y - scale * 0.25f),
        size = Size(scale * 0.84f, scale * 0.68f),
        style = Stroke(width = 2f)
    )
    // Head / face
    drawRect(
        color = mob.accentColor,
        topLeft = Offset(pos.x - scale * 0.24f, pos.y - scale * 0.52f),
        size = Size(scale * 0.48f, scale * 0.38f)
    )
    // Eyes
    drawRect(
        color = Color(0xFF12161A),
        topLeft = Offset(pos.x - scale * 0.14f, pos.y - scale * 0.38f),
        size = Size(scale * 0.09f, scale * 0.09f)
    )
    drawRect(
        color = Color(0xFF12161A),
        topLeft = Offset(pos.x + scale * 0.06f, pos.y - scale * 0.38f),
        size = Size(scale * 0.09f, scale * 0.09f)
    )

    // Health bar when damaged
    if (mob.health < mob.maxHealth) {
        val ratio = (mob.health.toFloat() / mob.maxHealth).coerceIn(0f, 1f)
        drawRect(
            color = Color.Black.copy(alpha = 0.65f),
            topLeft = Offset(pos.x - scale * 0.4f, pos.y - scale * 0.72f),
            size = Size(scale * 0.8f, 8f)
        )
        drawRect(
            color = Color(0xFFFF4D5A),
            topLeft = Offset(pos.x - scale * 0.4f, pos.y - scale * 0.72f),
            size = Size(scale * 0.8f * ratio, 8f)
        )
    }
}

private fun DrawScope.drawHeldItemOverlay(
    heldItem: BlockType?,
    swingProgress: Float,
    w: Float,
    h: Float
) {
    val swingOffsetX = -sin(swingProgress * 3.14f) * 65f
    val swingOffsetY = -sin(swingProgress * 3.14f) * 55f
    val baseX = w * 0.77f + swingOffsetX
    val baseY = h * 0.63f + swingOffsetY

    val blockColor = heldItem?.topColor ?: Color(0xFFE3B48F)
    val sideColor = heldItem?.sideColor ?: Color(0xFFC7946D)

    val path = Path().apply {
        moveTo(baseX, baseY)
        lineTo(baseX + 74f, baseY - 22f)
        lineTo(baseX + 92f, baseY + 62f)
        lineTo(baseX + 18f, baseY + 86f)
        close()
    }
    drawPath(path, color = blockColor)
    drawPath(path, color = Color.Black.copy(alpha = 0.35f), style = Stroke(width = 2.5f))

    val sidePath = Path().apply {
        moveTo(baseX, baseY)
        lineTo(baseX - 24f, baseY + 26f)
        lineTo(baseX - 6f, baseY + 102f)
        lineTo(baseX + 18f, baseY + 86f)
        close()
    }
    drawPath(sidePath, color = sideColor)
    drawPath(sidePath, color = Color.Black.copy(alpha = 0.35f), style = Stroke(width = 2.5f))
}

private fun Color.darken(amount: Float): Color {
    val factor = (1f - amount).coerceIn(0.25f, 1f)
    return Color(
        red = red * factor,
        green = green * factor,
        blue = blue * factor,
        alpha = alpha
    )
}
