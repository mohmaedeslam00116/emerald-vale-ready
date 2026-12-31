package com.example.game

import com.example.data.Facing
import com.example.data.ItemCatalog
import com.example.data.ZoneId

enum class TileType(val solid: Boolean, val destructible: Boolean = false) {
    GRASS(false),
    GRASS_ALT(false),
    GRASS_FLOWERS(false),
    DIRT(false),
    COBBLE(false),
    WATER(true),
    BRIDGE(false),
    TREE(true),
    BUSH(true, destructible = true),
    DUNGEON_FLOOR(false),
    DUNGEON_MOSS(false),
    DUNGEON_WALL(true),
    ROOF(true),
    COTTAGE_WALL(true),
    COTTAGE_DOOR(true),
    DUNGEON_ARCH(false),
    CRYSTAL_FLOOR(false),
    CRYSTAL_WALL(true),
    CAVE_ARCH(false)
}

data class MapPortal(
    val x: Int,
    val y: Int,
    val targetZone: ZoneId,
    val targetX: Float,
    val targetY: Float,
    val targetFacing: Facing
)

data class ChestDef(
    val id: String,
    val x: Int,
    val y: Int,
    val itemId: String? = null,
    val itemQty: Int = 1,
    val gold: Int = 0,
    val label: String
)

data class GateDef(
    val id: String,
    val x: Int,
    val y: Int
)

enum class NpcKind { ELDER, BLACKSMITH, HERBALIST, GUARD, CHILD }

data class NpcDef(
    val id: String,
    val name: String,
    val kind: NpcKind,
    val x: Float,
    val y: Float,
    val patrol: List<Pair<Float, Float>> = emptyList()
)

data class SignDef(
    val id: String,
    val x: Int,
    val y: Int,
    val title: String,
    val lines: List<String>
)

data class WellDef(val x: Int, val y: Int)

enum class EnemyKind(
    val displayName: String,
    val maxHp: Int,
    val atk: Int,
    val def: Int,
    val speed: Float,
    val xpReward: Int,
    val goldMin: Int,
    val goldMax: Int,
    val aggroRange: Float,
    val radius: Float,
    val isBoss: Boolean = false,
    val isMiniBoss: Boolean = false
) {
    SLIME("Emerald Slime", 26, 7, 1, 1.45f, 14, 5, 10, 4.6f, 0.36f),
    GOBLIN("Forest Goblin", 42, 11, 2, 2.25f, 24, 9, 16, 5.4f, 0.38f),
    BAT("Cave Bat", 28, 9, 1, 2.85f, 18, 6, 11, 5.8f, 0.32f),
    WISP("Crystal Wisp", 46, 13, 2, 2.5f, 30, 11, 19, 6.2f, 0.34f),
    SKELETON("Skeleton Knight", 68, 15, 4, 2.0f, 38, 14, 24, 5.8f, 0.40f),
    WARDEN("Crystal Warden", 155, 18, 5, 1.8f, 110, 85, 85, 7.8f, 0.62f, isBoss = true, isMiniBoss = true),
    GOLEM("Ancient Golem", 220, 22, 6, 1.35f, 160, 120, 120, 8.5f, 0.68f, isBoss = true)
}

data class EnemySpawn(val id: String, val kind: EnemyKind, val x: Float, val y: Float)

data class TorchPos(val x: Int, val y: Int)

class ZoneMap(
    val id: ZoneId,
    val width: Int,
    val height: Int,
    val tiles: Array<Array<TileType>>,
    val portals: List<MapPortal>,
    val chests: List<ChestDef>,
    val gates: List<GateDef>,
    val npcs: List<NpcDef>,
    val signs: List<SignDef>,
    val well: WellDef?,
    val torches: List<TorchPos>,
    val props: List<PropDef> = emptyList(),
    val enemySpawns: List<EnemySpawn>,
    val isIndoor: Boolean
) {
    fun getTile(tx: Int, ty: Int): TileType {
        if (tx < 0 || ty < 0 || tx >= width || ty >= height) {
            return if (isIndoor) TileType.DUNGEON_WALL else TileType.TREE
        }
        return tiles[ty][tx]
    }
}

object WorldMaps {
    private const val W = 20
    private const val H = 16

    val maps: Map<ZoneId, ZoneMap> by lazy {
        mapOf(
            ZoneId.VILLAGE to buildVillage(),
            ZoneId.WOODS to buildWoods(),
            ZoneId.CAVERN to buildCavern(),
            ZoneId.DUNGEON to buildDungeon()
        )
    }

