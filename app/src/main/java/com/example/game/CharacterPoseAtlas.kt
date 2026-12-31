package com.example.game

import com.example.data.Facing
import com.example.data.ItemCatalog
import com.example.game.PixelArtCanvas.Companion.col

private data class ArmorPalette(
    val capHi: Int,
    val capMid: Int,
    val capDark: Int,
    val tunicHi: Int,
    val tunicMid: Int,
    val tunicDark: Int,
    val trimHi: Int,
    val trimMid: Int,
    val shieldHi: Int,
    val shieldMid: Int,
    val shieldDark: Int,
    val hasPauldrons: Boolean,
    val hasCape: Boolean,
    val capeHi: Int,
    val capeMid: Int,
    val capeDark: Int
)

object CharacterPoseAtlas {
    private val ink = col(0xFF171219)
    private val navyInk = col(0xFF131524)
    private val white = col(0xFFFFFFFF)
    private val eyeCol = col(0xFF1D1A2B)
    private val skinHi = col(0xFFFFDEC0)
    private val skinMid = col(0xFFF2BE92)
    private val skinDark = col(0xFFD29368)
    private val hairHi = col(0xFFFFE078)
    private val hairMid = col(0xFFE5AC39)
    private val hairDark = col(0xFFB57822)
    private val beltMid = col(0xFF8C532C)
    private val beltDark = col(0xFF543018)
    private val bootHi = col(0xFF965E34)
    private val bootDark = col(0xFF4F2E16)
    private val sleeve = col(0xFFF0EAD8)
    private val goldHi = col(0xFFFFEC94)
    private val goldMid = col(0xFFF4B942)

    private val paletteTunic = ArmorPalette(
        capHi = col(0xFF69E08D), capMid = col(0xFF2EA868), capDark = col(0xFF1B6E47),
        tunicHi = col(0xFF5CD888), tunicMid = col(0xFF2C9C62), tunicDark = col(0xFF1A633F),
        trimHi = goldHi, trimMid = goldMid,
        shieldHi = col(0xFFC28E59), shieldMid = col(0xFF8C5B2D), shieldDark = col(0xFF543417),
        hasPauldrons = false, hasCape = false,
        capeHi = 0, capeMid = 0, capeDark = 0
    )

    private val paletteLeather = ArmorPalette(
        capHi = col(0xFF7BE89A), capMid = col(0xFF2B9C60), capDark = col(0xFF1A613E),
        tunicHi = col(0xFFC98B5B), tunicMid = col(0xFF8F5931), tunicDark = col(0xFF57331A),
        trimHi = goldHi, trimMid = col(0xFFD69A32),
        shieldHi = col(0xFFD4E2EA), shieldMid = col(0xFF7B93A3), shieldDark = col(0xFF3E4F5C),
        hasPauldrons = true, hasCape = false,
        capeHi = 0, capeMid = 0, capeDark = 0
    )

    private val palettePlate = ArmorPalette(
        capHi = col(0xFF82E8A4), capMid = col(0xFF2C8F66), capDark = col(0xFF18523B),
        tunicHi = col(0xFFA6C4B8), tunicMid = col(0xFF597A6E), tunicDark = col(0xFF314740),
        trimHi = col(0xFFFFF1A8), trimMid = goldMid,
        shieldHi = col(0xFFA6F0FF), shieldMid = col(0xFF2B7BA8), shieldDark = col(0xFF193C59),
        hasPauldrons = true, hasCape = true,
        capeHi = col(0xFF56C987), capeMid = col(0xFF268252), capeDark = col(0xFF164F33)
    )

    private val paletteLinen = ArmorPalette(
        capHi = col(0xFF69E08D), capMid = col(0xFF2EA868), capDark = col(0xFF1B6E47),
        tunicHi = col(0xFFF5EFE0), tunicMid = col(0xFFD6CCB6), tunicDark = col(0xFFA89E8A),
        trimHi = goldHi, trimMid = beltMid,
        shieldHi = col(0xFFC28E59), shieldMid = col(0xFF8C5B2D), shieldDark = col(0xFF543417),
        hasPauldrons = false, hasCape = false,
        capeHi = 0, capeMid = 0, capeDark = 0
    )

