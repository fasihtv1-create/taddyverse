package com.example.model

enum class RoomType(
    val label: String,
    val floorHex: Long,
    val defaultWallHex: Long,
    val price: Int = 0
) {
    BEDROOM("Bedroom", 0xFFF2DFD0, 0xFFFCE8F0, 0),
    LIVING("Living Room", 0xFFEBDFCF, 0xFFEFE8FA, 0),
    KITCHEN("Kitchen", 0xFFF4EDE4, 0xFFE8F5EE, 0),
    BATHROOM("Bathroom", 0xFFE6F0F5, 0xFFE8F3FA, 80),
    PLAYROOM("Playroom", 0xFFF6E8D8, 0xFFFFF2DE, 120),
    STUDIO("Fashion Studio", 0xFFF5EBF2, 0xFFF7DDEB, 150)
}

enum class WallpaperStyle(val label: String, val wallHex: Long, val trimHex: Long, val patternId: Int) {
    BLUSH_STRIPE("Blush Stripe", 0xFFFCE4EE, 0xFFF5C1D6, 1),
    LAVENDER_CLOUD("Lavender Sky", 0xFFECE4FA, 0xFFD5C4F2, 2),
    CREAM_DOTS("Cream Dots", 0xFFFFF6E8, 0xFFEEDCC2, 3),
    MINT_CHECK("Mint Check", 0xFFE2F5EC, 0xFFC1E6D4, 4),
    SKY_STARS("Sky Stars", 0xFFE2EEFA, 0xFFC1D8F2, 5),
    ROSE_DAMASK("Rose Velvet", 0xFFF8D6E4, 0xFFE8AAC4, 6)
}

enum class FurnitureCategory(val label: String) {
    BEDS("Beds"),
    SOFAS("Sofas"),
    TABLES("Tables"),
    CHAIRS("Chairs"),
    WARDROBES("Wardrobes"),
    MIRRORS("Mirrors"),
    LAMPS("Lamps"),
    RUGS("Rugs"),
    TOYS("Toys"),
    CURTAINS("Curtains"),
    DECOR("Decor")
}

enum class FurnitureMeshType {
    BED_CANOPY, BED_COZY, SOFA_PASTEL, SOFA_LOVESEAT,
    TABLE_TEA, TABLE_DRESSER, CHAIR_CUSHION, WARDROBE_RIBBON,
    MIRROR_VANITY, LAMP_FLOOR, LAMP_CLOUD, RUG_HEART, RUG_ROUND,
    TOY_BLOCKS, TOY_HORSE, CURTAIN_DRAPE, DECOR_PLANT, DECOR_BALLOONS, DECOR_BOOKSHELF
}

data class FurnitureCatalogItem(
    val id: String,
    val name: String,
    val category: FurnitureCategory,
    val meshType: FurnitureMeshType,
    val primaryHex: Long,
    val accentHex: Long,
    val price: Int = 0
)

data class PlacedFurniture(
    val instanceId: Long = 0,
    val room: RoomType,
    val itemId: String,
    val posX: Float, // -1.6f .. 1.6f
    val posZ: Float, // -1.6f .. 1.6f
    val rotationDeg: Float = 0f,
    val colorHex: Long = 0L
)

