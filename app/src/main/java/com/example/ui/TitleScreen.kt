package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PlayerProgressEntity
import com.example.data.ZoneId
import com.example.ui.theme.DeepPine
import com.example.ui.theme.EmeraldCrest
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.MossBorder
import com.example.ui.theme.MossSlate
import com.example.ui.theme.PixelInk
import com.example.ui.theme.SoftCream
import kotlin.math.sin

@Composable
fun TitleScreen(
    savedProgress: PlayerProgressEntity?,
    isMuted: Boolean,
    language: com.example.data.AppLanguage,
    onContinue: () -> Unit,
    onNewGame: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val str = com.example.data.AppStrings.of(language)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_title_hero_wide_1798749428964)
    } else null

    val infinite = rememberInfiniteTransition(label = "fireflies")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "firefly_phase"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepPine)
    ) {
        // Full-bleed wide 16:9 SNES pixel landscape artwork
        AsyncImage(
            model = R.drawable.img_title_hero_wide_1798749428964,
            contentDescription = "Emerald Vale panoramic village, bridge, and dungeon archway",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Balanced side-vignette scrim so logo on left & buttons on right pop over the sunlit valley
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xC908130E),
                        0.36f to Color(0x5508130E),
                        0.62f to Color(0x3308130E),
                        1.0f to Color(0xCC08130E)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x5508130E),
                        0.5f to Color(0x0008130E),
                        1.0f to Color(0x8808130E)
                    )
                )
        )

        // Drifting golden fireflies
        Canvas(modifier = Modifier.fillMaxSize()) {
            val seeds = listOf(
                0.18f to 0.32f, 0.36f to 0.68f, 0.48f to 0.44f,
                0.56f to 0.72f, 0.68f to 0.36f, 0.80f to 0.64f,
                0.28f to 0.52f, 0.74f to 0.24f, 0.44f to 0.28f
            )
            seeds.forEachIndexed { idx, (fx, fy) ->
                val driftX = sin(phase + idx * 1.1f) * 28f
                val driftY = sin(phase * 1.3f + idx * 0.8f) * 16f
                val alpha = (0.45f + 0.5f * sin(phase * 2f + idx * 1.7f)).coerceIn(0.15f, 0.95f)
                val center = Offset(size.width * fx + driftX, size.height * fy + driftY)
                drawCircle(
                    color = HarvestGold.copy(alpha = alpha * 0.28f),
                    radius = 16f,
                    center = center
                )
                drawCircle(
                    color = Color(0xFFFFF2A6).copy(alpha = alpha),
                    radius = 5f,
                    center = center
                )
            }
        }

        // Foreground horizontal layout inside safe area (clears camera notches & gesture bars)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp, vertical = 18.dp)
        ) {
            // Top-right language + sound controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xB8172820))
                        .border(2.dp, MossBorder, RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleLanguage)
                        .padding(horizontal = 12.dp)
                        .testTag("title_lang_toggle")
                ) {
                    Text(
                        text = if (language == com.example.data.AppLanguage.AR) "English" else "العربية",
                        style = MaterialTheme.typography.labelSmall,
                        color = HarvestGold
                    )
                }
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xB8172820))
                        .border(2.dp, MossBorder, CircleShape)
                        .testTag("title_sound_toggle")
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = stringResource(R.string.hud_sound),
                        tint = SoftCream
                    )
                }
            }

            // Two-column widescreen title composition
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp, bottom = 14.dp)
            ) {
                // Left: Title Crest
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.weight(1.15f)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xCC162920))
                            .border(2.dp, EmeraldCrest, RoundedCornerShape(4.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = str.titleSubtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldCrest,
                            letterSpacing = 1.4.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "EMERALD\nVALE",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 34.sp,
                            lineHeight = 42.sp,
                            shadow = Shadow(
                                color = PixelInk,
                                offset = Offset(5f, 6f),
                                blurRadius = 2f
                            )
                        ),
                        color = HarvestGold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "4 Zones  •  Spells  •  Mini-Map  •  Offline Save",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftCream.copy(alpha = 0.85f)
                    )
                }

                Spacer(modifier = Modifier.width(24.dp))

                // Right: Menu Action Buttons
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(0.95f)
                        .widthIn(max = 320.dp)
                ) {
                    if (savedProgress != null) {
                        TitleActionButton(
                            text = str.continueBtn,
                            subtitle = "Lv.${savedProgress.level} • ${ZoneId.fromId(savedProgress.currentZoneId).labelFor(language)} • ${savedProgress.gold}g",
                            primary = true,
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = PixelInk,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            onClick = onContinue,
                            modifier = Modifier.testTag("continue_button")
                        )
                    }

                    TitleActionButton(
                        text = str.newGameBtn,
                        subtitle = if (savedProgress != null) "Starts fresh local save" else "Begin your quest",
                        primary = savedProgress == null,
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                tint = if (savedProgress == null) PixelInk else SoftCream,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = onNewGame,
                        modifier = Modifier.testTag("new_game_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun TitleActionButton(
    text: String,
    subtitle: String?,
    primary: Boolean,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgBrush = if (primary) {
        Brush.verticalGradient(listOf(EmeraldCrest, EmeraldDeep))
    } else {
        Brush.verticalGradient(listOf(MossSlate.copy(alpha = 0.94f), DeepPine.copy(alpha = 0.94f)))
    }
    val borderCol = if (primary) SoftCream else MossBorder
    val contentCol = if (primary) PixelInk else SoftCream

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bgBrush)
            .border(2.5.dp, borderCol, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp, horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            icon()
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge,
                color = contentCol
            )
        }
        if (subtitle != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = contentCol.copy(alpha = if (primary) 0.85f else 0.78f),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
