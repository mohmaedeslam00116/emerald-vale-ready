package com.example.ui

import android.graphics.Paint
import android.graphics.Rect
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.data.Facing
import com.example.data.ZoneId
import com.example.game.CharacterPoseAtlas
import com.example.game.EmoteKind
import com.example.game.EnemyKind
import com.example.game.GameEngine
import com.example.game.HeroPose
import com.example.game.HighResEntityAtlas
import com.example.game.HighResTileAtlas
import com.example.game.HudSnapshot
import com.example.game.LivingWorldAtlas
import com.example.game.NpcKind
import com.example.game.PickupKind
import com.example.game.PixelBuffer
import com.example.game.PropKind
import com.example.game.SlashArc
import com.example.game.TileType
import com.example.game.TimePhase
import com.example.game.WeaponStyle
import com.example.game.WeatherKind
import com.example.game.ZoneMap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

private const val VIRTUAL_HEIGHT = 240
private const val TILE = HighResTileAtlas.TILE_SIZE

@Composable
fun GameWorldCanvas(
    engine: GameEngine,
    isCrtEnabled: Boolean = false,
    onHudUpdate: (HudSnapshot) -> Unit,
    modifier: Modifier = Modifier
) {
    var frameTick by remember { mutableLongStateOf(0L) }
    val buffer = remember { PixelBuffer(426, VIRTUAL_HEIGHT) }
    val blitPaint = remember {
        Paint().apply {
            isFilterBitmap = false
            isAntiAlias = false
            isDither = false
        }
    }
    val srcRect = remember { Rect() }
    val dstRect = remember { Rect() }

    LaunchedEffect(engine) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = now
            engine.update(dt, onHudUpdate)
            frameTick = now
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        // Read frameTick so Canvas updates at 60fps
        val _tick = frameTick
        val viewW = size.width
        val viewH = size.height
        if (viewW <= 1f || viewH <= 1f) return@Canvas

        // Aspect-matched 240p virtual pixel framebuffer (crisp chunky 16-bit SNES/GBA grid)
        val virtualW = ((VIRTUAL_HEIGHT * viewW) / viewH).roundToInt().coerceIn(320, 640)
        buffer.ensureSize(virtualW, VIRTUAL_HEIGHT)

        val map = engine.currentZone
        val mapPxW = map.width * TILE
        val mapPxH = map.height * TILE

        val rawCamX = engine.playerX * TILE - virtualW / 2f
        val rawCamY = engine.playerY * TILE - VIRTUAL_HEIGHT / 2f

        // Integer-locked camera scroll + pixel-snapped screen shake
        val camX = (if (mapPxW <= virtualW) (mapPxW - virtualW) / 2f else rawCamX.coerceIn(0f, (mapPxW - virtualW).toFloat())).roundToInt() +
            (engine.shakeX * TILE).roundToInt()
        val camY = (if (mapPxH <= VIRTUAL_HEIGHT) (mapPxH - VIRTUAL_HEIGHT) / 2f else rawCamY.coerceIn(0f, (mapPxH - VIRTUAL_HEIGHT).toFloat())).roundToInt() +
            (engine.shakeY * TILE).roundToInt()

        val backdrop = if (map.isIndoor) 0xFF0B0E14.toInt() else 0xFF0E1A14.toInt()
        buffer.clear(backdrop)

        val minTx = floor(camX / TILE.toFloat()).toInt().coerceAtLeast(0)
        val maxTx = ((camX + virtualW) / TILE + 1).coerceAtMost(map.width - 1)
        val minTy = floor(camY / TILE.toFloat()).toInt().coerceAtLeast(0)
        val maxTy = ((camY + VIRTUAL_HEIGHT) / TILE + 1).coerceAtMost(map.height - 1)
        val waterAlt = ((engine.worldTime * 2.4f).toInt() % 2 == 1)
        val flowerAlt = ((engine.worldTime * 1.4f).toInt() % 2 == 1)
        val torchAlt = ((engine.worldTime * 6.0f).toInt() % 2 == 1)
        val foamShift = ((engine.worldTime * 3.0f).toInt() % 2 == 1)

        // 1. Auto-Tiled 24x24 Terrain + 3D South-Facing Wall Facades & Ground Shadows
        for (ty in minTy..maxTy) {
            for (tx in minTx..maxTx) {
                val sx = tx * TILE - camX
                val sy = ty * TILE - camY
                val tile = map.getTile(tx, ty)

                // Underlying grass behind transparent props
                when (tile) {
                    TileType.TREE, TileType.BUSH,
                    TileType.ROOF, TileType.COTTAGE_WALL, TileType.COTTAGE_DOOR -> {
                        buffer.blit(HighResTileAtlas.grass1, sx, sy)
                    }
                    else -> {}
                }

                when (tile) {
                    TileType.GRASS -> buffer.blit(HighResTileAtlas.grass1, sx, sy)
                    TileType.GRASS_ALT -> buffer.blit(HighResTileAtlas.grass2, sx, sy)
                    TileType.GRASS_FLOWERS -> buffer.blit(
                        if (flowerAlt) HighResTileAtlas.grassFlowers2 else HighResTileAtlas.grassFlowers1,
                        sx,
                        sy
                    )
                    TileType.DIRT -> {
                        buffer.blit(HighResTileAtlas.dirtPath, sx, sy)
                        drawPathAutoBorders(buffer, map, tx, ty, sx, sy)
                    }
                    TileType.COBBLE -> {
                        buffer.blit(HighResTileAtlas.cobble, sx, sy)
                        drawPathAutoBorders(buffer, map, tx, ty, sx, sy)
                    }
                    TileType.WATER -> {
                        buffer.blit(if (waterAlt) HighResTileAtlas.water2 else HighResTileAtlas.water1, sx, sy)
                        drawWaterShoreAutoEdges(buffer, map, tx, ty, sx, sy, foamShift)
                    }
                    TileType.BRIDGE -> buffer.blit(HighResTileAtlas.bridge, sx, sy)
                    TileType.TREE -> {
                        buffer.fillOval(sx + 12, sy + 20, 9, 4, 0xFF102617.toInt(), ditherAlpha = 0.55f)
                        buffer.blit(HighResTileAtlas.tree, sx, sy)
                    }
                    TileType.BUSH -> {
                        if (!engine.brokenBushes.contains(tx to ty)) {
                            buffer.fillOval(sx + 12, sy + 19, 8, 3, 0xFF102617.toInt(), ditherAlpha = 0.5f)
                            buffer.blit(HighResTileAtlas.bush, sx, sy)
                        }
                    }
                    TileType.DUNGEON_FLOOR -> {
                        buffer.blit(HighResTileAtlas.dungeonFloor, sx, sy)
                        drawWallDropShadow(buffer, map, tx, ty, sx, sy)
                    }
                    TileType.DUNGEON_MOSS -> {
                        buffer.blit(HighResTileAtlas.dungeonFloorMoss, sx, sy)
                        drawWallDropShadow(buffer, map, tx, ty, sx, sy)
                    }
                    TileType.DUNGEON_WALL -> {
                        val southIsWall = map.getTile(tx, ty + 1) == TileType.DUNGEON_WALL
                        buffer.blit(
                            if (southIsWall) HighResTileAtlas.dungeonWallTop else HighResTileAtlas.dungeonWallFront,
                            sx,
                            sy
                        )
                    }
                    TileType.CRYSTAL_FLOOR -> {
                        buffer.blit(HighResTileAtlas.crystalFloor, sx, sy)
                        drawWallDropShadow(buffer, map, tx, ty, sx, sy)
                    }
                    TileType.CRYSTAL_WALL -> {
                        val southIsWall = map.getTile(tx, ty + 1) == TileType.CRYSTAL_WALL
                        buffer.blit(
                            if (southIsWall) HighResTileAtlas.crystalWallTop else HighResTileAtlas.crystalWallFront,
                            sx,
                            sy
                        )
                    }
                    TileType.ROOF -> buffer.blit(HighResTileAtlas.roofRed, sx, sy)
                    TileType.COTTAGE_WALL -> buffer.blit(HighResTileAtlas.cottageWall, sx, sy)
                    TileType.COTTAGE_DOOR -> buffer.blit(HighResTileAtlas.cottageDoor, sx, sy)
                    TileType.DUNGEON_ARCH -> buffer.blit(HighResTileAtlas.dungeonArch, sx, sy)
                    TileType.CAVE_ARCH -> buffer.blit(HighResTileAtlas.caveArch, sx, sy)
                }

                // Soft contact shadow directly below cottages
                if (tile != TileType.COTTAGE_WALL && tile != TileType.COTTAGE_DOOR) {
                    val north = map.getTile(tx, ty - 1)
                    if (north == TileType.COTTAGE_WALL || north == TileType.COTTAGE_DOOR) {
                        buffer.fillRectDithered(sx, sy, TILE, 4, 0xFF17261C.toInt(), 0.45f)
                    }
                }
            }
        }

        // 2. Locked Gates
        map.gates.forEach { g ->
            if (!engine.unlockedGates.contains(g.id)) {
                buffer.blit(HighResTileAtlas.lockedGate, g.x * TILE - camX, g.y * TILE - camY)
            }
        }

        // 3. Healing Well
        map.well?.let { w ->
            val sx = w.x * TILE - camX
            val sy = w.y * TILE - camY
            buffer.fillOval(sx + 12, sy + 20, 10, 4, 0xFF142419.toInt(), ditherAlpha = 0.55f)
            buffer.blit(HighResTileAtlas.healingWell, sx, sy)
        }

        // 4. Signposts
        map.signs.forEach { s ->
            val sx = s.x * TILE - camX
            val sy = s.y * TILE - camY
            buffer.fillOval(sx + 12, sy + 21, 6, 2, 0xFF142419.toInt(), ditherAlpha = 0.5f)
            buffer.blit(HighResTileAtlas.signPost, sx, sy)
        }

        // 5. Chests
        map.chests.forEach { ch ->
            val sx = ch.x * TILE - camX
            val sy = ch.y * TILE - camY
            buffer.fillOval(sx + 12, sy + 20, 9, 3, 0xFF142419.toInt(), ditherAlpha = 0.55f)
            buffer.blit(
                if (engine.openedChests.contains(ch.id)) HighResTileAtlas.chestOpen else HighResTileAtlas.chestClosed,
                sx,
                sy
            )
        }

        // 5b. Stream Fish gliding beneath river tiles
        engine.streamFish.forEach { f ->
            val fx = (f.x * TILE - camX).roundToInt()
            val fy = (f.y * TILE - camY + sin(f.phase) * 2f).roundToInt()
            buffer.blit(LivingWorldAtlas.streamFish, fx - 5, fy - 3, flipX = f.dir < 0f, alpha = 0.72f)
        }

        // 5c. Interactive Props: Breakable Pots, Crates, Street Lanterns, Floor Candles
        val isDuskOrNight = engine.currentTimePhase() == TimePhase.SUNSET || engine.currentTimePhase() == TimePhase.NIGHT
        engine.props.forEach { prop ->
            if (prop.broken) return@forEach
            val sx = prop.x * TILE - camX
            val sy = prop.y * TILE - camY
            when (prop.kind) {
                PropKind.POT -> {
                    buffer.fillOval(sx + 12, sy + 20, 7, 3, 0xFF142419.toInt(), ditherAlpha = 0.5f)
                    buffer.blit(LivingWorldAtlas.ceramicPot, sx, sy)
                }
                PropKind.CRATE -> {
                    buffer.fillOval(sx + 12, sy + 20, 8, 3, 0xFF142419.toInt(), ditherAlpha = 0.55f)
                    buffer.blit(LivingWorldAtlas.woodenCrate, sx, sy)
                }
                PropKind.LANTERN -> {
                    if (isDuskOrNight || map.isIndoor) {
                        buffer.fillDitheredGlow(sx + 16, sy + 12, 34, 0xFFFFC95C.toInt(), maxOpacity = 0.34f)
                    }
                    buffer.fillOval(sx + 12, sy + 21, 5, 2, 0xFF142419.toInt(), ditherAlpha = 0.5f)
                    buffer.blit(if (torchAlt) LivingWorldAtlas.lantern2 else LivingWorldAtlas.lantern1, sx, sy)
                }
                PropKind.CANDLE -> {
                    buffer.fillDitheredGlow(sx + 12, sy + 14, 24, 0xFFFFB74D.toInt(), maxOpacity = 0.28f)
                    buffer.blit(if (torchAlt) LivingWorldAtlas.candle2 else LivingWorldAtlas.candle1, sx, sy)
                }
            }
        }

        // 5d. Rain Splash Ripples
        engine.waterRipples.forEach { r ->
            val p = (1f - r.life / r.maxLife).coerceIn(0f, 1f)
            val rx = (r.x * TILE - camX).roundToInt()
            val ry = (r.y * TILE - camY).roundToInt()
            val rad = (1 + p * 5f).roundToInt()
            buffer.drawCircleStepped(rx, ry, rad, 1, 0xFFBCEFFF.toInt(), ditherStrength = 1f - p)
        }

        // 6. Torches with Bayer-Dithered Warm Halos
        val torchGlowColor = if (engine.zoneId == ZoneId.CAVERN) 0xFF66C8FF.toInt() else 0xFFFFAE33.toInt()
        map.torches.forEach { t ->
            val sx = t.x * TILE - camX
            val sy = t.y * TILE - camY
            val flicker = 0.9f + 0.1f * sin(engine.worldTime * 11f + t.x * 2f)
            buffer.fillDitheredGlow(sx + 12, sy + 8, (42 * flicker).roundToInt(), torchGlowColor, maxOpacity = 0.28f)
            buffer.blit(if (torchAlt) HighResTileAtlas.torch2 else HighResTileAtlas.torch1, sx, sy)
        }

        // 6b. Pixel-Stepped Ground Shockwave Rings
        engine.shockwaves.forEach { sw ->
            val p = (1f - sw.life / sw.maxLife).coerceIn(0f, 1f)
            val easeOut = 1f - (1f - p) * (1f - p) * (1f - p)
            val rx = (sw.x * TILE - camX).roundToInt()
            val ry = (sw.y * TILE - camY).roundToInt()
            val radius = (TILE * (sw.startRadius + (sw.endRadius - sw.startRadius) * easeOut)).roundToInt()
            val thickness = ((sw.maxStroke / 3f) * (1f - p * 0.65f)).roundToInt().coerceAtLeast(1)
            buffer.drawCircleStepped(rx, ry, radius, thickness, sw.color.toArgb(), ditherStrength = (1f - p).coerceIn(0.2f, 1f))
        }

        // 7. Crisp Pickups (Coins, Hearts & Mana Motes)
        engine.pickups.forEach { p ->
            val bob = (sin(p.bobPhase) * 2.2f).roundToInt()
            val px = (p.x * TILE - camX).roundToInt()
            val py = (p.y * TILE - camY).roundToInt()
            buffer.fillOval(px, py + 4, 4, 2, 0xFF101614.toInt(), ditherAlpha = 0.5f)
            val spr = when (p.kind) {
                PickupKind.COIN -> HighResEntityAtlas.pickupCoin
                PickupKind.HEART -> HighResEntityAtlas.pickupHeart
                PickupKind.MANA -> LivingWorldAtlas.pickupMana
            }
            buffer.blit(spr, px - spr.width / 2, py - spr.height / 2 + bob)
        }

        // 8. Wandering & Stationary NPCs (24x24)
        engine.npcEntities.forEach { npc ->
            val nx = (npc.x * TILE - camX).roundToInt()
            val ny = (npc.y * TILE - camY).roundToInt()
            val walkStep = npc.isMoving && ((npc.animTime * 6f).toInt() % 2 == 1)
            val bob = if (npc.isMoving) (if (walkStep) -1 else 0) else (if (sin(engine.worldTime * 3.0f + npc.x) > 0.3f) -1 else 0)
            buffer.fillOval(nx, ny + 8, 7, 3, 0xFF101614.toInt(), ditherAlpha = 0.55f)
            val spr = when (npc.def.kind) {
                NpcKind.ELDER -> HighResEntityAtlas.elderNpc
                NpcKind.BLACKSMITH -> HighResEntityAtlas.smithNpc
                NpcKind.HERBALIST -> if (walkStep) LivingWorldAtlas.herbalist2 else LivingWorldAtlas.herbalist1
                NpcKind.GUARD -> if (walkStep) LivingWorldAtlas.guard2 else LivingWorldAtlas.guard1
                NpcKind.CHILD -> if (walkStep) LivingWorldAtlas.child2 else LivingWorldAtlas.child1
            }
            buffer.blit(spr, nx - 12, ny - 13 + bob, flipX = npc.facing == Facing.LEFT)
            val badgeCol = when (npc.def.kind) {
                NpcKind.BLACKSMITH -> 0xFFF4B942.toInt()
                NpcKind.GUARD -> 0xFF60A5FA.toInt()
                NpcKind.CHILD -> 0xFFFFB56B.toInt()
                else -> 0xFF34D399.toInt()
            }
            val badgeBob = if (sin(engine.worldTime * 4.2f + npc.x) > 0f) -1 else 0
            buffer.drawDiamond(nx, ny - 17 + badgeBob, 2, badgeCol, fill = true)
            buffer.drawDiamond(nx, ny - 17 + badgeBob, 3, 0xFF171219.toInt(), fill = false)

            npc.emote?.let { em ->
                val eSpr = CharacterPoseAtlas.getEmote(em)
                val eBob = (sin(engine.worldTime * 9f) * 1.5f).roundToInt()
                buffer.blit(eSpr, nx - 7, ny - 29 + eBob)
            }
        }

        // 8b. Dash Afterimage Ghosts (live armor-layered 24x24 silhouettes)
        engine.afterimages.forEach { a ->
            val alpha = (a.life / a.maxLife).coerceIn(0f, 1f) * 0.72f
            val ax = (a.x * TILE - camX).roundToInt()
            val ay = (a.y * TILE - camY).roundToInt()
            val ghost = CharacterPoseAtlas.getHeroSprite(engine.equippedArmorId, a.facing, HeroPose.DASH, 0)
            buffer.blit(ghost, ax - 12, ay - 13, alpha = alpha, tintColor = a.tint.toArgb(), tintMode = PixelBuffer.TINT_SRC_IN)
        }

        val hx = (engine.playerX * TILE - camX).roundToInt()
        val hy = (engine.playerY * TILE - camY).roundToInt()

        // 8c. Hero Casting Sigil (pixel stepped ring + rotating diamond)
        if (engine.castAnimTimer > 0f) {
            val p = (1f - engine.castAnimTimer / 0.28f).coerceIn(0f, 1f)
            val isSunfire = engine.equippedWeaponId == "sunfire_blade"
            val sigilCol = if (isSunfire) 0xFFFFD166.toInt() else 0xFFC084FC.toInt()
            val r = (10 + p * 12).roundToInt()
            buffer.drawCircleStepped(hx, hy + 4, r, 1, sigilCol, ditherStrength = 1f - p * 0.6f)
            buffer.drawDiamond(hx, hy + 4, (r * 0.68f).roundToInt(), sigilCol, fill = false)
        }

        // 9. Enemies (24x24 regular with attack poses, 48x48 bosses with Phase 2 enrage aura)
        engine.enemies.forEach { e ->
            var ex = (e.x * TILE - camX).roundToInt()
            val ey = (e.y * TILE - camY).roundToInt()
            val isBoss = e.kind.isBoss

            // Boss enraged aura below 50% HP
            if (isBoss && e.isEnraged) {
                val auraCol = if (e.kind.isMiniBoss) 0xFFFF4D8D.toInt() else 0xFFFF7A30.toInt()
                val pulse = 0.22f + 0.14f * sin(engine.worldTime * 11f)
                buffer.fillDitheredGlow(ex, ey, 30, auraCol, maxOpacity = pulse)
            }

            // Wind-up tremble & stepped charge ring
            if (e.telegraphTimer > 0f) {
                val p = (e.telegraphTimer / 0.55f).coerceIn(0f, 1f)
                val tremble = if (sin(engine.worldTime * 58f) > 0f) 1 else -1
                ex += if (p > 0.3f) tremble * 2 else tremble
                val ringCol = if (e.isEnraged) 0xFFFF4D8D.toInt() else if (e.kind.isMiniBoss) 0xFFC084FC.toInt() else 0xFF38BDF8.toInt()
                val ringR = (TILE * (2.25f - p * 0.9f)).roundToInt()
                buffer.drawCircleStepped(ex, ey + 6, ringR, 2, ringCol, ditherStrength = 0.55f + p * 0.45f)
            }

            // Ground shadow
            val shadowRx = if (isBoss) 16 else 7
            val shadowRy = if (isBoss) 6 else 3
            buffer.fillOval(ex, ey + if (isBoss) 18 else 8, shadowRx, shadowRy, 0xFF0E1412.toInt(), ditherAlpha = 0.58f)

            val animAlt = ((e.animTime * 4f).toInt() % 2 == 1)
            val isAtkPose = e.attackPoseTimer > 0f
            val sprite = if (e.flashTimer > 0f) {
                when (e.kind) {
                    EnemyKind.SLIME -> HighResEntityAtlas.slimeFlash
                    EnemyKind.GOBLIN -> HighResEntityAtlas.goblinFlash
                    EnemyKind.BAT -> HighResEntityAtlas.batFlash
                    EnemyKind.WISP -> HighResEntityAtlas.wispFlash
                    EnemyKind.SKELETON -> HighResEntityAtlas.skeletonFlash
                    EnemyKind.WARDEN -> HighResEntityAtlas.wardenFlash
                    EnemyKind.GOLEM -> HighResEntityAtlas.golemFlash
                }
            } else {
                when (e.kind) {
                    EnemyKind.SLIME -> if (isAtkPose) CharacterPoseAtlas.slimeJump else if (animAlt) HighResEntityAtlas.slime2 else HighResEntityAtlas.slime1
                    EnemyKind.GOBLIN -> if (isAtkPose) CharacterPoseAtlas.goblinAttack else if (animAlt) HighResEntityAtlas.goblin2 else HighResEntityAtlas.goblin1
                    EnemyKind.BAT -> if (animAlt) HighResEntityAtlas.bat2 else HighResEntityAtlas.bat1
                    EnemyKind.WISP -> if (animAlt) HighResEntityAtlas.wisp2 else HighResEntityAtlas.wisp1
                    EnemyKind.SKELETON -> if (isAtkPose) CharacterPoseAtlas.skeletonAttack else if (animAlt) HighResEntityAtlas.skeleton2 else HighResEntityAtlas.skeleton1
                    EnemyKind.WARDEN -> if (e.isEnraged) CharacterPoseAtlas.wardenEnraged else HighResEntityAtlas.warden1
                    EnemyKind.GOLEM -> if (e.isEnraged) CharacterPoseAtlas.golemEnraged else HighResEntityAtlas.golem1
                }
            }

            val hover = if (e.kind == EnemyKind.BAT || e.kind == EnemyKind.WISP) {
                (sin(e.animTime * 7f) * 2.2f).roundToInt()
            } else 0
            val bottomY = ey + (if (isBoss) 20 else 10) + hover

            val sqT = (e.squashTimer / 0.18f).coerceIn(0f, 1f)
            if (sqT > 0.02f) {
                val wave = sin(sqT * PI).toFloat()
                buffer.blitScaledNearest(sprite, ex, bottomY, 1f + wave * 0.24f, 1f - wave * 0.20f)
            } else {
                buffer.blit(sprite, ex - sprite.width / 2, bottomY - sprite.height)
            }

            // Crisp pixel HP bar above damaged regular enemies
            if (!isBoss && e.hp < e.maxHp) {
                val barW = 18
                val fillW = ((e.hp.toFloat() / e.maxHp) * barW).roundToInt().coerceIn(0, barW)
                val bx = ex - barW / 2
                val by = ey - 16
                buffer.fillRect(bx - 1, by - 1, barW + 2, 4, 0xFF171219.toInt())
                buffer.fillRect(bx, by, fillW, 2, 0xFFE84855.toInt())
                buffer.fillRect(bx, by, fillW, 1, 0xFFFF8C96.toInt())
            }

            // Crisp 14x14 pixel alert / confused / stunned / enraged emote bubbles
            e.emote?.let { em ->
                val eSpr = CharacterPoseAtlas.getEmote(em)
                val popY = if (em == EmoteKind.STUNNED) (sin(engine.worldTime * 14f) * 2f).roundToInt() else -((sin((1f - e.emoteTimer.coerceIn(0f, 1f)) * PI) * 3f).roundToInt())
                val eyOff = if (isBoss) 38 else 29
                buffer.blit(eSpr, ex - 7, ey - eyOff + popY)
            }
        }

        // 10. Hero (24x24 live gear-layered sprite with 8 distinct poses & 3-frame walk cycle)
        val isMoving = abs(engine.moveInputX) > 0.1f || abs(engine.moveInputY) > 0.1f
        val heroPose = engine.currentHeroPose(isMoving)
        val heroFrame = when (heroPose) {
            HeroPose.WALK -> (engine.walkAnimTime * 1.15f).toInt() % 3
            HeroPose.IDLE -> if (sin(engine.worldTime * 3.1f) > 0.45f) 1 else 0
            else -> 0
        }
        val strideBob = if (heroPose == HeroPose.WALK) {
            if (abs(sin(engine.walkAnimTime * PI.toFloat())) > 0.55f) -1 else 0
        } else 0
        buffer.fillOval(hx, hy + 8, 7, 3, if (engine.isPlayerDashing()) 0xFF34D399.toInt() else 0xFF0E1412.toInt(), ditherAlpha = 0.6f)
        val heroSpr = if (engine.isPlayerFlashing()) {
            HighResEntityAtlas.heroFlash
        } else {
            CharacterPoseAtlas.getHeroSprite(engine.equippedArmorId, engine.facing, heroPose, heroFrame)
        }
        val heroSqP = (engine.heroSquashTimer / 0.2f).coerceIn(0f, 1f)
        val heroWave = sin(heroSqP * PI).toFloat()
        val (hsx, hsy) = when (engine.heroSquashMode) {
            1 -> (1f - heroWave * 0.10f) to (1f + heroWave * 0.14f)
            2 -> (1f + heroWave * 0.24f) to (1f - heroWave * 0.18f)
            3 -> (1f + heroWave * 0.26f) to (1f - heroWave * 0.22f)
            else -> 1f to 1f
        }
        if (heroSqP > 0.02f) {
            buffer.blitScaledNearest(heroSpr, hx, hy + 10 + strideBob, hsx, hsy)
        } else {
            buffer.blit(heroSpr, hx - 12, hy - 14 + strideBob)
        }

        // 10b. Hero Spin Attack Charge Ring & Sparkles
        val spinRatio = engine.getSpinChargeRatio()
        if (spinRatio > 0.08f) {
            val isReady = spinRatio >= 0.99f
            val ringCol = if (isReady && ((engine.worldTime * 18f).toInt() % 2 == 0)) {
                0xFFFFFFFF.toInt()
            } else if (isReady) {
                0xFFFFE585.toInt()
            } else {
                0xFF6EE7B7.toInt()
            }
            val r = (18f - spinRatio * 6f).roundToInt().coerceAtLeast(10)
            buffer.drawCircleStepped(hx, hy + 2, r, if (isReady) 2 else 1, ringCol, ditherStrength = 0.65f + spinRatio * 0.35f)
            if (isReady) {
                buffer.fillDitheredGlow(hx, hy, 18, 0xFFFFD166.toInt(), maxOpacity = 0.32f)
            }
        }

        // 10c. Hero Shield Guard Arc
        if (engine.isBlocking) {
            val guardDeg = when (engine.facing) {
                Facing.RIGHT -> -50f
                Facing.DOWN -> 40f
                Facing.LEFT -> 130f
                Facing.UP -> -140f
            }
            buffer.drawPixelSlashArc(
                cx = hx,
                cy = hy,
                innerR = 11f,
                outerR = 15f,
                startDeg = guardDeg,
                sweepDeg = 100f,
                glowArgb = 0xFF38BDF8.toInt(),
                midArgb = 0xFF9EE7FF.toInt(),
                coreArgb = 0xFFFFFFFF.toInt(),
                fade = 0.95f
            )
        }

        // 11. Pixel-Stepped Sword Slashes + Rotated Pixel Weapon Sprites
        engine.slashes.forEach { s ->
            drawPixelSwordSlash(buffer, s, camX, camY)
        }

        // 12. Arcane Spell Bolts (pixel ribbon trail + dithered glow + rotating diamond rune)
        engine.spells.forEach { s ->
            val sx = (s.x * TILE - camX).roundToInt()
            val sy = (s.y * TILE - camY).roundToInt()
            val outer = if (s.isSunfire) 0xFFFFB703.toInt() else 0xFFA855F7.toInt()
            val mid = if (s.isSunfire) 0xFFFFE066.toInt() else 0xFF5CC8FA.toInt()
            val core = if (s.isSunfire) 0xFFFFF9D6.toInt() else 0xFFFFFFFF.toInt()

            if (s.trail.size >= 2) {
                for (i in 1 until s.trail.size) {
                    val p0 = s.trail[i - 1]
                    val p1 = s.trail[i]
                    val thick = if (i > s.trail.size - 3) 3 else if (i > s.trail.size / 2) 2 else 1
                    buffer.drawLine(
                        (p0.first * TILE - camX).roundToInt(),
                        (p0.second * TILE - camY).roundToInt(),
                        (p1.first * TILE - camX).roundToInt(),
                        (p1.second * TILE - camY).roundToInt(),
                        if (i == s.trail.lastIndex) mid else outer,
                        thick
                    )
                }
            }
            buffer.fillDitheredGlow(sx, sy, 14, outer, maxOpacity = 0.42f)
            val pulse = if (sin(engine.worldTime * 24f + s.id) > 0f) 5 else 4
            buffer.drawDiamond(sx, sy, pulse, mid, fill = true)
            buffer.drawDiamond(sx, sy, 2, core, fill = true)
        }

        // 12b. Arcing Emerald Bombs (dithered shadow + rotated pixel bomb + stepped blast ring)
        engine.bombs.forEach { b ->
            val bx = (b.x * TILE - camX).roundToInt()
            val gy = (b.y * TILE - camY).roundToInt()
            val liftPx = (b.arcHeight * TILE * 0.72f).roundToInt()
            val by = gy - liftPx

            val lowFuse = b.fuse < 0.45f
            val flashOn = (b.fuse * (if (lowFuse) 22f else 9f)).toInt() % 2 == 0
            buffer.drawCircleStepped(
                bx,
                gy,
                (TILE * 2.2f).roundToInt(),
                1,
                if (lowFuse && flashOn) 0xFFFF6B7D.toInt() else 0xFF34D399.toInt(),
                ditherStrength = if (lowFuse) 0.75f else 0.35f
            )
            val shadowScale = (1f / (1f + b.arcHeight * 0.55f)).coerceIn(0.45f, 1f)
            buffer.fillOval(bx, gy + 3, (6 * shadowScale).roundToInt(), (2 * shadowScale).roundToInt(), 0xFF0E1412.toInt(), ditherAlpha = 0.6f)
            HighResEntityAtlas.getItemSprite("item_emerald_bomb")?.let { bombSpr ->
                buffer.blitRotatedNearest(
                    bombSpr,
                    bx,
                    by,
                    b.spinAngle,
                    scale = if (lowFuse && flashOn) 1.15f else 1.0f,
                    flashWhite = lowFuse && flashOn
                )
            }
        }

        // 13. Pixel Particles
        engine.particles.forEach { p ->
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            val ps = (p.size * TILE).roundToInt().coerceAtLeast(1)
            val px = (p.x * TILE - camX).roundToInt() - ps / 2
            val py = (p.y * TILE - camY).roundToInt() - ps / 2
            if (p.isAmbient) {
                buffer.fillRectDithered(px, py, ps, ps, p.color.toArgb(), alpha * 0.85f)
            } else {
                buffer.fillRect(px, py, ps, ps, p.color.toArgb())
            }
        }

        // 13b. Pixel Death / Smoke Puff Clouds
        engine.deathPuffs.forEach { dp ->
            val p = (1f - dp.life / dp.maxLife).coerceIn(0f, 1f)
            val ease = 1f - (1f - p) * (1f - p)
            val alpha = (1f - p).coerceIn(0f, 1f)
            val dx = (dp.x * TILE - camX).roundToInt()
            val dy = (dp.y * TILE - camY).roundToInt()
            val baseR = (dp.size * TILE * (0.28f + ease * 0.42f)).roundToInt().coerceAtLeast(2)
            for (i in 0 until 5) {
                val ang = i * (2f * PI.toFloat() / 5f) + ease * 0.4f
                val dist = dp.size * TILE * ease * 0.48f
                val cx = dx + (cos(ang) * dist).roundToInt()
                val cy = dy + (sin(ang) * dist - ease * 6f).roundToInt()
                buffer.fillOval(cx, cy, (baseR * 0.65f).roundToInt(), (baseR * 0.6f).roundToInt(), dp.color.toArgb(), ditherAlpha = alpha)
            }
        }

        // 13c. Directional Pixel Impact Flash Sparks (crisp X-star)
        engine.impactSparks.forEach { k ->
            val p = (1f - k.life / k.maxLife).coerceIn(0f, 1f)
            val kx = (k.x * TILE - camX).roundToInt()
            val ky = (k.y * TILE - camY).roundToInt()
            val len = (k.size * TILE * (0.55f + p * 0.65f)).roundToInt().coerceAtLeast(3)
            val col = k.color.toArgb()
            val white = 0xFFFFFFFF.toInt()
            val cosA = cos(k.angleRad)
            val sinA = sin(k.angleRad)
            val x1 = (cosA * len).roundToInt()
            val y1 = (sinA * len).roundToInt()
            val x2 = (-sinA * len * 0.72f).roundToInt()
            val y2 = (cosA * len * 0.72f).roundToInt()
            buffer.drawLine(kx - x1, ky - y1, kx + x1, ky + y1, col, if (p < 0.4f) 2 else 1)
            buffer.drawLine(kx - x2, ky - y2, kx + x2, ky + y2, col, 1)
            val diag = (len * 0.55f).roundToInt()
            buffer.drawLine(kx - diag, ky - diag, kx + diag, ky + diag, white, 1)
            buffer.drawLine(kx - diag, ky + diag, kx + diag, ky - diag, white, 1)
        }

        // 13d. Cottage Chimney Smoke Wisps
        engine.chimneySmoke.forEach { sm ->
            val p = (1f - sm.life / sm.maxLife).coerceIn(0f, 1f)
            val smx = (sm.x * TILE - camX).roundToInt()
            val smy = (sm.y * TILE - camY).roundToInt()
            val rad = (2 + p * 3.5f).roundToInt()
            buffer.fillOval(smx, smy, rad, (rad - 1).coerceAtLeast(1), 0xFFE8ECEF.toInt(), ditherAlpha = (1f - p) * 0.65f)
        }

        // 13e. Dynamic Pixel Weather (Rain, Leaves, Fireflies, Crystals, Embers)
        engine.weatherParticles.forEach { wp ->
            val wx = (wp.x * TILE - camX).roundToInt()
            val wy = (wp.y * TILE - camY).roundToInt()
            val alpha = (wp.life / wp.maxLife).coerceIn(0f, 1f)
            when (wp.kind) {
                WeatherKind.RAIN -> {
                    buffer.drawLine(wx, wy, wx - 2, wy + 7, 0xFFBCEFFF.toInt(), 1)
                }
                WeatherKind.LEAVES -> {
                    buffer.fillRect(wx, wy, 2, 2, wp.color.toArgb())
                    buffer.setPixel(wx + 2, wy + 1, wp.color.toArgb())
                }
                WeatherKind.FIREFLIES -> {
                    val pulse = 0.55f + 0.45f * sin(wp.phase * 1.4f)
                    buffer.fillDitheredGlow(wx, wy, 6, 0xFFD9FF4A.toInt(), maxOpacity = 0.35f * pulse)
                    buffer.setPixel(wx, wy, 0xFFFFFFCC.toInt())
                }
                WeatherKind.CRYSTALS -> {
                    buffer.setPixel(wx, wy, wp.color.toArgb())
                    if (sin(wp.phase) > 0.3f) buffer.setPixel(wx + 1, wy, 0xFFFFFFFF.toInt())
                }
                WeatherKind.EMBERS -> {
                    buffer.fillRectDithered(wx, wy, 2, 2, wp.color.toArgb(), alpha)
                }
                WeatherKind.CLEAR -> {}
            }
        }

        // 14. Atmospheric Day/Sunset/Night Lighting & Warm Cottage Windows
        if (map.isIndoor) {
            val dark = if (engine.zoneId == ZoneId.CAVERN) 0xFF0A0B1A.toInt() else 0xFF060C0A.toInt()
            buffer.applyDitheredVignette(
                focusX = hx,
                focusY = hy,
                innerR = VIRTUAL_HEIGHT * 0.36f,
                outerR = maxOf(virtualW, VIRTUAL_HEIGHT) * 0.68f,
                darkRgb = dark
            )
        } else {
            when (engine.currentTimePhase()) {
                TimePhase.DAWN -> {
                    buffer.applyDitheredTint(0xFFFFB28A.toInt(), 0.14f)
                }
                TimePhase.DAY -> {}
                TimePhase.SUNSET -> {
                    buffer.applyDitheredTint(0xFFE86F2D.toInt(), 0.22f)
                }
                TimePhase.NIGHT -> {
                    buffer.applyDitheredTint(0xFF141B42.toInt(), 0.42f)
                    buffer.fillDitheredGlow(hx, hy, 40, 0xFFFFD885.toInt(), maxOpacity = 0.24f)
                }
            }
            if (isDuskOrNight) {
                for (ty in minTy..maxTy) {
                    for (tx in minTx..maxTx) {
                        if (map.getTile(tx, ty) == TileType.COTTAGE_WALL) {
                            val sx = tx * TILE - camX + 12
                            val sy = ty * TILE - camY + 8
                            buffer.fillDitheredGlow(sx, sy, 22, 0xFFFFCC66.toInt(), maxOpacity = 0.36f)
                        }
                    }
                }
            }
        }

        // 15. Crisp 5x7 Pixel Bitmap Floating Combat Text
        engine.floatingTexts.forEach { ft ->
            val fx = (ft.x * TILE - camX).roundToInt()
            val fy = (ft.y * TILE - camY).roundToInt()
            val txtScale = if (ft.isCrit) 2 else 1
            buffer.drawBitmapText(ft.text, fx, fy, ft.color.toArgb(), scale = txtScale)
        }

        buffer.flushToBitmap()

        // Single crisp nearest-neighbor blit from 240p buffer to full screen
        drawIntoCanvas { canvas ->
            srcRect.set(0, 0, buffer.width, buffer.height)
            dstRect.set(0, 0, viewW.roundToInt(), viewH.roundToInt())
            canvas.nativeCanvas.drawBitmap(buffer.bitmap, srcRect, dstRect, blitPaint)
        }

        // Optional CRT Scanlines & Phosphor Tube Vignette
        if (isCrtEnabled) {
            val step = (viewH / VIRTUAL_HEIGHT).coerceAtLeast(3f)
            var y = 0f
            while (y < viewH) {
                drawRect(
                    color = Color(0x36000000),
                    topLeft = Offset(0f, y),
                    size = Size(viewW, step * 0.38f)
                )
                y += step
            }
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0x55000000)),
                    center = Offset(viewW * 0.5f, viewH * 0.5f),
                    radius = maxOf(viewW, viewH) * 0.66f
                ),
                size = size
            )
        }
    }
}

