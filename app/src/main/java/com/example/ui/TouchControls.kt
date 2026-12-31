package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ItemCatalog
import com.example.game.EntitySpriteAtlas
import com.example.game.InteractPrompt
import com.example.ui.theme.CeruleanGem
import com.example.ui.theme.DarkWood
import com.example.ui.theme.DeepPine
import com.example.ui.theme.EmeraldCrest
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldDark
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.MossBorder
import com.example.ui.theme.MossSlate
import com.example.ui.theme.PixelInk
import com.example.ui.theme.SoftCream
import com.example.ui.theme.WarmWood
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun TouchControlsOverlay(
    equippedWeaponId: String?,
    quickItemId: String?,
    quickItemQty: Int,
    mp: Int,
    dashCooldownRatio: Float,
    spellCooldownRatio: Float,
    spinChargeRatio: Float,
    isBlocking: Boolean,
    interactPrompt: InteractPrompt?,
    opacity: Float,
    controlScale: Float,
    isLeftHanded: Boolean,
    onMoveVector: (Float, Float) -> Unit,
    onAttackHoldChanged: (Boolean) -> Unit,
    onBlockChanged: (Boolean) -> Unit,
    onSpell: () -> Unit,
    onQuickItem: () -> Unit,
    onDash: () -> Unit,
    onInteract: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeScale = controlScale.coerceIn(0.8f, 1.2f)
    val mirror = if (isLeftHanded) -1f else 1f
    val joystickAlign = if (isLeftHanded) Alignment.BottomEnd else Alignment.BottomStart
    val actionAlign = if (isLeftHanded) Alignment.BottomStart else Alignment.BottomEnd

    Box(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .alpha(opacity)
    ) {
        // Movement Joystick (swaps side in Left-Handed mode)
        VirtualJoystick(
            sizeDp = (132f * safeScale).dp,
            onMoveVector = onMoveVector,
            modifier = Modifier
                .align(joystickAlign)
                .testTag("virtual_joystick")
        )

        // Curved Action Arc anchored around equipped sword Attack medallion
        val attackSize = (78f * safeScale).coerceAtLeast(62f).dp
        val satelliteSize = (54f * safeScale).coerceAtLeast(48f).dp
        val itemSize = (56f * safeScale).coerceAtLeast(48f).dp
        val arcBoxSize = (208f * safeScale).coerceAtLeast(172f).dp

        Box(
            modifier = Modifier
                .align(actionAlign)
                .size(width = arcBoxSize, height = arcBoxSize)
        ) {
            // Contextual ornate Interact plaque floats gracefully above the arc
            AnimatedVisibility(
                visible = interactPrompt != null,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
                modifier = Modifier
                    .align(if (isLeftHanded) Alignment.TopStart else Alignment.TopEnd)
                    .offset(y = (-6).dp)
            ) {
                InteractActionButton(
                    label = interactPrompt?.label ?: "",
                    onClick = onInteract,
                    modifier = Modifier.testTag("interact_button")
                )
            }

            // Inner decorative gold guide arc painted subtly behind buttons
            Canvas(modifier = Modifier.fillMaxSize()) {
                val anchorX = if (isLeftHanded) attackSize.toPx() * 0.56f else size.width - attackSize.toPx() * 0.56f
                val anchorY = size.height - attackSize.toPx() * 0.56f
                val arcRadius = 86.dp.toPx() * safeScale
                drawArc(
                    color = HarvestGold.copy(alpha = 0.24f),
                    startAngle = if (isLeftHanded) -88f else 182f,
                    sweepAngle = 86f,
                    useCenter = false,
                    topLeft = Offset(anchorX - arcRadius, anchorY - arcRadius),
                    size = androidx.compose.ui.geometry.Size(arcRadius * 2f, arcRadius * 2f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Primary Attack medallion — tap for 3-hit combo, hold to charge Spin Attack
            AttackActionButton(
                equippedWeaponId = equippedWeaponId,
                sizeDp = attackSize,
                chargeRatio = spinChargeRatio,
                onHoldChanged = onAttackHoldChanged,
                modifier = Modifier
                    .align(if (isLeftHanded) Alignment.BottomStart else Alignment.BottomEnd)
                    .padding(4.dp)
                    .testTag("attack_button")
            )

            // Dash button — top of the curved arc (~12 o'clock from sword)
            DashActionButton(
                sizeDp = satelliteSize,
                cooldownRatio = dashCooldownRatio,
                onClick = onDash,
                modifier = Modifier
                    .align(if (isLeftHanded) Alignment.BottomStart else Alignment.BottomEnd)
                    .offset(
                        x = ((-6f * mirror) * safeScale).dp,
                        y = (-92f * safeScale).dp
                    )
                    .testTag("dash_button")
            )

            // Arcane Spell button — diagonal apex of the curved arc (~10:30 / 1:30)
            SpellActionButton(
                sizeDp = satelliteSize,
                canCast = mp >= 14,
                cooldownRatio = spellCooldownRatio,
                onClick = onSpell,
                modifier = Modifier
                    .align(if (isLeftHanded) Alignment.BottomStart else Alignment.BottomEnd)
                    .offset(
                        x = ((-72f * mirror) * safeScale).dp,
                        y = (-72f * safeScale).dp
                    )
                    .testTag("spell_button")
            )

            // Quick Item button — left base of the curved arc (~9 o'clock / 3 o'clock)
            QuickItemActionButton(
                sizeDp = itemSize,
                itemId = quickItemId,
                qty = quickItemQty,
                onClick = onQuickItem,
                modifier = Modifier
                    .align(if (isLeftHanded) Alignment.BottomStart else Alignment.BottomEnd)
                    .offset(
                        x = ((-96f * mirror) * safeScale).dp,
                        y = (-6f * safeScale).dp
                    )
                    .testTag("quick_item_button")
            )

            // Shield Block / Parry medallion tucked cleanly beside the quick slot
            ShieldActionButton(
                sizeDp = satelliteSize,
                isBlocking = isBlocking,
                onBlockChanged = onBlockChanged,
                modifier = Modifier
                    .align(if (isLeftHanded) Alignment.BottomStart else Alignment.BottomEnd)
                    .offset(
                        x = ((-152f * mirror) * safeScale).dp,
                        y = (-4f * safeScale).dp
                    )
                    .testTag("shield_button")
            )
        }
    }
}

@Composable
private fun VirtualJoystick(
    sizeDp: Dp,
    onMoveVector: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val knobSize = (sizeDp * 0.40f).coerceAtLeast(48.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(sizeDp)
            .semantics { contentDescription = "Movement joystick" }
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0x661C2E24), Color(0xAA0C1510))
                )
            )
            .border(3.dp, WarmWood, CircleShape)
            .padding(2.dp)
            .border(1.5.dp, HarvestGold.copy(alpha = 0.85f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val delta = offset - center
                        val dist = hypot(delta.x, delta.y)
                        val radius = size.width * 0.34f
                        val clamped = if (dist > radius) delta * (radius / dist) else delta
                        knobOffset = clamped
                        onMoveVector(clamped.x / radius, clamped.y / radius)
                    },
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onMoveVector(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onMoveVector(0f, 0f)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val delta = change.position - center
                        val dist = hypot(delta.x, delta.y)
                        val radius = (size.width * 0.34f).coerceAtLeast(40f)
                        val clamped = if (dist > radius) delta * (radius / dist) else delta
                        knobOffset = clamped
                        onMoveVector(clamped.x / radius, clamped.y / radius)
                    }
                )
            }
    ) {
        // Ornate directional compass ticks
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.width * 0.38f
            val innerR = size.width * 0.25f
            drawCircle(
                color = HarvestGold.copy(alpha = 0.16f),
                radius = innerR,
                center = c,
                style = Stroke(width = 2f)
            )
            val tickColor = HarvestGold.copy(alpha = 0.65f)
            drawCircle(tickColor, radius = 4f, center = Offset(c.x, c.y - r))
            drawCircle(tickColor, radius = 4f, center = Offset(c.x, c.y + r))
            drawCircle(tickColor, radius = 4f, center = Offset(c.x - r, c.y))
            drawCircle(tickColor, radius = 4f, center = Offset(c.x + r, c.y))
        }

        // Brass & emerald thumb knob
        Box(
            modifier = Modifier
                .offset { IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt()) }
                .size(knobSize)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(EmeraldCrest.copy(alpha = 0.94f), EmeraldDeep.copy(alpha = 0.96f))
                    )
                )
                .border(2.5.dp, HarvestGold, CircleShape)
        )
    }
}

