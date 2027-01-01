package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_state")
data class GameStateEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val furColorHex: Long,
    val innerEarHex: Long,
    val muzzleHex: Long,
    val furTexture: String,
    val eyeShape: String,
    val eyeColorHex: Long,
    val eyelashStyle: String,
    val noseStyle: String,
    val noseColorHex: Long,
    val mouthStyle: String,
    val expression: String,
    val earStyle: String,
    val bodySize: String,
    val blushColorHex: Long,
    val blushIntensity: Float,
    val faceAccessory: String,
    val outfitJson: String,
    val hunger: Int,
    val happiness: Int,
    val energy: Int,
    val cleanliness: Int,
    val friendship: Int,
    val isSleeping: Boolean,
    val lastNeedsTickMs: Long,
    val coins: Int,
    val loginStreak: Int,
    val lastLoginRewardDay: Long,
    val careCount: Int,
    val outfitChangeCount: Int,
    val furnitureEditCount: Int,
    val miniGameWins: Int,
    val photosTaken: Int,
    val soundEnabled: Boolean,
    val hapticsEnabled: Boolean,
    val autoBlink: Boolean,
    val gentleDecay: Boolean,
    val highQualityShadows: Boolean
)

@Entity(tableName = "saved_outfits")
data class SavedOutfitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val outfitJson: String,
    val createdAt: Long
)

@Entity(tableName = "placed_furniture")
data class PlacedFurnitureEntity(
    @PrimaryKey(autoGenerate = true) val instanceId: Long = 0,
    val roomName: String,
    val itemId: String,
    val posX: Float,
    val posZ: Float,
    val rotationDeg: Float,
    val colorHex: Long
)

@Entity(tableName = "room_configs")
data class RoomConfigEntity(
    @PrimaryKey val roomName: String,
    val wallpaperName: String,
    val unlocked: Boolean
)

@Entity(tableName = "unlocked_items")
data class UnlockedItemEntity(
    @PrimaryKey val itemId: String,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_missions")
data class DailyMissionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val progress: Int,
    val target: Int,
    val rewardCoins: Int,
    val claimed: Boolean
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val progress: Int,
    val target: Int,
    val rewardCoins: Int,
    val unlocked: Boolean,
    val badgeIcon: String
)

@Entity(tableName = "photos")
data class PhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val filePath: String,
    val mediaStoreUri: String?,
    val backgroundName: String,
    val frameName: String,
    val poseName: String,
    val caption: String,
    val createdAt: Long
)
