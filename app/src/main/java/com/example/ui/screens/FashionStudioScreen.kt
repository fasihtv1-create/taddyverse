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
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine3d.Teddy3DView
import com.example.engine3d.rememberTeddyViewportController
import com.example.model.ClothingCategory
import com.example.model.ClothingItem
import com.example.model.ClothingSlot
import com.example.model.FashionCatalog
import com.example.model.PhotoBackground
import com.example.model.SavedOutfit
import com.example.model.TeddyPose
import com.example.ui.components.ColorSwatchRow
import com.example.ui.components.PastelChip
import com.example.ui.components.SoftControlDeck
import com.example.ui.components.StudioTopBar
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
import com.example.viewmodel.TeddyUiState

@Composable
fun FashionStudioScreen(
    state: TeddyUiState,
    onBack: () -> Unit,
    onEquipItem: (ClothingItem) -> Unit,
    onRemoveSlot: (ClothingSlot) -> Unit,
    onTintSlot: (ClothingSlot, Long) -> Unit,
    onClearAll: () -> Unit,
    onSaveOutfit: (String) -> Unit,
    onApplySavedOutfit: (SavedOutfit) -> Unit,
    onDeleteSavedOutfit: (SavedOutfit) -> Unit
) {
    val controller = rememberTeddyViewportController()
    var selectedCategory by remember { mutableStateOf(ClothingCategory.DRESSES) }
    var showSavedTab by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var outfitNameDraft by remember { mutableStateOf("Pastel Dream") }
    var previewItem by remember { mutableStateOf<ClothingItem?>(null) }

    val displayedOutfit = remember(state.outfit, previewItem) {
        val p = previewItem
        if (p != null && p.id !in state.unlockedIds) state.outfit.equip(p) else state.outfit
    }

    val categoryItems = remember(selectedCategory) { FashionCatalog.byCategory(selectedCategory) }
    val equippedSlotItem = state.outfit.itemsBySlot[selectedCategory.slot]?.let { FashionCatalog.byId(it) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PetalWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        StudioTopBar(
            title = "Fashion Studio",
            coins = state.coins,
            onBack = onBack,
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(shape = CircleShape, color = PureWhite, border = BorderStroke(1.dp, BorderPastel)) {
                        IconButton(onClick = { showSaveDialog = true }, modifier = Modifier.testTag("save_outfit_button")) {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save outfit", tint = LavenderDeep, modifier = Modifier.size(20.dp))
                        }
                    }
                    Surface(shape = CircleShape, color = PureWhite, border = BorderStroke(1.dp, BorderPastel)) {
                        IconButton(onClick = { previewItem = null; onClearAll() }, modifier = Modifier.testTag("clear_outfit_button")) {
                            Icon(Icons.Rounded.ClearAll, contentDescription = "Clear outfit", tint = CocoaText, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        )

        // Live 3D Runway Stage
        Box(
            modifier = Modifier
                .weight(0.50f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .clip(RoundedCornerShape(26.dp))
        ) {
            Teddy3DView(
                appearance = state.appearance,
                outfit = displayedOutfit,
                controller = controller,
                pose = TeddyPose.RUNWAY,
                background = PhotoBackground.RUNWAY,
                autoBlink = state.settings.autoBlink,
                showShadow = state.settings.highQualityShadows,
                modifier = Modifier.fillMaxSize()
            )

            // Preview buy CTA when tapping locked item
            previewItem?.let { pItem ->
                if (pItem.id !in state.unlockedIds) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite.copy(alpha = 0.94f),
                        border = BorderStroke(1.5.dp, GoldCoin),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Previewing ${pItem.name}", style = MaterialTheme.typography.labelLarge, color = CocoaText)
                            Button(
                                onClick = {
                                    onEquipItem(pItem)
                                    previewItem = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldCoin, contentColor = CocoaText),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(36.dp).testTag("buy_preview_item_button")
                            ) {
                                Text("Buy ${pItem.price}", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        SoftControlDeck(modifier = Modifier.weight(0.50f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 10.dp, start = 14.dp, end = 14.dp)
                    .navigationBarsPadding()
            ) {
                // Toggle Wardrobe vs Saved Outfits
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PastelChip(
                        label = "Wardrobe (19)",
                        selected = !showSavedTab,
                        onClick = { showSavedTab = false },
                        testTag = "fashion_wardrobe_tab"
                    )
                    PastelChip(
                        label = "Saved (${state.savedOutfits.size})",
                        selected = showSavedTab,
                        onClick = { showSavedTab = true },
                        testTag = "fashion_saved_tab"
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (!showSavedTab) {
                    // 19 Clothing Category Chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ClothingCategory.entries) { cat ->
                            PastelChip(
                                label = cat.label,
                                selected = cat == selectedCategory,
                                onClick = {
                                    selectedCategory = cat
                                    previewItem = null
                                },
                                testTag = "cat_${cat.name.lowercase()}"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Items in selected category
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Remove button for current slot
                        item {
                            Surface(
                                onClick = {
                                    previewItem = null
                                    onRemoveSlot(selectedCategory.slot)
                                },
                                shape = RoundedCornerShape(18.dp),
                                color = PetalWhite,
                                border = BorderStroke(1.2.dp, BorderPastel),
                                modifier = Modifier.width(86.dp).height(112.dp)
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(8.dp)
                                ) {
                                    Icon(Icons.Rounded.ClearAll, contentDescription = "Remove", tint = PlumMuted, modifier = Modifier.size(26.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("None", style = MaterialTheme.typography.labelLarge, color = PlumMuted)
                                }
                            }
                        }

                        items(categoryItems, key = { it.id }) { item ->
                            val isUnlocked = item.id in state.unlockedIds
                            val isEquipped = state.outfit.itemsBySlot[item.category.slot] == item.id
                            val isPreviewing = previewItem?.id == item.id
                            Surface(
                                onClick = {
                                    if (isUnlocked) {
                                        previewItem = null
                                        onEquipItem(item)
                                        controller.triggerPetBounce()
                                    } else {
                                        previewItem = item
                                    }
                                },
                                shape = RoundedCornerShape(18.dp),
                                color = when {
                                    isEquipped -> SoftPink
                                    isPreviewing -> LavenderSoft
                                    else -> PetalWhite
                                },
                                border = BorderStroke(
                                    width = if (isEquipped || isPreviewing) 2.dp else 1.dp,
                                    color = if (isEquipped) RoseBerry else if (isPreviewing) LavenderDeep else BorderPastel
                                ),
                                modifier = Modifier.width(104.dp).height(112.dp).testTag("item_${item.id}")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(Color(item.defaultColorHex or (0xFFL shl 24))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isEquipped) {
                                            Icon(Icons.Rounded.Check, contentDescription = "Equipped", tint = PureWhite, modifier = Modifier.size(22.dp))
                                        } else if (!isUnlocked) {
                                            Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = PureWhite, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CocoaText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!isUnlocked) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(12.dp))
                                            Text("${item.price}", style = MaterialTheme.typography.labelSmall, color = CocoaText)
                                        }
                                    } else {
                                        Text(
                                            if (isEquipped) "Wearing" else "Owned",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isEquipped) RoseBerry else LavenderDeep
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Clothing Color Tint Picker for equipped item in current slot
                    if (equippedSlotItem != null && equippedSlotItem.supportsTint) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "Tint ${equippedSlotItem.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = CocoaText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        ColorSwatchRow(
                            colors = FashionCatalog.tintPalette,
                            selectedHex = state.outfit.colorsBySlot[selectedCategory.slot] ?: equippedSlotItem.defaultColorHex,
                            onSelect = { hex -> onTintSlot(selectedCategory.slot, hex) }
                        )
                    }
                } else {
                    if (state.savedOutfits.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, tint = LavenderDeep, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("No saved outfits yet!", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                                Text("Tap the bookmark icon above to save your current look.", style = MaterialTheme.typography.bodyMedium, color = PlumMuted)
                            }
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(state.savedOutfits, key = { it.id }) { saved ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = PetalWhite,
                                    border = BorderStroke(1.dp, BorderPastel),
                                    modifier = Modifier.width(150.dp).clickable { onApplySavedOutfit(saved) }
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                saved.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = CocoaText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(onClick = { onDeleteSavedOutfit(saved) }) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete outfit", tint = DangerRose)
                                            }
                                        }
                                        Text("${saved.loadout.itemsBySlot.size} items", style = MaterialTheme.typography.bodyMedium, color = PlumMuted)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(
                                            onClick = { onApplySavedOutfit(saved) },
                                            colors = ButtonDefaults.buttonColors(containerColor = RoseBerry),
                                            modifier = Modifier.fillMaxWidth().height(40.dp)
                                        ) {
                                            Text("Wear")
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

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = PureWhite,
            title = { Text("Save Favorite Outfit", style = MaterialTheme.typography.headlineMedium, color = CocoaText) },
            text = {
                OutlinedTextField(
                    value = outfitNameDraft,
                    onValueChange = { if (it.length <= 24) outfitNameDraft = it },
                    singleLine = true,
                    label = { Text("Outfit name") },
                    modifier = Modifier.fillMaxWidth().testTag("outfit_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveOutfit(outfitNameDraft)
                        showSaveDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseBerry)
                ) {
                    Text("Save Look")
                }
            },
            dismissButton = { TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") } }
        )
    }
}
