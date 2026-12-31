package com.example.data

enum class HeroAttribute(
    val id: String,
    val labelEn: String,
    val labelAr: String,
    val bonusEn: String,
    val bonusAr: String
) {
    MIGHT("might", "Might", "القوة", "+2 ATK per point", "+2 هجوم لكل نقطة"),
    GUARD("guard", "Guard", "الدفاع", "+1 DEF & Block per point", "+1 دفاع وصد لكل نقطة"),
    VITALITY("vitality", "Vitality", "الحيوية", "+10 Max HP per point", "+10 صحة قصوى لكل نقطة"),
    SPIRIT("spirit", "Spirit", "الروح", "+10 Max MP & +2 Spell", "+10 سحر و+2 قوة تعويذة");

    fun labelFor(lang: AppLanguage): String = if (lang == AppLanguage.AR) labelAr else labelEn
    fun bonusFor(lang: AppLanguage): String = if (lang == AppLanguage.AR) bonusAr else bonusEn
}

data class PerkDef(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val descEn: String,
    val descAr: String,
    val attribute: HeroAttribute,
    val requiredPoints: Int
) {
    fun titleFor(lang: AppLanguage): String = if (lang == AppLanguage.AR) titleAr else titleEn
    fun descFor(lang: AppLanguage): String = if (lang == AppLanguage.AR) descAr else descEn
    fun requirementLabel(lang: AppLanguage): String = "${attribute.labelFor(lang)} $requiredPoints"
}

object PerkCatalog {
    const val SWIFT_STRIDE = "swift_stride"
    const val WHIRLWIND_EDGE = "whirlwind_edge"
    const val IRON_COUNTER = "iron_counter"
    const val STALWART_WALL = "stalwart_wall"
    const val LIFEBLOOM = "lifebloom"
    const val ARCANE_FLOW = "arcane_flow"

    val all: List<PerkDef> = listOf(
        PerkDef(
            id = SWIFT_STRIDE,
            titleEn = "Swift Stride",
            titleAr = "الخطوة الرشيقة",
            descEn = "+12% move speed and faster dash cooldown.",
            descAr = "+12% سرعة حركة وتجدد أسرع للاندفاع.",
            attribute = HeroAttribute.MIGHT,
            requiredPoints = 2
        ),
        PerkDef(
            id = WHIRLWIND_EDGE,
            titleEn = "Whirlwind Edge",
            titleAr = "نصل الإعصار",
            descEn = "Charge spin attacks 30% faster for +25% damage.",
            descAr = "شحن الدوران أسرع بنسبة 30% وضرر أعلى +25%.",
            attribute = HeroAttribute.MIGHT,
            requiredPoints = 4
        ),
        PerkDef(
            id = IRON_COUNTER,
            titleEn = "Iron Counter",
            titleAr = "الرد الحديدي",
            descEn = "Wider Perfect Parry window and stronger knockback.",
            descAr = "نافذة صد مثالي أوسع ودفع أقوى للأعداء.",
            attribute = HeroAttribute.GUARD,
            requiredPoints = 2
        ),
        PerkDef(
            id = STALWART_WALL,
            titleEn = "Stalwart Wall",
            titleAr = "الجدار الحصين",
            descEn = "Shield blocks absorb 88% of incoming damage.",
            descAr = "الصد بالدرع يمتص 88% من الضرر القادم.",
            attribute = HeroAttribute.GUARD,
            requiredPoints = 4
        ),
        PerkDef(
            id = LIFEBLOOM,
            titleEn = "Lifebloom",
            titleAr = "زهرة الحياة",
            descEn = "Sword hits restore HP & hearts heal +25% more.",
            descAr = "ضربات السيف تستعيد صحة والقلوب تشفي +25%.",
            attribute = HeroAttribute.VITALITY,
            requiredPoints = 3
        ),
        PerkDef(
            id = ARCANE_FLOW,
            titleEn = "Arcane Flow",
            titleAr = "التدفق السحري",
            descEn = "Faster MP regen and -20% spell mana cost.",
            descAr = "تجدد سحر أسرع وتكلفة تعويذة أقل بـ20%.",
            attribute = HeroAttribute.SPIRIT,
            requiredPoints = 3
        )
    )

    fun pointsFor(progress: PlayerProgressEntity, attribute: HeroAttribute): Int = when (attribute) {
        HeroAttribute.MIGHT -> progress.mightPoints
        HeroAttribute.GUARD -> progress.guardPoints
        HeroAttribute.VITALITY -> progress.vitalityPoints
        HeroAttribute.SPIRIT -> progress.spiritPoints
    }

    fun canUnlock(progress: PlayerProgressEntity, perk: PerkDef): Boolean =
        perk.id !in progress.unlockedPerksSet() && pointsFor(progress, perk.attribute) >= perk.requiredPoints

    fun readyCount(progress: PlayerProgressEntity): Int =
        all.count { canUnlock(progress, it) }

    fun get(id: String): PerkDef? = all.firstOrNull { it.id == id }
}

data class ActivePerkModifiers(
    val moveSpeedMult: Float = 1f,
    val dashCooldownMult: Float = 1f,
    val spinChargeRateMult: Float = 1f,
    val spinDamageMult: Float = 1f,
    val parryWindowSec: Float = 0.26f,
    val parryKnockbackMult: Float = 1f,
    val blockDamageFactor: Float = 0.25f,
    val lifebloomActive: Boolean = false,
    val heartHealMult: Float = 1f,
    val mpRegenRate: Float = 2.6f,
    val spellCost: Int = 14
) {
    companion object {
        fun fromUnlocked(unlocked: Set<String>): ActivePerkModifiers {
            val swift = PerkCatalog.SWIFT_STRIDE in unlocked
            val whirl = PerkCatalog.WHIRLWIND_EDGE in unlocked
            val counter = PerkCatalog.IRON_COUNTER in unlocked
            val wall = PerkCatalog.STALWART_WALL in unlocked
            val bloom = PerkCatalog.LIFEBLOOM in unlocked
            val flow = PerkCatalog.ARCANE_FLOW in unlocked
            return ActivePerkModifiers(
                moveSpeedMult = if (swift) 1.12f else 1f,
                dashCooldownMult = if (swift) 0.78f else 1f,
                spinChargeRateMult = if (whirl) 1.32f else 1f,
                spinDamageMult = if (whirl) 1.25f else 1f,
                parryWindowSec = if (counter) 0.36f else 0.26f,
                parryKnockbackMult = if (counter) 1.45f else 1f,
                blockDamageFactor = if (wall) 0.12f else 0.25f,
                lifebloomActive = bloom,
                heartHealMult = if (bloom) 1.25f else 1f,
                mpRegenRate = if (flow) 4.4f else 2.6f,
                spellCost = if (flow) 11 else 14
            )
        }
    }
}
