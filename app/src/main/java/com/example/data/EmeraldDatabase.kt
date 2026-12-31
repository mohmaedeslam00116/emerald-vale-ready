package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [PlayerProgressEntity::class, InventoryItemEntity::class],
    version = 3,
    exportSchema = false
)
abstract class EmeraldDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: EmeraldDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_progress ADD COLUMN mp INTEGER NOT NULL DEFAULT 60")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN maxMp INTEGER NOT NULL DEFAULT 60")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN defeatedWarden INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN languageCode TEXT NOT NULL DEFAULT 'en'")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_progress ADD COLUMN statPoints INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN mightPoints INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN guardPoints INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN vitalityPoints INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN spiritPoints INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN unlockedPerkIds TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE player_progress SET statPoints = MAX(0, (level - 1) * 2)")
            }
        }

        fun getInstance(context: Context): EmeraldDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EmeraldDatabase::class.java,
                    "emerald_vale.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
