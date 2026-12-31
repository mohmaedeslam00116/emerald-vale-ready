package com.example.game

import android.graphics.Bitmap
import com.example.game.PixelArtCanvas.Companion.col

object HighResEntityAtlas {
    private val ink = col(0xFF171219)
    private val navyInk = col(0xFF131524)

    // Classic 16-bit Zelda hue-shifted palettes
    private val capHi = col(0xFF69E08D)
    private val capMid = col(0xFF2EA868)
    private val capDark = col(0xFF1B6E47)
    private val hairHi = col(0xFFFFE078)
    private val hairMid = col(0xFFE5AC39)
    private val hairDark = col(0xFFB57822)
    private val skinHi = col(0xFFFFDEC0)
    private val skinMid = col(0xFFF2BE92)
    private val skinDark = col(0xFFD29368)
    private val beltMid = col(0xFF8C532C)
    private val beltDark = col(0xFF543018)
    private val goldHi = col(0xFFFFEC94)
    private val goldMid = col(0xFFF4B942)
    private val bootHi = col(0xFF965E34)
    private val bootDark = col(0xFF4F2E16)
    private val tunicHi = col(0xFF5CD888)
    private val tunicMid = col(0xFF2C9C62)
    private val tunicDark = col(0xFF1A633F)
    private val sleeve = col(0xFFF0EAD8)
    private val eyeCol = col(0xFF1D1A2B)
    private val white = col(0xFFFFFFFF)

    private fun buildHeroDown(step: Int): PixelSprite = PixelArtCanvas(24, 24).apply {
        val bob = if (step == 1) -1 else 0
        // Boots (stride offset)
        if (step == 0) {
            rect(8, 19, 3, 3, bootDark)
            rect(8, 19, 2, 2, bootHi)
            rect(13, 19, 3, 3, bootDark)
            rect(13, 19, 2, 2, bootHi)
        } else {
            rect(7, 18, 3, 3, bootDark)
            rect(7, 18, 2, 2, bootHi)
            rect(14, 19, 3, 3, bootDark)
            rect(14, 19, 2, 2, bootHi)
        }
        // Tunic skirt
        rect(7, 15 + bob, 10, 4, tunicDark)
        rect(8, 14 + bob, 8, 4, tunicMid)
        rect(8, 14 + bob, 3, 3, tunicHi)
        // Belt & gold buckle
        rect(7, 14 + bob, 10, 2, beltDark)
        rect(8, 14 + bob, 8, 1, beltMid)
        rect(11, 14 + bob, 2, 2, goldMid)
        px(11, 14 + bob, goldHi)
        // Arms & hands
        rect(5, 11 + bob, 3, 4, sleeve)
        rect(5, 14 + bob, 2, 2, skinMid)
        rect(16, 11 + bob, 3, 4, sleeve)
        rect(17, 14 + bob, 2, 2, skinMid)
        // Torso
        rect(7, 10 + bob, 10, 5, tunicMid)
        rect(8, 10 + bob, 4, 4, tunicHi)
        rect(14, 11 + bob, 3, 3, tunicDark)
        // Pointed hero hood tail behind head
        triangle(12f, 2f + bob, 19f, 5f + bob, 15f, 8f + bob, capDark)
        // Face
        shadedEllipse(12f, 8.6f + bob, 4.8f, 3.8f, skinHi, skinMid, skinDark)
        // Ears
        px(6, 8 + bob, skinMid)
        px(17, 8 + bob, skinDark)
        // Eyes with crisp glint
        rect(9, 8 + bob, 2, 2, eyeCol)
        px(9, 8 + bob, white)
        rect(13, 8 + bob, 2, 2, eyeCol)
        px(13, 8 + bob, white)
        // Hair bangs
        rect(7, 5 + bob, 10, 2, hairMid)
        hLine(8, 14, 5 + bob, hairHi)
        px(7, 7 + bob, hairDark)
        px(16, 7 + bob, hairDark)
        // Classic curved hero cap
        shadedEllipse(11.8f, 4.2f + bob, 5.4f, 2.7f, capHi, capMid, capDark)
        hLine(7, 16, 5 + bob, capHi)
        hLine(8, 15, 6 + bob, goldMid)
        addOutline(ink)
    }.build()

