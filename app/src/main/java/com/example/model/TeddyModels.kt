package com.example.model

enum class FurPreset(val label: String, val colorHex: Long, val innerEarHex: Long, val muzzleHex: Long) {
    BROWN("Caramel", 0xFFB0784E, 0xFFEBC3A7, 0xFFF3DEC8),
    WHITE("Snowy", 0xFFF9F6F2, 0xFFF8D0DA, 0xFFFFFFFF),
    PINK("Strawberry", 0xFFF3A7C2, 0xFFFFDCE8, 0xFFFFEEF4),
    CREAM("Vanilla", 0xFFEEDAB8, 0xFFF4CEB8, 0xFFFFF8EC),
    BLACK("Midnight", 0xFF3E3A42, 0xFF9C7B88, 0xFF756B77),
    LAVENDER("Lavender", 0xFFC5B1E6, 0xFFF1D4EA, 0xFFF3ECF9),
    HONEY("Honey", 0xFFDFAD68, 0xFFF6D5B0, 0xFFFFF0D6),
    MINT("Minty", 0xFFAADEC9, 0xFFD8F3E8, 0xFFECFBF4)
}

enum class FurTexture(val label: String, val shaderPatternId: Int) {
    PLUSH("Plush", 0),
    VELVET("Velvet", 1),
    CURLY("Curly", 2),
    FLEECE("Fleece", 3),
    PATCHWORK("Patch", 4),
    KNIT("Knit", 5)
}

enum class EyeShape(val label: String) {
    ROUND("Round"),
    BUTTON("Button"),
    SPARKLE("Sparkle"),
    SLEEPY("Sleepy"),
    HAPPY_ARC("Joyful"),
    STARRY("Starry")
}

enum class EyeColor(val label: String, val hex: Long) {
    COCOA("Cocoa", 0xFF3D251E),
    NOIR("Onyx", 0xFF1F1A22),
    SKY("Sky Blue", 0xFF5A9BD5),
    EMERALD("Mint", 0xFF4CA88B),
    AMETHYST("Violet", 0xFF8B62C9),
    AMBER("Honey", 0xFFB8742A),
    ROSE("Rose", 0xFFD45B8A)
}

enum class NoseStyle(val label: String) {
    OVAL("Oval"),
    HEART("Heart"),
    TRIANGLE("Triangle"),
    BUTTON("Button"),
    STAR("Tiny")
}

enum class MouthStyle(val label: String) {
    SMILE("Smile"),
    CAT("Cute W"),
    OPEN_HAPPY("Giggle"),
    SHY("Shy"),
    KISS("Pout"),
    POUT("Sweet")
}

enum class FacialExpression(val label: String) {
    HAPPY("Happy"),
    LOVE("In Love"),
    SURPRISED("Wow"),
    SHY("Shy"),
    SLEEPY("Sleepy"),
    WINK("Wink")
}

enum class EarStyle(val label: String) {
    CLASSIC("Classic"),
    BIG_ROUND("Big Round"),
    LOP("Floppy"),
    BUNNY("Bunny"),
    CAT("Kitten"),
    STAR_TIP("Star Tip")
}

enum class BodySize(
    val label: String,
    val headScale: Float,
    val torsoScaleX: Float,
    val torsoScaleY: Float,
    val torsoScaleZ: Float,
    val limbScale: Float,
    val heightScale: Float
) {
    PETITE("Petite", 1.05f, 0.86f, 0.86f, 0.88f, 0.88f, 0.88f),
    CLASSIC("Classic", 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f),
    CHUBBY("Chubby", 1.02f, 1.18f, 0.98f, 1.16f, 1.08f, 0.96f),
    TALL("Tall", 0.94f, 0.92f, 1.12f, 0.94f, 1.02f, 1.12f),
    PLUMP("Cuddle", 1.08f, 1.12f, 1.06f, 1.12f, 1.06f, 1.02f)
}

enum class FaceAccessory(val label: String) {
    NONE("None"),
    FRECKLES("Freckles"),
    HEART_STICKER("Heart Patch"),
    STAR_STICKER("Star Gem"),
    BANDAGE("Cute Bandage"),
    SPARKLE_GEMS("Sparkle Dots"),
    WHISKERS("Whiskers")
}

enum class EyelashStyle(val label: String) {
    NONE("Natural"),
    SOFT("Soft"),
    DOLL("Doll"),
    GLAM("Glam")
}

