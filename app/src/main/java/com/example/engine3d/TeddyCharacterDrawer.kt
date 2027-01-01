package com.example.engine3d

import android.opengl.GLES20
import android.opengl.Matrix
import com.example.model.BodySize
import com.example.model.ClothingItem
import com.example.model.ClothingSlot
import com.example.model.EarStyle
import com.example.model.EyeShape
import com.example.model.EyelashStyle
import com.example.model.FaceAccessory
import com.example.model.FacialExpression
import com.example.model.FashionCatalog
import com.example.model.GarmentMeshType
import com.example.model.MouthStyle
import com.example.model.NoseStyle
import com.example.model.OutfitLoadout
import com.example.model.TeddyAppearance
import com.example.model.TeddyFx
import com.example.model.TeddyPose
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * Shared procedural 3D teddy bear renderer with hierarchical animation and
 * parametrically fitted clothing/accessories across all 19 fashion categories.
 * Every garment is sized relative to the teddy's body proportions so zero floating/clipping occurs!
 */
class TeddyCharacterDrawer(private val shader: TeddyShader) {
    val sphere = MeshLibrary.createSphere(20, 28)
    val lowSphere = MeshLibrary.createSphere(12, 16)
    val roundedBox = MeshLibrary.createRoundedBox(0.45f, 12, 20)
    val skirtFlared = MeshLibrary.createSkirt(topRadius = 0.60f, bottomRadius = 1.05f, pleatAmp = 0.05f, pleatCount = 10)
    val skirtPleated = MeshLibrary.createSkirt(topRadius = 0.66f, bottomRadius = 1.02f, pleatAmp = 0.08f, pleatCount = 14)
    val skirtTutu = MeshLibrary.createSkirt(topRadius = 0.56f, bottomRadius = 1.18f, pleatAmp = 0.10f, pleatCount = 18)
    val cylinder = MeshLibrary.createCylinder(1f, 1f, 22, true)
    val cone = MeshLibrary.createCylinder(0.08f, 1f, 22, true)
    val torus = MeshLibrary.createTorus(0.82f, 0.14f, 28, 12)
    val thinTorus = MeshLibrary.createTorus(0.86f, 0.08f, 28, 10)
    val heart = MeshLibrary.createHeart(28, 0.34f)
    val star = MeshLibrary.createStar(5, 0.46f, 0.22f)
    val disc = MeshLibrary.createDisc(32)
    val quad = MeshLibrary.createQuad()
    val smileArc = MeshLibrary.createArc(1f, 0.18f, PI.toFloat() * 0.78f, 16, 8)
    val lashArc = MeshLibrary.createArc(1f, 0.13f, PI.toFloat() * 0.62f, 14, 8)

    private val modelMat = FloatArray(16)
    private val mvpMat = FloatArray(16)
    private val stack = Array(24) { FloatArray(16) }
    private var stackTop = 0

    private var activeVp: FloatArray = FloatArray(16)

    private fun push() {
        System.arraycopy(modelMat, 0, stack[stackTop], 0, 16)
        stackTop++
    }

    private fun pop() {
        stackTop--
        System.arraycopy(stack[stackTop], 0, modelMat, 0, 16)
    }