    private fun buildHeroUp(step: Int): PixelSprite = PixelArtCanvas(24, 24).apply {
        val bob = if (step == 1) -1 else 0
        if (step == 0) {
            rect(8, 19, 3, 3, bootDark)
            rect(13, 19, 3, 3, bootDark)
        } else {
            rect(7, 19, 3, 3, bootDark)
            rect(14, 18, 3, 3, bootDark)
        }
        // Tunic back
        rect(7, 15 + bob, 10, 4, tunicDark)
        rect(8, 14 + bob, 8, 4, tunicMid)
        rect(7, 14 + bob, 10, 2, beltDark)
        rect(8, 14 + bob, 8, 1, beltMid)
        rect(5, 11 + bob, 3, 4, sleeve)
        rect(16, 11 + bob, 3, 4, sleeve)
        rect(7, 10 + bob, 10, 5, tunicMid)
        rect(8, 10 + bob, 4, 4, tunicHi)
        // Subtle shield strapped on back
        shadedEllipse(12f, 13f + bob, 3.2f, 3.4f, col(0xFF9DE2FF), col(0xFF3A72B0), col(0xFF203E66))
        px(12, 13 + bob, goldHi)
        px(11, 13 + bob, goldMid)
        px(13, 13 + bob, goldMid)
        // Hair & ears from behind
        shadedEllipse(12f, 8.6f + bob, 4.8f, 3.8f, hairHi, hairMid, hairDark)
        px(6, 8 + bob, skinMid)
        px(17, 8 + bob, skinMid)
        // Cap back drooping downward
        shadedEllipse(12f, 4.8f + bob, 5.6f, 3.0f, capHi, capMid, capDark)
        triangle(9f, 5f + bob, 15f, 5f + bob, 12f, 10f + bob, capMid)
        triangle(10f, 5f + bob, 13f, 5f + bob, 12f, 9f + bob, capHi)
        addOutline(ink)
    }.build()

    private fun buildHeroRight(step: Int): PixelSprite = PixelArtCanvas(24, 24).apply {
        val bob = if (step == 1) -1 else 0
        if (step == 0) {
            rect(8, 19, 3, 3, bootDark)
            rect(12, 19, 4, 3, bootDark)
            rect(13, 19, 2, 2, bootHi)
        } else {
            rect(6, 18, 4, 3, bootDark)
            rect(13, 19, 4, 3, bootDark)
            rect(14, 19, 2, 2, bootHi)
        }
        // Tunic body
        rect(8, 15 + bob, 8, 4, tunicDark)
        rect(9, 14 + bob, 6, 4, tunicMid)
        rect(8, 14 + bob, 8, 2, beltDark)
        px(13, 14 + bob, goldHi)
        rect(8, 10 + bob, 8, 5, tunicMid)
        rect(9, 10 + bob, 4, 4, tunicHi)
        // Front sleeve & hand
        rect(11 + step, 12 + bob, 4, 3, sleeve)
        rect(14 + step, 13 + bob, 2, 2, skinMid)
        // Long pointed cap tail streaming left
        triangle(10f, 3f + bob, 3f, 7f + bob, 9f, 8f + bob, capDark)
        triangle(10f, 3f + bob, 5f, 6f + bob, 10f, 6f + bob, capMid)
        // Side head
        shadedEllipse(12.2f, 8.6f + bob, 4.4f, 3.8f, skinHi, skinMid, skinDark)
        // Eye facing right
        rect(13, 8 + bob, 2, 2, eyeCol)
        px(14, 8 + bob, white)
        // Side hair
        rect(8, 5 + bob, 6, 4, hairMid)
        rect(9, 5 + bob, 4, 2, hairHi)
        // Cap dome
        shadedEllipse(11.6f, 4.3f + bob, 5.2f, 2.5f, capHi, capMid, capDark)
        hLine(8, 16, 5 + bob, goldMid)
        addOutline(ink)
    }.build()

