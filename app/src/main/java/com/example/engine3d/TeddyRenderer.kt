package com.example.engine3d

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import android.opengl.Matrix
import com.example.R
import com.example.model.LightingPreset
import com.example.model.OutfitLoadout
import com.example.model.PhotoBackground
import com.example.model.TeddyAppearance
import com.example.model.TeddyFx
import com.example.model.TeddyPose
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

class TeddyRenderer(private val context: Context) : GLSurfaceView.Renderer {
    @Volatile var appearance: TeddyAppearance = TeddyAppearance()
    @Volatile var outfit: OutfitLoadout = OutfitLoadout()
    @Volatile var pose: TeddyPose = TeddyPose.IDLE
    @Volatile var lighting: LightingPreset = LightingPreset.SOFT_STUDIO
    @Volatile var background: PhotoBackground = PhotoBackground.DREAMLAND
    @Volatile var isSleeping: Boolean = false
    @Volatile var autoBlink: Boolean = true
    @Volatile var showShadow: Boolean = true

    @Volatile var yawDeg: Float = 0f
    @Volatile var pitchDeg: Float = 8f
    @Volatile var zoomDistance: Float = 4.5f
    @Volatile var focusY: Float = 1.02f
    @Volatile var headCloseup: Boolean = false
    @Volatile var cameraOffsetY: Float = 0f

    @Volatile private var fxType: TeddyFx = TeddyFx.NONE
    @Volatile private var fxStartMs: Long = 0L
    @Volatile private var petImpulseStartMs: Long = 0L
    @Volatile private var captureCallback: ((Bitmap?) -> Unit)? = null

    private lateinit var shader: TeddyShader
    private lateinit var teddyDrawer: TeddyCharacterDrawer

    // Fullscreen textured background quad shader (guaranteed correct Z-order with Compose overlays!)
    private var bgProgram: Int = 0
    private var bgPosLoc: Int = 0
    private var bgUvLoc: Int = 0
    private var bgTexLoc: Int = 0
    private lateinit var bgVertBuf: FloatBuffer
    private val bgTextureMap = mutableMapOf<PhotoBackground, Int>()

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private var startTimeMs = System.currentTimeMillis()
    private var viewWidth = 1
    private var viewHeight = 1

    fun triggerFx(fx: TeddyFx) {
        fxType = fx
        fxStartMs = System.currentTimeMillis()
    }

    fun triggerPetBounce() {
        petImpulseStartMs = System.currentTimeMillis()
        triggerFx(TeddyFx.HEARTS)
    }

    fun requestCapture(onCaptured: (Bitmap?) -> Unit) {
        captureCallback = onCaptured
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.99f, 0.94f, 0.96f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glDisable(GLES20.GL_CULL_FACE)

        shader = TeddyShader()
        teddyDrawer = TeddyCharacterDrawer(shader)
        initBgQuad()
        bgTextureMap.clear()
        startTimeMs = System.currentTimeMillis()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewWidth = width.coerceAtLeast(1)
        viewHeight = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, viewWidth, viewHeight)
        val aspect = viewWidth.toFloat() / viewHeight.toFloat()
        Matrix.perspectiveM(projMatrix, 0, 34f, aspect, 0.2f, 25f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // Draw studio backdrop first with depth write disabled
        drawBackground(background)

        val nowMs = System.currentTimeMillis()
        val timeSec = (nowMs - startTimeMs) / 1000f

        val targetDist = if (headCloseup) (zoomDistance * 0.54f).coerceIn(1.55f, 3.8f) else zoomDistance.coerceIn(2.4f, 7.2f)
        val targetFocusY = (if (headCloseup) 1.56f else focusY) + cameraOffsetY
        val pitchRad = Math.toRadians(pitchDeg.coerceIn(-18f, 38f).toDouble()).toFloat()
        val camY = targetFocusY + sin(pitchRad) * targetDist
        val camZ = cos(pitchRad) * targetDist
        val camX = 0f

        Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, 0f, targetFocusY, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        shader.use()
        val l = lighting
        GLES20.glUniform3f(shader.uLightDir, l.lightX, l.lightY, l.lightZ)
        GLES20.glUniform3f(shader.uKeyColor, l.keyR, l.keyG, l.keyB)
        GLES20.glUniform3f(shader.uAmbientColor, l.ambR, l.ambG, l.ambB)
        GLES20.glUniform3f(shader.uRimColor, l.rimR, l.rimG, l.rimB)
        GLES20.glUniform3f(shader.uCameraPos, camX, camY, camZ)

        val petElapsed = (nowMs - petImpulseStartMs) / 550f
        val petReaction = if (petElapsed in 0f..1f) 1f - petElapsed else 0f

        val fxElapsed = (nowMs - fxStartMs) / 1450f
        val activeFx = if (fxElapsed in 0f..1f) fxType else TeddyFx.NONE

        teddyDrawer.drawTeddy(
            vpMatrix = vpMatrix,
            rootX = 0f,
            rootY = 0f,
            rootZ = 0f,
            rootYawDeg = yawDeg,
            rootScale = 1f,
            appearance = appearance,
            outfit = outfit,
            pose = pose,
            timeSec = timeSec,
            isSleeping = isSleeping,
            autoBlink = autoBlink,
            petReaction = petReaction,
            activeFx = activeFx,
            fxProgress = fxElapsed.coerceIn(0f, 1f),
            drawShadow = showShadow
        )

        val cb = captureCallback
        if (cb != null) {
            captureCallback = null
            cb(readFrameBitmap())
        }
    }