private fun drawPathAutoBorders(
    buffer: PixelBuffer,
    map: ZoneMap,
    tx: Int,
    ty: Int,
    sx: Int,
    sy: Int
) {
    val gBase = HighResTileAtlas.grassBase
    val gHi = HighResTileAtlas.grassHi
    val gShade = HighResTileAtlas.grassShade
    val isGrassN = isGrassLike(map.getTile(tx, ty - 1))
    val isGrassS = isGrassLike(map.getTile(tx, ty + 1))
    val isGrassW = isGrassLike(map.getTile(tx - 1, ty))
    val isGrassE = isGrassLike(map.getTile(tx + 1, ty))

    if (isGrassN) {
        buffer.fillRect(sx, sy, TILE, 2, gBase)
        for (i in 0 until TILE step 4) {
            buffer.setPixel(sx + i + 1, sy + 2, gShade)
            buffer.setPixel(sx + i, sy + 1, gHi)
        }
    }
    if (isGrassS) {
        buffer.fillRect(sx, sy + TILE - 2, TILE, 2, gBase)
        for (i in 0 until TILE step 4) {
            buffer.setPixel(sx + i + 2, sy + TILE - 3, gHi)
        }
    }
    if (isGrassW) {
        buffer.fillRect(sx, sy, 2, TILE, gBase)
        for (i in 0 until TILE step 4) buffer.setPixel(sx + 2, sy + i + 1, gShade)
    }
    if (isGrassE) {
        buffer.fillRect(sx + TILE - 2, sy, 2, TILE, gBase)
        for (i in 0 until TILE step 4) buffer.setPixel(sx + TILE - 3, sy + i + 2, gHi)
    }
}