    val heroDown1 = buildHeroDown(0)
    val heroDown2 = buildHeroDown(1)
    val heroUp1 = buildHeroUp(0)
    val heroUp2 = buildHeroUp(1)
    val heroRight1 = buildHeroRight(0)
    val heroRight2 = buildHeroRight(1)
    val heroLeft1 = heroRight1.flippedX()
    val heroLeft2 = heroRight2.flippedX()
    val heroFlash = heroDown1.flashWhite()

    val elderNpc: PixelSprite = PixelArtCanvas(24, 24).apply {
        val robeHi = col(0xFF608FD4)
        val robeMid = col(0xFF39619E)
        val robeDark = col(0xFF223C66)
        val beardHi = col(0xFFFFFFFF)
        val beardMid = col(0xFFDCE2E8)
        // Wooden staff
        rect(18, 5, 2, 16, col(0xFF7D502D))
        rect(17, 4, 4, 2, goldMid)
        px(18, 4, goldHi)
        // Flowing robe
        triangle(12f, 9f, 5f, 21f, 19f, 21f, robeMid)
        rect(7, 11, 10, 10, robeMid)
        rect(8, 11, 3, 10, robeHi)
        rect(14, 12, 3, 9, robeDark)
        rect(11, 11, 2, 10, goldMid)
        // Head & wise white beard
        shadedEllipse(12f, 7.6f, 4.3f, 3.6f, skinHi, skinMid, skinDark)
        rect(9, 7, 2, 1, eyeCol)
        rect(13, 7, 2, 1, eyeCol)
        triangle(8f, 8f, 16f, 8f, 12f, 15f, beardMid)
        rect(9, 9, 6, 3, beardHi)
        // Pointed wizard cap
        triangle(12f, 1f, 6f, 6f, 18f, 6f, robeMid)
        hLine(7, 17, 5, goldMid)
        addOutline(ink)
    }.build()

    val smithNpc: PixelSprite = PixelArtCanvas(24, 24).apply {
        val apronMid = col(0xFF8C532C)
        val apronDark = col(0xFF543018)
        val band = col(0xFFC94444)
        val steel = col(0xFFB5C4CC)
        val steelHi = col(0xFFE6F0F5)
        // Boots & apron
        rect(8, 19, 3, 3, bootDark)
        rect(13, 19, 3, 3, bootDark)
        rect(6, 10, 12, 10, col(0xFF424D52))
        rect(7, 11, 10, 9, apronMid)
        rect(13, 12, 4, 8, apronDark)
        rect(7, 14, 10, 2, col(0xFF3B2416))
        px(11, 14, goldHi)
        // Beefy arms + hammer
        rect(4, 11, 3, 5, skinMid)
        rect(17, 10, 3, 5, skinMid)
        rect(18, 4, 2, 10, beltMid)
        rect(16, 3, 5, 4, steel)
        rect(16, 3, 4, 1, steelHi)
        // Head & bandana
        shadedEllipse(11.5f, 7.8f, 4.4f, 3.6f, skinHi, skinMid, skinDark)
        rect(9, 7, 2, 1, eyeCol)
        rect(13, 7, 2, 1, eyeCol)
        rect(8, 9, 7, 3, col(0xFF593822))
        rect(7, 4, 10, 3, band)
        hLine(8, 15, 4, col(0xFFE86F66))
        addOutline(ink)
    }.build()

    // Enemies (24x24)
    private fun buildSlime(alt: Boolean): PixelSprite = PixelArtCanvas(24, 24).apply {
        val hi = col(0xFF8EF7B2)
        val mid = col(0xFF2CC96D)
        val dark = col(0xFF147843)
        val rx = if (alt) 8.6f else 7.4f
        val ry = if (alt) 5.6f else 7.0f
        val cy = if (alt) 15.6f else 14.4f
        shadedEllipse(12f, cy, rx, ry, hi, mid, dark)
        // Base rim shadow
        rect(6, (cy + ry - 2).toInt(), 12, 2, dark)
        // Glossy specular highlight arc
        ellipse(9f, cy - ry * 0.45f, 2.5f, 1.3f, white)
        px(7, (cy - ry * 0.25f).toInt(), hi)
        // Cute fierce eyes
        rect(9, (cy).toInt(), 2, 3, ink)
        px(9, (cy).toInt(), white)
        rect(13, (cy).toInt(), 2, 3, ink)
        px(13, (cy).toInt(), white)
        addOutline(ink)
    }.build()

