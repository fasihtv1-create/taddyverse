package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TeddyDao {
    @Query("SELECT * FROM game_state WHERE id = 1")
    fun observeGameState(): Flow<GameStateEntity?>

    @Query("SELECT * FROM game_state WHERE id = 1")
    suspend fun getGameStateOnce(): GameStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGameState(state: GameStateEntity)

    // Saved Outfits
    @Query("SELECT * FROM saved_outfits ORDER BY createdAt DESC")
    fun observeSavedOutfits(): Flow<List<SavedOutfitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOutfit(outfit: SavedOutfitEntity): Long

    @Query("DELETE FROM saved_outfits WHERE id = :id")
    suspend fun deleteOutfit(id: Long)

    // Furniture
    @Query("SELECT * FROM placed_furniture ORDER BY instanceId ASC")
    fun observeAllFurniture(): Flow<List<PlacedFurnitureEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFurniture(item: PlacedFurnitureEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFurnitureList(items: List<PlacedFurnitureEntity>)

    @Update
    suspend fun updateFurniture(item: PlacedFurnitureEntity)

    @Query("DELETE FROM placed_furniture WHERE instanceId = :id")
    suspend fun deleteFurniture(id: Long)

    @Query("DELETE FROM placed_furniture")
    suspend fun clearAllFurniture()

    // Rooms
    @Query("SELECT * FROM room_configs")
    fun observeRooms(): Flow<List<RoomConfigEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoom(room: RoomConfigEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRooms(rooms: List<RoomConfigEntity>)

    // Unlocked items
    @Query("SELECT itemId FROM unlocked_items")
    fun observeUnlockedIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun unlockItem(item: UnlockedItemEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun unlockItems(items: List<UnlockedItemEntity>)

    // Missions
    @Query("SELECT * FROM daily_missions")
    fun observeMissions(): Flow<List<DailyMissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMissions(missions: List<DailyMissionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMission(mission: DailyMissionEntity)

    // Achievements
    @Query("SELECT * FROM achievements")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievements(items: List<AchievementEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(item: AchievementEntity)

    // Photos
    @Query("SELECT * FROM photos ORDER BY createdAt DESC")
    fun observePhotos(): Flow<List<PhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: PhotoEntity): Long

    @Query("DELETE FROM photos WHERE id = :id")
    suspend fun deletePhoto(id: Long)

    @Query("DELETE FROM photos")
    suspend fun clearPhotos()
}