@Composable
private fun AttackActionButton(
    equippedWeaponId: String?,
    sizeDp: Dp,
    chargeRatio: Float,
    onHoldChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    val weaponDef = ItemCatalog.get(equippedWeaponId)
    val weaponSpriteKey = weaponDef?.spriteKey ?: "item_rusty_blade"
    val swordIcon = EntitySpriteAtlas.itemIcons[weaponSpriteKey]
    val isSunfire = equippedWeaponId == ItemCatalog.SUNFIRE_BLADE
    val isEmerald = equippedWeaponId == ItemCatalog.EMERALD_BLADE

    val outerGlow = when {
        chargeRatio >= 0.99f -> Color.White
        isSunfire -> Color(0xFFFFD166)
        isEmerald -> EmeraldCrest
        else -> HarvestGold
    }
    val innerTop = when {
        isSunfire -> Color(0xFF7A4B16)
        isEmerald -> EmeraldDeep
        else -> WarmWood
    }
    val innerBottom = when {
        isSunfire -> Color(0xFF3E2208)
        isEmerald -> Color(0xFF0A4732)
        else -> DarkWood
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(sizeDp)
            .scale(if (pressed) 0.92f else 1f)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(innerTop, innerBottom)
                )
            )
            .border(3.dp, PixelInk, CircleShape)
            .padding(2.dp)
            .border(2.5.dp, outerGlow, CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        onHoldChanged(true)
                        try {
                            tryAwaitRelease()
                        } finally {
                            pressed = false
                            onHoldChanged(false)
                        }
                    }
                )
            }
            .semantics { contentDescription = weaponDef?.name?.let { "Attack or hold to spin with $it" } ?: "Attack with sword" }
    ) {
        if (chargeRatio > 0.04f) {
            Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                drawArc(
                    color = if (chargeRatio >= 0.99f) Color(0xFFFFE585) else EmeraldCrest,
                    startAngle = -90f,
                    sweepAngle = chargeRatio * 360f,
                    useCenter = false,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
        if (swordIcon != null) {
            Image(
                bitmap = swordIcon,
                contentDescription = null,
                modifier = Modifier.size(sizeDp * 0.58f),
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.None
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                tint = SoftCream,
                modifier = Modifier.size(sizeDp * 0.45f)
            )
        }
    }
}

@Composable
private fun ShieldActionButton(
    sizeDp: Dp,
    isBlocking: Boolean,
    onBlockChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(sizeDp)
            .scale(if (isBlocking) 0.91f else 1f)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = if (isBlocking) {
                        listOf(Color(0xFF1D6E94), Color(0xFF0A3B54))
                    } else {
                        listOf(Color(0xFF334E5C), Color(0xFF182730))
                    }
                )
            )
            .border(2.5.dp, PixelInk, CircleShape)
            .padding(2.dp)
            .border(2.dp, if (isBlocking) Color(0xFF9EE7FF) else CeruleanGem.copy(alpha = 0.8f), CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onBlockChanged(true)
                        try {
                            tryAwaitRelease()
                        } finally {
                            onBlockChanged(false)
                        }
                    }
                )
            }
            .semantics { contentDescription = "Hold to block or parry with shield" }
    ) {
        Icon(
            imageVector = Icons.Filled.Shield,
            contentDescription = null,
            tint = if (isBlocking) Color.White else Color(0xFF9EE7FF),
            modifier = Modifier.size(sizeDp * 0.50f)
        )
    }
}

