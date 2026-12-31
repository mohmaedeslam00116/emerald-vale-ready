package com.example.game

import com.example.game.PixelArtCanvas.Companion.col

object LivingWorldAtlas {
    private val ink = col(0xFF171219)
    private val woodHi = col(0xFFBA844E)
    private val woodMid = col(0xFF8C5A32)
    private val woodDark = col(0xFF54331B)
    private val clayHi = col(0xFFE08C60)
    private val clayMid = col(0xFFB5623A)
    private val clayDark = col(0xFF7D3D20)
    private val goldHi = col(0xFFFFEC94)
    private val goldMid = col(0xFFF4B942)
    private val steelHi = col(0xFFE6F0F5)
    private val steelMid = col(0xFF9EB0BA)
    private val steelDark = col(0xFF515E66)
    private val skinHi = col(0xFFFFDEC0)
    private val skinMid = col(0xFFF2BE92)
    private val skinDark = col(0xFFD29368)
    private val white = col(0xFFFFFFFF)

    // 24x24 Breakable Ceramic Pot
    val ceramicPot: PixelSprite = PixelArtCanvas(24, 24).apply {
        shadedEllipse(12f, 14f, 7.2f, 6.4f, clayHi, clayMid, clayDark)
        // Rim & dark interior opening
        ellipse(12f, 8f, 4.8f, 2.2f, clayHi)
        ellipse(12f, 8f, 3.2f, 1.3f, col(0xFF2B1710))
        // Cream stripe ornament
        hLine(7, 17, 13, col(0xFFF2DCBA))
        hLine(8, 16, 14, clayDark)
        // Gloss highlight
        rect(8, 10, 2, 2, col(0xFFFFCFA8))
        addOutline(ink)
    }.build()

    // 24x24 Breakable Wooden Supply Crate
    val woodenCrate: PixelSprite = PixelArtCanvas(24, 24).apply {
        rect(4, 5, 16, 15, woodMid)
        rect(5, 6, 14, 13, woodHi)
        rect(6, 7, 12, 11, woodMid)
        // Cross diagonal slat
        line(6, 7, 17, 17, woodDark, 2)
        line(6, 6, 17, 16, woodHi, 1)
        // Corner frame beams & brass nails
        rect(4, 5, 16, 2, woodDark); hLine(5, 18, 5, woodHi)
        rect(4, 18, 16, 2, woodDark)
        rect(4, 5, 2, 15, woodDark)
        rect(18, 5, 2, 15, woodDark)
        px(6, 6, goldHi); px(17, 6, goldHi); px(6, 18, goldHi); px(17, 18, goldHi)
        addOutline(ink)
    }.build()

    // 24x24 Street Lantern (2 subtle flame frames)
    private fun buildLantern(alt: Boolean): PixelSprite = PixelArtCanvas(24, 24).apply {
        // Wrought iron base & post
        rect(9, 20, 6, 2, steelDark)
        rect(11, 8, 2, 12, steelDark)
        rect(11, 8, 1, 12, steelMid)
        // Hanging bracket arm
        hLine(11, 16, 6, steelDark)
        rect(14, 7, 4, 2, steelMid)
        // Glowing glass lamp cage
        rect(13, 9, 6, 6, col(0xFFFFE585))
        rect(14, 10, 4, 4, if (alt) white else goldHi)
        px(13, 9, steelDark); px(18, 9, steelDark)
        px(13, 14, steelDark); px(18, 14, steelDark)
        // Cap finial
        triangle(12f, 9f, 20f, 9f, 16f, 5f, steelDark)
        addOutline(ink)
    }.build()

    val lantern1 = buildLantern(false)
    val lantern2 = buildLantern(true)

    // 24x24 Floor Candle Cluster (for dungeons/caverns)
    private fun buildCandle(alt: Boolean): PixelSprite = PixelArtCanvas(24, 24).apply {
        val wax = col(0xFFF5EBDC)
        val waxShade = col(0xFFD6C7B2)
        // Tall & short candles
        rect(8, 12, 4, 8, wax); rect(11, 12, 1, 8, waxShade)
        rect(13, 15, 3, 5, wax); rect(15, 15, 1, 5, waxShade)
        // Wax dish
        ellipse(11.5f, 20f, 5.5f, 2f, steelMid)
        // Flickering flames
        val sway = if (alt) 1 else 0
        px(9 + sway, 9, goldHi); rect(9, 10, 2, 2, col(0xFFFF9F1C)); px(10, 11, white)
        px(14 - sway, 12, goldHi); rect(14, 13, 2, 2, col(0xFFFF9F1C))
        addOutline(ink)
    }.build()

    val candle1 = buildCandle(false)
    val candle2 = buildCandle(true)

    // 12x12 Mana Mote Pickup
    val pickupMana: PixelSprite = PixelArtCanvas(12, 12).apply {
        diamond(6f, 6f, 4.2f, col(0xFF9333EA))
        diamond(6f, 6f, 2.8f, col(0xFFC084FC))
        diamond(6f, 5.4f, 1.4f, white)
        addOutline(col(0xFF19122B))
    }.build()

    // 10x6 Shimmering Stream Fish (for animated village/woods rivers)
    val streamFish: PixelSprite = PixelArtCanvas(10, 6).apply {
        ellipse(5.5f, 3f, 3.4f, 2f, col(0xFF194B70))
        ellipse(5.5f, 3f, 2.5f, 1.3f, col(0xFF6BCFF2))
        triangle(0.5f, 1f, 0.5f, 5f, 3f, 3f, col(0xFF194B70))
    }.build()

