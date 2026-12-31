package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.Facing
import com.example.data.ZoneId

enum class AppScreen {
    TITLE,
    PLAYING
}

enum class ActiveModal {
    NONE,
    INVENTORY,
    HERO,
    SHOP,
    QUESTS,
    PAUSE,
    DEFEAT,
    VICTORY
}

enum class HeroPose {
    IDLE,
    WALK,
    ATTACK,
    SPIN,
    BLOCK,
    CAST,
    DASH,
    HURT
}

enum class EmoteKind {
    ALERT,
    CONFUSED,
    STUNNED,
    ANGRY,
    HAPPY,
    SPARKLE
}

enum class WeaponStyle {
    STEEL,
    EMERALD,
    SUNFIRE
}

enum class TimePhase {
    DAWN,
    DAY,
    SUNSET,
    NIGHT
}

enum class WeatherKind {
    CLEAR,
    RAIN,
    LEAVES,
    FIREFLIES,
    EMBERS,
    CRYSTALS
}

enum class PropKind {
    POT,
    CRATE,
    LANTERN,
    CANDLE
}

data class PropDef(
    val id: String,
    val kind: PropKind,
    val x: Int,
    val y: Int
)

data class WorldPropEntity(
    val id: String,
    val kind: PropKind,
    val x: Int,
    val y: Int,
    var broken: Boolean = false
)

data class NpcEntity(
    val def: NpcDef,
    var x: Float,
    var y: Float,
    var facing: Facing = Facing.DOWN,
    var waypointIndex: Int = 0,
    var pauseTimer: Float = 1.2f,
    var animTime: Float = 0f,
    var isMoving: Boolean = false,
    var emote: EmoteKind? = null,
    var emoteTimer: Float = 0f,
    var emoteCooldown: Float = 6f
)

data class WeatherParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    var phase: Float = 0f,
    val color: Color = Color.White,
    val kind: WeatherKind = WeatherKind.LEAVES
)

data class WaterRipple(
    val x: Float,
    val y: Float,
    var life: Float = 0.45f,
    val maxLife: Float = 0.45f,
    val maxRadius: Float = 0.22f
)

data class StreamFish(
    var x: Float,
    var y: Float,
    val minX: Float,
    val maxX: Float,
    var dir: Float = 1f,
    var speed: Float = 0.7f,
    var phase: Float = 0f
)

data class ChimneySmoke(
    var x: Float,
    var y: Float,
    var life: Float,
    val maxLife: Float,
    val drift: Float
)

data class QuestEntry(
    val id: String,
    val title: String,
    val description: String,
    val locationLabel: String,
    val isSideQuest: Boolean,
    val isCompleted: Boolean,
    val rewardLabel: String
)

data class DialogueState(
    val speaker: String,
    val lines: List<String>,
    val page: Int = 0,
    val opensShopOnClose: Boolean = false,
    val speakerPortraitKey: String = "elder"
) {
    val currentLine: String get() = lines.getOrElse(page) { "" }
    val isLastPage: Boolean get() = page >= lines.lastIndex
}

data class InteractPrompt(
    val label: String,
    val kind: InteractKind,
    val targetId: String
)

enum class InteractKind {
    NPC, CHEST, GATE, SIGN, WELL
}

data class EnemyEntity(
    val id: String,
    val kind: EnemyKind,
    var x: Float,
    var y: Float,
    val homeX: Float,
    val homeY: Float,
    var hp: Int,
    val maxHp: Int,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var flashTimer: Float = 0f,
    var attackCooldown: Float = 0.6f,
    var telegraphTimer: Float = 0f,
    var wanderAngle: Float = 0f,
    var wanderTimer: Float = 1.5f,
    var animTime: Float = 0f,
    var squashTimer: Float = 0f,
    var emote: EmoteKind? = null,
    var emoteTimer: Float = 0f,
    var hasAlerted: Boolean = false,
    var attackPoseTimer: Float = 0f,
    var stunTimer: Float = 0f,
    var isEnraged: Boolean = false
)