    private fun tierForArmor(armorId: String?): Int = when (armorId) {
        ItemCatalog.FOREST_PLATE -> 2
        ItemCatalog.LEATHER_MAIL -> 1
        ItemCatalog.TRAVELER_TUNIC -> 0
        else -> 3
    }

    private fun paletteForTier(tier: Int): ArmorPalette = when (tier) {
        2 -> palettePlate
        1 -> paletteLeather
        0 -> paletteTunic
        else -> paletteLinen
    }

    private data class HeroKey(val tier: Int, val facing: Facing, val pose: HeroPose, val frame: Int)
    private val heroCache = mutableMapOf<HeroKey, PixelSprite>()

    fun getHeroSprite(
        armorId: String?,
        facing: Facing,
        pose: HeroPose,
        frame: Int
    ): PixelSprite {
        val tier = tierForArmor(armorId)
        val normFrame = when (pose) {
            HeroPose.WALK -> frame % 3
            HeroPose.IDLE -> frame % 2
            else -> 0
        }
        val key = HeroKey(tier, facing, pose, normFrame)
        heroCache[key]?.let { return it }
        val pal = paletteForTier(tier)
        val spr = when (facing) {
            Facing.DOWN -> buildHeroDown(pal, pose, normFrame)
            Facing.UP -> buildHeroUp(pal, pose, normFrame)
            Facing.RIGHT -> buildHeroRight(pal, pose, normFrame)
            Facing.LEFT -> buildHeroRight(pal, pose, normFrame).flippedX()
        }
        heroCache[key] = spr
        return spr
    }

    private fun drawShieldFront(canvas: PixelArtCanvas, pal: ArmorPalette, cx: Int, cy: Int) {
        canvas.shadedEllipse(cx.toFloat(), cy.toFloat(), 3.6f, 4.4f, pal.shieldHi, pal.shieldMid, pal.shieldDark)
        canvas.rect(cx - 2, cy - 3, 4, 1, pal.trimHi)
        canvas.rect(cx - 1, cy - 1, 2, 3, pal.trimMid)
        canvas.px(cx, cy - 1, pal.trimHi)
    }

