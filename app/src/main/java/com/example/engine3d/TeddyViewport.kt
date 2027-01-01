package com.example.engine3d

import android.graphics.Bitmap
import android.opengl.GLSurfaceView
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.LightingPreset
import com.example.model.OutfitLoadout
import com.example.model.PhotoBackground
import com.example.model.PlacedFurniture
import com.example.model.RoomType
import com.example.model.TeddyAppearance
import com.example.model.TeddyFx
import com.example.model.TeddyPose
import com.example.model.WallpaperStyle
import kotlin.math.cos
import kotlin.math.sin

class TeddyViewportController(val renderer: TeddyRenderer) {
    fun triggerFx(fx: TeddyFx) = renderer.triggerFx(fx)
    fun triggerPetBounce() = renderer.triggerPetBounce()
    fun resetCamera() {
        renderer.yawDeg = 0f
        renderer.pitchDeg = 8f
        renderer.zoomDistance = 4.5f
    }
    fun captureFrame(onResult: (Bitmap?) -> Unit) {
        renderer.requestCapture(onResult)
    }
}

@Composable
fun rememberTeddyViewportController(): TeddyViewportController {
    val ctx = LocalContext.current.applicationContext
    return remember(ctx) { TeddyViewportController(TeddyRenderer(ctx)) }
}

@Composable
fun Teddy3DView(
    appearance: TeddyAppearance,
    outfit: OutfitLoadout,
    modifier: Modifier = Modifier,
    controller: TeddyViewportController = rememberTeddyViewportController(),
    pose: TeddyPose = TeddyPose.IDLE,
    lighting: LightingPreset = LightingPreset.SOFT_STUDIO,
    background: PhotoBackground = PhotoBackground.DREAMLAND,
    isSleeping: Boolean = false,
    autoBlink: Boolean = true,
    headCloseup: Boolean = false,
    showShadow: Boolean = true,
    cameraZoomOverride: Float? = null,
    cameraOffsetY: Float = 0f,
    onTapTeddy: (() -> Unit)? = null
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val renderer = controller.renderer

    LaunchedEffect(
        appearance, outfit, pose, lighting, background,
        isSleeping, autoBlink, headCloseup, showShadow, cameraOffsetY
    ) {
        renderer.appearance = appearance
        renderer.outfit = outfit
        renderer.pose = pose
        renderer.lighting = lighting
        renderer.background = background
        renderer.isSleeping = isSleeping
        renderer.autoBlink = autoBlink
        renderer.headCloseup = headCloseup
        renderer.showShadow = showShadow
        renderer.cameraOffsetY = cameraOffsetY
    }
    LaunchedEffect(cameraZoomOverride) {
        if (cameraZoomOverride != null) {
            renderer.zoomDistance = cameraZoomOverride
        }
    }

    val glHolder = remember { arrayOfNulls<GLSurfaceView>(1) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glHolder[0]?.onResume()
                Lifecycle.Event.ON_PAUSE -> glHolder[0]?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glHolder[0]?.onPause()
        }
    }

    AndroidView(
        factory = { ctx ->
            GLSurfaceView(ctx).apply {
                setEGLContextClientVersion(2)
                setEGLConfigChooser(8, 8, 8, 8, 16, 0)
                setRenderer(renderer)
                renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                glHolder[0] = this
            }
        },
        modifier = modifier
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    renderer.yawDeg = (renderer.yawDeg + pan.x * 0.48f) % 360f
                    renderer.pitchDeg = (renderer.pitchDeg + pan.y * 0.16f).coerceIn(-16f, 36f)
                    if (zoom != 1f) {
                        renderer.zoomDistance = (renderer.zoomDistance / zoom).coerceIn(2.4f, 7.2f)
                    }
                }
            }
            .pointerInput(onTapTeddy) {
                if (onTapTeddy != null) {
                    detectTapGestures {
                        renderer.triggerPetBounce()
                        onTapTeddy()
                    }
                }
            }
    )
}

@Composable
fun DreamHouse3DView(
    room: RoomType,
    wallpaper: WallpaperStyle,
    furniture: List<PlacedFurniture>,
    selectedInstanceId: Long?,
    appearance: TeddyAppearance,
    outfit: OutfitLoadout,
    modifier: Modifier = Modifier,
    moveMode: Boolean = false,
    onDragSelectedFurniture: ((dx: Float, dz: Float) -> Unit)? = null
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val renderer = remember { DreamHouseRenderer() }
    val glHolder = remember { arrayOfNulls<GLSurfaceView>(1) }

    LaunchedEffect(room, wallpaper, furniture, selectedInstanceId, appearance, outfit) {
        renderer.room = room
        renderer.wallpaper = wallpaper
        renderer.furniture = furniture
        renderer.selectedInstanceId = selectedInstanceId
        renderer.appearance = appearance
        renderer.outfit = outfit
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glHolder[0]?.onResume()
                Lifecycle.Event.ON_PAUSE -> glHolder[0]?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glHolder[0]?.onPause()
        }
    }

    AndroidView(
        factory = { ctx ->
            GLSurfaceView(ctx).apply {
                setEGLContextClientVersion(2)
                setEGLConfigChooser(8, 8, 8, 8, 16, 0)
                setRenderer(renderer)
                renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                glHolder[0] = this
            }
        },
        modifier = modifier.pointerInput(moveMode, selectedInstanceId) {
            detectTransformGestures { _, pan, zoom, _ ->
                if (moveMode && selectedInstanceId != null && onDragSelectedFurniture != null) {
                    val scale = 0.0052f
                    val rad = Math.toRadians(renderer.orbitYawDeg.toDouble())
                    val cosY = cos(rad).toFloat()
                    val sinY = sin(rad).toFloat()
                    val dx = (pan.x * cosY - pan.y * sinY) * scale
                    val dz = (pan.x * sinY + pan.y * cosY) * scale
                    onDragSelectedFurniture(dx, dz)
                } else {
                    renderer.orbitYawDeg = (renderer.orbitYawDeg - pan.x * 0.35f) % 360f
                    renderer.orbitPitchDeg = (renderer.orbitPitchDeg + pan.y * 0.18f).coerceIn(14f, 58f)
                    if (zoom != 1f) {
                        renderer.zoomDist = (renderer.zoomDist / zoom).coerceIn(4.0f, 9.0f)
                    }
                }
            }
        }
    )
}