    fun get(id: ZoneId): ZoneMap = maps[id] ?: maps.getValue(ZoneId.VILLAGE)

    private fun parseGrid(rows: List<String>, lookup: Map<Char, TileType>): Array<Array<TileType>> {
        return Array(rows.size) { y ->
            Array(rows[y].length) { x ->
                lookup[rows[y][x]] ?: TileType.GRASS
            }
        }
    }

    private fun buildVillage(): ZoneMap {
        val legend = mapOf(
            'T' to TileType.TREE,
            '.' to TileType.GRASS,
            ',' to TileType.GRASS_ALT,
            'f' to TileType.GRASS_FLOWERS,
            'P' to TileType.COBBLE,
            'D' to TileType.DIRT,
            '~' to TileType.WATER,
            '=' to TileType.BRIDGE,
            'R' to TileType.ROOF,
            'W' to TileType.COTTAGE_WALL,
            'O' to TileType.COTTAGE_DOOR,
            'B' to TileType.BUSH
        )
        val rows = listOf(
            "TTTTTTTTTTTTTTTTTTTT",
            "TT,f..RRR..RRR..f,TT",
            "T..B..WOW..WOW..B..T",
            "T,....PPP..PPP...f.T",
            "T.f...PPP..PPP..,..T",
            "T...,.PPPPPPPP..B..T",
            "T..f..PPPPPPPP,....T",
            "T.....PPPPPPPPPPPPPP",
            "T.B...PPPPPPPPPPPPPP",
            "T..,..PPP..PPP..f..T",
            "T..f..PPP..PPP...,.T",
            "T~~~~~~~==~~~~~~~B~T",
            "T~~~~~~~==~~~~~~~..T",
            "T,f..B..DD..f..B...T",
            "TT..,..DDDD...,f..TT",
            "TTTTTTTTTTTTTTTTTTTT"
        )
        return ZoneMap(
            id = ZoneId.VILLAGE,
            width = W,
            height = H,
            tiles = parseGrid(rows, legend),
            portals = listOf(
                MapPortal(19, 7, ZoneId.WOODS, 1.8f, 7.5f, Facing.RIGHT),
                MapPortal(19, 8, ZoneId.WOODS, 1.8f, 8.5f, Facing.RIGHT)
            ),
            chests = listOf(
                ChestDef(
                    id = "village_welcome_chest",
                    x = 16,
                    y = 13,
                    itemId = ItemCatalog.RED_POTION,
                    itemQty = 2,
                    gold = 25,
                    label = "Village Stash"
                )
            ),
            gates = emptyList(),
            npcs = listOf(
                NpcDef("elder", "Elder Rowan", NpcKind.ELDER, 7.5f, 4.5f),
                NpcDef("blacksmith", "Smith Brenna", NpcKind.BLACKSMITH, 12.5f, 4.5f),
                NpcDef(
                    id = "herbalist",
                    name = "Herbalist Meadow",
                    kind = NpcKind.HERBALIST,
                    x = 5.5f,
                    y = 9.5f,
                    patrol = listOf(5.5f to 9.5f, 7.5f to 9.5f, 7.5f to 10.5f, 5.5f to 10.5f)
                ),
                NpcDef(
                    id = "guard",
                    name = "Captain Tomas",
                    kind = NpcKind.GUARD,
                    x = 14.5f,
                    y = 6.5f,
                    patrol = listOf(14.5f to 6.5f, 16.5f to 6.5f, 16.5f to 8.5f, 14.5f to 8.5f)
                ),
                NpcDef(
                    id = "child",
                    name = "Little Pip",
                    kind = NpcKind.CHILD,
                    x = 11.5f,
                    y = 5.5f,
                    patrol = listOf(11.5f to 5.5f, 13.2f to 5.5f, 13.2f to 9.2f, 11.5f to 9.2f)
                )
            ),
            signs = listOf(
                SignDef(
                    id = "village_east_sign",
                    x = 17,
                    y = 6,
                    title = "Trail Signpost",
                    lines = listOf(
                        "East: Whispering Woods — watch for Emerald Slimes and Goblins!",
                        "North beyond the woods lies Mossback Dungeon."
                    )
                )
            ),
            well = WellDef(x = 9, y = 7),
            torches = emptyList(),
            props = listOf(
                PropDef("v_lan_1", PropKind.LANTERN, 6, 5),
                PropDef("v_lan_2", PropKind.LANTERN, 13, 5),
                PropDef("v_lan_3", PropKind.LANTERN, 7, 10),
                PropDef("v_lan_4", PropKind.LANTERN, 11, 10),
                PropDef("v_lan_5", PropKind.LANTERN, 16, 7),
                PropDef("v_pot_1", PropKind.POT, 5, 2),
                PropDef("v_pot_2", PropKind.POT, 14, 2),
                PropDef("v_crate_1", PropKind.CRATE, 4, 6),
                PropDef("v_pot_3", PropKind.POT, 15, 9),
                PropDef("v_crate_2", PropKind.CRATE, 4, 13),
                PropDef("v_pot_4", PropKind.POT, 14, 13)
            ),
            enemySpawns = emptyList(),
            isIndoor = false
        )
    }

