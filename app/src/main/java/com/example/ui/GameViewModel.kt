package com.example.ui

import android.app.Application
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.RetroSoundEngine
import com.example.data.ActivePerkModifiers
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.EmeraldDatabase
import com.example.data.Facing
import com.example.data.GameRepository
import com.example.data.HeroAttribute
import com.example.data.InventoryItemEntity
import com.example.data.ItemCatalog
import com.example.data.ItemType
import com.example.data.PerkCatalog
import com.example.data.PerkDef
import com.example.data.PlayerProgressEntity
import com.example.data.ZoneId
import com.example.game.ActiveModal
import com.example.game.ChestDef
import com.example.game.DialogueState
import com.example.game.GameEngine
import com.example.game.GameEngineListener
import com.example.game.HudSnapshot
import com.example.game.NpcDef
import com.example.game.NpcKind
import com.example.game.QuestEntry
import com.example.game.SignDef
import com.example.game.AppScreen
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class HapticEvent { LIGHT, HEAVY }

data class GameUiState(
    val screen: AppScreen = AppScreen.TITLE,
    val activeModal: ActiveModal = ActiveModal.NONE,
    val dialogue: DialogueState? = null,
    val savedProgress: PlayerProgressEntity? = null,
    val progress: PlayerProgressEntity = PlayerProgressEntity(),
    val inventory: List<InventoryItemEntity> = emptyList(),
    val hud: HudSnapshot = HudSnapshot(),
    val isMuted: Boolean = false,
    val isMusicMuted: Boolean = false,
    val language: AppLanguage = AppLanguage.EN,
    val controlsOpacity: Float = 0.88f,
    val controlScale: Float = 1.0f,
    val isLeftHanded: Boolean = false,
    val isMiniMapVisible: Boolean = true,
    val isCrtEnabled: Boolean = false,
    val saveLoaded: Boolean = false
)

class GameViewModel(application: Application) : AndroidViewModel(application), GameEngineListener {
    private val prefs = application.getSharedPreferences("emerald_hud_prefs", Context.MODE_PRIVATE)
    private val repository = GameRepository(EmeraldDatabase.getInstance(application).gameDao())
    val sound = RetroSoundEngine()
    val engine = GameEngine(sound, this)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _haptics = MutableSharedFlow<HapticEvent>(extraBufferCapacity = 8)
    val haptics: SharedFlow<HapticEvent> = _haptics.asSharedFlow()

    init {
        val savedOpacity = prefs.getFloat("controls_opacity", 0.88f).coerceIn(0.45f, 1f)
        val savedScale = prefs.getFloat("control_scale", 1.0f).coerceIn(0.8f, 1.2f)
        val savedLeftHanded = prefs.getBoolean("left_handed", false)
        val savedMiniMap = prefs.getBoolean("minimap_visible", true)
        val savedCrt = prefs.getBoolean("crt_enabled", false)
        _uiState.update {
            it.copy(
                controlsOpacity = savedOpacity,
                controlScale = savedScale,
                isLeftHanded = savedLeftHanded,
                isMiniMapVisible = savedMiniMap,
                isCrtEnabled = savedCrt
            )
        }
        viewModelScope.launch {
            val saved = repository.loadSave()
            _uiState.update {
                it.copy(
                    savedProgress = saved?.first,
                    progress = saved?.first ?: it.progress,
                    inventory = saved?.second ?: emptyList(),
                    language = AppLanguage.fromCode(saved?.first?.languageCode),
                    saveLoaded = true
                )
            }
        }
    }

    fun startNewGame() {
        sound.playClick()
        viewModelScope.launch {
            val (prog, items) = repository.startNewGame(_uiState.value.language.code)
            applyProgressToEngine(prog, items, showBanner = true)
            _uiState.update {
                it.copy(
                    screen = AppScreen.PLAYING,
                    activeModal = ActiveModal.NONE,
                    dialogue = null,
                    savedProgress = prog,
                    progress = prog,
                    inventory = items
                )
            }
            engine.setPaused(false)
            val isAr = _uiState.value.language == AppLanguage.AR
            engine.showToast(if (isAr) "تحدث مع الحكيم روان أمامك!" else "Talk to Elder Rowan ahead!", 3.2f)
        }
    }

    fun continueSavedGame() {
        sound.playClick()
        viewModelScope.launch {
            val saved = repository.loadSave()
            if (saved == null) {
                startNewGame()
                return@launch
            }
            val (prog, items) = saved
            applyProgressToEngine(prog, items, showBanner = true)
            _uiState.update {
                it.copy(
                    screen = AppScreen.PLAYING,
                    activeModal = ActiveModal.NONE,
                    dialogue = null,
                    savedProgress = prog,
                    progress = prog,
                    inventory = items
                )
            }
            engine.setPaused(false)
        }
    }