    val slime1 = buildSlime(false)
    val slime2 = buildSlime(true)
    val slimeFlash = slime1.flashWhite()

    private fun buildGoblin(alt: Boolean): PixelSprite = PixelArtCanvas(24, 24).apply {
        val hi = col(0xFF85D975)
        val mid = col(0xFF42964B)
        val dark = col(0xFF255930)
        val bob = if (alt) -1 else 0
        // Feet
        rect(8, 19, 3, 3, dark)
        rect(13, 19 - (if (alt) 1 else 0), 3, 3, dark)
        // Loincloth body
        rect(8, 12 + bob, 8, 7, beltMid)
        rect(9, 13 + bob, 6, 4, beltDark)
        rect(8, 11 + bob, 8, 3, mid)
        // Wooden club held high
        rect(17, 6 + bob, 3, 9, beltMid)
        rect(16, 4 + bob, 4, 4, beltDark)
        px(16, 4 + bob, white)
        px(19, 6 + bob, white)
        // Pointed ears
        triangle(7f, 6f + bob, 2f, 4f + bob, 6f, 9f + bob, mid)
        triangle(17f, 6f + bob, 22f, 4f + bob, 18f, 9f + bob, dark)
        // Head
        shadedEllipse(12f, 8.2f + bob, 4.8f, 3.8f, hi, mid, dark)
        // Glowing amber eyes
        rect(9, 7 + bob, 2, 2, col(0xFFFFD54F))
        rect(13, 7 + bob, 2, 2, col(0xFFFFD54F))
        px(10, 8 + bob, ink)
        px(13, 8 + bob, ink)
        // Snout & tusk
        hLine(10, 14, 10 + bob, dark)
        px(10, 10 + bob, white)
        px(14, 10 + bob, white)
        addOutline(ink)
    }.build()

    val goblin1 = buildGoblin(false)
    val goblin2 = buildGoblin(true)
    val goblinFlash = goblin1.flashWhite()

    private fun buildBat(alt: Boolean): PixelSprite = PixelArtCanvas(24, 24).apply {
        val wHi = col(0xFF8360A8)
        val wMid = col(0xFF533970)
        val wDark = col(0xFF322147)
        val wy = if (alt) 13f else 7f
        // Scalloped wings
        triangle(11f, 11f, 2f, wy, 4f, 15f, wMid)
        triangle(13f, 11f, 22f, wy, 20f, 15f, wMid)
        triangle(11f, 11f, 4f, wy + 1f, 7f, 15f, wHi)
        triangle(13f, 11f, 20f, wy + 1f, 17f, 15f, wDark)
        // Round fuzzy body
        shadedEllipse(12f, 11.5f, 4.0f, 4.2f, wHi, wMid, wDark)
        // Ears
        triangle(9f, 8f, 9f, 4f, 11f, 8f, wMid)
        triangle(15f, 8f, 15f, 4f, 13f, 8f, wDark)
        // Glowing crimson eyes & fangs
        px(10, 10, col(0xFFFF5E6E))
        px(14, 10, col(0xFFFF5E6E))
        px(10, 12, white)
        px(14, 12, white)
        addOutline(navyInk)
    }.build()

    val bat1 = buildBat(false)
    val bat2 = buildBat(true)
    val batFlash = bat1.flashWhite()

    private fun buildWisp(alt: Boolean): PixelSprite = PixelArtCanvas(24, 24).apply {
        val outer = col(0xFFA855F7)
        val mid = col(0xFF5CC8FA)
        val core = col(0xFFE8F9FF)
        val dy = if (alt) -1f else 1f
        // Orbiting shard bits
        diamond(5f, 9f + dy, 2.2f, col(0xFFD8B4FE))
        diamond(19f, 13f - dy, 2.2f, mid)
        // Central crystal prism
        diamond(12f, 11.5f, 6.2f, outer)
        diamond(12f, 11.5f, 4.4f, mid)
        diamond(12f, 11.5f, 2.5f, core)
        // Piercing eyes
        rect(10, 11, 1, 2, navyInk)
        rect(13, 11, 1, 2, navyInk)
        addOutline(navyInk)
    }.build()

