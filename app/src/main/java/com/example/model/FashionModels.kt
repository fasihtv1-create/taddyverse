package com.example.model

enum class ClothingCategory(val label: String, val slot: ClothingSlot) {
    DRESSES("Dresses", ClothingSlot.FULL_BODY),
    SHIRTS("Shirts", ClothingSlot.TOP),
    HOODIES("Hoodies", ClothingSlot.TOP),
    JACKETS("Jackets", ClothingSlot.OUTER),
    SKIRTS("Skirts", ClothingSlot.BOTTOM),
    TROUSERS("Trousers", ClothingSlot.BOTTOM),
    SHORTS("Shorts", ClothingSlot.BOTTOM),
    PAJAMAS("Pajamas", ClothingSlot.FULL_BODY),
    WINTER("Winter", ClothingSlot.OUTER),
    PARTY("Party", ClothingSlot.FULL_BODY),
    SHOES("Shoes", ClothingSlot.FEET),
    SLIPPERS("Slippers", ClothingSlot.FEET),
    SOCKS("Socks", ClothingSlot.SOCKS),
    HATS("Hats", ClothingSlot.HEAD),
    BOWS("Bows", ClothingSlot.HAIR),
    GLASSES("Glasses", ClothingSlot.FACE),
    NECKLACES("Necklaces", ClothingSlot.NECK),
    BAGS("Bags", ClothingSlot.BAG),
    HAIR_ACCESSORIES("Hair", ClothingSlot.HAIR)
}

enum class ClothingSlot {
    FULL_BODY, TOP, OUTER, BOTTOM, SOCKS, FEET, HEAD, HAIR, FACE, NECK, BAG
}

enum class GarmentMeshType {
    DRESS_FLARED,
    DRESS_TUTU,
    DRESS_PINAFORE,
    PAJAMA_ONESIE,
    SHIRT_TEE,
    SHIRT_SWEATER,
    HOODIE,
    JACKET_DENIM,
    JACKET_VARSITY,
    WINTER_COAT,
    WINTER_SCARF_SET,
    SKIRT_PLEATED,
    SKIRT_RUFFLE,
    TROUSERS,
    SHORTS,
    SHOES_SNEAKER,
    SHOES_MARY_JANE,
    SHOES_BOOTS,
    SLIPPERS_BUNNY,
    SOCKS_STRIPED,
    HAT_BERET,
    HAT_BEANIE,
    HAT_TOP_HAT,
    HAT_SUN,
    HAT_CROWN,
    HAT_WITCH,
    BOW_EAR,
    HAIR_FLOWER,
    HAIR_TIARA,
    HAIR_CLIPS,
    HAIR_BUNNY_BAND,
    GLASSES_ROUND,
    GLASSES_HEART,
    GLASSES_SUNNIES,
    NECKLACE_PEARL,
    NECKLACE_HEART,
    NECKLACE_BOWTIE,
    BAG_BACKPACK,
    BAG_CROSSBODY,
    BAG_TOTE
}

enum class FashionTheme(val label: String, val description: String) {
    COZY("Cozy", "Soft, warm, snuggly vibes"),
    PRINCESS("Princess", "Sparkles, bows, pastel gowns"),
    STREET("Street", "Cool hoodies, caps & sneakers"),
    PARTY("Party", "Glam dresses, glitter & tiaras"),
    GARDEN("Garden", "Flowers, sun hats & light pastels"),
    WINTER("Winter", "Coats, scarves, beanies & boots"),
    PAJAMA("Sleepover", "Cute PJs & fluffy slippers")
}

data class ClothingItem(
    val id: String,
    val name: String,
    val category: ClothingCategory,
    val meshType: GarmentMeshType,
    val defaultColorHex: Long,
    val accentColorHex: Long = 0xFFFFFFFF,
    val price: Int = 0,
    val supportsTint: Boolean = true,
    val themes: Set<FashionTheme> = emptySet(),
    val styleScore: Int = 15
)