private fun drawWaterShoreAutoEdges(
    buffer: PixelBuffer,
    map: ZoneMap,
    tx: Int,
    ty: Int,
    sx: Int,
    sy: Int,
    foamShift: Boolean
) {
    val gBase = HighResTileAtlas.grassBase
    val dirtEdge = HighResTileAtlas.dirtEdge
    val foam = HighResTileAtlas.waterFoam
    val shoreN = isLandForWater(map.getTile(tx, ty - 1))
    val shoreS = isLandForWater(map.getTile(tx, ty + 1))
    val shoreW = isLandForWater(map.getTile(tx - 1, ty))
    val shoreE = isLandForWater(map.getTile(tx + 1, ty))
    val foamOff = if (foamShift) 1 else 0

    if (shoreN) {
        buffer.fillRect(sx, sy, TILE, 2, gBase)
        buffer.fillRect(sx, sy + 2, TILE, 2, dirtEdge)
        for (i in foamOff until TILE step 4) buffer.setPixel(sx + i, sy + 4, foam)
    }
    if (shoreS) {
        buffer.fillRect(sx, sy + TILE - 2, TILE, 2, gBase)
        buffer.fillRect(sx, sy + TILE - 3, TILE, 1, dirtEdge)
        for (i in foamOff until TILE step 4) buffer.setPixel(sx + i, sy + TILE - 4, foam)
    }
    if (shoreW) {
        buffer.fillRect(sx, sy, 2, TILE, gBase)
        buffer.fillRect(sx + 2, sy, 1, TILE, dirtEdge)
        for (i in foamOff until TILE step 4) buffer.setPixel(sx + 3, sy + i, foam)
    }
    if (shoreE) {
        buffer.fillRect(sx + TILE - 2, sy, 2, TILE, gBase)
        buffer.fillRect(sx + TILE - 3, sy, 1, TILE, dirtEdge)
        for (i in foamOff until TILE step 4) buffer.setPixel(sx + TILE - 4, sy + i, foam)
    }
}