    private fun buildHeroDown(p: ArmorPalette, pose: HeroPose, frame: Int): PixelSprite = PixelArtCanvas(24, 24).apply {
        val bob = when {
            pose == HeroPose.BLOCK || pose == HeroPose.DASH -> 1
            pose == HeroPose.WALK && frame == 1 -> -1
            pose == HeroPose.IDLE && frame == 1 -> -1
            else -> 0
        }
        val leanY = if (pose == HeroPose.ATTACK || pose == HeroPose.SPIN) 1 else 0
        val headY = bob + leanY

        // Optional flowing cape behind torso
        if (p.hasCape) {
            val flare = if (pose == HeroPose.SPIN || pose == HeroPose.DASH) 2 else if (pose == HeroPose.WALK && frame != 0) 1 else 0
            triangle(6f - flare, 19f, 18f + flare, 19f, 12f, 9f + headY, p.capeDark)
            rect(6 - flare, 12 + headY, 12 + flare * 2, 6, p.capeMid)
            rect(6, 12 + headY, 2, 5, p.capeHi)
        }

        // Boots (3-frame walk stride)
        when {
            pose == HeroPose.WALK && frame == 1 -> {
                rect(7, 18, 3, 3, bootDark); rect(7, 18, 2, 2, bootHi)
                rect(14, 19, 3, 3, bootDark); rect(14, 19, 2, 2, bootHi)
            }
            pose == HeroPose.WALK && frame == 2 -> {
                rect(8, 19, 3, 3, bootDark); rect(8, 19, 2, 2, bootHi)
                rect(13, 18, 3, 3, bootDark); rect(13, 18, 2, 2, bootHi)
            }
            pose == HeroPose.ATTACK -> {
                rect(6, 19, 4, 3, bootDark); rect(7, 19, 2, 2, bootHi)
                rect(14, 19, 4, 3, bootDark); rect(15, 19, 2, 2, bootHi)
            }
            else -> {
                rect(8, 19, 3, 3, bootDark); rect(8, 19, 2, 2, bootHi)
                rect(13, 19, 3, 3, bootDark); rect(13, 19, 2, 2, bootHi)
            }
        }

        // Tunic skirt / armor greaves
        rect(7, 15 + headY, 10, 4, p.tunicDark)
        rect(8, 14 + headY, 8, 4, p.tunicMid)
        rect(8, 14 + headY, 3, 3, p.tunicHi)
        // Belt & buckle
        rect(7, 14 + headY, 10, 2, beltDark)
        rect(8, 14 + headY, 8, 1, beltMid)
        rect(11, 14 + headY, 2, 2, p.trimMid)
        px(11, 14 + headY, p.trimHi)

        // Arms based on pose
        when (pose) {
            HeroPose.CAST -> {
                rect(4, 7 + headY, 3, 5, sleeve)
                rect(4, 6 + headY, 2, 2, col(0xFF9EE7FF))
                rect(17, 7 + headY, 3, 5, sleeve)
                rect(18, 6 + headY, 2, 2, col(0xFF9EE7FF))
            }
            HeroPose.ATTACK -> {
                rect(4, 11 + headY, 3, 4, sleeve)
                rect(17, 13 + headY, 4, 3, sleeve)
                rect(19, 14 + headY, 2, 2, skinMid)
            }
            HeroPose.HURT -> {
                rect(4, 9 + headY, 3, 4, sleeve)
                rect(17, 9 + headY, 3, 4, sleeve)
            }
            else -> {
                rect(5, 11 + headY, 3, 4, sleeve)
                rect(5, 14 + headY, 2, 2, skinMid)
                rect(16, 11 + headY, 3, 4, sleeve)
                rect(17, 14 + headY, 2, 2, skinMid)
            }
        }

        // Torso
        rect(7, 10 + headY, 10, 5, p.tunicMid)
        rect(8, 10 + headY, 4, 4, p.tunicHi)
        rect(14, 11 + headY, 3, 3, p.tunicDark)
        if (p.hasPauldrons) {
            ellipse(6.5f, 11f + headY, 2.3f, 2.0f, p.tunicHi)
            ellipse(17.5f, 11f + headY, 2.3f, 2.0f, p.tunicDark)
            px(6, 10 + headY, p.trimHi); px(17, 10 + headY, p.trimMid)
        }

        // Held shield forward when blocking
        if (pose == HeroPose.BLOCK) {
            drawShieldFront(this, p, 12, 14 + headY)
        }

        // Hood tail
        val tailShift = if (pose == HeroPose.DASH) -2 else 0
        triangle(12f, 2f + headY, 19f + tailShift, 5f + headY, 15f, 8f + headY, p.capDark)

        // Face
        shadedEllipse(12f, 8.6f + headY, 4.8f, 3.8f, skinHi, skinMid, skinDark)
        px(6, 8 + headY, skinMid); px(17, 8 + headY, skinDark)
        if (pose == HeroPose.HURT) {
            hLine(9, 10, 8 + headY, eyeCol)
            hLine(13, 14, 8 + headY, eyeCol)
            px(12, 10 + headY, col(0xFF9E4444))
        } else {
            rect(9, 8 + headY, 2, 2, eyeCol); px(9, 8 + headY, white)
            rect(13, 8 + headY, 2, 2, eyeCol); px(13, 8 + headY, white)
        }

        // Hair & hero cap
        rect(7, 5 + headY, 10, 2, hairMid)
        hLine(8, 14, 5 + headY, hairHi)
        px(7, 7 + headY, hairDark); px(16, 7 + headY, hairDark)
        shadedEllipse(11.8f, 4.2f + headY, 5.4f, 2.7f, p.capHi, p.capMid, p.capDark)
        hLine(7, 16, 5 + headY, p.capHi)
        hLine(8, 15, 6 + headY, p.trimMid)
        addOutline(ink)
    }.build()