    // 24x24 Wandering Villager: Herbalist Meadow
    private fun buildHerbalist(step: Int): PixelSprite = PixelArtCanvas(24, 24).apply {
        val bob = if (step == 1) -1 else 0
        val dressHi = col(0xFFB5E07A)
        val dressMid = col(0xFF689F38)
        val dressDark = col(0xFF3E6B20)
        // Boots
        rect(8, 19, 3, 3, woodDark)
        rect(13, 19 - step, 3, 3, woodDark)
        // Dress & cream apron
        triangle(12f, 10f + bob, 6f, 20f + bob, 18f, 20f + bob, dressMid)
        rect(8, 11 + bob, 8, 9, dressMid)
        rect(9, 11 + bob, 3, 8, dressHi)
        rect(14, 12 + bob, 3, 7, dressDark)
        rect(10, 12 + bob, 4, 8, col(0xFFFFF8E8))
        // Basket of herbs on arm
        rect(16, 13 + bob, 4, 3, woodMid)
        hLine(16, 19, 12 + bob, dressHi)
        // Head & braided hair
        shadedEllipse(12f, 7.6f + bob, 4.3f, 3.6f, skinHi, skinMid, skinDark)
        rect(9, 7 + bob, 2, 2, ink); px(9, 7 + bob, white)
        rect(13, 7 + bob, 2, 2, ink); px(13, 7 + bob, white)
        // Auburn hair + sun hat
        rect(7, 5 + bob, 10, 3, col(0xFF9E4427))
        ellipse(12f, 4f + bob, 6.2f, 2.2f, col(0xFFE8C87A))
        px(15, 3 + bob, col(0xFFFF8C9A))
        addOutline(ink)
    }.build()

    val herbalist1 = buildHerbalist(0)
    val herbalist2 = buildHerbalist(1)

    // 24x24 Wandering Villager: Guard Captain Tomas
    private fun buildGuard(step: Int): PixelSprite = PixelArtCanvas(24, 24).apply {
        val bob = if (step == 1) -1 else 0
        val tabard = col(0xFF2B5C8F)
        val tabardHi = col(0xFF4A85C4)
        // Spear
        rect(18, 2 + bob, 2, 19, woodMid)
        triangle(17.5f, 4f + bob, 20.5f, 4f + bob, 19f, 0f + bob, steelHi)
        // Greaves
        rect(8, 19, 3, 3, steelDark)
        rect(13, 19 - step, 3, 3, steelDark)
        // Armored chest & tabard
        rect(7, 10 + bob, 10, 9, steelMid)
        rect(8, 11 + bob, 8, 8, tabard)
        rect(9, 11 + bob, 3, 7, tabardHi)
        rect(7, 14 + bob, 10, 2, woodDark); px(11, 14 + bob, goldHi)
        // Pauldrons
        ellipse(6.5f, 11f + bob, 2.4f, 2.2f, steelHi)
        ellipse(17.5f, 11f + bob, 2.4f, 2.2f, steelMid)
        // Head & plumed helm
        shadedEllipse(12f, 7.6f + bob, 4.2f, 3.5f, skinHi, skinMid, skinDark)
        rect(9, 7 + bob, 2, 2, ink); rect(13, 7 + bob, 2, 2, ink)
        rect(7, 3 + bob, 10, 4, steelMid)
        hLine(8, 15, 3 + bob, steelHi)
        triangle(12f, 0f + bob, 9f, 3f + bob, 15f, 3f + bob, col(0xFFD94B4B))
        addOutline(ink)
    }.build()

    val guard1 = buildGuard(0)
    val guard2 = buildGuard(1)

    // 24x24 Wandering Villager: Little Pip (playful kid)
    private fun buildChild(step: Int): PixelSprite = PixelArtCanvas(24, 24).apply {
        val bob = if (step == 1) -1 else 0
        val shirtHi = col(0xFFFFB56B)
        val shirtMid = col(0xFFE87A35)
        val shorts = col(0xFF3E618F)
        // Little feet
        rect(9, 19, 3, 3, woodDark)
        rect(12, 19 - step, 3, 3, woodDark)
        // Shorts & bright tunic
        rect(9, 16 + bob, 6, 3, shorts)
        rect(8, 12 + bob, 8, 5, shirtMid)
        rect(9, 12 + bob, 4, 4, shirtHi)
        // Bigger cheerful head
        shadedEllipse(12f, 8.6f + bob, 4.8f, 4.2f, skinHi, skinMid, skinDark)
        rect(9, 8 + bob, 2, 2, ink); px(9, 8 + bob, white)
        rect(13, 8 + bob, 2, 2, ink); px(13, 8 + bob, white)
        // Rosy cheeks
        px(8, 10 + bob, col(0xFFF59AA2)); px(15, 10 + bob, col(0xFFF59AA2))
        // Tousled chestnut hair
        shadedEllipse(12f, 5.4f + bob, 5.0f, 2.5f, col(0xFF9C6038), col(0xFF6B3C1E), col(0xFF422411))
        addOutline(ink)
    }.build()

    val child1 = buildChild(0)
    val child2 = buildChild(1)
}
