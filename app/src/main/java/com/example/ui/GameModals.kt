package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.InventoryItemEntity
import com.example.data.ItemCatalog
import com.example.data.ItemType
import com.example.data.PlayerProgressEntity
import com.example.game.DialogueState
import com.example.game.EntitySpriteAtlas
import com.example.game.HudSnapshot
import com.example.ui.theme.CeruleanGem
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonHeart
import com.example.ui.theme.DarkWood
import com.example.ui.theme.DeepPine
import com.example.ui.theme.EmeraldCrest
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.MossBorder
import com.example.ui.theme.MossCard
import com.example.ui.theme.MossSlate
import com.example.ui.theme.MutedSage
import com.example.ui.theme.Parchment
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.PixelInk
import com.example.ui.theme.SoftCream
import com.example.ui.theme.WarmWood
import com.example.ui.theme.WoodBevel

@Composable
fun GameTopHud(
    hud: HudSnapshot,
    language: com.example.data.AppLanguage,
    activeQuestCount: Int,
    isMiniMapVisible: Boolean,
    miniMap: @Composable () -> Unit,
    onToggleMiniMap: () -> Unit,
    onOpenQuestLog: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenHeroSheet: () -> Unit,
    onOpenPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val str = com.example.data.AppStrings.of(language)
    val animatedMpRatio by animateFloatAsState(
        targetValue = (hud.mp.toFloat() / maxOf(1, hud.maxMp)).coerceIn(0f, 1f),
        animationSpec = tween(220),
        label = "mp_bar"
    )
    val animatedXpRatio by animateFloatAsState(
        targetValue = (hud.xp.toFloat() / maxOf(1, hud.xpToNext)).coerceIn(0f, 1f),
        animationSpec = tween(260),
        label = "xp_bar"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        // TOP-LEFT CLUSTER: Ornate Carved Wood & Gold Hero Plaque
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier
                    .ornateWoodFrame(
                        cornerRadius = 9.dp,
                        borderColor = HarvestGold,
                        innerWell = Color(0xEC0F1C15),
                        showRivets = true
                    )
                    .padding(horizontal = 12.dp, vertical = 9.dp)
            ) {
                // Tappable Level Crest Badge -> opens Hero Growth Sheet
                val pendingHeroPts = hud.statPoints + hud.readyPerksCount
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onOpenHeroSheet)
                        .testTag("hud_hero_sheet_button")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (pendingHeroPts > 0) Color(0xFF6B441B) else Color(0xFF4F341D))
                            .border(
                                width = 2.dp,
                                color = if (pendingHeroPts > 0) Color(0xFFFFE585) else HarvestGold,
                                shape = RoundedCornerShape(6.dp)
                            )
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "LV",
                                style = MaterialTheme.typography.labelSmall,
                                color = HarvestGold,
                                fontSize = 8.sp,
                                lineHeight = 9.sp
                            )
                            Text(
                                text = "${hud.level}",
                                style = MaterialTheme.typography.labelLarge,
                                color = SoftCream,
                                fontSize = 11.sp,
                                lineHeight = 12.sp
                            )
                        }
                    }
                    if (pendingHeroPts > 0) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .clip(RoundedCornerShape(6.dp))
                                .background(HarvestGold)
                                .border(1.dp, PixelInk, RoundedCornerShape(6.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "+$pendingHeroPts",
                                style = MaterialTheme.typography.labelSmall,
                                color = PixelInk,
                                fontSize = 8.sp,
                                lineHeight = 9.sp
                            )
                        }
                    }
                }

                // Pixel Hearts + MP + XP stacked meters
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PixelHeartMeter(hp = hud.hp, maxHp = hud.maxHp, maxHeartsDisplayed = 6)
                        Text(
                            text = "${hud.hp}/${hud.maxHp}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftCream,
                            fontSize = 10.sp
                        )
                    }

                    // MP bar + numeric value
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(92.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0xFF17142B))
                                .border(1.dp, PixelInk, RoundedCornerShape(2.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animatedMpRatio)
                                    .background(Color(0xFFC084FC))
                            )
                        }
                        Text(
                            text = "MP ${hud.mp}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE9D5FF),
                            fontSize = 9.sp
                        )
                    }

                    // XP bar + Gold + Keys compact row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0xFF261E11))
                                .border(1.dp, PixelInk, RoundedCornerShape(2.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animatedXpRatio)
                                    .background(HarvestGold)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.MonetizationOn,
                                contentDescription = null,
                                tint = HarvestGold,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${hud.gold}",
                                style = MaterialTheme.typography.labelSmall,
                                color = HarvestGold,
                                fontSize = 10.sp
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.VpnKey,
                                contentDescription = "Dungeon keys",
                                tint = CeruleanGem,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${hud.keys}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CeruleanGem,
                                fontSize = 10.sp
                            )
                        }
                        // Compact Time-of-Day Crest (Dawn / Day / Sunset / Night)
                        val (timeIcon, timeTint) = when (hud.timePhase) {
                            com.example.game.TimePhase.DAWN -> Icons.Filled.WbTwilight to Color(0xFFFFB28A)
                            com.example.game.TimePhase.DAY -> Icons.Filled.WbSunny to HarvestGold
                            com.example.game.TimePhase.SUNSET -> Icons.Filled.WbTwilight to Color(0xFFFF8C42)
                            com.example.game.TimePhase.NIGHT -> Icons.Filled.NightsStay to Color(0xFF9EE7FF)
                        }
                        Icon(
                            imageVector = timeIcon,
                            contentDescription = "Time of day: ${hud.timePhase.name.lowercase()}",
                            tint = timeTint,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                // Tappable Equipped Weapon & Armor Mini-Icons (compact single 48dp target)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onOpenInventory)
                        .testTag("hud_equipped_gear")
                ) {
                    EquippedMiniBadge(
                        itemId = hud.equippedWeaponId,
                        fallbackIsWeapon = true
                    )
                    EquippedMiniBadge(
                        itemId = hud.equippedArmorId,
                        fallbackIsWeapon = false
                    )
                }
            }

            // Combo badge pops cleanly under hero plaque only during active combos
            AnimatedVisibility(visible = hud.comboCount >= 2, enter = fadeIn(), exit = fadeOut()) {
                Box(
                    modifier = Modifier
                        .ornateWoodFrame(
                            cornerRadius = 6.dp,
                            borderColor = Color(0xFFFFE585),
                            fillTop = HarvestGold,
                            fillBottom = Color(0xFFB37B1A),
                            innerWell = null,
                            showRivets = false
                        )
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${hud.comboCount}x HIT!",
                        style = MaterialTheme.typography.labelSmall,
                        color = PixelInk,
                        fontSize = 10.sp
                    )
                }
            }
        }

        // TOP-RIGHT CLUSTER: Zone chip + compact icon-only dock + collapsible ornate minimap
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                OrnateIconButton(
                    onClick = onOpenQuestLog,
                    badgeText = if (activeQuestCount > 0) "$activeQuestCount" else null,
                    badgeColor = EmeraldCrest,
                    modifier = Modifier.testTag("hud_quest_pill")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = str.questLogShort,
                        tint = HarvestGold,
                        modifier = Modifier.size(20.dp)
                    )
                }

                OrnateIconButton(
                    onClick = onToggleMiniMap,
                    active = isMiniMapVisible,
                    modifier = Modifier.testTag("hud_minimap_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Map,
                        contentDescription = str.miniMapLabel,
                        tint = if (isMiniMapVisible) EmeraldCrest else MutedSage,
                        modifier = Modifier.size(20.dp)
                    )
                }

                OrnateIconButton(
                    onClick = onOpenInventory,
                    modifier = Modifier.testTag("hud_bag_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Backpack,
                        contentDescription = stringResource(R.string.hud_bag),
                        tint = HarvestGold,
                        modifier = Modifier.size(20.dp)
                    )
                }

                OrnateIconButton(
                    onClick = onOpenPause,
                    modifier = Modifier.testTag("hud_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = stringResource(R.string.hud_menu),
                        tint = SoftCream,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Compact Zone plaque tucked right below the icon dock
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color(0xD9101E17))
                    .border(1.5.dp, HarvestGold.copy(alpha = 0.65f), RoundedCornerShape(5.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = hud.zoneId.labelFor(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftCream.copy(alpha = 0.92f),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            AnimatedVisibility(
                visible = isMiniMapVisible,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                miniMap()
            }
        }

        // OPEN CENTER: Only displays Boss Bar / Zone Banner / Toast momentarily
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 2.dp)
                .widthIn(max = 360.dp)
        ) {
            if (hud.bossName != null && hud.bossMaxHp > 0) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .ornateWoodFrame(
                            cornerRadius = 8.dp,
                            borderColor = CeruleanGem,
                            innerWell = Color(0xEB15111D),
                            showRivets = true
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    val displayBossName = when {
                        language == com.example.data.AppLanguage.AR && hud.bossName.equals("Ancient Golem", true) -> "الحارس الحجري القديم"
                        language == com.example.data.AppLanguage.AR && hud.bossName.equals("Crystal Warden", true) -> "حارس البلورات"
                        else -> hud.bossName.uppercase()
                    }
                    Text(
                        text = "$displayBossName  ${hud.bossHp}/${hud.bossMaxHp}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CeruleanGem,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF28121B))
                            .border(1.dp, PixelInk, RoundedCornerShape(3.dp))
                    ) {
                        val ratio = (hud.bossHp.toFloat() / hud.bossMaxHp).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(ratio)
                                .background(CeruleanGem)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = hud.zoneBannerText != null, enter = fadeIn(), exit = fadeOut()) {
                Box(
                    modifier = Modifier
                        .ornateWoodFrame(
                            cornerRadius = 7.dp,
                            borderColor = EmeraldCrest,
                            innerWell = Color(0xE8102018),
                            showRivets = false
                        )
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = hud.zoneBannerText ?: "",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldCrest
                    )
                }
            }

            AnimatedVisibility(visible = hud.toastMessage != null, enter = fadeIn(), exit = fadeOut()) {
                Box(
                    modifier = Modifier
                        .ornateWoodFrame(
                            cornerRadius = 7.dp,
                            borderColor = HarvestGold,
                            innerWell = Color(0xF0251A11),
                            showRivets = false
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = hud.toastMessage ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = Parchment
                    )
                }
            }
        }
    }
}

