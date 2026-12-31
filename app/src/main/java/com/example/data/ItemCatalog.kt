package com.example.data

enum class ItemType(val label: String, val arabicLabel: String) {
    WEAPON("Weapons", "أسلحة"),
    ARMOR("Armor", "دروع"),
    POTION("Potions", "جرعات"),
    KEY_ITEM("Keys", "مفاتيح");

    fun labelFor(lang: AppLanguage): String = if (lang == AppLanguage.AR) arabicLabel else label
}

enum class ItemRarity(val label: String, val arabicLabel: String) {
    COMMON("Common", "عادي"),
    UNCOMMON("Uncommon", "غير شائع"),
    RARE("Rare", "نادر"),
    EPIC("Epic", "ملحمي"),
    LEGENDARY("Legendary", "أسطوري");

    fun labelFor(lang: AppLanguage): String = if (lang == AppLanguage.AR) arabicLabel else label
}

enum class ZoneId(val displayName: String, val subtitle: String, val arabicName: String) {
    VILLAGE("Oakhaven Village", "Safe Haven", "قرية أوكهافن"),
    WOODS("Whispering Woods", "Eastern Trail", "غابة الهمسات"),
    CAVERN("Sunspire Cavern", "Crystal Depths", "كهف الشمس"),
    DUNGEON("Mossback Dungeon", "Ancient Ruins", "زنزانة الطحلب");

    fun labelFor(lang: AppLanguage): String = if (lang == AppLanguage.AR) arabicName else displayName

    companion object {
        fun fromId(id: String): ZoneId =
            entries.firstOrNull { it.name == id } ?: VILLAGE
    }
}

enum class Facing(val dx: Float, val dy: Float) {
    DOWN(0f, 1f),
    UP(0f, -1f),
    LEFT(-1f, 0f),
    RIGHT(1f, 0f);

    companion object {
        fun fromName(name: String): Facing =
            entries.firstOrNull { it.name == name } ?: DOWN
    }
}

data class ItemDef(
    val id: String,
    val name: String,
    val arabicName: String = name,
    val type: ItemType,
    val rarity: ItemRarity,
    val description: String,
    val arabicDescription: String = description,
    val atkBonus: Int = 0,
    val defBonus: Int = 0,
    val maxHpBonus: Int = 0,
    val healAmount: Int = 0,
    val fullHeal: Boolean = false,
    val manaAmount: Int = 0,
    val bombDamage: Int = 0,
    val buyPrice: Int = 0,
    val sellPrice: Int = 0,
    val stackable: Boolean = false,
    val maxStack: Int = 99,
    val consumable: Boolean = false,
    val spriteKey: String
) {
    fun nameFor(lang: AppLanguage): String = if (lang == AppLanguage.AR) arabicName else name
    fun descriptionFor(lang: AppLanguage): String = if (lang == AppLanguage.AR) arabicDescription else description
}

object ItemCatalog {
    const val RUSTY_BLADE = "rusty_blade"
    const val IRON_SWORD = "iron_sword"
    const val EMERALD_BLADE = "emerald_blade"
    const val SUNFIRE_BLADE = "sunfire_blade"

    const val TRAVELER_TUNIC = "traveler_tunic"
    const val LEATHER_MAIL = "leather_mail"
    const val FOREST_PLATE = "forest_plate"

    const val RED_POTION = "red_potion"
    const val HEART_ELIXIR = "heart_elixir"
    const val MANA_POTION = "mana_potion"
    const val EMERALD_BOMB = "emerald_bomb"

    const val DUNGEON_KEY = "dungeon_key"
    const val OLD_COMPASS = "old_compass"
    const val SUNSPIRE_SHARD = "sunspire_shard"
    const val EMERALD_RELIC = "emerald_relic"

