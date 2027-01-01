package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bathtub
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Toys
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.engine3d.Teddy3DView
import com.example.engine3d.rememberTeddyViewportController
import com.example.model.PhotoBackground
import com.example.model.TeddyFx
import com.example.model.TeddyPose
import com.example.ui.components.NeedMeterBar
import com.example.ui.components.SoftControlDeck
import com.example.ui.components.StudioTopBar
import com.example.ui.components.ViewportHintPill
import com.example.ui.theme.BorderPastel
import com.example.ui.theme.CocoaText
import com.example.ui.theme.MintNeed
import com.example.ui.theme.PeachNeed
import com.example.ui.theme.PetalWhite
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseBerry
import com.example.ui.theme.RoseNeed
import com.example.ui.theme.SkyNeed
import com.example.ui.theme.SoftPurpleNeed
import com.example.viewmodel.TeddyUiState
import com.example.viewmodel.TeddyViewModel.CareAction

@Composable
fun TeddyLifeScreen(
    state: TeddyUiState,
    onBack: () -> Unit,
    onCareAction: (CareAction) -> Unit
) {
    val controller = rememberTeddyViewportController()
    var activePose by remember { mutableStateOf(TeddyPose.IDLE) }

    val trigger = { action: CareAction, fx: TeddyFx, pose: TeddyPose ->
        onCareAction(action)
        controller.triggerFx(fx)
        activePose = pose
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PetalWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        StudioTopBar(title = "${state.appearance.name}'s Life", coins = state.coins, onBack = onBack)

        // Live Interactive 3D Care Room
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
                controller = controller,
                pose = if (state.needs.isSleeping) TeddyPose.SLEEP else activePose,
                background = if (state.needs.isSleeping) PhotoBackground.STARRY else PhotoBackground.GARDEN,
                isSleeping = state.needs.isSleeping,
                autoBlink = state.settings.autoBlink,
                showShadow = state.settings.highQualityShadows,
                modifier = Modifier.fillMaxSize(),
                onTapTeddy = { trigger(CareAction.PET, TeddyFx.HEARTS, TeddyPose.HEART_HUG) }
            )
            ViewportHintPill(
                text = if (state.needs.isSleeping) "Sleeping peacefully… Tap Wake Up!" else "Tap teddy to pet & cuddle!",
                modifier = Modifier.align(Alignment.BottomCenter).padding(10.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        SoftControlDeck(modifier = Modifier.weight(0.50f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 5 Need Meters in crisp compact grid
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        NeedMeterBar("Hunger", state.needs.hunger, PeachNeed, Icons.Rounded.Restaurant, Modifier.weight(1f))
                        NeedMeterBar("Happiness", state.needs.happiness, RoseNeed, Icons.Rounded.SentimentVerySatisfied, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        NeedMeterBar("Energy", state.needs.energy, SoftPurpleNeed, Icons.Rounded.FlashOn, Modifier.weight(1f))
                        NeedMeterBar("Clean", state.needs.cleanliness, SkyNeed, Icons.Rounded.CleaningServices, Modifier.weight(1f))
                    }
                    NeedMeterBar("Friendship", state.needs.friendship, MintNeed, Icons.Rounded.Favorite, Modifier.fillMaxWidth())
                }

                // 7 Interactive Care Action Tiles
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        CareTile("Feed", Icons.Rounded.Cake, Color(0xFFFFE6DC), Color(0xFFC25C36), "care_feed", Modifier.weight(1f)) {
                            trigger(CareAction.FEED, TeddyFx.FOOD, TeddyPose.JUMP)
                        }
                        CareTile("Water", Icons.Rounded.WaterDrop, Color(0xFFE0F2FE), Color(0xFF287AB8), "care_water", Modifier.weight(1f)) {
                            trigger(CareAction.WATER, TeddyFx.WATER, TeddyPose.WAVE)
                        }
                        CareTile("Bathe", Icons.Rounded.Bathtub, Color(0xFFE2F5F8), Color(0xFF217A8C), "care_bathe", Modifier.weight(1f)) {
                            trigger(CareAction.BATHE, TeddyFx.BUBBLES, TeddyPose.JUMP)
                        }
                        CareTile("Brush", Icons.Rounded.Brush, Color(0xFFFDE4EF), RoseBerry, "care_brush", Modifier.weight(1f)) {
                            trigger(CareAction.BRUSH, TeddyFx.SPARKLES, TeddyPose.SHY_TILT)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        CareTile(
                            if (state.needs.isSleeping) "Wake Up" else "Sleep",
                            if (state.needs.isSleeping) Icons.Rounded.WbSunny else Icons.Rounded.Bedtime,
                            Color(0xFFECE4FA), Color(0xFF5D3EA3), "care_sleep", Modifier.weight(1f)
                        ) {
                            trigger(CareAction.SLEEP_TOGGLE, TeddyFx.ZZZ, if (state.needs.isSleeping) TeddyPose.WAVE else TeddyPose.SLEEP)
                        }
                        CareTile("Play Toy", Icons.Rounded.Toys, Color(0xFFFFF1D4), Color(0xFFB57214), "care_play", Modifier.weight(1f)) {
                            trigger(CareAction.PLAY_TOY, TeddyFx.SPARKLES, TeddyPose.JUMP)
                        }
                        CareTile("Pet", Icons.Rounded.Pets, Color(0xFFE2F6EE), Color(0xFF258062), "care_pet", Modifier.weight(1f)) {
                            trigger(CareAction.PET, TeddyFx.HEARTS, TeddyPose.HEART_HUG)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CareTile(
    label: String,
    icon: ImageVector,
    bg: Color,
    tint: Color,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(1.dp, BorderPastel.copy(alpha = 0.8f)),
        shadowElevation = 2.dp,
        modifier = modifier.height(66.dp).testTag(tag)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(3.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = CocoaText, maxLines = 1)
        }
    }
}