@Composable
private fun EquippedMiniBadge(
    itemId: String?,
    fallbackIsWeapon: Boolean
) {
    val def = ItemCatalog.get(itemId)
    val icon = def?.let { EntitySpriteAtlas.itemIcons[it.spriteKey] }
    val borderTint = if (def != null) HarvestGold else MossBorder
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(Color(0xE818291F))
            .border(1.5.dp, borderTint, RoundedCornerShape(5.dp))
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = def.name,
                modifier = Modifier.size(19.dp),
                filterQuality = FilterQuality.None
            )
        } else if (!fallbackIsWeapon) {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = MutedSage.copy(alpha = 0.45f),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun DialogueOverlay(
    language: com.example.data.AppLanguage,
    dialogue: DialogueState,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val str = com.example.data.AppStrings.of(language)
    var blink by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(dialogue.speakerPortraitKey) {
        while (true) {
            kotlinx.coroutines.delay(3000)
            blink = true
            kotlinx.coroutines.delay(140)
            blink = false
        }
    }
    val portrait = remember(dialogue.speakerPortraitKey, blink) {
        com.example.game.CharacterPortraitAtlas.getNpcPortrait(dialogue.speakerPortraitKey, blink)
    }

    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x55000000))
            .clickable(onClick = onAdvance)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp)
            .testTag("dialogue_box")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 700.dp)
                .ornateWoodFrame(
                    cornerRadius = 10.dp,
                    borderColor = HarvestGold,
                    innerWell = Parchment,
                    showRivets = true
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Framed 48x48 Pixel Portrait
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(72.dp)
                    .ornateWoodFrame(
                        cornerRadius = 8.dp,
                        borderColor = HarvestGold,
                        innerWell = Color(0xFF1A253D),
                        showRivets = true
                    )
                    .padding(3.dp)
            ) {
                Image(
                    bitmap = portrait,
                    contentDescription = "${dialogue.speaker} portrait",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                    filterQuality = FilterQuality.None
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = dialogue.speaker.uppercase(),
                        style = MaterialTheme.typography.titleSmall,
                        color = WarmWood
                    )
                    Text(
                        text = if (dialogue.isLastPage) {
                            if (dialogue.opensShopOnClose) str.openShopLabel else str.closeLabel
                        } else str.nextLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldDeep
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = dialogue.currentLine,
                    style = MaterialTheme.typography.bodyLarge,
                    color = ParchmentInk
                )
            }
        }
    }
}