    private fun buildHeroUp(p: ArmorPalette, pose: HeroPose, frame: Int): PixelSprite = PixelArtCanvas(24, 24).apply {
        val bob = when {
            pose == HeroPose.BLOCK || pose == HeroPose.DASH -> 1
            pose == HeroPose.WALK && frame == 1 -> -1
            pose == HeroPose.IDLE && frame == 1 -> -1
            else -> 0
        }
        val headY = bob + (if (pose == HeroPose.ATTACK) -1 else 0)
        when {
            pose == HeroPose.WALK && frame == 1 -> {
                rect(7, 19, 3, 3, bootDark); rect(14, 18, 3, 3, bootDark)
            }
            pose == HeroPose.WALK && frame == 2 -> {
                rect(8, 18, 3, 3, bootDark); rect(13, 19, 3, 3, bootDark)
            }
            else -> {
                rect(8, 19, 3, 3, bootDark); rect(13, 19, 3, 3, bootDark)
            }
        }
        rect(7, 15 + headY, 10, 4, p.tunicDark)
        rect(8, 14 + headY, 8, 4, p.tunicMid)
        rect(7, 14 + headY, 10, 2, beltDark)
        rect(8, 14 + headY, 8, 1, beltMid)
        if (pose == HeroPose.CAST) {
            rect(4, 7 + headY, 3, 5, sleeve); rect(4, 6 + headY, 2, 2, col(0xFF9EE7FF))
            rect(17, 7 + headY, 3, 5, sleeve); rect(18, 6 + headY, 2, 2, col(0xFF9EE7FF))
        } else {
            rect(5, 11 + headY, 3, 4, sleeve)
            rect(16, 11 + headY, 3, 4, sleeve)
        }
        rect(7, 10 + headY, 10, 5, p.tunicMid)
        rect(8, 10 + headY, 4, 4, p.tunicHi)
        if (p.hasCape) {
            rect(7, 11 + headY, 10, 8, p.capeMid)
            rect(8, 11 + headY, 3, 7, p.capeHi)
            rect(14, 12 + headY, 3, 7, p.capeDark)
        }
        if (p.hasPauldrons) {
            ellipse(6.5f, 11f + headY, 2.3f, 2.0f, p.tunicHi)
            ellipse(17.5f, 11f + headY, 2.3f, 2.0f, p.tunicDark)
        }
        // Tier-matched back shield
        drawShieldFront(this, p, 12, 13 + headY)

        shadedEllipse(12f, 8.6f + headY, 4.8f, 3.8f, hairHi, hairMid, hairDark)
        px(6, 8 + headY, skinMid); px(17, 8 + headY, skinMid)
        shadedEllipse(12f, 4.8f + headY, 5.6f, 3.0f, p.capHi, p.capMid, p.capDark)
        triangle(9f, 5f + headY, 15f, 5f + headY, 12f, 10f + headY, p.capMid)
        triangle(10f, 5f + headY, 13f, 5f + headY, 12f, 9f + headY, p.capHi)
        addOutline(ink)
    }.build()