private fun drawWallDropShadow(
    buffer: PixelBuffer,
    map: ZoneMap,
    tx: Int,
    ty: Int,
    sx: Int,
    sy: Int
) {
    val north = map.getTile(tx, ty - 1)
    if (north == TileType.DUNGEON_WALL || north == TileType.CRYSTAL_WALL) {
        buffer.fillRectDithered(sx, sy, TILE, 5, 0xFF0A0C12.toInt(), 0.55f)
    }
}

private fun isGrassLike(tile: TileType): Boolean =
    tile == TileType.GRASS || tile == TileType.GRASS_ALT || tile == TileType.GRASS_FLOWERS

private fun isLandForWater(tile: TileType): Boolean =
    tile != TileType.WATER && tile != TileType.BRIDGE

private fun drawPixelSwordSlash(
    buffer: PixelBuffer,
    s: SlashArc,
    camX: Int,
    camY: Int
) {
    val p = (1f - s.timer / s.maxTimer).coerceIn(0f, 1f)
    val ease = 1f - (1f - p) * (1f - p)
    val fade = (1f - p * p).coerceIn(0f, 1f)
    val sx = (s.x * TILE - camX).roundToInt()
    val sy = (s.y * TILE - camY).roundToInt()

    val (glowCol, midCol, coreCol) = when (s.weaponStyle) {
        WeaponStyle.SUNFIRE -> Triple(0xFFFF8811.toInt(), 0xFFFFD166.toInt(), 0xFFFFF8D6.toInt())
        WeaponStyle.EMERALD -> Triple(0xFF0F9E6E.toInt(), 0xFF34D399.toInt(), 0xFFD1FAE5.toInt())
        WeaponStyle.STEEL -> Triple(0xFF6B7C8F.toInt(), 0xFFCBD5E1.toInt(), 0xFFFFFFFF.toInt())
    }

    val centerDeg = when (s.facing) {
        Facing.RIGHT -> 0f
        Facing.DOWN -> 90f
        Facing.LEFT -> 180f
        Facing.UP -> -90f
    }

    val isFinisher = s.comboStep == 3
    val sweepSpan = if (isFinisher) 355f else 142f
    val startDeg = if (isFinisher) centerDeg - 180f else centerDeg - (sweepSpan / 2f) * s.sweepDir
    val signedSweep = if (isFinisher) sweepSpan else sweepSpan * s.sweepDir

    val bladeDeg = startDeg + signedSweep * ease
    val bladeRad = (bladeDeg * PI / 180.0).toFloat()

    val outerR = TILE * if (isFinisher) (1.02f + ease * 0.34f) else (0.76f + ease * 0.24f)
    val innerR = outerR - TILE * if (isFinisher) 0.42f else 0.34f
    val trailSweep = if (isFinisher) 230f * (1f - p * 0.35f) else signedSweep * (0.72f + (1f - p) * 0.28f) * ease.coerceAtLeast(0.25f)
    val trailStart = if (isFinisher) bladeDeg - trailSweep else startDeg + signedSweep * (p * 0.25f)

    buffer.drawPixelSlashArc(sx, sy, innerR, outerR, trailStart, trailSweep, glowCol, midCol, coreCol, fade)
    if (isFinisher) {
        buffer.drawPixelSlashArc(sx, sy, innerR * 0.65f, outerR * 0.72f, trailStart + 45f, trailSweep * 0.8f, glowCol, midCol, coreCol, fade * 0.85f)
    }

    HighResEntityAtlas.getItemSprite(s.weaponSpriteKey)?.let { weaponSpr ->
        if (p < 0.92f) {
            val weaponDist = TILE * (if (isFinisher) 0.86f else 0.68f)
            val wx = sx + (cos(bladeRad) * weaponDist).roundToInt()
            val wy = sy + (sin(bladeRad) * weaponDist).roundToInt()
            buffer.blitRotatedNearest(
                weaponSpr,
                wx,
                wy,
                angleDeg = bladeDeg + 45f,
                scale = if (isFinisher) 1.18f else 1.05f,
                alpha = fade.coerceAtLeast(0.3f)
            )
        }
    }
}
