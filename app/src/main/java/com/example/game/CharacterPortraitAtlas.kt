package com.example.game

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.data.ItemCatalog
import com.example.game.PixelArtCanvas.Companion.col

object CharacterPortraitAtlas {
    private val ink = col(0xFF171219)
    private val skinHi = col(0xFFFFDEC0)
    private val skinMid = col(0xFFF2BE92)
    private val skinDark = col(0xFFD29368)
    private val white = col(0xFFFFFFFF)
    private val goldHi = col(0xFFFFEC94)
    private val goldMid = col(0xFFF4B942)
    private val eyeCol = col(0xFF1D1A2B)

    private val cache = mutableMapOf<String, ImageBitmap>()

    private fun fillBackdrop(canvas: PixelArtCanvas, top: Int, mid: Int, bottom: Int) {
        canvas.rect(0, 0, 48, 18, top)
        canvas.rect(0, 18, 48, 16, mid)
        canvas.rect(0, 34, 48, 14, bottom)
        // Soft sunlit corner sparkle pixels
        for (y in 2..14 step 4) {
            for (x in 2..46 step 6) {
                if ((x + y) % 12 == 0) canvas.px(x, y, top)
            }
        }
    }

    fun getHeroPortrait(armorId: String?, blink: Boolean = false): ImageBitmap {
        val tierKey = armorId ?: "none"
        val key = "hero_${tierKey}_${if (blink) 1 else 0}"
        cache[key]?.let { return it }

        val (tunicHi, tunicMid, tunicDark, capeCol, trimCol, isPlate, isLeather) = when (armorId) {
            ItemCatalog.FOREST_PLATE -> PortraitGear(
                col(0xFFA6C4B8), col(0xFF597A6E), col(0xFF314740), col(0xFF268252), goldHi, true, false
            )
            ItemCatalog.LEATHER_MAIL -> PortraitGear(
                col(0xFFC98B5B), col(0xFF8F5931), col(0xFF57331A), col(0xFF2B9C60), goldMid, false, true
            )
            else -> PortraitGear(
                col(0xFF5CD888), col(0xFF2C9C62), col(0xFF1A633F), col(0xFF1B6E47), goldMid, false, false
            )
        }

        val img = PixelArtCanvas(48, 48).apply {
            fillBackdrop(this, col(0xFF284F3B), col(0xFF1E3B2D), col(0xFF13261D))
            // Subtle sunlit emerald halo behind head
            ellipse(24f, 22f, 18f, 18f, col(0xFF326348))
            // Cape behind shoulders (Forest Plate)
            if (isPlate) {
                triangle(24f, 28f, 4f, 48f, 44f, 48f, capeCol)
            }
            // Shoulders & chest armor
            shadedEllipse(24f, 44f, 17f, 13f, tunicHi, tunicMid, tunicDark)
            if (isPlate || isLeather) {
                shadedEllipse(10f, 39f, 7f, 5.5f, tunicHi, tunicMid, tunicDark)
                shadedEllipse(38f, 39f, 7f, 5.5f, tunicHi, tunicMid, tunicDark)
                rect(11, 36, 4, 2, trimCol); rect(33, 36, 4, 2, trimCol)
            }
            // Collar & sash
            rect(18, 33, 12, 4, col(0xFF543018))
            rect(22, 34, 4, 4, trimCol); px(23, 35, white)
            // Hood tip drooping off side
            triangle(26f, 8f, 42f, 16f, 33f, 25f, col(0xFF1B6E47))
            triangle(26f, 8f, 39f, 15f, 31f, 20f, col(0xFF2EA868))
            // Neck & face
            rect(20, 29, 8, 5, skinDark)
            shadedEllipse(24f, 22f, 11.2f, 9.8f, skinHi, skinMid, skinDark)
            // Ears
            ellipse(12.2f, 22f, 2.2f, 3.2f, skinMid)
            ellipse(35.8f, 22f, 2.2f, 3.2f, skinDark)
            // Expressive eyes
            if (blink) {
                hLine(16, 20, 22, eyeCol)
                hLine(28, 32, 22, eyeCol)
            } else {
                rect(16, 20, 4, 5, eyeCol); rect(17, 20, 2, 2, white); px(19, 23, col(0xFF5BC0EB))
                rect(28, 20, 4, 5, eyeCol); rect(29, 20, 2, 2, white); px(31, 23, col(0xFF5BC0EB))
            }
            // Confident subtle smile & rosy cheeks
            hLine(21, 27, 27, col(0xFF9E5A3E))
            rect(15, 25, 3, 2, col(0xFFF2A4A4)); rect(30, 25, 3, 2, col(0xFFF2A4A4))
            // Golden hair bangs
            shadedEllipse(24f, 14f, 12f, 5f, col(0xFFFFE078), col(0xFFE5AC39), col(0xFFB57822))
            triangle(14f, 14f, 18f, 21f, 22f, 15f, col(0xFFE5AC39))
            triangle(26f, 14f, 30f, 20f, 35f, 15f, col(0xFFB57822))
            // Iconic Emerald Hero Cap
            shadedEllipse(24f, 10.5f, 13.5f, 6.2f, col(0xFF69E08D), col(0xFF2EA868), col(0xFF1B6E47))
            hLine(12, 36, 13, trimCol); hLine(13, 35, 14, col(0xFFB57822))
            addOutline(ink)
        }.build().toBitmap().asImageBitmap()

        cache[key] = img
        return img
    }