    private fun buildHeroRight(p: ArmorPalette, pose: HeroPose, frame: Int): PixelSprite = PixelArtCanvas(24, 24).apply {
        val bob = when {
            pose == HeroPose.BLOCK || pose == HeroPose.DASH -> 1
            pose == HeroPose.WALK && frame == 1 -> -1
            pose == HeroPose.IDLE && frame == 1 -> -1
            else -> 0
        }
        val leanX = when (pose) {
            HeroPose.ATTACK, HeroPose.DASH -> 1
            HeroPose.HURT -> -1
            else -> 0
        }
        val headY = bob

        if (p.hasCape) {
            val flare = if (pose == HeroPose.DASH || pose == HeroPose.ATTACK) 4 else 2
            triangle(9f + leanX, 11f + headY, (4 - flare).toFloat(), 19f, 10f + leanX, 19f, p.capeMid)
            line(8 + leanX, 11 + headY, 4 - flare, 18, p.capeHi, 1)
        }

        when {
            pose == HeroPose.WALK && frame == 1 -> {
                rect(6, 18, 4, 3, bootDark)
                rect(13, 19, 4, 3, bootDark); rect(14, 19, 2, 2, bootHi)
            }
            pose == HeroPose.WALK && frame == 2 -> {
                rect(8, 19, 4, 3, bootDark)
                rect(12, 18, 4, 3, bootDark); rect(13, 18, 2, 2, bootHi)
            }
            pose == HeroPose.ATTACK || pose == HeroPose.DASH -> {
                rect(5, 19, 4, 3, bootDark)
                rect(14, 18, 4, 3, bootDark); rect(15, 18, 2, 2, bootHi)
            }
            else -> {
                rect(8, 19, 3, 3, bootDark)
                rect(12, 19, 4, 3, bootDark); rect(13, 19, 2, 2, bootHi)
            }
        }

        rect(8 + leanX, 15 + headY, 8, 4, p.tunicDark)
        rect(9 + leanX, 14 + headY, 6, 4, p.tunicMid)
        rect(8 + leanX, 14 + headY, 8, 2, beltDark)
        px(13 + leanX, 14 + headY, p.trimHi)
        rect(8 + leanX, 10 + headY, 8, 5, p.tunicMid)
        rect(9 + leanX, 10 + headY, 4, 4, p.tunicHi)
        if (p.hasPauldrons) {
            ellipse(11.5f + leanX, 11f + headY, 2.5f, 2.1f, p.tunicHi)
            px(11 + leanX, 10 + headY, p.trimHi)
        }

        when (pose) {
            HeroPose.ATTACK -> {
                rect(13 + leanX, 12 + headY, 5, 3, sleeve)
                rect(17 + leanX, 12 + headY, 2, 2, skinMid)
            }
            HeroPose.CAST -> {
                rect(13 + leanX, 9 + headY, 5, 3, sleeve)
                rect(18 + leanX, 8 + headY, 2, 3, col(0xFF9EE7FF))
            }
            HeroPose.BLOCK -> {
                drawShieldFront(this, p, 17 + leanX, 13 + headY)
            }
            else -> {
                val swing = if (pose == HeroPose.WALK && frame == 1) 1 else if (pose == HeroPose.WALK && frame == 2) -1 else 0
                rect(11 + leanX + swing, 12 + headY, 4, 3, sleeve)
                rect(14 + leanX + swing, 13 + headY, 2, 2, skinMid)
            }
        }

        val tailStretch = if (pose == HeroPose.DASH) -2 else 0
        triangle(10f + leanX, 3f + headY, (3 + tailStretch).toFloat(), 7f + headY, 9f + leanX, 8f + headY, p.capDark)
        triangle(10f + leanX, 3f + headY, (5 + tailStretch).toFloat(), 6f + headY, 10f + leanX, 6f + headY, p.capMid)

        shadedEllipse(12.2f + leanX, 8.6f + headY, 4.4f, 3.8f, skinHi, skinMid, skinDark)
        if (pose == HeroPose.HURT) {
            hLine(13 + leanX, 14 + leanX, 8 + headY, eyeCol)
        } else {
            rect(13 + leanX, 8 + headY, 2, 2, eyeCol); px(14 + leanX, 8 + headY, white)
        }
        rect(8 + leanX, 5 + headY, 6, 4, hairMid)
        rect(9 + leanX, 5 + headY, 4, 2, hairHi)
        shadedEllipse(11.6f + leanX, 4.3f + headY, 5.2f, 2.5f, p.capHi, p.capMid, p.capDark)
        hLine(8 + leanX, 16 + leanX, 5 + headY, p.trimMid)
        addOutline(ink)
    }.build()

    // Expressive enemy attack / wind-up / boss enraged sprites
    val goblinAttack: PixelSprite = PixelArtCanvas(24, 24).apply {
        val hi = col(0xFF9DF08A); val mid = col(0xFF42964B); val dark = col(0xFF255930)
        rect(6, 19, 4, 3, dark); rect(14, 19, 4, 3, dark)
        rect(8, 13, 8, 6, beltMid); rect(9, 14, 6, 3, beltDark)
        // Club swung down fiercely
        rect(17, 11, 5, 3, beltMid); rect(19, 13, 4, 5, beltDark); px(22, 16, white)
        triangle(7f, 7f, 2f, 5f, 6f, 10f, mid)
        triangle(17f, 7f, 22f, 5f, 18f, 10f, dark)
        shadedEllipse(12f, 9f, 4.9f, 3.9f, hi, mid, dark)
        rect(9, 8, 2, 2, col(0xFFFF5252)); rect(13, 8, 2, 2, col(0xFFFF5252))
        hLine(10, 14, 11, ink); px(10, 11, white); px(14, 11, white)
        addOutline(ink)
    }.build()

