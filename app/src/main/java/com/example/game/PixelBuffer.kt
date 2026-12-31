package com.example.game

import android.graphics.Bitmap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

class PixelSprite(
    val width: Int,
    val height: Int,
    val pixels: IntArray
) {
    fun getPixel(x: Int, y: Int): Int {
        if (x !in 0 until width || y !in 0 until height) return 0
        return pixels[y * width + x]
    }

    fun flippedX(): PixelSprite {
        val out = IntArray(width * height)
        for (y in 0 until height) {
            val rowOff = y * width
            for (x in 0 until width) {
                out[rowOff + (width - 1 - x)] = pixels[rowOff + x]
            }
        }
        return PixelSprite(width, height, out)
    }

    fun flashWhite(flashColor: Int = 0xFFFFFAF0.toInt()): PixelSprite {
        val out = IntArray(width * height)
        for (i in pixels.indices) {
            out[i] = if ((pixels[i] ushr 24) > 32) flashColor else 0
        }
        return PixelSprite(width, height, out)
    }

    fun toBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bmp.setPixels(pixels, 0, width, 0, 0, width, height)
        return bmp
    }

    companion object {
        fun fromBitmap(bmp: Bitmap): PixelSprite {
            val w = bmp.width
            val h = bmp.height
            val arr = IntArray(w * h)
            bmp.getPixels(arr, 0, w, 0, 0, w, h)
            return PixelSprite(w, h, arr)
        }
    }
}

