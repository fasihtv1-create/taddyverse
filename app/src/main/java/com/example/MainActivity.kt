package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppScreen
import com.example.ui.components.RewardToastBanner
import com.example.ui.screens.BeautySalonScreen
import com.example.ui.screens.CreateTeddyScreen
import com.example.ui.screens.DreamHouseScreen
import com.example.ui.screens.FashionStudioScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MiniGamesScreen
import com.example.ui.screens.MyCollectionScreen
import com.example.ui.screens.PhotoStudioScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TeddyLifeScreen
import com.example.ui.theme.TeddyverseTheme
import com.example.viewmodel.TeddyViewModel
import com.example.viewmodel.TeddyViewModel.CareAction
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val viewModel: TeddyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TeddyverseTheme {
                TeddyverseApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun TeddyverseApp(viewModel: TeddyViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = state.currentScreen != AppScreen.HOME && state.currentScreen != AppScreen.SPLASH) {
        viewModel.navigateBack()
    }

    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(2300L)
            viewModel.clearToast()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = state.currentScreen,
            animationSpec = tween(220),
            label = "screen_crossfade"
        ) { screen ->
            when (screen) {
                AppScreen.SPLASH -> SplashScreen(onFinished = { viewModel.finishSplash() })
                AppScreen.HOME -> HomeScreen(
                    state = state,
                    onNavigate = { viewModel.navigateTo(it) },
                    onPetTeddy = { viewModel.performCareAction(CareAction.PET) },
                    onClaimDailyReward = { viewModel.claimDailyReward() },
                    onClaimMission = { viewModel.claimMission(it) }
                )
                AppScreen.CREATE -> CreateTeddyScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onUpdateAppearance = { viewModel.updateAppearance(it) }
                )
                AppScreen.FASHION -> FashionStudioScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onEquipItem = { viewModel.equipClothing(it) },
                    onRemoveSlot = { viewModel.removeClothingSlot(it) },
                    onTintSlot = { slot, hex -> viewModel.tintClothingSlot(slot, hex) },
                    onClearAll = { viewModel.clearAllClothing() },
                    onSaveOutfit = { viewModel.saveFavoriteOutfit(it) },
                    onApplySavedOutfit = { viewModel.applyFavoriteOutfit(it) },
                    onDeleteSavedOutfit = { viewModel.deleteFavoriteOutfit(it) }
                )
                AppScreen.SALON -> BeautySalonScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onUpdateAppearance = { viewModel.updateAppearance(it) }
                )
                AppScreen.LIFE -> TeddyLifeScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onCareAction = { viewModel.performCareAction(it) }
                )
                AppScreen.HOUSE -> DreamHouseScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onUnlockRoom = { viewModel.unlockRoom(it) },
                    onSetWallpaper = { room, wall -> viewModel.setWallpaper(room, wall) },
                    onPlaceFurniture = { room, item, onAdded -> viewModel.placeFurnitureItem(room, item, onAdded) },
                    onMoveFurniture = { item, dx, dz -> viewModel.moveFurniture(item, dx, dz) },
                    onRotateFurniture = { viewModel.rotateFurniture(it) },
                    onRemoveFurniture = { viewModel.removeFurniture(it) }
                )
                AppScreen.GAMES -> MiniGamesScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onOpenFashion = { viewModel.navigateTo(AppScreen.FASHION) },
                    onRewardEarned = { name, coins, isWin -> viewModel.rewardMiniGame(name, coins, isWin) }
                )
                AppScreen.PHOTO -> PhotoStudioScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onOpenAlbum = { viewModel.navigateTo(AppScreen.COLLECTION) },
                    onPhotoCaptured = { bmp, bg, frame, pose, cap ->
                        viewModel.saveCapturedPhoto(bmp, bg, frame, pose, cap)
                    }
                )
                AppScreen.COLLECTION -> MyCollectionScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onOpenPhotoStudio = { viewModel.navigateTo(AppScreen.PHOTO) },
                    onDeletePhoto = { viewModel.deletePhoto(it) },
                    onWearOutfit = { viewModel.applyFavoriteOutfit(it) },
                    onDeleteOutfit = { viewModel.deleteFavoriteOutfit(it) },
                    onClaimMission = { viewModel.claimMission(it) }
                )
                AppScreen.SETTINGS -> SettingsScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onRenameTeddy = { newName ->
                        viewModel.updateAppearance { it.copy(name = newName) }
                        viewModel.showToast("Renamed to $newName!")
                    },
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onResetProgress = { viewModel.resetProgress() }
                )
            }
        }

        // Floating Pastel Toast Feedback Banner
        RewardToastBanner(
            message = state.toastMessage,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 62.dp)
        )
    }
}