data class OutfitLoadout(
    val itemsBySlot: Map<ClothingSlot, String> = emptyMap(),
    val colorsBySlot: Map<ClothingSlot, Long> = emptyMap()
) {
    fun equip(item: ClothingItem, colorHex: Long = item.defaultColorHex): OutfitLoadout {
        val nextItems = itemsBySlot.toMutableMap()
        val nextColors = colorsBySlot.toMutableMap()
        // Wearing a full-body outfit replaces separate top/bottom
        if (item.category.slot == ClothingSlot.FULL_BODY) {
            nextItems.remove(ClothingSlot.TOP)
            nextItems.remove(ClothingSlot.BOTTOM)
            nextColors.remove(ClothingSlot.TOP)
            nextColors.remove(ClothingSlot.BOTTOM)
        } else if (item.category.slot == ClothingSlot.TOP || item.category.slot == ClothingSlot.BOTTOM) {
            nextItems.remove(ClothingSlot.FULL_BODY)
            nextColors.remove(ClothingSlot.FULL_BODY)
        }
        nextItems[item.category.slot] = item.id
        nextColors[item.category.slot] = colorHex
        return OutfitLoadout(nextItems, nextColors)
    }

    fun removeSlot(slot: ClothingSlot): OutfitLoadout {
        val nextItems = itemsBySlot.toMutableMap().apply { remove(slot) }
        val nextColors = colorsBySlot.toMutableMap().apply { remove(slot) }
        return OutfitLoadout(nextItems, nextColors)
    }

    fun tintSlot(slot: ClothingSlot, colorHex: Long): OutfitLoadout {
        if (!itemsBySlot.containsKey(slot)) return this
        val nextColors = colorsBySlot.toMutableMap().apply { put(slot, colorHex) }
        return OutfitLoadout(itemsBySlot, nextColors)
    }

    fun scoreForTheme(theme: FashionTheme): Int {
        var score = 20
        itemsBySlot.values.forEach { itemId ->
            val item = FashionCatalog.byId(itemId) ?: return@forEach
            score += if (theme in item.themes) item.styleScore * 2 else item.styleScore / 2
        }
        return score.coerceIn(10, 100)
    }
}

data class SavedOutfit(
    val id: Long = 0,
    val name: String,
    val loadout: OutfitLoadout,
    val createdAt: Long = System.currentTimeMillis()
)

object FashionCatalog {
    val tintPalette: List<Long> = listOf(
        0xFFF4A8C4, // Pastel Pink
        0xFFC5B1EC, // Lavender
        0xFFFFE0A3, // Butter Cream
        0xFFA8E0C8, // Mint
        0xFFA6CEF7, // Sky Blue
        0xFFFFC1A6, // Peach
        0xFFFFFFFF, // Pure White
        0xFFE86A9C, // Berry Rose
        0xFF8C62C9, // Royal Purple
        0xFF6B8FD4, // Denim Blue
        0xFF4C4452, // Charcoal
        0xFFBC7B56  // Warm Caramel
    )