    val all: Map<String, ItemDef> = listOf(
        ItemDef(
            id = RUSTY_BLADE,
            name = "Rusty Blade",
            arabicName = "نصل صدئ",
            type = ItemType.WEAPON,
            rarity = ItemRarity.COMMON,
            description = "A worn village short sword. Reliable against slimes and brush.",
            arabicDescription = "سيف قصير قديم من القرية، فعّال ضد الهلام والأعشاب.",
            atkBonus = 4,
            buyPrice = 20,
            sellPrice = 8,
            spriteKey = "item_rusty_blade"
        ),
        ItemDef(
            id = IRON_SWORD,
            name = "Iron Broadsword",
            arabicName = "سيف حديدي",
            type = ItemType.WEAPON,
            rarity = ItemRarity.UNCOMMON,
            description = "Forged by Oakhaven's smith. Cuts cleanly through goblin armor.",
            arabicDescription = "سيف صُنع لدى حدّادة القرية، يقطع دروع الغوبلن بسهولة.",
            atkBonus = 9,
            buyPrice = 75,
            sellPrice = 30,
            spriteKey = "item_iron_sword"
        ),
        ItemDef(
            id = EMERALD_BLADE,
            name = "Emerald Blade",
            arabicName = "نصل الزمرد",
            type = ItemType.WEAPON,
            rarity = ItemRarity.EPIC,
            description = "An ancient relic edge pulsing with verdant dungeon magic.",
            arabicDescription = "سلاح أثري ينبض بسحر الزمرد الأخضر العميق.",
            atkBonus = 17,
            maxHpBonus = 10,
            buyPrice = 180,
            sellPrice = 85,
            spriteKey = "item_emerald_blade"
        ),
        ItemDef(
            id = TRAVELER_TUNIC,
            name = "Traveler Tunic",
            arabicName = "رداء المسافر",
            type = ItemType.ARMOR,
            rarity = ItemRarity.COMMON,
            description = "Light woven forest cloak stitched for long trail journeys.",
            arabicDescription = "عباءة خفيفة منسوجة للرحلات الطويلة في الغابات.",
            defBonus = 2,
            buyPrice = 20,
            sellPrice = 8,
            spriteKey = "item_traveler_tunic"
        ),
        ItemDef(
            id = LEATHER_MAIL,
            name = "Leather Mail",
            arabicName = "درع جلدي",
            type = ItemType.ARMOR,
            rarity = ItemRarity.UNCOMMON,
            description = "Hardened boar-hide vest studded with brass rivets.",
            arabicDescription = "سترة جلدية متينة مرصّعة بمسامير نحاسية.",
            defBonus = 6,
            maxHpBonus = 12,
            buyPrice = 70,
            sellPrice = 28,
            spriteKey = "item_leather_mail"
        ),
        ItemDef(
            id = FOREST_PLATE,
            name = "Forest Plate",
            arabicName = "درع الغابة",
            type = ItemType.ARMOR,
            rarity = ItemRarity.RARE,
            description = "Runed moss-iron breastplate that blunts heavy golem blows.",
            arabicDescription = "درع حديدي منقوش بالطحلب يصد ضربات الحارس الحجري القوية.",
            defBonus = 12,
            maxHpBonus = 25,
            buyPrice = 165,
            sellPrice = 75,
            spriteKey = "item_forest_plate"
        ),
        ItemDef(
            id = RED_POTION,
            name = "Red Potion",
            arabicName = "جرعة حمراء",
            type = ItemType.POTION,
            rarity = ItemRarity.COMMON,
            description = "Sweet berry brew that restores 40 HP immediately.",
            arabicDescription = "شراب توت لذيذ يستعيد 40 نقطة صحة فورًا.",
            healAmount = 40,
            buyPrice = 18,
            sellPrice = 7,
            stackable = true,
            maxStack = 20,
            consumable = true,
            spriteKey = "item_red_potion"
        ),
        ItemDef(
            id = HEART_ELIXIR,
            name = "Heart Elixir",
            arabicName = "إكسير القلب",
            type = ItemType.POTION,
            rarity = ItemRarity.RARE,
            description = "Luminous crimson draught that fully restores all HP.",
            arabicDescription = "إكسير قرمزي متوهج يستعيد كامل نقاط الصحة.",
            fullHeal = true,
            buyPrice = 50,
            sellPrice = 20,
            stackable = true,
            maxStack = 10,
            consumable = true,
            spriteKey = "item_heart_elixir"
        ),
        ItemDef(
            id = EMERALD_BOMB,
            name = "Emerald Bomb",
            arabicName = "قنبلة الزمرد",
            type = ItemType.POTION,
            rarity = ItemRarity.UNCOMMON,
            description = "Alchemical blast orb. Explodes for 28 area damage.",
            arabicDescription = "كرة سحرية تنفجر مسببة 28 ضررًا جماعيًا.",
            bombDamage = 28,
            buyPrice = 25,
            sellPrice = 10,
            stackable = true,
            maxStack = 15,
            consumable = true,
            spriteKey = "item_emerald_bomb"
        ),
        ItemDef(
            id = DUNGEON_KEY,
            name = "Dungeon Key",
            arabicName = "مفتاح الزنزانة",
            type = ItemType.KEY_ITEM,
            rarity = ItemRarity.RARE,
            description = "Heavy iron key etched with moss runes. Unlocks dungeon gates.",
            arabicDescription = "مفتاح حديدي ثقيل يفتح البوابة الحديدية في الزنزانة.",
            stackable = true,
            maxStack = 10,
            spriteKey = "item_dungeon_key"
        ),
        ItemDef(
            id = OLD_COMPASS,
            name = "Elder Compass",
            arabicName = "بوصلة الحكيم",
            type = ItemType.KEY_ITEM,
            rarity = ItemRarity.UNCOMMON,
            description = "Points north toward Mossback Dungeon beyond Whispering Woods.",
            arabicDescription = "تشير شمالًا نحو زنزانة الطحلب خلف غابة الهمسات.",
            spriteKey = "item_compass"
        ),
        ItemDef(
            id = SUNFIRE_BLADE,
            name = "Sunfire Blade",
            arabicName = "سيف لهب الشمس",
            type = ItemType.WEAPON,
            rarity = ItemRarity.LEGENDARY,
            description = "Forged from Sunspire crystals. Blasts foes with radiant arcs.",
            arabicDescription = "مسبوك من بلورات الشمس، يطلق ضربات ضوئية خارقة.",
            atkBonus = 22,
            maxHpBonus = 15,
            buyPrice = 240,
            sellPrice = 110,
            spriteKey = "item_sunfire_blade"
        ),
        ItemDef(
            id = MANA_POTION,
            name = "Azure Mana Potion",
            arabicName = "جرعة السحر الزرقاء",
            type = ItemType.POTION,
            rarity = ItemRarity.UNCOMMON,
            description = "Restores 50 MP for casting Emerald Bolts.",
            arabicDescription = "تستعيد 50 نقطة طاقة سحرية لإطلاق التعاويذ.",
            manaAmount = 50,
            buyPrice = 20,
            sellPrice = 8,
            stackable = true,
            maxStack = 20,
            consumable = true,
            spriteKey = "item_mana_potion"
        ),
        ItemDef(
            id = SUNSPIRE_SHARD,
            name = "Sunspire Shard",
            arabicName = "شظية القمة الشمسية",
            type = ItemType.KEY_ITEM,
            rarity = ItemRarity.EPIC,
            description = "Glowing crystal relic recovered from the Crystal Warden.",
            arabicDescription = "شظية بلورية متوهجة استُعيدت من حارس البلورات.",
            spriteKey = "item_sunspire_shard"
        ),
        ItemDef(
            id = EMERALD_RELIC,
            name = "Emerald Relic",
            arabicName = "أثر الزمرد",
            type = ItemType.KEY_ITEM,
            rarity = ItemRarity.LEGENDARY,
            description = "The sacred heart of the valley, reclaimed from the Ancient Golem.",
            arabicDescription = "القلب المقدس للوادي، استُعيد من الحارس الحجري القديم.",
            spriteKey = "item_emerald_relic"
        )
    ).associateBy { it.id }

