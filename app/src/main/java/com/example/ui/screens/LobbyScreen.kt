package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.FighterState
import com.example.model.GameCatalog
import com.example.model.InventoryModalState
import com.example.model.InventoryTab
import com.example.model.PlayerSaveData
import com.example.ui.components.drawFighter
import com.example.ui.theme.ArenaCardBorder
import com.example.ui.theme.ArenaCardSurface
import com.example.ui.theme.ArenaDeepSlate
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun LobbyScreen(
    saveData: PlayerSaveData,
    inventoryModal: InventoryModalState,
    onCycleColor: (Int) -> Unit,
    onCycleHead: (Int) -> Unit,
    onOpenInventory: (Int, InventoryTab) -> Unit,
    onCloseInventory: () -> Unit,
    onEquipWeapon: (Int, String) -> Unit,
    onBuyWeapon: (Int, String, Int) -> Boolean,
    onEquipArmor: (Int, String) -> Unit,
    onBuyArmor: (Int, String, Int) -> Boolean,
    onStartMatch: (Boolean) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "lobbyIdle")
    val playPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "playPulse"
    )
    val idleAngle by infiniteTransition.animateFloat(
        initialValue = -0.38f,
        targetValue = -0.18f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "idleAngle"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF1E2036), ArenaObsidian),
                    radius = 1400f
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.Center),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top HUD
            Surface(
                color = ArenaCardSurface.copy(alpha = 0.85f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ArenaCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SportsKabaddi,
                            contentDescription = "Stickman Duel",
                            tint = NeonCyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(R.string.lobby_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }

                    Surface(
                        color = NeonGold,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("coin_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MonetizationOn,
                                contentDescription = "Coins",
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = saveData.coins.toString(),
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp),
                                color = Color.Black
                            )
                        }
                    }
                }
            }

            // Center Preview Arena & Side Loadouts
            Surface(
                color = Color.Black.copy(alpha = 0.35f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, ArenaCardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 10.dp)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val p1Color = GameCatalog.colors[saveData.p1ColorIdx]
                    val p2Color = GameCatalog.colors[saveData.p2ColorIdx]
                    val p1Head = GameCatalog.heads[saveData.p1HeadIdx]
                    val p2Head = GameCatalog.heads[saveData.p2HeadIdx]
                    val p1Weapon = GameCatalog.findWeapon(saveData.p1WeaponId)
                    val p2Weapon = GameCatalog.findWeapon(saveData.p2WeaponId)
                    val p1Armor = GameCatalog.findArmor(saveData.p1ArmorId)
                    val p2Armor = GameCatalog.findArmor(saveData.p2ArmorId)

                    // Live Stickman Preview Canvas
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val densityScale = density
                        scale(scaleX = densityScale, scaleY = densityScale, pivot = androidx.compose.ui.geometry.Offset.Zero) {
                            val lw = size.width / densityScale
                            val lh = size.height / densityScale

                            drawFighter(
                                FighterState(
                                    id = 1,
                                    x = lw * 0.36f,
                                    y = lh * 0.85f,
                                    color = p1Color.color,
                                    head = p1Head,
                                    weapon = p1Weapon,
                                    armor = p1Armor,
                                    hp = 100,
                                    maxHp = 100,
                                    weaponAngle = idleAngle,
                                    facing = 1
                                )
                            )
                            drawFighter(
                                FighterState(
                                    id = 2,
                                    x = lw * 0.64f,
                                    y = lh * 0.36f,
                                    color = p2Color.color,
                                    head = p2Head,
                                    weapon = p2Weapon,
                                    armor = p2Armor,
                                    hp = 100,
                                    maxHp = 100,
                                    weaponAngle = PI.toFloat() - idleAngle,
                                    facing = -1
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Column: Player 1 Controls
                        PlayerLoadoutColumn(
                            label = "PLAYER 1",
                            labelColor = NeonCyan,
                            colorName = p1Color.name,
                            headName = p1Head.displayName,
                            weaponName = p1Weapon.shortName,
                            armorName = p1Armor.name,
                            playerNum = 1,
                            onCycleColor = { onCycleColor(1) },
                            onCycleHead = { onCycleHead(1) },
                            onOpenWeapons = { onOpenInventory(1, InventoryTab.WEAPONS) },
                            onOpenArmor = { onOpenInventory(1, InventoryTab.ARMORS) }
                        )

                        // Center: PLAY & VS BOT
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(108.dp)
                                    .scale(playPulse)
                                    .testTag("play_2p_button")
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(NeonEmerald, NeonCyan))
                                    )
                                    .border(3.dp, Color.White, CircleShape)
                                    .clickable { onStartMatch(false) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "Play 2 Player Duel",
                                        tint = Color.Black,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.play_2p),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.Black
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { onStartMatch(true) },
                                shape = RoundedCornerShape(22.dp),
                                border = BorderStroke(1.5.dp, NeonGold),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = ArenaCardSurface,
                                    contentColor = NeonGold
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("play_bot_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SmartToy,
                                    contentDescription = "Play vs Bot",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.vs_bot),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        // Right Column: Player 2 Controls
                        PlayerLoadoutColumn(
                            label = "PLAYER 2",
                            labelColor = NeonOrange,
                            colorName = p2Color.name,
                            headName = p2Head.displayName,
                            weaponName = p2Weapon.shortName,
                            armorName = p2Armor.name,
                            playerNum = 2,
                            onCycleColor = { onCycleColor(2) },
                            onCycleHead = { onCycleHead(2) },
                            onOpenWeapons = { onOpenInventory(2, InventoryTab.WEAPONS) },
                            onOpenArmor = { onOpenInventory(2, InventoryTab.ARMORS) }
                        )
                    }
                }
            }

            // Bottom Control Hint
            Text(
                text = stringResource(R.string.lobby_tip),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }

        // Inventory / Shop Modal
        AnimatedVisibility(
            visible = inventoryModal.isOpen,
            enter = fadeIn() + scaleIn(initialScale = 0.95f),
            exit = fadeOut() + scaleOut(targetScale = 0.95f)
        ) {
            InventoryModalOverlay(
                saveData = saveData,
                modalState = inventoryModal,
                onClose = onCloseInventory,
                onEquipWeapon = onEquipWeapon,
                onBuyWeapon = onBuyWeapon,
                onEquipArmor = onEquipArmor,
                onBuyArmor = onBuyArmor
            )
        }
    }
}

