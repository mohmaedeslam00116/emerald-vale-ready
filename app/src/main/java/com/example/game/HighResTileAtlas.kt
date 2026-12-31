package com.example.game

import com.example.game.PixelArtCanvas.Companion.col

object HighResTileAtlas {
    const val TILE_SIZE = 24

    // Classic 16-bit Zelda hue-shifted color ramps
    val grassBase = col(0xFF42964B)
    val grassHi = col(0xFF6EC45E)
    val grassSun = col(0xFF9EE070)
    val grassShade = col(0xFF2B6E3E)
    val grassDeep = col(0xFF1F4F32)

    val dirtBase = col(0xFFD1B382)
    val dirtHi = col(0xFFE8D0A3)
    val dirtShade = col(0xFFA8895B)
    val dirtEdge = col(0xFF80653E)

    val waterDeep = col(0xFF1C5F8C)
    val waterMid = col(0xFF2A84B8)
    val waterHi = col(0xFF5FC3E8)
    val waterFoam = col(0xFFDCF8FF)

    val ink = col(0xFF171219)
    val woodHi = col(0xFFBA844E)
    val woodMid = col(0xFF8C5A32)
    val woodDark = col(0xFF54331B)
    val goldHi = col(0xFFFFE98A)
    val goldMid = col(0xFFF4B942)
    val goldDark = col(0xFFB57C1D)
    val stoneHi = col(0xFFD6E0E6)
    val stoneMid = col(0xFF8E9FA8)
    val stoneDark = col(0xFF546169)