    val wisp1 = buildWisp(false)
    val wisp2 = buildWisp(true)
    val wispFlash = wisp1.flashWhite()

    private fun buildSkeleton(alt: Boolean): PixelSprite = PixelArtCanvas(24, 24).apply {
        val bHi = col(0xFFFFFAED)
        val bMid = col(0xFFE0D5BC)
        val bDark = col(0xFF9E947E)
        val bob = if (alt) -1 else 0
        // Leg bones
        rect(9, 17, 2, 5, bMid)
        rect(13, 17 - (if (alt) 1 else 0), 2, 5, bMid)
        // Ribcage
        rect(8, 12 + bob, 8, 5, bDark)
        hLine(9, 14, 12 + bob, bHi)
        hLine(9, 14, 14 + bob, bMid)
        hLine(10, 13, 16 + bob, bMid)
        // Sword & shield
        rect(18, 5 + bob, 2, 10, col(0xFFC8D6DE))
        px(18, 5 + bob, white)
        rect(17, 13 + bob, 4, 1, goldMid)
        shadedEllipse(6f, 13f + bob, 2.8f, 3.8f, col(0xFF7B8E99), col(0xFF475359), col(0xFF282F33))
        // Skull
        shadedEllipse(12f, 7.6f + bob, 4.4f, 4.0f, bHi, bMid, bDark)
        rect(9, 10 + bob, 6, 2, bMid)
        rect(9, 7 + bob, 2, 2, ink)
        rect(13, 7 + bob, 2, 2, ink)
        px(10, 8 + bob, col(0xFF6EE7B7))
        px(13, 8 + bob, col(0xFF6EE7B7))
        px(11, 10 + bob, ink)
        px(13, 10 + bob, ink)
        addOutline(ink)
    }.build()

    val skeleton1 = buildSkeleton(false)
    val skeleton2 = buildSkeleton(true)
    val skeletonFlash = skeleton1.flashWhite()

    // Monumental 48x48 Bosses
    val golem1: PixelSprite = PixelArtCanvas(48, 48).apply {
        val sHi = col(0xFF8B9C93)
        val sMid = col(0xFF56665E)
        val sDark = col(0xFF313B36)
        val mossHi = col(0xFF7CE875)
        val mossMid = col(0xFF349E4B)
        val mossDark = col(0xFF1F6632)
        val runeHi = col(0xFFA6F0FF)
        val runeMid = col(0xFF38BDF8)

        // Heavy legs
        rect(13, 35, 9, 9, sDark)
        rect(14, 35, 6, 7, sMid)
        rect(26, 35, 9, 9, sDark)
        rect(27, 35, 6, 7, sMid)
        // Floating boulder fists
        shadedEllipse(7f, 26f, 5.8f, 7.0f, sHi, sMid, sDark)
        shadedEllipse(41f, 26f, 5.8f, 7.0f, sHi, sMid, sDark)
        ellipse(7f, 22f, 4.5f, 2.2f, mossMid)
        ellipse(41f, 22f, 4.5f, 2.2f, mossMid)
        // Massive torso
        shadedEllipse(24f, 24f, 13.5f, 12.8f, sHi, sMid, sDark)
        // Shoulder boulders
        shadedEllipse(14f, 16f, 6.2f, 5.2f, sHi, sMid, sDark)
        shadedEllipse(34f, 16f, 6.2f, 5.2f, sHi, sMid, sDark)
        // Lush moss cap draping over shoulders
        ellipse(24f, 12f, 13f, 4.8f, mossMid)
        ellipse(22f, 11f, 9f, 3f, mossHi)
        rect(12, 14, 3, 5, mossDark)
        rect(33, 15, 3, 4, mossDark)
        // Glowing ancient cyan rune core
        diamond(24f, 25f, 5.2f, col(0xFF1E3A5F))
        diamond(24f, 25f, 3.8f, runeMid)
        diamond(24f, 25f, 1.9f, runeHi)
        // Head block & glowing visor eyes
        rect(17, 13, 14, 9, sDark)
        rect(18, 14, 12, 7, sMid)
        rect(18, 14, 10, 2, sHi)
        rect(20, 17, 3, 2, runeHi)
        rect(25, 17, 3, 2, runeHi)
        speckledShade(sMid, sDark, 11)
        addOutline(ink)
    }.build()