    private fun applyProgressToEngine(
        prog: PlayerProgressEntity,
        items: List<InventoryItemEntity>,
        showBanner: Boolean
    ) {
        val derived = ItemCatalog.computeDerivedStats(
            level = prog.level,
            baseAtk = prog.baseAtk,
            baseDef = prog.baseDef,
            baseMaxHp = prog.baseMaxHp,
            equippedWeaponId = prog.equippedWeaponId,
            equippedArmorId = prog.equippedArmorId,
            mightPoints = prog.mightPoints,
            guardPoints = prog.guardPoints,
            vitalityPoints = prog.vitalityPoints,
            spiritPoints = prog.spiritPoints
        )
        engine.level = prog.level
        engine.xp = prog.xp
        engine.xpToNext = ItemCatalog.xpRequiredForLevel(prog.level)
        engine.maxHp = derived.maxHp
        engine.hp = prog.hp.coerceIn(1, derived.maxHp)
        engine.maxMp = derived.maxMp
        engine.mp = prog.mp.coerceIn(0, derived.maxMp)
        engine.atk = derived.atk
        engine.def = derived.def
        engine.spellPowerBonus = derived.spellBonus
        engine.statPoints = prog.statPoints
        engine.readyPerksCount = PerkCatalog.readyCount(prog)
        engine.perkMods = ActivePerkModifiers.fromUnlocked(prog.unlockedPerksSet())
        engine.gold = prog.gold
        engine.keys = items.firstOrNull { it.itemId == ItemCatalog.DUNGEON_KEY }?.quantity ?: prog.keys
        engine.equippedWeaponId = prog.equippedWeaponId
        engine.equippedArmorId = prog.equippedArmorId
        engine.quickItemId = prog.quickItemId
        engine.quickItemQty = items.firstOrNull { it.itemId == prog.quickItemId }?.quantity ?: 0
        engine.elapsedPlaySeconds = prog.playTimeSeconds

        engine.loadState(
            zone = ZoneId.fromId(prog.currentZoneId),
            x = prog.posX,
            y = prog.posY,
            facingDir = Facing.fromName(prog.facing),
            opened = prog.openedChestsSet(),
            unlocked = prog.unlockedGatesSet(),
            defeatedBossFlag = prog.defeatedBoss,
            defeatedWardenFlag = prog.defeatedWarden
        )
        sound.startMusicLoop(prog.currentZoneId)
        if (!showBanner) {
            engine.showToast("Progress loaded")
        }
    }

    private fun syncEngineStatsFromState(
        prog: PlayerProgressEntity,
        items: List<InventoryItemEntity>
    ) {
        val derived = ItemCatalog.computeDerivedStats(
            level = prog.level,
            baseAtk = prog.baseAtk,
            baseDef = prog.baseDef,
            baseMaxHp = prog.baseMaxHp,
            equippedWeaponId = prog.equippedWeaponId,
            equippedArmorId = prog.equippedArmorId,
            mightPoints = prog.mightPoints,
            guardPoints = prog.guardPoints,
            vitalityPoints = prog.vitalityPoints,
            spiritPoints = prog.spiritPoints
        )
        engine.level = prog.level
        engine.xp = prog.xp
        engine.xpToNext = ItemCatalog.xpRequiredForLevel(prog.level)
        engine.maxHp = derived.maxHp
        engine.hp = prog.hp.coerceIn(0, derived.maxHp)
        engine.maxMp = derived.maxMp
        engine.mp = prog.mp.coerceIn(0, derived.maxMp)
        engine.atk = derived.atk
        engine.def = derived.def
        engine.spellPowerBonus = derived.spellBonus
        engine.statPoints = prog.statPoints
        engine.readyPerksCount = PerkCatalog.readyCount(prog)
        engine.perkMods = ActivePerkModifiers.fromUnlocked(prog.unlockedPerksSet())
        engine.gold = prog.gold
        engine.keys = items.firstOrNull { it.itemId == ItemCatalog.DUNGEON_KEY }?.quantity ?: 0
        engine.equippedWeaponId = prog.equippedWeaponId
        engine.equippedArmorId = prog.equippedArmorId
        engine.quickItemId = prog.quickItemId
        engine.quickItemQty = items.firstOrNull { it.itemId == prog.quickItemId }?.quantity ?: 0
    }

    fun allocateAttribute(attribute: HeroAttribute) {
        val prog = _uiState.value.progress
        if (prog.statPoints <= 0) return
        val updatedBase = when (attribute) {
            HeroAttribute.MIGHT -> prog.copy(statPoints = prog.statPoints - 1, mightPoints = prog.mightPoints + 1)
            HeroAttribute.GUARD -> prog.copy(statPoints = prog.statPoints - 1, guardPoints = prog.guardPoints + 1)
            HeroAttribute.VITALITY -> prog.copy(statPoints = prog.statPoints - 1, vitalityPoints = prog.vitalityPoints + 1, hp = prog.hp + 10)
            HeroAttribute.SPIRIT -> prog.copy(statPoints = prog.statPoints - 1, spiritPoints = prog.spiritPoints + 1, mp = prog.mp + 10)
        }
        val derived = ItemCatalog.computeDerivedStats(
            updatedBase.level, updatedBase.baseAtk, updatedBase.baseDef, updatedBase.baseMaxHp,
            updatedBase.equippedWeaponId, updatedBase.equippedArmorId,
            updatedBase.mightPoints, updatedBase.guardPoints, updatedBase.vitalityPoints, updatedBase.spiritPoints
        )
        val updated = updatedBase.copy(
            hp = updatedBase.hp.coerceAtMost(derived.maxHp),
            mp = updatedBase.mp.coerceAtMost(derived.maxMp),
            maxMp = derived.maxMp
        )
        sound.playCoin()
        val label = attribute.labelFor(_uiState.value.language)
        engine.spawnFloatingText(engine.playerX, engine.playerY - 0.65f, "+1 $label!", Color(0xFFFFE585))
        engine.spawnBurst(engine.playerX, engine.playerY, 10, Color(0xFFF4B942), 2.4f)
        viewModelScope.launch {
            repository.saveProgress(updated)
            _uiState.update { it.copy(progress = updated, savedProgress = updated) }
            syncEngineStatsFromState(updated, _uiState.value.inventory)
        }
    }

