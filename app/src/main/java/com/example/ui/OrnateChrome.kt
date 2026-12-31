package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonHeart
import com.example.ui.theme.DarkWood
import com.example.ui.theme.DeepPine
import com.example.ui.theme.GoldDark
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.PixelInk
import com.example.ui.theme.SoftCream
import com.example.ui.theme.WarmWood
import com.example.ui.theme.WoodBevel

/**
 * Reusable 16-bit carved wood & gilded brass frame with dark pixel outline,
 * top bevel highlight, inner recessed border, and four golden corner rivets.
 */
fun Modifier.ornateWoodFrame(
    cornerRadius: Dp = 8.dp,
    borderColor: Color = HarvestGold,
    fillTop: Color = WarmWood,
    fillBottom: Color = DarkWood,
    innerWell: Color? = Color(0xE8101C15),
    showRivets: Boolean = true
): Modifier = this.drawWithCache {
    val cr = cornerRadius.toPx()
    val outerStroke = 2.dp.toPx()
    val rimInset = outerStroke
    val woodThickness = 3.5.dp.toPx()
    val rivetSize = 2.6.dp.toPx()
    val rivetOffset = 4.2.dp.toPx()

    val woodBrush = Brush.verticalGradient(
        colors = listOf(fillTop, fillBottom),
        startY = 0f,
        endY = size.height
    )
    val goldBrush = Brush.verticalGradient(
        colors = listOf(borderColor, GoldDark),
        startY = 0f,
        endY = size.height
    )

    onDrawBehind {
        // 1. Dark pixel outer border shadow
        drawRoundRect(
            color = PixelInk,
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = CornerRadius(cr, cr)
        )
        // 2. Carved wood rim body
        drawRoundRect(
            brush = woodBrush,
            topLeft = Offset(rimInset, rimInset),
            size = Size(
                (size.width - rimInset * 2f).coerceAtLeast(0f),
                (size.height - rimInset * 2f).coerceAtLeast(0f)
            ),
            cornerRadius = CornerRadius((cr - rimInset).coerceAtLeast(2f), (cr - rimInset).coerceAtLeast(2f))
        )
        // 3. Top wood bevel sheen
        drawRoundRect(
            color = WoodBevel.copy(alpha = 0.55f),
            topLeft = Offset(rimInset + 1f, rimInset + 1f),
            size = Size(
                (size.width - (rimInset + 1f) * 2f).coerceAtLeast(0f),
                (size.height - (rimInset + 1f) * 2f).coerceAtLeast(0f)
            ),
            cornerRadius = CornerRadius((cr - rimInset).coerceAtLeast(2f), (cr - rimInset).coerceAtLeast(2f)),
            style = Stroke(width = 1.2.dp.toPx())
        )
        // 4. Inner recessed dark pine well (when provided)
        if (innerWell != null) {
            val wInset = rimInset + woodThickness
            val wellW = (size.width - wInset * 2f).coerceAtLeast(0f)
            val wellH = (size.height - wInset * 2f).coerceAtLeast(0f)
            val wellCr = (cr - wInset).coerceAtLeast(2f)
            drawRoundRect(
                color = innerWell,
                topLeft = Offset(wInset, wInset),
                size = Size(wellW, wellH),
                cornerRadius = CornerRadius(wellCr, wellCr)
            )
            // Gilded inner hairline trim
            drawRoundRect(
                brush = goldBrush,
                topLeft = Offset(wInset, wInset),
                size = Size(wellW, wellH),
                cornerRadius = CornerRadius(wellCr, wellCr),
                style = Stroke(width = 1.25.dp.toPx())
            )
        } else {
            // Gold trim directly along outer rim for solid wood buttons
            drawRoundRect(
                brush = goldBrush,
                topLeft = Offset(rimInset + 1.5f, rimInset + 1.5f),
                size = Size(
                    (size.width - (rimInset + 1.5f) * 2f).coerceAtLeast(0f),
                    (size.height - (rimInset + 1.5f) * 2f).coerceAtLeast(0f)
                ),
                cornerRadius = CornerRadius((cr - rimInset).coerceAtLeast(2f), (cr - rimInset).coerceAtLeast(2f)),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }
        // 5. Four tiny pixel-square brass corner rivets
        if (showRivets && size.width > 30.dp.toPx() && size.height > 26.dp.toPx()) {
            val corners = listOf(
                Offset(rivetOffset, rivetOffset),
                Offset(size.width - rivetOffset - rivetSize, rivetOffset),
                Offset(rivetOffset, size.height - rivetOffset - rivetSize),
                Offset(size.width - rivetOffset - rivetSize, size.height - rivetOffset - rivetSize)
            )
            corners.forEach { pos ->
                drawRect(
                    color = PixelInk,
                    topLeft = Offset(pos.x - 0.7f, pos.y - 0.7f),
                    size = Size(rivetSize + 1.4f, rivetSize + 1.4f)
                )
                drawRect(
                    color = borderColor,
                    topLeft = pos,
                    size = Size(rivetSize, rivetSize)
                )
            }
        }
    }
}

@Composable
fun OrnatePanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 10.dp,
    borderColor: Color = HarvestGold,
    innerWell: Color? = Color(0xEC112018),
    contentPadding: Dp = 12.dp,
    showRivets: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .ornateWoodFrame(
                cornerRadius = cornerRadius,
                borderColor = borderColor,
                innerWell = innerWell,
                showRivets = showRivets
            )
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun OrnateIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color = HarvestGold,
    fillTop: Color = WarmWood,
    fillBottom: Color = DarkWood,
    badgeText: String? = null,
    badgeColor: Color = HarvestGold,
    active: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .ornateWoodFrame(
                cornerRadius = 8.dp,
                borderColor = if (active) Color(0xFFFFE585) else borderColor,
                fillTop = if (active) Color(0xFF6F4B2B) else fillTop,
                fillBottom = fillBottom,
                innerWell = if (active) Color(0xE81C3226) else Color(0xE8111F17),
                showRivets = true
            )
            .clickable(onClick = onClick)
    ) {
        content()
        if (badgeText != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 1.dp, end = 1.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(badgeColor)
                    .padding(horizontal = 3.5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = PixelInk,
                    fontSize = 8.sp,
                    lineHeight = 9.sp
                )
            }
        }
    }
}

