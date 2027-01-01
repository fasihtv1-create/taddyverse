package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.model.LightingPreset
import com.example.model.PhotoBackground
import com.example.model.PhotoFrame
import com.example.model.TeddyPose
import com.example.ui.components.PastelChip
import com.example.ui.components.SoftControlDeck
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.BorderPastel
import com.example.ui.theme.CocoaText
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.PetalWhite
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseBerry
import com.example.ui.theme.SoftPink
import com.example.viewmodel.TeddyUiState
import kotlinx.coroutines.delay

private enum class PhotoTab(val label: String) {
    SCENE("Scene"),
    POSE("Pose"),
    LIGHT("Light & Cam"),
    FRAME("Frame")
}

@Composable
fun PhotoStudioScreen(
    state: TeddyUiState,
    onBack: () -> Unit,
    onOpenAlbum: () -> Unit,
    onPhotoCaptured: (Bitmap, PhotoBackground, PhotoFrame, TeddyPose, String) -> Unit
) {
    val controller = rememberTeddyViewportController()
    var activeTab by remember { mutableStateOf(PhotoTab.SCENE) }
    var background by remember { mutableStateOf(PhotoBackground.DREAMLAND) }
    var pose by remember { mutableStateOf(TeddyPose.WAVE) }
    var lighting by remember { mutableStateOf(LightingPreset.SOFT_STUDIO) }
    var frame by remember { mutableStateOf(PhotoFrame.POLAROID) }
    var zoom by remember { mutableFloatStateOf(4.4f) }
    var camHeight by remember { mutableFloatStateOf(0f) }
    var caption by remember { mutableStateOf("${state.appearance.name} ✨") }
    var flashVisible by remember { mutableStateOf(false) }

    LaunchedEffect(flashVisible) {
        if (flashVisible) {
            delay(180L)
            flashVisible = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PetalWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        StudioTopBar(
            title = "Photo Studio",
            coins = state.coins,
            onBack = onBack,
            trailing = {
                Surface(shape = CircleShape, color = PureWhite, border = BorderStroke(1.dp, BorderPastel)) {
                    IconButton(onClick = onOpenAlbum, modifier = Modifier.testTag("open_album_button")) {
                        Icon(Icons.Rounded.Collections, contentDescription = "Open photo album", tint = LavenderDeep)
                    }
                }
            }
        )

        // Framed Live 3D Camera Preview
        Box(
            modifier = Modifier
                .weight(0.54f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .clip(RoundedCornerShape(26.dp))
                .then(
                    if (frame != PhotoFrame.NONE) {
                        Modifier
                            .background(Color(frame.borderHex or (0xFFL shl 24)))
                            .border(3.dp, Color(frame.accentHex or (0xFFL shl 24)), RoundedCornerShape(26.dp))
                            .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 34.dp)
                    } else Modifier
                )
        ) {
            Teddy3DView(
                appearance = state.appearance,
                outfit = state.outfit,
                controller = controller,
                pose = pose,
                lighting = lighting,
                background = background,
                autoBlink = state.settings.autoBlink,
                showShadow = state.settings.highQualityShadows,
                cameraZoomOverride = zoom,
                cameraOffsetY = camHeight,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp))
            )

            androidx.compose.animation.AnimatedVisibility(
                visible = flashVisible,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(modifier = Modifier.fillMaxSize().background(PureWhite.copy(alpha = 0.85f)))
            }
        }

        // Polaroid caption preview when framed
        if (frame != PhotoFrame.NONE) {
            Text(
                text = caption.ifBlank { state.appearance.name },
                style = MaterialTheme.typography.titleMedium,
                color = CocoaText,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Shutter button bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = {
                    flashVisible = true
                    controller.captureFrame { bmp ->
                        if (bmp != null) {
                            onPhotoCaptured(bmp, background, frame, pose, caption)
                        }
                    }
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = RoseBerry, contentColor = PureWhite),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp),
                modifier = Modifier.height(50.dp).fillMaxWidth(0.75f).testTag("capture_photo_button")
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = "Take Photo", modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Snap & Save to Gallery", style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        SoftControlDeck(modifier = Modifier.weight(0.42f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 10.dp, start = 14.dp, end = 14.dp)
                    .navigationBarsPadding()
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PhotoTab.entries) { tab ->
                        PastelChip(label = tab.label, selected = tab == activeTab, onClick = { activeTab = tab })
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (activeTab) {
                        PhotoTab.SCENE -> {
                            Text("Studio Background", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PhotoBackground.entries) { bg ->
                                    PastelChip(label = bg.label, selected = bg == background, onClick = { background = bg })
                                }
                            }
                            OutlinedTextField(
                                value = caption,
                                onValueChange = { if (it.length <= 28) caption = it },
                                singleLine = true,
                                label = { Text("Photo caption") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        PhotoTab.POSE -> {
                            Text("Character Pose", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(TeddyPose.entries) { p ->
                                    PastelChip(label = p.label, selected = p == pose, onClick = { pose = p })
                                }
                            }
                        }
                        PhotoTab.LIGHT -> {
                            Text("Lighting Mood", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(LightingPreset.entries) { l ->
                                    PastelChip(label = l.label, selected = l == lighting, onClick = { lighting = l })
                                }
                            }
                            Text("Zoom", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            Slider(
                                value = zoom,
                                onValueChange = { zoom = it },
                                valueRange = 2.6f..6.4f,
                                colors = SliderDefaults.colors(thumbColor = RoseBerry, activeTrackColor = RoseBerry, inactiveTrackColor = SoftPink)
                            )
                            Text("Camera Height", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            Slider(
                                value = camHeight,
                                onValueChange = { camHeight = it },
                                valueRange = -0.35f..0.65f,
                                colors = SliderDefaults.colors(thumbColor = RoseBerry, activeTrackColor = RoseBerry, inactiveTrackColor = SoftPink)
                            )
                        }
                        PhotoTab.FRAME -> {
                            Text("Photo Frame", style = MaterialTheme.typography.titleMedium, color = CocoaText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PhotoFrame.entries) { f ->
                                    PastelChip(label = f.label, selected = f == frame, onClick = { frame = f })
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}
