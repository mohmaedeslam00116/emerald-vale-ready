package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.InventoryItemEntity
import com.example.data.ItemCatalog
import com.example.data.ItemRarity
import com.example.data.ItemType
import com.example.data.PlayerProgressEntity
import com.example.game.EntitySpriteAtlas
import com.example.ui.theme.CeruleanGem
import com.example.ui.theme.CrimsonDark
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
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.PixelInk
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityLegendary
import com.example.ui.theme.RarityRare
import com.example.ui.theme.RarityUncommon
import com.example.ui.theme.SoftCream
import com.example.ui.theme.WarmWood
import com.example.ui.theme.WoodBevel

private enum class InvFilter(val label: String) {
    ALL("All"),
    WEAPONS("Weapons"),
    ARMOR("Armor"),
    POTIONS("Potions"),
    KEYS("Keys")
}

@Composable
fun InventoryOverlay(
    language: AppLanguage,
    progress: PlayerProgressEntity,
    inventory: List<InventoryItemEntity>,
    onEquipOrUnequip: (String) -> Unit,
    onUseItem: (String) -> Unit,
    onAssignQuickSlot: (String) -> Unit,
    onDropItem: (String) -> Unit,
    onClose: () -> Unit
) {
    val str = AppStrings.of(language)
    var activeFilter by remember { mutableStateOf(InvFilter.ALL) }
    var selectedItemId by remember(inventory) {
        mutableStateOf(
            inventory.firstOrNull { it.itemId == progress.equippedWeaponId }?.itemId
                ?: inventory.firstOrNull()?.itemId
        )
    }

    val derived = ItemCatalog.computeDerivedStats(
        level = progress.level,
        baseAtk = progress.baseAtk,
        baseDef = progress.baseDef,
        baseMaxHp = progress.baseMaxHp,
        equippedWeaponId = progress.equippedWeaponId,
        equippedArmorId = progress.equippedArmorId
    )

    val filtered = remember(inventory, activeFilter) {
        inventory.filter { inv ->
            val def = ItemCatalog.get(inv.itemId) ?: return@filter false
            when (activeFilter) {
                InvFilter.ALL -> true
                InvFilter.WEAPONS -> def.type == ItemType.WEAPON
                InvFilter.ARMOR -> def.type == ItemType.ARMOR
                InvFilter.POTIONS -> def.type == ItemType.POTION
                InvFilter.KEYS -> def.type == ItemType.KEY_ITEM
            }
        }
    }

    val selectedEntry = inventory.firstOrNull { it.itemId == selectedItemId }
    val selectedDef = selectedEntry?.let { ItemCatalog.get(it.itemId) }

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
            // Compact Top Header Strip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.Inventory2,
                    contentDescription = null,
                    tint = HarvestGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = str.invTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = HarvestGold
                )
                Spacer(modifier = Modifier.width(12.dp))
                // Inline Hero Stats Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(DeepPine)
                        .border(1.dp, MossBorder, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    val xpNext = ItemCatalog.xpRequiredForLevel(progress.level)
                    Text(
                        text = "LV.${progress.level} • HP ${progress.hp}/${derived.maxHp} • MP ${progress.mp}/${progress.maxMp} • ATK ${derived.atk} • DEF ${derived.def} • XP ${progress.xp}/$xpNext",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(DarkWood)
                        .border(1.5.dp, HarvestGold, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${progress.gold}G",
                        style = MaterialTheme.typography.labelMedium,
                        color = HarvestGold
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("inventory_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close inventory",
                        tint = SoftCream
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Side-by-Side Two-Pane Body
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                // LEFT PANE: Equipped Slots + Filter Chips + Item Grid
                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        MiniEquipSlot("WPN", progress.equippedWeaponId) {
                            if (progress.equippedWeaponId != null) selectedItemId = progress.equippedWeaponId
                        }
                        MiniEquipSlot("ARM", progress.equippedArmorId) {
                            if (progress.equippedArmorId != null) selectedItemId = progress.equippedArmorId
                        }
                        MiniEquipSlot("QCK", progress.quickItemId) {
                            if (progress.quickItemId != null) selectedItemId = progress.quickItemId
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState())
                        ) {
                            InvFilter.entries.forEach { filter ->
                                val selected = filter == activeFilter
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selected) EmeraldCrest else MossCard)
                                        .border(
                                            1.5.dp,
                                            if (selected) SoftCream else MossBorder,
                                            RoundedCornerShape(6.dp)
                                        )
                                        .clickable { activeFilter = filter }
                                        .padding(horizontal = 10.dp)
                                        .testTag("inv_filter_${filter.name.lowercase()}")
                                ) {
                                    val filterText = when (filter) {
                                        InvFilter.ALL -> str.tabAll
                                        InvFilter.WEAPONS -> str.tabWeapons
                                        InvFilter.ARMOR -> str.tabArmor
                                        InvFilter.POTIONS -> str.tabPotions
                                        InvFilter.KEYS -> str.tabKeys
                                    }
                                    Text(
                                        text = filterText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) PixelInk else SoftCream
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (filtered.isEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(6.dp))
                                .background(DeepPine)
                                .border(1.5.dp, MossBorder, RoundedCornerShape(6.dp))
                        ) {
                            Text(
                                text = str.emptyPouchLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSage
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(6.dp))
                                .background(DeepPine.copy(alpha = 0.7f))
                                .border(1.5.dp, MossBorder, RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            items(filtered, key = { it.itemId }) { entry ->
                                val def = ItemCatalog.get(entry.itemId) ?: return@items
                                val isSelected = entry.itemId == selectedItemId
                                val isEquipped = entry.itemId == progress.equippedWeaponId ||
                                    entry.itemId == progress.equippedArmorId
                                val isQuick = entry.itemId == progress.quickItemId
                                val rarityColor = rarityColor(def.rarity)
                                val icon = EntitySpriteAtlas.itemIcons[def.spriteKey]

                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSelected) WarmWood else DeepPine)
                                        .border(
                                            width = if (isSelected) 3.dp else 2.dp,
                                            color = if (isSelected) HarvestGold else rarityColor,
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .clickable { selectedItemId = entry.itemId }
                                        .padding(6.dp)
                                        .testTag("inv_item_${entry.itemId}")
                                ) {
                                    if (icon != null) {
                                        Image(
                                            bitmap = icon,
                                            contentDescription = def.name,
                                            modifier = Modifier.fillMaxSize(0.76f),
                                            contentScale = ContentScale.Fit,
                                            filterQuality = FilterQuality.None
                                        )
                                    }
                                    if (isEquipped || isQuick) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(if (isEquipped) EmeraldCrest else CeruleanGem)
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = if (isEquipped) "E" else "Q",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PixelInk,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                    if (def.stackable && entry.quantity > 1) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(PixelInk.copy(alpha = 0.9f))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "x${entry.quantity}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = HarvestGold,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // RIGHT PANE: Parchment Item Inspector Card
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Parchment)
                        .border(2.5.dp, DarkWood, RoundedCornerShape(8.dp))
                        .padding(14.dp)
                ) {
                    if (selectedDef != null && selectedEntry != null) {
                        val isWeaponEq = progress.equippedWeaponId == selectedDef.id
                        val isArmorEq = progress.equippedArmorId == selectedDef.id
                        val isQuick = progress.quickItemId == selectedDef.id

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val icon = EntitySpriteAtlas.itemIcons[selectedDef.spriteKey]
                                if (icon != null) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(ParchmentDark)
                                            .border(2.5.dp, rarityColor(selectedDef.rarity), RoundedCornerShape(6.dp))
                                    ) {
                                        Image(
                                            bitmap = icon,
                                            contentDescription = selectedDef.name,
                                            modifier = Modifier.size(40.dp),
                                            filterQuality = FilterQuality.None
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = selectedDef.nameFor(language),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ParchmentInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${selectedDef.rarity.labelFor(language)} ${selectedDef.type.labelFor(language)} • ${str.qtyLabel} ${selectedEntry.quantity}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmWood
                                    )
                                }
                            }

                            val statBadges = buildList {
                                if (selectedDef.atkBonus > 0) add("+${selectedDef.atkBonus} ATK")
                                if (selectedDef.defBonus > 0) add("+${selectedDef.defBonus} DEF")
                                if (selectedDef.maxHpBonus > 0) add("+${selectedDef.maxHpBonus} HP")
                                if (selectedDef.healAmount > 0) add("+${selectedDef.healAmount} HP")
                                if (selectedDef.manaAmount > 0) add("+${selectedDef.manaAmount} MP")
                                if (selectedDef.fullHeal) add("Full HP")
                                if (selectedDef.bombDamage > 0) add("${selectedDef.bombDamage} AoE DMG")
                            }
                            if (statBadges.isNotEmpty()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    statBadges.forEach { badge ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(DeepPine)
                                                .padding(horizontal = 7.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = badge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldCrest,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = selectedDef.descriptionFor(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = ParchmentInk.copy(alpha = 0.9f)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            when (selectedDef.type) {
                                ItemType.WEAPON, ItemType.ARMOR -> {
                                    InspectorActionBtn(
                                        label = if (isWeaponEq || isArmorEq) str.unequipBtn else str.equipBtn,
                                        bg = EmeraldDeep,
                                        onClick = { onEquipOrUnequip(selectedDef.id) },
                                        modifier = Modifier.weight(1f).testTag("inv_equip_btn")
                                    )
                                }
                                ItemType.POTION -> {
                                    InspectorActionBtn(
                                        label = str.useBtn,
                                        bg = EmeraldDeep,
                                        onClick = { onUseItem(selectedDef.id) },
                                        modifier = Modifier.weight(1f).testTag("inv_use_btn")
                                    )
                                    InspectorActionBtn(
                                        label = if (isQuick) str.setQuickLabel else str.quickBtn,
                                        bg = if (isQuick) WarmWood else Color(0xFF0B6E99),
                                        onClick = { onAssignQuickSlot(selectedDef.id) },
                                        modifier = Modifier.weight(1f).testTag("inv_quick_btn")
                                    )
                                }
                                ItemType.KEY_ITEM -> {}
                            }
                            if (selectedDef.type != ItemType.KEY_ITEM) {
                                InspectorActionBtn(
                                    label = str.dropBtn,
                                    bg = CrimsonDark,
                                    onClick = { onDropItem(selectedDef.id) },
                                    modifier = Modifier.width(78.dp).testTag("inv_drop_btn")
                                )
                            }
                        }
                    } else {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Text(
                                text = str.selectItemLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmWood
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniEquipSlot(label: String, itemId: String?, onClick: () -> Unit) {
    val def = ItemCatalog.get(itemId)
    val icon = def?.let { EntitySpriteAtlas.itemIcons[it.spriteKey] }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MossCard)
            .border(1.5.dp, if (def != null) HarvestGold else MossBorder, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(3.dp)
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = def.name,
                modifier = Modifier.size(26.dp),
                filterQuality = FilterQuality.None
            )
        } else {
            Spacer(modifier = Modifier.size(26.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedSage,
            fontSize = 8.sp
        )
    }
}

@Composable
private fun InspectorActionBtn(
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
            .border(2.dp, PixelInk, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = SoftCream,
            maxLines = 1
        )
    }
}

private fun rarityColor(rarity: ItemRarity): Color = when (rarity) {
    ItemRarity.COMMON -> RarityCommon
    ItemRarity.UNCOMMON -> RarityUncommon
    ItemRarity.RARE -> RarityRare
    ItemRarity.EPIC -> RarityEpic
    ItemRarity.LEGENDARY -> RarityLegendary
}