    val skeletonAttack: PixelSprite = PixelArtCanvas(24, 24).apply {
        val bHi = col(0xFFFFFAED); val bMid = col(0xFFE0D5BC); val bDark = col(0xFF9E947E)
        rect(8, 17, 2, 5, bMid); rect(14, 17, 2, 5, bMid)
        rect(8, 12, 8, 5, bDark); hLine(9, 14, 12, bHi); hLine(9, 14, 14, bMid)
        // Sword lunged wide horizontally
        rect(16, 11, 7, 2, col(0xFFE8F4FA)); px(22, 11, white)
        rect(16, 10, 1, 4, goldMid)
        shadedEllipse(6f, 12f, 2.8f, 3.8f, col(0xFF7B8E99), col(0xFF475359), col(0xFF282F33))
        shadedEllipse(12f, 8f, 4.4f, 4.0f, bHi, bMid, bDark)
        rect(9, 7, 2, 2, ink); rect(13, 7, 2, 2, ink)
        px(10, 8, col(0xFFFF6B7D)); px(13, 8, col(0xFFFF6B7D))
        addOutline(ink)
    }.build()

    val slimeJump: PixelSprite = PixelArtCanvas(24, 24).apply {
        val hi = col(0xFFB5FFCC); val mid = col(0xFF2CC96D); val dark = col(0xFF147843)
        shadedEllipse(12f, 11f, 6.4f, 8.2f, hi, mid, dark)
        ellipse(9.5f, 7.5f, 2.2f, 1.2f, white)
        rect(9, 10, 2, 3, ink); px(9, 10, white)
        rect(13, 10, 2, 3, ink); px(13, 10, white)
        addOutline(ink)
    }.build()

    val golemEnraged: PixelSprite = PixelArtCanvas(48, 48).apply {
        val sHi = col(0xFFA88989); val sMid = col(0xFF6B4D4D); val sDark = col(0xFF3A2626)
        val mossMid = col(0xFFB54B24); val runeHi = col(0xFFFFB703); val runeMid = col(0xFFE84855)
        rect(13, 35, 9, 9, sDark); rect(14, 35, 6, 7, sMid)
        rect(26, 35, 9, 9, sDark); rect(27, 35, 6, 7, sMid)
        shadedEllipse(7f, 22f, 6.2f, 7.4f, sHi, sMid, sDark)
        shadedEllipse(41f, 22f, 6.2f, 7.4f, sHi, sMid, sDark)
        shadedEllipse(24f, 24f, 13.8f, 13.0f, sHi, sMid, sDark)
        shadedEllipse(14f, 16f, 6.4f, 5.4f, sHi, sMid, sDark)
        shadedEllipse(34f, 16f, 6.4f, 5.4f, sHi, sMid, sDark)
        ellipse(24f, 12f, 13f, 4.8f, mossMid)
        diamond(24f, 25f, 5.8f, col(0xFF47121A))
        diamond(24f, 25f, 4.2f, runeMid)
        diamond(24f, 25f, 2.2f, runeHi)
        rect(17, 13, 14, 9, sDark); rect(18, 14, 12, 7, sMid)
        rect(20, 17, 3, 2, runeHi); rect(25, 17, 3, 2, runeHi)
        addOutline(ink)
    }.build()

