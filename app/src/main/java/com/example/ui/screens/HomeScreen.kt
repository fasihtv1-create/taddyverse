package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.engine3d.Teddy3DView
import com.example.model.AppScreen
import com.example.model.PhotoBackground
import com.example.model.ProgressionCatalog
import com.example.model.TeddyPose
import com.example.ui.components.CoinBadge
import com.example.ui.components.PastelActionButton
import com.example.ui.components.ViewportHintPill
import com.example.ui.theme.BorderPastel
import com.example.ui.theme.CocoaText
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderPrimary
import com.example.ui.theme.LavenderSoft
import com.example.ui.theme.MintNeed
import com.example.ui.theme.PeachNeed
import com.example.ui.theme.PetalWhite
import com.example.ui.theme.PlumMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseBerry
import com.example.ui.theme.SoftPink
import com.example.viewmodel.TeddyUiState
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1700L)
        onFinished()
    }
    val inf = rememberInfiniteTransition(label = "splash")
    val bounce by inf.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bounce"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFFFCE2EE), Color(0xFFEDE2FA), Color(0xFFFFF8F2)))
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = CircleShape,
                shadowElevation = 14.dp,
                color = PureWhite,
                border = BorderStroke(4.dp, SoftPink),
                modifier = Modifier.size(138.dp).scale(bounce)
            ) {
                val preview = if (LocalInspectionMode.current) painterResource(R.drawable.ic_teddy_icon_art) else null
                AsyncImage(
                    model = R.drawable.ic_teddy_icon_art,
                    contentDescription = "Teddyverse Emblem",
                    placeholder = preview,
                    error = preview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "TEDDYVERSE",
                style = MaterialTheme.typography.displayLarge,
                color = RoseBerry
            )
            Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.titleMedium,
                color = LavenderDeep
            )
            Spacer(modifier = Modifier.height(20.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = PureWhite.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, BorderPastel)
            ) {
                Text(
                    text = "Loading your plush world…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlumMuted,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    state: TeddyUiState,
    onNavigate: (AppScreen) -> Unit,
    onPetTeddy: () -> Unit,
    onClaimDailyReward: () -> Unit,
    onClaimMission: (com.example.model.DailyMission) -> Unit
) {
    var showRewardsDialog by remember { mutableStateOf(false) }
    var showMissionsDialog by remember { mutableStateOf(false) }
    val claimableMissions = state.missions.count { it.isComplete && !it.claimed }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PetalWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Hi, ${state.appearance.name}'s Friend!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlumMuted
                )
                Text(
                    text = "Teddyverse",
                    style = MaterialTheme.typography.headlineMedium,
                    color = RoseBerry
                )
            }
            CoinBadge(coins = state.coins)
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
                shape = CircleShape,
                color = PureWhite,
                border = BorderStroke(1.dp, BorderPastel),
                shadowElevation = 2.dp
            ) {
                IconButton(
                    onClick = { onNavigate(AppScreen.SETTINGS) },
                    modifier = Modifier.testTag("settings_button")
                ) {
                    Icon(
                        Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = CocoaText
                    )
                }
            }
        }

        // Live Interactive 3D Teddy Hero Viewport
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .clip(RoundedCornerShape(28.dp))
        ) {
            Teddy3DView(
                appearance = state.appearance,
                outfit = state.outfit,
                pose = if (state.needs.isSleeping) TeddyPose.SLEEP else TeddyPose.WAVE,
                background = if (state.needs.isSleeping) PhotoBackground.STARRY else PhotoBackground.DREAMLAND,
                isSleeping = state.needs.isSleeping,
                autoBlink = state.settings.autoBlink,
                showShadow = state.settings.highQualityShadows,
                cameraZoomOverride = 4.25f,
                modifier = Modifier.fillMaxSize(),
                onTapTeddy = onPetTeddy
            )

            // Floating Daily Reward & Missions Pills (left column)
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FloatingBadgeButton(
                    icon = Icons.Rounded.CardGiftcard,
                    label = if (state.canClaimDailyReward) "Daily Gift!" else "Day ${state.loginStreak}",
                    containerColor = if (state.canClaimDailyReward) GoldSoft else PureWhite.copy(alpha = 0.92f),
                    tint = if (state.canClaimDailyReward) Color(0xFFC77D10) else LavenderDeep,
                    onClick = { showRewardsDialog = true },
                    testTag = "daily_rewards_button"
                )
                FloatingBadgeButton(
                    icon = Icons.Rounded.TaskAlt,
                    label = if (claimableMissions > 0) "Missions ($claimableMissions)" else "Missions",
                    containerColor = if (claimableMissions > 0) SoftPink else PureWhite.copy(alpha = 0.92f),
                    tint = RoseBerry,
                    onClick = { showMissionsDialog = true },
                    testTag = "missions_button"
                )
            }

            // Mood chip top-right
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .clickable { onNavigate(AppScreen.LIFE) },
                shape = RoundedCornerShape(50),
                color = PureWhite.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, BorderPastel)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = RoseBerry, modifier = Modifier.size(15.dp))
                    Text("${state.needs.averageMood}% Happy", style = MaterialTheme.typography.labelSmall, color = CocoaText)
                }
            }

            ViewportHintPill(
                text = "Tap to pet • Drag to spin 360°",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 4 Primary Hero Action Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PastelActionButton(
                text = "Play",
                icon = Icons.Rounded.SportsEsports,
                containerColor = RoseBerry,
                onClick = { onNavigate(AppScreen.GAMES) },
                testTag = "home_play_button",
                modifier = Modifier.weight(1f)
            )
            PastelActionButton(
                text = "Dress Up",
                icon = Icons.Rounded.Checkroom,
                containerColor = LavenderPrimary,
                onClick = { onNavigate(AppScreen.FASHION) },
                testTag = "home_fashion_button",
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PastelActionButton(
                text = "Create Teddy",
                icon = Icons.Rounded.Palette,
                containerColor = PeachNeed,
                contentColor = PureWhite,
                onClick = { onNavigate(AppScreen.CREATE) },
                testTag = "home_create_button",
                modifier = Modifier.weight(1f)
            )
            PastelActionButton(
                text = "Teddy House",
                icon = Icons.Rounded.Home,
                containerColor = MintNeed,
                contentColor = PureWhite,
                onClick = { onNavigate(AppScreen.HOUSE) },
                testTag = "home_house_button",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Complete 10-Section Explore Dock (Beauty Salon, Life, Photo, Collection, Settings + all main)
        val exploreItems = listOf(
            ExploreTileData(AppScreen.SALON, "Salon", Icons.Rounded.Face, Color(0xFFFFE0EE), RoseBerry),
            ExploreTileData(AppScreen.LIFE, "Care", Icons.Rounded.Favorite, Color(0xFFE7F7F0), Color(0xFF2F8E6E)),
            ExploreTileData(AppScreen.PHOTO, "Photo", Icons.Rounded.CameraAlt, Color(0xFFEEE4FB), LavenderDeep),
            ExploreTileData(AppScreen.COLLECTION, "Album", Icons.Rounded.Collections, Color(0xFFFFF2D6), Color(0xFFB87812)),
            ExploreTileData(AppScreen.CREATE, "Create", Icons.Rounded.Palette, Color(0xFFFFE8DC), Color(0xFFC25C36)),
            ExploreTileData(AppScreen.FASHION, "Style", Icons.Rounded.Checkroom, Color(0xFFFDE0EC), RoseBerry),
            ExploreTileData(AppScreen.HOUSE, "House", Icons.Rounded.Home, Color(0xFFE5F2FC), Color(0xFF3E78AD)),
            ExploreTileData(AppScreen.GAMES, "Games", Icons.Rounded.SportsEsports, Color(0xFFECE4FC), LavenderDeep)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            items(exploreItems) { tile ->
                Surface(
                    onClick = { onNavigate(tile.screen) },
                    shape = RoundedCornerShape(18.dp),
                    color = tile.bg,
                    border = BorderStroke(1.dp, BorderPastel.copy(alpha = 0.8f)),
                    modifier = Modifier.width(68.dp).testTag("dock_${tile.screen.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(tile.icon, contentDescription = tile.label, tint = tile.tint, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(tile.label, style = MaterialTheme.typography.labelSmall, color = CocoaText)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }

    if (showRewardsDialog) {
        AlertDialog(
            onDismissRequest = { showRewardsDialog = false },
            containerColor = PureWhite,
            title = { Text("Daily Login Rewards", style = MaterialTheme.typography.headlineMedium, color = CocoaText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Current streak: ${state.loginStreak} / 7 days",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlumMuted
                    )
                    ProgressionCatalog.dailyRewards.chunked(4).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            row.forEach { day ->
                                val claimed = day.day <= state.loginStreak
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (claimed) SoftPink else GoldSoft.copy(alpha = 0.65f),
                                    border = BorderStroke(1.dp, BorderPastel)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(day.label, style = MaterialTheme.typography.labelSmall, color = CocoaText)
                                        Text("+${day.coins}", style = MaterialTheme.typography.labelLarge, color = if (claimed) RoseBerry else CocoaText)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClaimDailyReward()
                        showRewardsDialog = false
                    },
                    enabled = state.canClaimDailyReward,
                    colors = ButtonDefaults.buttonColors(containerColor = RoseBerry)
                ) {
                    Text(if (state.canClaimDailyReward) "Claim Reward" else "Come Back Tomorrow")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRewardsDialog = false }) { Text("Close") }
            }
        )
    }

    if (showMissionsDialog) {
        AlertDialog(
            onDismissRequest = { showMissionsDialog = false },
            containerColor = PureWhite,
            title = { Text("Daily Missions", style = MaterialTheme.typography.headlineMedium, color = CocoaText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.missions.forEach { m ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = PetalWhite,
                            border = BorderStroke(1.dp, BorderPastel),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.title, style = MaterialTheme.typography.titleMedium, color = CocoaText)
                                    Text("${m.description} (${m.progress}/${m.target})", style = MaterialTheme.typography.labelSmall, color = PlumMuted)
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                if (m.claimed) {
                                    Text("Done", style = MaterialTheme.typography.labelSmall, color = MintNeed)
                                } else if (m.isComplete) {
                                    Button(
                                        onClick = { onClaimMission(m) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldCoin, contentColor = CocoaText)
                                    ) {
                                        Text("+${m.rewardCoins}", style = MaterialTheme.typography.labelSmall)
                                    }
                                } else {
                                    Text("+${m.rewardCoins}", style = MaterialTheme.typography.labelLarge, color = LavenderDeep)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMissionsDialog = false }) { Text("Close") }
            }
        )
    }
}

private data class ExploreTileData(
    val screen: AppScreen,
    val label: String,
    val icon: ImageVector,
    val bg: Color,
    val tint: Color
)

@Composable
private fun FloatingBadgeButton(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(1.dp, BorderPastel),
        shadowElevation = 3.dp,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = CocoaText)
        }
    }
}