    private fun initBgQuad() {
        val vsCode = """
            attribute vec2 aPos;
            attribute vec2 aUv;
            varying vec2 vUv;
            void main() {
                vUv = aUv;
                gl_Position = vec4(aPos, 0.999, 1.0);
            }
        """.trimIndent()
        val fsCode = """
            precision mediump float;
            uniform sampler2D uTex;
            varying vec2 vUv;
            void main() {
                gl_FragColor = texture2D(uTex, vUv);
            }
        """.trimIndent()
        val vs = GLES20.glCreateShader(GLES20.GL_VERTEX_SHADER).also {
            GLES20.glShaderSource(it, vsCode)
            GLES20.glCompileShader(it)
        }
        val fs = GLES20.glCreateShader(GLES20.GL_FRAGMENT_SHADER).also {
            GLES20.glShaderSource(it, fsCode)
            GLES20.glCompileShader(it)
        }
        bgProgram = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vs)
            GLES20.glAttachShader(it, fs)
            GLES20.glLinkProgram(it)
        }
        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)

        bgPosLoc = GLES20.glGetAttribLocation(bgProgram, "aPos")
        bgUvLoc = GLES20.glGetAttribLocation(bgProgram, "aUv")
        bgTexLoc = GLES20.glGetUniformLocation(bgProgram, "uTex")

        val verts = floatArrayOf(
            -1f, -1f, 0f, 1f,
             1f, -1f, 1f, 1f,
            -1f,  1f, 0f, 0f,
             1f,  1f, 1f, 0f
        )
        bgVertBuf = ByteBuffer.allocateDirect(verts.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply { put(verts); position(0) }
    }

    private fun drawBackground(bg: PhotoBackground) {
        if (bg == PhotoBackground.PASTEL_CREAM) {
            GLES20.glClearColor(0.99f, 0.94f, 0.96f, 1.0f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
            return
        }
        val texId = bgTextureMap.getOrPut(bg) { loadBackgroundTexture(bg) }
        if (texId == 0) return

        // Crop-fit UVs to prevent stretching across varying container aspect ratios
        val imgAspect = 9f / 16f
        val viewAspect = viewWidth.toFloat() / viewHeight.toFloat()
        var u0 = 0f; var u1 = 1f; var v0 = 0f; var v1 = 1f
        if (viewAspect > imgAspect) {
            val scale = imgAspect / viewAspect
            val margin = (1f - scale) * 0.5f
            v0 = margin; v1 = 1f - margin
        } else {
            val scale = viewAspect / imgAspect
            val margin = (1f - scale) * 0.5f
            u0 = margin; u1 = 1f - margin
        }
        bgVertBuf.put(2, u0); bgVertBuf.put(3, v1)
        bgVertBuf.put(6, u1); bgVertBuf.put(7, v1)
        bgVertBuf.put(10, u0); bgVertBuf.put(11, v0)
        bgVertBuf.put(14, u1); bgVertBuf.put(15, v0)

        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthMask(false)
        GLES20.glUseProgram(bgProgram)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId)
        GLES20.glUniform1i(bgTexLoc, 0)

        bgVertBuf.position(0)
        GLES20.glVertexAttribPointer(bgPosLoc, 2, GLES20.GL_FLOAT, false, 16, bgVertBuf)
        GLES20.glEnableVertexAttribArray(bgPosLoc)
        bgVertBuf.position(2)
        GLES20.glVertexAttribPointer(bgUvLoc, 2, GLES20.GL_FLOAT, false, 16, bgVertBuf)
        GLES20.glEnableVertexAttribArray(bgUvLoc)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)

        GLES20.glDepthMask(true)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    }

    private fun loadBackgroundTexture(bg: PhotoBackground): Int {
        val resId = when (bg) {
            PhotoBackground.DREAMLAND -> R.drawable.img_bg_dreamland
            PhotoBackground.GARDEN -> R.drawable.img_bg_garden
            PhotoBackground.STARRY -> R.drawable.img_bg_starry
            PhotoBackground.RUNWAY -> R.drawable.img_bg_runway
            PhotoBackground.PASTEL_CREAM -> return 0
        }
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val bmp = BitmapFactory.decodeResource(context.resources, resId, opts) ?: return 0
        val tex = IntArray(1)
        GLES20.glGenTextures(1, tex, 0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex[0])
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
        bmp.recycle()
        return tex[0]
    }

    private fun readFrameBitmap(): Bitmap? {
        return try {
            val buf = ByteBuffer.allocateDirect(viewWidth * viewHeight * 4)
            buf.order(ByteOrder.nativeOrder())
            GLES20.glReadPixels(0, 0, viewWidth, viewHeight, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, buf)
            val pixels = IntArray(viewWidth * viewHeight)
            val intBuf = buf.asIntBuffer()
            for (y in 0 until viewHeight) {
                val srcRow = (viewHeight - 1 - y) * viewWidth
                val dstRow = y * viewWidth
                for (x in 0 until viewWidth) {
                    val abgr = intBuf.get(srcRow + x)
                    val a = 0xFF
                    val b = (abgr ushr 16) and 0xFF
                    val g = (abgr ushr 8) and 0xFF
                    val r = abgr and 0xFF
                    pixels[dstRow + x] = (a shl 24) or (r shl 16) or (g shl 8) or b
                }
            }
            Bitmap.createBitmap(pixels, viewWidth, viewHeight, Bitmap.Config.ARGB_8888)
        } catch (t: Throwable) {
            null
        }
    }
}
