package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.AppSettings
import com.example.model.DailyMission
import com.example.model.PhotoRecord
import com.example.model.SavedOutfit
import com.example.ui.components.PastelActionButton
import com.example.ui.components.PastelChip
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.BorderPastel
import com.example.ui.theme.CocoaText
import com.example.ui.theme.DangerRose
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderSoft
import com.example.ui.theme.MintNeed
import com.example.ui.theme.PetalWhite
import com.example.ui.theme.PlumMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseBerry
import com.example.ui.theme.SoftPink
import com.example.viewmodel.TeddyUiState
import java.io.File

private enum class CollectionTab(val label: String) {
    ALBUM("Photos"),
    OUTFITS("Outfits"),
    BADGES("Badges"),
    MISSIONS("Missions")
}

@Composable
fun MyCollectionScreen(
    state: TeddyUiState,
    onBack: () -> Unit,
    onOpenPhotoStudio: () -> Unit,
    onDeletePhoto: (PhotoRecord) -> Unit,
    onWearOutfit: (SavedOutfit) -> Unit,
    onDeleteOutfit: (SavedOutfit) -> Unit,
    onClaimMission: (DailyMission) -> Unit
) {
    var activeTab by remember { mutableStateOf(CollectionTab.ALBUM) }
    var viewingPhoto by remember { mutableStateOf<PhotoRecord?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PetalWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .navigationBarsPadding()
    ) {
        StudioTopBar(title = "My Collection", coins = state.coins, onBack = onBack)

        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(CollectionTab.entries) { tab ->
                PastelChip(
                    label = when (tab) {
                        CollectionTab.ALBUM -> "Photos (${state.photos.size})"
                        CollectionTab.OUTFITS -> "Outfits (${state.savedOutfits.size})"
                        CollectionTab.BADGES -> "Badges (${state.achievements.count { it.unlocked }})"
                        CollectionTab.MISSIONS -> "Missions"
                    },
                    selected = tab == activeTab,
                    onClick = { activeTab = tab }
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        when (activeTab) {
            CollectionTab.ALBUM -> {
                if (state.photos.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = LavenderDeep, modifier = Modifier.size(48.dp))
                            Text("Your Photo Album is empty", style = MaterialTheme.typography.titleLarge, color = CocoaText)
                            Text("Snap adorable 3D portraits in Photo Studio!", style = MaterialTheme.typography.bodyMedium, color = PlumMuted)
                            PastelActionButton("Open Photo Studio", onOpenPhotoStudio, icon = Icons.Rounded.CameraAlt)
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.photos, key = { it.id }) { photo ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = PureWhite,
                                border = BorderStroke(1.dp, BorderPastel),
                                shadowElevation = 3.dp,
                                modifier = Modifier.clickable { viewingPhoto = photo }
                            ) {
                                Column {
                                    AsyncImage(
                                        model = File(photo.filePath),
                                        contentDescription = photo.caption,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth().aspectRatio(0.8f).clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            photo.caption,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CocoaText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = { onDeletePhoto(photo) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete photo", tint = DangerRose, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            CollectionTab.OUTFITS -> {
                if (state.savedOutfits.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Checkroom, contentDescription = null, tint = RoseBerry, modifier = Modifier.size(44.dp))
                            Text("No saved outfits yet", style = MaterialTheme.typography.titleLarge, color = CocoaText)
                            Text("Save favorite looks inside Fashion Studio!", style = MaterialTheme.typography.bodyMedium, color = PlumMuted)
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.savedOutfits, key = { it.id }) { outfit ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = PureWhite,
                                border = BorderStroke(1.dp, BorderPastel),
                                shadowElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier.size(44.dp).clip(CircleShape).background(SoftPink),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Checkroom, contentDescription = null, tint = RoseBerry)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(outfit.name, style = MaterialTheme.typography.titleMedium, color = CocoaText)
                                        Text("${outfit.loadout.itemsBySlot.size} pieces", style = MaterialTheme.typography.bodyMedium, color = PlumMuted)
                                    }
                                    Button(
                                        onClick = { onWearOutfit(outfit) },
                                        colors = ButtonDefaults.buttonColors(containerColor = RoseBerry)
                                    ) { Text("Wear") }
                                    IconButton(onClick = { onDeleteOutfit(outfit) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete outfit", tint = DangerRose)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            CollectionTab.BADGES -> {
                LazyColumn(
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.achievements, key = { it.id }) { badge ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (badge.unlocked) GoldSoft.copy(alpha = 0.7f) else PureWhite,
                            border = BorderStroke(1.5.dp, if (badge.unlocked) GoldCoin else BorderPastel),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(46.dp).clip(CircleShape)
                                        .background(if (badge.unlocked) GoldCoin else LavenderSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (badge.unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (badge.unlocked) PureWhite else LavenderDeep
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(badge.title, style = MaterialTheme.typography.titleMedium, color = CocoaText)
                                    Text(badge.description, style = MaterialTheme.typography.bodyMedium, color = PlumMuted)
                                    Text("${badge.progress} / ${badge.target} • +${badge.rewardCoins} coins", style = MaterialTheme.typography.labelSmall, color = LavenderDeep)
                                }
                                if (badge.unlocked) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Unlocked", tint = MintNeed)
                                }
                            }
                        }
                    }
                }
            }

            CollectionTab.MISSIONS -> {
                LazyColumn(
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.missions, key = { it.id }) { m ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, BorderPastel),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.title, style = MaterialTheme.typography.titleMedium, color = CocoaText)
                                    Text(m.description, style = MaterialTheme.typography.bodyMedium, color = PlumMuted)
                                    Text("Progress: ${m.progress}/${m.target}", style = MaterialTheme.typography.labelSmall, color = RoseBerry)
                                }
                                when {
                                    m.claimed -> Text("Claimed", style = MaterialTheme.typography.labelLarge, color = MintNeed)
                                    m.isComplete -> Button(
                                        onClick = { onClaimMission(m) },
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldCoin, contentColor = CocoaText)
                                    ) { Text("+${m.rewardCoins}") }
                                    else -> Text("+${m.rewardCoins} coins", style = MaterialTheme.typography.labelLarge, color = LavenderDeep)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    viewingPhoto?.let { photo ->
        AlertDialog(
            onDismissRequest = { viewingPhoto = null },
            containerColor = PureWhite,
            title = { Text(photo.caption, style = MaterialTheme.typography.titleLarge, color = CocoaText) },
            text = {
                AsyncImage(
                    model = File(photo.filePath),
                    contentDescription = photo.caption,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(340.dp).clip(RoundedCornerShape(18.dp))
                )
            },
            confirmButton = {
                TextButton(onClick = { viewingPhoto = null }) { Text("Close") }
            },
            dismissButton = {
                TextButton(onClick = {
                    onDeletePhoto(photo)
                    viewingPhoto = null
                }) { Text("Delete", color = DangerRose) }
            }
        )
    }
}

@Composable
fun SettingsScreen(
    state: TeddyUiState,
    onBack: () -> Unit,
    onRenameTeddy: (String) -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onResetProgress: () -> Unit
) {
    var nameDraft by remember(state.appearance.name) { mutableStateOf(state.appearance.name) }
    var showResetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PetalWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .navigationBarsPadding()
    ) {
        StudioTopBar(title = "Settings", coins = state.coins, onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(shape = RoundedCornerShape(22.dp), color = PureWhite, border = BorderStroke(1.dp, BorderPastel)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Teddy Name", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = nameDraft,
                            onValueChange = { if (it.length <= 18) nameDraft = it },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onRenameTeddy(nameDraft.trim().ifBlank { "Mochi" }) },
                            colors = ButtonDefaults.buttonColors(containerColor = RoseBerry)
                        ) { Text("Save") }
                    }
                }
            }

            Surface(shape = RoundedCornerShape(22.dp), color = PureWhite, border = BorderStroke(1.dp, BorderPastel)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Preferences", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                    SettingToggleRow("Sound Effects", "Play cozy chime feedback", state.settings.soundEnabled) { v ->
                        onUpdateSettings { it.copy(soundEnabled = v) }
                    }
                    SettingToggleRow("Haptic Touch", "Gentle vibration on pets & taps", state.settings.hapticsEnabled) { v ->
                        onUpdateSettings { it.copy(hapticsEnabled = v) }
                    }
                    SettingToggleRow("Auto Blink", "Natural blinking eye animation", state.settings.autoBlink) { v ->
                        onUpdateSettings { it.copy(autoBlink = v) }
                    }
                    SettingToggleRow("Gentle Needs Decay", "Keep needs cozy & slow-moving", state.settings.gentleDecay) { v ->
                        onUpdateSettings { it.copy(gentleDecay = v) }
                    }
                    SettingToggleRow("Contact Shadows", "Soft grounded 3D shadow under teddy", state.settings.highQualityShadows) { v ->
                        onUpdateSettings { it.copy(highQualityShadows = v) }
                    }
                }
            }

            Surface(shape = RoundedCornerShape(22.dp), color = PureWhite, border = BorderStroke(1.dp, BorderPastel)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("About Teddyverse", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                    Text("Version 1.0 • My Little Teddy World", style = MaterialTheme.typography.bodyMedium, color = PlumMuted)
                    Text(
                        "All teddy appearances, outfits, dream house rooms, coins, badges, and photo album data are saved automatically on your device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlumMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = { showResetDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRose, contentColor = PureWhite),
                        modifier = Modifier.fillMaxWidth().testTag("reset_progress_button")
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset Progress")
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = PureWhite,
            title = { Text("Reset Teddyverse?", style = MaterialTheme.typography.headlineMedium, color = CocoaText) },
            text = { Text("This clears saved outfits, photos, room furniture, and resets coins back to 250.", style = MaterialTheme.typography.bodyMedium, color = PlumMuted) },
            confirmButton = {
                Button(
                    onClick = {
                        onResetProgress()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRose)
                ) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { showResetDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SettingToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = CocoaText)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = PlumMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = RoseBerry)
        )
    }
}
