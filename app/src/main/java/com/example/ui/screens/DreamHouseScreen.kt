package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine3d.DreamHouse3DView
import com.example.model.FurnitureCatalogItem
import com.example.model.FurnitureCategory
import com.example.model.HouseCatalog
import com.example.model.PlacedFurniture
import com.example.model.RoomType
import com.example.model.WallpaperStyle
import com.example.ui.components.PastelChip
import com.example.ui.components.SoftControlDeck
import com.example.ui.components.StudioTopBar
import com.example.ui.components.ViewportHintPill
import com.example.ui.theme.BorderPastel
import com.example.ui.theme.CocoaText
import com.example.ui.theme.DangerRose
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderSoft
import com.example.ui.theme.PetalWhite
import com.example.ui.theme.PlumMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseBerry
import com.example.ui.theme.SoftPink
import com.example.viewmodel.RoomUiInfo
import com.example.viewmodel.TeddyUiState

private enum class HouseTab(val label: String) {
    FURNITURE("Add Decor"),
    PLACED("Edit Room"),
    WALLPAPER("Wallpapers")
}

@Composable
fun DreamHouseScreen(
    state: TeddyUiState,
    onBack: () -> Unit,
    onUnlockRoom: (RoomType) -> Unit,
    onSetWallpaper: (RoomType, WallpaperStyle) -> Unit,
    onPlaceFurniture: (RoomType, FurnitureCatalogItem, (Long) -> Unit) -> Unit,
    onMoveFurniture: (PlacedFurniture, Float, Float) -> Unit,
    onRotateFurniture: (PlacedFurniture) -> Unit,
    onRemoveFurniture: (Long) -> Unit
) {
    var activeRoom by remember { mutableStateOf(RoomType.BEDROOM) }
    var activeTab by remember { mutableStateOf(HouseTab.FURNITURE) }
    var selectedCategory by remember { mutableStateOf(FurnitureCategory.BEDS) }
    var selectedInstanceId by remember { mutableStateOf<Long?>(null) }
    var moveMode by remember { mutableStateOf(false) }

    val roomInfo = state.roomConfigs[activeRoom] ?: RoomUiInfo(unlocked = activeRoom.price == 0)
    val roomFurniture = remember(state.placedFurniture, activeRoom) {
        state.placedFurniture.filter { it.room == activeRoom }
    }
    val selectedItem = remember(roomFurniture, selectedInstanceId) {
        roomFurniture.firstOrNull { it.instanceId == selectedInstanceId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PetalWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        StudioTopBar(title = "Dream House", coins = state.coins, onBack = onBack)

        // Room Switcher Pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(RoomType.entries) { room ->
                val unlocked = (state.roomConfigs[room]?.unlocked) ?: (room.price == 0)
                PastelChip(
                    label = room.label,
                    badge = if (unlocked) null else "${room.price}",
                    selected = room == activeRoom,
                    onClick = {
                        activeRoom = room
                        selectedInstanceId = null
                        moveMode = false
                    },
                    testTag = "room_${room.name.lowercase()}"
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))

        // Live 3D Cutaway Dollhouse Viewport
        Box(
            modifier = Modifier
                .weight(0.50f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .clip(RoundedCornerShape(26.dp))
        ) {
            DreamHouse3DView(
                room = activeRoom,
                wallpaper = roomInfo.wallpaper,
                furniture = roomFurniture,
                selectedInstanceId = selectedInstanceId,
                appearance = state.appearance,
                outfit = state.outfit,
                moveMode = moveMode,
                onDragSelectedFurniture = { dx, dz ->
                    val cur = selectedItem ?: return@DreamHouse3DView
                    onMoveFurniture(cur, dx, dz)
                },
                modifier = Modifier.fillMaxSize()
            )

            // Locked Room Unlock Overlay
            if (!roomInfo.unlocked) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = PureWhite.copy(alpha = 0.94f),
                    border = BorderStroke(2.dp, GoldCoin),
                    shadowElevation = 8.dp,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(32.dp))
                        Text("Unlock ${activeRoom.label}", style = MaterialTheme.typography.titleLarge, color = CocoaText)
                        Button(
                            onClick = { onUnlockRoom(activeRoom) },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldCoin, contentColor = CocoaText),
                            modifier = Modifier.testTag("unlock_room_button")
                        ) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Unlock for ${activeRoom.price}")
                        }
                    }
                }
            } else {
                ViewportHintPill(
                    text = if (moveMode && selectedItem != null) "Drag to move selected item!" else "Drag to orbit • Pinch to zoom",
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp)
                )

                // Floating action bar when a furniture piece is selected
                if (selectedItem != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PureWhite.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, BorderPastel),
                        shadowElevation = 5.dp,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PastelChip(
                                label = if (moveMode) "Moving" else "Move",
                                selected = moveMode,
                                onClick = { moveMode = !moveMode },
                                testTag = "furniture_move_toggle"
                            )
                            Surface(
                                onClick = { onRotateFurniture(selectedItem) },
                                shape = CircleShape,
                                color = LavenderSoft
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.RotateRight, contentDescription = "Rotate", tint = LavenderDeep, modifier = Modifier.size(18.dp))
                                    Text("45°", style = MaterialTheme.typography.labelSmall, color = LavenderDeep)
                                }
                            }
                            Surface(
                                onClick = {
                                    onRemoveFurniture(selectedItem.instanceId)
                                    selectedInstanceId = null
                                    moveMode = false
                                },
                                shape = CircleShape,
                                color = SoftPink
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Remove furniture",
                                    tint = DangerRose,
                                    modifier = Modifier.padding(8.dp).size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        SoftControlDeck(modifier = Modifier.weight(0.46f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 10.dp, start = 14.dp, end = 14.dp)
                    .navigationBarsPadding()
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HouseTab.entries.forEach { tab ->
                        PastelChip(
                            label = tab.label,
                            selected = tab == activeTab,
                            onClick = { activeTab = tab }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                when (activeTab) {
                    HouseTab.FURNITURE -> {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(FurnitureCategory.entries) { cat ->
                                PastelChip(
                                    label = cat.label,
                                    selected = cat == selectedCategory,
                                    onClick = { selectedCategory = cat }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        val catItems = remember(selectedCategory) {
                            HouseCatalog.furniture.filter { it.category == selectedCategory }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(catItems, key = { it.id }) { item ->
                                val isUnlocked = item.id in state.unlockedIds
                                Surface(
                                    onClick = {
                                        if (!roomInfo.unlocked) return@Surface
                                        onPlaceFurniture(activeRoom, item) { newId ->
                                            selectedInstanceId = newId
                                            moveMode = true
                                        }
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    color = PetalWhite,
                                    border = BorderStroke(1.dp, BorderPastel),
                                    modifier = Modifier.width(114.dp).height(104.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(Color(item.primaryHex or (0xFFL shl 24))),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                if (isUnlocked) Icons.Rounded.Add else Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = PureWhite,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            item.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CocoaText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            if (isUnlocked) "Place" else "${item.price} coins",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isUnlocked) LavenderDeep else Color(0xFFB57214)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HouseTab.PLACED -> {
                        if (roomFurniture.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("This room is empty — add decor to start!", style = MaterialTheme.typography.bodyMedium, color = PlumMuted)
                            }
                        } else {
                            Text("Tap an item to move, rotate, or remove:", style = MaterialTheme.typography.bodyMedium, color = PlumMuted)
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(roomFurniture, key = { it.instanceId }) { placed ->
                                    val cat = HouseCatalog.byId(placed.itemId)
                                    val isSel = placed.instanceId == selectedInstanceId
                                    Surface(
                                        onClick = {
                                            selectedInstanceId = placed.instanceId
                                            moveMode = true
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (isSel) SoftPink else PetalWhite,
                                        border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) RoseBerry else BorderPastel)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Rounded.OpenWith, contentDescription = null, tint = if (isSel) RoseBerry else LavenderDeep, modifier = Modifier.size(16.dp))
                                            Text(cat?.name ?: placed.itemId, style = MaterialTheme.typography.labelLarge, color = CocoaText)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HouseTab.WALLPAPER -> {
                        Text("Choose Wallpaper Pattern", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(WallpaperStyle.entries) { wall ->
                                val sel = roomInfo.wallpaper == wall
                                Surface(
                                    onClick = { onSetWallpaper(activeRoom, wall) },
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color(wall.wallHex or (0xFFL shl 24)),
                                    border = BorderStroke(if (sel) 3.dp else 1.dp, if (sel) RoseBerry else BorderPastel),
                                    modifier = Modifier.width(108.dp).height(88.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                                        Text(wall.label, style = MaterialTheme.typography.labelLarge, color = CocoaText)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