@Composable
private fun PlayerLoadoutColumn(
    label: String,
    labelColor: Color,
    colorName: String,
    headName: String,
    weaponName: String,
    armorName: String,
    playerNum: Int,
    onCycleColor: () -> Unit,
    onCycleHead: () -> Unit,
    onOpenWeapons: () -> Unit,
    onOpenArmor: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(106.dp)
            .fillMaxHeight(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = labelColor.copy(alpha = 0.16f),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, labelColor.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = labelColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LoadoutMiniButton(
            icon = Icons.Filled.Palette,
            title = "COLOR",
            value = colorName,
            testTag = "p${playerNum}_color_button",
            onClick = onCycleColor
        )
        Spacer(modifier = Modifier.height(7.dp))
        LoadoutMiniButton(
            icon = Icons.Filled.Face,
            title = "HEAD",
            value = headName,
            testTag = "p${playerNum}_head_button",
            onClick = onCycleHead
        )
        Spacer(modifier = Modifier.height(7.dp))
        LoadoutMiniButton(
            icon = Icons.Filled.Backpack,
            title = "WEAPONS",
            value = weaponName,
            testTag = "p${playerNum}_weapons_button",
            onClick = onOpenWeapons
        )
        Spacer(modifier = Modifier.height(7.dp))
        LoadoutMiniButton(
            icon = Icons.Filled.Shield,
            title = "ARMOR",
            value = armorName,
            testTag = "p${playerNum}_armor_button",
            onClick = onOpenArmor
        )
    }
}

