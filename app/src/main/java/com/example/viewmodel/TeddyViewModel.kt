package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameStateEntity
import com.example.data.RoomConfigEntity
import com.example.data.TeddyDatabase
import com.example.data.TeddyRepository
import com.example.data.TeddyRepository.Companion.toAppearance
import com.example.data.TeddyRepository.Companion.toNeeds
import com.example.data.TeddyRepository.Companion.toSettings
import com.example.model.Achievement
import com.example.model.AppScreen
import com.example.model.AppSettings
import com.example.model.ClothingItem
import com.example.model.ClothingSlot
import com.example.model.DailyMission
import com.example.model.FashionCatalog
import com.example.model.FurnitureCatalogItem
import com.example.model.OutfitLoadout
import com.example.model.PhotoBackground
import com.example.model.PhotoFrame
import com.example.model.PhotoRecord
import com.example.model.PlacedFurniture
import com.example.model.ProgressionCatalog
import com.example.model.RoomType
import com.example.model.SavedOutfit
import com.example.model.TeddyAppearance
import com.example.model.TeddyNeeds
import com.example.model.TeddyPose
import com.example.model.WallpaperStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

data class RoomUiInfo(
    val wallpaper: WallpaperStyle = WallpaperStyle.BLUSH_STRIPE,
    val unlocked: Boolean = true
)

data class TeddyUiState(
    val isLoaded: Boolean = false,
    val currentScreen: AppScreen = AppScreen.SPLASH,
    val backStack: List<AppScreen> = emptyList(),
    val appearance: TeddyAppearance = TeddyAppearance(),
    val outfit: OutfitLoadout = FashionCatalog.defaultLoadout,
    val needs: TeddyNeeds = TeddyNeeds(),
    val coins: Int = 250,
    val loginStreak: Int = 0,
    val canClaimDailyReward: Boolean = true,
    val unlockedIds: Set<String> = FashionCatalog.starterUnlockedIds,
    val savedOutfits: List<SavedOutfit> = emptyList(),
    val placedFurniture: List<PlacedFurniture> = emptyList(),
    val roomConfigs: Map<RoomType, RoomUiInfo> = emptyMap(),
    val missions: List<DailyMission> = emptyList(),
    val achievements: List<Achievement> = emptyList(),
    val photos: List<PhotoRecord> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val toastMessage: String? = null,
    val lastPose: TeddyPose = TeddyPose.WAVE
)

class TeddyViewModel(application: Application) : AndroidViewModel(application) {
    private val db = TeddyDatabase.getInstance(application)
    private val repo = TeddyRepository(application, db.teddyDao())

    private val _uiState = MutableStateFlow(TeddyUiState())
    val uiState: StateFlow<TeddyUiState> = _uiState.asStateFlow()

    private var latestEntity: GameStateEntity? = null

    init {
        viewModelScope.launch {
            repo.ensureInitialized()
            observeDatabase()
        }
        startGentleNeedsLoop()
    }

    private fun observeDatabase() {
        viewModelScope.launch {
            combine(
                repo.gameStateFlow,
                repo.unlockedIdsFlow,
                repo.savedOutfitsFlow,
                repo.placedFurnitureFlow,
                repo.roomsFlow
            ) { state, unlocked, outfits, furniture, rooms ->
                latestEntity = state
                val roomMap = rooms.mapNotNull { rc ->
                    val r = runCatching { RoomType.valueOf(rc.roomName) }.getOrNull() ?: return@mapNotNull null
                    val w = runCatching { WallpaperStyle.valueOf(rc.wallpaperName) }.getOrDefault(WallpaperStyle.BLUSH_STRIPE)
                    r to RoomUiInfo(w, rc.unlocked)
                }.toMap()
                val today = currentDayNumber()
                _uiState.update { prev ->
                    if (state == null) prev
                    else prev.copy(
                        isLoaded = true,
                        appearance = state.toAppearance(),
                        outfit = TeddyRepository.decodeOutfit(state.outfitJson),
                        needs = state.toNeeds(),
                        coins = state.coins,
                        loginStreak = state.loginStreak,
                        canClaimDailyReward = state.lastLoginRewardDay < today,
                        unlockedIds = unlocked,
                        savedOutfits = outfits,
                        placedFurniture = furniture,
                        roomConfigs = roomMap,
                        settings = state.toSettings()
                    )
                }
            }.collect {}
        }

        viewModelScope.launch {
            combine(
                repo.missionsFlow,
                repo.achievementsFlow,
                repo.photosFlow
            ) { missions, achievements, photos ->
                _uiState.update { prev ->
                    prev.copy(missions = missions, achievements = achievements, photos = photos)
                }
            }.collect {}
        }
    }