object HouseCatalog {
    val furniture: List<FurnitureCatalogItem> = listOf(
        FurnitureCatalogItem("bed_cozy", "Cloud Bed", FurnitureCategory.BEDS, FurnitureMeshType.BED_COZY, 0xFFF5B8D0, 0xFFFFFFFF, 0),
        FurnitureCatalogItem("bed_canopy", "Princess Canopy Bed", FurnitureCategory.BEDS, FurnitureMeshType.BED_CANOPY, 0xFFCDB9F5, 0xFFFFE5F0, 110),
        FurnitureCatalogItem("sofa_pastel", "Velvet Sofa", FurnitureCategory.SOFAS, FurnitureMeshType.SOFA_PASTEL, 0xFFF3B5CE, 0xFFFFF3E0, 0),
        FurnitureCatalogItem("sofa_loveseat", "Lilac Loveseat", FurnitureCategory.SOFAS, FurnitureMeshType.SOFA_LOVESEAT, 0xFFC6B3EE, 0xFFFFFFFF, 70),
        FurnitureCatalogItem("table_tea", "Pastel Tea Table", FurnitureCategory.TABLES, FurnitureMeshType.TABLE_TEA, 0xFFFFF3E6, 0xFFF5B8D0, 0),
        FurnitureCatalogItem("table_dresser", "Vanity Dresser", FurnitureCategory.TABLES, FurnitureMeshType.TABLE_DRESSER, 0xFFFBEBF2, 0xFFD9A648, 60),
        FurnitureCatalogItem("chair_cushion", "Tufted Chair", FurnitureCategory.CHAIRS, FurnitureMeshType.CHAIR_CUSHION, 0xFFFFE3EC, 0xFFE8C9A6, 0),
        FurnitureCatalogItem("wardrobe_ribbon", "Ribbon Wardrobe", FurnitureCategory.WARDROBES, FurnitureMeshType.WARDROBE_RIBBON, 0xFFF8E6F0, 0xFFD9A648, 0),
        FurnitureCatalogItem("mirror_vanity", "Star Vanity Mirror", FurnitureCategory.MIRRORS, FurnitureMeshType.MIRROR_VANITY, 0xFFFFE8F2, 0xFFDFF2FF, 0),
        FurnitureCatalogItem("lamp_floor", "Pearl Floor Lamp", FurnitureCategory.LAMPS, FurnitureMeshType.LAMP_FLOOR, 0xFFFFE8B5, 0xFFD9B26F, 0),
        FurnitureCatalogItem("lamp_cloud", "Moon Glow Lamp", FurnitureCategory.LAMPS, FurnitureMeshType.LAMP_CLOUD, 0xFFFFF2C2, 0xFFC9B8F2, 45),
        FurnitureCatalogItem("rug_heart", "Heart Plush Rug", FurnitureCategory.RUGS, FurnitureMeshType.RUG_HEART, 0xFFF7B8CF, 0xFFFFFFFF, 0),
        FurnitureCatalogItem("rug_round", "Fluffy Round Rug", FurnitureCategory.RUGS, FurnitureMeshType.RUG_ROUND, 0xFFD9C9F7, 0xFFFFF5FA, 35),
        FurnitureCatalogItem("toy_blocks", "ABC Toy Blocks", FurnitureCategory.TOYS, FurnitureMeshType.TOY_BLOCKS, 0xFFFFC9A6, 0xFFA6E0C8, 0),
        FurnitureCatalogItem("toy_horse", "Rocking Pony", FurnitureCategory.TOYS, FurnitureMeshType.TOY_HORSE, 0xFFEBC8A6, 0xFFF29AB8, 75),
        FurnitureCatalogItem("curtain_drape", "Silk Curtains", FurnitureCategory.CURTAINS, FurnitureMeshType.CURTAIN_DRAPE, 0xFFF7C2D6, 0xFFFFE3EE, 0),
        FurnitureCatalogItem("decor_plant", "Potted Monstera", FurnitureCategory.DECOR, FurnitureMeshType.DECOR_PLANT, 0xFF83C79E, 0xFFF4D0C2, 0),
        FurnitureCatalogItem("decor_balloons", "Pastel Balloons", FurnitureCategory.DECOR, FurnitureMeshType.DECOR_BALLOONS, 0xFFF7B2CC, 0xFFC5B1EC, 40),
        FurnitureCatalogItem("decor_bookshelf", "Cozy Bookshelf", FurnitureCategory.DECOR, FurnitureMeshType.DECOR_BOOKSHELF, 0xFFEBCFA8, 0xFFF2A6C4, 50)
    )

    private val mapById = furniture.associateBy { it.id }

    fun byId(id: String): FurnitureCatalogItem? = mapById[id]

    fun starterLayout(): List<PlacedFurniture> = listOf(
        PlacedFurniture(1, RoomType.BEDROOM, "bed_cozy", -0.85f, -0.72f, 0f),
        PlacedFurniture(2, RoomType.BEDROOM, "rug_heart", 0.0f, 0.25f, 0f),
        PlacedFurniture(3, RoomType.BEDROOM, "wardrobe_ribbon", 0.95f, -0.95f, -90f),
        PlacedFurniture(4, RoomType.BEDROOM, "lamp_floor", -1.15f, 0.15f, 0f),
        PlacedFurniture(5, RoomType.BEDROOM, "decor_plant", 1.15f, 0.72f, 0f),
        PlacedFurniture(6, RoomType.LIVING, "sofa_pastel", -0.15f, -0.85f, 0f),
        PlacedFurniture(7, RoomType.LIVING, "table_tea", 0.0f, 0.05f, 0f),
        PlacedFurniture(8, RoomType.LIVING, "rug_round", 0.0f, 0.05f, 0f),
        PlacedFurniture(9, RoomType.LIVING, "lamp_cloud", 1.05f, -0.8f, 0f),
        PlacedFurniture(10, RoomType.KITCHEN, "table_tea", 0.0f, -0.1f, 0f),
        PlacedFurniture(11, RoomType.KITCHEN, "chair_cushion", -0.72f, -0.1f, 90f),
        PlacedFurniture(12, RoomType.KITCHEN, "chair_cushion", 0.72f, -0.1f, -90f),
        PlacedFurniture(13, RoomType.KITCHEN, "decor_plant", -1.05f, -0.95f, 0f)
    )
}
