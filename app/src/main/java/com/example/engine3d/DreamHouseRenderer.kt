package com.example.engine3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.model.FurnitureMeshType
import com.example.model.HouseCatalog
import com.example.model.OutfitLoadout
import com.example.model.PlacedFurniture
import com.example.model.RoomType
import com.example.model.TeddyAppearance
import com.example.model.TeddyPose
import com.example.model.WallpaperStyle
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

class DreamHouseRenderer : GLSurfaceView.Renderer {
    @Volatile var room: RoomType = RoomType.BEDROOM
    @Volatile var wallpaper: WallpaperStyle = WallpaperStyle.BLUSH_STRIPE
    @Volatile var furniture: List<PlacedFurniture> = emptyList()
    @Volatile var selectedInstanceId: Long? = null
    @Volatile var appearance: TeddyAppearance = TeddyAppearance()
    @Volatile var outfit: OutfitLoadout = OutfitLoadout()

    @Volatile var orbitYawDeg: Float = 38f
    @Volatile var orbitPitchDeg: Float = 28f
    @Volatile var zoomDist: Float = 6.2f

    private lateinit var shader: TeddyShader
    private lateinit var teddyDrawer: TeddyCharacterDrawer

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMat = FloatArray(16)
    private val mvpMat = FloatArray(16)
    private val stack = Array(16) { FloatArray(16) }
    private var stackTop = 0

    private var startTimeMs = System.currentTimeMillis()

    private fun push() {
        System.arraycopy(modelMat, 0, stack[stackTop], 0, 16)
        stackTop++
    }

    private fun pop() {
        stackTop--
        System.arraycopy(stack[stackTop], 0, modelMat, 0, 16)
    }

    private fun t(x: Float, y: Float, z: Float) = Matrix.translateM(modelMat, 0, x, y, z)
    private fun s(x: Float, y: Float, z: Float) = Matrix.scaleM(modelMat, 0, x, y, z)
    private fun r(deg: Float, x: Float, y: Float, z: Float) = Matrix.rotateM(modelMat, 0, deg, x, y, z)