@Composable
fun ShopOverlay(
    language: com.example.data.AppLanguage,
    gold: Int,
    inventory: List<InventoryItemEntity>,
    onBuy: (String) -> Unit,
    onSell: (String) -> Unit,
    onClose: () -> Unit
) {
    val str = com.example.data.AppStrings.of(language)
    var buying by remember { mutableStateOf(true) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC908110C))
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .ornateWoodFrame(
                    cornerRadius = 10.dp,
                    borderColor = HarvestGold,
                    innerWell = MossSlate,
                    showRivets = true
                )
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Storefront, null, tint = HarvestGold, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = str.shopTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = HarvestGold
                )
                Spacer(modifier = Modifier.width(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.width(220.dp)) {
                    ModalTab(str.buyBtn, buying, { buying = true }, Modifier.weight(1f))
                    ModalTab(str.sellBtn, !buying, { buying = false }, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(DarkWood)
                        .border(1.5.dp, HarvestGold, RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "${gold}G",
                        style = MaterialTheme.typography.labelLarge,
                        color = HarvestGold
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(onClick = onClose, modifier = Modifier.testTag("shop_close_btn")) {
                    Icon(Icons.Filled.Close, contentDescription = "Close shop", tint = SoftCream)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Two-column spacious shop grid for horizontal screens
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                if (buying) {
                    items(ItemCatalog.shopItemIds) { itemId ->
                        val def = ItemCatalog.get(itemId) ?: return@items
                        ShopCard(
                            spriteKey = def.spriteKey,
                            title = def.nameFor(language),
                            subtitle = def.descriptionFor(language),
                            priceLabel = "${def.buyPrice}G",
                            actionLabel = str.buyBtn,
                            enabled = gold >= def.buyPrice,
                            onAction = { onBuy(itemId) }
                        )
                    }
                } else {
                    val sellable = inventory.filter {
                        val d = ItemCatalog.get(it.itemId)
                        d != null && d.type != ItemType.KEY_ITEM && d.sellPrice > 0
                    }
                    items(sellable, key = { it.itemId }) { entry ->
                        val def = ItemCatalog.get(entry.itemId) ?: return@items
                        ShopCard(
                            spriteKey = def.spriteKey,
                            title = "${def.nameFor(language)} (x${entry.quantity})",
                            subtitle = "${def.rarity.labelFor(language)} ${def.type.labelFor(language)}",
                            priceLabel = "+${def.sellPrice}G",
                            actionLabel = str.sellBtn,
                            enabled = true,
                            onAction = { onSell(entry.itemId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ModalTab(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) EmeraldCrest else DeepPine)
            .border(1.5.dp, if (selected) SoftCream else MossBorder, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) PixelInk else SoftCream
        )
    }
}

@Composable
private fun ShopCard(
    spriteKey: String,
    title: String,
    subtitle: String,
    priceLabel: String,
    actionLabel: String,
    enabled: Boolean,
    onAction: () -> Unit
) {
    val icon = EntitySpriteAtlas.itemIcons[spriteKey]
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(DeepPine)
            .border(1.5.dp, MossBorder, RoundedCornerShape(6.dp))
            .padding(10.dp)
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = title,
                modifier = Modifier.size(36.dp),
                filterQuality = FilterQuality.None
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = SoftCream,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSage,
                maxLines = 2,
                fontSize = 11.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (enabled) HarvestGold else MossCard)
                .border(2.dp, PixelInk, RoundedCornerShape(6.dp))
                .clickable(enabled = enabled, onClick = onAction)
                .padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) PixelInk else MutedSage
            )
            Text(
                text = priceLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) DarkWood else MutedSage,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun PauseOverlay(
    language: com.example.data.AppLanguage,
    isMuted: Boolean,
    isMusicMuted: Boolean,
    controlsOpacity: Float,
    controlScale: Float,
    isLeftHanded: Boolean,
    isCrtEnabled: Boolean,
    onResume: () -> Unit,
    onSave: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleMusicMute: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleLeftHanded: () -> Unit,
    onToggleCrt: () -> Unit,
    onControlScaleChange: (Float) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onReturnToTitle: () -> Unit
) {
    val str = com.example.data.AppStrings.of(language)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC908110C))
            .safeDrawingPadding()
            .padding(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .ornateWoodFrame(
                    cornerRadius = 10.dp,
                    borderColor = HarvestGold,
                    innerWell = MossSlate,
                    showRivets = true
                )
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = str.pauseTitle,
                style = MaterialTheme.typography.displayMedium,
                color = HarvestGold
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                RetroMenuButton(str.resumeBtn, EmeraldDeep, onResume, Modifier.weight(1f).testTag("pause_resume"))
                RetroMenuButton(str.saveBtn, Color(0xFF0B6E99), onSave, Modifier.weight(1f).testTag("pause_save"))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                RetroMenuButton(
                    label = if (isMuted) str.soundOff else str.soundOn,
                    bg = WarmWood,
                    onClick = onToggleMute,
                    modifier = Modifier.weight(1f).testTag("pause_mute")
                )
                RetroMenuButton(
                    label = if (isMusicMuted) str.musicOff else str.musicOn,
                    bg = Color(0xFF4C2E73),
                    onClick = onToggleMusicMute,
                    modifier = Modifier.weight(1f).testTag("pause_music_mute")
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                RetroMenuButton(
                    label = "${str.handLayoutLabel}: ${if (isLeftHanded) str.leftHandLabel else str.standardHandLabel}",
                    bg = Color(0xFF1F5464),
                    onClick = onToggleLeftHanded,
                    modifier = Modifier.weight(1f).testTag("pause_left_handed")
                )
                RetroMenuButton(
                    label = str.languageLabel,
                    bg = Color(0xFF265C4B),
                    onClick = onToggleLanguage,
                    modifier = Modifier.weight(1f).testTag("pause_lang_toggle")
                )
            }

            // Button Size presets + Opacity compact row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(0.9f)) {
                    Text(
                        text = "${str.buttonSizeLabel}: ${(controlScale * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSage
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        SizePresetChip(str.sizeSmall, controlScale < 0.9f, { onControlScaleChange(0.84f) }, Modifier.weight(1f))
                        SizePresetChip(str.sizeMed, controlScale in 0.9f..1.08f, { onControlScaleChange(1.0f) }, Modifier.weight(1f))
                        SizePresetChip(str.sizeLarge, controlScale > 1.08f, { onControlScaleChange(1.16f) }, Modifier.weight(1f))
                    }
                }

                Column(modifier = Modifier.weight(1.1f)) {
                    Text(
                        text = "${str.controlsOpacity}: ${(controlsOpacity * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSage
                    )
                    Slider(
                        value = controlsOpacity,
                        onValueChange = onOpacityChange,
                        valueRange = 0.45f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = HarvestGold,
                            activeTrackColor = EmeraldCrest
                        )
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                RetroMenuButton(
                    label = if (isCrtEnabled) str.crtOn else str.crtOff,
                    bg = if (isCrtEnabled) Color(0xFF0E6F64) else DarkWood,
                    onClick = onToggleCrt,
                    modifier = Modifier.weight(1f).testTag("pause_crt_toggle")
                )
                RetroMenuButton(
                    label = str.titleBtn,
                    bg = CrimsonDark,
                    onClick = onReturnToTitle,
                    modifier = Modifier.weight(1f).testTag("pause_title")
                )
            }
        }
    }
}