@Composable
private fun QuickItemActionButton(
    sizeDp: Dp,
    itemId: String?,
    qty: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val def = ItemCatalog.get(itemId)
    val icon = def?.let { EntitySpriteAtlas.itemIcons[it.spriteKey] }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(sizeDp)
            .scale(if (pressed) 0.91f else 1f)
            .clip(CircleShape)
            .background(Brush.radialGradient(colors = listOf(MossSlate, DeepPine)))
            .border(2.5.dp, PixelInk, CircleShape)
            .padding(2.dp)
            .border(2.dp, if (qty > 0) HarvestGold else MossBorder, CircleShape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .semantics { contentDescription = def?.name ?: "Quick item slot" }
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = null,
                modifier = Modifier
                    .size(sizeDp * 0.56f)
                    .alpha(if (qty > 0) 1f else 0.35f),
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.None
            )
        } else {
            Text(
                text = "ITEM",
                style = MaterialTheme.typography.labelMedium,
                color = SoftCream.copy(alpha = 0.6f),
                fontSize = 7.sp
            )
        }
        if (def != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (qty > 0) HarvestGold else DarkWood)
                    .border(1.5.dp, PixelInk, CircleShape)
            ) {
                Text(
                    text = qty.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (qty > 0) PixelInk else SoftCream,
                    fontSize = 9.sp,
                    lineHeight = 10.sp
                )
            }
        }
    }
}