    fun getNpcPortrait(portraitKey: String, blink: Boolean = false): ImageBitmap {
        val key = "npc_${portraitKey}_${if (blink) 1 else 0}"
        cache[key]?.let { return it }

        val img = when (portraitKey.lowercase()) {
            "elder" -> buildElderPortrait(blink)
            "smith" -> buildSmithPortrait(blink)
            "herbalist" -> buildHerbalistPortrait(blink)
            "guard" -> buildGuardPortrait(blink)
            "child" -> buildChildPortrait(blink)
            else -> getHeroPortrait(ItemCatalog.TRAVELER_TUNIC, blink)
        }
        cache[key] = img
        return img
    }

    private fun buildElderPortrait(blink: Boolean): ImageBitmap = PixelArtCanvas(48, 48).apply {
        fillBackdrop(this, col(0xFF233252), col(0xFF1A253D), col(0xFF111829))
        ellipse(24f, 22f, 17f, 17f, col(0xFF2F446E))
        // Blue wizard robes & gold trim
        shadedEllipse(24f, 44f, 18f, 13f, col(0xFF608FD4), col(0xFF39619E), col(0xFF223C66))
        rect(22, 32, 4, 16, goldMid); rect(23, 32, 2, 16, goldHi)
        // Wise face & long white beard
        shadedEllipse(24f, 22f, 10.5f, 9.5f, skinHi, skinMid, skinDark)
        triangle(13f, 24f, 35f, 24f, 24f, 42f, col(0xFFDCE2E8))
        triangle(16f, 24f, 32f, 24f, 24f, 38f, white)
        rect(17, 26, 14, 3, col(0xFFCBD5E1))
        if (blink) {
            hLine(17, 21, 22, eyeCol); hLine(27, 31, 22, eyeCol)
        } else {
            rect(18, 21, 3, 3, eyeCol); px(18, 21, white)
            rect(27, 21, 3, 3, eyeCol); px(27, 21, white)
        }
        // White brows & tall pointed wizard hat
        hLine(16, 21, 18, white); hLine(27, 32, 18, white)
        triangle(24f, 2f, 9f, 17f, 39f, 17f, col(0xFF39619E))
        triangle(24f, 4f, 13f, 16f, 24f, 16f, col(0xFF608FD4))
        hLine(10, 38, 16, goldMid); hLine(11, 37, 15, goldHi)
        addOutline(ink)
    }.build().toBitmap().asImageBitmap()

    private fun buildSmithPortrait(blink: Boolean): ImageBitmap = PixelArtCanvas(48, 48).apply {
        fillBackdrop(this, col(0xFF5C2C1B), col(0xFF421E12), col(0xFF29120B))
        ellipse(24f, 22f, 17f, 17f, col(0xFF733921))
        // Broad shoulders & leather apron
        shadedEllipse(24f, 44f, 20f, 13f, col(0xFF637078), col(0xFF424D52), col(0xFF282F33))
        rect(13, 33, 22, 15, col(0xFF8C532C)); rect(28, 34, 7, 14, col(0xFF543018))
        rect(15, 34, 3, 14, col(0xFFB5723F))
        // Thick face, beard & crimson bandana
        shadedEllipse(24f, 22f, 11.5f, 9.8f, skinHi, skinMid, skinDark)
        shadedEllipse(24f, 29f, 9.5f, 5.5f, col(0xFF7D4E30), col(0xFF593822), col(0xFF382214))
        hLine(20, 28, 27, skinDark)
        if (blink) {
            hLine(17, 21, 21, eyeCol); hLine(27, 31, 21, eyeCol)
        } else {
            rect(18, 20, 3, 3, eyeCol); px(18, 20, white)
            rect(27, 20, 3, 3, eyeCol); px(27, 20, white)
        }
        rect(12, 11, 24, 6, col(0xFFC94444))
        hLine(14, 34, 12, col(0xFFE86F66))
        triangle(35f, 12f, 43f, 15f, 38f, 20f, col(0xFFC94444))
        addOutline(ink)
    }.build().toBitmap().asImageBitmap()