    private fun startGentleNeedsLoop() {
        viewModelScope.launch {
            while (true) {
                delay(28_000L)
                val ent = latestEntity ?: continue
                if (!ent.gentleDecay && ent.isSleeping) continue
                val next = if (ent.isSleeping) {
                    ent.copy(
                        energy = (ent.energy + 6).coerceAtMost(100),
                        happiness = (ent.happiness + 1).coerceAtMost(100),
                        lastNeedsTickMs = System.currentTimeMillis()
                    )
                } else {
                    val step = if (ent.gentleDecay) 1 else 2
                    ent.copy(
                        hunger = (ent.hunger - step).coerceAtLeast(15),
                        energy = (ent.energy - step).coerceAtLeast(15),
                        cleanliness = (ent.cleanliness - (if (ent.gentleDecay) 0 else 1)).coerceAtLeast(20),
                        lastNeedsTickMs = System.currentTimeMillis()
                    )
                }
                repo.saveGameState(next)
            }
        }
    }

    private fun currentDayNumber(): Long = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())

    // ---------- NAVIGATION ----------
    fun finishSplash() {
        _uiState.update { it.copy(currentScreen = AppScreen.HOME, backStack = emptyList()) }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { st ->
            if (st.currentScreen == screen) st
            else {
                val stack = if (screen == AppScreen.HOME) emptyList() else st.backStack + st.currentScreen
                st.copy(currentScreen = screen, backStack = stack)
            }
        }
    }

    fun navigateBack(): Boolean {
        val st = _uiState.value
        if (st.currentScreen == AppScreen.HOME || st.currentScreen == AppScreen.SPLASH) return false
        val prev = st.backStack.lastOrNull() ?: AppScreen.HOME
        val rest = if (st.backStack.isEmpty()) emptyList() else st.backStack.dropLast(1)
        _uiState.update { it.copy(currentScreen = prev, backStack = rest) }
        return true
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    // ---------- APPEARANCE (Creator & Beauty Salon) ----------
    fun updateAppearance(transform: (TeddyAppearance) -> TeddyAppearance) {
        val cur = latestEntity ?: return
        val nextApp = transform(cur.toAppearance())
        viewModelScope.launch {
            repo.saveGameState(
                cur.copy(
                    name = nextApp.name,
                    furColorHex = nextApp.furColorHex,
                    innerEarHex = nextApp.innerEarHex,
                    muzzleHex = nextApp.muzzleHex,
                    furTexture = nextApp.furTexture.name,
                    eyeShape = nextApp.eyeShape.name,
                    eyeColorHex = nextApp.eyeColorHex,
                    eyelashStyle = nextApp.eyelashStyle.name,
                    noseStyle = nextApp.noseStyle.name,
                    noseColorHex = nextApp.noseColorHex,
                    mouthStyle = nextApp.mouthStyle.name,
                    expression = nextApp.expression.name,
                    earStyle = nextApp.earStyle.name,
                    bodySize = nextApp.bodySize.name,
                    blushColorHex = nextApp.blushColorHex,
                    blushIntensity = nextApp.blushIntensity,
                    faceAccessory = nextApp.faceAccessory.name
                )
            )
        }
    }

    // ---------- FASHION STUDIO ----------
    fun equipClothing(item: ClothingItem, colorHex: Long = item.defaultColorHex) {
        val cur = latestEntity ?: return
        val unlocked = _uiState.value.unlockedIds
        if (item.id !in unlocked) {
            buyAndEquipClothing(item, colorHex)
            return
        }
        val nextOutfit = TeddyRepository.decodeOutfit(cur.outfitJson).equip(item, colorHex)
        val count = cur.outfitChangeCount + 1
        viewModelScope.launch {
            repo.saveGameState(
                cur.copy(
                    outfitJson = TeddyRepository.encodeOutfit(nextOutfit),
                    outfitChangeCount = count
                )
            )
            incrementMission("m_style")
        }
    }

    fun buyAndEquipClothing(item: ClothingItem, colorHex: Long = item.defaultColorHex) {
        val cur = latestEntity ?: return
        if (cur.coins < item.price) {
            showToast("Need ${item.price - cur.coins} more coins! Play Mini Games to earn.")
            return
        }
        val nextOutfit = TeddyRepository.decodeOutfit(cur.outfitJson).equip(item, colorHex)
        viewModelScope.launch {
            repo.unlockItem(item.id)
            repo.saveGameState(
                cur.copy(
                    coins = cur.coins - item.price,
                    outfitJson = TeddyRepository.encodeOutfit(nextOutfit),
                    outfitChangeCount = cur.outfitChangeCount + 1
                )
            )
            incrementMission("m_style")
            incrementAchievement("a_fashionista")
            showToast("Unlocked ${item.name}!")
        }
    }

    fun removeClothingSlot(slot: ClothingSlot) {
        val cur = latestEntity ?: return
        val nextOutfit = TeddyRepository.decodeOutfit(cur.outfitJson).removeSlot(slot)
        viewModelScope.launch {
            repo.saveGameState(cur.copy(outfitJson = TeddyRepository.encodeOutfit(nextOutfit)))
        }
    }

    fun tintClothingSlot(slot: ClothingSlot, colorHex: Long) {
        val cur = latestEntity ?: return
        val nextOutfit = TeddyRepository.decodeOutfit(cur.outfitJson).tintSlot(slot, colorHex)
        viewModelScope.launch {
            repo.saveGameState(cur.copy(outfitJson = TeddyRepository.encodeOutfit(nextOutfit)))
        }
    }

    fun clearAllClothing() {
        val cur = latestEntity ?: return
        viewModelScope.launch {
            repo.saveGameState(cur.copy(outfitJson = TeddyRepository.encodeOutfit(OutfitLoadout())))
            showToast("Cleared outfit")
        }
    }

    fun saveFavoriteOutfit(name: String) {
        val cur = latestEntity ?: return
        val outfit = TeddyRepository.decodeOutfit(cur.outfitJson)
        viewModelScope.launch {
            repo.saveFavoriteOutfit(name.trim().ifBlank { "Cute Look" }, outfit)
            showToast("Saved outfit \"$name\"!")
        }
    }

    fun applyFavoriteOutfit(saved: SavedOutfit) {
        val cur = latestEntity ?: return
        viewModelScope.launch {
            repo.saveGameState(
                cur.copy(
                    outfitJson = TeddyRepository.encodeOutfit(saved.loadout),
                    outfitChangeCount = cur.outfitChangeCount + 1
                )
            )
            incrementMission("m_style")
            showToast("Wearing \"${saved.name}\"!")
        }
    }

    fun deleteFavoriteOutfit(saved: SavedOutfit) {
        viewModelScope.launch {
            repo.deleteFavoriteOutfit(saved.id)
            showToast("Removed saved outfit")
        }
    }

    // ---------- LIFE SIMULATOR ----------
    enum class CareAction { FEED, WATER, BATHE, BRUSH, SLEEP_TOGGLE, PLAY_TOY, PET }

    fun performCareAction(action: CareAction) {
        val cur = latestEntity ?: return
        val next = when (action) {
            CareAction.FEED -> cur.copy(
                hunger = (cur.hunger + 22).coerceAtMost(100),
                happiness = (cur.happiness + 8).coerceAtMost(100),
                friendship = (cur.friendship + 3).coerceAtMost(100),
                isSleeping = false,
                coins = cur.coins + 8,
                careCount = cur.careCount + 1
            )
            CareAction.WATER -> cur.copy(
                hunger = (cur.hunger + 10).coerceAtMost(100),
                energy = (cur.energy + 8).coerceAtMost(100),
                friendship = (cur.friendship + 2).coerceAtMost(100),
                isSleeping = false,
                coins = cur.coins + 5,
                careCount = cur.careCount + 1
            )
            CareAction.BATHE -> cur.copy(
                cleanliness = 100,
                happiness = (cur.happiness + 12).coerceAtMost(100),
                friendship = (cur.friendship + 4).coerceAtMost(100),
                isSleeping = false,
                coins = cur.coins + 10,
                careCount = cur.careCount + 1
            )
            CareAction.BRUSH -> cur.copy(
                cleanliness = (cur.cleanliness + 14).coerceAtMost(100),
                happiness = (cur.happiness + 14).coerceAtMost(100),
                friendship = (cur.friendship + 4).coerceAtMost(100),
                isSleeping = false,
                coins = cur.coins + 8,
                careCount = cur.careCount + 1
            )
            CareAction.SLEEP_TOGGLE -> cur.copy(
                isSleeping = !cur.isSleeping,
                energy = if (!cur.isSleeping) (cur.energy + 10).coerceAtMost(100) else cur.energy,
                careCount = cur.careCount + 1
            )
            CareAction.PLAY_TOY -> cur.copy(
                happiness = (cur.happiness + 20).coerceAtMost(100),
                energy = (cur.energy - 6).coerceAtLeast(15),
                friendship = (cur.friendship + 6).coerceAtMost(100),
                isSleeping = false,
                coins = cur.coins + 12,
                careCount = cur.careCount + 1
            )
            CareAction.PET -> cur.copy(
                happiness = (cur.happiness + 10).coerceAtMost(100),
                friendship = (cur.friendship + 5).coerceAtMost(100),
                coins = cur.coins + 4,
                careCount = cur.careCount + 1
            )
        }
        viewModelScope.launch {
            repo.saveGameState(next)
            incrementMission("m_pet")
            incrementAchievement("a_first_care")
            updateAchievementProgress("a_bestie", next.friendship)
        }
        val msg = when (action) {
            CareAction.FEED -> "Yummy cupcake! +8 coins"
            CareAction.WATER -> "Refreshing sip! +5 coins"
            CareAction.BATHE -> "Squeaky clean & bubbly! +10 coins"
            CareAction.BRUSH -> "So soft and fluffy! +8 coins"
            CareAction.SLEEP_TOGGLE -> if (next.isSleeping) "Sweet dreams, ${cur.name}!" else "Good morning, sunshine!"
            CareAction.PLAY_TOY -> "So much fun! +12 coins"
            CareAction.PET -> "${cur.name} loves cuddles! +4 coins"
        }
        showToast(msg)
    }

    // ---------- DREAM HOUSE ----------
    fun unlockRoom(room: RoomType) {
        val cur = latestEntity ?: return
        if (cur.coins < room.price) {
            showToast("Need ${room.price - cur.coins} more coins to unlock ${room.label}!")
            return
        }
        val info = _uiState.value.roomConfigs[room] ?: RoomUiInfo()
        viewModelScope.launch {
            repo.updateRoomConfig(room, info.wallpaper, true)
            repo.saveGameState(cur.copy(coins = cur.coins - room.price))
            showToast("Unlocked ${room.label}!")
        }
    }

    fun setWallpaper(room: RoomType, wallpaper: WallpaperStyle) {
        val info = _uiState.value.roomConfigs[room] ?: RoomUiInfo()
        viewModelScope.launch {
            repo.updateRoomConfig(room, wallpaper, info.unlocked)
            incrementAchievement("a_decorator")
        }
    }

    fun placeFurnitureItem(room: RoomType, item: FurnitureCatalogItem, onAdded: (Long) -> Unit = {}) {
        val cur = latestEntity ?: return
        val unlocked = _uiState.value.unlockedIds
        viewModelScope.launch {
            if (item.id !in unlocked) {
                if (cur.coins < item.price) {
                    showToast("Need ${item.price - cur.coins} more coins for ${item.name}")
                    return@launch
                }
                repo.unlockItem(item.id)
                repo.saveGameState(cur.copy(coins = cur.coins - item.price, furnitureEditCount = cur.furnitureEditCount + 1))
            } else {
                repo.saveGameState(cur.copy(furnitureEditCount = cur.furnitureEditCount + 1))
            }
            val jitter = ((System.currentTimeMillis() % 7) - 3) * 0.14f
            val id = repo.addFurniture(room, item.id, jitter, jitter * 0.6f)
            incrementAchievement("a_decorator")
            showToast("Placed ${item.name}!")
            onAdded(id)
        }
    }

    fun moveFurniture(item: PlacedFurniture, dx: Float, dz: Float) {
        val clamped = item.copy(
            posX = (item.posX + dx).coerceIn(-1.45f, 1.45f),
            posZ = (item.posZ + dz).coerceIn(-1.45f, 1.45f)
        )
        viewModelScope.launch { repo.updateFurniture(clamped) }
    }

    fun rotateFurniture(item: PlacedFurniture) {
        val next = item.copy(rotationDeg = (item.rotationDeg + 45f) % 360f)
        viewModelScope.launch {
            repo.updateFurniture(next)
            incrementAchievement("a_decorator")
        }
    }

    fun removeFurniture(instanceId: Long) {
        viewModelScope.launch {
            repo.removeFurniture(instanceId)
            showToast("Removed furniture")
        }
    }

    // ---------- MINI GAMES & PROGRESSION ----------
    fun rewardMiniGame(gameName: String, coinsEarned: Int, isWin: Boolean = true) {
        val cur = latestEntity ?: return
        viewModelScope.launch {
            repo.saveGameState(
                cur.copy(
                    coins = cur.coins + coinsEarned,
                    happiness = (cur.happiness + 12).coerceAtMost(100),
                    friendship = (cur.friendship + 5).coerceAtMost(100),
                    miniGameWins = cur.miniGameWins + if (isWin) 1 else 0
                )
            )
            incrementMission("m_game")
            if (isWin) incrementAchievement("a_gamer")
            showToast("$gameName! +$coinsEarned coins")
        }
    }

    fun claimDailyReward() {
        val cur = latestEntity ?: return
        val today = currentDayNumber()
        if (cur.lastLoginRewardDay >= today) {
            showToast("Already claimed today's reward!")
            return
        }
        val nextStreak = (cur.loginStreak % 7) + 1
        val reward = ProgressionCatalog.dailyRewards.firstOrNull { it.day == nextStreak }?.coins ?: 50
        viewModelScope.launch {
            repo.saveGameState(
                cur.copy(
                    coins = cur.coins + reward,
                    loginStreak = nextStreak,
                    lastLoginRewardDay = today
                )
            )
            showToast("Day $nextStreak Reward: +$reward coins!")
        }
    }

    fun claimMission(mission: DailyMission) {
        val cur = latestEntity ?: return
        if (!mission.isComplete || mission.claimed) return
        viewModelScope.launch {
            repo.updateMission(mission.copy(claimed = true))
            repo.saveGameState(cur.copy(coins = cur.coins + mission.rewardCoins))
            showToast("Mission reward: +${mission.rewardCoins} coins!")
        }
    }

    private suspend fun incrementMission(id: String) {
        val m = _uiState.value.missions.firstOrNull { it.id == id } ?: return
        if (m.claimed || m.isComplete) return
        repo.updateMission(m.copy(progress = (m.progress + 1).coerceAtMost(m.target)))
    }

    private suspend fun incrementAchievement(id: String) {
        val a = _uiState.value.achievements.firstOrNull { it.id == id } ?: return
        if (a.unlocked) return
        val nextProg = (a.progress + 1).coerceAtMost(a.target)
        val unlockedNow = nextProg >= a.target
        repo.updateAchievement(a.copy(progress = nextProg, unlocked = unlockedNow))
        if (unlockedNow) {
            val cur = latestEntity
            if (cur != null) repo.saveGameState(cur.copy(coins = cur.coins + a.rewardCoins))
            showToast("Badge Unlocked: ${a.title} (+${a.rewardCoins} coins)")
        }
    }

    private suspend fun updateAchievementProgress(id: String, absoluteValue: Int) {
        val a = _uiState.value.achievements.firstOrNull { it.id == id } ?: return
        if (a.unlocked) return
        val nextProg = absoluteValue.coerceAtMost(a.target)
        val unlockedNow = nextProg >= a.target
        repo.updateAchievement(a.copy(progress = nextProg, unlocked = unlockedNow))
        if (unlockedNow) {
            val cur = latestEntity
            if (cur != null) repo.saveGameState(cur.copy(coins = cur.coins + a.rewardCoins))
            showToast("Badge Unlocked: ${a.title} (+${a.rewardCoins} coins)")
        }
    }

    // ---------- PHOTO STUDIO ----------
    fun saveCapturedPhoto(
        bitmap: Bitmap,
        background: PhotoBackground,
        frame: PhotoFrame,
        pose: TeddyPose,
        caption: String
    ) {
        val cur = latestEntity ?: return
        viewModelScope.launch {
            val record = repo.savePhotoToAlbumAndGallery(bitmap, cur.name, background, frame, pose, caption)
            repo.saveGameState(cur.copy(photosTaken = cur.photosTaken + 1, coins = cur.coins + 15))
            incrementMission("m_photo")
            incrementAchievement("a_photog")
            val galleryNote = if (record.mediaStoreUri != null) "Saved to Gallery & Album!" else "Saved to Photo Album!"
            showToast("$galleryNote +15 coins")
        }
    }

    fun deletePhoto(photo: PhotoRecord) {
        viewModelScope.launch {
            repo.deletePhoto(photo)
            showToast("Deleted photo")
        }
    }

    // ---------- SETTINGS ----------
    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val cur = latestEntity ?: return
        val next = transform(cur.toSettings())
        viewModelScope.launch {
            repo.saveGameState(
                cur.copy(
                    soundEnabled = next.soundEnabled,
                    hapticsEnabled = next.hapticsEnabled,
                    autoBlink = next.autoBlink,
                    gentleDecay = next.gentleDecay,
                    highQualityShadows = next.highQualityShadows
                )
            )
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repo.resetAllProgress()
            showToast("Progress reset to a fresh Teddyverse!")
        }
    }
}