@Composable
private fun DashActionButton(
    sizeDp: Dp,
    cooldownRatio: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(sizeDp)
            .scale(if (pressed) 0.91f else 1f)
            .clip(CircleShape)
            .background(Brush.radialGradient(colors = listOf(Color(0xFF1A3A3A), DeepPine)))
            .border(2.dp, PixelInk, CircleShape)
            .padding(2.dp)
            .border(2.dp, CeruleanGem.copy(alpha = if (cooldownRatio <= 0f) 0.95f else 0.35f), CircleShape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .semantics { contentDescription = "Dash dodge" }
    ) {
        if (cooldownRatio > 0f) {
            Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                drawArc(
                    color = CeruleanGem,
                    startAngle = -90f,
                    sweepAngle = 360f * (1f - cooldownRatio),
                    useCenter = false,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
        Icon(
            imageVector = Icons.Filled.FlashOn,
            contentDescription = null,
            tint = if (cooldownRatio <= 0f) CeruleanGem else CeruleanGem.copy(alpha = 0.4f),
            modifier = Modifier.size(sizeDp * 0.48f)
        )
    }
}

@Composable
private fun SpellActionButton(
    sizeDp: Dp,
    canCast: Boolean,
    cooldownRatio: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val ready = canCast && cooldownRatio <= 0f

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(sizeDp)
            .scale(if (pressed) 0.91f else 1f)
            .clip(CircleShape)
            .background(Brush.radialGradient(colors = listOf(Color(0xFF2D1E45), Color(0xFF140D22))))
            .border(2.dp, PixelInk, CircleShape)
            .padding(2.dp)
            .border(2.dp, if (ready) Color(0xFFC084FC) else MossBorder, CircleShape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .semantics { contentDescription = "Cast arcane bolt (14 MP)" }
    ) {
        if (cooldownRatio > 0f) {
            Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                drawArc(
                    color = Color(0xFFC084FC),
                    startAngle = -90f,
                    sweepAngle = 360f * (1f - cooldownRatio),
                    useCenter = false,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
        Icon(
            imageVector = Icons.Filled.Bolt,
            contentDescription = null,
            tint = if (ready) Color(0xFFE9D5FF) else Color(0xFF6B5B82),
            modifier = Modifier.size(sizeDp * 0.46f)
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = 2.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (canCast) Color(0xFF7E22CE) else Color(0xFF2C2338))
                .border(1.dp, PixelInk, RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp, vertical = 0.5.dp)
        ) {
            Text(
                text = "14",
                style = MaterialTheme.typography.labelSmall,
                color = if (canCast) SoftCream else Color(0xFF8C7BA0),
                fontSize = 8.sp,
                lineHeight = 9.sp
            )
        }
    }
}

@Composable
private fun InteractActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(48.dp)
            .ornateWoodFrame(
                cornerRadius = 10.dp,
                borderColor = Color(0xFFFFE585),
                fillTop = HarvestGold,
                fillBottom = GoldDark,
                innerWell = null,
                showRivets = true
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.TouchApp,
            contentDescription = null,
            tint = PixelInk,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = PixelInk
        )
    }
}
