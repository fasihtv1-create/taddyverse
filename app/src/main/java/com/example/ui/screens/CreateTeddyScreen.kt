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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.unit.dp
import com.example.engine3d.Teddy3DView
import com.example.engine3d.rememberTeddyViewportController
import com.example.model.BodySize
import com.example.model.EarStyle
import com.example.model.EyeColor
import com.example.model.EyeShape
import com.example.model.FacialExpression
import com.example.model.FurPreset
import com.example.model.FurTexture
import com.example.model.MouthStyle
import com.example.model.NoseStyle
import com.example.model.PhotoBackground
import com.example.model.TeddyAppearance
import com.example.model.TeddyPose
import com.example.ui.components.ColorSwatchRow
import com.example.ui.components.PastelChip
import com.example.ui.components.SoftControlDeck
import com.example.ui.components.StudioTopBar
import com.example.ui.components.ViewportHintPill
import com.example.ui.theme.BorderPastel
import com.example.ui.theme.CocoaText
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderSoft
import com.example.ui.theme.PetalWhite
import com.example.ui.theme.PlumMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseBerry
import com.example.viewmodel.TeddyUiState
import kotlin.random.Random

private enum class CreatorTab(val label: String) {
    FUR("Fur"),
    EYES("Eyes"),
    FACE("Nose & Mouth"),
    EARS("Ears"),
    BODY("Body")
}

