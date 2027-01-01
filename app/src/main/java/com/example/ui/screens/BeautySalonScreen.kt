package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.engine3d.Teddy3DView
import com.example.model.EyeColor
import com.example.model.EyeShape
import com.example.model.EyelashStyle
import com.example.model.FaceAccessory
import com.example.model.FacialExpression
import com.example.model.FurPreset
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
import com.example.ui.theme.CocoaText
import com.example.ui.theme.LavenderPrimary
import com.example.ui.theme.PetalWhite
import com.example.ui.theme.RoseBerry
import com.example.ui.theme.SoftPink
import com.example.viewmodel.TeddyUiState

private enum class SalonTab(val label: String) {
    EYES("Eyes & Lashes"),
    BLUSH("Blush & Fur"),
    LIPS("Nose & Mouth"),
    GLAM("Face Glam")
}

@Composable
fun BeautySalonScreen(
    state: TeddyUiState,
    onBack: () -> Unit,
    onUpdateAppearance: ((TeddyAppearance) -> TeddyAppearance) -> Unit
) {
    var activeTab by remember { mutableStateOf(SalonTab.EYES) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PetalWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        StudioTopBar(title = "Beauty Salon", coins = state.coins, onBack = onBack)

        // Close-up 3D Beauty Mirror View
        Box(
            modifier = Modifier
                .weight(0.50f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .clip(RoundedCornerShape(26.dp))
        ) {
            Teddy3DView(
                appearance = state.appearance,
                outfit = state.outfit,
                pose = TeddyPose.SHY_TILT,
                background = PhotoBackground.GARDEN,
                headCloseup = true,
                autoBlink = state.settings.autoBlink,
                showShadow = false,
                modifier = Modifier.fillMaxSize()
            )
            ViewportHintPill(
                text = "Live 3D Mirror • Drag to tilt",
                modifier = Modifier.align(Alignment.BottomCenter).padding(10.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        SoftControlDeck(modifier = Modifier.weight(0.50f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 12.dp, start = 14.dp, end = 14.dp)
                    .navigationBarsPadding()
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SalonTab.entries) { tab ->
                        PastelChip(
                            label = tab.label,
                            selected = tab == activeTab,
                            onClick = { activeTab = tab },
                            testTag = "salon_tab_${tab.name.lowercase()}"
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (activeTab) {
                        SalonTab.EYES -> {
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
                            Text("Eyelashes", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(EyelashStyle.entries) { lash ->
                                    PastelChip(
                                        label = lash.label,
                                        selected = state.appearance.eyelashStyle == lash,
                                        onClick = { onUpdateAppearance { it.copy(eyelashStyle = lash) } }
                                    )
                                }
                            }
                        }

                        SalonTab.BLUSH -> {
                            Text("Blush Glow (${(state.appearance.blushIntensity * 100).toInt()}%)", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            Slider(
                                value = state.appearance.blushIntensity,
                                onValueChange = { v -> onUpdateAppearance { it.copy(blushIntensity = v) } },
                                colors = SliderDefaults.colors(
                                    thumbColor = RoseBerry,
                                    activeTrackColor = RoseBerry,
                                    inactiveTrackColor = SoftPink
                                )
                            )
                            Text("Blush Tint", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            ColorSwatchRow(
                                colors = listOf(0xFFF28DB2L, 0xFFFF9EA6L, 0xFFFFB08AL, 0xFFD99BF2L, 0xFFE86A9CL),
                                selectedHex = state.appearance.blushColorHex,
                                onSelect = { hex -> onUpdateAppearance { it.copy(blushColorHex = hex) } }
                            )
                            Text("Quick Fur Tint", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            ColorSwatchRow(
                                colors = FurPreset.entries.map { it.colorHex },
                                selectedHex = state.appearance.furColorHex,
                                onSelect = { hex -> onUpdateAppearance { it.copy(furColorHex = hex) } }
                            )
                        }

                        SalonTab.LIPS -> {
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
                            Text("Nose Color", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            ColorSwatchRow(
                                colors = listOf(0xFF4A2E2BL, 0xFFE86A9CL, 0xFF9C6644L, 0xFF8C62C9L, 0xFF1F1A22L),
                                selectedHex = state.appearance.noseColorHex,
                                onSelect = { hex -> onUpdateAppearance { it.copy(noseColorHex = hex) } }
                            )
                        }

                        SalonTab.GLAM -> {
                            Text("Cute Expression", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(FacialExpression.entries) { expr ->
                                    PastelChip(
                                        label = expr.label,
                                        selected = state.appearance.expression == expr,
                                        onClick = { onUpdateAppearance { it.copy(expression = expr) } }
                                    )
                                }
                            }
                            Text("Face Accessories", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(FaceAccessory.entries) { acc ->
                                    PastelChip(
                                        label = acc.label,
                                        selected = state.appearance.faceAccessory == acc,
                                        onClick = { onUpdateAppearance { it.copy(faceAccessory = acc) } }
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
}