enum class PickupKind { HEART, COIN, MANA }

data class PickupEntity(
    val id: Long,
    val kind: PickupKind,
    var x: Float,
    var y: Float,
    val value: Int,
    var life: Float = 18f,
    var bobPhase: Float = 0f
)

data class BombEntity(
    val id: Long,
    var x: Float,
    var y: Float,
    val startX: Float,
    val startY: Float,
    val targetX: Float,
    val targetY: Float,
    var fuse: Float = 1.35f,
    val maxFuse: Float = 1.35f,
    val damage: Int = 28,
    var arcHeight: Float = 0f,
    var spinAngle: Float = 0f
)

data class SlashArc(
    val x: Float,
    val y: Float,
    val facing: Facing,
    var timer: Float = 0.21f,
    val maxTimer: Float = 0.21f,
    val comboStep: Int = 1,
    val weaponStyle: WeaponStyle = WeaponStyle.STEEL,
    val weaponSpriteKey: String = "item_rusty_blade",
    val sweepDir: Float = 1f
)

data class Afterimage(
    val x: Float,
    val y: Float,
    val facing: Facing,
    var life: Float = 0.22f,
    val maxLife: Float = 0.22f,
    val tint: Color = Color(0xFF34D399)
)

data class ShockwaveRing(
    val x: Float,
    val y: Float,
    val startRadius: Float,
    val endRadius: Float,
    val maxStroke: Float,
    val color: Color,
    var life: Float,
    val maxLife: Float
)

data class ImpactSpark(
    val x: Float,
    val y: Float,
    val angleRad: Float,
    val size: Float,
    val color: Color,
    var life: Float = 0.16f,
    val maxLife: Float = 0.16f
)

data class DeathPuff(
    val x: Float,
    val y: Float,
    val size: Float,
    val color: Color,
    var life: Float = 0.42f,
    val maxLife: Float = 0.42f
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val size: Float,
    val color: Color,
    val isAmbient: Boolean = false
)

data class FloatingText(
    var x: Float,
    var y: Float,
    val text: String,
    val color: Color,
    var life: Float = 0.95f,
    val maxLife: Float = 0.95f,
    var vy: Float = -2.2f,
    val isCrit: Boolean = false
)

data class SpellBolt(
    val id: Long,
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val damage: Int,
    val isSunfire: Boolean = false,
    var life: Float = 1.6f,
    val trail: MutableList<Pair<Float, Float>> = mutableListOf()
)

data class HudSnapshot(
    val zoneId: ZoneId = ZoneId.VILLAGE,
    val zoneName: String = ZoneId.VILLAGE.displayName,
    val hp: Int = 90,
    val maxHp: Int = 90,
    val mp: Int = 60,
    val maxMp: Int = 60,
    val level: Int = 1,
    val xp: Int = 0,
    val xpToNext: Int = 40,
    val atk: Int = 12,
    val def: Int = 4,
    val gold: Int = 45,
    val keys: Int = 0,
    val equippedWeaponId: String? = null,
    val equippedArmorId: String? = null,
    val quickItemId: String? = null,
    val quickItemQty: Int = 0,
    val dashCooldownRatio: Float = 0f,
    val spellCooldownRatio: Float = 0f,
    val spinChargeRatio: Float = 0f,
    val isBlocking: Boolean = false,
    val timePhase: TimePhase = TimePhase.DAY,
    val comboCount: Int = 0,
    val interactPrompt: InteractPrompt? = null,
    val bossName: String? = null,
    val bossHp: Int = 0,
    val bossMaxHp: Int = 0,
    val zoneBannerText: String? = null,
    val toastMessage: String? = null,
    val fadeAlpha: Float = 0f,
    val statPoints: Int = 0,
    val readyPerksCount: Int = 0
)
