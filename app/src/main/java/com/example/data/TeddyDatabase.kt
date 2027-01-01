package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        GameStateEntity::class,
        SavedOutfitEntity::class,
        PlacedFurnitureEntity::class,
        RoomConfigEntity::class,
        UnlockedItemEntity::class,
        DailyMissionEntity::class,
        AchievementEntity::class,
        PhotoEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TeddyDatabase : RoomDatabase() {
    abstract fun teddyDao(): TeddyDao

    companion object {
        @Volatile private var INSTANCE: TeddyDatabase? = null

        fun getInstance(context: Context): TeddyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TeddyDatabase::class.java,
                    "teddyverse_db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