    val wardenEnraged: PixelSprite = PixelArtCanvas(48, 48).apply {
        val aHi = col(0xFFD693B5); val aMid = col(0xFF7D3E6B); val aDark = col(0xFF3E1B36)
        val pHi = col(0xFFFFD6EB); val pMid = col(0xFFFF4D8D); val cHi = col(0xFFFFE585)
        triangle(24f, 1f, 18f, 10f, 30f, 10f, pHi)
        triangle(12f, 5f, 9f, 14f, 17f, 13f, pMid)
        triangle(36f, 5f, 39f, 14f, 31f, 13f, pMid)
        diamond(6f, 24f, 6.2f, pMid); diamond(6f, 24f, 3.4f, cHi)
        diamond(42f, 24f, 6.2f, pMid); diamond(42f, 24f, 3.4f, cHi)
        triangle(14f, 24f, 34f, 24f, 24f, 45f, aDark)
        triangle(17f, 24f, 31f, 24f, 24f, 42f, aMid)
        shadedEllipse(14f, 18f, 6.2f, 5.0f, aHi, aMid, aDark)
        shadedEllipse(34f, 18f, 6.2f, 5.0f, aHi, aMid, aDark)
        shadedEllipse(24f, 21f, 10.8f, 9.8f, aHi, aMid, aDark)
        diamond(24f, 20f, 6.5f, pMid); diamond(24f, 20f, 4.4f, cHi); diamond(24f, 20f, 2.2f, white)
        rect(23, 18, 2, 4, navyInk)
        hLine(17, 31, 28, goldHi)
        addOutline(navyInk)
    }.build()

    // 14x14 crisp retro pixel emote bubbles
    private fun buildEmoteBubble(drawSymbol: PixelArtCanvas.() -> Unit): PixelSprite = PixelArtCanvas(14, 14).apply {
        rect(2, 1, 10, 9, white)
        rect(1, 2, 12, 7, white)
        triangle(6f, 10f, 9f, 10f, 7f, 12f, white)
        drawSymbol()
        addOutline(ink)
    }.build()

    val emoteAlert = buildEmoteBubble {
        rect(6, 2, 2, 4, col(0xFFE84855))
        px(6, 2, col(0xFFFFB703))
        rect(6, 7, 2, 2, col(0xFFE84855))
    }

    val emoteConfused = buildEmoteBubble {
        val c = col(0xFF2B6CB0)
        hLine(5, 8, 2, c); rect(8, 3, 1, 2, c); rect(6, 5, 2, 1, c)
        rect(6, 7, 2, 2, c)
    }

    val emoteStunned: PixelSprite = PixelArtCanvas(14, 14).apply {
        diamond(4f, 6f, 2.2f, goldHi); diamond(4f, 6f, 1.0f, white)
        diamond(10f, 5f, 2.2f, goldMid); diamond(10f, 5f, 1.0f, white)
        diamond(7f, 10f, 1.8f, goldHi)
        addOutline(ink)
    }.build()

    val emoteAngry = buildEmoteBubble {
        val r = col(0xFFE84855)
        hLine(4, 6, 4, r); vLine(6, 2, 4, r)
        hLine(8, 10, 4, r); vLine(8, 2, 4, r)
        hLine(4, 6, 6, r); vLine(6, 6, 8, r)
        hLine(8, 10, 6, r); vLine(8, 6, 8, r)
    }

    val emoteHappy = buildEmoteBubble {
        val r = col(0xFFE84855)
        ellipse(5.5f, 4.5f, 1.6f, 1.6f, r)
        ellipse(8.5f, 4.5f, 1.6f, 1.6f, r)
        triangle(4f, 5f, 10f, 5f, 7f, 8.5f, r)
        px(5, 4, white)
    }

    val emoteSparkle: PixelSprite = PixelArtCanvas(14, 14).apply {
        diamond(7f, 7f, 4.5f, goldHi)
        diamond(7f, 7f, 2.5f, white)
        addOutline(ink)
    }.build()

    fun getEmote(kind: EmoteKind): PixelSprite = when (kind) {
        EmoteKind.ALERT -> emoteAlert
        EmoteKind.CONFUSED -> emoteConfused
        EmoteKind.STUNNED -> emoteStunned
        EmoteKind.ANGRY -> emoteAngry
        EmoteKind.HAPPY -> emoteHappy
        EmoteKind.SPARKLE -> emoteSparkle
    }
}
