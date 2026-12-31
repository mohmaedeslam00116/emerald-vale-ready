package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.audio.RetroSoundEngine
import com.example.data.ActivePerkModifiers
import com.example.data.Facing
import com.example.data.ItemCatalog
import com.example.data.ZoneId
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

interface GameEngineListener {
    fun onGoldGained(amount: Int)
    fun onXpGained(amount: Int)
    fun onHpChanged(newHp: Int)
    fun onChestOpened(chest: ChestDef)
    fun onGateUnlocked(gateId: String)
    fun onNpcInteracted(npc: NpcDef)
    fun onSignRead(sign: SignDef)
    fun onWellUsed()
    fun onQuickItemUsed(itemId: String, targetX: Float, targetY: Float): Boolean
    fun onBossDefeated()
    fun onWardenDefeated()
    fun onMpChanged(newMp: Int)
    fun onZoneChanged(zoneId: ZoneId, x: Float, y: Float, facing: Facing)
    fun onEnemyDefeated()
    fun onPlayerDefeated()
    fun onHapticLight()
    fun onHapticHeavy()
}

class GameEngine(
    private val sound: RetroSoundEngine,
    private val listener: GameEngineListener
) {
    // Player live state
    var zoneId: ZoneId = ZoneId.VILLAGE
        private set
    var playerX: Float = 9.5f
        private set
    var playerY: Float = 8.5f
        private set
    var facing: Facing = Facing.DOWN
        private set
    var hp: Int = 90
    var maxHp: Int = 90
    var mp: Int = 60
    var maxMp: Int = 60
    var atk: Int = 12
    var def: Int = 4
    var level: Int = 1
    var xp: Int = 0
    var xpToNext: Int = 40
    var gold: Int = 45
    var keys: Int = 0
    var equippedWeaponId: String? = ItemCatalog.RUSTY_BLADE
    var equippedArmorId: String? = ItemCatalog.TRAVELER_TUNIC
    var quickItemId: String? = ItemCatalog.RED_POTION
    var quickItemQty: Int = 0
    var statPoints: Int = 0
    var readyPerksCount: Int = 0
    var spellPowerBonus: Int = 0
    var perkMods: ActivePerkModifiers = ActivePerkModifiers()

    // World persistence mirrors
    var openedChests: Set<String> = emptySet()
    var unlockedGates: Set<String> = emptySet()
    var bossDefeated: Boolean = false
    var wardenDefeated: Boolean = false

    // Input & action timers
    var moveInputX: Float = 0f
    var moveInputY: Float = 0f
    var walkAnimTime: Float = 0f
    private var attackCooldown: Float = 0f
    private var attackAnimTimer: Float = 0f
    private var attackComboStep: Int = 0
    private var attackComboWindow: Float = 0f
    private var lungeVx: Float = 0f
    private var lungeVy: Float = 0f
    var castAnimTimer: Float = 0f
        private set
    var heroSquashTimer: Float = 0f
        private set
    var heroSquashMode: Int = 0 // 0=none, 1=attack, 2=dash, 3=hurt
        private set
    private var afterimageAccum: Float = 0f
    private var spellCooldown: Float = 0f
    private val spellMaxCooldown = 0.65f
    private val spellManaCost = 14
    private var mpRegenAccum: Float = 0f
    private var comboCount: Int = 0
    private var comboTimer: Float = 0f
    private var dashTimer: Float = 0f
    private var dashCooldown: Float = 0f
    private val dashDuration = 0.21f
    private val dashMaxCooldown = 0.95f
    private var dashDirX: Float = 0f
    private var dashDirY: Float = 1f
    private var invulnTimer: Float = 0f
    private var hitstopTimer: Float = 0f
    private var shakeTimer: Float = 0f
    private var zoneFadeTimer: Float = 0f
    private var zoneBannerTimer: Float = 0f
    private var toastTimer: Float = 0f
    private var toastMessage: String? = null
    private var ambientSpawnTimer: Float = 0f
    private var nextId: Long = 1L
    private var hudEmitAccum: Float = 0f
    private var isPaused: Boolean = false
    private var playTimeAccum: Float = 0f
    var elapsedPlaySeconds: Long = 0L

    var shakeX: Float = 0f
        private set
    var shakeY: Float = 0f
        private set
    var worldTime: Float = 0f
        private set

    // Living world & combat mastery timers
    var dayTime: Float = 0.26f // 0..1 (starts bright morning/day)
        private set
    private val dayCycleSeconds = 180f
    private var weatherCycleTimer: Float = 0f
    private var woodsRaining: Boolean = false
    private var weatherSpawnAccum: Float = 0f
    private var smokeSpawnAccum: Float = 0f

    var isAttackHeld: Boolean = false
        private set
    private var spinChargeTimer: Float = 0f
    private val spinChargeDuration = 0.65f
    private var spinReadyNotified: Boolean = false

    var isBlocking: Boolean = false
        private set
    private var parryWindowTimer: Float = 0f
    private var spinAnimTimer: Float = 0f
    private var hurtPoseTimer: Float = 0f

    // Live world collections
    val brokenBushes: MutableSet<Pair<Int, Int>> = mutableSetOf()
    val props: MutableList<WorldPropEntity> = mutableListOf()
    val npcEntities: MutableList<NpcEntity> = mutableListOf()
    val weatherParticles: MutableList<WeatherParticle> = mutableListOf()
    val waterRipples: MutableList<WaterRipple> = mutableListOf()
    val streamFish: MutableList<StreamFish> = mutableListOf()
    val chimneySmoke: MutableList<ChimneySmoke> = mutableListOf()
    val enemies: MutableList<EnemyEntity> = mutableListOf()
    val pickups: MutableList<PickupEntity> = mutableListOf()
    val bombs: MutableList<BombEntity> = mutableListOf()
    val spells: MutableList<SpellBolt> = mutableListOf()
    val slashes: MutableList<SlashArc> = mutableListOf()
    val afterimages: MutableList<Afterimage> = mutableListOf()
    val shockwaves: MutableList<ShockwaveRing> = mutableListOf()
    val impactSparks: MutableList<ImpactSpark> = mutableListOf()
    val deathPuffs: MutableList<DeathPuff> = mutableListOf()
    val particles: MutableList<Particle> = mutableListOf()
    val floatingTexts: MutableList<FloatingText> = mutableListOf()

    var currentZone: ZoneMap = WorldMaps.get(ZoneId.VILLAGE)
        private set

    fun setPaused(paused: Boolean) {
        isPaused = paused
        if (paused) {
            moveInputX = 0f
            moveInputY = 0f
        }
    }

    fun loadState(
        zone: ZoneId,
        x: Float,
        y: Float,
        facingDir: Facing,
        opened: Set<String>,
        unlocked: Set<String>,
        defeatedBossFlag: Boolean,
        defeatedWardenFlag: Boolean = false
    ) {
        openedChests = opened
        unlockedGates = unlocked
        bossDefeated = defeatedBossFlag
        wardenDefeated = defeatedWardenFlag
        enterZone(zone, x, y, facingDir, showBanner = true, notifyListener = false)
    }

    fun enterZone(
        target: ZoneId,
        x: Float,
        y: Float,
        facingDir: Facing,
        showBanner: Boolean = true,
        notifyListener: Boolean = true
    ) {
        zoneId = target
        currentZone = WorldMaps.get(target)
        sound.setMusicZone(target.name)
        playerX = x
        playerY = y
        facing = facingDir
        brokenBushes.clear()
        props.clear()
        npcEntities.clear()
        weatherParticles.clear()
        waterRipples.clear()
        streamFish.clear()
        chimneySmoke.clear()
        enemies.clear()
        pickups.clear()
        bombs.clear()
        spells.clear()
        slashes.clear()
        afterimages.clear()
        shockwaves.clear()
        impactSparks.clear()
        deathPuffs.clear()
        floatingTexts.clear()
        particles.clear()
        attackComboStep = 0
        attackComboWindow = 0f
        lungeVx = 0f
        lungeVy = 0f
        castAnimTimer = 0f
        heroSquashTimer = 0f
        heroSquashMode = 0
        isAttackHeld = false
        spinChargeTimer = 0f
        spinReadyNotified = false
        isBlocking = false
        parryWindowTimer = 0f

        currentZone.props.forEach { pd ->
            props.add(WorldPropEntity(pd.id, pd.kind, pd.x, pd.y))
        }
        currentZone.npcs.forEach { nd ->
            npcEntities.add(NpcEntity(nd, nd.x, nd.y, Facing.DOWN))
        }
        when (target) {
            ZoneId.VILLAGE -> {
                streamFish.add(StreamFish(2.8f, 11.5f, 1.4f, 6.4f, 1f, 0.7f, 0f))
                streamFish.add(StreamFish(12.2f, 11.5f, 10.6f, 16.2f, -1f, 0.85f, 2.1f))
            }
            ZoneId.WOODS -> {
                streamFish.add(StreamFish(4.5f, 4.5f, 3.3f, 7.6f, 1f, 0.8f, 1.2f))
                streamFish.add(StreamFish(13.5f, 4.5f, 11.4f, 16.5f, -1f, 0.75f, 3.4f))
            }
            else -> {}
        }

        currentZone.enemySpawns.forEach { sp ->
            if (sp.kind.isMiniBoss && wardenDefeated) return@forEach
            if (sp.kind.isBoss && !sp.kind.isMiniBoss && bossDefeated) return@forEach
            enemies.add(
                EnemyEntity(
                    id = sp.id,
                    kind = sp.kind,
                    x = sp.x,
                    y = sp.y,
                    homeX = sp.x,
                    homeY = sp.y,
                    hp = sp.kind.maxHp,
                    maxHp = sp.kind.maxHp,
                    wanderAngle = Random.nextFloat() * 6.28f
                )
            )
        }

        repeat(12) { spawnAmbientParticle(randomPos = true) }

        zoneFadeTimer = 0.35f
        if (showBanner) zoneBannerTimer = 2.4f
        if (notifyListener) listener.onZoneChanged(target, x, y, facingDir)
    }

    fun showToast(msg: String, duration: Float = 2.2f) {
        toastMessage = msg
        toastTimer = duration
    }

    fun spawnFloatingText(x: Float, y: Float, text: String, color: Color, isCrit: Boolean = false) {
        val dur = if (isCrit) 1.05f else 0.88f
        floatingTexts.add(
            FloatingText(
                x = x,
                y = y,
                text = text,
                color = color,
                life = dur,
                maxLife = dur,
                vy = if (isCrit) -3.0f else -2.2f,
                isCrit = isCrit
            )
        )
    }

    private fun currentWeaponStyle(): WeaponStyle = when (equippedWeaponId) {
        ItemCatalog.SUNFIRE_BLADE -> WeaponStyle.SUNFIRE
        ItemCatalog.EMERALD_BLADE -> WeaponStyle.EMERALD
        else -> WeaponStyle.STEEL
    }

    private fun currentWeaponSpriteKey(): String =
        ItemCatalog.get(equippedWeaponId)?.spriteKey ?: "item_rusty_blade"

    private fun spawnShockwave(
        x: Float,
        y: Float,
        startRadius: Float,
        endRadius: Float,
        maxStroke: Float,
        color: Color,
        life: Float = 0.28f
    ) {
        shockwaves.add(
            ShockwaveRing(
                x = x,
                y = y,
                startRadius = startRadius,
                endRadius = endRadius,
                maxStroke = maxStroke,
                color = color,
                life = life,
                maxLife = life
            )
        )
    }

    private fun spawnImpactSpark(
        x: Float,
        y: Float,
        angleRad: Float,
        size: Float,
        color: Color
    ) {
        impactSparks.add(
            ImpactSpark(
                x = x,
                y = y,
                angleRad = angleRad,
                size = size,
                color = color
            )
        )
    }

    fun spawnBurst(x: Float, y: Float, count: Int, color: Color, speed: Float = 2.2f) {
        repeat(count) {
            val angle = Random.nextFloat() * 6.28318f
            val mag = (0.35f + Random.nextFloat() * 0.65f) * speed
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * mag,
                    vy = sin(angle) * mag - 0.5f,
                    life = 0.35f + Random.nextFloat() * 0.25f,
                    maxLife = 0.6f,
                    size = 0.08f + Random.nextFloat() * 0.08f,
                    color = color
                )
            )
        }
    }

    fun spawnBomb(startX: Float, startY: Float, targetX: Float, targetY: Float, damage: Int) {
        bombs.add(
            BombEntity(
                id = nextId++,
                x = startX,
                y = startY,
                startX = startX,
                startY = startY,
                targetX = targetX.coerceIn(1.2f, currentZone.width - 1.2f),
                targetY = targetY.coerceIn(1.2f, currentZone.height - 1.2f),
                damage = damage
            )
        )
        sound.playDash()
    }

    fun triggerAttack() {
        if (isPaused || attackCooldown > 0f || hp <= 0) return

        // Advance 3-hit alternating combo within window
        attackComboStep = if (attackComboWindow > 0f) (attackComboStep % 3) + 1 else 1
        attackComboWindow = 0.68f
        val isFinisher = attackComboStep == 3
        val style = currentWeaponStyle()
        val spriteKey = currentWeaponSpriteKey()
        val sweepDir = if (attackComboStep == 2) -1f else 1f
        val dur = if (isFinisher) 0.28f else 0.19f

        attackCooldown = if (isFinisher) 0.38f else 0.24f
        attackAnimTimer = dur
        heroSquashTimer = 0.14f
        heroSquashMode = 1

        // Crisp forward micro-lunge along facing vector
        val lungeForce = if (isFinisher) 5.2f else 3.2f
        lungeVx = facing.dx * lungeForce
        lungeVy = facing.dy * lungeForce

        slashes.add(
            SlashArc(
                x = playerX + if (isFinisher) 0f else facing.dx * 0.42f,
                y = playerY + if (isFinisher) 0f else facing.dy * 0.42f,
                facing = facing,
                timer = dur,
                maxTimer = dur,
                comboStep = attackComboStep,
                weaponStyle = style,
                weaponSpriteKey = spriteKey,
                sweepDir = sweepDir
            )
        )

        val elemColor = when (style) {
            WeaponStyle.SUNFIRE -> Color(0xFFFFD166)
            WeaponStyle.EMERALD -> Color(0xFF34D399)
            WeaponStyle.STEEL -> Color(0xFFF7F3E8)
        }
        if (isFinisher) {
            spawnShockwave(playerX, playerY, 0.35f, 1.85f, 7f, elemColor, life = 0.30f)
            spawnBurst(playerX, playerY, 10, elemColor, 3.0f)
        } else if (style != WeaponStyle.STEEL) {
            spawnBurst(playerX + facing.dx * 0.7f, playerY + facing.dy * 0.7f, 4, elemColor, 1.9f)
        }

        sound.playSlash()
        listener.onHapticLight()

        val hitX = if (isFinisher) playerX else playerX + facing.dx * 0.90f
        val hitY = if (isFinisher) playerY else playerY + facing.dy * 0.90f
        val hitRadius = if (isFinisher) 1.48f else 0.98f
        val strikeDamage = if (isFinisher) (atk * 1.25f).toInt() else atk

        // Check destructible bushes
        val bushRadius = if (isFinisher) 1.35f else 0.55f
        val minBx = (hitX - bushRadius).toInt()
        val maxBx = (hitX + bushRadius).toInt()
        val minBy = (hitY - bushRadius).toInt()
        val maxBy = (hitY + bushRadius).toInt()
        for (ty in minBy..maxBy) {
            for (tx in minBx..maxBx) {
                if (currentZone.getTile(tx, ty) == TileType.BUSH &&
                    !brokenBushes.contains(tx to ty) &&
                    hypot(tx + 0.5f - hitX, ty + 0.5f - hitY) <= bushRadius + 0.45f
                ) {
                    brokenBushes.add(tx to ty)
                    spawnBurst(tx + 0.5f, ty + 0.5f, 10, Color(0xFF4FA84F), 2.5f)
                    sound.playHit()
                    val roll = Random.nextFloat()
                    if (roll < 0.35f) {
                        pickups.add(PickupEntity(nextId++, PickupKind.COIN, tx + 0.5f, ty + 0.5f, Random.nextInt(3, 8)))
                    } else if (roll < 0.58f) {
                        pickups.add(PickupEntity(nextId++, PickupKind.HEART, tx + 0.5f, ty + 0.5f, 18))
                    }
                }
            }
        }

        // Check breakable pots & crates
        smashPropsInRadius(hitX, hitY, hitRadius + 0.25f)

        // Check enemy hits
        val iterator = enemies.iterator()
        var hitAny = false
        while (iterator.hasNext()) {
            val e = iterator.next()
            val d = hypot(e.x - hitX, e.y - hitY)
            if (d <= hitRadius + e.kind.radius) {
                damageEnemy(e, strikeDamage, hitFromX = playerX, hitFromY = playerY, isFinisher = isFinisher)
                if (e.hp <= 0) {
                    handleEnemyDefeated(e)
                    iterator.remove()
                }
                hitAny = true
            }
        }
        if (hitAny) {
            hitstopTimer = if (isFinisher) 0.068f else 0.042f
            shakeTimer = if (isFinisher) 0.22f else 0.14f
        }
    }

    fun setAttackHeld(held: Boolean) {
        if (isPaused || hp <= 0) {
            isAttackHeld = false
            spinChargeTimer = 0f
            spinReadyNotified = false
            return
        }
        if (held) {
            if (!isAttackHeld) {
                triggerAttack()
                isAttackHeld = true
                spinChargeTimer = 0f
                spinReadyNotified = false
            }
        } else {
            if (isAttackHeld && spinChargeTimer >= spinChargeDuration) {
                triggerSpinAttack()
            }
            isAttackHeld = false
            spinChargeTimer = 0f
            spinReadyNotified = false
        }
    }

    private fun triggerSpinAttack() {
        val style = currentWeaponStyle()
        val spriteKey = currentWeaponSpriteKey()
        val elemColor = when (style) {
            WeaponStyle.SUNFIRE -> Color(0xFFFFD166)
            WeaponStyle.EMERALD -> Color(0xFF34D399)
            WeaponStyle.STEEL -> Color(0xFFFFE585)
        }
        attackCooldown = 0.42f
        attackAnimTimer = 0.36f
        spinAnimTimer = 0.38f
        heroSquashTimer = 0.18f
        heroSquashMode = 1
        slashes.add(
            SlashArc(
                x = playerX,
                y = playerY,
                facing = facing,
                timer = 0.36f,
                maxTimer = 0.36f,
                comboStep = 3,
                weaponStyle = style,
                weaponSpriteKey = spriteKey,
                sweepDir = 1f
            )
        )
        spawnShockwave(playerX, playerY, 0.3f, 2.35f, 10f, elemColor, life = 0.36f)
        spawnShockwave(playerX, playerY, 0.15f, 1.65f, 6f, Color(0xFFFFFFFF), life = 0.26f)
        spawnBurst(playerX, playerY, 20, elemColor, 3.8f)
        spawnFloatingText(playerX, playerY - 0.72f, "SPIN!", elemColor, isCrit = true)
        sound.playCrit()
        listener.onHapticHeavy()

        val spinRadius = 1.95f
        val spinDmg = (atk * 2.2f * perkMods.spinDamageMult).toInt()
        smashPropsInRadius(playerX, playerY, spinRadius)

        // Break nearby bushes
        val minBx = (playerX - spinRadius).toInt()
        val maxBx = (playerX + spinRadius).toInt()
        val minBy = (playerY - spinRadius).toInt()
        val maxBy = (playerY + spinRadius).toInt()
        for (ty in minBy..maxBy) {
            for (tx in minBx..maxBx) {
                if (currentZone.getTile(tx, ty) == TileType.BUSH &&
                    !brokenBushes.contains(tx to ty) &&
                    hypot(tx + 0.5f - playerX, ty + 0.5f - playerY) <= spinRadius + 0.35f
                ) {
                    brokenBushes.add(tx to ty)
                    spawnBurst(tx + 0.5f, ty + 0.5f, 10, Color(0xFF4FA84F), 2.5f)
                }
            }
        }

        val iterator = enemies.iterator()
        var hitAny = false
        while (iterator.hasNext()) {
            val e = iterator.next()
            if (hypot(e.x - playerX, e.y - playerY) <= spinRadius + e.kind.radius) {
                damageEnemy(e, spinDmg, playerX, playerY, isFinisher = true)
                if (e.hp <= 0) {
                    handleEnemyDefeated(e)
                    iterator.remove()
                }
                hitAny = true
            }
        }
        hitstopTimer = if (hitAny) 0.085f else 0.03f
        shakeTimer = if (hitAny) 0.28f else 0.14f
    }

    fun setBlocking(blocking: Boolean) {
        if (isPaused || hp <= 0) {
            isBlocking = false
            parryWindowTimer = 0f
            return
        }
        if (blocking && !isBlocking) {
            isBlocking = true
            parryWindowTimer = perkMods.parryWindowSec
            sound.playClick()
            spawnShockwave(playerX + facing.dx * 0.35f, playerY + facing.dy * 0.35f, 0.12f, 0.65f, 3f, Color(0xFF9EE7FF), life = 0.18f)
        } else if (!blocking) {
            isBlocking = false
        }
    }

    private fun smashPropsInRadius(cx: Float, cy: Float, radius: Float) {
        props.forEach { prop ->
            if (prop.broken || (prop.kind != PropKind.POT && prop.kind != PropKind.CRATE)) return@forEach
            val px = prop.x + 0.5f
            val py = prop.y + 0.5f
            if (hypot(px - cx, py - cy) <= radius + 0.38f) {
                prop.broken = true
                val shardColor = if (prop.kind == PropKind.POT) Color(0xFFD97848) else Color(0xFFA86E3E)
                spawnBurst(px, py, 10, shardColor, 2.7f)
                spawnBurst(px, py, 4, Color(0xFFF2DCBA), 2.1f)
                sound.playHit()
                val roll = Random.nextFloat()
                when {
                    roll < 0.50f -> pickups.add(PickupEntity(nextId++, PickupKind.COIN, px, py, Random.nextInt(4, 10)))
                    roll < 0.72f -> pickups.add(PickupEntity(nextId++, PickupKind.HEART, px, py, 18))
                    roll < 0.94f -> pickups.add(PickupEntity(nextId++, PickupKind.MANA, px, py, 16))
                }
            }
        }
    }

    fun triggerDash() {
        if (isPaused || dashCooldown > 0f || dashTimer > 0f || hp <= 0) return
        val mag = hypot(moveInputX, moveInputY)
        if (mag > 0.15f) {
            dashDirX = moveInputX / mag
            dashDirY = moveInputY / mag
        } else {
            dashDirX = facing.dx
            dashDirY = facing.dy
        }
        dashTimer = dashDuration
        dashCooldown = dashMaxCooldown * perkMods.dashCooldownMult
        afterimageAccum = 0f
        heroSquashTimer = 0.2f
        heroSquashMode = 2
        invulnTimer = maxOf(invulnTimer, 0.30f)
        afterimages.add(Afterimage(playerX, playerY, facing, tint = Color(0xFF34D399)))
        spawnShockwave(playerX, playerY + 0.1f, 0.2f, 0.95f, 4f, Color(0xFF9EF7D4), life = 0.22f)
        sound.playDash()
        listener.onHapticLight()
        spawnBurst(playerX, playerY + 0.2f, 8, Color(0xFF9EF7D4), 2.1f)
    }

    fun triggerQuickItem() {
        if (isPaused || hp <= 0) return
        val itemId = quickItemId ?: run {
            showToast("No quick item equipped")
            return
        }
        val targetX = playerX + facing.dx * 2.2f
        val targetY = playerY + facing.dy * 2.2f
        listener.onQuickItemUsed(itemId, targetX, targetY)
    }

    fun triggerInteract() {
        if (isPaused || hp <= 0) return
        val prompt = findInteractPrompt() ?: return
        when (prompt.kind) {
            InteractKind.NPC -> {
                currentZone.npcs.firstOrNull { it.id == prompt.targetId }?.let {
                    sound.playClick()
                    listener.onNpcInteracted(it)
                }
            }
            InteractKind.CHEST -> {
                val chest = currentZone.chests.firstOrNull { it.id == prompt.targetId } ?: return
                if (!openedChests.contains(chest.id)) {
                    openedChests = openedChests + chest.id
                    sound.playChest()
                    listener.onHapticHeavy()
                    spawnBurst(chest.x + 0.5f, chest.y + 0.4f, 14, Color(0xFFF4B942), 2.8f)
                    listener.onChestOpened(chest)
                }
            }
            InteractKind.GATE -> {
                if (unlockedGates.contains(prompt.targetId)) return
                if (keys > 0) {
                    val gateIds = if (prompt.targetId.startsWith("boss_gate")) {
                        listOf("boss_gate_left", "boss_gate_right")
                    } else listOf(prompt.targetId)
                    unlockedGates = unlockedGates + gateIds
                    sound.playUnlock()
                    listener.onHapticHeavy()
                    gateIds.forEach { gid ->
                        currentZone.gates.firstOrNull { it.id == gid }?.let { g ->
                            spawnBurst(g.x + 0.5f, g.y + 0.5f, 12, Color(0xFF38BDF8), 2.5f)
                        }
                    }
                    listener.onGateUnlocked(gateIds.first())
                } else {
                    sound.playClick()
                    showToast("Need a Dungeon Key!")
                }
            }
            InteractKind.SIGN -> {
                currentZone.signs.firstOrNull { it.id == prompt.targetId }?.let {
                    sound.playClick()
                    listener.onSignRead(it)
                }
            }
            InteractKind.WELL -> {
                sound.playHeal()
                listener.onHapticLight()
                spawnBurst(playerX, playerY, 14, Color(0xFF6EE7B7), 2.4f)
                spawnFloatingText(playerX, playerY - 0.6f, "FULL HP!", Color(0xFF6EE7B7))
                listener.onWellUsed()
            }
        }
    }

    fun update(rawDt: Float, onHudUpdate: (HudSnapshot) -> Unit) {
        val dt = rawDt.coerceIn(0f, 0.05f)
        worldTime += dt

        if (zoneFadeTimer > 0f) zoneFadeTimer = (zoneFadeTimer - dt).coerceAtLeast(0f)
        if (zoneBannerTimer > 0f) zoneBannerTimer = (zoneBannerTimer - dt).coerceAtLeast(0f)
        if (toastTimer > 0f) {
            toastTimer = (toastTimer - dt).coerceAtLeast(0f)
            if (toastTimer == 0f) toastMessage = null
        }

        if (isPaused) {
            emitHudIfDue(dt, force = true, onHudUpdate)
            return
        }

        playTimeAccum += dt
        if (playTimeAccum >= 1f) {
            elapsedPlaySeconds += playTimeAccum.toLong()
            playTimeAccum -= playTimeAccum.toLong()
        }

        if (shakeTimer > 0f) {
            shakeTimer = (shakeTimer - dt).coerceAtLeast(0f)
            val intensity = (shakeTimer / 0.14f) * 0.16f
            shakeX = (Random.nextFloat() * 2f - 1f) * intensity
            shakeY = (Random.nextFloat() * 2f - 1f) * intensity
        } else {
            shakeX = 0f
            shakeY = 0f
        }

        if (hitstopTimer > 0f) {
            hitstopTimer = (hitstopTimer - dt).coerceAtLeast(0f)
            return
        }

        if (attackCooldown > 0f) attackCooldown = (attackCooldown - dt).coerceAtLeast(0f)
        if (attackAnimTimer > 0f) attackAnimTimer = (attackAnimTimer - dt).coerceAtLeast(0f)
        if (attackComboWindow > 0f) {
            attackComboWindow = (attackComboWindow - dt).coerceAtLeast(0f)
            if (attackComboWindow == 0f) attackComboStep = 0
        }
        if (castAnimTimer > 0f) castAnimTimer = (castAnimTimer - dt).coerceAtLeast(0f)
        if (heroSquashTimer > 0f) heroSquashTimer = (heroSquashTimer - dt).coerceAtLeast(0f)
        if (spellCooldown > 0f) spellCooldown = (spellCooldown - dt).coerceAtLeast(0f)
        if (dashCooldown > 0f) dashCooldown = (dashCooldown - dt).coerceAtLeast(0f)
        if (invulnTimer > 0f) invulnTimer = (invulnTimer - dt).coerceAtLeast(0f)

        // Combo decay
        if (comboTimer > 0f) {
            comboTimer = (comboTimer - dt).coerceAtLeast(0f)
            if (comboTimer == 0f) comboCount = 0
        }

        // Steady MP regeneration (boosted by Arcane Flow perk)
        if (mp < maxMp) {
            mpRegenAccum += dt * perkMods.mpRegenRate
            if (mpRegenAccum >= 1f) {
                val gain = mpRegenAccum.toInt()
                mpRegenAccum -= gain
                mp = (mp + gain).coerceAtMost(maxMp)
                listener.onMpChanged(mp)
            }
        }

        // Advance outdoor day/night clock smoothly
        if (!currentZone.isIndoor) {
            dayTime = (dayTime + dt / dayCycleSeconds) % 1f
        }

        if (parryWindowTimer > 0f) parryWindowTimer = (parryWindowTimer - dt).coerceAtLeast(0f)
        if (spinAnimTimer > 0f) spinAnimTimer = (spinAnimTimer - dt).coerceAtLeast(0f)
        if (hurtPoseTimer > 0f) hurtPoseTimer = (hurtPoseTimer - dt).coerceAtLeast(0f)
        if (isAttackHeld && hp > 0) {
            spinChargeTimer = (spinChargeTimer + dt * perkMods.spinChargeRateMult).coerceAtMost(spinChargeDuration)
            if (spinChargeTimer >= spinChargeDuration && !spinReadyNotified) {
                spinReadyNotified = true
                sound.playCoin()
                spawnShockwave(playerX, playerY, 0.15f, 1.05f, 4f, Color(0xFFFFE585), life = 0.25f)
                spawnBurst(playerX, playerY, 10, Color(0xFFFFE585), 2.5f)
            }
        }

        updatePlayer(dt)
        updateNpcs(dt)
        updateEnvironmentLife(dt)
        updateWeather(dt)
        updateBombs(dt)
        updateSpells(dt)
        updateEnemies(dt)
        updatePickups(dt)
        updateSlashes(dt)
        updateVfx(dt)
        updateParticles(dt)
        updateFloatingTexts(dt)

        emitHudIfDue(dt, force = false, onHudUpdate)
    }

    fun currentTimePhase(): TimePhase = when {
        currentZone.isIndoor -> TimePhase.NIGHT
        dayTime < 0.14f -> TimePhase.DAWN
        dayTime < 0.60f -> TimePhase.DAY
        dayTime < 0.76f -> TimePhase.SUNSET
        else -> TimePhase.NIGHT
    }

    fun currentWeather(): WeatherKind = when (zoneId) {
        ZoneId.VILLAGE -> if (currentTimePhase() == TimePhase.NIGHT || currentTimePhase() == TimePhase.SUNSET) {
            WeatherKind.FIREFLIES
        } else {
            WeatherKind.LEAVES
        }
        ZoneId.WOODS -> if (woodsRaining) WeatherKind.RAIN else WeatherKind.LEAVES
        ZoneId.CAVERN -> WeatherKind.CRYSTALS
        ZoneId.DUNGEON -> WeatherKind.EMBERS
    }

    private fun updateNpcs(dt: Float) {
        npcEntities.forEach { n ->
            n.animTime += dt
            if (n.emoteTimer > 0f) {
                n.emoteTimer = (n.emoteTimer - dt).coerceAtLeast(0f)
                if (n.emoteTimer == 0f) n.emote = null
            } else {
                n.emoteCooldown -= dt
                if (n.emoteCooldown <= 0f) {
                    n.emoteCooldown = 8f + Random.nextFloat() * 8f
                    if (hypot(playerX - n.x, playerY - n.y) < 5.5f) {
                        n.emote = if (n.def.kind == NpcKind.CHILD || n.def.kind == NpcKind.HERBALIST) EmoteKind.HAPPY else EmoteKind.SPARKLE
                        n.emoteTimer = 1.6f
                    }
                }
            }
            val path = n.def.patrol
            if (path.isEmpty()) {
                n.isMoving = false
                return@forEach
            }
            if (n.pauseTimer > 0f) {
                n.pauseTimer = (n.pauseTimer - dt).coerceAtLeast(0f)
                n.isMoving = false
                return@forEach
            }
            val (tx, ty) = path[n.waypointIndex % path.size]
            val dx = tx - n.x
            val dy = ty - n.y
            val dist = hypot(dx, dy)
            if (dist < 0.12f) {
                n.waypointIndex = (n.waypointIndex + 1) % path.size
                n.pauseTimer = 1.4f + Random.nextFloat() * 1.6f
                n.isMoving = false
            } else {
                val spd = if (n.def.kind == NpcKind.CHILD) 1.55f else 1.05f
                n.x += (dx / dist) * spd * dt
                n.y += (dy / dist) * spd * dt
                n.isMoving = true
                n.facing = if (kotlin.math.abs(dx) > kotlin.math.abs(dy)) {
                    if (dx > 0f) Facing.RIGHT else Facing.LEFT
                } else {
                    if (dy > 0f) Facing.DOWN else Facing.UP
                }
            }
        }
    }

    private fun updateEnvironmentLife(dt: Float) {
        streamFish.forEach { f ->
            f.phase += dt * 4.5f
            f.x += f.dir * f.speed * dt
            if (f.x <= f.minX) {
                f.x = f.minX
                f.dir = 1f
            } else if (f.x >= f.maxX) {
                f.x = f.maxX
                f.dir = -1f
            }
        }
        if (zoneId == ZoneId.VILLAGE) {
            smokeSpawnAccum += dt
            if (smokeSpawnAccum > 0.55f) {
                smokeSpawnAccum = 0f
                val srcX = if (Random.nextBoolean()) 7.4f else 12.4f
                chimneySmoke.add(ChimneySmoke(srcX, 1.0f, 2.2f, 2.2f, 0.25f + Random.nextFloat() * 0.2f))
            }
        }
        val sit = chimneySmoke.iterator()
        while (sit.hasNext()) {
            val s = sit.next()
            s.life -= dt
            s.y -= 0.45f * dt
            s.x += s.drift * dt
            if (s.life <= 0f) sit.remove()
        }
        val rit = waterRipples.iterator()
        while (rit.hasNext()) {
            val r = rit.next()
            r.life -= dt
            if (r.life <= 0f) rit.remove()
        }
    }

    private fun updateWeather(dt: Float) {
        if (zoneId == ZoneId.WOODS) {
            weatherCycleTimer += dt
            if (weatherCycleTimer >= 28f) {
                weatherCycleTimer = 0f
                woodsRaining = !woodsRaining
            }
        }
        val kind = currentWeather()
        val spawnRate = when (kind) {
            WeatherKind.RAIN -> 0.025f
            WeatherKind.LEAVES -> 0.42f
            WeatherKind.FIREFLIES -> 0.35f
            WeatherKind.CRYSTALS -> 0.38f
            WeatherKind.EMBERS -> 0.32f
            WeatherKind.CLEAR -> 9f
        }
        weatherSpawnAccum += dt
        while (weatherSpawnAccum >= spawnRate && weatherParticles.size < 46) {
            weatherSpawnAccum -= spawnRate
            val px = Random.nextFloat() * currentZone.width
            val py = when (kind) {
                WeatherKind.RAIN -> (playerY - 5.5f + Random.nextFloat() * 2.5f).coerceIn(0f, currentZone.height.toFloat())
                else -> Random.nextFloat() * currentZone.height
            }
            when (kind) {
                WeatherKind.RAIN -> weatherParticles.add(
                    WeatherParticle(px, py, -1.8f, 9.6f, 0.72f, 0.72f, 0f, Color(0xFF9DE2FF), kind)
                )
                WeatherKind.LEAVES -> weatherParticles.add(
                    WeatherParticle(
                        px, py - 2f, -0.55f, 0.85f, 4.5f, 4.5f, Random.nextFloat() * 6.28f,
                        if (Random.nextBoolean()) Color(0xFF7CE875) else Color(0xFFFFC15E), kind
                    )
                )
                WeatherKind.FIREFLIES -> weatherParticles.add(
                    WeatherParticle(px, py, (Random.nextFloat() - 0.5f) * 0.45f, -0.25f, 3.8f, 3.8f, Random.nextFloat() * 6.28f, Color(0xFFE6FF6B), kind)
                )
                WeatherKind.CRYSTALS -> weatherParticles.add(
                    WeatherParticle(px, py, (Random.nextFloat() - 0.5f) * 0.25f, -0.35f, 3.2f, 3.2f, Random.nextFloat() * 6.28f, Color(0xFFD8B4FE), kind)
                )
                WeatherKind.EMBERS -> weatherParticles.add(
                    WeatherParticle(px, py, (Random.nextFloat() - 0.5f) * 0.3f, -0.7f, 2.8f, 2.8f, Random.nextFloat() * 6.28f, Color(0xFFFF9F1C), kind)
                )
                WeatherKind.CLEAR -> {}
            }
        }
        val wit = weatherParticles.iterator()
        while (wit.hasNext()) {
            val w = wit.next()
            w.life -= dt
            w.phase += dt * 4f
            w.x += w.vx * dt + if (w.kind == WeatherKind.LEAVES || w.kind == WeatherKind.FIREFLIES) sin(w.phase) * 0.45f * dt else 0f
            w.y += w.vy * dt
            if (w.life <= 0f) {
                if (w.kind == WeatherKind.RAIN && waterRipples.size < 18) {
                    waterRipples.add(WaterRipple(w.x, w.y))
                }
                wit.remove()
            }
        }
    }

    fun triggerSpell() {
        if (isPaused || spellCooldown > 0f || hp <= 0) return
        val cost = perkMods.spellCost
        if (mp < cost) {
            sound.playClick()
            showToast("Need $cost MP!")
            return
        }
        mp = (mp - cost).coerceAtLeast(0)
        listener.onMpChanged(mp)
        spellCooldown = spellMaxCooldown
        castAnimTimer = 0.28f
        heroSquashTimer = 0.16f
        heroSquashMode = 1

        // Subtle arcane recoil pushback
        lungeVx = -facing.dx * 2.1f
        lungeVy = -facing.dy * 2.1f

        val isSunfire = equippedWeaponId == ItemCatalog.SUNFIRE_BLADE
        val boltColor = if (isSunfire) Color(0xFFFFD166) else Color(0xFFC084FC)
        spawnShockwave(playerX, playerY, 0.25f, 1.35f, 5f, boltColor, life = 0.28f)

        val speed = 8.9f
        spells.add(
            SpellBolt(
                id = nextId++,
                x = playerX + facing.dx * 0.55f,
                y = playerY + facing.dy * 0.55f,
                vx = facing.dx * speed,
                vy = facing.dy * speed,
                damage = maxOf(18, atk + 8 + spellPowerBonus),
                isSunfire = isSunfire
            )
        )
        sound.playSpell()
        listener.onHapticLight()
        spawnBurst(playerX + facing.dx * 0.5f, playerY + facing.dy * 0.5f, 8, boltColor, 2.2f)
    }

    private fun updateSpells(dt: Float) {
        val it = spells.iterator()
        while (it.hasNext()) {
            val s = it.next()
            s.life -= dt
            s.trail.add(s.x to s.y)
            if (s.trail.size > 9) s.trail.removeAt(0)
            s.x += s.vx * dt
            s.y += s.vy * dt
            val color = if (s.isSunfire) Color(0xFFFFD166) else Color(0xFFC084FC)
            if (Random.nextFloat() < 0.55f) {
                particles.add(
                    Particle(
                        x = s.x + (Random.nextFloat() - 0.5f) * 0.16f,
                        y = s.y + (Random.nextFloat() - 0.5f) * 0.16f,
                        vx = -s.vx * 0.12f,
                        vy = -s.vy * 0.12f,
                        life = 0.22f,
                        maxLife = 0.22f,
                        size = 0.08f,
                        color = color
                    )
                )
            }
            if (s.life <= 0f || collides(s.x, s.y, 0.18f)) {
                smashPropsInRadius(s.x, s.y, 0.6f)
                spawnShockwave(s.x, s.y, 0.15f, 1.05f, 5f, color, life = 0.24f)
                spawnBurst(s.x, s.y, 9, color, 2.3f)
                it.remove()
                continue
            }
            val eIt = enemies.iterator()
            var consumed = false
            while (eIt.hasNext()) {
                val e = eIt.next()
                if (hypot(e.x - s.x, e.y - s.y) <= e.kind.radius + 0.38f) {
                    damageEnemy(e, s.damage, s.x - s.vx * 0.05f, s.y - s.vy * 0.05f)
                    if (e.hp <= 0) {
                        handleEnemyDefeated(e)
                        eIt.remove()
                    }
                    spawnShockwave(s.x, s.y, 0.18f, 1.25f, 6f, color, life = 0.24f)
                    spawnBurst(s.x, s.y, 11, color, 2.8f)
                    consumed = true
                    break
                }
            }
            if (consumed) it.remove()
        }
    }

    private fun updatePlayer(dt: Float) {
        if (hp <= 0) return
        val speed: Float
        val vx: Float
        val vy: Float
        if (dashTimer > 0f) {
            dashTimer = (dashTimer - dt).coerceAtLeast(0f)
            speed = 9.6f
            vx = dashDirX * speed
            vy = dashDirY * speed
            afterimageAccum += dt
            if (afterimageAccum >= 0.045f) {
                afterimageAccum = 0f
                afterimages.add(Afterimage(playerX, playerY, facing, tint = Color(0xFF34D399)))
            }
        } else {
            val mag = hypot(moveInputX, moveInputY)
            if (mag > 0.12f) {
                val nx = moveInputX / maxOf(1f, mag)
                val ny = moveInputY / maxOf(1f, mag)
                speed = when {
                    isBlocking -> 2.55f
                    isAttackHeld && spinChargeTimer > 0.18f -> 2.95f
                    else -> 4.35f * perkMods.moveSpeedMult
                }
                vx = nx * speed + lungeVx
                vy = ny * speed + lungeVy
                walkAnimTime += dt * 9f
                facing = if (kotlin.math.abs(nx) > kotlin.math.abs(ny)) {
                    if (nx > 0f) Facing.RIGHT else Facing.LEFT
                } else {
                    if (ny > 0f) Facing.DOWN else Facing.UP
                }
            } else {
                vx = lungeVx
                vy = lungeVy
            }
        }
        lungeVx *= 0.78f
        lungeVy *= 0.78f
        if (hypot(lungeVx, lungeVy) < 0.08f) {
            lungeVx = 0f
            lungeVy = 0f
        }

        val radius = 0.30f
        val nextX = playerX + vx * dt
        if (!collides(nextX, playerY, radius)) playerX = nextX
        val nextY = playerY + vy * dt
        if (!collides(playerX, nextY, radius)) playerY = nextY
        if (dashTimer > 0f) smashPropsInRadius(playerX, playerY, 0.68f)

        playerX = playerX.coerceIn(0.4f, currentZone.width - 0.4f)
        playerY = playerY.coerceIn(0.4f, currentZone.height - 0.4f)

        // Check zone portals
        val ptx = playerX.toInt()
        val pty = playerY.toInt()
        val portal = currentZone.portals.firstOrNull { it.x == ptx && it.y == pty }
        if (portal != null) {
            enterZone(portal.targetZone, portal.targetX, portal.targetY, portal.targetFacing)
        }
    }

    private fun updateEnemies(dt: Float) {
        val it = enemies.iterator()
        while (it.hasNext()) {
            val e = it.next()
            e.animTime += dt
            if (e.flashTimer > 0f) e.flashTimer = (e.flashTimer - dt).coerceAtLeast(0f)
            if (e.squashTimer > 0f) e.squashTimer = (e.squashTimer - dt).coerceAtLeast(0f)
            if (e.attackCooldown > 0f) e.attackCooldown = (e.attackCooldown - dt).coerceAtLeast(0f)
            if (e.attackPoseTimer > 0f) e.attackPoseTimer = (e.attackPoseTimer - dt).coerceAtLeast(0f)
            if (e.stunTimer > 0f) e.stunTimer = (e.stunTimer - dt).coerceAtLeast(0f)
            if (e.emoteTimer > 0f) {
                e.emoteTimer = (e.emoteTimer - dt).coerceAtLeast(0f)
                if (e.emoteTimer == 0f) e.emote = null
            }

            // Boss Phase 2 enrage transition below 50% HP
            if (e.kind.isBoss && !e.isEnraged && e.hp <= e.maxHp / 2) {
                e.isEnraged = true
                e.emote = EmoteKind.ANGRY
                e.emoteTimer = 1.6f
                shakeTimer = 0.30f
                val rageCol = if (e.kind.isMiniBoss) Color(0xFFFF4D8D) else Color(0xFFFF7A30)
                spawnShockwave(e.x, e.y, 0.35f, 2.8f, 10f, rageCol, life = 0.38f)
                spawnBurst(e.x, e.y, 24, rageCol, 3.8f)
                spawnFloatingText(e.x, e.y - 0.9f, "ENRAGED!", rageCol, isCrit = true)
                sound.playExplosion()
            }

            // Apply knockback velocity + dust puff trail
            if (hypot(e.vx, e.vy) > 0.1f) {
                val nx = e.x + e.vx * dt
                if (!collides(nx, e.y, e.kind.radius)) e.x = nx
                val ny = e.y + e.vy * dt
                if (!collides(e.x, ny, e.kind.radius)) e.y = ny
                e.vx *= 0.80f
                e.vy *= 0.80f
                if (Random.nextFloat() < 0.35f) {
                    particles.add(
                        Particle(e.x, e.y + e.kind.radius * 0.5f, 0f, -0.4f, 0.24f, 0.24f, 0.09f, Color(0xFFD9C69C))
                    )
                }
            } else if (e.stunTimer > 0f) {
                // Dazed after Perfect Parry!
            } else {
                val distToPlayer = hypot(playerX - e.x, playerY - e.y)
                if (hp > 0 && distToPlayer < e.kind.aggroRange) {
                    if (!e.hasAlerted) {
                        e.hasAlerted = true
                        e.emote = EmoteKind.ALERT
                        e.emoteTimer = 1.0f
                    }
                    val angle = atan2(playerY - e.y, playerX - e.x)
                    val moveSpeed = if (e.isEnraged) e.kind.speed * 1.28f else e.kind.speed
                    val nx = e.x + cos(angle) * moveSpeed * dt
                    if (!collides(nx, e.y, e.kind.radius)) e.x = nx
                    val ny = e.y + sin(angle) * moveSpeed * dt
                    if (!collides(e.x, ny, e.kind.radius)) e.y = ny

                    // Show attack lunge pose when closing in on player
                    if (!e.kind.isBoss && distToPlayer < 1.35f && e.attackPoseTimer <= 0f) {
                        e.attackPoseTimer = 0.26f
                    }

                    // Boss periodic shockwave telegraph
                    if (e.kind.isBoss && distToPlayer < 3.4f && e.attackCooldown <= 0f) {
                        e.telegraphTimer += dt
                        if (e.telegraphTimer > 0.55f) {
                            e.telegraphTimer = 0f
                            e.attackCooldown = if (e.isEnraged) 2.0f else 2.6f
                            e.squashTimer = 0.2f
                            e.attackPoseTimer = 0.35f
                            shakeTimer = 0.26f
                            val waveColor = if (e.kind.isMiniBoss) Color(0xFFC084FC) else Color(0xFF38BDF8)
                            spawnShockwave(e.x, e.y, 0.4f, 2.75f, 10f, waveColor, life = 0.38f)
                            spawnShockwave(e.x, e.y, 0.2f, 2.0f, 6f, Color(0xFFF7F3E8), life = 0.28f)
                            spawnBurst(e.x, e.y, 20, waveColor, 3.8f)
                            sound.playExplosion()
                            if (distToPlayer < 2.25f) {
                                hurtPlayer(e.kind.atk + 4, e.x, e.y)
                            }
                        }
                    } else {
                        e.telegraphTimer = 0f
                    }
                } else {
                    if (e.hasAlerted) {
                        e.hasAlerted = false
                        e.emote = EmoteKind.CONFUSED
                        e.emoteTimer = 1.0f
                    }
                    e.wanderTimer -= dt
                    if (e.wanderTimer <= 0f) {
                        e.wanderTimer = 1.4f + Random.nextFloat() * 1.6f
                        val homeDist = hypot(e.homeX - e.x, e.homeY - e.y)
                        e.wanderAngle = if (homeDist > 2.2f) {
                            atan2(e.homeY - e.y, e.homeX - e.x)
                        } else {
                            Random.nextFloat() * 6.28318f
                        }
                    }
                    val ws = e.kind.speed * 0.35f
                    val nx = e.x + cos(e.wanderAngle) * ws * dt
                    if (!collides(nx, e.y, e.kind.radius)) e.x = nx
                    val ny = e.y + sin(e.wanderAngle) * ws * dt
                    if (!collides(e.x, ny, e.kind.radius)) e.y = ny
                }
            }

            // Contact damage against player
            if (hp > 0 && invulnTimer <= 0f) {
                val dist = hypot(playerX - e.x, playerY - e.y)
                if (dist < e.kind.radius + 0.30f) {
                    hurtPlayer(e.kind.atk, e.x, e.y)
                }
            }
        }
    }

    private fun damageEnemy(
        e: EnemyEntity,
        rawDamage: Int,
        hitFromX: Float,
        hitFromY: Float,
        isFinisher: Boolean = false
    ) {
        comboCount++
        comboTimer = 2.6f
        val isCrit = isFinisher || (comboCount >= 3 && (Random.nextFloat() < 0.35f || comboCount % 4 == 0))
        val base = maxOf(2, rawDamage - e.kind.def + Random.nextInt(-1, 3))
        val dmg = if (isCrit) (base * 1.5f).toInt() else base
        e.hp -= dmg
        e.flashTimer = 0.14f
        e.squashTimer = 0.18f
        val angle = atan2(e.y - hitFromY, e.x - hitFromX)
        val kb = if (e.kind.isBoss) (if (isFinisher) 3.1f else 2.2f) else (if (isFinisher) 7.4f else 5.8f)
        e.vx = cos(angle) * kb
        e.vy = sin(angle) * kb
        if (perkMods.lifebloomActive && hp < maxHp && (isFinisher || Random.nextFloat() < 0.28f)) {
            val heal = if (isFinisher) 3 else 2
            hp = (hp + heal).coerceAtMost(maxHp)
            listener.onHpChanged(hp)
            spawnFloatingText(playerX, playerY - 0.6f, "+$heal", Color(0xFF6EE7B7))
        }
        if (isCrit) {
            sound.playCrit()
            spawnImpactSpark(e.x, e.y, angle, 0.95f, Color(0xFF6EE7B7))
            spawnShockwave(e.x, e.y, 0.2f, 1.35f, 6f, Color(0xFF34D399), life = 0.24f)
            spawnBurst(e.x, e.y, 13, Color(0xFF34D399), 3.1f)
            spawnFloatingText(e.x, e.y - e.kind.radius - 0.18f, "CRIT -$dmg!", Color(0xFF6EE7B7), isCrit = true)
        } else {
            sound.playHit()
            spawnImpactSpark(e.x, e.y, angle, 0.65f, Color(0xFFFFF2A6))
            spawnBurst(e.x, e.y, 7, Color(0xFFF4B942), 2.4f)
            spawnFloatingText(e.x, e.y - e.kind.radius - 0.15f, "-$dmg", Color(0xFFFFE585))
        }
    }

    private fun handleEnemyDefeated(e: EnemyEntity) {
        listener.onEnemyDefeated()
        listener.onXpGained(e.kind.xpReward)
        val goldDrop = Random.nextInt(e.kind.goldMin, e.kind.goldMax + 1)
        val puffColor = if (e.kind.isBoss) Color(0xFF6EE7B7) else Color(0xFFEFE2C2)
        deathPuffs.add(DeathPuff(e.x, e.y, if (e.kind.isBoss) 1.55f else 0.78f, puffColor))
        spawnShockwave(e.x, e.y, 0.25f, if (e.kind.isBoss) 2.6f else 1.2f, 7f, puffColor, life = 0.34f)
        spawnBurst(e.x, e.y, if (e.kind.isBoss) 34 else 14, Color(0xFF34D399), 3.4f)
        pickups.add(PickupEntity(nextId++, PickupKind.COIN, e.x + 0.15f, e.y, goldDrop))
        if (e.kind.isMiniBoss) {
            wardenDefeated = true
            sound.playVictory()
            listener.onHapticHeavy()
            listener.onWardenDefeated()
        } else if (e.kind.isBoss) {
            bossDefeated = true
            sound.playVictory()
            listener.onHapticHeavy()
            listener.onBossDefeated()
        } else if (Random.nextFloat() < 0.38f) {
            pickups.add(PickupEntity(nextId++, PickupKind.HEART, e.x - 0.15f, e.y, 20))
        }
    }

    private fun hurtPlayer(rawDamage: Int, srcX: Float, srcY: Float) {
        // Check Perfect Parry!
        if (parryWindowTimer > 0f) {
            parryWindowTimer = 0f
            hitstopTimer = 0.085f
            shakeTimer = 0.20f
            invulnTimer = 0.55f
            sound.playCrit()
            listener.onHapticHeavy()
            spawnShockwave(playerX, playerY, 0.2f, 1.55f, 7f, Color(0xFF9EE7FF), life = 0.28f)
            spawnImpactSpark(playerX + facing.dx * 0.35f, playerY + facing.dy * 0.35f, 0f, 1.05f, Color(0xFFFFFFFF))
            spawnFloatingText(playerX, playerY - 0.62f, "PARRY!", Color(0xFF9EE7FF), isCrit = true)
            // Stun & push back attacking nearby enemies
            enemies.forEach { e ->
                if (hypot(e.x - srcX, e.y - srcY) < 1.8f) {
                    val ang = atan2(e.y - playerY, e.x - playerX)
                    e.vx = cos(ang) * 8.2f * perkMods.parryKnockbackMult
                    e.vy = sin(ang) * 8.2f * perkMods.parryKnockbackMult
                    e.flashTimer = 0.38f
                    e.attackCooldown = 1.6f
                    e.telegraphTimer = 0f
                    e.stunTimer = 1.4f
                    e.emote = EmoteKind.STUNNED
                    e.emoteTimer = 1.4f
                }
            }
            return
        }

        val blocked = isBlocking
        val rawNet = maxOf(2, rawDamage - def)
        val dmg = if (blocked) maxOf(1, (rawNet * perkMods.blockDamageFactor).toInt()) else rawNet
        hp = (hp - dmg).coerceAtLeast(0)
        invulnTimer = if (blocked) 0.55f else 0.85f
        shakeTimer = if (blocked) 0.10f else 0.18f
        heroSquashTimer = if (blocked) 0.14f else 0.22f
        heroSquashMode = if (blocked) 1 else 3
        if (!blocked) hurtPoseTimer = 0.26f
        if (blocked) {
            sound.playClick()
            listener.onHapticLight()
            spawnImpactSpark(playerX + facing.dx * 0.35f, playerY + facing.dy * 0.35f, 0.5f, 0.72f, Color(0xFF9EE7FF))
            spawnFloatingText(playerX, playerY - 0.55f, "BLOCK -$dmg", Color(0xFF9EE7FF))
        } else {
            sound.playPlayerHurt()
            listener.onHapticHeavy()
            spawnImpactSpark(playerX, playerY, 0.78f, 0.72f, Color(0xFFE84855))
            spawnBurst(playerX, playerY, 9, Color(0xFFE84855), 2.3f)
            spawnFloatingText(playerX, playerY - 0.55f, "-$dmg", Color(0xFFFF7A85), isCrit = true)
        }
        val angle = atan2(playerY - srcY, playerX - srcX)
        val knock = if (blocked) 0.22f else 0.45f
        val nx = playerX + cos(angle) * knock
        val ny = playerY + sin(angle) * knock
        if (!collides(nx, playerY, 0.30f)) playerX = nx
        if (!collides(playerX, ny, 0.30f)) playerY = ny

        listener.onHpChanged(hp)
        if (hp <= 0) {
            listener.onPlayerDefeated()
        }
    }

    private fun updateBombs(dt: Float) {
        val it = bombs.iterator()
        while (it.hasNext()) {
            val b = it.next()
            b.fuse -= dt
            val flightProgress = ((b.maxFuse - b.fuse) / (b.maxFuse * 0.48f)).coerceIn(0f, 1f)
            b.x = b.startX + (b.targetX - b.startX) * flightProgress
            b.y = b.startY + (b.targetY - b.startY) * flightProgress
            b.spinAngle += dt * (1f - flightProgress * 0.65f) * 380f
            b.arcHeight = if (flightProgress < 1f) {
                kotlin.math.sin(flightProgress * kotlin.math.PI).toFloat() * 1.15f
            } else {
                val postT = ((b.maxFuse - b.fuse) - b.maxFuse * 0.48f).coerceAtLeast(0f)
                (kotlin.math.sin(postT * 18f) * 0.22f * kotlin.math.exp(-postT * 6.5f)).toFloat().coerceAtLeast(0f)
            }
            if (b.fuse <= 0f) {
                sound.playExplosion()
                listener.onHapticHeavy()
                shakeTimer = 0.30f
                spawnShockwave(b.x, b.y, 0.3f, 2.65f, 11f, Color(0xFF34D399), life = 0.36f)
                spawnShockwave(b.x, b.y, 0.15f, 1.95f, 7f, Color(0xFFFFE585), life = 0.26f)
                deathPuffs.add(DeathPuff(b.x, b.y, 1.45f, Color(0xFF6EE7B7)))
                spawnBurst(b.x, b.y, 28, Color(0xFF34D399), 4.2f)
                spawnBurst(b.x, b.y, 18, Color(0xFFFFE585), 3.3f)
                smashPropsInRadius(b.x, b.y, 2.5f)
                val eIt = enemies.iterator()
                while (eIt.hasNext()) {
                    val e = eIt.next()
                    if (hypot(e.x - b.x, e.y - b.y) <= 2.35f + e.kind.radius) {
                        damageEnemy(e, b.damage, b.x, b.y, isFinisher = true)
                        if (e.hp <= 0) {
                            handleEnemyDefeated(e)
                            eIt.remove()
                        }
                    }
                }
                it.remove()
            }
        }
    }

    private fun updatePickups(dt: Float) {
        val it = pickups.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.life -= dt
            p.bobPhase += dt * 5f
            if (p.life <= 0f) {
                it.remove()
                continue
            }
            val dist = hypot(playerX - p.x, playerY - p.y)
            if (dist < 1.9f && hp > 0) {
                val angle = atan2(playerY - p.y, playerX - p.x)
                p.x += cos(angle) * 4.5f * dt
                p.y += sin(angle) * 4.5f * dt
            }
            if (dist < 0.55f && hp > 0) {
                when (p.kind) {
                    PickupKind.COIN -> {
                        sound.playCoin()
                        spawnFloatingText(p.x, p.y - 0.35f, "+${p.value}g", Color(0xFFF4B942))
                        listener.onGoldGained(p.value)
                    }
                    PickupKind.HEART -> {
                        sound.playHeal()
                        val amount = (p.value * perkMods.heartHealMult).toInt()
                        val healed = (hp + amount).coerceAtMost(maxHp) - hp
                        hp = (hp + amount).coerceAtMost(maxHp)
                        spawnFloatingText(p.x, p.y - 0.35f, "+${maxOf(healed, 0)} HP", Color(0xFF6EE7B7))
                        listener.onHpChanged(hp)
                    }
                    PickupKind.MANA -> {
                        sound.playCoin()
                        val restored = (mp + p.value).coerceAtMost(maxMp) - mp
                        mp = (mp + p.value).coerceAtMost(maxMp)
                        spawnFloatingText(p.x, p.y - 0.35f, "+${maxOf(restored, 0)} MP", Color(0xFFC084FC))
                        listener.onMpChanged(mp)
                    }
                }
                it.remove()
            }
        }
    }

    private fun updateSlashes(dt: Float) {
        val it = slashes.iterator()
        while (it.hasNext()) {
            val s = it.next()
            s.timer -= dt
            if (s.timer <= 0f) it.remove()
        }
    }

    private fun updateVfx(dt: Float) {
        val ai = afterimages.iterator()
        while (ai.hasNext()) {
            val a = ai.next()
            a.life -= dt
            if (a.life <= 0f) ai.remove()
        }
        val sw = shockwaves.iterator()
        while (sw.hasNext()) {
            val r = sw.next()
            r.life -= dt
            if (r.life <= 0f) sw.remove()
        }
        val sp = impactSparks.iterator()
        while (sp.hasNext()) {
            val k = sp.next()
            k.life -= dt
            if (k.life <= 0f) sp.remove()
        }
        val dp = deathPuffs.iterator()
        while (dp.hasNext()) {
            val d = dp.next()
            d.life -= dt
            if (d.life <= 0f) dp.remove()
        }
    }

    private fun updateParticles(dt: Float) {
        ambientSpawnTimer += dt
        if (ambientSpawnTimer > 0.65f && particles.count { it.isAmbient } < 14) {
            ambientSpawnTimer = 0f
            spawnAmbientParticle(randomPos = false)
        }
        val it = particles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.life -= dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            if (!p.isAmbient) {
                p.vx *= 0.92f
                p.vy *= 0.92f
            }
            if (p.life <= 0f) it.remove()
        }
    }

    private fun spawnAmbientParticle(randomPos: Boolean) {
        val px = if (randomPos) Random.nextFloat() * currentZone.width else Random.nextFloat() * currentZone.width
        val py = if (randomPos) Random.nextFloat() * currentZone.height else currentZone.height - 1f
        val color = when (zoneId) {
            ZoneId.VILLAGE -> Color(0xFFFFE585)
            ZoneId.WOODS -> Color(0xFF7BED9F)
            ZoneId.CAVERN -> Color(0xFFC084FC)
            ZoneId.DUNGEON -> Color(0xFF38BDF8)
        }
        particles.add(
            Particle(
                x = px,
                y = py,
                vx = (Random.nextFloat() - 0.5f) * 0.4f,
                vy = -0.35f - Random.nextFloat() * 0.35f,
                life = 2.8f + Random.nextFloat() * 2.5f,
                maxLife = 5.3f,
                size = 0.08f,
                color = color,
                isAmbient = true
            )
        )
    }

    private fun updateFloatingTexts(dt: Float) {
        val it = floatingTexts.iterator()
        while (it.hasNext()) {
            val f = it.next()
            f.life -= dt
            f.y += f.vy * dt
            f.vy += 4.6f * dt
            if (f.vy > 0.35f) f.vy = 0.35f
            if (f.life <= 0f) it.remove()
        }
    }

    private fun collides(x: Float, y: Float, radius: Float): Boolean {
        val minTx = (x - radius).toInt()
        val maxTx = (x + radius).toInt()
        val minTy = (y - radius).toInt()
        val maxTy = (y + radius).toInt()
        for (ty in minTy..maxTy) {
            for (tx in minTx..maxTx) {
                val tile = currentZone.getTile(tx, ty)
                if (tile.solid) {
                    if (tile == TileType.BUSH && brokenBushes.contains(tx to ty)) continue
                    return true
                }
                if (currentZone.gates.any { it.x == tx && it.y == ty && !unlockedGates.contains(it.id) }) {
                    return true
                }
                if (currentZone.well?.let { it.x == tx && it.y == ty } == true) {
                    return true
                }
                if (currentZone.chests.any { it.x == tx && it.y == ty }) {
                    return true
                }
                if (props.any { !it.broken && (it.kind == PropKind.POT || it.kind == PropKind.CRATE) && it.x == tx && it.y == ty }) {
                    return true
                }
            }
        }
        return false
    }

    private fun findInteractPrompt(): InteractPrompt? {
        val maxDist = 1.6f
        currentZone.chests.forEach { ch ->
            if (!openedChests.contains(ch.id) && hypot(playerX - (ch.x + 0.5f), playerY - (ch.y + 0.5f)) <= maxDist) {
                return InteractPrompt("OPEN", InteractKind.CHEST, ch.id)
            }
        }
        currentZone.gates.forEach { g ->
            if (!unlockedGates.contains(g.id) && hypot(playerX - (g.x + 0.5f), playerY - (g.y + 0.5f)) <= maxDist + 0.25f) {
                return InteractPrompt(if (keys > 0) "UNLOCK" else "LOCKED", InteractKind.GATE, g.id)
            }
        }
        npcEntities.forEach { npc ->
            if (hypot(playerX - npc.x, playerY - npc.y) <= maxDist + 0.25f) {
                val lbl = if (npc.def.kind == NpcKind.BLACKSMITH) "SHOP" else "TALK"
                return InteractPrompt(lbl, InteractKind.NPC, npc.def.id)
            }
        }
        currentZone.well?.let { w ->
            if (hypot(playerX - (w.x + 0.5f), playerY - (w.y + 0.5f)) <= maxDist + 0.25f) {
                return InteractPrompt("HEAL", InteractKind.WELL, "village_well")
            }
        }
        currentZone.signs.forEach { s ->
            if (hypot(playerX - (s.x + 0.5f), playerY - (s.y + 0.5f)) <= maxDist) {
                return InteractPrompt("READ", InteractKind.SIGN, s.id)
            }
        }
        return null
    }

    fun isPlayerFlashing(): Boolean = invulnTimer > 0f && ((worldTime * 16f).toInt() % 2 == 0)

    fun isPlayerAttacking(): Boolean = attackAnimTimer > 0f

    fun isPlayerDashing(): Boolean = dashTimer > 0f

    fun getSpinChargeRatio(): Float = if (isAttackHeld) (spinChargeTimer / spinChargeDuration).coerceIn(0f, 1f) else 0f

    fun currentHeroPose(isMoving: Boolean): HeroPose = when {
        hurtPoseTimer > 0f -> HeroPose.HURT
        spinAnimTimer > 0f -> HeroPose.SPIN
        dashTimer > 0f -> HeroPose.DASH
        attackAnimTimer > 0f -> HeroPose.ATTACK
        castAnimTimer > 0f -> HeroPose.CAST
        isBlocking -> HeroPose.BLOCK
        isMoving -> HeroPose.WALK
        else -> HeroPose.IDLE
    }

    private fun emitHudIfDue(dt: Float, force: Boolean, onHudUpdate: (HudSnapshot) -> Unit) {
        hudEmitAccum += dt
        if (!force && hudEmitAccum < 0.06f) return
        hudEmitAccum = 0f
        val boss = enemies.firstOrNull { it.kind.isBoss }
        onHudUpdate(
            HudSnapshot(
                zoneId = zoneId,
                zoneName = zoneId.displayName,
                hp = hp,
                maxHp = maxHp,
                mp = mp,
                maxMp = maxMp,
                level = level,
                xp = xp,
                xpToNext = xpToNext,
                atk = atk,
                def = def,
                gold = gold,
                keys = keys,
                equippedWeaponId = equippedWeaponId,
                equippedArmorId = equippedArmorId,
                quickItemId = quickItemId,
                quickItemQty = quickItemQty,
                dashCooldownRatio = (dashCooldown / (dashMaxCooldown * perkMods.dashCooldownMult)).coerceIn(0f, 1f),
                spellCooldownRatio = (spellCooldown / spellMaxCooldown).coerceIn(0f, 1f),
                spinChargeRatio = getSpinChargeRatio(),
                isBlocking = isBlocking,
                timePhase = currentTimePhase(),
                comboCount = comboCount,
                interactPrompt = findInteractPrompt(),
                bossName = boss?.kind?.displayName,
                bossHp = boss?.hp ?: 0,
                bossMaxHp = boss?.maxHp ?: 0,
                zoneBannerText = if (zoneBannerTimer > 0f) "${zoneId.displayName} • ${zoneId.subtitle}" else null,
                toastMessage = toastMessage,
                fadeAlpha = (zoneFadeTimer / 0.35f).coerceIn(0f, 1f),
                statPoints = statPoints,
                readyPerksCount = readyPerksCount
            )
        )
    }
}