    val shopItemIds: List<String> = listOf(
        RED_POTION,
        HEART_ELIXIR,
        MANA_POTION,
        EMERALD_BOMB,
        IRON_SWORD,
        LEATHER_MAIL,
        FOREST_PLATE
    )

    fun get(id: String?): ItemDef? = id?.let { all[it] }

    fun xpRequiredForLevel(level: Int): Int = 40 + (level - 1) * 35

    fun computeDerivedStats(
        level: Int,
        baseAtk: Int,
        baseDef: Int,
        baseMaxHp: Int,
        equippedWeaponId: String?,
        equippedArmorId: String?,
        mightPoints: Int = 0,
        guardPoints: Int = 0,
        vitalityPoints: Int = 0,
        spiritPoints: Int = 0,
        baseMaxMp: Int = 60
    ): DerivedStats {
        val weapon = get(equippedWeaponId)
        val armor = get(equippedArmorId)
        val atk = baseAtk + (level - 1) * 2 + (weapon?.atkBonus ?: 0) + mightPoints * 2
        val def = baseDef + (level - 1) + (armor?.defBonus ?: 0) + guardPoints
        val maxHp = baseMaxHp + (level - 1) * 10 + (weapon?.maxHpBonus ?: 0) + (armor?.maxHpBonus ?: 0) + vitalityPoints * 10
        val maxMp = baseMaxMp + spiritPoints * 10
        val spellBonus = spiritPoints * 2
        return DerivedStats(atk = atk, def = def, maxHp = maxHp, maxMp = maxMp, spellBonus = spellBonus)
    }
}

data class DerivedStats(
    val atk: Int,
    val def: Int,
    val maxHp: Int,
    val maxMp: Int = 60,
    val spellBonus: Int = 0
)