    private fun buildWoods(): ZoneMap {
        val legend = mapOf(
            'T' to TileType.TREE,
            '.' to TileType.GRASS,
            ',' to TileType.GRASS_ALT,
            'f' to TileType.GRASS_FLOWERS,
            'D' to TileType.DIRT,
            '~' to TileType.WATER,
            '=' to TileType.BRIDGE,
            'B' to TileType.BUSH,
            'A' to TileType.DUNGEON_ARCH
        )
        val rows = listOf(
            "TTTTTTTTTAA.TTTTTTTT",
            "TT,f..B..DD..B..f,TT",
            "T..B.,...DD....,...T",
            "T,..,f.B.DD.B..,f..T",
            "T..~~~~~~==~~~~~~..T",
            "T..~~~~~~==~~~~~~,.T",
            "T.f...B..DD..B...B.T",
            "DDDDDDDDDDDDDD..,..T",
            "DDDDDDDDDDDDDD..f..T",
            "T,..,B...DD...B.,..T",
            "T...f..B.DD..f..B..T",
            "T.B.,...DDDD....,..T",
            "T..,f.B.DDDD.B..,..T",
            "T..B...,....f..B...T",
            "TT,f...B....B...,fTT",
            "TTTTTTTTT..TTTTTTTTT"
        )
        return ZoneMap(
            id = ZoneId.WOODS,
            width = W,
            height = H,
            tiles = parseGrid(rows, legend),
            portals = listOf(
                MapPortal(0, 7, ZoneId.VILLAGE, 17.8f, 7.5f, Facing.LEFT),
                MapPortal(0, 8, ZoneId.VILLAGE, 17.8f, 8.5f, Facing.LEFT),
                MapPortal(9, 0, ZoneId.DUNGEON, 9.5f, 13.8f, Facing.UP),
                MapPortal(10, 0, ZoneId.DUNGEON, 10.5f, 13.8f, Facing.UP),
                MapPortal(9, 15, ZoneId.CAVERN, 9.5f, 1.8f, Facing.DOWN),
                MapPortal(10, 15, ZoneId.CAVERN, 10.5f, 1.8f, Facing.DOWN)
            ),
            chests = listOf(
                ChestDef(
                    id = "woods_key_chest",
                    x = 16,
                    y = 2,
                    itemId = ItemCatalog.DUNGEON_KEY,
                    itemQty = 1,
                    gold = 20,
                    label = "Mossy Cache"
                ),
                ChestDef(
                    id = "woods_bomb_chest",
                    x = 3,
                    y = 13,
                    itemId = ItemCatalog.EMERALD_BOMB,
                    itemQty = 3,
                    gold = 30,
                    label = "Ranger Pack"
                )
            ),
            gates = emptyList(),
            npcs = emptyList(),
            signs = listOf(
                SignDef(
                    id = "woods_ruin_sign",
                    x = 7,
                    y = 2,
                    title = "Weathered Stone",
                    lines = listOf(
                        "Mossback Dungeon lies north.",
                        "Seek the Dungeon Key hidden east of the bridge!"
                    )
                )
            ),
            well = null,
            torches = emptyList(),
            props = listOf(
                PropDef("w_crate_1", PropKind.CRATE, 4, 2),
                PropDef("w_pot_1", PropKind.POT, 15, 3),
                PropDef("w_crate_2", PropKind.CRATE, 5, 10),
                PropDef("w_pot_2", PropKind.POT, 13, 11),
                PropDef("w_crate_3", PropKind.CRATE, 16, 9),
                PropDef("w_pot_3", PropKind.POT, 3, 9),
                PropDef("w_lan_1", PropKind.LANTERN, 8, 6),
                PropDef("w_lan_2", PropKind.LANTERN, 11, 2)
            ),
            enemySpawns = listOf(
                EnemySpawn("w_slime_1", EnemyKind.SLIME, 5.5f, 6.5f),
                EnemySpawn("w_slime_2", EnemyKind.SLIME, 13.5f, 8.5f),
                EnemySpawn("w_slime_3", EnemyKind.SLIME, 7.5f, 12.5f),
                EnemySpawn("w_goblin_1", EnemyKind.GOBLIN, 14.5f, 2.5f),
                EnemySpawn("w_goblin_2", EnemyKind.GOBLIN, 4.5f, 2.5f),
                EnemySpawn("w_goblin_3", EnemyKind.GOBLIN, 15.5f, 12.5f)
            ),
            isIndoor = false
        )
    }

