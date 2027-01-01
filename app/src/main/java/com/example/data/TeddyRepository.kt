package com.example.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.model.Achievement
import com.example.model.AppSettings
import com.example.model.BodySize
import com.example.model.ClothingSlot
import com.example.model.DailyMission
import com.example.model.EarStyle
import com.example.model.EyeShape
import com.example.model.EyelashStyle
import com.example.model.FaceAccessory
import com.example.model.FacialExpression
import com.example.model.FashionCatalog
import com.example.model.FurTexture
import com.example.model.HouseCatalog
import com.example.model.MouthStyle
import com.example.model.NoseStyle
import com.example.model.OutfitLoadout
import com.example.model.PhotoBackground
import com.example.model.PhotoFrame
import com.example.model.PhotoRecord
import com.example.model.PlacedFurniture
import com.example.model.ProgressionCatalog
import com.example.model.RoomType
import com.example.model.SavedOutfit
import com.example.model.TeddyAppearance
import com.example.model.TeddyNeeds
import com.example.model.TeddyPose
import com.example.model.WallpaperStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

class TeddyRepository(
    private val context: Context,
    private val dao: TeddyDao
) {
    val gameStateFlow: Flow<GameStateEntity?> = dao.observeGameState()
    val savedOutfitsFlow: Flow<List<SavedOutfit>> = dao.observeSavedOutfits().map { list ->
        list.map { SavedOutfit(it.id, it.name, decodeOutfit(it.outfitJson), it.createdAt) }
    }
    val placedFurnitureFlow: Flow<List<PlacedFurniture>> = dao.observeAllFurniture().map { list ->
        list.mapNotNull { e ->
            val room = runCatching { RoomType.valueOf(e.roomName) }.getOrNull() ?: return@mapNotNull null
            PlacedFurniture(e.instanceId, room, e.itemId, e.posX, e.posZ, e.rotationDeg, e.colorHex)
        }
    }
    val roomsFlow: Flow<List<RoomConfigEntity>> = dao.observeRooms()
    val unlockedIdsFlow: Flow<Set<String>> = dao.observeUnlockedIds().map { it.toSet() }
    val missionsFlow: Flow<List<DailyMission>> = dao.observeMissions().map { list ->
        list.map { DailyMission(it.id, it.title, it.description, it.progress, it.target, it.rewardCoins, it.claimed) }
    }
    val achievementsFlow: Flow<List<Achievement>> = dao.observeAchievements().map { list ->
        list.map { Achievement(it.id, it.title, it.description, it.progress, it.target, it.rewardCoins, it.unlocked, it.badgeIcon) }
    }
    val photosFlow: Flow<List<PhotoRecord>> = dao.observePhotos().map { list ->
        list.map {
            PhotoRecord(
                id = it.id,
                filePath = it.filePath,
                mediaStoreUri = it.mediaStoreUri,
                background = runCatching { PhotoBackground.valueOf(it.backgroundName) }.getOrDefault(PhotoBackground.DREAMLAND),
                frame = runCatching { PhotoFrame.valueOf(it.frameName) }.getOrDefault(PhotoFrame.POLAROID),
                pose = runCatching { TeddyPose.valueOf(it.poseName) }.getOrDefault(TeddyPose.WAVE),
                caption = it.caption,
                createdAt = it.createdAt
            )
        }
    }

    suspend fun ensureInitialized() {
        val existing = dao.getGameStateOnce()
        if (existing != null) return

        val app = TeddyAppearance()
        val outfit = FashionCatalog.defaultLoadout
        dao.upsertGameState(
            GameStateEntity(
                id = 1,
                name = app.name,
                furColorHex = app.furColorHex,
                innerEarHex = app.innerEarHex,
                muzzleHex = app.muzzleHex,
                furTexture = app.furTexture.name,
                eyeShape = app.eyeShape.name,
                eyeColorHex = app.eyeColorHex,
                eyelashStyle = app.eyelashStyle.name,
                noseStyle = app.noseStyle.name,
                noseColorHex = app.noseColorHex,
                mouthStyle = app.mouthStyle.name,
                expression = app.expression.name,
                earStyle = app.earStyle.name,
                bodySize = app.bodySize.name,
                blushColorHex = app.blushColorHex,
                blushIntensity = app.blushIntensity,
                faceAccessory = app.faceAccessory.name,
                outfitJson = encodeOutfit(outfit),
                hunger = 82,
                happiness = 88,
                energy = 90,
                cleanliness = 85,
                friendship = 60,
                isSleeping = false,
                lastNeedsTickMs = System.currentTimeMillis(),
                coins = 250,
                loginStreak = 0,
                lastLoginRewardDay = -1L,
                careCount = 0,
                outfitChangeCount = 0,
                furnitureEditCount = 0,
                miniGameWins = 0,
                photosTaken = 0,
                soundEnabled = true,
                hapticsEnabled = true,
                autoBlink = true,
                gentleDecay = true,
                highQualityShadows = true
            )
        )

        val starterItems = (FashionCatalog.starterUnlockedIds +
            HouseCatalog.furniture.filter { it.price == 0 }.map { it.id })
            .map { UnlockedItemEntity(it) }
        dao.unlockItems(starterItems)

        val rooms = RoomType.entries.map { r ->
            val defaultWall = when (r) {
                RoomType.BEDROOM -> WallpaperStyle.BLUSH_STRIPE
                RoomType.LIVING -> WallpaperStyle.LAVENDER_CLOUD
                RoomType.KITCHEN -> WallpaperStyle.MINT_CHECK
                RoomType.BATHROOM -> WallpaperStyle.SKY_STARS
                RoomType.PLAYROOM -> WallpaperStyle.CREAM_DOTS
                RoomType.STUDIO -> WallpaperStyle.ROSE_DAMASK
            }
            RoomConfigEntity(r.name, defaultWall.name, unlocked = r.price == 0)
        }
        dao.upsertRooms(rooms)

        dao.insertFurnitureList(HouseCatalog.starterLayout().map { f ->
            PlacedFurnitureEntity(0, f.room.name, f.itemId, f.posX, f.posZ, f.rotationDeg, f.colorHex)
        })

        dao.upsertMissions(ProgressionCatalog.starterMissions().map {
            DailyMissionEntity(it.id, it.title, it.description, it.progress, it.target, it.rewardCoins, it.claimed)
        })

        dao.upsertAchievements(ProgressionCatalog.starterAchievements().map {
            AchievementEntity(it.id, it.title, it.description, it.progress, it.target, it.rewardCoins, it.unlocked, it.badgeIcon)
        })
    }

    suspend fun saveGameState(state: GameStateEntity) = dao.upsertGameState(state)

    suspend fun saveFavoriteOutfit(name: String, outfit: OutfitLoadout): Long =
        dao.insertOutfit(SavedOutfitEntity(name = name, outfitJson = encodeOutfit(outfit), createdAt = System.currentTimeMillis()))

    suspend fun deleteFavoriteOutfit(id: Long) = dao.deleteOutfit(id)

    suspend fun unlockItem(itemId: String) = dao.unlockItem(UnlockedItemEntity(itemId))

    suspend fun addFurniture(room: RoomType, itemId: String, posX: Float = 0f, posZ: Float = 0f): Long {
        val cat = HouseCatalog.byId(itemId)
        return dao.insertFurniture(
            PlacedFurnitureEntity(0, room.name, itemId, posX, posZ, 0f, cat?.primaryHex ?: 0L)
        )
    }

    suspend fun updateFurniture(f: PlacedFurniture) =
        dao.updateFurniture(PlacedFurnitureEntity(f.instanceId, f.room.name, f.itemId, f.posX, f.posZ, f.rotationDeg, f.colorHex))

    suspend fun removeFurniture(instanceId: Long) = dao.deleteFurniture(instanceId)

    suspend fun updateRoomConfig(room: RoomType, wallpaper: WallpaperStyle, unlocked: Boolean) =
        dao.upsertRoom(RoomConfigEntity(room.name, wallpaper.name, unlocked))

    suspend fun updateMission(m: DailyMission) =
        dao.upsertMission(DailyMissionEntity(m.id, m.title, m.description, m.progress, m.target, m.rewardCoins, m.claimed))

    suspend fun updateAchievement(a: Achievement) =
        dao.upsertAchievement(AchievementEntity(a.id, a.title, a.description, a.progress, a.target, a.rewardCoins, a.unlocked, a.badgeIcon))

    suspend fun deletePhoto(record: PhotoRecord) = withContext(Dispatchers.IO) {
        runCatching { File(record.filePath).delete() }
        dao.deletePhoto(record.id)
    }

    suspend fun resetAllProgress() = withContext(Dispatchers.IO) {
        val photosDir = File(context.filesDir, "teddy_photos")
        if (photosDir.exists()) photosDir.deleteRecursively()
        dao.clearPhotos()
        dao.clearAllFurniture()
        val dummy = dao.getGameStateOnce()
        if (dummy != null) {
            dao.upsertGameState(dummy.copy(coins = 250, careCount = 0, outfitChangeCount = 0, furnitureEditCount = 0, miniGameWins = 0, photosTaken = 0))
        }
        val resetApp = TeddyAppearance()
        dao.upsertGameState(
            GameStateEntity(
                id = 1,
                name = resetApp.name,
                furColorHex = resetApp.furColorHex,
                innerEarHex = resetApp.innerEarHex,
                muzzleHex = resetApp.muzzleHex,
                furTexture = resetApp.furTexture.name,
                eyeShape = resetApp.eyeShape.name,
                eyeColorHex = resetApp.eyeColorHex,
                eyelashStyle = resetApp.eyelashStyle.name,
                noseStyle = resetApp.noseStyle.name,
                noseColorHex = resetApp.noseColorHex,
                mouthStyle = resetApp.mouthStyle.name,
                expression = resetApp.expression.name,
                earStyle = resetApp.earStyle.name,
                bodySize = resetApp.bodySize.name,
                blushColorHex = resetApp.blushColorHex,
                blushIntensity = resetApp.blushIntensity,
                faceAccessory = resetApp.faceAccessory.name,
                outfitJson = encodeOutfit(FashionCatalog.defaultLoadout),
                hunger = 82, happiness = 88, energy = 90, cleanliness = 85, friendship = 60,
                isSleeping = false, lastNeedsTickMs = System.currentTimeMillis(),
                coins = 250, loginStreak = 0, lastLoginRewardDay = -1L,
                careCount = 0, outfitChangeCount = 0, furnitureEditCount = 0, miniGameWins = 0, photosTaken = 0,
                soundEnabled = true, hapticsEnabled = true, autoBlink = true, gentleDecay = true, highQualityShadows = true
            )
        )
        dao.insertFurnitureList(HouseCatalog.starterLayout().map { f ->
            PlacedFurnitureEntity(0, f.room.name, f.itemId, f.posX, f.posZ, f.rotationDeg, f.colorHex)
        })
        dao.upsertMissions(ProgressionCatalog.starterMissions().map {
            DailyMissionEntity(it.id, it.title, it.description, it.progress, it.target, it.rewardCoins, it.claimed)
        })
        dao.upsertAchievements(ProgressionCatalog.starterAchievements().map {
            AchievementEntity(it.id, it.title, it.description, it.progress, it.target, it.rewardCoins, it.unlocked, it.badgeIcon)
        })
    }

    /**
     * Composites a cute photo frame onto the real captured 3D bitmap, saves locally for the in-app
     * Photo Album AND exports to the Android device Gallery using zero-permission MediaStore (API 29+).
     */
    suspend fun savePhotoToAlbumAndGallery(
        rawBitmap: Bitmap,
        teddyName: String,
        background: PhotoBackground,
        frame: PhotoFrame,
        pose: TeddyPose,
        caption: String
    ): PhotoRecord = withContext(Dispatchers.IO) {
        val framed = composeFramedPhoto(rawBitmap, frame, caption.ifBlank { teddyName })
        val photosDir = File(context.filesDir, "teddy_photos").apply { mkdirs() }
        val fileName = "teddyverse_${System.currentTimeMillis()}.png"
        val outFile = File(photosDir, fileName)
        FileOutputStream(outFile).use { stream ->
            framed.compress(Bitmap.CompressFormat.PNG, 95, stream)
        }

        // Save to device gallery via MediaStore (zero broad storage permissions needed on API 29+)
        var mediaUriStr: String? = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Teddyverse")
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { os ->
                        framed.compress(Bitmap.CompressFormat.PNG, 95, os)
                    }
                    mediaUriStr = uri.toString()
                }
            }
        }
        if (framed !== rawBitmap) framed.recycle()

        val id = dao.insertPhoto(
            PhotoEntity(
                filePath = outFile.absolutePath,
                mediaStoreUri = mediaUriStr,
                backgroundName = background.name,
                frameName = frame.name,
                poseName = pose.name,
                caption = caption.ifBlank { "$teddyName's Moment" },
                createdAt = System.currentTimeMillis()
            )
        )
        PhotoRecord(id, outFile.absolutePath, mediaUriStr, background, frame, pose, caption.ifBlank { "$teddyName's Moment" })
    }

    private fun composeFramedPhoto(src: Bitmap, frame: PhotoFrame, caption: String): Bitmap {
        if (frame == PhotoFrame.NONE) return src
        val pad = (src.width * 0.055f).toInt().coerceAtLeast(18)
        val bottomPad = (src.height * 0.11f).toInt().coerceAtLeast(54)
        val outW = src.width + pad * 2
        val outH = src.height + pad + bottomPad
        val out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = frame.borderHex.toInt() or (0xFF shl 24) }
        canvas.drawRoundRect(RectF(0f, 0f, outW.toFloat(), outH.toFloat()), 32f, 32f, bgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = frame.accentHex.toInt() or (0xFF shl 24)
            style = Paint.Style.STROKE
            strokeWidth = 8f
        }
        canvas.drawRoundRect(RectF(12f, 12f, outW - 12f, outH - 12f), 26f, 26f, borderPaint)

        canvas.drawBitmap(src, pad.toFloat(), pad.toFloat(), null)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF5A3B5E.toInt()
            textSize = (bottomPad * 0.42f).coerceAtLeast(22f)
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(caption, outW / 2f, outH - bottomPad * 0.36f, textPaint)
        return out
    }

    companion object {
        fun encodeOutfit(outfit: OutfitLoadout): String {
            val root = JSONObject()
            val items = JSONObject()
            outfit.itemsBySlot.forEach { (slot, id) -> items.put(slot.name, id) }
            val colors = JSONObject()
            outfit.colorsBySlot.forEach { (slot, hex) -> colors.put(slot.name, hex) }
            root.put("items", items)
            root.put("colors", colors)
            return root.toString()
        }

        fun decodeOutfit(json: String): OutfitLoadout {
            return runCatching {
                val root = JSONObject(json)
                val itemsObj = root.optJSONObject("items") ?: JSONObject()
                val colorsObj = root.optJSONObject("colors") ?: JSONObject()
                val items = mutableMapOf<ClothingSlot, String>()
                val colors = mutableMapOf<ClothingSlot, Long>()
                itemsObj.keys().forEach { key ->
                    val slot = runCatching { ClothingSlot.valueOf(key) }.getOrNull() ?: return@forEach
                    items[slot] = itemsObj.getString(key)
                }
                colorsObj.keys().forEach { key ->
                    val slot = runCatching { ClothingSlot.valueOf(key) }.getOrNull() ?: return@forEach
                    colors[slot] = colorsObj.getLong(key)
                }
                OutfitLoadout(items, colors)
            }.getOrDefault(FashionCatalog.defaultLoadout)
        }

        fun GameStateEntity.toAppearance(): TeddyAppearance = TeddyAppearance(
            name = name,
            furColorHex = furColorHex,
            innerEarHex = innerEarHex,
            muzzleHex = muzzleHex,
            furTexture = runCatching { FurTexture.valueOf(furTexture) }.getOrDefault(FurTexture.PLUSH),
            eyeShape = runCatching { EyeShape.valueOf(eyeShape) }.getOrDefault(EyeShape.SPARKLE),
            eyeColorHex = eyeColorHex,
            eyelashStyle = runCatching { EyelashStyle.valueOf(eyelashStyle) }.getOrDefault(EyelashStyle.SOFT),
            noseStyle = runCatching { NoseStyle.valueOf(noseStyle) }.getOrDefault(NoseStyle.HEART),
            noseColorHex = noseColorHex,
            mouthStyle = runCatching { MouthStyle.valueOf(mouthStyle) }.getOrDefault(MouthStyle.SMILE),
            expression = runCatching { FacialExpression.valueOf(expression) }.getOrDefault(FacialExpression.HAPPY),
            earStyle = runCatching { EarStyle.valueOf(earStyle) }.getOrDefault(EarStyle.CLASSIC),
            bodySize = runCatching { BodySize.valueOf(bodySize) }.getOrDefault(BodySize.CLASSIC),
            blushColorHex = blushColorHex,
            blushIntensity = blushIntensity,
            faceAccessory = runCatching { FaceAccessory.valueOf(faceAccessory) }.getOrDefault(FaceAccessory.NONE)
        )

        fun GameStateEntity.toNeeds(): TeddyNeeds = TeddyNeeds(hunger, happiness, energy, cleanliness, friendship, isSleeping)

        fun GameStateEntity.toSettings(): AppSettings = AppSettings(soundEnabled, hapticsEnabled, autoBlink, gentleDecay, highQualityShadows)
    }
}
