package com.example.game

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

object PixelSpriteHelper {
    fun build(rows: List<String>, palette: Map<Char, Int>): ImageBitmap {
        val h = rows.size
        val w = rows.maxOfOrNull { it.length } ?: 1
        val pixels = IntArray(w * h)
        for (y in 0 until h) {
            val row = rows[y]
            for (x in 0 until w) {
                val ch = if (x < row.length) row[x] else '.'
                pixels[y * w + x] = palette[ch] ?: 0x00000000
            }
        }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        bmp.setPixels(pixels, 0, w, 0, 0, w, h)
        return bmp.asImageBitmap()
    }

    fun buildWhiteFlash(rows: List<String>, palette: Map<Char, Int>): ImageBitmap {
        val h = rows.size
        val w = rows.maxOfOrNull { it.length } ?: 1
        val pixels = IntArray(w * h)
        for (y in 0 until h) {
            val row = rows[y]
            for (x in 0 until w) {
                val ch = if (x < row.length) row[x] else '.'
                val color = palette[ch] ?: 0
                pixels[y * w + x] = if ((color ushr 24) > 32) 0xFFFFFAF0.toInt() else 0
            }
        }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        bmp.setPixels(pixels, 0, w, 0, 0, w, h)
        return bmp.asImageBitmap()
    }

    fun flipHorizontal(rows: List<String>): List<String> = rows.map { it.reversed() }

    fun c(hex: Long): Int = hex.toInt()
}