class PixelBuffer(
    var width: Int = 426,
    var height: Int = 240
) {
    var pixels: IntArray = IntArray(width * height)
        private set
    var bitmap: Bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        private set

    fun ensureSize(newW: Int, newH: Int) {
        val cw = newW.coerceIn(240, 720)
        val ch = newH.coerceIn(180, 320)
        if (cw == width && ch == height) return
        width = cw
        height = ch
        pixels = IntArray(cw * ch)
        bitmap = Bitmap.createBitmap(cw, ch, Bitmap.Config.ARGB_8888)
    }

    fun clear(argb: Int) {
        pixels.fill(argb)
    }

    fun flushToBitmap() {
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
    }

    fun setPixel(x: Int, y: Int, argb: Int) {
        if (x !in 0 until width || y !in 0 until height) return
        val a = argb ushr 24
        if (a == 0) return
        val idx = y * width + x
        if (a == 255) {
            pixels[idx] = argb
        } else {
            pixels[idx] = blend(pixels[idx], argb, a)
        }
    }

    fun setPixelDithered(x: Int, y: Int, argb: Int, strength: Float) {
        if (x !in 0 until width || y !in 0 until height) return
        val threshold = BAYER_4X4[(y and 3) * 4 + (x and 3)] / 16f
        if (strength > threshold) {
            pixels[y * width + x] = argb or (0xFF shl 24)
        }
    }

    fun fillRect(x: Int, y: Int, w: Int, h: Int, argb: Int) {
        val x0 = x.coerceAtLeast(0)
        val y0 = y.coerceAtLeast(0)
        val x1 = (x + w).coerceAtMost(width)
        val y1 = (y + h).coerceAtMost(height)
        val a = argb ushr 24
        if (a == 0 || x0 >= x1 || y0 >= y1) return
        if (a == 255) {
            for (py in y0 until y1) {
                val off = py * width
                for (px in x0 until x1) pixels[off + px] = argb
            }
        } else {
            for (py in y0 until y1) {
                val off = py * width
                for (px in x0 until x1) pixels[off + px] = blend(pixels[off + px], argb, a)
            }
        }
    }

    fun fillRectDithered(x: Int, y: Int, w: Int, h: Int, argb: Int, density: Float) {
        val x0 = x.coerceAtLeast(0)
        val y0 = y.coerceAtLeast(0)
        val x1 = (x + w).coerceAtMost(width)
        val y1 = (y + h).coerceAtMost(height)
        if (x0 >= x1 || y0 >= y1) return
        for (py in y0 until y1) {
            val rowBayer = (py and 3) * 4
            val off = py * width
            for (px in x0 until x1) {
                if (density > BAYER_4X4[rowBayer + (px and 3)] / 16f) {
                    pixels[off + px] = argb or (0xFF shl 24)
                }
            }
        }
    }

    fun drawRectBorder(x: Int, y: Int, w: Int, h: Int, argb: Int) {
        fillRect(x, y, w, 1, argb)
        fillRect(x, y + h - 1, w, 1, argb)
        fillRect(x, y, 1, h, argb)
        fillRect(x + w - 1, y, 1, h, argb)
    }

    fun fillOval(cx: Int, cy: Int, rx: Int, ry: Int, argb: Int, ditherAlpha: Float = 1f) {
        if (rx <= 0 || ry <= 0) return
        val x0 = (cx - rx).coerceAtLeast(0)
        val x1 = (cx + rx).coerceAtMost(width - 1)
        val y0 = (cy - ry).coerceAtLeast(0)
        val y1 = (cy + ry).coerceAtMost(height - 1)
        val invRx2 = 1f / (rx * rx).toFloat()
        val invRy2 = 1f / (ry * ry).toFloat()
        val a = argb ushr 24
        for (py in y0..y1) {
            val dy = py - cy
            val dy2 = dy * dy * invRy2
            val rowBayer = (py and 3) * 4
            val off = py * width
            for (px in x0..x1) {
                val dx = px - cx
                if (dx * dx * invRx2 + dy2 <= 1f) {
                    if (ditherAlpha >= 0.99f) {
                        if (a == 255) pixels[off + px] = argb
                        else pixels[off + px] = blend(pixels[off + px], argb, a)
                    } else if (ditherAlpha > BAYER_4X4[rowBayer + (px and 3)] / 16f) {
                        pixels[off + px] = if (a == 255) argb else blend(pixels[off + px], argb, a)
                    }
                }
            }
        }
    }

    fun drawCircleStepped(
        cx: Int,
        cy: Int,
        radius: Int,
        thickness: Int,
        argb: Int,
        ditherStrength: Float = 1f
    ) {
        if (radius <= 0) return
        val outer = radius + thickness / 2
        val inner = (outer - thickness).coerceAtLeast(0)
        val outer2 = outer * outer
        val inner2 = inner * inner
        val x0 = (cx - outer).coerceAtLeast(0)
        val x1 = (cx + outer).coerceAtMost(width - 1)
        val y0 = (cy - outer).coerceAtLeast(0)
        val y1 = (cy + outer).coerceAtMost(height - 1)
        val a = argb ushr 24
        for (py in y0..y1) {
            val dy = py - cy
            val dy2 = dy * dy
            val rowBayer = (py and 3) * 4
            val off = py * width
            for (px in x0..x1) {
                val dx = px - cx
                val d2 = dx * dx + dy2
                if (d2 in inner2..outer2) {
                    if (ditherStrength >= 0.99f || ditherStrength > BAYER_4X4[rowBayer + (px and 3)] / 16f) {
                        pixels[off + px] = if (a == 255) argb else blend(pixels[off + px], argb, a)
                    }
                }
            }
        }
    }

    fun drawLine(x0: Int, y0: Int, x1: Int, y1: Int, argb: Int, thickness: Int = 1) {
        var cx = x0
        var cy = y0
        val dx = abs(x1 - x0)
        val dy = -abs(y1 - y0)
        val sx = if (x0 < x1) 1 else -1
        val sy = if (y0 < y1) 1 else -1
        var err = dx + dy
        val half = thickness / 2
        while (true) {
            if (thickness <= 1) {
                setPixel(cx, cy, argb)
            } else {
                fillRect(cx - half, cy - half, thickness, thickness, argb)
            }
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

    fun drawDiamond(cx: Int, cy: Int, r: Int, argb: Int, fill: Boolean = false) {
        if (r <= 0) return
        if (fill) {
            for (dy in -r..r) {
                val span = r - abs(dy)
                fillRect(cx - span, cy + dy, span * 2 + 1, 1, argb)
            }
        } else {
            drawLine(cx, cy - r, cx + r, cy, argb)
            drawLine(cx + r, cy, cx, cy + r, argb)
            drawLine(cx, cy + r, cx - r, cy, argb)
            drawLine(cx - r, cy, cx, cy - r, argb)
        }
    }

    fun fillDitheredGlow(cx: Int, cy: Int, radius: Int, argb: Int, maxOpacity: Float = 0.42f) {
        if (radius <= 0) return
        val x0 = (cx - radius).coerceAtLeast(0)
        val x1 = (cx + radius).coerceAtMost(width - 1)
        val y0 = (cy - radius).coerceAtLeast(0)
        val y1 = (cy + radius).coerceAtMost(height - 1)
        val rF = radius.toFloat()
        val rgb = argb and 0x00FFFFFF
        for (py in y0..y1) {
            val dy = py - cy
            val rowBayer = (py and 3) * 4
            val off = py * width
            for (px in x0..x1) {
                val dx = px - cx
                val d = hypot(dx.toFloat(), dy.toFloat())
                if (d < rF) {
                    val falloff = 1f - (d / rF)
                    val level = falloff * falloff
                    val bayer = BAYER_4X4[rowBayer + (px and 3)] / 16f
                    if (level > bayer * 0.85f) {
                        val alpha = (maxOpacity * (0.45f + 0.55f * falloff) * 255f).toInt().coerceIn(0, 255)
                        pixels[off + px] = blend(pixels[off + px], rgb or (alpha shl 24), alpha)
                    }
                }
            }
        }
    }

    fun applyDitheredVignette(focusX: Int, focusY: Int, innerR: Float, outerR: Float, darkRgb: Int) {
        val span = (outerR - innerR).coerceAtLeast(1f)
        for (py in 0 until height) {
            val dy = py - focusY
            val rowBayer = (py and 3) * 4
            val off = py * width
            for (px in 0 until width) {
                val dx = px - focusX
                val d = hypot(dx.toFloat(), dy.toFloat())
                if (d > innerR) {
                    val t = ((d - innerR) / span).coerceIn(0f, 1f)
                    val bayer = BAYER_4X4[rowBayer + (px and 3)] / 16f
                    val bands = when {
                        t > 0.82f -> 0.62f
                        t > 0.58f -> 0.42f
                        t > 0.32f -> 0.24f
                        else -> 0.12f
                    }
                    if (t > bayer * 0.92f) {
                        val alpha = (bands * 255f).toInt()
                        pixels[off + px] = blend(pixels[off + px], darkRgb, alpha)
                    }
                }
            }
        }
    }

    fun applyDitheredTint(tintRgb: Int, opacity: Float) {
        val alpha = (opacity.coerceIn(0f, 1f) * 255f).toInt()
        if (alpha <= 2) return
        val rgb = tintRgb and 0x00FFFFFF
        for (py in 0 until height) {
            val rowBayer = (py and 3) * 4
            val off = py * width
            for (px in 0 until width) {
                val bayer = BAYER_4X4[rowBayer + (px and 3)] / 16f
                if (opacity * 1.45f > bayer * 0.85f) {
                    pixels[off + px] = blend(pixels[off + px], rgb, alpha)
                }
            }
        }
    }

    fun drawPixelSlashArc(
        cx: Int,
        cy: Int,
        innerR: Float,
        outerR: Float,
        startDeg: Float,
        sweepDeg: Float,
        glowArgb: Int,
        midArgb: Int,
        coreArgb: Int,
        fade: Float
    ) {
        if (abs(sweepDeg) < 2f || fade <= 0.05f) return
        val maxR = outerR.toInt() + 2
        val x0 = (cx - maxR).coerceAtLeast(0)
        val x1 = (cx + maxR).coerceAtMost(width - 1)
        val y0 = (cy - maxR).coerceAtLeast(0)
        val y1 = (cy + maxR).coerceAtMost(height - 1)
        val sweepSign = if (sweepDeg >= 0f) 1f else -1f
        val absSweep = abs(sweepDeg)

        for (py in y0..y1) {
            val dy = (py - cy).toFloat()
            val rowBayer = (py and 3) * 4
            val off = py * width
            for (px in x0..x1) {
                val dx = (px - cx).toFloat()
                val dist = hypot(dx, dy)
                if (dist < innerR || dist > outerR) continue

                var deg = (Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble()))).toFloat()
                var delta = (deg - startDeg) * sweepSign
                while (delta < 0f) delta += 360f
                while (delta >= 360f) delta -= 360f
                if (delta > absSweep) continue

                // 0 = tail, 1 = leading blade edge
                val tArc = (delta / absSweep).coerceIn(0f, 1f)
                // Taper crescent thickness from thin tail to wide leading edge
                val localWidthFrac = 0.25f + 0.75f * sin(tArc * PI * 0.65).toFloat()
                val band = outerR - innerR
                val localInner = outerR - band * localWidthFrac
                if (dist < localInner) continue

                val bayer = BAYER_4X4[rowBayer + (px and 3)] / 16f
                val vis = (0.28f + 0.72f * tArc) * fade
                if (vis < bayer * 0.78f) continue

                val radialPos = (dist - localInner) / (outerR - localInner).coerceAtLeast(1f)
                val color = when {
                    tArc > 0.78f && radialPos > 0.56f -> coreArgb
                    radialPos > 0.42f && tArc > 0.28f -> midArgb
                    else -> glowArgb
                }
                pixels[off + px] = color or (0xFF shl 24)
            }
        }
    }

    fun blit(
        sprite: PixelSprite,
        dstX: Int,
        dstY: Int,
        flipX: Boolean = false,
        alpha: Float = 1f,
        tintColor: Int = 0,
        tintMode: Int = TINT_NONE
    ) {
        val sw = sprite.width
        val sh = sprite.height
        val xStart = dstX.coerceAtLeast(0)
        val yStart = dstY.coerceAtLeast(0)
        val xEnd = (dstX + sw).coerceAtMost(width)
        val yEnd = (dstY + sh).coerceAtMost(height)
        if (xStart >= xEnd || yStart >= yEnd || alpha <= 0.01f) return
        val src = sprite.pixels
        val alphaScale = alpha.coerceIn(0f, 1f)
        val tintRgb = tintColor and 0x00FFFFFF
        val tintA = (tintColor ushr 24) / 255f

        for (py in yStart until yEnd) {
            val sy = py - dstY
            val dstRow = py * width
            val srcRow = sy * sw
            val rowBayer = (py and 3) * 4
            for (px in xStart until xEnd) {
                val rawSx = px - dstX
                val sx = if (flipX) sw - 1 - rawSx else rawSx
                val sp = src[srcRow + sx]
                val sa = sp ushr 24
                if (sa < 128) continue

                if (alphaScale < 0.96f && alphaScale < BAYER_4X4[rowBayer + (px and 3)] / 16f) {
                    continue
                }
                val finalCol = when (tintMode) {
                    TINT_SRC_IN -> tintRgb or (0xFF shl 24)
                    TINT_SRC_ATOP -> blend(sp, tintRgb, (tintA * 255f).toInt())
                    else -> sp
                }
                pixels[dstRow + px] = finalCol
            }
        }
    }

    fun blitScaledNearest(
        sprite: PixelSprite,
        centerX: Int,
        bottomY: Int,
        scaleX: Float,
        scaleY: Float,
        flipX: Boolean = false
    ) {
        val dw = (sprite.width * scaleX).roundToInt().coerceAtLeast(1)
        val dh = (sprite.height * scaleY).roundToInt().coerceAtLeast(1)
        val dstX0 = centerX - dw / 2
        val dstY0 = bottomY - dh
        val xStart = dstX0.coerceAtLeast(0)
        val yStart = dstY0.coerceAtLeast(0)
        val xEnd = (dstX0 + dw).coerceAtMost(width)
        val yEnd = (dstY0 + dh).coerceAtMost(height)
        val sw = sprite.width
        val sh = sprite.height
        val src = sprite.pixels

        for (py in yStart until yEnd) {
            val sy = ((py - dstY0) * sh / dh).coerceIn(0, sh - 1)
            val srcRow = sy * sw
            val dstRow = py * width
            for (px in xStart until xEnd) {
                val rawSx = ((px - dstX0) * sw / dw).coerceIn(0, sw - 1)
                val sx = if (flipX) sw - 1 - rawSx else rawSx
                val sp = src[srcRow + sx]
                if ((sp ushr 24) >= 128) {
                    pixels[dstRow + px] = sp
                }
            }
        }
    }

    fun blitRotatedNearest(
        sprite: PixelSprite,
        centerX: Int,
        centerY: Int,
        angleDeg: Float,
        scale: Float = 1f,
        alpha: Float = 1f,
        flashWhite: Boolean = false
    ) {
        val sw = sprite.width
        val sh = sprite.height
        val halfDiag = (hypot(sw.toFloat(), sh.toFloat()) * 0.5f * scale).toInt() + 2
        val xStart = (centerX - halfDiag).coerceAtLeast(0)
        val xEnd = (centerX + halfDiag).coerceAtMost(width - 1)
        val yStart = (centerY - halfDiag).coerceAtLeast(0)
        val yEnd = (centerY + halfDiag).coerceAtMost(height - 1)
        val rad = (-angleDeg * PI / 180.0).toFloat()
        val cosA = cos(rad)
        val sinA = sin(rad)
        val invScale = 1f / scale.coerceAtLeast(0.1f)
        val cxSrc = sw * 0.5f
        val cySrc = sh * 0.5f
        val src = sprite.pixels

        for (py in yStart..yEnd) {
            val dy = (py - centerY).toFloat()
            val rowBayer = (py and 3) * 4
            val dstRow = py * width
            for (px in xStart..xEnd) {
                val dx = (px - centerX).toFloat()
                val sx = floor((dx * cosA - dy * sinA) * invScale + cxSrc).toInt()
                val sy = floor((dx * sinA + dy * cosA) * invScale + cySrc).toInt()
                if (sx !in 0 until sw || sy !in 0 until sh) continue
                val sp = src[sy * sw + sx]
                if ((sp ushr 24) < 128) continue
                if (alpha < 0.96f && alpha < BAYER_4X4[rowBayer + (px and 3)] / 16f) continue
                pixels[dstRow + px] = if (flashWhite) 0xFFFFFAF0.toInt() else sp
            }
        }
    }

    fun drawBitmapText(
        text: String,
        centerX: Int,
        topY: Int,
        argb: Int,
        shadowArgb: Int = 0xFF171219.toInt(),
        scale: Int = 1
    ) {
        val totalW = PixelBitmapFont.measureWidth(text, scale)
        val startX = centerX - totalW / 2
        // 1px dark drop shadow
        PixelBitmapFont.draw(this, text, startX + scale, topY + scale, shadowArgb, scale)
        // Crisp 1px outline pass for high contrast over grass/stone/effects
        PixelBitmapFont.draw(this, text, startX - 1, topY, shadowArgb, scale)
        PixelBitmapFont.draw(this, text, startX + 1, topY, shadowArgb, scale)
        PixelBitmapFont.draw(this, text, startX, topY - 1, shadowArgb, scale)
        PixelBitmapFont.draw(this, text, startX, topY + 1, shadowArgb, scale)
        PixelBitmapFont.draw(this, text, startX, topY, argb, scale)
    }

    private fun blend(dst: Int, src: Int, srcAlpha: Int): Int {
        val inv = 255 - srcAlpha
        val r = (((src shr 16) and 0xFF) * srcAlpha + ((dst shr 16) and 0xFF) * inv) / 255
        val g = (((src shr 8) and 0xFF) * srcAlpha + ((dst shr 8) and 0xFF) * inv) / 255
        val b = ((src and 0xFF) * srcAlpha + (dst and 0xFF) * inv) / 255
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }

    companion object {
        const val TINT_NONE = 0
        const val TINT_SRC_IN = 1
        const val TINT_SRC_ATOP = 2

        val BAYER_4X4 = intArrayOf(
            0, 8, 2, 10,
            12, 4, 14, 6,
            3, 11, 1, 9,
            15, 7, 13, 5
        )
    }
}
