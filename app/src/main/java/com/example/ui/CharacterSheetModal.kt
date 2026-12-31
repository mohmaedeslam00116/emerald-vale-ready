package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.HeroAttribute
import com.example.data.ItemCatalog
import com.example.data.PerkCatalog
import com.example.data.PerkDef
import com.example.data.PlayerProgressEntity
import com.example.game.CharacterPortraitAtlas
import com.example.ui.theme.CeruleanGem
import com.example.ui.theme.DarkWood
import com.example.ui.theme.EmeraldCrest
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.MossBorder
import com.example.ui.theme.MossCard
import com.example.ui.theme.MossSlate
import com.example.ui.theme.MutedSage
import com.example.ui.theme.PixelInk
import com.example.ui.theme.SoftCream
import kotlinx.coroutines.delay

@Composable
fun CharacterSheetOverlay(
    language: AppLanguage,
    progress: PlayerProgressEntity,
    onAllocateAttribute: (HeroAttribute) -> Unit,
    onUnlockPerk: (PerkDef) -> Unit,
    onClose: () -> Unit
) {
    val str = AppStrings.of(language)
    var showPerksTab by remember { mutableStateOf(false) }
    var blink by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(3200)
            blink = true
            delay(150)
            blink = false
        }
    }

    val derived = ItemCatalog.computeDerivedStats(
        level = progress.level,
        baseAtk = progress.baseAtk,
        baseDef = progress.baseDef,
        baseMaxHp = progress.baseMaxHp,
        equippedWeaponId = progress.equippedWeaponId,
        equippedArmorId = progress.equippedArmorId,
        mightPoints = progress.mightPoints,
        guardPoints = progress.guardPoints,
        vitalityPoints = progress.vitalityPoints,
        spiritPoints = progress.spiritPoints
    )
    val unlockedSet = progress.unlockedPerksSet()
    val readyPerks = PerkCatalog.readyCount(progress)
    val heroPortrait = remember(progress.equippedArmorId, blink) {
        CharacterPortraitAtlas.getHeroPortrait(progress.equippedArmorId, blink)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC908110C))
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("hero_sheet_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 880.dp)
                .ornateWoodFrame(
                    cornerRadius = 10.dp,
                    borderColor = HarvestGold,
                    innerWell = MossSlate,
                    showRivets = true
                )
                .padding(14.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Shield, contentDescription = null, tint = HarvestGold, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = str.heroSheetTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = HarvestGold
                )
                Spacer(modifier = Modifier.width(12.dp))
                if (progress.statPoints > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(HarvestGold)
                            .border(1.5.dp, PixelInk, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${progress.statPoints} ${str.statPointsLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PixelInk,
                            fontSize = 10.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("hero_sheet_close")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = str.closeLabel, tint = SoftCream)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Landscape Split-Pane Body
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                // LEFT PANE: Large Live-Geared Pixel Portrait + Derived Totals
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .width(230.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MossCard)
                        .border(2.dp, MossBorder, RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(104.dp)
                            .ornateWoodFrame(
                                cornerRadius = 8.dp,
                                borderColor = HarvestGold,
                                innerWell = Color(0xFF13261D),
                                showRivets = true
                            )
                            .padding(4.dp)
                    ) {
                        Image(
                            bitmap = heroPortrait,
                            contentDescription = "Hero portrait wearing current gear",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                            filterQuality = FilterQuality.None
                        )
                    }

                    Text(
                        text = "LV ${progress.level}  •  ${ItemCatalog.get(progress.equippedArmorId)?.nameFor(language) ?: "-"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = HarvestGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Derived Totals Grid
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        HeroStatRow("ATK", "${derived.atk}", Color(0xFFFFB56B))
                        HeroStatRow("DEF", "${derived.def}", CeruleanGem)
                        HeroStatRow("HP", "${progress.hp}/${derived.maxHp}", Color(0xFFFF7A85))
                        HeroStatRow("MP", "${progress.mp}/${derived.maxMp}", Color(0xFFC084FC))
                        HeroStatRow(str.spellLabel, "+${derived.spellBonus}", Color(0xFF9EE7FF))
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        text = "${str.activePerksLabel}: ${unlockedSet.size}/${PerkCatalog.all.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldCrest
                    )
                }

                // RIGHT PANE: Tabs (Attributes / Perks)
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ModalTab(
                            label = if (progress.statPoints > 0) "${str.tabAttributes} (+${progress.statPoints})" else str.tabAttributes,
                            selected = !showPerksTab,
                            onClick = { showPerksTab = false },
                            modifier = Modifier.weight(1f).testTag("hero_tab_attributes")
                        )
                        ModalTab(
                            label = if (readyPerks > 0) "${str.tabPerks} ($readyPerks!)" else str.tabPerks,
                            selected = showPerksTab,
                            onClick = { showPerksTab = true },
                            modifier = Modifier.weight(1f).testTag("hero_tab_perks")
                        )
                    }

                    if (!showPerksTab) {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(HeroAttribute.entries) { attr ->
                                val pts = PerkCatalog.pointsFor(progress, attr)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MossCard)
                                        .border(1.5.dp, MossBorder, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = attr.labelFor(language),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = SoftCream
                                            )
                                            Text(
                                                text = "$pts",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = HarvestGold
                                            )
                                        }
                                        Text(
                                            text = attr.bonusFor(language),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedSage,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    val canSpend = progress.statPoints > 0
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (canSpend) EmeraldDeep else DarkWood)
                                            .border(2.dp, if (canSpend) HarvestGold else MossBorder, RoundedCornerShape(8.dp))
                                            .clickable(enabled = canSpend) { onAllocateAttribute(attr) }
                                            .testTag("alloc_${attr.id}_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = "Invest point in ${attr.labelFor(language)}",
                                            tint = if (canSpend) HarvestGold else MutedSage
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(PerkCatalog.all, key = { it.id }) { perk ->
                                val isUnlocked = perk.id in unlockedSet
                                val canUnlock = PerkCatalog.canUnlock(progress, perk)
                                val borderCol = when {
                                    isUnlocked -> EmeraldCrest
                                    canUnlock -> HarvestGold
                                    else -> MossBorder
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isUnlocked) Color(0xFF143628) else MossCard)
                                        .border(1.5.dp, borderCol, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    Icon(
                                        imageVector = when {
                                            isUnlocked -> Icons.Filled.CheckCircle
                                            canUnlock -> Icons.Filled.AutoAwesome
                                            else -> Icons.Filled.Lock
                                        },
                                        contentDescription = null,
                                        tint = borderCol,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = perk.titleFor(language),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isUnlocked || canUnlock) SoftCream else MutedSage
                                        )
                                        Text(
                                            text = perk.descFor(language),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isUnlocked || canUnlock) SoftCream.copy(alpha = 0.85f) else MutedSage,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    if (canUnlock) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(HarvestGold)
                                                .border(2.dp, PixelInk, RoundedCornerShape(8.dp))
                                                .clickable { onUnlockPerk(perk) }
                                                .padding(horizontal = 12.dp)
                                                .testTag("unlock_${perk.id}_btn")
                                        ) {
                                            Text(
                                                text = str.unlockPerkBtn,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PixelInk
                                            )
                                        }
                                    } else {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = if (isUnlocked) str.perkUnlockedLabel else str.perkLockedLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = borderCol
                                            )
                                            Text(
                                                text = perk.requirementLabel(language),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MutedSage,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStatRow(label: String, value: String, accent: Color) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0x55000000))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedSage,
            fontSize = 10.sp
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = accent,
            fontSize = 11.sp
        )
    }
}