    private fun drawMesh(
        mesh: Mesh,
        colorHex: Long,
        alpha: Float = 1f,
        gloss: Float = 0.08f,
        fuzz: Float = 0.32f,
        patternId: Int = -1,
        accentHex: Long = 0xFFFFFFFF,
        unlit: Boolean = false
    ) {
        Matrix.multiplyMM(mvpMat, 0, vpMatrix, 0, modelMat, 0)
        GLES20.glUniformMatrix4fv(shader.uMvp, 1, false, mvpMat, 0)
        GLES20.glUniformMatrix4fv(shader.uModel, 1, false, modelMat, 0)
        shader.setColorHex(colorHex, alpha)
        shader.setAccentHex(accentHex)
        GLES20.glUniform1f(shader.uGloss, gloss)
        GLES20.glUniform1f(shader.uFuzz, fuzz)
        GLES20.glUniform1i(shader.uPatternId, patternId)
        GLES20.glUniform1i(shader.uUnlit, if (unlit) 1 else 0)
        mesh.draw(shader.aPos, shader.aNormal, shader.aUv)
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.98f, 0.92f, 0.95f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glDisable(GLES20.GL_CULL_FACE)
        shader = TeddyShader()
        teddyDrawer = TeddyCharacterDrawer(shader)
        startTimeMs = System.currentTimeMillis()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, w, h)
        Matrix.perspectiveM(projMatrix, 0, 38f, w.toFloat() / h.toFloat(), 0.2f, 35f)
    }

    override fun onDrawFrame(gl: GL10?) {
        // Soft pastel sky clear matching room mood
        when (room) {
            RoomType.BEDROOM -> GLES20.glClearColor(0.98f, 0.91f, 0.95f, 1f)
            RoomType.LIVING -> GLES20.glClearColor(0.94f, 0.91f, 0.98f, 1f)
            RoomType.KITCHEN -> GLES20.glClearColor(0.92f, 0.97f, 0.94f, 1f)
            RoomType.BATHROOM -> GLES20.glClearColor(0.90f, 0.95f, 0.99f, 1f)
            RoomType.PLAYROOM -> GLES20.glClearColor(0.99f, 0.95f, 0.89f, 1f)
            RoomType.STUDIO -> GLES20.glClearColor(0.98f, 0.89f, 0.94f, 1f)
        }
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        val timeSec = (System.currentTimeMillis() - startTimeMs) / 1000f
        val yawRad = Math.toRadians(orbitYawDeg.toDouble()).toFloat()
        val pitchRad = Math.toRadians(orbitPitchDeg.coerceIn(14f, 58f).toDouble()).toFloat()
        val dist = zoomDist.coerceIn(4.0f, 9.0f)
        val camX = sin(yawRad) * cos(pitchRad) * dist
        val camY = sin(pitchRad) * dist + 0.65f
        val camZ = cos(yawRad) * cos(pitchRad) * dist

        Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, 0f, 0.55f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        shader.use()
        GLES20.glUniform3f(shader.uLightDir, 1.8f, 3.6f, 2.5f)
        GLES20.glUniform3f(shader.uKeyColor, 1.0f, 0.97f, 0.94f)
        GLES20.glUniform3f(shader.uAmbientColor, 0.60f, 0.56f, 0.62f)
        GLES20.glUniform3f(shader.uRimColor, 1.0f, 0.90f, 0.96f)
        GLES20.glUniform3f(shader.uCameraPos, camX, camY, camZ)

        drawRoomShell()

        // Placed furniture items
        val selectedId = selectedInstanceId
        val itemsSnapshot = furniture
        for (placed in itemsSnapshot) {
            val catalog = HouseCatalog.byId(placed.itemId) ?: continue
            val primary = if (placed.colorHex != 0L) placed.colorHex else catalog.primaryHex
            drawFurniturePiece(placed, catalog.meshType, primary, catalog.accentHex, placed.instanceId == selectedId, timeSec)
        }

        // Cute miniature live teddy standing near center-front of the room!
        teddyDrawer.drawTeddy(
            vpMatrix = vpMatrix,
            rootX = 0.0f,
            rootY = 0.02f,
            rootZ = 0.55f,
            rootYawDeg = 18f + sin(timeSec * 0.5f) * 10f,
            rootScale = 0.48f,
            appearance = appearance,
            outfit = outfit,
            pose = TeddyPose.WAVE,
            timeSec = timeSec,
            isSleeping = false,
            autoBlink = true,
            petReaction = 0f,
            drawShadow = true
        )
    }

    private fun drawRoomShell() {
        val roomHalf = 1.75f
        val wallH = 2.0f
        val wallPat = 9 + wallpaper.patternId // 10..15

        // Floor slab with wood plank procedural shading
        Matrix.setIdentityM(modelMat, 0)
        t(0f, -0.10f, 0f)
        s(roomHalf * 1.06f, 0.10f, roomHalf * 1.06f)
        drawMesh(teddyDrawer.roundedBox, 0xFFE6D2C0, fuzz = 0.15f)

        Matrix.setIdentityM(modelMat, 0)
        t(0f, 0.0f, 0f)
        r(-90f, 1f, 0f, 0f)
        s(roomHalf * 2f, roomHalf * 2f, 1f)
        drawMesh(teddyDrawer.quad, room.floorHex, patternId = 16, gloss = 0.18f, fuzz = 0.12f)

        // Back wall (-Z)
        Matrix.setIdentityM(modelMat, 0)
        t(0f, wallH * 0.5f, -roomHalf)
        s(roomHalf * 2f, wallH, 1f)
        drawMesh(teddyDrawer.quad, wallpaper.wallHex, accentHex = wallpaper.trimHex, patternId = wallPat, fuzz = 0.12f)

        // Back wall thickness
        Matrix.setIdentityM(modelMat, 0)
        t(0f, wallH * 0.5f, -roomHalf - 0.08f)
        s(roomHalf * 1.03f, wallH * 0.52f, 0.08f)
        drawMesh(teddyDrawer.roundedBox, 0xFFFFFFFF, fuzz = 0.1f)

        // Baseboard back
        Matrix.setIdentityM(modelMat, 0)
        t(0f, 0.09f, -roomHalf + 0.02f)
        s(roomHalf * 1.01f, 0.09f, 0.03f)
        drawMesh(teddyDrawer.roundedBox, 0xFFFFFFFF, gloss = 0.2f, fuzz = 0.1f)

        // Left wall (-X)
        Matrix.setIdentityM(modelMat, 0)
        t(-roomHalf, wallH * 0.5f, 0f)
        r(90f, 0f, 1f, 0f)
        s(roomHalf * 2f, wallH, 1f)
        drawMesh(teddyDrawer.quad, wallpaper.wallHex, accentHex = wallpaper.trimHex, patternId = wallPat, fuzz = 0.12f)

        // Left wall thickness
        Matrix.setIdentityM(modelMat, 0)
        t(-roomHalf - 0.08f, wallH * 0.5f, 0f)
        s(0.08f, wallH * 0.52f, roomHalf * 1.03f)
        drawMesh(teddyDrawer.roundedBox, 0xFFFFFFFF, fuzz = 0.1f)

        // Baseboard left
        Matrix.setIdentityM(modelMat, 0)
        t(-roomHalf + 0.02f, 0.09f, 0f)
        s(0.03f, 0.09f, roomHalf * 1.01f)
        drawMesh(teddyDrawer.roundedBox, 0xFFFFFFFF, gloss = 0.2f, fuzz = 0.1f)

        // Sunlit pastel window on back wall
        Matrix.setIdentityM(modelMat, 0)
        t(0.1f, 1.15f, -roomHalf + 0.03f)
        s(0.55f, 0.48f, 0.04f)
        drawMesh(teddyDrawer.roundedBox, 0xFFFFFFFF, gloss = 0.3f)
        Matrix.setIdentityM(modelMat, 0)
        t(0.1f, 1.15f, -roomHalf + 0.055f)
        s(0.46f, 0.40f, 0.02f)
        drawMesh(teddyDrawer.roundedBox, 0xFFD9F0FF, gloss = 0.8f, unlit = true)
    }

    private fun drawFurniturePiece(
        placed: PlacedFurniture,
        type: FurnitureMeshType,
        primaryHex: Long,
        accentHex: Long,
        isSelected: Boolean,
        timeSec: Float
    ) {
        Matrix.setIdentityM(modelMat, 0)
        t(placed.posX, 0f, placed.posZ)
        r(placed.rotationDeg, 0f, 1f, 0f)

        // Glowing selection halo when selected!
        if (isSelected) {
            push()
            val pulse = 1f + sin(timeSec * 5f) * 0.06f
            t(0f, 0.025f, 0f)
            s(0.62f * pulse, 0.08f, 0.62f * pulse)
            drawMesh(teddyDrawer.thinTorus, 0xFFE86A9C, alpha = 0.85f, unlit = true)
            pop()
        }

        when (type) {
            FurnitureMeshType.BED_COZY, FurnitureMeshType.BED_CANOPY -> {
                // Bed frame
                push(); t(0f, 0.18f, 0f); s(0.56f, 0.16f, 0.72f); drawMesh(teddyDrawer.roundedBox, 0xFFFFFFFF, gloss = 0.2f); pop()
                // Headboard
                push(); t(0f, 0.46f, -0.66f); s(0.58f, 0.34f, 0.08f); drawMesh(teddyDrawer.roundedBox, primaryHex, fuzz = 0.45f); pop()
                // Mattress & fluffy blanket
                push(); t(0f, 0.30f, 0.04f); s(0.52f, 0.12f, 0.64f); drawMesh(teddyDrawer.roundedBox, accentHex, fuzz = 0.4f); pop()
                push(); t(0f, 0.34f, 0.18f); s(0.53f, 0.11f, 0.44f); drawMesh(teddyDrawer.roundedBox, primaryHex, fuzz = 0.55f); pop()
                // Pillows
                for (side in listOf(-0.24f, 0.24f)) {
                    push(); t(side, 0.42f, -0.44f); s(0.20f, 0.09f, 0.16f); drawMesh(teddyDrawer.sphere, 0xFFFFFFFF, fuzz = 0.5f); pop()
                }
                if (type == FurnitureMeshType.BED_CANOPY) {
                    for (px in listOf(-0.52f, 0.52f)) {
                        for (pz in listOf(-0.64f, 0.64f)) {
                            push(); t(px, 0.72f, pz); s(0.04f, 1.44f, 0.04f); drawMesh(teddyDrawer.cylinder, 0xFFFFE5B5, gloss = 0.6f); pop()
                        }
                    }
                    push(); t(0f, 1.46f, 0f); s(0.58f, 0.08f, 0.72f); drawMesh(teddyDrawer.roundedBox, accentHex, fuzz = 0.5f); pop()
                }
            }
            FurnitureMeshType.SOFA_PASTEL, FurnitureMeshType.SOFA_LOVESEAT -> {
                val w = if (type == FurnitureMeshType.SOFA_LOVESEAT) 0.52f else 0.70f
                // Seat base
                push(); t(0f, 0.18f, 0f); s(w, 0.18f, 0.36f); drawMesh(teddyDrawer.roundedBox, primaryHex, fuzz = 0.55f); pop()
                // Backrest
                push(); t(0f, 0.44f, -0.26f); s(w, 0.26f, 0.12f); drawMesh(teddyDrawer.roundedBox, primaryHex, fuzz = 0.55f); pop()
                // Armrests
                for (side in listOf(-1f, 1f)) {
                    push(); t(side * (w - 0.08f), 0.32f, 0.02f); s(0.11f, 0.16f, 0.34f); drawMesh(teddyDrawer.roundedBox, primaryHex, fuzz = 0.55f); pop()
                }
                // Throw cushion
                push(); t(-w * 0.45f, 0.38f, -0.06f); r(18f, 0f, 0f, 1f); s(0.16f, 0.16f, 0.08f); drawMesh(teddyDrawer.roundedBox, accentHex, fuzz = 0.5f); pop()
            }
            FurnitureMeshType.TABLE_TEA, FurnitureMeshType.TABLE_DRESSER -> {
                val h = if (type == FurnitureMeshType.TABLE_DRESSER) 0.44f else 0.28f
                push(); t(0f, h, 0f); s(0.42f, 0.05f, 0.32f); drawMesh(teddyDrawer.roundedBox, primaryHex, gloss = 0.35f); pop()
                for (lx in listOf(-0.30f, 0.30f)) {
                    for (lz in listOf(-0.22f, 0.22f)) {
                        push(); t(lx, h * 0.5f, lz); s(0.035f, h, 0.035f); drawMesh(teddyDrawer.cylinder, accentHex, gloss = 0.3f); pop()
                    }
                }
            }
            FurnitureMeshType.CHAIR_CUSHION -> {
                push(); t(0f, 0.24f, 0f); s(0.22f, 0.06f, 0.22f); drawMesh(teddyDrawer.roundedBox, primaryHex, fuzz = 0.45f); pop()
                push(); t(0f, 0.48f, -0.18f); s(0.22f, 0.24f, 0.05f); drawMesh(teddyDrawer.roundedBox, primaryHex, fuzz = 0.45f); pop()
                for (lx in listOf(-0.15f, 0.15f)) {
                    for (lz in listOf(-0.15f, 0.15f)) {
                        push(); t(lx, 0.12f, lz); s(0.03f, 0.24f, 0.03f); drawMesh(teddyDrawer.cylinder, accentHex); pop()
                    }
                }
            }
            FurnitureMeshType.WARDROBE_RIBBON -> {
                push(); t(0f, 0.68f, 0f); s(0.46f, 0.68f, 0.28f); drawMesh(teddyDrawer.roundedBox, primaryHex, gloss = 0.25f); pop()
                for (side in listOf(-0.08f, 0.08f)) {
                    push(); t(side, 0.66f, 0.28f); s(0.045f, 0.045f, 0.04f); drawMesh(teddyDrawer.lowSphere, accentHex, gloss = 0.9f); pop()
                }
            }
            FurnitureMeshType.MIRROR_VANITY -> {
                push(); t(0f, 0.10f, 0f); s(0.24f, 0.08f, 0.18f); drawMesh(teddyDrawer.roundedBox, primaryHex); pop()
                push(); t(0f, 0.62f, 0f); s(0.28f, 0.48f, 0.05f); drawMesh(teddyDrawer.sphere, primaryHex, gloss = 0.4f); pop()
                push(); t(0f, 0.62f, 0.045f); s(0.22f, 0.40f, 0.02f); drawMesh(teddyDrawer.sphere, accentHex, gloss = 0.95f, unlit = true); pop()
            }
            FurnitureMeshType.LAMP_FLOOR -> {
                push(); t(0f, 0.04f, 0f); s(0.18f, 0.06f, 0.18f); drawMesh(teddyDrawer.cylinder, accentHex, gloss = 0.7f); pop()
                push(); t(0f, 0.56f, 0f); s(0.025f, 1.05f, 0.025f); drawMesh(teddyDrawer.cylinder, accentHex, gloss = 0.7f); pop()
                push(); t(0f, 1.12f, 0f); s(0.22f, 0.26f, 0.22f); drawMesh(teddyDrawer.skirtFlared, primaryHex, unlit = true); pop()
            }
            FurnitureMeshType.LAMP_CLOUD -> {
                push(); t(0f, 0.26f, 0f); s(0.24f, 0.16f, 0.18f); drawMesh(teddyDrawer.sphere, primaryHex, unlit = true); pop()
                push(); t(0.14f, 0.22f, 0.04f); s(0.16f, 0.13f, 0.14f); drawMesh(teddyDrawer.sphere, primaryHex, unlit = true); pop()
                push(); t(-0.14f, 0.22f, 0.04f); s(0.16f, 0.13f, 0.14f); drawMesh(teddyDrawer.sphere, primaryHex, unlit = true); pop()
            }
            FurnitureMeshType.RUG_HEART -> {
                push(); t(0f, 0.015f, 0f); r(-90f, 1f, 0f, 0f); s(0.75f, 0.75f, 0.06f); drawMesh(teddyDrawer.heart, primaryHex, fuzz = 0.7f); pop()
            }
            FurnitureMeshType.RUG_ROUND -> {
                push(); t(0f, 0.015f, 0f); s(0.85f, 1f, 0.85f); drawMesh(teddyDrawer.disc, primaryHex, fuzz = 0.75f); pop()
                push(); t(0f, 0.018f, 0f); s(0.62f, 1f, 0.62f); drawMesh(teddyDrawer.disc, accentHex, fuzz = 0.75f); pop()
            }
            FurnitureMeshType.TOY_BLOCKS -> {
                push(); t(-0.12f, 0.10f, 0f); s(0.10f, 0.10f, 0.10f); drawMesh(teddyDrawer.roundedBox, primaryHex); pop()
                push(); t(0.12f, 0.10f, 0.04f); s(0.10f, 0.10f, 0.10f); drawMesh(teddyDrawer.roundedBox, accentHex); pop()
                push(); t(0f, 0.28f, 0.02f); r(25f, 0f, 1f, 0f); s(0.09f, 0.09f, 0.09f); drawMesh(teddyDrawer.roundedBox, 0xFFFFB2CC); pop()
            }
            FurnitureMeshType.TOY_HORSE -> {
                push(); t(0f, 0.26f, 0f); s(0.28f, 0.14f, 0.14f); drawMesh(teddyDrawer.sphere, primaryHex); pop()
                push(); t(0.22f, 0.42f, 0f); s(0.12f, 0.16f, 0.10f); drawMesh(teddyDrawer.sphere, primaryHex); pop()
                push(); t(0f, 0.06f, 0f); s(0.42f, 0.04f, 0.08f); drawMesh(teddyDrawer.roundedBox, accentHex); pop()
            }
            FurnitureMeshType.CURTAIN_DRAPE -> {
                for (side in listOf(-0.34f, 0.34f)) {
                    push(); t(side, 0.85f, 0f); s(0.14f, 0.62f, 0.06f); drawMesh(teddyDrawer.roundedBox, primaryHex, fuzz = 0.55f); pop()
                }
            }
            FurnitureMeshType.DECOR_PLANT -> {
                push(); t(0f, 0.16f, 0f); s(0.16f, 0.28f, 0.16f); drawMesh(teddyDrawer.cylinder, accentHex); pop()
                for (i in 0..4) {
                    val a = i * 72f
                    push(); t(0f, 0.34f, 0f); r(a, 0f, 1f, 0f); r(28f, 0f, 0f, 1f); t(0.14f, 0.12f, 0f); s(0.14f, 0.18f, 0.05f); drawMesh(teddyDrawer.sphere, primaryHex, fuzz = 0.35f); pop()
                }
            }
            FurnitureMeshType.DECOR_BALLOONS -> {
                val colors = listOf(primaryHex, accentHex, 0xFFFFE599L)
                for (i in 0..2) {
                    val bx = (i - 1) * 0.16f
                    val by = 0.92f + (i % 2) * 0.14f + sin(timeSec * 2f + i) * 0.03f
                    push(); t(bx, by, 0f); s(0.13f, 0.16f, 0.13f); drawMesh(teddyDrawer.sphere, colors[i], gloss = 0.78f); pop()
                    push(); t(bx, by * 0.5f, 0f); s(0.008f, by, 0.008f); drawMesh(teddyDrawer.cylinder, 0xFFFFFFFF); pop()
                }
            }
            FurnitureMeshType.DECOR_BOOKSHELF -> {
                push(); t(0f, 0.52f, 0f); s(0.40f, 0.52f, 0.18f); drawMesh(teddyDrawer.roundedBox, primaryHex); pop()
                for (row in 0..1) {
                    for (b in -2..2) {
                        push(); t(b * 0.12f, 0.36f + row * 0.34f, 0.12f); s(0.045f, 0.11f, 0.08f)
                        drawMesh(teddyDrawer.roundedBox, if ((b + row) % 2 == 0) accentHex else 0xFFA5CBF5); pop()
                    }
                }
            }
        }
    }
}
