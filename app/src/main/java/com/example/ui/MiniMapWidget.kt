package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.game.GameEngine
import com.example.game.TileType
import com.example.ui.theme.CeruleanGem
import com.example.ui.theme.CrimsonHeart
import com.example.ui.theme.EmeraldCrest
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.MossBorder
import com.example.ui.theme.SoftCream

@Composable
fun MiniMapWidget(
    engine: GameEngine,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val widthDp = if (expanded) 136.dp else 96.dp
    val heightDp = if (expanded) 108.dp else 76.dp

    Box(
        modifier = modifier
            .size(width = widthDp, height = heightDp)
            .ornateWoodFrame(
                cornerRadius = 8.dp,
                borderColor = HarvestGold,
                innerWell = Color(0xDD0D1812),
                showRivets = true
            )
            .clickable { expanded = !expanded }
            .padding(7.dp)
            .semantics { contentDescription = "Zone minimap, tap to resize" }
            .testTag("minimap_widget")
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val map = engine.currentZone
            val cw = size.width / map.width
            val ch = size.height / map.height

            for (y in 0 until map.height) {
                for (x in 0 until map.width) {
                    val col = when (map.getTile(x, y)) {
                        TileType.GRASS, TileType.GRASS_ALT, TileType.GRASS_FLOWERS -> Color(0xFF2D6A3B)
                        TileType.DIRT, TileType.COBBLE, TileType.BRIDGE -> Color(0xFF9F8760)
                        TileType.WATER -> Color(0xFF2A85A8)
                        TileType.TREE, TileType.BUSH -> Color(0xFF173D22)
                        TileType.DUNGEON_FLOOR, TileType.DUNGEON_MOSS -> Color(0xFF424F48)
                        TileType.DUNGEON_WALL -> Color(0xFF1C211E)
                        TileType.CRYSTAL_FLOOR -> Color(0xFF394269)
                        TileType.CRYSTAL_WALL -> Color(0xFF1A1F38)
                        TileType.ROOF, TileType.COTTAGE_WALL, TileType.COTTAGE_DOOR -> Color(0xFF8C3E35)
                        TileType.DUNGEON_ARCH, TileType.CAVE_ARCH -> EmeraldCrest
                    }
                    drawRect(
                        color = col,
                        topLeft = Offset(x * cw, y * ch),
                        size = Size(cw + 0.5f, ch + 0.5f)
                    )
                }
            }

            // Portals in glowing emerald
            map.portals.forEach { p ->
                drawRect(
                    color = EmeraldCrest,
                    topLeft = Offset(p.x * cw, p.y * ch),
                    size = Size(cw + 1f, ch + 1f)
                )
            }

            // Locked gates in cerulean
            map.gates.forEach { g ->
                if (!engine.unlockedGates.contains(g.id)) {
                    drawRect(
                        color = CeruleanGem,
                        topLeft = Offset(g.x * cw, g.y * ch),
                        size = Size(cw, ch)
                    )
                }
            }

            // Unopened chests in gold
            map.chests.forEach { chDef ->
                if (!engine.openedChests.contains(chDef.id)) {
                    drawCircle(
                        color = HarvestGold,
                        radius = maxOf(2.5f, cw * 0.45f),
                        center = Offset((chDef.x + 0.5f) * cw, (chDef.y + 0.5f) * ch)
                    )
                }
            }

            // NPCs in soft cyan
            map.npcs.forEach { npc ->
                drawCircle(
                    color = Color(0xFFA7F3D0),
                    radius = maxOf(2.2f, cw * 0.42f),
                    center = Offset(npc.x * cw, npc.y * ch)
                )
            }

            // Enemies / Bosses in crimson
            engine.enemies.forEach { e ->
                drawCircle(
                    color = if (e.kind.isBoss) Color(0xFFFF4D6D) else CrimsonHeart.copy(alpha = 0.85f),
                    radius = if (e.kind.isBoss) maxOf(3.8f, cw * 0.7f) else maxOf(2f, cw * 0.35f),
                    center = Offset(e.x * cw, e.y * ch)
                )
            }

            // Player marker
            drawCircle(
                color = SoftCream,
                radius = maxOf(3.2f, cw * 0.58f),
                center = Offset(engine.playerX * cw, engine.playerY * ch)
            )
            drawCircle(
                color = EmeraldCrest,
                radius = maxOf(1.8f, cw * 0.32f),
                center = Offset(engine.playerX * cw, engine.playerY * ch)
            )
        }
    }
}