    // Seamless 24x24 grass tiles with subtle pixel tufts
    val grass1: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(0, 0, 24, 24, grassBase)
        val tufts = listOf(
            3 to 4, 14 to 2, 20 to 8, 7 to 13, 17 to 16, 2 to 20, 12 to 21, 9 to 6, 19 to 12
        )
        for ((x, y) in tufts) {
            px(x, y, grassHi)
            px(x + 1, y - 1, grassSun)
            px(x, y + 1, grassShade)
        }
        val dabs = listOf(5 to 9, 15 to 11, 21 to 3, 11 to 17, 4 to 16, 18 to 20)
        for ((x, y) in dabs) {
            rect(x, y, 2, 1, grassHi)
            px(x + 1, y + 1, grassShade)
        }
    }.build()

    val grass2: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(0, 0, 24, 24, grassBase)
        val tufts = listOf(2 to 3, 11 to 5, 18 to 3, 6 to 11, 15 to 14, 9 to 19, 20 to 18)
        for ((x, y) in tufts) {
            px(x, y, grassHi)
            px(x - 1, y - 1, grassSun)
            px(x, y + 1, grassShade)
        }
        // Subtle clover patch
        px(13, 8, grassHi); px(14, 8, grassHi); px(13, 9, grassSun); px(14, 9, grassShade)
        // Small warm daisy
        px(5, 16, grassShade)
        px(5, 14, col(0xFFFFF8DC)); px(4, 15, col(0xFFFFF8DC)); px(6, 15, col(0xFFFFF8DC)); px(5, 16, col(0xFFFFF8DC))
        px(5, 15, goldMid)
    }.build()

    private fun buildFlowers(sway: Int): PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(0, 0, 24, 24, grassBase)
        for ((x, y) in listOf(2 to 5, 12 to 3, 19 to 10, 6 to 18, 16 to 20)) {
            px(x + sway, y, grassHi)
            px(x, y + 1, grassShade)
        }
        // Coral tulip cluster
        px(6, 7, grassDeep)
        px(6 + sway, 6, col(0xFFE85A75)); px(5 + sway, 5, col(0xFFFF9DB0)); px(7 + sway, 5, col(0xFFE85A75)); px(6 + sway, 5, goldHi)
        // Cream daisy
        px(16, 13, grassDeep)
        px(16 + sway, 11, col(0xFFFFFFFF)); px(15 + sway, 12, col(0xFFFFF6DB)); px(17 + sway, 12, col(0xFFFFF6DB)); px(16 + sway, 13, col(0xFFFFF6DB))
        px(16 + sway, 12, goldMid)
        // Tiny blue blossom
        px(11 + sway, 18, col(0xFF8FD8FF)); px(10 + sway, 19, col(0xFF4BA6E8)); px(12 + sway, 19, col(0xFF4BA6E8)); px(11 + sway, 19, goldHi)
    }.build()

    val grassFlowers1 = buildFlowers(0)
    val grassFlowers2 = buildFlowers(1)

    val dirtPath: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(0, 0, 24, 24, dirtBase)
        for (i in 0 until 18) {
            val x = (i * 13 + 3) % 22
            val y = (i * 19 + 5) % 22
            rect(x, y, 2, 1, if (i % 3 == 0) dirtHi else dirtShade)
        }
        // Tiny pebbles
        rect(6, 8, 2, 2, dirtShade); px(6, 8, dirtHi)
        rect(17, 15, 2, 1, dirtEdge)
    }.build()

    val cobble: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(0, 0, 24, 24, dirtEdge)
        val bricks = listOf(
            Triple(1, 1, 10 to 6), Triple(12, 1, 11 to 6),
            Triple(0, 8, 7 to 7), Triple(8, 8, 9 to 7), Triple(18, 8, 6 to 7),
            Triple(1, 16, 11 to 7), Triple(13, 16, 10 to 7)
        )
        for ((bx, by, dim) in bricks) {
            val (bw, bh) = dim
            rect(bx, by, bw, bh, dirtBase)
            hLine(bx, bx + bw - 2, by, dirtHi)
            rect(bx, by + bh - 1, bw, 1, dirtShade)
            rect(bx + bw - 1, by, 1, bh, dirtShade)
        }
    }.build()

    private fun buildWater(frame: Int): PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(0, 0, 24, 24, waterMid)
        val shift = if (frame == 0) 0 else 4
        for (row in listOf(3, 9, 15, 21)) {
            val xOff = ((row * 3 + shift) % 18)
            hLine(xOff, xOff + 4, row, waterHi)
            hLine(xOff + 1, xOff + 2, row, waterFoam)
            hLine((xOff + 10) % 20, ((xOff + 10) % 20) + 3, row + 1, waterDeep)
        }
    }.build()

    val water1 = buildWater(0)
    val water2 = buildWater(1)

    val bridge: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(0, 0, 24, 24, woodDark)
        for (y in 0 until 24 step 4) {
            rect(3, y, 18, 3, woodMid)
            hLine(3, 20, y, woodHi)
            px(5, y + 1, goldMid)
            px(18, y + 1, goldMid)
        }
        // Timber side rails
        rect(0, 0, 3, 24, woodDark)
        rect(1, 0, 2, 24, woodHi)
        rect(21, 0, 3, 24, woodDark)
        rect(21, 0, 2, 24, woodHi)
        for (y in 2 until 24 step 8) {
            rect(0, y, 3, 2, goldMid)
            rect(21, y, 3, 2, goldMid)
        }
    }.build()

    val tree: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        // Trunk grounded with warm bark shading
        rect(9, 16, 6, 7, col(0xFF4A2E1A))
        rect(10, 16, 4, 7, col(0xFF7D502E))
        rect(10, 16, 2, 6, col(0xFFA36B42))
        // Lush layered Minish-Cap canopy lobes
        shadedEllipse(12f, 10.5f, 10.5f, 8.2f, grassSun, grassBase, grassDeep)
        shadedEllipse(8f, 9f, 5.5f, 4.8f, grassSun, grassHi, grassShade)
        shadedEllipse(16f, 9.5f, 5.2f, 4.6f, grassHi, grassBase, grassDeep)
        shadedEllipse(12f, 6.2f, 6.2f, 4.4f, grassSun, grassHi, grassBase)
        // Dark foliage contour
        px(12, 13, grassDeep); px(7, 13, grassDeep); px(17, 13, grassDeep)
        speckledShade(grassBase, grassHi, 5)
        addOutline(col(0xFF142B1A))
    }.build()

    val bush: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        shadedEllipse(12f, 14f, 8.6f, 6.8f, grassSun, grassBase, grassDeep)
        shadedEllipse(8f, 12.5f, 4.2f, 3.8f, grassSun, grassHi, grassShade)
        shadedEllipse(15.5f, 13f, 4.2f, 3.6f, grassHi, grassBase, grassDeep)
        // Tiny red berries
        px(8, 12, col(0xFFFF6B7D)); px(15, 14, col(0xFFFF6B7D)); px(12, 10, col(0xFFFF9DB0))
        addOutline(col(0xFF142B1A))
    }.build()

    // Dungeon 24x24 tiles
    private val dunFloorDark = col(0xFF28302E)
    private val dunFloorMid = col(0xFF3E4A46)
    private val dunFloorHi = col(0xFF52635D)
    private val dunWallCap = col(0xFF6B7F77)
    private val dunWallCapHi = col(0xFF8CA39A)
    private val dunWallFace = col(0xFF42524C)
    private val dunWallDeep = col(0xFF242E2A)
    private val mossMid = col(0xFF3E8C54)
    private val mossHi = col(0xFF6BC472)

    val dungeonFloor: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(0, 0, 24, 24, dunFloorDark)
        rect(1, 1, 10, 10, dunFloorMid); hLine(1, 10, 1, dunFloorHi)
        rect(13, 1, 10, 10, dunFloorMid); hLine(13, 22, 1, dunFloorHi)
        rect(1, 13, 10, 10, dunFloorMid); hLine(1, 10, 13, dunFloorHi)
        rect(13, 13, 10, 10, dunFloorMid); hLine(13, 22, 13, dunFloorHi)
        px(4, 6, dunFloorDark); px(18, 17, dunFloorDark)
    }.build()

    val dungeonFloorMoss: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(0, 0, 24, 24, dunFloorDark)
        rect(1, 1, 10, 10, dunFloorMid); hLine(1, 10, 1, dunFloorHi)
        rect(13, 1, 10, 10, dunFloorMid); hLine(13, 22, 1, dunFloorHi)
        rect(1, 13, 10, 10, dunFloorMid); hLine(1, 10, 13, dunFloorHi)
        rect(13, 13, 10, 10, dunFloorMid); hLine(13, 22, 13, dunFloorHi)
        ellipse(5f, 4f, 3.8f, 2.5f, mossMid); px(4, 3, mossHi)
        ellipse(18f, 19f, 3.2f, 2.2f, mossMid); px(17, 18, mossHi)
    }.build()

    // Solid top of dungeon wall
    val dungeonWallTop: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(0, 0, 24, 24, dunWallCap)
        rect(1, 1, 22, 22, col(0xFF566861))
        hLine(0, 23, 0, dunWallCapHi)
        rect(0, 23, 24, 1, dunWallDeep)
        px(6, 7, dunWallDeep); px(17, 15, dunWallDeep)
        ellipse(19f, 5f, 3f, 2f, mossMid)
    }.build()

    // 3D South-facing dungeon wall facade
    val dungeonWallFront: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        // Upper cap overhang (0..9)
        rect(0, 0, 24, 10, dunWallCap)
        hLine(0, 23, 0, dunWallCapHi)
        hLine(0, 23, 9, ink)
        // Lower vertical shaded brick facade (10..23)
        rect(0, 10, 24, 14, dunWallDeep)
        rect(1, 11, 10, 5, dunWallFace); hLine(1, 10, 11, dunWallCap)
        rect(13, 11, 10, 5, dunWallFace); hLine(13, 22, 11, dunWallCap)
        rect(0, 18, 6, 5, dunWallFace); hLine(0, 5, 18, dunWallCap)
        rect(8, 18, 10, 5, dunWallFace); hLine(8, 17, 18, dunWallCap)
        rect(20, 18, 4, 5, dunWallFace); hLine(20, 23, 18, dunWallCap)
        // Hanging moss
        rect(5, 8, 3, 5, mossMid); px(6, 9, mossHi)
        hLine(0, 23, 23, ink)
    }.build()

    // Crystal Cavern 24x24 tiles
    private val cryDark = col(0xFF171A30)
    private val cryMid = col(0xFF2B3254)
    private val cryHi = col(0xFF3E4978)
    private val cryCap = col(0xFF5A6BA8)
    private val cryCapHi = col(0xFF8396DB)
    private val cryCyan = col(0xFF38BDF8)
    private val cryCyanHi = col(0xFFB5F2FF)
    private val cryPurp = col(0xFFA855F7)
    private val cryPurpHi = col(0xFFE5C4FF)

    val crystalFloor: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(0, 0, 24, 24, cryDark)
        rect(1, 1, 10, 10, cryMid); hLine(1, 10, 1, cryHi)
        rect(13, 1, 10, 10, cryMid); hLine(13, 22, 1, cryHi)
        rect(1, 13, 10, 10, cryMid); hLine(1, 10, 13, cryHi)
        rect(13, 13, 10, 10, cryMid); hLine(13, 22, 13, cryHi)
        px(8, 5, cryCyan); px(18, 18, cryPurp)
    }.build()

    val crystalWallTop: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(0, 0, 24, 24, cryCap)
        rect(1, 1, 22, 22, cryHi)
        hLine(0, 23, 0, cryCapHi)
        rect(0, 23, 24, 1, cryDark)
        diamond(18f, 6f, 2.5f, cryCyan); px(18, 5, cryCyanHi)
    }.build()

    val crystalWallFront: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(0, 0, 24, 10, cryCap)
        hLine(0, 23, 0, cryCapHi)
        hLine(0, 23, 9, col(0xFF101222))
        rect(0, 10, 24, 14, cryDark)
        rect(1, 11, 11, 5, cryMid); hLine(1, 11, 11, cryCap)
        rect(14, 11, 9, 5, cryMid); hLine(14, 22, 11, cryCap)
        rect(0, 18, 14, 5, cryMid); hLine(0, 13, 18, cryCap)
        rect(16, 18, 8, 5, cryMid); hLine(16, 23, 18, cryCap)
        // Embedded glowing crystal cluster
        triangle(7f, 12f, 4f, 21f, 10f, 21f, cryCyan)
        triangle(7f, 13f, 6f, 19f, 8f, 19f, cryCyanHi)
        triangle(18f, 14f, 16f, 21f, 20f, 21f, cryPurp)
        px(18, 16, cryPurpHi)
        hLine(0, 23, 23, col(0xFF101222))
    }.build()

    // Village buildings (24x24)
    val roofRed: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        val rDark = col(0xFF7A2824)
        val rMid = col(0xFFB84339)
        val rHi = col(0xFFE06655)
        rect(0, 0, 24, 24, rDark)
        for (row in 0 until 20 step 5) {
            for (x in 0 until 24 step 6) {
                val off = if ((row / 5) % 2 == 1) 3 else 0
                rect((x + off) % 24, row + 1, 5, 4, rMid)
                hLine((x + off) % 24, ((x + off) % 24) + 3, row + 1, rHi)
            }
        }
        // Timber eave overhang
        rect(0, 19, 24, 5, woodDark)
        rect(0, 20, 24, 2, woodMid)
        hLine(0, 23, 19, woodHi)
        hLine(0, 23, 23, ink)
    }.build()

    val cottageWall: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        val plaster = col(0xFFEDE0C8)
        val plasterShade = col(0xFFD6C3A1)
        rect(0, 0, 24, 24, plaster)
        rect(0, 12, 24, 2, plasterShade)
        // Timber beams
        rect(0, 0, 3, 15, woodMid); rect(21, 0, 3, 15, woodMid)
        rect(0, 13, 24, 2, woodDark)
        // Glowing blue mullioned window
        rect(7, 4, 10, 8, ink)
        rect(8, 5, 8, 6, col(0xFF5FC3E8))
        rect(8, 5, 4, 3, col(0xFFB5F2FF))
        rect(11, 5, 2, 6, woodMid)
        hLine(8, 15, 8, woodMid)
        rect(6, 12, 12, 2, woodHi)
        // Stone foundation base
        rect(0, 15, 24, 9, stoneDark)
        rect(1, 16, 10, 6, stoneMid); hLine(1, 10, 16, stoneHi)
        rect(13, 16, 10, 6, stoneMid); hLine(13, 22, 16, stoneHi)
        hLine(0, 23, 23, ink)
    }.build()

    val cottageDoor: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(0, 0, 24, 24, col(0xFFEDE0C8))
        rect(0, 0, 3, 15, woodMid); rect(21, 0, 3, 15, woodMid)
        rect(0, 15, 24, 9, stoneMid)
        // Arched oak door
        rect(5, 3, 14, 21, ink)
        rect(6, 4, 12, 20, woodMid)
        rect(7, 5, 4, 18, woodHi)
        rect(12, 5, 1, 18, woodDark)
        rect(14, 13, 2, 2, goldHi)
        rect(4, 22, 16, 2, stoneHi)
    }.build()

    val lockedGate: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(0, 0, 24, 24, col(0xFF283038))
        for (x in 2 until 22 step 5) {
            rect(x, 1, 3, 22, stoneMid)
            rect(x, 1, 1, 22, stoneHi)
        }
        rect(0, 5, 24, 3, stoneDark); hLine(0, 23, 5, stoneHi)
        rect(0, 16, 24, 3, stoneDark); hLine(0, 23, 16, stoneHi)
        // Ornate golden padlock
        rect(8, 8, 8, 8, ink)
        rect(9, 9, 6, 6, goldMid)
        hLine(9, 13, 9, goldHi)
        rect(11, 11, 2, 3, ink)
        addOutline(ink)
    }.build()

    val chestClosed: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(3, 6, 18, 13, woodMid)
        rect(4, 7, 16, 5, woodHi)
        rect(3, 13, 18, 6, woodDark)
        // Gold bands & lock clasp
        rect(3, 6, 18, 2, goldMid); hLine(4, 19, 6, goldHi)
        rect(3, 12, 18, 2, goldMid)
        rect(10, 10, 4, 5, goldMid); rect(11, 11, 2, 2, goldHi)
        rect(3, 18, 18, 2, goldDark)
        addOutline(ink)
    }.build()

    val chestOpen: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(3, 2, 18, 7, woodDark)
        rect(4, 3, 16, 5, woodMid)
        rect(3, 9, 18, 11, woodMid)
        rect(4, 10, 16, 4, col(0xFF1A1412))
        // Radiant emerald shimmer inside
        diamond(12f, 11f, 3.6f, col(0xFF34D399))
        diamond(12f, 11f, 1.8f, col(0xFFB5FFDF))
        rect(3, 14, 18, 2, goldMid)
        rect(3, 19, 18, 2, goldDark)
        addOutline(ink)
    }.build()

    val healingWell: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        shadedEllipse(12f, 13f, 10f, 8.5f, stoneHi, stoneMid, stoneDark)
        ellipse(12f, 10f, 7.5f, 4.8f, waterDeep)
        ellipse(12f, 10f, 6.2f, 3.8f, waterMid)
        px(10, 9, col(0xFF9EF7D4)); px(14, 11, waterFoam)
        rect(4, 14, 16, 5, stoneMid)
        hLine(5, 18, 14, stoneHi)
        rect(6, 17, 4, 2, stoneDark); rect(14, 16, 4, 2, stoneDark)
        addOutline(ink)
    }.build()

    val signPost: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(10, 12, 4, 9, woodDark); rect(11, 12, 2, 8, woodMid)
        rect(3, 3, 18, 10, woodMid)
        rect(4, 4, 16, 8, col(0xFFEBD9B7))
        hLine(6, 16, 6, woodDark)
        hLine(6, 14, 9, woodMid)
        addOutline(ink)
    }.build()

    private fun buildTorch(frame: Int): PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        // Sconce post
        rect(10, 11, 4, 10, woodDark); rect(11, 11, 2, 9, woodMid)
        rect(8, 10, 8, 3, stoneMid); hLine(9, 14, 10, stoneHi)
        // Animated flame
        val sway = if (frame == 0) 0f else 1f
        triangle(8f, 10f, 16f, 10f, 12f + sway, 2f, col(0xFFFF7A1C))
        triangle(9.5f, 10f, 14.5f, 10f, 12f + sway * 0.5f, 4.5f, goldHi)
        px(12, 8, col(0xFFFFFFFF))
        addOutline(ink)
    }.build()

    val torch1 = buildTorch(0)
    val torch2 = buildTorch(1)

    val dungeonArch: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(1, 1, 22, 23, stoneMid)
        hLine(2, 21, 1, stoneHi)
        rect(5, 5, 14, 19, ink)
        rect(6, 6, 12, 18, col(0xFF0E3D2E))
        ellipse(12f, 14f, 4.5f, 6.5f, col(0xFF34D399))
        ellipse(12f, 14f, 2.5f, 4.2f, col(0xFFB5FFDF))
        ellipse(6f, 4f, 3.5f, 2f, mossMid)
        addOutline(ink)
    }.build()

    val caveArch: PixelSprite = PixelArtCanvas(TILE_SIZE, TILE_SIZE).apply {
        rect(1, 1, 22, 23, cryCap)
        hLine(2, 21, 1, cryCapHi)
        rect(5, 5, 14, 19, col(0xFF0F1020))
        rect(6, 6, 12, 18, col(0xFF281F4A))
        diamond(12f, 14f, 5.2f, cryPurp)
        diamond(12f, 14f, 3.0f, cryCyanHi)
        addOutline(col(0xFF101222))
    }.build()
}
