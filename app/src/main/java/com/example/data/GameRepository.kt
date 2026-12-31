package com.example.data

import kotlinx.coroutines.flow.Flow

class GameRepository(private val dao: GameDao) {
    val playerProgressFlow: Flow<PlayerProgressEntity?> = dao.observePlayerProgress()
    val inventoryFlow: Flow<List<InventoryItemEntity>> = dao.observeInventory()

    suspend fun loadSave(): Pair<PlayerProgressEntity, List<InventoryItemEntity>>? {
        val progress = dao.getPlayerProgress() ?: return null
        val items = dao.getInventory()
        return progress to items
    }

    suspend fun startNewGame(languageCode: String = "en"): Pair<PlayerProgressEntity, List<InventoryItemEntity>> {
        dao.clearInventory()
        dao.clearProgress()
        val now = System.currentTimeMillis()
        val starterItems = listOf(
            InventoryItemEntity(
                itemId = ItemCatalog.RUSTY_BLADE,
                quantity = 1,
                acquiredOrder = now,
                isEquipped = true
            ),
            InventoryItemEntity(
                itemId = ItemCatalog.TRAVELER_TUNIC,
                quantity = 1,
                acquiredOrder = now + 1,
                isEquipped = true
            ),
            InventoryItemEntity(
                itemId = ItemCatalog.RED_POTION,
                quantity = 3,
                acquiredOrder = now + 2,
                isEquipped = false
            ),
            InventoryItemEntity(
                itemId = ItemCatalog.EMERALD_BOMB,
                quantity = 2,
                acquiredOrder = now + 3,
                isEquipped = false
            ),
            InventoryItemEntity(
                itemId = ItemCatalog.OLD_COMPASS,
                quantity = 1,
                acquiredOrder = now + 4,
                isEquipped = false
            )
        )
        val initialProgress = PlayerProgressEntity(
            id = 1,
            currentZoneId = ZoneId.VILLAGE.name,
            posX = 9.5f,
            posY = 8.5f,
            facing = Facing.DOWN.name,
            level = 1,
            xp = 0,
            hp = 90,
            mp = 60,
            maxMp = 60,
            baseMaxHp = 80,
            baseAtk = 8,
            baseDef = 2,
            gold = 45,
            keys = 0,
            equippedWeaponId = ItemCatalog.RUSTY_BLADE,
            equippedArmorId = ItemCatalog.TRAVELER_TUNIC,
            quickItemId = ItemCatalog.RED_POTION,
            languageCode = languageCode,
            lastSavedAt = now
        )
        val stats = ItemCatalog.computeDerivedStats(
            level = initialProgress.level,
            baseAtk = initialProgress.baseAtk,
            baseDef = initialProgress.baseDef,
            baseMaxHp = initialProgress.baseMaxHp,
            equippedWeaponId = initialProgress.equippedWeaponId,
            equippedArmorId = initialProgress.equippedArmorId
        )
        val synced = initialProgress.copy(hp = stats.maxHp)
        dao.upsertPlayerProgress(synced)
        dao.upsertInventoryItems(starterItems)
        return synced to starterItems
    }

    suspend fun saveProgress(progress: PlayerProgressEntity) {
        dao.upsertPlayerProgress(progress.copy(lastSavedAt = System.currentTimeMillis()))
    }

    suspend fun addItem(itemId: String, amount: Int = 1): List<InventoryItemEntity> {
        val def = ItemCatalog.get(itemId) ?: return dao.getInventory()
        val existing = dao.getInventoryItem(itemId)
        if (existing != null) {
            val newQty = if (def.stackable) {
                (existing.quantity + amount).coerceAtMost(def.maxStack)
            } else {
                existing.quantity
            }
            dao.upsertInventoryItem(existing.copy(quantity = newQty))
        } else {
            dao.upsertInventoryItem(
                InventoryItemEntity(
                    itemId = itemId,
                    quantity = if (def.stackable) amount.coerceAtMost(def.maxStack) else 1,
                    acquiredOrder = System.currentTimeMillis(),
                    isEquipped = false
                )
            )
        }
        return dao.getInventory()
    }

    suspend fun consumeItem(itemId: String, amount: Int = 1): List<InventoryItemEntity> {
        val existing = dao.getInventoryItem(itemId) ?: return dao.getInventory()
        val remaining = existing.quantity - amount
        if (remaining <= 0) {
            dao.deleteInventoryItem(itemId)
        } else {
            dao.upsertInventoryItem(existing.copy(quantity = remaining))
        }
        return dao.getInventory()
    }

    suspend fun dropItem(itemId: String): Pair<PlayerProgressEntity?, List<InventoryItemEntity>> {
        val def = ItemCatalog.get(itemId)
        if (def?.type == ItemType.KEY_ITEM) {
            return dao.getPlayerProgress() to dao.getInventory()
        }
        var progress = dao.getPlayerProgress()
        if (progress != null) {
            if (progress.equippedWeaponId == itemId) {
                progress = progress.copy(equippedWeaponId = null)
            }
            if (progress.equippedArmorId == itemId) {
                progress = progress.copy(equippedArmorId = null)
            }
            if (progress.quickItemId == itemId) {
                progress = progress.copy(quickItemId = null)
            }
            dao.upsertPlayerProgress(progress.copy(lastSavedAt = System.currentTimeMillis()))
        }
        dao.deleteInventoryItem(itemId)
        return progress to dao.getInventory()
    }

    suspend fun syncEquippedFlags(
        weaponId: String?,
        armorId: String?
    ): List<InventoryItemEntity> {
        val items = dao.getInventory()
        val updated = items.map { item ->
            val shouldEquip = item.itemId == weaponId || item.itemId == armorId
            if (item.isEquipped != shouldEquip) item.copy(isEquipped = shouldEquip) else item
        }
        dao.upsertInventoryItems(updated)
        return updated
    }
}
