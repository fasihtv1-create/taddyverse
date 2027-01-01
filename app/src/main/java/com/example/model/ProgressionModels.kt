package com.example.model

data class DailyMission(
    val id: String,
    val title: String,
    val description: String,
    val progress: Int,
    val target: Int,
    val rewardCoins: Int,
    val claimed: Boolean
) {
    val isComplete: Boolean get() = progress >= target
}

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val progress: Int,
    val target: Int,
    val rewardCoins: Int,
    val unlocked: Boolean,
    val badgeIcon: String
)

data class DailyRewardDay(
    val day: Int,
    val coins: Int,
    val label: String
)

data class PhotoRecord(
    val id: Long = 0,
    val filePath: String,
    val mediaStoreUri: String? = null,
    val background: PhotoBackground,
    val frame: PhotoFrame,
    val pose: TeddyPose,
    val caption: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class AppSettings(
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val autoBlink: Boolean = true,
    val gentleDecay: Boolean = true,
    val highQualityShadows: Boolean = true
)

enum class AppScreen(val title: String) {
    SPLASH("Teddyverse"),
    HOME("Teddyverse"),
    CREATE("Create Teddy"),
    FASHION("Fashion Studio"),
    SALON("Beauty Salon"),
    LIFE("Teddy Life"),
    HOUSE("Dream House"),
    GAMES("Mini Games"),
    PHOTO("Photo Studio"),
    COLLECTION("My Collection"),
    SETTINGS("Settings")
}

object ProgressionCatalog {
    val dailyRewards = listOf(
        DailyRewardDay(1, 50, "Day 1"),
        DailyRewardDay(2, 75, "Day 2"),
        DailyRewardDay(3, 100, "Day 3"),
        DailyRewardDay(4, 125, "Day 4"),
        DailyRewardDay(5, 160, "Day 5"),
        DailyRewardDay(6, 200, "Day 6"),
        DailyRewardDay(7, 350, "Big Box")
    )

    fun starterMissions(): List<DailyMission> = listOf(
        DailyMission("m_pet", "Cuddle Time", "Pet or care for your teddy 3 times", 0, 3, 60, false),
        DailyMission("m_style", "Fashion Star", "Change your teddy's outfit 2 times", 0, 2, 75, false),
        DailyMission("m_game", "Playful Paws", "Complete any mini-game once", 0, 1, 90, false),
        DailyMission("m_photo", "Snap a Memory", "Take a photo in Photo Studio", 0, 1, 80, false)
    )

    fun starterAchievements(): List<Achievement> = listOf(
        Achievement("a_first_care", "Loving Keeper", "Care for your teddy 5 times", 0, 5, 100, false, "favorite"),
        Achievement("a_fashionista", "Mini Fashionista", "Unlock or buy 5 fashion items", 0, 5, 150, false, "checkroom"),
        Achievement("a_decorator", "Interior Dreamer", "Place or edit furniture 5 times", 0, 5, 120, false, "chair"),
        Achievement("a_gamer", "Arcade Champ", "Win 3 mini-games", 0, 3, 180, false, "sports_esports"),
        Achievement("a_photog", "Shutterbug", "Save 3 studio photos", 0, 3, 140, false, "photo_camera"),
        Achievement("a_bestie", "Best Friends", "Reach 90 Friendship", 0, 90, 200, false, "auto_awesome")
    )
}