    private fun buildHerbalistPortrait(blink: Boolean): ImageBitmap = PixelArtCanvas(48, 48).apply {
        fillBackdrop(this, col(0xFF345E3B), col(0xFF24452B), col(0xFF182E1D))
        ellipse(24f, 23f, 17f, 17f, col(0xFF45784D))
        shadedEllipse(24f, 44f, 17f, 13f, col(0xFFB5E07A), col(0xFF689F38), col(0xFF3E6B20))
        rect(18, 34, 12, 14, col(0xFFFFF8E8))
        shadedEllipse(24f, 23f, 10.5f, 9.2f, skinHi, skinMid, skinDark)
        rect(15, 26, 3, 2, col(0xFFF59AA2)); rect(30, 26, 3, 2, col(0xFFF59AA2))
        if (blink) {
            hLine(17, 21, 22, eyeCol); hLine(27, 31, 22, eyeCol)
        } else {
            rect(17, 21, 4, 4, eyeCol); px(18, 21, white)
            rect(27, 21, 4, 4, eyeCol); px(28, 21, white)
        }
        hLine(21, 27, 27, col(0xFFB55E5E))
        // Auburn hair & woven sunhat with pink blossom
        shadedEllipse(24f, 15f, 13f, 5.5f, col(0xFFC25836), col(0xFF9E4427), col(0xFF692B16))
        ellipse(24f, 11.5f, 17f, 4.5f, col(0xFFE8C87A))
        ellipse(24f, 9f, 9.5f, 3.8f, col(0xFFF5DA93))
        ellipse(34f, 11f, 3.5f, 3f, col(0xFFFF8C9A)); px(34, 11, goldHi)
        addOutline(ink)
    }.build().toBitmap().asImageBitmap()

    private fun buildGuardPortrait(blink: Boolean): ImageBitmap = PixelArtCanvas(48, 48).apply {
        fillBackdrop(this, col(0xFF284261), col(0xFF1B2E45), col(0xFF111E2E))
        ellipse(24f, 22f, 17f, 17f, col(0xFF365980))
        shadedEllipse(24f, 44f, 19f, 13f, col(0xFF4A85C4), col(0xFF2B5C8F), col(0xFF1B3A5C))
        shadedEllipse(10f, 38f, 7f, 5.5f, col(0xFFE6F0F5), col(0xFF9EB0BA), col(0xFF515E66))
        shadedEllipse(38f, 38f, 7f, 5.5f, col(0xFFE6F0F5), col(0xFF9EB0BA), col(0xFF515E66))
        shadedEllipse(24f, 23f, 10.6f, 9.4f, skinHi, skinMid, skinDark)
        if (blink) {
            hLine(17, 21, 22, eyeCol); hLine(27, 31, 22, eyeCol)
        } else {
            rect(17, 21, 4, 3, eyeCol); px(18, 21, white)
            rect(27, 21, 4, 3, eyeCol); px(28, 21, white)
        }
        hLine(20, 28, 28, skinDark)
        // Steel helm + crimson plume crest
        rect(12, 10, 24, 9, col(0xFF9EB0BA)); hLine(14, 34, 11, col(0xFFE6F0F5))
        hLine(12, 36, 18, goldMid)
        triangle(24f, 2f, 17f, 10f, 31f, 10f, col(0xFFD94B4B))
        triangle(24f, 3f, 20f, 10f, 25f, 10f, col(0xFFFF8C8C))
        addOutline(ink)
    }.build().toBitmap().asImageBitmap()

    private fun buildChildPortrait(blink: Boolean): ImageBitmap = PixelArtCanvas(48, 48).apply {
        fillBackdrop(this, col(0xFF5E4728), col(0xFF45331B), col(0xFF2B2010))
        ellipse(24f, 23f, 17f, 17f, col(0xFF755A32))
        shadedEllipse(24f, 45f, 15f, 11f, col(0xFFFFB56B), col(0xFFE87A35), col(0xFFB3541B))
        shadedEllipse(24f, 25f, 11.8f, 10.6f, skinHi, skinMid, skinDark)
        rect(14, 27, 4, 2, col(0xFFF59AA2)); rect(30, 27, 4, 2, col(0xFFF59AA2))
        if (blink) {
            hLine(16, 20, 24, eyeCol); hLine(28, 32, 24, eyeCol)
        } else {
            rect(16, 22, 4, 5, eyeCol); rect(17, 22, 2, 2, white)
            rect(28, 22, 4, 5, eyeCol); rect(29, 22, 2, 2, white)
        }
        // Big cheerful grin
        ellipse(24f, 30f, 3.8f, 2.2f, col(0xFF9E4444))
        hLine(21, 27, 29, white)
        // Tousled chestnut hair
        shadedEllipse(24f, 15f, 13f, 6.5f, col(0xFF9C6038), col(0xFF6B3C1E), col(0xFF422411))
        triangle(12f, 15f, 16f, 22f, 21f, 16f, col(0xFF6B3C1E))
        triangle(27f, 15f, 32f, 21f, 36f, 15f, col(0xFF422411))
        addOutline(ink)
    }.build().toBitmap().asImageBitmap()

    private data class PortraitGear(
        val tunicHi: Int,
        val tunicMid: Int,
        val tunicDark: Int,
        val capeCol: Int,
        val trimCol: Int,
        val isPlate: Boolean,
        val isLeather: Boolean
    )
}