enum class TeddyPose(val label: String) {
    IDLE("Idle"),
    WAVE("Wave"),
    JUMP("Cheer"),
    HEART_HUG("Hug"),
    SIT("Sit"),
    SLEEP("Nap"),
    RUNWAY("Runway"),
    SHY_TILT("Shy")
}

enum class TeddyFx {
    NONE, HEARTS, BUBBLES, SPARKLES, ZZZ, FOOD, WATER, BRUSH
}

enum class LightingPreset(
    val label: String,
    val keyR: Float, val keyG: Float, val keyB: Float,
    val ambR: Float, val ambG: Float, val ambB: Float,
    val rimR: Float, val rimG: Float, val rimB: Float,
    val lightX: Float, val lightY: Float, val lightZ: Float
) {
    SOFT_STUDIO("Studio", 1.0f, 0.97f, 0.95f, 0.56f, 0.52f, 0.58f, 1.0f, 0.85f, 0.96f, 1.5f, 2.2f, 2.8f),
    GOLDEN("Golden", 1.0f, 0.88f, 0.72f, 0.52f, 0.44f, 0.42f, 1.0f, 0.82f, 0.55f, 2.6f, 1.8f, 1.6f),
    DREAMY_PINK("Rose Glow", 1.0f, 0.85f, 0.94f, 0.58f, 0.46f, 0.58f, 0.98f, 0.72f, 0.98f, -1.6f, 2.4f, 2.4f),
    MOONLIGHT("Moonlight", 0.80f, 0.84f, 1.0f, 0.40f, 0.40f, 0.58f, 0.72f, 0.82f, 1.0f, -2.0f, 2.8f, 1.8f),
    SPOTLIGHT("Runway", 1.0f, 0.98f, 0.92f, 0.42f, 0.38f, 0.46f, 1.0f, 0.92f, 1.0f, 0.0f, 3.4f, 2.2f)
}

enum class PhotoBackground(val label: String, val drawableName: String) {
    DREAMLAND("Dreamland", "img_bg_dreamland"),
    GARDEN("Blossom", "img_bg_garden"),
    STARRY("Starry Sky", "img_bg_starry"),
    RUNWAY("Runway", "img_bg_runway"),
    PASTEL_CREAM("Cream Studio", "solid_cream")
}

enum class PhotoFrame(val label: String, val borderHex: Long, val accentHex: Long) {
    NONE("Clean", 0x00000000, 0x00000000),
    POLAROID("Polaroid", 0xFFFFFFFF, 0xFFE9A8C6),
    HEARTS("Love Hearts", 0xFFFFD8E8, 0xFFE86A9C),
    STARS("Starlight", 0xFFE5DBFA, 0xFF9675E0),
    GOLD_LACE("Royal Gold", 0xFFFFF4DC, 0xFFD9A648)
}

data class TeddyAppearance(
    val name: String = "Mochi",
    val furColorHex: Long = FurPreset.BROWN.colorHex,
    val innerEarHex: Long = FurPreset.BROWN.innerEarHex,
    val muzzleHex: Long = FurPreset.BROWN.muzzleHex,
    val furTexture: FurTexture = FurTexture.PLUSH,
    val eyeShape: EyeShape = EyeShape.SPARKLE,
    val eyeColorHex: Long = EyeColor.COCOA.hex,
    val eyelashStyle: EyelashStyle = EyelashStyle.SOFT,
    val noseStyle: NoseStyle = NoseStyle.HEART,
    val noseColorHex: Long = 0xFF4A2E2B,
    val mouthStyle: MouthStyle = MouthStyle.SMILE,
    val expression: FacialExpression = FacialExpression.HAPPY,
    val earStyle: EarStyle = EarStyle.CLASSIC,
    val bodySize: BodySize = BodySize.CLASSIC,
    val blushColorHex: Long = 0xFFF28DB2,
    val blushIntensity: Float = 0.65f,
    val faceAccessory: FaceAccessory = FaceAccessory.NONE
)

data class TeddyNeeds(
    val hunger: Int = 82,
    val happiness: Int = 88,
    val energy: Int = 90,
    val cleanliness: Int = 85,
    val friendship: Int = 60,
    val isSleeping: Boolean = false
) {
    val averageMood: Int
        get() = (hunger + happiness + energy + cleanliness) / 4
}