    private fun drawMesh(
        mesh: Mesh,
        colorHex: Long,
        alpha: Float = 1f,
        gloss: Float = 0.06f,
        fuzz: Float = 0.55f,
        patternId: Int = -1,
        accentHex: Long = 0xFFFFFFFF,
        unlit: Boolean = false
    ) {
        Matrix.multiplyMM(mvpMat, 0, activeVp, 0, modelMat, 0)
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

    private fun t(x: Float, y: Float, z: Float) = Matrix.translateM(modelMat, 0, x, y, z)
    private fun s(x: Float, y: Float, z: Float) = Matrix.scaleM(modelMat, 0, x, y, z)
    private fun r(deg: Float, x: Float, y: Float, z: Float) = Matrix.rotateM(modelMat, 0, deg, x, y, z)

    fun drawTeddy(
        vpMatrix: FloatArray,
        rootX: Float,
        rootY: Float,
        rootZ: Float,
        rootYawDeg: Float,
        rootScale: Float,
        appearance: TeddyAppearance,
        outfit: OutfitLoadout,
        pose: TeddyPose,
        timeSec: Float,
        isSleeping: Boolean,
        autoBlink: Boolean,
        petReaction: Float, // 0..1 bounce impulse when petted
        activeFx: TeddyFx = TeddyFx.NONE,
        fxProgress: Float = 0f,
        drawShadow: Boolean = true
    ) {
        activeVp = vpMatrix
        Matrix.setIdentityM(modelMat, 0)
        t(rootX, rootY, rootZ)
        r(rootYawDeg, 0f, 1f, 0f)
        s(rootScale, rootScale, rootScale)

        val bs: BodySize = appearance.bodySize
        val furHex = appearance.furColorHex
        val innerEar = appearance.innerEarHex
        val muzzleHex = appearance.muzzleHex
        val furPat = appearance.furTexture.shaderPatternId

        // Contact shadow on floor (y = 0)
        if (drawShadow) {
            push()
            t(0f, 0.008f, 0f)
            s(0.68f * bs.torsoScaleX, 1f, 0.58f * bs.torsoScaleZ)
            GLES20.glDepthMask(false)
            drawMesh(disc, 0xFF7B4E6E, alpha = 0.24f, patternId = 20, unlit = true)
            GLES20.glDepthMask(true)
            pop()
        }

        // Animation parameters
        val breathe = sin(timeSec * 2.2f) * 0.018f
        val sway = sin(timeSec * 1.15f) * 2.2f
        val petBounce = sin(petReaction * PI.toFloat()) * 0.14f
        val effectivePose = if (isSleeping) TeddyPose.SLEEP else pose

        var bodyBounceY = breathe + petBounce
        var bodyTiltZ = sway
        var bodyPitchX = 0f
        var headTiltZ = sin(timeSec * 0.9f + 0.5f) * 2.5f + petReaction * 10f
        var headPitchX = 0f
        var leftArmZ = 22f + sin(timeSec * 1.6f) * 3f
        var rightArmZ = -22f - sin(timeSec * 1.6f) * 3f
        var leftArmX = 0f
        var rightArmX = 0f
        var leftLegX = 0f
        var rightLegX = 0f
        var sitDrop = 0f

        when (effectivePose) {
            TeddyPose.WAVE -> {
                rightArmZ = -132f + sin(timeSec * 7.5f) * 18f
                rightArmX = -15f
                headTiltZ = -8f
            }
            TeddyPose.JUMP -> {
                bodyBounceY += abs(sin(timeSec * 5.2f)) * 0.20f
                leftArmZ = 140f + sin(timeSec * 5.2f) * 12f
                rightArmZ = -140f - sin(timeSec * 5.2f) * 12f
                leftLegX = sin(timeSec * 5.2f) * 16f
                rightLegX = -sin(timeSec * 5.2f) * 16f
            }
            TeddyPose.HEART_HUG -> {
                leftArmX = -58f
                rightArmX = -58f
                leftArmZ = -18f
                rightArmZ = 18f
                headPitchX = 8f
            }
            TeddyPose.SIT -> {
                sitDrop = -0.18f
                leftLegX = -82f
                rightLegX = -82f
                leftArmZ = 28f
                rightArmZ = -28f
            }
            TeddyPose.SLEEP -> {
                sitDrop = -0.16f
                leftLegX = -75f
                rightLegX = -75f
                headPitchX = 20f
                headTiltZ = 14f
                bodyPitchX = 6f
                leftArmX = -25f
                rightArmX = -25f
            }
            TeddyPose.RUNWAY -> {
                bodyTiltZ = sin(timeSec * 2.6f) * 6f
                headTiltZ = -sin(timeSec * 2.6f) * 8f
                leftArmZ = 34f
                rightArmZ = -12f
                rightArmX = -22f
                leftLegX = sin(timeSec * 2.6f) * 10f
                rightLegX = -sin(timeSec * 2.6f) * 10f
            }
            TeddyPose.SHY_TILT -> {
                headTiltZ = 15f
                headPitchX = 8f
                leftArmX = -78f
                rightArmX = -78f
                leftArmZ = -24f
                rightArmZ = 24f
            }
            TeddyPose.IDLE -> Unit
        }

        // Smooth automatic blink cycle
        val blinkPhase = (timeSec % 4.0f)
        val isBlinking = autoBlink && (blinkPhase in 3.78f..3.94f)

        // Core parametric dimensions
        val torsoRx = 0.44f * bs.torsoScaleX
        val torsoRy = 0.49f * bs.torsoScaleY * bs.heightScale
        val torsoRz = 0.38f * bs.torsoScaleZ
        val torsoCenterY = (0.82f * bs.heightScale) + bodyBounceY + sitDrop
        val headR = 0.46f * bs.headScale
        val headCenterY = torsoCenterY + torsoRy * 0.90f + headR * 0.72f
        val legLen = 0.38f * bs.heightScale
        val legR = 0.165f * bs.limbScale
        val armLen = 0.40f * bs.heightScale
        val armR = 0.135f * bs.limbScale

        // Resolve equipped clothing items
        val fullItem = outfit.itemsBySlot[ClothingSlot.FULL_BODY]?.let { FashionCatalog.byId(it) }
        val topItem = outfit.itemsBySlot[ClothingSlot.TOP]?.let { FashionCatalog.byId(it) }
        val outerItem = outfit.itemsBySlot[ClothingSlot.OUTER]?.let { FashionCatalog.byId(it) }
        val bottomItem = outfit.itemsBySlot[ClothingSlot.BOTTOM]?.let { FashionCatalog.byId(it) }
        val socksItem = outfit.itemsBySlot[ClothingSlot.SOCKS]?.let { FashionCatalog.byId(it) }
        val feetItem = outfit.itemsBySlot[ClothingSlot.FEET]?.let { FashionCatalog.byId(it) }
        val headItem = outfit.itemsBySlot[ClothingSlot.HEAD]?.let { FashionCatalog.byId(it) }
        val hairItem = outfit.itemsBySlot[ClothingSlot.HAIR]?.let { FashionCatalog.byId(it) }
        val faceItem = outfit.itemsBySlot[ClothingSlot.FACE]?.let { FashionCatalog.byId(it) }
        val neckItem = outfit.itemsBySlot[ClothingSlot.NECK]?.let { FashionCatalog.byId(it) }
        val bagItem = outfit.itemsBySlot[ClothingSlot.BAG]?.let { FashionCatalog.byId(it) }

        fun colorOf(slot: ClothingSlot, item: ClothingItem): Long =
            outfit.colorsBySlot[slot] ?: item.defaultColorHex

        // ---------- ROOT BODY ----------
        push()
        t(0f, torsoCenterY, 0f)
        r(bodyTiltZ, 0f, 0f, 1f)
        r(bodyPitchX, 1f, 0f, 0f)

        // Torso
        push()
        s(torsoRx, torsoRy + breathe * 0.4f, torsoRz)
        drawMesh(sphere, furHex, patternId = furPat, fuzz = 0.7f)
        pop()

        // Cute plush tummy patch (visible when no full/top garment covers it)
        if (fullItem == null && topItem == null && outerItem == null) {
            push()
            t(0f, -torsoRy * 0.08f, torsoRz * 0.72f)
            s(torsoRx * 0.60f, torsoRy * 0.60f, torsoRz * 0.34f)
            drawMesh(sphere, muzzleHex, patternId = 1, fuzz = 0.35f)
            pop()
        }

        // Cute fluffy round tail at back
        push()
        t(0f, -torsoRy * 0.50f, -torsoRz * 0.90f)
        s(0.14f * bs.limbScale, 0.14f * bs.limbScale, 0.14f * bs.limbScale)
        drawMesh(sphere, furHex, patternId = furPat, fuzz = 0.85f)
        pop()

        // ---------- TORSO GARMENTS ----------
        val torsoCoverItem = outerItem ?: topItem ?: fullItem
        val torsoCoverSlot = when {
            outerItem != null -> ClothingSlot.OUTER
            topItem != null -> ClothingSlot.TOP
            fullItem != null -> ClothingSlot.FULL_BODY
            else -> ClothingSlot.TOP
        }

        if (fullItem != null) {
            val c = colorOf(ClothingSlot.FULL_BODY, fullItem)
            drawTorsoShell(torsoRx, torsoRy, torsoRz, c, fullItem.accentColorHex, fullItem.meshType)
        }
        if (topItem != null) {
            val c = colorOf(ClothingSlot.TOP, topItem)
            drawTorsoShell(torsoRx, torsoRy, torsoRz, c, topItem.accentColorHex, topItem.meshType)
        }
        if (outerItem != null) {
            val c = colorOf(ClothingSlot.OUTER, outerItem)
            drawOuterShell(torsoRx, torsoRy, torsoRz, c, outerItem.accentColorHex, outerItem.meshType)
        }

        // Bottom garments (Skirt/Shorts/Trousers waist band & skirt flare)
        if (bottomItem != null) {
            val c = colorOf(ClothingSlot.BOTTOM, bottomItem)
            when (bottomItem.meshType) {
                GarmentMeshType.SKIRT_PLEATED -> drawSkirt(torsoRx, torsoRy, torsoRz, c, bottomItem.accentColorHex, pleated = true, tutu = false)
                GarmentMeshType.SKIRT_RUFFLE -> drawSkirt(torsoRx, torsoRy, torsoRz, c, bottomItem.accentColorHex, pleated = false, tutu = true)
                GarmentMeshType.TROUSERS, GarmentMeshType.SHORTS -> {
                    push()
                    t(0f, -torsoRy * 0.56f, 0f)
                    s(torsoRx * 1.07f, torsoRy * 0.52f, torsoRz * 1.07f)
                    drawMesh(sphere, c, patternId = 1, fuzz = 0.25f)
                    pop()
                }
                else -> Unit
            }
        }

        // Bags (backpack on back, crossbody heart purse, tote on side)
        if (bagItem != null) {
            val c = colorOf(ClothingSlot.BAG, bagItem)
            drawBag(bagItem.meshType, torsoRx, torsoRy, torsoRz, c, bagItem.accentColorHex)
        }

        // Necklaces / bowties / scarves
        if (neckItem != null) {
            val c = colorOf(ClothingSlot.NECK, neckItem)
            drawNecklace(neckItem.meshType, torsoRx, torsoRy, torsoRz, c, neckItem.accentColorHex)
        }

        // ---------- LEGS ----------
        for (side in listOf(-1f, 1f)) {
            push()
            t(side * torsoRx * 0.50f, -torsoRy * 0.72f, 0f)
            r(if (side < 0) leftLegX else rightLegX, 1f, 0f, 0f)

            // Upper leg / thigh
            push()
            t(0f, -legLen * 0.45f, 0f)
            s(legR, legLen * 0.72f, legR * 1.05f)
            drawMesh(sphere, furHex, patternId = furPat, fuzz = 0.65f)
            pop()

            // Trousers / Shorts / Pajama onesie leg sleeves
            val legGarment = when {
                bottomItem != null && (bottomItem.meshType == GarmentMeshType.TROUSERS || bottomItem.meshType == GarmentMeshType.SHORTS) -> bottomItem
                fullItem != null && fullItem.meshType == GarmentMeshType.PAJAMA_ONESIE -> fullItem
                else -> null
            }
            if (legGarment != null) {
                val slot = if (legGarment == bottomItem) ClothingSlot.BOTTOM else ClothingSlot.FULL_BODY
                val c = colorOf(slot, legGarment)
                val isShort = legGarment.meshType == GarmentMeshType.SHORTS
                push()
                t(0f, -legLen * (if (isShort) 0.25f else 0.46f), 0f)
                s(legR * 1.14f, legLen * (if (isShort) 0.42f else 0.70f), legR * 1.18f)
                drawMesh(sphere, c, patternId = 1, fuzz = 0.25f)
                pop()
            }

            // Socks
            if (socksItem != null) {
                val c = colorOf(ClothingSlot.SOCKS, socksItem)
                push()
                t(0f, -legLen * 0.70f, 0f)
                s(legR * 1.09f, legLen * 0.34f, legR * 1.12f)
                drawMesh(cylinder, c, patternId = 17, accentHex = socksItem.accentColorHex, fuzz = 0.22f)
                pop()
            }

            // Foot / Paw
            push()
            t(0f, -legLen * 0.88f, 0.09f * bs.limbScale)
            s(legR * 1.04f, legR * 0.80f, legR * 1.38f)
            drawMesh(sphere, furHex, patternId = furPat, fuzz = 0.55f)
            pop()

            // Cute paw pad underneath
            if (feetItem == null) {
                push()
                t(0f, -legLen * 0.88f, 0.22f * bs.limbScale)
                s(legR * 0.62f, legR * 0.50f, legR * 0.20f)
                drawMesh(sphere, innerEar, patternId = 1, fuzz = 0.2f)
                pop()
            } else {
                // Shoes / Slippers / Boots snugly fitted over paws!
                val c = colorOf(ClothingSlot.FEET, feetItem)
                drawShoe(feetItem.meshType, legLen, legR, bs.limbScale, c, feetItem.accentColorHex)
            }
            pop()
        }

        // ---------- ARMS ----------
        for (side in listOf(-1f, 1f)) {
            push()
            t(side * torsoRx * 0.84f, torsoRy * 0.42f, 0f)
            r(if (side < 0) leftArmX else rightArmX, 1f, 0f, 0f)
            r(if (side < 0) leftArmZ else rightArmZ, 0f, 0f, 1f)

            // Main arm plush capsule
            push()
            t(side * armR * 0.30f, -armLen * 0.42f, 0f)
            s(armR, armLen * 0.72f, armR * 1.02f)
            drawMesh(sphere, furHex, patternId = furPat, fuzz = 0.65f)
            pop()

            // Sleeve snugly matching torso top / jacket / onesie
            if (torsoCoverItem != null && torsoCoverItem.meshType != GarmentMeshType.WINTER_SCARF_SET) {
                val c = colorOf(torsoCoverSlot, torsoCoverItem)
                val shortSleeve = torsoCoverItem.meshType == GarmentMeshType.SHIRT_TEE ||
                    torsoCoverItem.meshType == GarmentMeshType.DRESS_FLARED ||
                    torsoCoverItem.meshType == GarmentMeshType.DRESS_TUTU
                push()
                t(side * armR * 0.30f, -armLen * (if (shortSleeve) 0.22f else 0.36f), 0f)
                s(armR * 1.18f, armLen * (if (shortSleeve) 0.36f else 0.56f), armR * 1.18f)
                drawMesh(sphere, c, patternId = 1, fuzz = 0.3f)
                pop()
                if (torsoCoverItem.meshType == GarmentMeshType.DRESS_TUTU || torsoCoverItem.meshType == GarmentMeshType.DRESS_FLARED) {
                    // Cute puff sleeve ruffle ring
                    push()
                    t(side * armR * 0.30f, -armLen * 0.08f, 0f)
                    s(armR * 1.24f, armR * 0.85f, armR * 1.24f)
                    drawMesh(sphere, torsoCoverItem.accentColorHex, patternId = 1, fuzz = 0.35f)
                    pop()
                }
            }

            // Little round paw tip
            push()
            t(side * armR * 0.32f, -armLen * 0.80f, 0.02f)
            s(armR * 0.96f, armR * 0.92f, armR * 0.96f)
            drawMesh(sphere, furHex, patternId = furPat, fuzz = 0.55f)
            pop()
            pop()
        }

        // ---------- HEAD ----------
        push()
        t(0f, headCenterY - torsoCenterY, 0.02f)
        r(headPitchX, 1f, 0f, 0f)
        r(headTiltZ, 0f, 0f, 1f)

        // Head plush sphere (slightly wider chubby cheeks!)
        push()
        s(headR * 1.10f, headR * 0.97f, headR * 0.98f)
        drawMesh(sphere, furHex, patternId = furPat, fuzz = 0.72f)
        pop()

        // Ears (6 distinct ear styles!)
        drawEars(appearance.earStyle, headR, furHex, innerEar, furPat)

        // Snout / Muzzle
        push()
        t(0f, -headR * 0.19f, headR * 0.80f)
        s(headR * 0.44f, headR * 0.32f, headR * 0.30f)
        drawMesh(sphere, muzzleHex, patternId = 1, fuzz = 0.4f)
        pop()

        // Rosy blush cheeks (adjustable intensity & color from Beauty Salon!)
        if (appearance.blushIntensity > 0.02f) {
            for (side in listOf(-1f, 1f)) {
                push()
                t(side * headR * 0.58f, -headR * 0.16f, headR * 0.80f)
                r(side * 28f, 0f, 1f, 0f)
                s(headR * 0.34f, headR * 0.24f, 1f)
                GLES20.glDepthMask(false)
                drawMesh(quad, appearance.blushColorHex, alpha = appearance.blushIntensity * 0.72f, patternId = 21, unlit = true)
                GLES20.glDepthMask(true)
                pop()
            }
        }

        // Eyes (shape, color, eyelashes, expression & blinking!)
        drawEyes(appearance, headR, isBlinking || effectivePose == TeddyPose.SLEEP)

        // Nose (5 shapes!)
        drawNose(appearance.noseStyle, appearance.noseColorHex, headR)

        // Mouth (6 styles!)
        drawMouth(appearance.mouthStyle, appearance.expression, headR)

        // Beauty Salon decorative face accessories
        drawFaceAccessory(appearance.faceAccessory, headR)

        // Glasses (Round, Heart, Sunnies)
        if (faceItem != null) {
            drawGlasses(faceItem.meshType, headR, colorOf(ClothingSlot.FACE, faceItem), faceItem.accentColorHex)
        }

        // Hair accessories (Ear bow, Flower, Tiara, Clips, Bunny headband)
        if (hairItem != null) {
            drawHairAccessory(hairItem.meshType, headR, colorOf(ClothingSlot.HAIR, hairItem), hairItem.accentColorHex)
        }

        // Hats (Beret, Beanie, Sun Hat, Crown, Top Hat)
        if (headItem != null) {
            drawHat(headItem.meshType, headR, colorOf(ClothingSlot.HEAD, headItem), headItem.accentColorHex)
        }

        pop() // head
        pop() // body

        // ---------- INTERACTIVE FX PARTICLES (Life Simulator & Petting!) ----------
        if (activeFx != TeddyFx.NONE && fxProgress > 0f && fxProgress < 1f) {
            drawFxParticles(activeFx, fxProgress, torsoCenterY + headR * 1.4f, timeSec)
        } else if (isSleeping) {
            drawFxParticles(TeddyFx.ZZZ, (timeSec * 0.45f) % 1f, headCenterY + headR * 0.75f, timeSec)
        }
    }

    private fun drawEars(style: EarStyle, headR: Float, furHex: Long, innerHex: Long, furPat: Int) {
        for (side in listOf(-1f, 1f)) {
            push()
            when (style) {
                EarStyle.CLASSIC -> {
                    t(side * headR * 0.78f, headR * 0.74f, -0.02f)
                    push()
                    s(headR * 0.36f, headR * 0.36f, headR * 0.22f)
                    drawMesh(sphere, furHex, patternId = furPat, fuzz = 0.72f)
                    pop()
                    push()
                    t(0f, -headR * 0.02f, headR * 0.14f)
                    s(headR * 0.22f, headR * 0.22f, headR * 0.10f)
                    drawMesh(sphere, innerHex, patternId = 1, fuzz = 0.35f)
                    pop()
                }
                EarStyle.BIG_ROUND -> {
                    t(side * headR * 0.84f, headR * 0.78f, -0.02f)
                    push()
                    s(headR * 0.48f, headR * 0.48f, headR * 0.24f)
                    drawMesh(sphere, furHex, patternId = furPat, fuzz = 0.72f)
                    pop()
                    push()
                    t(0f, -headR * 0.02f, headR * 0.15f)
                    s(headR * 0.30f, headR * 0.30f, headR * 0.11f)
                    drawMesh(sphere, innerHex, patternId = 1, fuzz = 0.35f)
                    pop()
                }
                EarStyle.LOP -> {
                    t(side * headR * 0.92f, headR * 0.42f, 0.02f)
                    r(side * 126f, 0f, 0f, 1f)
                    push()
                    s(headR * 0.30f, headR * 0.62f, headR * 0.18f)
                    drawMesh(sphere, furHex, patternId = furPat, fuzz = 0.72f)
                    pop()
                    push()
                    t(0f, -headR * 0.05f, headR * 0.11f)
                    s(headR * 0.18f, headR * 0.42f, headR * 0.08f)
                    drawMesh(sphere, innerHex, patternId = 1, fuzz = 0.35f)
                    pop()
                }
                EarStyle.BUNNY -> {
                    t(side * headR * 0.46f, headR * 1.18f, -0.04f)
                    r(side * -12f, 0f, 0f, 1f)
                    push()
                    s(headR * 0.25f, headR * 0.72f, headR * 0.18f)
                    drawMesh(sphere, furHex, patternId = furPat, fuzz = 0.72f)
                    pop()
                    push()
                    t(0f, 0f, headR * 0.11f)
                    s(headR * 0.13f, headR * 0.50f, headR * 0.08f)
                    drawMesh(sphere, innerHex, patternId = 1, fuzz = 0.35f)
                    pop()
                }
                EarStyle.CAT -> {
                    t(side * headR * 0.72f, headR * 0.88f, 0.0f)
                    r(side * -22f, 0f, 0f, 1f)
                    push()
                    s(headR * 0.30f, headR * 0.46f, headR * 0.22f)
                    drawMesh(cone, furHex, patternId = furPat, fuzz = 0.72f)
                    pop()
                    push()
                    t(0f, -headR * 0.05f, headR * 0.11f)
                    s(headR * 0.18f, headR * 0.30f, headR * 0.10f)
                    drawMesh(cone, innerHex, patternId = 1, fuzz = 0.35f)
                    pop()
                }
                EarStyle.STAR_TIP -> {
                    t(side * headR * 0.76f, headR * 0.76f, -0.02f)
                    push()
                    s(headR * 0.36f, headR * 0.36f, headR * 0.22f)
                    drawMesh(sphere, furHex, patternId = furPat, fuzz = 0.72f)
                    pop()
                    push()
                    t(side * headR * 0.16f, headR * 0.26f, headR * 0.08f)
                    s(headR * 0.20f, headR * 0.20f, headR * 0.12f)
                    drawMesh(star, 0xFFFFD86B, gloss = 0.75f, fuzz = 0.2f)
                    pop()
                }
            }
            pop()
        }
    }

    private fun drawEyes(app: TeddyAppearance, headR: Float, forceClosed: Boolean) {
        for (side in listOf(-1f, 1f)) {
            val isWinkClosed = app.expression == FacialExpression.WINK && side > 0
            val closed = forceClosed || app.eyeShape == EyeShape.SLEEPY || isWinkClosed
            push()
            t(side * headR * 0.39f, headR * 0.12f, headR * 0.87f)
            r(side * 12f, 0f, 1f, 0f)

            if (closed) {
                push()
                t(0f, 0.01f, 0f)
                s(headR * 0.15f, headR * 0.12f, headR * 0.08f)
                drawMesh(smileArc, 0xFF3A2528, gloss = 0.15f, fuzz = 0.1f)
                pop()
            } else if (app.eyeShape == EyeShape.HAPPY_ARC) {
                push()
                r(180f, 0f, 0f, 1f)
                t(0f, 0.02f, 0f)
                s(headR * 0.15f, headR * 0.13f, headR * 0.08f)
                drawMesh(smileArc, 0xFF3A2528, gloss = 0.2f, fuzz = 0.1f)
                pop()
            } else if (app.expression == FacialExpression.LOVE) {
                push()
                s(headR * 0.16f, headR * 0.16f, headR * 0.10f)
                drawMesh(heart, 0xFFE85A94, gloss = 0.75f, fuzz = 0.15f)
                pop()
            } else {
                // Glossy eye sphere
                val eyeScale = if (app.eyeShape == EyeShape.SPARKLE || app.eyeShape == EyeShape.STARRY) 0.145f else 0.125f
                push()
                s(headR * eyeScale, headR * eyeScale * 1.08f, headR * 0.09f)
                drawMesh(sphere, app.eyeColorHex, gloss = 0.92f, fuzz = 0.08f)
                pop()

                // Bright kawaii sparkle highlight dot
                push()
                t(headR * 0.042f, headR * 0.048f, headR * 0.082f)
                s(headR * 0.046f, headR * 0.046f, headR * 0.025f)
                drawMesh(lowSphere, 0xFFFFFFFF, unlit = true)
                pop()

                if (app.eyeShape == EyeShape.SPARKLE || app.eyeShape == EyeShape.STARRY) {
                    push()
                    t(-headR * 0.036f, -headR * 0.040f, headR * 0.082f)
                    s(headR * 0.028f, headR * 0.028f, headR * 0.02f)
                    drawMesh(if (app.eyeShape == EyeShape.STARRY) star else lowSphere, 0xFFFFF4D6, unlit = true)
                    pop()
                }

                // Button stitching cross for BUTTON eye style
                if (app.eyeShape == EyeShape.BUTTON) {
                    push()
                    t(0f, 0f, headR * 0.088f)
                    s(headR * 0.055f, headR * 0.055f, headR * 0.02f)
                    drawMesh(lowSphere, 0xFFEDE2D6, unlit = true)
                    pop()
                }

                // Eyelashes
                if (app.eyelashStyle != EyelashStyle.NONE) {
                    val lashLen = when (app.eyelashStyle) {
                        EyelashStyle.SOFT -> 0.12f
                        EyelashStyle.DOLL -> 0.16f
                        EyelashStyle.GLAM -> 0.20f
                        else -> 0f
                    }
                    push()
                    t(side * headR * 0.04f, headR * 0.13f, headR * 0.02f)
                    r(180f, 0f, 0f, 1f)
                    r(side * -16f, 0f, 0f, 1f)
                    s(headR * lashLen, headR * 0.09f, headR * 0.05f)
                    drawMesh(lashArc, 0xFF2D1E24, gloss = 0.2f, fuzz = 0.05f)
                    pop()
                }
            }
            pop()
        }
    }

    private fun drawNose(style: NoseStyle, noseHex: Long, headR: Float) {
        push()
        t(0f, -headR * 0.06f, headR * 1.07f)
        when (style) {
            NoseStyle.HEART -> {
                s(headR * 0.135f, headR * 0.125f, headR * 0.095f)
                drawMesh(heart, noseHex, gloss = 0.65f, fuzz = 0.12f)
            }
            NoseStyle.OVAL -> {
                s(headR * 0.14f, headR * 0.10f, headR * 0.09f)
                drawMesh(sphere, noseHex, gloss = 0.65f, fuzz = 0.12f)
            }
            NoseStyle.TRIANGLE -> {
                r(180f, 0f, 0f, 1f)
                s(headR * 0.12f, headR * 0.11f, headR * 0.09f)
                drawMesh(cone, noseHex, gloss = 0.55f, fuzz = 0.12f)
            }
            NoseStyle.BUTTON -> {
                s(headR * 0.12f, headR * 0.12f, headR * 0.08f)
                drawMesh(roundedBox, noseHex, gloss = 0.8f, fuzz = 0.1f)
            }
            NoseStyle.STAR -> {
                s(headR * 0.10f, headR * 0.10f, headR * 0.07f)
                drawMesh(sphere, noseHex, gloss = 0.6f, fuzz = 0.12f)
            }
        }
        pop()
    }

    private fun drawMouth(style: MouthStyle, expression: FacialExpression, headR: Float) {
        val mouthHex = 0xFF5A3739L
        push()
        t(0f, -headR * 0.21f, headR * 1.055f)
        if (expression == FacialExpression.SURPRISED) {
            s(headR * 0.075f, headR * 0.095f, headR * 0.04f)
            drawMesh(sphere, 0xFFE5789A, gloss = 0.4f, fuzz = 0.1f)
        } else {
            when (style) {
                MouthStyle.SMILE -> {
                    s(headR * 0.16f, headR * 0.13f, headR * 0.06f)
                    drawMesh(smileArc, mouthHex, gloss = 0.1f, fuzz = 0.05f)
                }
                MouthStyle.CAT -> {
                    for (side in listOf(-1f, 1f)) {
                        push()
                        t(side * headR * 0.085f, 0.01f, 0f)
                        s(headR * 0.09f, headR * 0.09f, headR * 0.05f)
                        drawMesh(smileArc, mouthHex, gloss = 0.1f, fuzz = 0.05f)
                        pop()
                    }
                }
                MouthStyle.OPEN_HAPPY -> {
                    s(headR * 0.12f, headR * 0.10f, headR * 0.05f)
                    drawMesh(sphere, 0xFFEA7A9E, gloss = 0.35f, fuzz = 0.08f)
                }
                MouthStyle.SHY -> {
                    s(headR * 0.10f, headR * 0.06f, headR * 0.05f)
                    drawMesh(smileArc, mouthHex, gloss = 0.1f, fuzz = 0.05f)
                }
                MouthStyle.KISS -> {
                    s(headR * 0.06f, headR * 0.06f, headR * 0.05f)
                    drawMesh(sphere, 0xFFE86E9A, gloss = 0.5f, fuzz = 0.1f)
                }
                MouthStyle.POUT -> {
                    r(180f, 0f, 0f, 1f)
                    t(0f, 0.03f, 0f)
                    s(headR * 0.11f, headR * 0.08f, headR * 0.05f)
                    drawMesh(smileArc, mouthHex, gloss = 0.1f, fuzz = 0.05f)
                }
            }
        }
        pop()
    }

    private fun drawFaceAccessory(acc: FaceAccessory, headR: Float) {
        when (acc) {
            FaceAccessory.NONE -> Unit
            FaceAccessory.FRECKLES -> {
                for (side in listOf(-1f, 1f)) {
                    for (dot in 0..2) {
                        push()
                        t(side * headR * (0.48f + dot * 0.07f), -headR * (0.12f + (dot % 2) * 0.05f), headR * 0.87f)
                        s(headR * 0.025f, headR * 0.025f, headR * 0.02f)
                        drawMesh(lowSphere, 0xFF9E6A4E, unlit = true)
                        pop()
                    }
                }
            }
            FaceAccessory.HEART_STICKER -> {
                push()
                t(-headR * 0.56f, -headR * 0.10f, headR * 0.86f)
                r(-20f, 0f, 1f, 0f)
                s(headR * 0.095f, headR * 0.095f, headR * 0.04f)
                drawMesh(heart, 0xFFFF6BA4, gloss = 0.7f, fuzz = 0.1f)
                pop()
            }
            FaceAccessory.STAR_STICKER -> {
                push()
                t(headR * 0.56f, -headR * 0.08f, headR * 0.86f)
                r(22f, 0f, 1f, 0f)
                s(headR * 0.10f, headR * 0.10f, headR * 0.04f)
                drawMesh(star, 0xFFFFD864, gloss = 0.85f, fuzz = 0.1f)
                pop()
            }
            FaceAccessory.BANDAGE -> {
                push()
                t(headR * 0.54f, -headR * 0.16f, headR * 0.86f)
                r(24f, 0f, 1f, 0f)
                r(15f, 0f, 0f, 1f)
                s(headR * 0.16f, headR * 0.065f, headR * 0.03f)
                drawMesh(roundedBox, 0xFFFFEAF2, gloss = 0.15f, fuzz = 0.15f)
                pop()
            }
            FaceAccessory.SPARKLE_GEMS -> {
                for (side in listOf(-1f, 1f)) {
                    push()
                    t(side * headR * 0.56f, headR * 0.02f, headR * 0.86f)
                    s(headR * 0.04f, headR * 0.04f, headR * 0.03f)
                    drawMesh(lowSphere, 0xFFD9C2FF, gloss = 0.95f, unlit = true)
                    pop()
                }
            }
            FaceAccessory.WHISKERS -> {
                for (side in listOf(-1f, 1f)) {
                    for (row in -1..1) {
                        push()
                        t(side * headR * 0.56f, -headR * (0.16f + row * 0.055f), headR * 0.85f)
                        r(side * 22f, 0f, 1f, 0f)
                        r(side * row * 8f, 0f, 0f, 1f)
                        s(headR * 0.18f, headR * 0.012f, headR * 0.012f)
                        drawMesh(roundedBox, 0xFF6B4E4A, unlit = true)
                        pop()
                    }
                }
            }
        }
    }

    private fun drawTorsoShell(rx: Float, ry: Float, rz: Float, colorHex: Long, accentHex: Long, type: GarmentMeshType) {
        when (type) {
            GarmentMeshType.DRESS_FLARED, GarmentMeshType.DRESS_PINAFORE -> {
                push()
                t(0f, -ry * 0.05f, 0f)
                s(rx * 1.09f, ry * 0.94f, rz * 1.09f)
                drawMesh(sphere, colorHex, patternId = 1, fuzz = 0.3f)
                pop()
                drawSkirt(rx, ry, rz, colorHex, accentHex, pleated = type == GarmentMeshType.DRESS_PINAFORE, tutu = false)
            }
            GarmentMeshType.DRESS_TUTU -> {
                push()
                t(0f, -ry * 0.02f, 0f)
                s(rx * 1.09f, ry * 0.92f, rz * 1.09f)
                drawMesh(sphere, colorHex, patternId = 1, fuzz = 0.35f)
                pop()
                drawSkirt(rx, ry, rz, colorHex, accentHex, pleated = false, tutu = true)
            }
            GarmentMeshType.HOODIE -> {
                push()
                t(0f, 0.02f, 0f)
                s(rx * 1.13f, ry * 1.02f, rz * 1.13f)
                drawMesh(sphere, colorHex, patternId = 3, fuzz = 0.45f)
                pop()
                // Cute draped hood collar behind neck
                push()
                t(0f, ry * 0.80f, -rz * 0.35f)
                r(16f, 1f, 0f, 0f)
                s(rx * 0.68f, ry * 0.32f, rz * 0.65f)
                drawMesh(torus, colorHex, patternId = 3, fuzz = 0.45f)
                pop()
                // Front pocket
                push()
                t(0f, -ry * 0.25f, rz * 0.96f)
                s(rx * 0.56f, ry * 0.26f, rz * 0.20f)
                drawMesh(roundedBox, accentHex, patternId = 1, fuzz = 0.25f)
                pop()
            }
            GarmentMeshType.SHIRT_TEE, GarmentMeshType.SHIRT_SWEATER, GarmentMeshType.PAJAMA_ONESIE -> {
                val pat = if (type == GarmentMeshType.SHIRT_SWEATER) 5 else 1
                push()
                t(0f, 0.0f, 0f)
                s(rx * 1.10f, ry * 0.98f, rz * 1.10f)
                drawMesh(sphere, colorHex, patternId = pat, fuzz = 0.35f)
                pop()
                // Cute collar trim
                push()
                t(0f, ry * 0.78f, 0.0f)
                s(rx * 0.62f, ry * 0.16f, rz * 0.62f)
                drawMesh(torus, accentHex, patternId = 1, fuzz = 0.3f)
                pop()
            }
            else -> {
                push()
                s(rx * 1.10f, ry * 0.98f, rz * 1.10f)
                drawMesh(sphere, colorHex, patternId = 1, fuzz = 0.35f)
                pop()
            }
        }
    }

    private fun drawOuterShell(rx: Float, ry: Float, rz: Float, colorHex: Long, accentHex: Long, type: GarmentMeshType) {
        if (type == GarmentMeshType.WINTER_SCARF_SET) {
            // Plush wrap scarf + hanging tail
            push()
            t(0f, ry * 0.78f, 0f)
            s(rx * 0.76f, ry * 0.30f, rz * 0.78f)
            drawMesh(torus, colorHex, patternId = 5, fuzz = 0.5f)
            pop()
            push()
            t(rx * 0.32f, ry * 0.24f, rz * 0.88f)
            r(-12f, 0f, 0f, 1f)
            s(rx * 0.24f, ry * 0.52f, rz * 0.16f)
            drawMesh(roundedBox, accentHex, patternId = 5, fuzz = 0.4f)
            pop()
            return
        }
        push()
        t(0f, 0.0f, 0f)
        s(rx * 1.15f, ry * 1.04f, rz * 1.15f)
        drawMesh(sphere, colorHex, patternId = if (type == GarmentMeshType.WINTER_COAT) 3 else 1, fuzz = 0.45f)
        pop()
        // Buttons down the front
        for (i in 0..2) {
            push()
            t(0f, ry * (0.28f - i * 0.32f), rz * 1.12f)
            s(0.048f, 0.048f, 0.03f)
            drawMesh(lowSphere, accentHex, gloss = 0.75f, fuzz = 0.1f)
            pop()
        }
    }

    private fun drawSkirt(rx: Float, ry: Float, rz: Float, colorHex: Long, accentHex: Long, pleated: Boolean, tutu: Boolean) {
        val mesh = when {
            tutu -> skirtTutu
            pleated -> skirtPleated
            else -> skirtFlared
        }
        push()
        t(0f, -ry * 0.54f, 0f)
        s(rx * 1.18f, ry * (if (tutu) 0.70f else 0.90f), rz * 1.18f)
        drawMesh(mesh, colorHex, patternId = 1, fuzz = 0.35f)
        pop()
        // Waist ribbon belt
        push()
        t(0f, -ry * 0.12f, 0f)
        s(rx * 1.18f, ry * 0.16f, rz * 1.18f)
        drawMesh(torus, accentHex, gloss = 0.4f, fuzz = 0.2f)
        pop()
    }

    private fun drawShoe(type: GarmentMeshType, legLen: Float, legR: Float, limbScale: Float, colorHex: Long, accentHex: Long) {
        push()
        t(0f, -legLen * 0.89f, 0.11f * limbScale)
        val heightBoost = if (type == GarmentMeshType.SHOES_BOOTS) 1.15f else 0.88f
        s(legR * 1.16f, legR * heightBoost, legR * 1.54f)
        drawMesh(sphere, colorHex, gloss = if (type == GarmentMeshType.SHOES_MARY_JANE) 0.55f else 0.25f, fuzz = 0.25f)
        pop()
        // Sole trim
        push()
        t(0f, -legLen * 0.98f, 0.11f * limbScale)
        s(legR * 1.15f, legR * 0.32f, legR * 1.50f)
        drawMesh(roundedBox, accentHex, gloss = 0.25f, fuzz = 0.15f)
        pop()
        // Cute bunny ears on slippers
        if (type == GarmentMeshType.SLIPPERS_BUNNY) {
            for (es in listOf(-1f, 1f)) {
                push()
                t(es * legR * 0.42f, -legLen * 0.72f, 0.22f * limbScale)
                r(25f, 1f, 0f, 0f)
                s(legR * 0.26f, legR * 0.55f, legR * 0.16f)
                drawMesh(sphere, accentHex, fuzz = 0.55f)
                pop()
            }
        }
    }

    private fun drawBag(type: GarmentMeshType, rx: Float, ry: Float, rz: Float, colorHex: Long, accentHex: Long) {
        when (type) {
            GarmentMeshType.BAG_BACKPACK -> {
                push()
                t(0f, 0.0f, -rz * 1.16f)
                s(rx * 0.68f, ry * 0.72f, rz * 0.46f)
                drawMesh(roundedBox, colorHex, patternId = 1, fuzz = 0.4f)
                pop()
                push()
                t(0f, -ry * 0.12f, -rz * 1.40f)
                s(rx * 0.40f, ry * 0.30f, rz * 0.14f)
                drawMesh(roundedBox, accentHex, patternId = 1, fuzz = 0.25f)
                pop()
            }
            GarmentMeshType.BAG_CROSSBODY -> {
                // Strap diagonal
                push()
                t(0f, 0.04f, 0f)
                r(42f, 0f, 0f, 1f)
                r(90f, 1f, 0f, 0f)
                s(rx * 1.12f, rz * 1.12f, 0.06f)
                drawMesh(thinTorus, accentHex, gloss = 0.5f, fuzz = 0.1f)
                pop()
                // Cute heart purse at hip
                push()
                t(rx * 0.92f, -ry * 0.36f, rz * 0.45f)
                r(35f, 0f, 1f, 0f)
                s(0.18f, 0.18f, 0.12f)
                drawMesh(heart, colorHex, gloss = 0.55f, fuzz = 0.25f)
                pop()
            }
            GarmentMeshType.BAG_TOTE -> {
                push()
                t(-rx * 1.06f, -ry * 0.28f, rz * 0.26f)
                s(0.16f, 0.22f, 0.10f)
                drawMesh(roundedBox, colorHex, fuzz = 0.35f)
                pop()
                push()
                t(-rx * 1.06f, -ry * 0.08f, rz * 0.26f)
                s(0.10f, 0.10f, 0.05f)
                drawMesh(thinTorus, accentHex, fuzz = 0.2f)
                pop()
            }
            else -> Unit
        }
    }

    private fun drawNecklace(type: GarmentMeshType, rx: Float, ry: Float, rz: Float, colorHex: Long, accentHex: Long) {
        when (type) {
            GarmentMeshType.NECKLACE_PEARL -> {
                val count = 11
                for (i in 0 until count) {
                    val angle = ((i.toFloat() / (count - 1)) - 0.5f) * 1.9f
                    val px = sin(angle) * rx * 0.62f
                    val pz = cos(angle) * rz * 0.68f
                    push()
                    t(px, ry * 0.72f - cos(angle) * 0.08f, pz)
                    s(0.052f, 0.052f, 0.052f)
                    drawMesh(lowSphere, colorHex, gloss = 0.90f, fuzz = 0.1f)
                    pop()
                }
            }
            GarmentMeshType.NECKLACE_HEART -> {
                push()
                t(0f, ry * 0.76f, 0f)
                s(rx * 0.64f, ry * 0.10f, rz * 0.68f)
                drawMesh(thinTorus, colorHex, gloss = 0.85f, fuzz = 0.1f)
                pop()
                push()
                t(0f, ry * 0.50f, rz * 0.74f)
                s(0.11f, 0.11f, 0.08f)
                drawMesh(heart, accentHex, gloss = 0.85f, fuzz = 0.15f)
                pop()
            }
            GarmentMeshType.NECKLACE_BOWTIE -> {
                push()
                t(0f, ry * 0.74f, rz * 0.76f)
                drawBow(0.14f, colorHex, accentHex)
                pop()
            }
            else -> Unit
        }
    }

    private fun drawGlasses(type: GarmentMeshType, headR: Float, colorHex: Long, accentHex: Long) {
        val frameMesh = if (type == GarmentMeshType.GLASSES_HEART) heart else torus
        for (side in listOf(-1f, 1f)) {
            push()
            t(side * headR * 0.39f, headR * 0.11f, headR * 0.99f)
            r(side * 12f, 0f, 1f, 0f)
            if (type == GarmentMeshType.GLASSES_SUNNIES) {
                s(headR * 0.25f, headR * 0.19f, headR * 0.05f)
                drawMesh(roundedBox, colorHex, alpha = 0.86f, gloss = 0.92f, fuzz = 0.08f)
            } else {
                r(90f, 1f, 0f, 0f)
                s(headR * 0.22f, headR * 0.08f, headR * 0.22f)
                drawMesh(thinTorus, colorHex, gloss = 0.85f, fuzz = 0.1f)
            }
            // Translucent glass glint for round/heart
            if (type != GarmentMeshType.GLASSES_SUNNIES) {
                push()
                s(0.82f, 0.4f, 0.82f)
                GLES20.glDepthMask(false)
                drawMesh(frameMesh, accentHex, alpha = 0.22f, gloss = 0.95f, fuzz = 0.0f)
                GLES20.glDepthMask(true)
                pop()
            }
            pop()
        }
        // Center bridge
        push()
        t(0f, headR * 0.13f, headR * 1.02f)
        s(headR * 0.20f, headR * 0.03f, headR * 0.03f)
        drawMesh(roundedBox, colorHex, gloss = 0.85f, fuzz = 0.1f)
        pop()
    }

    private fun drawHairAccessory(type: GarmentMeshType, headR: Float, colorHex: Long, accentHex: Long) {
        when (type) {
            GarmentMeshType.BOW_EAR -> {
                push()
                t(headR * 0.62f, headR * 0.72f, headR * 0.38f)
                r(-26f, 0f, 0f, 1f)
                r(24f, 0f, 1f, 0f)
                drawBow(headR * 0.34f, colorHex, accentHex)
                pop()
            }
            GarmentMeshType.HAIR_FLOWER -> {
                push()
                t(-headR * 0.56f, headR * 0.74f, headR * 0.42f)
                r(26f, 0f, 0f, 1f)
                for (p in 0..4) {
                    val ang = p * 72f
                    push()
                    r(ang, 0f, 0f, 1f)
                    t(0f, headR * 0.14f, 0f)
                    s(headR * 0.11f, headR * 0.14f, headR * 0.06f)
                    drawMesh(sphere, colorHex, gloss = 0.25f, fuzz = 0.35f)
                    pop()
                }
                s(headR * 0.10f, headR * 0.10f, headR * 0.09f)
                drawMesh(lowSphere, accentHex, gloss = 0.45f, fuzz = 0.2f)
                pop()
            }
            GarmentMeshType.HAIR_TIARA -> {
                push()
                t(0f, headR * 0.88f, headR * 0.18f)
                r(-12f, 1f, 0f, 0f)
                s(headR * 0.58f, headR * 0.12f, headR * 0.44f)
                drawMesh(thinTorus, colorHex, gloss = 0.92f, fuzz = 0.1f)
                pop()
                push()
                t(0f, headR * 1.04f, headR * 0.44f)
                s(headR * 0.18f, headR * 0.22f, headR * 0.08f)
                drawMesh(star, accentHex, gloss = 0.95f, fuzz = 0.1f)
                pop()
            }
            GarmentMeshType.HAIR_CLIPS -> {
                for (i in 0..1) {
                    push()
                    t(headR * (0.48f + i * 0.16f), headR * (0.58f - i * 0.12f), headR * 0.68f)
                    r(-25f, 0f, 0f, 1f)
                    r(24f, 0f, 1f, 0f)
                    s(headR * 0.13f, headR * 0.13f, headR * 0.05f)
                    drawMesh(star, if (i == 0) colorHex else accentHex, gloss = 0.8f, fuzz = 0.1f)
                    pop()
                }
            }
            GarmentMeshType.HAIR_BUNNY_BAND -> {
                push()
                t(0f, headR * 0.34f, 0f)
                r(90f, 0f, 0f, 1f)
                s(headR * 1.06f, headR * 0.98f, headR * 0.16f)
                drawMesh(thinTorus, colorHex, fuzz = 0.5f)
                pop()
                for (side in listOf(-1f, 1f)) {
                    push()
                    t(side * headR * 0.38f, headR * 1.24f, headR * 0.08f)
                    r(side * -14f, 0f, 0f, 1f)
                    s(headR * 0.18f, headR * 0.54f, headR * 0.10f)
                    drawMesh(sphere, colorHex, fuzz = 0.55f)
                    pop()
                }
            }
            else -> Unit
        }
    }

    private fun drawHat(type: GarmentMeshType, headR: Float, colorHex: Long, accentHex: Long) {
        when (type) {
            GarmentMeshType.HAT_BERET -> {
                push()
                t(headR * 0.12f, headR * 0.90f, 0f)
                r(-12f, 0f, 0f, 1f)
                s(headR * 0.96f, headR * 0.28f, headR * 0.92f)
                drawMesh(sphere, colorHex, patternId = 1, fuzz = 0.5f)
                pop()
                push()
                t(headR * 0.18f, headR * 1.18f, 0f)
                s(headR * 0.08f, headR * 0.12f, headR * 0.08f)
                drawMesh(cylinder, accentHex, fuzz = 0.3f)
                pop()
            }
            GarmentMeshType.HAT_BEANIE -> {
                push()
                t(0f, headR * 0.72f, 0f)
                s(headR * 0.92f, headR * 0.58f, headR * 0.88f)
                drawMesh(sphere, colorHex, patternId = 5, fuzz = 0.65f)
                pop()
                push()
                t(0f, headR * 1.32f, -headR * 0.04f)
                s(headR * 0.24f, headR * 0.24f, headR * 0.24f)
                drawMesh(sphere, accentHex, fuzz = 0.85f)
                pop()
            }
            GarmentMeshType.HAT_SUN -> {
                push()
                t(0f, headR * 0.82f, 0f)
                s(headR * 1.38f, headR * 0.08f, headR * 1.30f)
                drawMesh(sphere, colorHex, patternId = 5, fuzz = 0.35f)
                pop()
                push()
                t(0f, headR * 0.96f, 0f)
                s(headR * 0.74f, headR * 0.36f, headR * 0.72f)
                drawMesh(cylinder, colorHex, patternId = 5, fuzz = 0.3f)
                pop()
                push()
                t(0f, headR * 0.88f, 0f)
                s(headR * 0.82f, headR * 0.12f, headR * 0.80f)
                drawMesh(torus, accentHex, gloss = 0.35f, fuzz = 0.2f)
                pop()
            }
            GarmentMeshType.HAT_CROWN -> {
                push()
                t(0f, headR * 0.98f, 0f)
                s(headR * 0.52f, headR * 0.36f, headR * 0.52f)
                drawMesh(cylinder, colorHex, gloss = 0.92f, fuzz = 0.1f)
                pop()
                for (i in 0..4) {
                    val a = i * (2f * PI.toFloat() / 5f)
                    push()
                    t(cos(a) * headR * 0.42f, headR * 1.24f, sin(a) * headR * 0.42f)
                    s(headR * 0.12f, headR * 0.22f, headR * 0.12f)
                    drawMesh(cone, colorHex, gloss = 0.92f, fuzz = 0.1f)
                    pop()
                    push()
                    t(cos(a) * headR * 0.42f, headR * 1.36f, sin(a) * headR * 0.42f)
                    s(headR * 0.08f, headR * 0.08f, headR * 0.08f)
                    drawMesh(lowSphere, accentHex, gloss = 0.95f, fuzz = 0.1f)
                    pop()
                }
            }
            GarmentMeshType.HAT_TOP_HAT -> {
                push()
                t(0f, headR * 0.84f, 0f)
                s(headR * 1.02f, headR * 0.08f, headR * 1.02f)
                drawMesh(cylinder, colorHex, gloss = 0.35f, fuzz = 0.25f)
                pop()
                push()
                t(0f, headR * 1.18f, 0f)
                s(headR * 0.56f, headR * 0.64f, headR * 0.56f)
                drawMesh(cylinder, colorHex, gloss = 0.35f, fuzz = 0.25f)
                pop()
                push()
                t(0f, headR * 0.94f, 0f)
                s(headR * 0.64f, headR * 0.14f, headR * 0.64f)
                drawMesh(torus, accentHex, gloss = 0.5f, fuzz = 0.2f)
                pop()
            }
            else -> Unit
        }
    }

    private fun drawBow(size: Float, colorHex: Long, accentHex: Long) {
        for (side in listOf(-1f, 1f)) {
            push()
            t(side * size * 0.65f, 0f, 0f)
            r(side * -14f, 0f, 0f, 1f)
            s(size * 0.70f, size * 0.48f, size * 0.26f)
            drawMesh(sphere, colorHex, gloss = 0.48f, fuzz = 0.25f)
            pop()
        }
        push()
        s(size * 0.28f, size * 0.30f, size * 0.30f)
        drawMesh(sphere, accentHex, gloss = 0.55f, fuzz = 0.2f)
        pop()
    }

    private fun drawFxParticles(fx: TeddyFx, progress: Float, startY: Float, timeSec: Float) {
        val alpha = (1f - progress).coerceIn(0f, 1f)
        val count = 6
        for (i in 0 until count) {
            val angle = i * (2f * PI.toFloat() / count) + timeSec * 1.2f
            val radius = 0.35f + progress * 0.65f
            val px = cos(angle) * radius
            val py = startY + progress * 0.85f + sin(i * 1.7f) * 0.16f
            val pz = sin(angle) * radius * 0.5f + 0.3f
            push()
            t(px, py, pz)
            val pScale = (0.10f + (i % 2) * 0.04f) * (1f - progress * 0.35f)
            s(pScale, pScale, pScale)
            when (fx) {
                TeddyFx.HEARTS -> drawMesh(heart, 0xFFFF6BA4, alpha = alpha, gloss = 0.6f, unlit = true)
                TeddyFx.BUBBLES -> drawMesh(lowSphere, 0xFFC2EEFF, alpha = alpha * 0.75f, gloss = 0.95f, unlit = true)
                TeddyFx.SPARKLES, TeddyFx.BRUSH -> drawMesh(star, 0xFFFFE066, alpha = alpha, gloss = 0.9f, unlit = true)
                TeddyFx.ZZZ -> drawMesh(star, 0xFFD2C4FF, alpha = alpha * 0.8f, gloss = 0.4f, unlit = true)
                TeddyFx.FOOD -> drawMesh(lowSphere, 0xFFFFB899, alpha = alpha, gloss = 0.4f, unlit = true)
                TeddyFx.WATER -> drawMesh(lowSphere, 0xFF8CD8FF, alpha = alpha, gloss = 0.9f, unlit = true)
                TeddyFx.NONE -> Unit
            }
            pop()
        }
    }
}
