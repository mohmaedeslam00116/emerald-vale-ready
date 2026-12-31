package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM player_progress WHERE id = 1")
    fun observePlayerProgress(): Flow<PlayerProgressEntity?>

    @Query("SELECT * FROM player_progress WHERE id = 1")
    suspend fun getPlayerProgress(): PlayerProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayerProgress(progress: PlayerProgressEntity)

    @Query("SELECT * FROM inventory_items ORDER BY acquiredOrder ASC")
    fun observeInventory(): Flow<List<InventoryItemEntity>>

    @Query("SELECT * FROM inventory_items ORDER BY acquiredOrder ASC")
    suspend fun getInventory(): List<InventoryItemEntity>

    @Query("SELECT * FROM inventory_items WHERE itemId = :itemId")
    suspend fun getInventoryItem(itemId: String): InventoryItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInventoryItem(item: InventoryItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInventoryItems(items: List<InventoryItemEntity>)

    @Query("DELETE FROM inventory_items WHERE itemId = :itemId")
    suspend fun deleteInventoryItem(itemId: String)

    @Query("DELETE FROM inventory_items")
    suspend fun clearInventory()

    @Query("DELETE FROM player_progress")
    suspend fun clearProgress()
}