    private fun buildDungeon(): ZoneMap {
        val legend = mapOf(
            '#' to TileType.DUNGEON_WALL,
            '.' to TileType.DUNGEON_FLOOR,
            'm' to TileType.DUNGEON_MOSS
        )
        val rows = listOf(
            "####################",
            "##m...m..mm..m...m##",
            "#...m..........m...#",
            "#..m...m....m...m..#",
            "#....m........m....#",
            "#..m...m....m...m..#",
            "#########..#########",
            "##m..m.#....#.m..m##",
            "#..m...#..m.#...m..#",
            "#..#...#....#...#..#",
            "#..#m....m.....m#..#",
            "#..##..m....m..##..#",
            "#m..m...####...m..m#",
            "#..m.....m......m..#",
            "#########..#########",
            "#########..#########"
        )
        return ZoneMap(
            id = ZoneId.DUNGEON,
            width = W,
            height = H,
            tiles = parseGrid(rows, legend),
            portals = listOf(
                MapPortal(9, 15, ZoneId.WOODS, 9.5f, 1.8f, Facing.DOWN),
                MapPortal(10, 15, ZoneId.WOODS, 10.5f, 1.8f, Facing.DOWN)
            ),
            chests = listOf(
                ChestDef(
                    id = "dungeon_emerald_blade",
                    x = 2,
                    y = 8,
                    itemId = ItemCatalog.EMERALD_BLADE,
                    itemQty = 1,
                    gold = 40,
                    label = "Ancient Weapon Vault"
                ),
                ChestDef(
                    id = "dungeon_forest_plate",
                    x = 17,
                    y = 8,
                    itemId = ItemCatalog.FOREST_PLATE,
                    itemQty = 1,
                    gold = 40,
                    label = "Guardian Armory"
                ),
                ChestDef(
                    id = "dungeon_elixir_chest",
                    x = 16,
                    y = 13,
                    itemId = ItemCatalog.HEART_ELIXIR,
                    itemQty = 2,
                    gold = 35,
                    label = "Supply Chest"
                )
            ),
            gates = listOf(
                GateDef("boss_gate_left", 9, 6),
                GateDef("boss_gate_right", 10, 6)
            ),
            npcs = emptyList(),
            signs = listOf(
                SignDef(
                    id = "dungeon_tablet",
                    x = 7,
                    y = 13,
                    title = "Mossy Tablet",
                    lines = listOf(
                        "Beyond the iron gate slumbers the Ancient Golem.",
                        "Search the side halls for ancient gear before opening the seal!"
                    )
                )
            ),
            well = null,
            torches = listOf(
                TorchPos(8, 12), TorchPos(11, 12),
                TorchPos(7, 6), TorchPos(12, 6),
                TorchPos(4, 2), TorchPos(15, 2),
                TorchPos(2, 7), TorchPos(17, 7)
            ),
            props = listOf(
                PropDef("d_can_1", PropKind.CANDLE, 8, 13),
                PropDef("d_can_2", PropKind.CANDLE, 11, 13),
                PropDef("d_can_3", PropKind.CANDLE, 6, 7),
                PropDef("d_can_4", PropKind.CANDLE, 13, 7),
                PropDef("d_pot_1", PropKind.POT, 4, 12),
                PropDef("d_pot_2", PropKind.POT, 15, 12),
                PropDef("d_crate_1", PropKind.CRATE, 2, 10),
                PropDef("d_crate_2", PropKind.CRATE, 17, 10),
                PropDef("d_pot_3", PropKind.POT, 6, 4),
                PropDef("d_pot_4", PropKind.POT, 13, 4),
                PropDef("d_crate_3", PropKind.CRATE, 3, 2),
                PropDef("d_crate_4", PropKind.CRATE, 16, 2)
            ),
            enemySpawns = listOf(
                EnemySpawn("d_bat_1", EnemyKind.BAT, 5.5f, 11.5f),
                EnemySpawn("d_bat_2", EnemyKind.BAT, 14.5f, 11.5f),
                EnemySpawn("d_skel_1", EnemyKind.SKELETON, 4.5f, 8.5f),
                EnemySpawn("d_skel_2", EnemyKind.SKELETON, 15.5f, 8.5f),
                EnemySpawn("d_golem_boss", EnemyKind.GOLEM, 10.0f, 3.2f)
            ),
            isIndoor = true
        )
    }