@Composable
private fun SizePresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) HarvestGold else DeepPine)
            .border(1.5.dp, if (selected) SoftCream else MossBorder, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) PixelInk else SoftCream
        )
    }
}

@Composable
fun DefeatOverlay(
    language: com.example.data.AppLanguage,
    onRespawn: () -> Unit,
    onReloadSave: () -> Unit
) {
    val str = com.example.data.AppStrings.of(language)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD91A080A))
            .safeDrawingPadding()
            .padding(20.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .ornateWoodFrame(
                    cornerRadius = 10.dp,
                    borderColor = CrimsonHeart,
                    innerWell = MossSlate,
                    showRivets = true
                )
                .padding(24.dp)
        ) {
            Text(str.defeatTitle, style = MaterialTheme.typography.displayMedium, color = CrimsonHeart)
            Text(
                text = str.defeatSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SoftCream,
                textAlign = TextAlign.Center
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                RetroMenuButton(str.respawnBtn, EmeraldDeep, onRespawn, Modifier.weight(1f).testTag("defeat_respawn"))
                RetroMenuButton(str.reloadBtn, WarmWood, onReloadSave, Modifier.weight(1f).testTag("defeat_reload"))
            }
        }
    }
}

@Composable
fun VictoryOverlay(
    language: com.example.data.AppLanguage,
    progress: PlayerProgressEntity,
    onKeepExploring: () -> Unit,
    onNewGame: () -> Unit
) {
    val str = com.example.data.AppStrings.of(language)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD90A1C12))
            .safeDrawingPadding()
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .ornateWoodFrame(
                    cornerRadius = 10.dp,
                    borderColor = HarvestGold,
                    innerWell = MossSlate,
                    showRivets = true
                )
                .padding(24.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(0.85f)
            ) {
                val relicIcon = EntitySpriteAtlas.itemIcons["item_emerald_relic"]
                if (relicIcon != null) {
                    Image(
                        bitmap = relicIcon,
                        contentDescription = "Emerald Relic",
                        modifier = Modifier.size(64.dp),
                        filterQuality = FilterQuality.None
                    )
                }
                Text(str.victoryTitle, style = MaterialTheme.typography.displayMedium, color = HarvestGold)
                Text(
                    text = str.victorySubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = EmeraldCrest,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(DeepPine)
                        .padding(12.dp)
                ) {
                    Text("${str.finalLevelLabel}: Lv.${progress.level}", style = MaterialTheme.typography.bodyMedium, color = SoftCream)
                    Text("${str.goldCollectedLabel}: ${progress.gold}G", style = MaterialTheme.typography.bodyMedium, color = HarvestGold)
                    Text("${str.enemiesVanquishedLabel}: ${progress.enemiesDefeated}", style = MaterialTheme.typography.bodyMedium, color = SoftCream)
                    Text("${str.chestsOpenedLabel}: ${progress.openedChestsSet().size}", style = MaterialTheme.typography.bodyMedium, color = EmeraldCrest)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    RetroMenuButton(str.exploreBtn, EmeraldDeep, onKeepExploring, Modifier.weight(1f).testTag("victory_explore"))
                    RetroMenuButton(str.newAdvBtn, WarmWood, onNewGame, Modifier.weight(1f).testTag("victory_new_game"))
                }
            }
        }
    }
}

@Composable
private fun RetroMenuButton(
    label: String,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(2.dp, SoftCream.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = SoftCream,
            maxLines = 1
        )
    }
}