/**
 * 16-bit crisp pixel heart meter supporting full, half, and empty containers
 * with subtle heartbeat pulse when health falls below 25%.
 */
@Composable
fun PixelHeartMeter(
    hp: Int,
    maxHp: Int,
    modifier: Modifier = Modifier,
    maxHeartsDisplayed: Int = 6
) {
    val safeMax = maxOf(1, maxHp)
    val ratio = (hp.toFloat() / safeMax).coerceIn(0f, 1f)
    val isLowHp = ratio in 0.001f..0.25f

    val pulseScale by rememberInfiniteTransition(label = "heart_pulse").animateFloat(
        initialValue = 1f,
        targetValue = if (isLowHp) 1.18f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heart_scale"
    )

    // Map total HP ratio smoothly across N heart containers (each = 2 half-units)
    val totalHalfUnits = maxHeartsDisplayed * 2
    val filledHalfUnits = ((ratio * totalHalfUnits) + 0.001f).toInt().coerceIn(0, totalHalfUnits)

    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        for (i in 0 until maxHeartsDisplayed) {
            val state = when {
                filledHalfUnits >= (i + 1) * 2 -> 2 // full
                filledHalfUnits == i * 2 + 1 -> 1   // half
                else -> 0                            // empty
            }
            PixelHeartGlyph(
                fillState = state,
                modifier = Modifier
                    .size(14.dp)
                    .graphicsLayer {
                        if (isLowHp && state > 0) {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                    }
            )
        }
    }
}

private val HEART_GRID = arrayOf(
    ".OO.OO.",
    "OHHOFHO",
    "OHFFFFO",
    "OFFFFFO",
    ".OFFFO.",
    "..OFO..",
    "...O..."
)

@Composable
private fun PixelHeartGlyph(
    fillState: Int, // 0 empty, 1 half, 2 full
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cols = 7
        val rows = 7
        val pw = size.width / cols
        val ph = size.height / rows
        for (y in 0 until rows) {
            for (x in 0 until cols) {
                val ch = HEART_GRID[y][x]
                if (ch == '.') continue
                val color = when (ch) {
                    'O' -> PixelInk
                    else -> {
                        val isFilled = fillState == 2 || (fillState == 1 && x <= 3)
                        if (!isFilled) {
                            Color(0xFF2B1C1E)
                        } else if (ch == 'H') {
                            Color(0xFFFFB3BC)
                        } else if (y >= 4) {
                            CrimsonDark
                        } else {
                            CrimsonHeart
                        }
                    }
                }
                drawRect(
                    color = color,
                    topLeft = Offset(x * pw, y * ph),
                    size = Size(pw + 0.4f, ph + 0.4f)
                )
            }
        }
    }
}

/**
 * Full-screen subtle pulsing crimson radial edge vignette displayed when HP <= 25%.
 */
@Composable
fun LowHpVignetteOverlay(
    hp: Int,
    maxHp: Int,
    modifier: Modifier = Modifier
) {
    val ratio = (hp.toFloat() / maxOf(1, maxHp)).coerceIn(0f, 1f)
    if (ratio <= 0f || ratio > 0.25f) return

    val pulseAlpha by rememberInfiniteTransition(label = "low_hp_vignette").animateFloat(
        initialValue = 0.14f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(620, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "vignette_alpha"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val radius = maxOf(size.width, size.height) * 0.72f
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.Transparent,
                    CrimsonHeart.copy(alpha = pulseAlpha * 0.65f),
                    CrimsonDark.copy(alpha = pulseAlpha)
                ),
                center = Offset(size.width / 2f, size.height / 2f),
                radius = radius
            )
        )
    }
}
