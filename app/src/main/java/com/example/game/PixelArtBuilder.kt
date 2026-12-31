package com.example.game

import kotlin.math.abs
import kotlin.math.hypot

class PixelArtCanvas(val w: Int, val h: Int) {
    private val pixels = IntArray(w * h)

    fun px(x: Int, y: Int, col: Int) {
        if (x in 0 until w && y in 0 until h) pixels[y * w + x] = col
    }

    fun rect(x: Int, y: Int, rw: Int, rh: Int, col: Int) {
        for (py in y until y + rh) {
            for (px in x until x + rw) px(px, py, col)
        }
    }

    fun hLine(x0: Int, x1: Int, y: Int, col: Int) {
        val a = minOf(x0, x1)
        val b = maxOf(x0, x1)
        for (x in a..b) px(x, y, col)
    }

    fun vLine(x: Int, y0: Int, y1: Int, col: Int) {
        val a = minOf(y0, y1)
        val b = maxOf(y0, y1)
        for (y in a..b) px(x, y, col)
    }

    fun ellipse(cx: Float, cy: Float, rx: Float, ry: Float, col: Int) {
        val x0 = (cx - rx - 1).toInt().coerceAtLeast(0)
        val x1 = (cx + rx + 1).toInt().coerceAtMost(w - 1)
        val y0 = (cy - ry - 1).toInt().coerceAtLeast(0)
        val y1 = (cy + ry + 1).toInt().coerceAtMost(h - 1)
        for (py in y0..y1) {
            for (px in x0..x1) {
                val dx = (px + 0.5f - cx) / rx
                val dy = (py + 0.5f - cy) / ry
                if (dx * dx + dy * dy <= 1f) pixels[py * w + px] = col
            }
        }
    }

    fun shadedEllipse(
        cx: Float,
        cy: Float,
        rx: Float,
        ry: Float,
        hi: Int,
        mid: Int,
        shade: Int
    ) {
        val x0 = (cx - rx - 1).toInt().coerceAtLeast(0)
        val x1 = (cx + rx + 1).toInt().coerceAtMost(w - 1)
        val y0 = (cy - ry - 1).toInt().coerceAtLeast(0)
        val y1 = (cy + ry + 1).toInt().coerceAtMost(h - 1)
        for (py in y0..y1) {
            for (px in x0..x1) {
                val dx = (px + 0.5f - cx) / rx
                val dy = (py + 0.5f - cy) / ry
                if (dx * dx + dy * dy <= 1f) {
                    val light = -dx * 0.45f - dy * 0.55f
                    pixels[py * w + px] = when {
                        light > 0.36f -> hi
                        light < -0.28f -> shade
                        else -> mid
                    }
                }
            }
        }
    }

    fun diamond(cx: Float, cy: Float, r: Float, col: Int) {
        val x0 = (cx - r - 1).toInt().coerceAtLeast(0)
        val x1 = (cx + r + 1).toInt().coerceAtMost(w - 1)
        val y0 = (cy - r - 1).toInt().coerceAtLeast(0)
        val y1 = (cy + r + 1).toInt().coerceAtMost(h - 1)
        for (py in y0..y1) {
            for (px in x0..x1) {
                if (abs(px + 0.5f - cx) + abs(py + 0.5f - cy) <= r) {
                    pixels[py * w + px] = col
                }
            }
        }
    }

    fun line(x0: Int, y0: Int, x1: Int, y1: Int, col: Int, thickness: Int = 1) {
        var cx = x0
        var cy = y0
        val dx = abs(x1 - x0)
        val dy = -abs(y1 - y0)
        val sx = if (x0 < x1) 1 else -1
        val sy = if (y0 < y1) 1 else -1
        var err = dx + dy
        while (true) {
            if (thickness <= 1) px(cx, cy, col)
            else rect(cx - thickness / 2, cy - thickness / 2, thickness, thickness, col)
            if (cx == x1 && cy == y1) break
            val e2 = 2 * err
            if (e2 >= dy) {
                err += dy
                cx += sx
            }
            if (e2 <= dx) {
                err += dx
                cy += sy
            }
        }
    }

    fun ditherFillEllipse(cx: Float, cy: Float, rx: Float, ry: Float, colA: Int, colB: Int) {
        val x0 = (cx - rx - 1).toInt().coerceAtLeast(0)
        val x1 = (cx + rx + 1).toInt().coerceAtMost(w - 1)
        val y0 = (cy - ry - 1).toInt().coerceAtLeast(0)
        val y1 = (cy + ry + 1).toInt().coerceAtMost(h - 1)
        for (py in y0..y1) {
            for (px in x0..x1) {
                val dx = (px + 0.5f - cx) / rx
                val dy = (py + 0.5f - cy) / ry
                if (dx * dx + dy * dy <= 1f) {
                    pixels[py * w + px] = if ((px + py) and 1 == 0) colA else colB
                }
            }
        }
    }

    fun triangle(x0: Float, y0: Float, x1: Float, y1: Float, x2: Float, y2: Float, col: Int) {
        val minX = minOf(x0, x1, x2).toInt().coerceAtLeast(0)
        val maxX = maxOf(x0, x1, x2).toInt().coerceAtMost(w - 1)
        val minY = minOf(y0, y1, y2).toInt().coerceAtLeast(0)
        val maxY = maxOf(y0, y1, y2).toInt().coerceAtMost(h - 1)
        for (py in minY..maxY) {
            for (px in minX..maxX) {
                val pxf = px + 0.5f
                val pyf = py + 0.5f
                val d1 = sign(pxf, pyf, x0, y0, x1, y1)
                val d2 = sign(pxf, pyf, x1, y1, x2, y2)
                val d3 = sign(pxf, pyf, x2, y2, x0, y0)
                val hasNeg = (d1 < 0) || (d2 < 0) || (d3 < 0)
                val hasPos = (d1 > 0) || (d2 > 0) || (d3 > 0)
                if (!(hasNeg && hasPos)) pixels[py * w + px] = col
            }
        }
    }

    private fun sign(px: Float, py: Float, x1: Float, y1: Float, x2: Float, y2: Float): Float =
        (px - x2) * (y1 - y2) - (x1 - x2) * (py - y2)

    fun addOutline(outlineCol: Int = 0xFF171219.toInt()): PixelArtCanvas {
        val copy = pixels.clone()
        for (y in 0 until h) {
            for (x in 0 until w) {
                if ((copy[y * w + x] ushr 24) >= 128) continue
                val adj = (x > 0 && (copy[y * w + (x - 1)] ushr 24) >= 128) ||
                    (x < w - 1 && (copy[y * w + (x + 1)] ushr 24) >= 128) ||
                    (y > 0 && (copy[(y - 1) * w + x] ushr 24) >= 128) ||
                    (y < h - 1 && (copy[(y + 1) * w + x] ushr 24) >= 128)
                if (adj) pixels[y * w + x] = outlineCol
            }
        }
        return this
    }

    fun speckledShade(colFrom: Int, colTo: Int, seed: Int = 7): PixelArtCanvas {
        for (y in 0 until h) {
            for (x in 0 until w) {
                if (pixels[y * w + x] == colFrom && ((x * 31 + y * 17 + seed) and 7) == 0) {
                    pixels[y * w + x] = colTo
                }
            }
        }
        return this
    }

    fun build(): PixelSprite = PixelSprite(w, h, pixels)

    companion object {
        fun col(hex: Long): Int = hex.toInt()
        fun dist(x0: Float, y0: Float, x1: Float, y1: Float): Float = hypot(x1 - x0, y1 - y0)
    }
}