    private fun buildCavern(): ZoneMap {
        val legend = mapOf(
            '#' to TileType.CRYSTAL_WALL,
            '.' to TileType.CRYSTAL_FLOOR,
            'A' to TileType.CAVE_ARCH
        )
        val rows = listOf(
            "#########AA#########",
            "#..................#",
            "#..#............#..#",
            "#..#...######...#..#",
            "#......#....#......#",
            "#..##..........##..#",
            "#..................#",
            "#..##..........##..#",
            "#..#............#..#",
            "#..................#",
            "#..###........###..#",
            "#..................#",
            "#..#............#..#",
            "#..................#",
            "#..................#",
            "####################"
        )
        return ZoneMap(
            id = ZoneId.CAVERN,
            width = W,
            height = H,
            tiles = parseGrid(rows, legend),
            portals = listOf(
                MapPortal(9, 0, ZoneId.WOODS, 9.5f, 13.6f, Facing.UP),
                MapPortal(10, 0, ZoneId.WOODS, 10.5f, 13.6f, Facing.UP)
            ),
            chests = listOf(
                ChestDef(
                    id = "cavern_sunfire_blade",
                    x = 2,
                    y = 13,
                    itemId = ItemCatalog.SUNFIRE_BLADE,
                    itemQty = 1,
                    gold = 60,
                    label = "Sunspire Forge"
                ),
                ChestDef(
                    id = "cavern_mana_chest",
                    x = 17,
                    y = 13,
                    itemId = ItemCatalog.MANA_POTION,
                    itemQty = 3,
                    gold = 35,
                    label = "Arcane Cache"
                )
            ),
            gates = emptyList(),
            npcs = emptyList(),
            signs = listOf(
                SignDef(
                    id = "cavern_sign",
                    x = 7,
                    y = 2,
                    title = "Crystal Carving",
                    lines = listOf(
                        "Here sleeps the Crystal Warden guarding the Sunspire Shard.",
                        "Cast Emerald Bolts (MP) to shatter its crystal shell!"
                    )
                )
            ),
            well = null,
            torches = listOf(
                TorchPos(7, 1), TorchPos(12, 1),
                TorchPos(4, 6), TorchPos(15, 6),
                TorchPos(4, 12), TorchPos(15, 12)
            ),
            props = listOf(
                PropDef("c_can_1", PropKind.CANDLE, 6, 2),
                PropDef("c_can_2", PropKind.CANDLE, 13, 2),
                PropDef("c_pot_1", PropKind.POT, 2, 6),
                PropDef("c_pot_2", PropKind.POT, 17, 6),
                PropDef("c_crate_1", PropKind.CRATE, 6, 13),
                PropDef("c_crate_2", PropKind.CRATE, 13, 13),
                PropDef("c_pot_3", PropKind.POT, 8, 12),
                PropDef("c_pot_4", PropKind.POT, 11, 12)
            ),
            enemySpawns = listOf(
                EnemySpawn("c_wisp_1", EnemyKind.WISP, 4.5f, 5.5f),
                EnemySpawn("c_wisp_2", EnemyKind.WISP, 15.5f, 5.5f),
                EnemySpawn("c_wisp_3", EnemyKind.WISP, 5.5f, 11.5f),
                EnemySpawn("c_wisp_4", EnemyKind.WISP, 14.5f, 11.5f),
                EnemySpawn("c_warden_boss", EnemyKind.WARDEN, 10.0f, 10.8f)
            ),
            isIndoor = true
        )
    }
}