@Composable
fun CreateTeddyScreen(
    state: TeddyUiState,
    onBack: () -> Unit,
    onUpdateAppearance: ((TeddyAppearance) -> TeddyAppearance) -> Unit
) {
    val controller = rememberTeddyViewportController()
    var activeTab by remember { mutableStateOf(CreatorTab.FUR) }
    var showNameDialog by remember { mutableStateOf(false) }
    var nameDraft by remember(state.appearance.name) { mutableStateOf(state.appearance.name) }

    val customFurPalette = listOf(
        0xFFB0784EL, 0xFF8C5838L, 0xFFDFAD68L, 0xFFEEDAB8L, 0xFFF9F6F2L,
        0xFFF3A7C2L, 0xFFECA0D2L, 0xFFC5B1E6L, 0xFFAADEC9L, 0xFFA6CEF7L,
        0xFFFFC1A6L, 0xFF3E3A42L
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PetalWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        StudioTopBar(
            title = "Create ${state.appearance.name}",
            coins = state.coins,
            onBack = onBack,
            trailing = {
                Surface(
                    shape = CircleShape,
                    color = PureWhite,
                    border = BorderStroke(1.dp, BorderPastel)
                ) {
                    IconButton(onClick = { showNameDialog = true }, modifier = Modifier.testTag("rename_teddy_button")) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Rename teddy", tint = CocoaText, modifier = Modifier.size(18.dp))
                    }
                }
            }
        )

        // Live 3D Stage
        Box(
            modifier = Modifier
                .weight(0.52f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .clip(RoundedCornerShape(26.dp))
        ) {
            Teddy3DView(
                appearance = state.appearance,
                outfit = state.outfit,
                controller = controller,
                pose = TeddyPose.IDLE,
                background = PhotoBackground.DREAMLAND,
                autoBlink = state.settings.autoBlink,
                showShadow = state.settings.highQualityShadows,
                modifier = Modifier.fillMaxSize()
            )
            ViewportHintPill(
                text = "Drag 360° • Pinch to zoom",
                modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)
            )
            Row(
                modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = PureWhite.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, BorderPastel)
                ) {
                    IconButton(
                        onClick = { controller.resetCamera() },
                        modifier = Modifier.testTag("reset_camera_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset view", tint = CocoaText)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = LavenderSoft,
                    border = BorderStroke(1.dp, BorderPastel)
                ) {
                    IconButton(
                        onClick = {
                            val r = Random(System.currentTimeMillis())
                            val p = FurPreset.entries[r.nextInt(FurPreset.entries.size)]
                            onUpdateAppearance {
                                it.copy(
                                    furColorHex = p.colorHex,
                                    innerEarHex = p.innerEarHex,
                                    muzzleHex = p.muzzleHex,
                                    furTexture = FurTexture.entries[r.nextInt(FurTexture.entries.size)],
                                    eyeShape = EyeShape.entries[r.nextInt(EyeShape.entries.size)],
                                    eyeColorHex = EyeColor.entries[r.nextInt(EyeColor.entries.size)].hex,
                                    earStyle = EarStyle.entries[r.nextInt(EarStyle.entries.size)],
                                    bodySize = BodySize.entries[r.nextInt(BodySize.entries.size)],
                                    noseStyle = NoseStyle.entries[r.nextInt(NoseStyle.entries.size)],
                                    mouthStyle = MouthStyle.entries[r.nextInt(MouthStyle.entries.size)],
                                    expression = FacialExpression.entries[r.nextInt(FacialExpression.entries.size)]
                                )
                            }
                            controller.triggerPetBounce()
                        },
                        modifier = Modifier.testTag("randomize_teddy_button")
                    ) {
                        Icon(Icons.Rounded.AutoFixHigh, contentDescription = "Randomize teddy", tint = LavenderDeep)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Control Deck
        SoftControlDeck(modifier = Modifier.weight(0.48f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 12.dp, start = 14.dp, end = 14.dp)
                    .navigationBarsPadding()
            ) {
                // Tab bar
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(CreatorTab.entries) { tab ->
                        PastelChip(
                            label = tab.label,
                            selected = tab == activeTab,
                            onClick = { activeTab = tab },
                            testTag = "creator_tab_${tab.name.lowercase()}"
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (activeTab) {
                        CreatorTab.FUR -> {
                            Text("Bear Presets", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(FurPreset.entries) { preset ->
                                    val selected = state.appearance.furColorHex == preset.colorHex
                                    Surface(
                                        onClick = {
                                            onUpdateAppearance {
                                                it.copy(
                                                    furColorHex = preset.colorHex,
                                                    innerEarHex = preset.innerEarHex,
                                                    muzzleHex = preset.muzzleHex
                                                )
                                            }
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) LavenderSoft else PetalWhite,
                                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) RoseBerry else BorderPastel)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(preset.colorHex or (0xFFL shl 24)))
                                            )
                                            Text(preset.label, style = MaterialTheme.typography.labelLarge, color = CocoaText)
                                        }
                                    }
                                }
                            }
                            Text("Custom Fur Color", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            ColorSwatchRow(
                                colors = customFurPalette,
                                selectedHex = state.appearance.furColorHex,
                                onSelect = { hex -> onUpdateAppearance { it.copy(furColorHex = hex) } }
                            )
                            Text("Fur Texture", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(FurTexture.entries) { tex ->
                                    PastelChip(
                                        label = tex.label,
                                        selected = state.appearance.furTexture == tex,
                                        onClick = { onUpdateAppearance { it.copy(furTexture = tex) } }
                                    )
                                }
                            }
                        }

                        CreatorTab.EYES -> {
                            Text("Eye Shape", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(EyeShape.entries) { shape ->
                                    PastelChip(
                                        label = shape.label,
                                        selected = state.appearance.eyeShape == shape,
                                        onClick = { onUpdateAppearance { it.copy(eyeShape = shape) } }
                                    )
                                }
                            }
                            Text("Eye Color", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            ColorSwatchRow(
                                colors = EyeColor.entries.map { it.hex },
                                selectedHex = state.appearance.eyeColorHex,
                                onSelect = { hex -> onUpdateAppearance { it.copy(eyeColorHex = hex) } }
                            )
                            Text("Facial Expression", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(FacialExpression.entries) { expr ->
                                    PastelChip(
                                        label = expr.label,
                                        selected = state.appearance.expression == expr,
                                        onClick = { onUpdateAppearance { it.copy(expression = expr) } }
                                    )
                                }
                            }
                        }

                        CreatorTab.FACE -> {
                            Text("Nose Style", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(NoseStyle.entries) { nose ->
                                    PastelChip(
                                        label = nose.label,
                                        selected = state.appearance.noseStyle == nose,
                                        onClick = { onUpdateAppearance { it.copy(noseStyle = nose) } }
                                    )
                                }
                            }
                            Text("Nose Color", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            ColorSwatchRow(
                                colors = listOf(0xFF4A2E2BL, 0xFF1F1A22L, 0xFFE86A9CL, 0xFF9C6644L, 0xFF8C62C9L),
                                selectedHex = state.appearance.noseColorHex,
                                onSelect = { hex -> onUpdateAppearance { it.copy(noseColorHex = hex) } }
                            )
                            Text("Mouth Style", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(MouthStyle.entries) { m ->
                                    PastelChip(
                                        label = m.label,
                                        selected = state.appearance.mouthStyle == m,
                                        onClick = { onUpdateAppearance { it.copy(mouthStyle = m) } }
                                    )
                                }
                            }
                        }

                        CreatorTab.EARS -> {
                            Text("Ear Style", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(EarStyle.entries) { ear ->
                                    PastelChip(
                                        label = ear.label,
                                        selected = state.appearance.earStyle == ear,
                                        onClick = { onUpdateAppearance { it.copy(earStyle = ear) } }
                                    )
                                }
                            }
                            Text("Inner Ear Tint", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            ColorSwatchRow(
                                colors = listOf(0xFFF8D0DAL, 0xFFEBC3A7L, 0xFFF1D4EAL, 0xFFFFF8ECL, 0xFFD8F3E8L, 0xFF9C7B88L),
                                selectedHex = state.appearance.innerEarHex,
                                onSelect = { hex -> onUpdateAppearance { it.copy(innerEarHex = hex) } }
                            )
                        }

                        CreatorTab.BODY -> {
                            Text("Teddy Body Size", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            Text("All clothes automatically refit to every body size!", style = MaterialTheme.typography.bodyMedium, color = PlumMuted)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(BodySize.entries) { size ->
                                    PastelChip(
                                        label = size.label,
                                        selected = state.appearance.bodySize == size,
                                        onClick = { onUpdateAppearance { it.copy(bodySize = size) } }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            containerColor = PureWhite,
            title = { Text("Name Your Teddy", style = MaterialTheme.typography.headlineMedium, color = CocoaText) },
            text = {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { if (it.length <= 18) nameDraft = it },
                    singleLine = true,
                    label = { Text("Teddy name") },
                    modifier = Modifier.fillMaxWidth().testTag("teddy_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleaned = nameDraft.trim().ifBlank { "Mochi" }
                        onUpdateAppearance { it.copy(name = cleaned) }
                        showNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseBerry)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
            }
        )
    }
}