    fun unlockPerk(perk: PerkDef) {
        val prog = _uiState.value.progress
        if (!PerkCatalog.canUnlock(prog, perk)) return
        val newSet = prog.unlockedPerksSet() + perk.id
        val updated = prog.copy(unlockedPerkIds = newSet.joinToString(","))
        sound.playLevelUp()
        val isAr = _uiState.value.language == AppLanguage.AR
        engine.showToast(if (isAr) "تم فتح مهارة: ${perk.titleAr}!" else "Perk Unlocked: ${perk.titleEn}!", 2.8f)
        engine.spawnBurst(engine.playerX, engine.playerY, 18, Color(0xFF34D399), 3.1f)
        viewModelScope.launch {
            repository.saveProgress(updated)
            _uiState.update { it.copy(progress = updated, savedProgress = updated) }
            syncEngineStatsFromState(updated, _uiState.value.inventory)
        }
    }

    fun updateHud(snapshot: HudSnapshot) {
        _uiState.update { it.copy(hud = snapshot) }
    }

    fun toggleMute() {
        val next = !_uiState.value.isMuted
        sound.isMuted = next
        if (!next) sound.playClick()
        _uiState.update { it.copy(isMuted = next) }
    }

    fun toggleMusicMute() {
        val next = !_uiState.value.isMusicMuted
        sound.isMusicMuted = next
        sound.playClick()
        _uiState.update { it.copy(isMusicMuted = next) }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.EN) AppLanguage.AR else AppLanguage.EN
        sound.playClick()
        _uiState.update { it.copy(language = next, progress = it.progress.copy(languageCode = next.code)) }
        viewModelScope.launch {
            if (_uiState.value.savedProgress != null) {
                repository.saveProgress(_uiState.value.progress)
            }
        }
    }

    fun activeQuestText(): String {
        val st = _uiState.value
        val s = AppStrings.of(st.language)
        return when {
            !st.progress.hasTalkedElder -> s.questTalkElder
            st.progress.defeatedBoss -> s.questComplete
            st.progress.unlockedGatesSet().isNotEmpty() -> s.questDefeatGolem
            st.progress.keys > 0 || st.inventory.any { it.itemId == ItemCatalog.DUNGEON_KEY } -> s.questUnlockGate
            else -> s.questFindKey
        }
    }

    fun buildQuestList(): List<QuestEntry> {
        val st = _uiState.value
        val p = st.progress
        val isAr = st.language == AppLanguage.AR
        val hasKey = p.keys > 0 || st.inventory.any { it.itemId == ItemCatalog.DUNGEON_KEY }
        val gateOpen = p.unlockedGatesSet().isNotEmpty()
        val openedChests = p.openedChestsSet()
        val hasSunfire = openedChests.contains("cavern_sunfire_blade") ||
            st.inventory.any { it.itemId == ItemCatalog.SUNFIRE_BLADE }
        val hasDungeonGear = openedChests.contains("dungeon_emerald_blade") ||
            openedChests.contains("dungeon_forest_plate")

        return listOf(
            QuestEntry(
                id = "q_elder",
                title = if (isAr) "لقاء الحكيم روان" else "Meet Elder Rowan",
                description = if (isAr) "تحدث مع الحكيم في قرية أوكهافن لمعرفة سبب الخطر." else "Speak with Elder Rowan in Oakhaven Village to learn of the dungeon threat.",
                locationLabel = ZoneId.VILLAGE.labelFor(st.language),
                isSideQuest = false,
                isCompleted = p.hasTalkedElder,
                rewardLabel = if (isAr) "إرشاد" else "Guidance"
            ),
            QuestEntry(
                id = "q_key",
                title = if (isAr) "مفتاح الزنزانة" else "Find the Dungeon Key",
                description = if (isAr) "استكشف شرق غابة الهمسات للعثور على صندوق المفتاح." else "Explore the eastern Whispering Woods to claim the iron Dungeon Key.",
                locationLabel = ZoneId.WOODS.labelFor(st.language),
                isSideQuest = false,
                isCompleted = hasKey || gateOpen || p.defeatedBoss,
                rewardLabel = if (isAr) "مفتاح + 20ذ" else "Key + 20G"
            ),
            QuestEntry(
                id = "q_gate",
                title = if (isAr) "فتح البوابة الحديدية" else "Unlock the Iron Gate",
                description = if (isAr) "استخدم المفتاح داخل زنزانة الطحلب لفتح قاعة الزعيم." else "Use your Dungeon Key inside Mossback Dungeon to unseal the inner hall.",
                locationLabel = ZoneId.DUNGEON.labelFor(st.language),
                isSideQuest = false,
                isCompleted = gateOpen || p.defeatedBoss,
                rewardLabel = if (isAr) "قاعة الزعيم" else "Boss Hall"
            ),
            QuestEntry(
                id = "q_golem",
                title = if (isAr) "هزيمة الحارس الحجري" else "Defeat the Ancient Golem",
                description = if (isAr) "اهزم الزعيم القديم واستعد أثر الزمرد المقدس للوادي." else "Vanquish the Ancient Golem to reclaim the sacred Emerald Relic.",
                locationLabel = ZoneId.DUNGEON.labelFor(st.language),
                isSideQuest = false,
                isCompleted = p.defeatedBoss,
                rewardLabel = if (isAr) "أثر الزمرد" else "Emerald Relic"
            ),
            QuestEntry(
                id = "q_warden",
                title = if (isAr) "حارس البلورات" else "Slay the Crystal Warden",
                description = if (isAr) "انزل جنوب الغابة إلى كهف الشمس واهزم حارس البلورات." else "Travel south from Whispering Woods into Sunspire Cavern and shatter the Crystal Warden.",
                locationLabel = ZoneId.CAVERN.labelFor(st.language),
                isSideQuest = true,
                isCompleted = p.defeatedWarden,
                rewardLabel = if (isAr) "شظية الشمس" else "Sunspire Shard"
            ),
            QuestEntry(
                id = "q_sunfire",
                title = if (isAr) "سيف لهب الشمس" else "Claim the Sunfire Blade",
                description = if (isAr) "اعثر على الصندوق الأسطوري في الركن الجنوبي الغربي من الكهف." else "Discover the legendary chest in the southwest corner of Sunspire Cavern.",
                locationLabel = ZoneId.CAVERN.labelFor(st.language),
                isSideQuest = true,
                isCompleted = hasSunfire,
                rewardLabel = if (isAr) "سيف أسطوري" else "Legendary Blade"
            ),
            QuestEntry(
                id = "q_vault",
                title = if (isAr) "عتاد الزنزانة القديم" else "Loot the Dungeon Vaults",
                description = if (isAr) "افتح إحدى قاعات الكنوز الجانبية في زنزانة الطحلب." else "Raid a side treasure vault inside Mossback Dungeon for ancient gear.",
                locationLabel = ZoneId.DUNGEON.labelFor(st.language),
                isSideQuest = true,
                isCompleted = hasDungeonGear,
                rewardLabel = if (isAr) "عتاد ملحمي" else "Epic Gear"
            )
        )
    }

    fun setControlsOpacity(value: Float) {
        val clamped = value.coerceIn(0.45f, 1f)
        prefs.edit().putFloat("controls_opacity", clamped).apply()
        _uiState.update { it.copy(controlsOpacity = clamped) }
    }

    fun setControlScale(value: Float) {
        val clamped = value.coerceIn(0.8f, 1.2f)
        prefs.edit().putFloat("control_scale", clamped).apply()
        _uiState.update { it.copy(controlScale = clamped) }
    }

    fun toggleLeftHanded() {
        sound.playClick()
        val next = !_uiState.value.isLeftHanded
        prefs.edit().putBoolean("left_handed", next).apply()
        _uiState.update { it.copy(isLeftHanded = next) }
    }

    fun toggleMiniMapVisible() {
        sound.playClick()
        val next = !_uiState.value.isMiniMapVisible
        prefs.edit().putBoolean("minimap_visible", next).apply()
        _uiState.update { it.copy(isMiniMapVisible = next) }
    }

    fun toggleCrt() {
        sound.playClick()
        val next = !_uiState.value.isCrtEnabled
        prefs.edit().putBoolean("crt_enabled", next).apply()
        _uiState.update { it.copy(isCrtEnabled = next) }
    }

    fun activeQuestCount(): Int = buildQuestList().count { !it.isCompleted }

    fun openModal(modal: ActiveModal) {
        sound.playClick()
        _uiState.update { it.copy(activeModal = modal, dialogue = null) }
        engine.setPaused(modal != ActiveModal.NONE)
    }

    fun closeModal() {
        sound.playClick()
        _uiState.update { it.copy(activeModal = ActiveModal.NONE) }
        engine.setPaused(_uiState.value.dialogue != null)
    }

    fun advanceDialogue() {
        sound.playClick()
        val current = _uiState.value.dialogue ?: return
        if (!current.isLastPage) {
            _uiState.update { it.copy(dialogue = current.copy(page = current.page + 1)) }
        } else {
            val openShop = current.opensShopOnClose
            _uiState.update {
                it.copy(
                    dialogue = null,
                    activeModal = if (openShop) ActiveModal.SHOP else ActiveModal.NONE
                )
            }
            engine.setPaused(openShop)
        }
    }

    fun saveGameNow(showFeedback: Boolean = true) {
        val current = _uiState.value.progress.copy(
            currentZoneId = engine.zoneId.name,
            posX = engine.playerX,
            posY = engine.playerY,
            facing = engine.facing.name,
            hp = engine.hp.coerceAtLeast(1),
            mp = engine.mp.coerceIn(0, engine.maxMp),
            gold = engine.gold,
            keys = engine.keys,
            openedChestIds = engine.openedChests.joinToString(","),
            unlockedGateIds = engine.unlockedGates.joinToString(","),
            defeatedBoss = engine.bossDefeated,
            defeatedWarden = engine.wardenDefeated,
            languageCode = _uiState.value.language.code,
            playTimeSeconds = engine.elapsedPlaySeconds
        )
        viewModelScope.launch {
            repository.saveProgress(current)
            _uiState.update { it.copy(progress = current, savedProgress = current) }
            if (showFeedback) {
                sound.playHeal()
                engine.showToast("Game saved offline!")
            }
        }
    }

    fun onLifecyclePause() {
        sound.stopMusic()
        if (_uiState.value.screen == AppScreen.PLAYING) {
            engine.setPaused(true)
            saveGameNow(showFeedback = false)
        }
    }

    fun onLifecycleResume() {
        val state = _uiState.value
        if (state.screen == AppScreen.PLAYING) {
            sound.startMusicLoop(engine.zoneId.name)
            if (state.activeModal == ActiveModal.NONE && state.dialogue == null) {
                engine.setPaused(false)
            }
        }
    }

    fun returnToTitle() {
        sound.stopMusic()
        saveGameNow(showFeedback = false)
        _uiState.update {
            it.copy(
                screen = AppScreen.TITLE,
                activeModal = ActiveModal.NONE,
                dialogue = null
            )
        }
        engine.setPaused(true)
    }

    fun respawnAtWell() {
        sound.playHeal()
        viewModelScope.launch {
            val state = _uiState.value
            val derived = ItemCatalog.computeDerivedStats(
                state.progress.level,
                state.progress.baseAtk,
                state.progress.baseDef,
                state.progress.baseMaxHp,
                state.progress.equippedWeaponId,
                state.progress.equippedArmorId,
                state.progress.mightPoints,
                state.progress.guardPoints,
                state.progress.vitalityPoints,
                state.progress.spiritPoints
            )
            val updated = state.progress.copy(
                currentZoneId = ZoneId.VILLAGE.name,
                posX = 9.5f,
                posY = 8.8f,
                facing = Facing.DOWN.name,
                hp = derived.maxHp,
                mp = engine.maxMp
            )
            repository.saveProgress(updated)
            _uiState.update {
                it.copy(
                    progress = updated,
                    savedProgress = updated,
                    activeModal = ActiveModal.NONE
                )
            }
            applyProgressToEngine(updated, state.inventory, showBanner = true)
            engine.setPaused(false)
            engine.showToast("Restored at Oakhaven Well")
        }
    }

    fun reloadLastSave() {
        sound.playClick()
        viewModelScope.launch {
            val saved = repository.loadSave() ?: return@launch
            _uiState.update {
                it.copy(
                    progress = saved.first,
                    savedProgress = saved.first,
                    inventory = saved.second,
                    activeModal = ActiveModal.NONE
                )
            }
            applyProgressToEngine(saved.first, saved.second, showBanner = true)
            engine.setPaused(false)
        }
    }

    // Inventory Actions
    fun equipOrUnequip(itemId: String) {
        val def = ItemCatalog.get(itemId) ?: return
        val prog = _uiState.value.progress
        val updated = when (def.type) {
            ItemType.WEAPON -> prog.copy(
                equippedWeaponId = if (prog.equippedWeaponId == itemId) null else itemId
            )
            ItemType.ARMOR -> prog.copy(
                equippedArmorId = if (prog.equippedArmorId == itemId) null else itemId
            )
            else -> return
        }
        sound.playClick()
        viewModelScope.launch {
            val items = repository.syncEquippedFlags(updated.equippedWeaponId, updated.equippedArmorId)
            val derived = ItemCatalog.computeDerivedStats(
                updated.level, updated.baseAtk, updated.baseDef, updated.baseMaxHp,
                updated.equippedWeaponId, updated.equippedArmorId,
                updated.mightPoints, updated.guardPoints, updated.vitalityPoints, updated.spiritPoints
            )
            val clamped = updated.copy(hp = updated.hp.coerceAtMost(derived.maxHp))
            repository.saveProgress(clamped)
            _uiState.update { it.copy(progress = clamped, savedProgress = clamped, inventory = items) }
            syncEngineStatsFromState(clamped, items)
        }
    }

    fun assignQuickSlot(itemId: String) {
        val def = ItemCatalog.get(itemId) ?: return
        if (!def.consumable) return
        sound.playClick()
        viewModelScope.launch {
            val updated = _uiState.value.progress.copy(quickItemId = itemId)
            repository.saveProgress(updated)
            _uiState.update { it.copy(progress = updated, savedProgress = updated) }
            syncEngineStatsFromState(updated, _uiState.value.inventory)
            engine.showToast("${def.name} set to Quick Slot")
        }
    }

    fun useItemFromInventory(itemId: String) {
        val def = ItemCatalog.get(itemId) ?: return
        if (!def.consumable) return
        if (def.bombDamage > 0) {
            assignQuickSlot(itemId)
            closeModal()
            engine.triggerQuickItem()
            return
        }
        consumeHealingItem(itemId)
    }

    private fun consumeHealingItem(itemId: String): Boolean {
        val def = ItemCatalog.get(itemId) ?: return false
        if (def.manaAmount > 0) {
            if (engine.mp >= engine.maxMp) {
                engine.showToast("MP is already full!")
                sound.playClick()
                return false
            }
            val targetMp = (engine.mp + def.manaAmount).coerceAtMost(engine.maxMp)
            val gained = targetMp - engine.mp
            viewModelScope.launch {
                val items = repository.consumeItem(itemId, 1)
                val updated = _uiState.value.progress.copy(mp = targetMp)
                repository.saveProgress(updated)
                _uiState.update { it.copy(progress = updated, savedProgress = updated, inventory = items) }
                engine.mp = targetMp
                syncEngineStatsFromState(updated, items)
                sound.playHeal()
                engine.spawnBurst(engine.playerX, engine.playerY, 12, Color(0xFF38BDF8), 2.3f)
                engine.spawnFloatingText(engine.playerX, engine.playerY - 0.55f, "+$gained MP", Color(0xFF38BDF8))
            }
            return true
        }
        val currentHp = engine.hp
        if (currentHp >= engine.maxHp) {
            engine.showToast("HP is already full!")
            sound.playClick()
            return false
        }
        val targetHp = if (def.fullHeal) engine.maxHp else (currentHp + def.healAmount).coerceAtMost(engine.maxHp)
        val healed = targetHp - currentHp
        viewModelScope.launch {
            val items = repository.consumeItem(itemId, 1)
            val updated = _uiState.value.progress.copy(hp = targetHp)
            repository.saveProgress(updated)
            _uiState.update { it.copy(progress = updated, savedProgress = updated, inventory = items) }
            syncEngineStatsFromState(updated, items)
            sound.playHeal()
            engine.spawnBurst(engine.playerX, engine.playerY, 12, Color(0xFF6EE7B7), 2.3f)
            engine.spawnFloatingText(engine.playerX, engine.playerY - 0.55f, "+$healed HP", Color(0xFF6EE7B7))
        }
        return true
    }

    fun dropItem(itemId: String) {
        val def = ItemCatalog.get(itemId) ?: return
        if (def.type == ItemType.KEY_ITEM) {
            engine.showToast("Cannot drop key items!")
            return
        }
        sound.playClick()
        viewModelScope.launch {
            val (prog, items) = repository.dropItem(itemId)
            val finalProg = prog ?: _uiState.value.progress
            _uiState.update { it.copy(progress = finalProg, savedProgress = finalProg, inventory = items) }
            syncEngineStatsFromState(finalProg, items)
        }
    }

    fun buyItem(itemId: String) {
        val def = ItemCatalog.get(itemId) ?: return
        val prog = _uiState.value.progress
        if (prog.gold < def.buyPrice) {
            sound.playClick()
            engine.showToast("Not enough gold!")
            return
        }
        sound.playCoin()
        viewModelScope.launch {
            val items = repository.addItem(itemId, 1)
            val updated = prog.copy(
                gold = prog.gold - def.buyPrice,
                quickItemId = if (prog.quickItemId == null && def.consumable) itemId else prog.quickItemId
            )
            repository.saveProgress(updated)
            _uiState.update { it.copy(progress = updated, savedProgress = updated, inventory = items) }
            syncEngineStatsFromState(updated, items)
            engine.showToast("Bought ${def.name}!")
        }
    }

    fun sellItem(itemId: String) {
        val def = ItemCatalog.get(itemId) ?: return
        if (def.type == ItemType.KEY_ITEM || def.sellPrice <= 0) return
        val prog = _uiState.value.progress
        sound.playCoin()
        viewModelScope.launch {
            val items = repository.consumeItem(itemId, 1)
            val stillHas = items.any { it.itemId == itemId }
            val updated = prog.copy(
                gold = prog.gold + def.sellPrice,
                equippedWeaponId = if (!stillHas && prog.equippedWeaponId == itemId) null else prog.equippedWeaponId,
                equippedArmorId = if (!stillHas && prog.equippedArmorId == itemId) null else prog.equippedArmorId,
                quickItemId = if (!stillHas && prog.quickItemId == itemId) null else prog.quickItemId
            )
            repository.saveProgress(updated)
            _uiState.update { it.copy(progress = updated, savedProgress = updated, inventory = items) }
            syncEngineStatsFromState(updated, items)
            engine.showToast("Sold ${def.name} (+${def.sellPrice}g)")
        }
    }

    // GameEngineListener callbacks
    override fun onGoldGained(amount: Int) {
        val updated = _uiState.value.progress.copy(gold = engine.gold + amount)
        engine.gold = updated.gold
        viewModelScope.launch {
            repository.saveProgress(updated)
            _uiState.update { it.copy(progress = updated, savedProgress = updated) }
        }
    }

    override fun onXpGained(amount: Int) {
        var prog = _uiState.value.progress.copy(xp = engine.xp + amount)
        var leveled = false
        while (prog.xp >= ItemCatalog.xpRequiredForLevel(prog.level)) {
            prog = prog.copy(
                xp = prog.xp - ItemCatalog.xpRequiredForLevel(prog.level),
                level = prog.level + 1,
                statPoints = prog.statPoints + 2
            )
            leveled = true
        }
        val derived = ItemCatalog.computeDerivedStats(
            prog.level, prog.baseAtk, prog.baseDef, prog.baseMaxHp,
            prog.equippedWeaponId, prog.equippedArmorId,
            prog.mightPoints, prog.guardPoints, prog.vitalityPoints, prog.spiritPoints
        )
        if (leveled) {
            prog = prog.copy(hp = derived.maxHp, mp = derived.maxMp, maxMp = derived.maxMp)
            sound.playLevelUp()
            engine.spawnBurst(engine.playerX, engine.playerY, 20, Color(0xFFF4B942), 3.0f)
            engine.spawnFloatingText(engine.playerX, engine.playerY - 0.7f, "LEVEL ${prog.level}! +2 PTS", Color(0xFFF4B942), isCrit = true)
            val isAr = _uiState.value.language == AppLanguage.AR
            engine.showToast(if (isAr) "مستوى جديد ${prog.level}! (+2 نقاط تطوير)" else "Level Up! Lv.${prog.level} (+2 Stat Pts)")
        }
        engine.level = prog.level
        engine.xp = prog.xp
        engine.xpToNext = ItemCatalog.xpRequiredForLevel(prog.level)
        engine.maxHp = derived.maxHp
        engine.hp = prog.hp
        engine.maxMp = derived.maxMp
        engine.mp = prog.mp
        engine.atk = derived.atk
        engine.def = derived.def
        engine.spellPowerBonus = derived.spellBonus
        engine.statPoints = prog.statPoints
        engine.readyPerksCount = PerkCatalog.readyCount(prog)
        viewModelScope.launch {
            repository.saveProgress(prog)
            _uiState.update { it.copy(progress = prog, savedProgress = prog) }
        }
    }

    override fun onHpChanged(newHp: Int) {
        val updated = _uiState.value.progress.copy(hp = newHp)
        _uiState.update { it.copy(progress = updated) }
    }

    override fun onChestOpened(chest: ChestDef) {
        viewModelScope.launch {
            var items = _uiState.value.inventory
            if (chest.itemId != null) {
                items = repository.addItem(chest.itemId, chest.itemQty)
            }
            val updated = _uiState.value.progress.copy(
                gold = engine.gold + chest.gold,
                openedChestIds = engine.openedChests.joinToString(",")
            )
            repository.saveProgress(updated)
            _uiState.update { it.copy(progress = updated, savedProgress = updated, inventory = items) }
            syncEngineStatsFromState(updated, items)
            val lang = _uiState.value.language
            val isAr = lang == AppLanguage.AR
            val lootName = chest.itemId?.let { ItemCatalog.get(it)?.nameFor(lang) }
            val parts = buildList {
                if (lootName != null) add("${chest.itemQty}x $lootName")
                if (chest.gold > 0) add(if (isAr) "${chest.gold} ذهب" else "${chest.gold} Gold")
            }.joinToString(if (isAr) " و " else " & ")
            engine.setPaused(true)
            _uiState.update {
                it.copy(
                    dialogue = DialogueState(
                        speaker = if (isAr) "صندوق كنز" else chest.label,
                        lines = listOf(
                            if (isAr) "فتحت الصندوق ووجدت: $parts!"
                            else "You opened the chest and found: $parts!"
                        )
                    )
                )
            }
        }
    }

    override fun onGateUnlocked(gateId: String) {
        viewModelScope.launch {
            val items = repository.consumeItem(ItemCatalog.DUNGEON_KEY, 1)
            val updated = _uiState.value.progress.copy(
                unlockedGateIds = engine.unlockedGates.joinToString(",")
            )
            repository.saveProgress(updated)
            _uiState.update { it.copy(progress = updated, savedProgress = updated, inventory = items) }
            syncEngineStatsFromState(updated, items)
            engine.showToast("Ancient iron gate unlocked!")
        }
    }

    override fun onNpcInteracted(npc: NpcDef) {
        engine.setPaused(true)
        val isAr = _uiState.value.language == AppLanguage.AR
        when (npc.kind) {
            NpcKind.ELDER -> {
                val lines = if (engine.bossDefeated) {
                    if (isAr) listOf(
                        "لقد هزمت الحارس الحجري واستعدت أثر الزمرد!",
                        "تحتفي قرية أوكهافن باسمك عبر الوادي بأسره أيها البطل."
                    ) else listOf(
                        "You vanquished the Ancient Golem and reclaimed the Emerald Relic!",
                        "Oakhaven Village sings your name across the valley, hero."
                    )
                } else {
                    if (isAr) listOf(
                        "مرحبًا أيها المغامر! الحارس الحجري القديم يهدد زنزانة الطحلب.",
                        "اتجه شرقًا إلى غابة الهمسات للعثور على مفتاح الزنزانة، وجنوبها يقع كهف الشمس.",
                        "زر الحدّادة برينا لتطوير سلاحك، واسترح عند البئر في أي وقت."
                    ) else listOf(
                        "Greetings, traveler! The Ancient Golem stirs beneath Mossback Dungeon.",
                        "Follow the eastern path into Whispering Woods to find the Dungeon Key, or head south to Sunspire Cavern.",
                        "Visit Smith Brenna to upgrade your blade, or rest by the Healing Well anytime."
                    )
                }
                val updatedProg = _uiState.value.progress.copy(hasTalkedElder = true)
                _uiState.update {
                    it.copy(
                        dialogue = DialogueState(if (isAr) "الحكيم روان" else npc.name, lines, speakerPortraitKey = "elder"),
                        progress = updatedProg
                    )
                }
            }
            NpcKind.BLACKSMITH -> {
                _uiState.update {
                    it.copy(
                        dialogue = DialogueState(
                            speaker = if (isAr) "الحدّادة برينا" else npc.name,
                            lines = if (isAr) listOf("فولاذ متين وجرعات زمردية! هل ترغب في التجارة؟")
                            else listOf("Fine steel and emerald brews! Want to trade your gold?"),
                            opensShopOnClose = true,
                            speakerPortraitKey = "smith"
                        )
                    )
                }
            }
            NpcKind.HERBALIST -> {
                val lines = if (isAr) listOf(
                    "تزهر الزهور بوضوح عند الفجر، وتظهر اليراعات المضيئة كل مساء.",
                    "حطم الجرار الفخارية حول البيوت؛ فقد تخبئ عملات أو جرعات طاقة!"
                ) else listOf(
                    "The valley blooms bright at dawn, and glowing fireflies dance after dusk.",
                    "Try smashing the ceramic pots around the cottages — they hide coins and mana motes!"
                )
                _uiState.update {
                    it.copy(dialogue = DialogueState(if (isAr) "العشّابة ميدو" else npc.name, lines, speakerPortraitKey = "herbalist"))
                }
            }
            NpcKind.GUARD -> {
                val lines = if (isAr) listOf(
                    "استمر في الضغط على زر الدرع لصد ضربات الأعداء!",
                    "وإذا رفعته قبل الضربة مباشرة فستنفذ صدًا مثاليًا يربك العدو!"
                ) else listOf(
                    "Hold your Shield to block incoming monster strikes by 75%!",
                    "Raise it right before impact for a Perfect Parry that stuns your foe!"
                )
                _uiState.update {
                    it.copy(dialogue = DialogueState(if (isAr) "القائد توماس" else npc.name, lines, speakerPortraitKey = "guard"))
                }
            }
            NpcKind.CHILD -> {
                val lines = if (isAr) listOf(
                    "هل جربت الضغط المطوّل على زر السيف لشحن هجمة الإعصار؟",
                    "الأسماك تقفز تحت الجسر، وعند المساء تضيء فوانيس القرية كلها!"
                ) else listOf(
                    "Have you tried holding the Sword button to charge a Spin Attack?",
                    "Fish swim under the bridge by day, and all the lanterns glow warmly at night!"
                )
                _uiState.update {
                    it.copy(dialogue = DialogueState(if (isAr) "بيب الصغير" else npc.name, lines, speakerPortraitKey = "child"))
                }
            }
        }
    }

    override fun onSignRead(sign: SignDef) {
        engine.setPaused(true)
        val isAr = _uiState.value.language == AppLanguage.AR
        val (title, lines) = if (!isAr) {
            sign.title to sign.lines
        } else {
            when (sign.id) {
                "village_east_sign" -> "لوحة الطريق" to listOf(
                    "شرقًا: غابة الهمسات — احذر الهلام والغوبلن!",
                    "شمال الغابة تقع زنزانة الطحلب، وجنوبها كهف الشمس."
                )
                "woods_ruin_sign" -> "حجر قديم" to listOf(
                    "زنزانة الطحلب تقع شمالًا، وكهف الشمس جنوبًا.",
                    "ابحث عن مفتاح الزنزانة شرق الجسر!"
                )
                "dungeon_tablet" -> "لوح الطحلب" to listOf(
                    "خلف البوابة الحديدية يرقد الحارس الحجري القديم.",
                    "استكشف القاعات الجانبية للحصول على عتاد أقوى قبل فتح الختم!"
                )
                "cavern_sign" -> "نقش البلورة" to listOf(
                    "هنا يحرس حارس البلورات شظية القمة الشمسية.",
                    "أطلق تعاويذ الزمرد (MP) لتحطيم درعه البلوري!"
                )
                else -> sign.title to sign.lines
            }
        }
        _uiState.update { it.copy(dialogue = DialogueState(title, lines)) }
    }

    override fun onWellUsed() {
        val updated = _uiState.value.progress.copy(hp = engine.maxHp, mp = engine.maxMp)
        engine.hp = engine.maxHp
        engine.mp = engine.maxMp
        viewModelScope.launch {
            repository.saveProgress(updated)
            _uiState.update { it.copy(progress = updated, savedProgress = updated) }
        }
    }

    override fun onMpChanged(newMp: Int) {
        val updated = _uiState.value.progress.copy(mp = newMp)
        _uiState.update { it.copy(progress = updated) }
    }

    override fun onWardenDefeated() {
        val isAr = _uiState.value.language == AppLanguage.AR
        viewModelScope.launch {
            val items = repository.addItem(ItemCatalog.SUNSPIRE_SHARD, 1)
            val updated = _uiState.value.progress.copy(defeatedWarden = true)
            repository.saveProgress(updated)
            _uiState.update {
                it.copy(
                    progress = updated,
                    savedProgress = updated,
                    inventory = items,
                    dialogue = DialogueState(
                        speaker = if (isAr) "شظية القمة الشمسية" else "Sunspire Shard",
                        lines = if (isAr) listOf(
                            "تحطّم حارس البلورات! حصلت على شظية القمة الشمسية!",
                            "ابحث في الركن الجنوبي الغربي عن سيف لهب الشمس الأسطوري."
                        ) else listOf(
                            "The Crystal Warden shatters! You claimed the Sunspire Shard!",
                            "Search the southwest alcove for the legendary Sunfire Blade."
                        )
                    )
                )
            }
            engine.setPaused(true)
        }
    }

    override fun onQuickItemUsed(itemId: String, targetX: Float, targetY: Float): Boolean {
        val def = ItemCatalog.get(itemId) ?: return false
        val qty = _uiState.value.inventory.firstOrNull { it.itemId == itemId }?.quantity ?: 0
        if (qty <= 0) {
            engine.showToast("Out of ${def.name}!")
            return false
        }
        return if (def.bombDamage > 0) {
            viewModelScope.launch {
                val items = repository.consumeItem(itemId, 1)
                _uiState.update { it.copy(inventory = items) }
                syncEngineStatsFromState(_uiState.value.progress, items)
                engine.spawnBomb(engine.playerX, engine.playerY, targetX, targetY, def.bombDamage)
            }
            true
        } else {
            consumeHealingItem(itemId)
        }
    }

    override fun onBossDefeated() {
        viewModelScope.launch {
            val items = repository.addItem(ItemCatalog.EMERALD_RELIC, 1)
            val updated = _uiState.value.progress.copy(
                defeatedBoss = true,
                claimedRelic = true,
                currentZoneId = engine.zoneId.name,
                posX = engine.playerX,
                posY = engine.playerY
            )
            repository.saveProgress(updated)
            _uiState.update {
                it.copy(
                    progress = updated,
                    savedProgress = updated,
                    inventory = items,
                    activeModal = ActiveModal.VICTORY
                )
            }
            engine.setPaused(true)
        }
    }

    override fun onZoneChanged(zoneId: ZoneId, x: Float, y: Float, facing: Facing) {
        val updated = _uiState.value.progress.copy(
            currentZoneId = zoneId.name,
            posX = x,
            posY = y,
            facing = facing.name,
            hp = engine.hp.coerceAtLeast(1),
            mp = engine.mp.coerceIn(0, engine.maxMp),
            gold = engine.gold,
            keys = engine.keys,
            openedChestIds = engine.openedChests.joinToString(","),
            unlockedGateIds = engine.unlockedGates.joinToString(","),
            defeatedBoss = engine.bossDefeated,
            defeatedWarden = engine.wardenDefeated,
            languageCode = _uiState.value.language.code,
            playTimeSeconds = engine.elapsedPlaySeconds
        )
        viewModelScope.launch {
            repository.saveProgress(updated)
            _uiState.update { it.copy(progress = updated, savedProgress = updated) }
        }
    }

    override fun onEnemyDefeated() {
        val updated = _uiState.value.progress.copy(enemiesDefeated = _uiState.value.progress.enemiesDefeated + 1)
        _uiState.update { it.copy(progress = updated) }
    }

    override fun onPlayerDefeated() {
        engine.setPaused(true)
        _uiState.update { it.copy(activeModal = ActiveModal.DEFEAT) }
    }

    override fun onHapticLight() {
        _haptics.tryEmit(HapticEvent.LIGHT)
    }

    override fun onHapticHeavy() {
        _haptics.tryEmit(HapticEvent.HEAVY)
    }

    override fun onCleared() {
        super.onCleared()
        sound.release()
    }
}
