package com.example

import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.ActiveModal
import com.example.game.AppScreen
import com.example.ui.DefeatOverlay
import com.example.ui.DialogueOverlay
import com.example.ui.GameTopHud
import com.example.ui.GameViewModel
import com.example.ui.GameWorldCanvas
import com.example.ui.HapticEvent
import com.example.ui.InventoryOverlay
import com.example.ui.PauseOverlay
import com.example.ui.ShopOverlay
import com.example.ui.TitleScreen
import com.example.ui.TouchControlsOverlay
import com.example.ui.VictoryOverlay
import com.example.ui.theme.EmeraldValeTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EmeraldValeTheme {
                EmeraldValeApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun EmeraldValeApp(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Forward haptic events to system view feedback
    LaunchedEffect(viewModel) {
        viewModel.haptics.collect { event ->
            val feedback = when (event) {
                HapticEvent.LIGHT -> HapticFeedbackConstants.CLOCK_TICK
                HapticEvent.HEAVY -> HapticFeedbackConstants.LONG_PRESS
            }
            view.performHapticFeedback(feedback)
        }
    }

    // Auto-save & pause cleanly on lifecycle pause/resume
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.onLifecyclePause()
                Lifecycle.Event.ON_RESUME -> viewModel.onLifecycleResume()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Predictable Android Back button behavior across custom overlays and playing screen
    BackHandler(enabled = state.screen == AppScreen.PLAYING) {
        when {
            state.dialogue != null -> viewModel.advanceDialogue()
            state.activeModal == ActiveModal.INVENTORY ||
                state.activeModal == ActiveModal.HERO ||
                state.activeModal == ActiveModal.SHOP ||
                state.activeModal == ActiveModal.QUESTS ||
                state.activeModal == ActiveModal.PAUSE -> viewModel.closeModal()
            state.activeModal == ActiveModal.NONE -> viewModel.openModal(ActiveModal.PAUSE)
            else -> {}
        }
    }

    when (state.screen) {
        AppScreen.TITLE -> {
            TitleScreen(
                savedProgress = state.savedProgress,
                isMuted = state.isMuted,
                language = state.language,
                onContinue = { viewModel.continueSavedGame() },
                onNewGame = { viewModel.startNewGame() },
                onToggleMute = { viewModel.toggleMute() },
                onToggleLanguage = { viewModel.toggleLanguage() }
            )
        }

        AppScreen.PLAYING -> {
            Box(modifier = Modifier.fillMaxSize()) {
                // 1. Live 60fps Pixel Art RPG World
                GameWorldCanvas(
                    engine = viewModel.engine,
                    isCrtEnabled = state.isCrtEnabled,
                    onHudUpdate = { viewModel.updateHud(it) }
                )

                // 1b. Subtle pulsing crimson edge vignette when HP <= 25%
                com.example.ui.LowHpVignetteOverlay(
                    hp = state.hud.hp,
                    maxHp = state.hud.maxHp
                )

                // 2. Compact Ornate Corner-Cluster HUD + Collapsible Mini-Map
                GameTopHud(
                    hud = state.hud,
                    language = state.language,
                    activeQuestCount = viewModel.activeQuestCount(),
                    isMiniMapVisible = state.isMiniMapVisible,
                    miniMap = {
                        com.example.ui.MiniMapWidget(engine = viewModel.engine)
                    },
                    onToggleMiniMap = { viewModel.toggleMiniMapVisible() },
                    onOpenQuestLog = { viewModel.openModal(ActiveModal.QUESTS) },
                    onOpenInventory = { viewModel.openModal(ActiveModal.INVENTORY) },
                    onOpenHeroSheet = { viewModel.openModal(ActiveModal.HERO) },
                    onOpenPause = { viewModel.openModal(ActiveModal.PAUSE) }
                )

                // 3. Ergonomic Curved Action Arc Touch Controls
                if (state.activeModal == ActiveModal.NONE && state.dialogue == null) {
                    TouchControlsOverlay(
                        equippedWeaponId = state.hud.equippedWeaponId ?: state.progress.equippedWeaponId,
                        quickItemId = state.hud.quickItemId,
                        quickItemQty = state.hud.quickItemQty,
                        mp = state.hud.mp,
                        dashCooldownRatio = state.hud.dashCooldownRatio,
                        spellCooldownRatio = state.hud.spellCooldownRatio,
                        spinChargeRatio = state.hud.spinChargeRatio,
                        isBlocking = state.hud.isBlocking,
                        interactPrompt = state.hud.interactPrompt,
                        opacity = state.controlsOpacity,
                        controlScale = state.controlScale,
                        isLeftHanded = state.isLeftHanded,
                        onMoveVector = { dx, dy ->
                            viewModel.engine.moveInputX = dx
                            viewModel.engine.moveInputY = dy
                        },
                        onAttackHoldChanged = { held -> viewModel.engine.setAttackHeld(held) },
                        onBlockChanged = { blocking -> viewModel.engine.setBlocking(blocking) },
                        onSpell = { viewModel.engine.triggerSpell() },
                        onQuickItem = { viewModel.engine.triggerQuickItem() },
                        onDash = { viewModel.engine.triggerDash() },
                        onInteract = { viewModel.engine.triggerInteract() }
                    )
                }

                // 4. Smooth zone transition fade
                if (state.hud.fadeAlpha > 0.01f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF0A140F).copy(alpha = state.hud.fadeAlpha))
                    )
                }

                // 5. Dialogue Box
                state.dialogue?.let { dlg ->
                    DialogueOverlay(
                        language = state.language,
                        dialogue = dlg,
                        onAdvance = { viewModel.advanceDialogue() }
                    )
                }

                // 6. Active Modals
                when (state.activeModal) {
                    ActiveModal.INVENTORY -> {
                        InventoryOverlay(
                            language = state.language,
                            progress = state.progress,
                            inventory = state.inventory,
                            onEquipOrUnequip = { viewModel.equipOrUnequip(it) },
                            onUseItem = { viewModel.useItemFromInventory(it) },
                            onAssignQuickSlot = { viewModel.assignQuickSlot(it) },
                            onDropItem = { viewModel.dropItem(it) },
                            onClose = { viewModel.closeModal() }
                        )
                    }
                    ActiveModal.HERO -> {
                        com.example.ui.CharacterSheetOverlay(
                            language = state.language,
                            progress = state.progress,
                            onAllocateAttribute = { viewModel.allocateAttribute(it) },
                            onUnlockPerk = { viewModel.unlockPerk(it) },
                            onClose = { viewModel.closeModal() }
                        )
                    }
                    ActiveModal.SHOP -> {
                        ShopOverlay(
                            language = state.language,
                            gold = state.progress.gold,
                            inventory = state.inventory,
                            onBuy = { viewModel.buyItem(it) },
                            onSell = { viewModel.sellItem(it) },
                            onClose = { viewModel.closeModal() }
                        )
                    }
                    ActiveModal.QUESTS -> {
                        com.example.ui.QuestLogOverlay(
                            language = state.language,
                            quests = viewModel.buildQuestList(),
                            onClose = { viewModel.closeModal() }
                        )
                    }
                    ActiveModal.PAUSE -> {
                        PauseOverlay(
                            language = state.language,
                            isMuted = state.isMuted,
                            isMusicMuted = state.isMusicMuted,
                            controlsOpacity = state.controlsOpacity,
                            controlScale = state.controlScale,
                            isLeftHanded = state.isLeftHanded,
                            isCrtEnabled = state.isCrtEnabled,
                            onResume = { viewModel.closeModal() },
                            onSave = {
                                viewModel.saveGameNow(showFeedback = true)
                                viewModel.closeModal()
                            },
                            onToggleMute = { viewModel.toggleMute() },
                            onToggleMusicMute = { viewModel.toggleMusicMute() },
                            onToggleLanguage = { viewModel.toggleLanguage() },
                            onToggleLeftHanded = { viewModel.toggleLeftHanded() },
                            onToggleCrt = { viewModel.toggleCrt() },
                            onControlScaleChange = { viewModel.setControlScale(it) },
                            onOpacityChange = { viewModel.setControlsOpacity(it) },
                            onReturnToTitle = { viewModel.returnToTitle() }
                        )
                    }
                    ActiveModal.DEFEAT -> {
                        DefeatOverlay(
                            language = state.language,
                            onRespawn = { viewModel.respawnAtWell() },
                            onReloadSave = { viewModel.reloadLastSave() }
                        )
                    }
                    ActiveModal.VICTORY -> {
                        VictoryOverlay(
                            language = state.language,
                            progress = state.progress,
                            onKeepExploring = { viewModel.closeModal() },
                            onNewGame = { viewModel.startNewGame() }
                        )
                    }
                    ActiveModal.NONE -> {}
                }
            }
        }
    }
}
