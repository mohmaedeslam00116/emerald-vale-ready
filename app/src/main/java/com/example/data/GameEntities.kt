package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_progress")
data class PlayerProgressEntity(
    @PrimaryKey val id: Int = 1,
    val currentZoneId: String = ZoneId.VILLAGE.name,
    val posX: Float = 8.5f,
    val posY: Float = 7.5f,
    val facing: String = Facing.DOWN.name,
    val level: Int = 1,
    val xp: Int = 0,
    val hp: Int = 80,
    val baseMaxHp: Int = 80,
    val baseAtk: Int = 8,
    val baseDef: Int = 2,
    val gold: Int = 35,
    val keys: Int = 0,
    val equippedWeaponId: String? = ItemCatalog.RUSTY_BLADE,
    val equippedArmorId: String? = ItemCatalog.TRAVELER_TUNIC,
    val quickItemId: String? = ItemCatalog.RED_POTION,
    val openedChestIds: String = "",
    val unlockedGateIds: String = "",
    val defeatedBoss: Boolean = false,
    val claimedRelic: Boolean = false,
    val hasTalkedElder: Boolean = false,
    val enemiesDefeated: Int = 0,
    val playTimeSeconds: Long = 0L,
    val lastSavedAt: Long = System.currentTimeMillis(),
    val mp: Int = 60,
    val maxMp: Int = 60,
    val defeatedWarden: Boolean = false,
    val languageCode: String = "en",
    val statPoints: Int = 0,
    val mightPoints: Int = 0,
    val guardPoints: Int = 0,
    val vitalityPoints: Int = 0,
    val spiritPoints: Int = 0,
    val unlockedPerkIds: String = ""
) {
    fun openedChestsSet(): Set<String> =
        openedChestIds.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun unlockedGatesSet(): Set<String> =
        unlockedGateIds.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun unlockedPerksSet(): Set<String> =
        unlockedPerkIds.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
}

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey val itemId: String,
    val quantity: Int,
    val acquiredOrder: Long = System.currentTimeMillis(),
    val isEquipped: Boolean = false
)