@Composable
private fun LoadoutMiniButton(
    icon: ImageVector,
    title: String,
    value: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = ArenaCardSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, ArenaCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = TextPrimary,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = TextPrimary,
                    maxLines = 1
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = NeonGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun InventoryModalOverlay(
    saveData: PlayerSaveData,
    modalState: InventoryModalState,
    onClose: () -> Unit,
    onEquipWeapon: (Int, String) -> Unit,
    onBuyWeapon: (Int, String, Int) -> Boolean,
    onEquipArmor: (Int, String) -> Unit,
    onBuyArmor: (Int, String, Int) -> Boolean
) {
    BackHandler(enabled = modalState.isOpen) {
        onClose()
    }

    var insufficientMsg by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = ArenaDeepSlate,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.dp, ArenaCardBorder),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "P${modalState.playerNum} ${modalState.tab.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Coins: ${saveData.coins}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonGold
                        )
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(NeonCrimson.copy(alpha = 0.2f))
                            .testTag("close_inventory_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close Inventory",
                            tint = NeonCrimson
                        )
                    }
                }

                insufficientMsg?.let { msg ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = NeonCrimson.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, NeonCrimson),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (modalState.tab == InventoryTab.WEAPONS) {
                        val equippedId = if (modalState.playerNum == 1) saveData.p1WeaponId else saveData.p2WeaponId
                        items(GameCatalog.weapons, key = { it.id }) { weapon ->
                            val unlocked = saveData.unlockedWeapons.contains(weapon.id)
                            val isEq = equippedId == weapon.id
                            InventoryItemCard(
                                title = weapon.name,
                                subtitle = weapon.abilityName,
                                detail = "${weapon.damage} DMG • ${weapon.description}",
                                price = weapon.price,
                                isUnlocked = unlocked,
                                isEquipped = isEq,
                                equippedLabel = "EQUIPPED",
                                actionLabel = "EQUIP",
                                onClick = {
                                    insufficientMsg = null
                                    if (isEq) return@InventoryItemCard
                                    if (unlocked) {
                                        onEquipWeapon(modalState.playerNum, weapon.id)
                                    } else {
                                        val bought = onBuyWeapon(modalState.playerNum, weapon.id, weapon.price)
                                        if (!bought) {
                                            insufficientMsg = "Not enough coins (${weapon.price} needed). Win fights to earn +150 coins!"
                                        }
                                    }
                                }
                            )
                        }
                    } else {
                        val equippedId = if (modalState.playerNum == 1) saveData.p1ArmorId else saveData.p2ArmorId
                        items(GameCatalog.armors, key = { it.id }) { armor ->
                            val unlocked = saveData.unlockedArmors.contains(armor.id)
                            val isEq = equippedId == armor.id
                            InventoryItemCard(
                                title = armor.name,
                                subtitle = armor.description,
                                detail = "Armor Protection",
                                price = armor.price,
                                isUnlocked = unlocked,
                                isEquipped = isEq,
                                equippedLabel = "WORN",
                                actionLabel = "WEAR",
                                onClick = {
                                    insufficientMsg = null
                                    if (isEq) return@InventoryItemCard
                                    if (unlocked) {
                                        onEquipArmor(modalState.playerNum, armor.id)
                                    } else {
                                        val bought = onBuyArmor(modalState.playerNum, armor.id, armor.price)
                                        if (!bought) {
                                            insufficientMsg = "Not enough coins (${armor.price} needed). Win fights to earn +150 coins!"
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InventoryItemCard(
    title: String,
    subtitle: String,
    detail: String,
    price: Int,
    isUnlocked: Boolean,
    isEquipped: Boolean,
    equippedLabel: String,
    actionLabel: String,
    onClick: () -> Unit
) {
    Surface(
        color = if (isEquipped) NeonEmerald.copy(alpha = 0.14f) else ArenaCardSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (isEquipped) 1.5.dp else 1.dp,
            color = if (isEquipped) NeonEmerald else ArenaCardBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onClick,
                enabled = !isEquipped,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        isEquipped -> NeonEmerald
                        isUnlocked -> ArenaCardBorder
                        else -> NeonGold
                    },
                    contentColor = when {
                        isEquipped -> Color.Black
                        isUnlocked -> TextPrimary
                        else -> Color.Black
                    },
                    disabledContainerColor = NeonEmerald,
                    disabledContentColor = Color.Black
                ),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = when {
                        isEquipped -> equippedLabel
                        isUnlocked -> actionLabel
                        else -> "BUY $price"
                    },
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