    val items: List<ClothingItem> = listOf(
        // DRESSES
        ClothingItem("dress_petal", "Petal Dress", ClothingCategory.DRESSES, GarmentMeshType.DRESS_FLARED, 0xFFF7B2CC, 0xFFFFFFFF, 0, true, setOf(FashionTheme.PRINCESS, FashionTheme.GARDEN), 20),
        ClothingItem("dress_lavender", "Lavender Pinafore", ClothingCategory.DRESSES, GarmentMeshType.DRESS_PINAFORE, 0xFFC5B1EC, 0xFFFFF4DC, 40, true, setOf(FashionTheme.GARDEN, FashionTheme.COZY), 22),
        ClothingItem("dress_butter", "Daisy Sundress", ClothingCategory.DRESSES, GarmentMeshType.DRESS_FLARED, 0xFFFFE39E, 0xFFFFFFFF, 60, true, setOf(FashionTheme.GARDEN, FashionTheme.PRINCESS), 22),
        ClothingItem("dress_rose_gown", "Rose Velvet Gown", ClothingCategory.DRESSES, GarmentMeshType.DRESS_TUTU, 0xFFE86A9C, 0xFFFFD8E8, 110, true, setOf(FashionTheme.PRINCESS, FashionTheme.PARTY), 28),

        // SHIRTS
        ClothingItem("shirt_cream_tee", "Cozy Cloud Tee", ClothingCategory.SHIRTS, GarmentMeshType.SHIRT_TEE, 0xFFFFF6EB, 0xFFF4A8C4, 0, true, setOf(FashionTheme.COZY, FashionTheme.STREET), 15),
        ClothingItem("shirt_mint_knit", "Mint Cable Sweater", ClothingCategory.SHIRTS, GarmentMeshType.SHIRT_SWEATER, 0xFFAEE0C9, 0xFFFFFFFF, 45, true, setOf(FashionTheme.COZY, FashionTheme.WINTER), 18),
        ClothingItem("shirt_blush_tee", "Heart Knit Top", ClothingCategory.SHIRTS, GarmentMeshType.SHIRT_TEE, 0xFFF7B8CF, 0xFFE86A9C, 35, true, setOf(FashionTheme.GARDEN, FashionTheme.COZY), 17),

        // HOODIES
        ClothingItem("hoodie_lilac", "Lilac Pop Hoodie", ClothingCategory.HOODIES, GarmentMeshType.HOODIE, 0xFFC7B2F0, 0xFFFFFFFF, 0, true, setOf(FashionTheme.STREET, FashionTheme.COZY), 20),
        ClothingItem("hoodie_sky", "Cloud Sky Hoodie", ClothingCategory.HOODIES, GarmentMeshType.HOODIE, 0xFFA5CBF5, 0xFFFFF3CC, 55, true, setOf(FashionTheme.STREET, FashionTheme.COZY), 20),
        ClothingItem("hoodie_peach", "Peach Puff Hoodie", ClothingCategory.HOODIES, GarmentMeshType.HOODIE, 0xFFFFBFA6, 0xFFFFFFFF, 55, true, setOf(FashionTheme.STREET, FashionTheme.COZY), 20),

        // JACKETS
        ClothingItem("jacket_denim", "Pastel Denim Jacket", ClothingCategory.JACKETS, GarmentMeshType.JACKET_DENIM, 0xFF8AAEDB, 0xFFEFF6FF, 70, true, setOf(FashionTheme.STREET, FashionTheme.GARDEN), 22),
        ClothingItem("jacket_varsity", "Varsity Star Jacket", ClothingCategory.JACKETS, GarmentMeshType.JACKET_VARSITY, 0xFFE58DB0, 0xFFFFF9F2, 95, true, setOf(FashionTheme.STREET, FashionTheme.PARTY), 24),

        // SKIRTS
        ClothingItem("skirt_pleat", "Pleated Ribbon Skirt", ClothingCategory.SKIRTS, GarmentMeshType.SKIRT_PLEATED, 0xFFF5A9C6, 0xFFFFFFFF, 0, true, setOf(FashionTheme.PRINCESS, FashionTheme.GARDEN), 16),
        ClothingItem("skirt_ruffle", "Cream Ruffle Skirt", ClothingCategory.SKIRTS, GarmentMeshType.SKIRT_RUFFLE, 0xFFFFF3DE, 0xFFE8A4C4, 50, true, setOf(FashionTheme.PRINCESS, FashionTheme.PARTY), 18),
        ClothingItem("skirt_lilac", "Dream Tulle Skirt", ClothingCategory.SKIRTS, GarmentMeshType.SKIRT_RUFFLE, 0xFFCDB9F5, 0xFFFFFFFF, 65, true, setOf(FashionTheme.PRINCESS, FashionTheme.PARTY), 20),

        // TROUSERS
        ClothingItem("trousers_denim", "Comfy Jeans", ClothingCategory.TROUSERS, GarmentMeshType.TROUSERS, 0xFF7B9FD1, 0xFFFFFFFF, 0, true, setOf(FashionTheme.STREET, FashionTheme.COZY), 16),
        ClothingItem("trousers_cream", "Oat Corduroys", ClothingCategory.TROUSERS, GarmentMeshType.TROUSERS, 0xFFE8D5B9, 0xFFFFFFFF, 45, true, setOf(FashionTheme.COZY, FashionTheme.WINTER), 17),

        // SHORTS
        ClothingItem("shorts_sky", "Picnic Denim Shorts", ClothingCategory.SHORTS, GarmentMeshType.SHORTS, 0xFF9AC0EB, 0xFFFFFFFF, 0, true, setOf(FashionTheme.GARDEN, FashionTheme.STREET), 14),
        ClothingItem("shorts_berry", "Berry Bloom Shorts", ClothingCategory.SHORTS, GarmentMeshType.SHORTS, 0xFFF29AB8, 0xFFFFF2F7, 35, true, setOf(FashionTheme.GARDEN, FashionTheme.COZY), 15),

        // PAJAMAS
        ClothingItem("pj_stars", "Starry Night PJs", ClothingCategory.PAJAMAS, GarmentMeshType.PAJAMA_ONESIE, 0xFFB8C4F2, 0xFFFFE7A3, 0, true, setOf(FashionTheme.PAJAMA, FashionTheme.COZY), 22),
        ClothingItem("pj_bunny", "Bunny Cloud Onesie", ClothingCategory.PAJAMAS, GarmentMeshType.PAJAMA_ONESIE, 0xFFFFDAE8, 0xFFFFFFFF, 65, true, setOf(FashionTheme.PAJAMA, FashionTheme.COZY), 25),
        ClothingItem("pj_mint", "Mint Moon Onesie", ClothingCategory.PAJAMAS, GarmentMeshType.PAJAMA_ONESIE, 0xFFB5E6D6, 0xFFFFF1A8, 65, true, setOf(FashionTheme.PAJAMA, FashionTheme.COZY), 25),

        // WINTER
        ClothingItem("winter_coat", "Cocoa Puff Coat", ClothingCategory.WINTER, GarmentMeshType.WINTER_COAT, 0xFFD9B193, 0xFFFFF8F2, 85, true, setOf(FashionTheme.WINTER, FashionTheme.COZY), 26),
        ClothingItem("winter_scarf", "Berry Scarf Set", ClothingCategory.WINTER, GarmentMeshType.WINTER_SCARF_SET, 0xFFE5789D, 0xFFFFE8F0, 50, true, setOf(FashionTheme.WINTER, FashionTheme.COZY), 22),
        ClothingItem("winter_snow", "Snowflake Parka", ClothingCategory.WINTER, GarmentMeshType.WINTER_COAT, 0xFFD6E6FA, 0xFFFFFFFF, 120, true, setOf(FashionTheme.WINTER), 28),

        // PARTY
        ClothingItem("party_tutu", "Sparkle Star Tutu", ClothingCategory.PARTY, GarmentMeshType.DRESS_TUTU, 0xFFD5A8F7, 0xFFFFE599, 90, true, setOf(FashionTheme.PARTY, FashionTheme.PRINCESS), 28),
        ClothingItem("party_golden", "Golden Gala Dress", ClothingCategory.PARTY, GarmentMeshType.DRESS_TUTU, 0xFFFFDC96, 0xFFFFFFFF, 140, true, setOf(FashionTheme.PARTY, FashionTheme.PRINCESS), 32),

        // SHOES
        ClothingItem("shoes_mary", "Ribbon Mary Janes", ClothingCategory.SHOES, GarmentMeshType.SHOES_MARY_JANE, 0xFFE87EA4, 0xFFFFFFFF, 0, true, setOf(FashionTheme.PRINCESS, FashionTheme.PARTY, FashionTheme.GARDEN), 14),
        ClothingItem("shoes_sneaker", "Cloud Sneakers", ClothingCategory.SHOES, GarmentMeshType.SHOES_SNEAKER, 0xFFFFFFFF, 0xFFA5CBF5, 35, true, setOf(FashionTheme.STREET, FashionTheme.COZY), 15),
        ClothingItem("shoes_boots", "Snuggle Boots", ClothingCategory.SHOES, GarmentMeshType.SHOES_BOOTS, 0xFFBA8462, 0xFFFFF5E8, 60, true, setOf(FashionTheme.WINTER, FashionTheme.COZY), 16),

        // SLIPPERS
        ClothingItem("slippers_bunny", "Fluffy Bunny Slippers", ClothingCategory.SLIPPERS, GarmentMeshType.SLIPPERS_BUNNY, 0xFFFFDCE8, 0xFFFFFFFF, 0, true, setOf(FashionTheme.PAJAMA, FashionTheme.COZY), 16),
        ClothingItem("slippers_lilac", "Cloud Puff Slippers", ClothingCategory.SLIPPERS, GarmentMeshType.SLIPPERS_BUNNY, 0xFFD7C4F5, 0xFFFFFFFF, 45, true, setOf(FashionTheme.PAJAMA, FashionTheme.COZY), 16),

        // SOCKS
        ClothingItem("socks_cream", "Striped Cozy Socks", ClothingCategory.SOCKS, GarmentMeshType.SOCKS_STRIPED, 0xFFFFFFFF, 0xFFF4A8C4, 0, true, setOf(FashionTheme.COZY, FashionTheme.PAJAMA, FashionTheme.GARDEN), 10),
        ClothingItem("socks_lavender", "Lilac Lace Socks", ClothingCategory.SOCKS, GarmentMeshType.SOCKS_STRIPED, 0xFFDCCDF7, 0xFFFFFFFF, 30, true, setOf(FashionTheme.PRINCESS, FashionTheme.GARDEN), 12),

        // HATS
        ClothingItem("hat_beret", "Strawberry Beret", ClothingCategory.HATS, GarmentMeshType.HAT_BERET, 0xFFEC7EA6, 0xFFFFE0EC, 0, true, setOf(FashionTheme.STREET, FashionTheme.PRINCESS), 18),
        ClothingItem("hat_beanie", "Pom-Pom Beanie", ClothingCategory.HATS, GarmentMeshType.HAT_BEANIE, 0xFFC5B1EC, 0xFFFFFFFF, 40, true, setOf(FashionTheme.WINTER, FashionTheme.STREET, FashionTheme.COZY), 18),
        ClothingItem("hat_sun", "Garden Sun Hat", ClothingCategory.HATS, GarmentMeshType.HAT_SUN, 0xFFF5DEB3, 0xFFF29AB8, 55, true, setOf(FashionTheme.GARDEN), 20),
        ClothingItem("hat_crown", "Royal Star Crown", ClothingCategory.HATS, GarmentMeshType.HAT_CROWN, 0xFFFFD666, 0xFFF5A3C7, 130, true, setOf(FashionTheme.PRINCESS, FashionTheme.PARTY), 26),
        ClothingItem("hat_top", "Velvet Top Hat", ClothingCategory.HATS, GarmentMeshType.HAT_TOP_HAT, 0xFF5D4B7A, 0xFFF5B8D0, 95, true, setOf(FashionTheme.PARTY, FashionTheme.STREET), 22),

        // BOWS
        ClothingItem("bow_lavender", "Satin Ear Bow", ClothingCategory.BOWS, GarmentMeshType.BOW_EAR, 0xFFC6AFF2, 0xFFE8DBFF, 0, true, setOf(FashionTheme.PRINCESS, FashionTheme.GARDEN, FashionTheme.COZY), 15),
        ClothingItem("bow_pink", "Blush Ribbon Bow", ClothingCategory.BOWS, GarmentMeshType.BOW_EAR, 0xFFF58FB8, 0xFFFFE3EE, 25, true, setOf(FashionTheme.PRINCESS, FashionTheme.PARTY), 16),
        ClothingItem("bow_gold", "Golden Silk Bow", ClothingCategory.BOWS, GarmentMeshType.BOW_EAR, 0xFFFFCE6B, 0xFFFFF5DC, 65, true, setOf(FashionTheme.PARTY, FashionTheme.PRINCESS), 18),

        // GLASSES
        ClothingItem("glasses_round", "Round Pearl Specs", ClothingCategory.GLASSES, GarmentMeshType.GLASSES_ROUND, 0xFFD9A85B, 0xFFFFFFFF, 0, true, setOf(FashionTheme.COZY, FashionTheme.STREET), 14),
        ClothingItem("glasses_heart", "Heart Pop Shades", ClothingCategory.GLASSES, GarmentMeshType.GLASSES_HEART, 0xFFF279A8, 0xFFFFD6E8, 50, true, setOf(FashionTheme.PARTY, FashionTheme.GARDEN), 18),
        ClothingItem("glasses_sunnies", "Starlight Shades", ClothingCategory.GLASSES, GarmentMeshType.GLASSES_SUNNIES, 0xFF6B5B8A, 0xFFE6D9FA, 60, true, setOf(FashionTheme.STREET, FashionTheme.PARTY), 18),

        // NECKLACES
        ClothingItem("neck_pearl", "Pearl Strand", ClothingCategory.NECKLACES, GarmentMeshType.NECKLACE_PEARL, 0xFFFFFAF2, 0xFFFFFFFF, 0, true, setOf(FashionTheme.PRINCESS, FashionTheme.PARTY), 14),
        ClothingItem("neck_heart", "Sweetheart Locket", ClothingCategory.NECKLACES, GarmentMeshType.NECKLACE_HEART, 0xFFFFC95E, 0xFFF279A8, 45, true, setOf(FashionTheme.PRINCESS, FashionTheme.GARDEN), 16),
        ClothingItem("neck_bowtie", "Dapper Bowtie", ClothingCategory.NECKLACES, GarmentMeshType.NECKLACE_BOWTIE, 0xFF8B62C9, 0xFFE8D8FF, 35, true, setOf(FashionTheme.PARTY, FashionTheme.STREET), 15),

        // BAGS
        ClothingItem("bag_backpack", "Mini Plush Backpack", ClothingCategory.BAGS, GarmentMeshType.BAG_BACKPACK, 0xFFF7B2CC, 0xFFFFF4DC, 0, true, setOf(FashionTheme.STREET, FashionTheme.COZY), 16),
        ClothingItem("bag_crossbody", "Heart Purse", ClothingCategory.BAGS, GarmentMeshType.BAG_CROSSBODY, 0xFFC5B1EC, 0xFFFFD666, 55, true, setOf(FashionTheme.PRINCESS, FashionTheme.PARTY), 18),
        ClothingItem("bag_tote", "Garden Tote Bag", ClothingCategory.BAGS, GarmentMeshType.BAG_TOTE, 0xFFFFF0D4, 0xFFAEE0C9, 45, true, setOf(FashionTheme.GARDEN, FashionTheme.COZY), 15),

        // HAIR ACCESSORIES
        ClothingItem("hair_flower", "Sakura Blossom", ClothingCategory.HAIR_ACCESSORIES, GarmentMeshType.HAIR_FLOWER, 0xFFFFB7D1, 0xFFFFE58F, 0, true, setOf(FashionTheme.GARDEN, FashionTheme.PRINCESS), 16),
        ClothingItem("hair_tiara", "Crystal Tiara", ClothingCategory.HAIR_ACCESSORIES, GarmentMeshType.HAIR_TIARA, 0xFFEAF2FF, 0xFFFFB3D9, 100, true, setOf(FashionTheme.PRINCESS, FashionTheme.PARTY), 24),
        ClothingItem("hair_clips", "Pastel Star Clips", ClothingCategory.HAIR_ACCESSORIES, GarmentMeshType.HAIR_CLIPS, 0xFFFFE082, 0xFFB8A3F5, 35, true, setOf(FashionTheme.STREET, FashionTheme.COZY), 14),
        ClothingItem("hair_bunny", "Fluffy Bunny Band", ClothingCategory.HAIR_ACCESSORIES, GarmentMeshType.HAIR_BUNNY_BAND, 0xFFFFD6E8, 0xFFFFFFFF, 70, true, setOf(FashionTheme.PAJAMA, FashionTheme.COZY), 20)
    )

    private val mapById = items.associateBy { it.id }

    fun byId(id: String): ClothingItem? = mapById[id]

    fun byCategory(category: ClothingCategory): List<ClothingItem> =
        items.filter { it.category == category }

    val starterUnlockedIds: Set<String> = items.filter { it.price == 0 }.map { it.id }.toSet()

    val defaultLoadout: OutfitLoadout = OutfitLoadout(
        itemsBySlot = mapOf(
            ClothingSlot.FULL_BODY to "dress_petal",
            ClothingSlot.HAIR to "bow_lavender",
            ClothingSlot.FEET to "shoes_mary"
        ),
        colorsBySlot = mapOf(
            ClothingSlot.FULL_BODY to 0xFFF7B2CC,
            ClothingSlot.HAIR to 0xFFC6AFF2,
            ClothingSlot.FEET to 0xFFE87EA4
        )
    )
}