    val golemFlash = golem1.flashWhite()

    val warden1: PixelSprite = PixelArtCanvas(48, 48).apply {
        val aHi = col(0xFF93A6D6)
        val aMid = col(0xFF4F5D8C)
        val aDark = col(0xFF28304F)
        val pHi = col(0xFFEBD2FF)
        val pMid = col(0xFFA855F7)
        val cHi = col(0xFFB5F2FF)
        val cMid = col(0xFF38BDF8)

        // Levitating crystal crown spikes
        triangle(24f, 2f, 19f, 10f, 29f, 10f, pHi)
        triangle(13f, 6f, 10f, 14f, 17f, 13f, cMid)
        triangle(35f, 6f, 38f, 14f, 31f, 13f, cMid)
        // Floating crystalline gauntlets
        diamond(7f, 26f, 5.8f, pMid)
        diamond(7f, 26f, 3.4f, cHi)
        diamond(41f, 26f, 5.8f, pMid)
        diamond(41f, 26f, 3.4f, cHi)
        // Tapered floating robe-armor lower spire
        triangle(14f, 24f, 34f, 24f, 24f, 45f, aDark)
        triangle(17f, 24f, 31f, 24f, 24f, 42f, aMid)
        // Shoulder plates with gold trim
        shadedEllipse(14f, 18f, 6.2f, 5.0f, aHi, aMid, aDark)
        shadedEllipse(34f, 18f, 6.2f, 5.0f, aHi, aMid, aDark)
        rect(10, 21, 7, 2, goldMid)
        rect(31, 21, 7, 2, goldMid)
        // Armored chest & radiant prism eye
        shadedEllipse(24f, 21f, 10.8f, 9.8f, aHi, aMid, aDark)
        diamond(24f, 20f, 6.2f, pMid)
        diamond(24f, 20f, 4.4f, cMid)
        diamond(24f, 20f, 2.2f, white)
        rect(23, 18, 2, 4, navyInk)
        // Waist gold rune sash
        hLine(17, 31, 28, goldHi)
        hLine(18, 30, 29, goldMid)
        addOutline(navyInk)
    }.build()

    val wardenFlash = warden1.flashWhite()

    // Crisp pickups (12x12)
    val pickupCoin: PixelSprite = PixelArtCanvas(12, 12).apply {
        shadedEllipse(6f, 6f, 4.2f, 4.6f, goldHi, goldMid, col(0xFFC4821D))
        rect(5, 4, 2, 4, goldHi)
        px(5, 4, white)
        addOutline(ink)
    }.build()

    val pickupHeart: PixelSprite = PixelArtCanvas(12, 12).apply {
        val rHi = col(0xFFFF8F99)
        val rMid = col(0xFFE84855)
        val rDark = col(0xFFA82032)
        ellipse(4f, 4.5f, 2.5f, 2.5f, rMid)
        ellipse(8f, 4.5f, 2.5f, 2.5f, rMid)
        triangle(1.8f, 5.2f, 10.2f, 5.2f, 6f, 10.2f, rMid)
        rect(3, 3, 2, 2, rHi)
        px(3, 3, white)
        px(7, 8, rDark)
        px(6, 9, rDark)
        addOutline(ink)
    }.build()

    // Cached weapon/item PixelSprites converted from existing item icons
    private val itemSpriteCache = mutableMapOf<String, PixelSprite>()

    fun getItemSprite(key: String): PixelSprite? {
        itemSpriteCache[key]?.let { return it }
        val img = EntitySpriteAtlas.itemIcons[key] ?: return null
        val arr = IntArray(img.width * img.height)
        img.readPixels(arr)
        val ps = PixelSprite(img.width, img.height, arr)
        itemSpriteCache[key] = ps
        return ps
    }
}
