package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.JoystickInput
import com.example.model.ArenaUiState
import com.example.model.GamePhase
import com.example.ui.GameViewModel
import com.example.ui.components.AbilityTriggerButton
import com.example.ui.components.ArcadeJoystick
import com.example.ui.components.drawArenaBackground
import com.example.ui.components.drawFighter
import com.example.ui.theme.ArenaCardBorder
import com.example.ui.theme.ArenaCardSurface
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.TextPrimary
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ArenaScreen(
    arenaState: ArenaUiState,
    onArenaSizeChanged: (Float, Float) -> Unit,
    onStepSimulation: (Float) -> GameViewModel.StepFeedback,
    onJoystickInput: (Int, JoystickInput) -> Unit,
    onTriggerAbility: (Int) -> Unit,
    onRematch: () -> Unit,
    onReturnToLobby: () -> Unit
) {
    BackHandler {
        onReturnToLobby()
    }

    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()

    LaunchedEffect(arenaState.phase) {
        if (arenaState.phase == GamePhase.LOBBY) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dtMs = ((now - lastNanos) / 1_000_000f).coerceIn(1f, 50f)
            lastNanos = now
            val feedback = onStepSimulation(dtMs)
            if (feedback.impactOccurred || feedback.abilityUsed) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E101D))
    ) {
        val logicalW = maxWidth.value
        val logicalH = maxHeight.value

        LaunchedEffect(logicalW, logicalH) {
            onArenaSizeChanged(logicalW, logicalH)
        }

        // Full-Screen 2D Battle Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val densityScale = density
            val shakeX = if (arenaState.shakeTimeMs > 0f) (Random.nextFloat() - 0.5f) * 9f else 0f
            val shakeY = if (arenaState.shakeTimeMs > 0f) (Random.nextFloat() - 0.5f) * 9f else 0f

            scale(scaleX = densityScale, scaleY = densityScale, pivot = Offset.Zero) {
                translate(left = shakeX, top = shakeY) {
                    drawArenaBackground(
                        logicalWidth = arenaState.arenaWidth,
                        logicalHeight = arenaState.arenaHeight,
                        groundY = arenaState.groundY
                    )

                    // Weapon swing slash trails
                    arenaState.slashTrails.forEach { trail ->
                        val endX = trail.x + cos(trail.angle) * trail.length
                        val endY = trail.y + sin(trail.angle) * trail.length
                        drawLine(
                            color = trail.color.copy(alpha = 0.35f * trail.life),
                            start = Offset(trail.x, trail.y),
                            end = Offset(endX, endY),
                            strokeWidth = 10f * trail.life,
                            cap = StrokeCap.Round
                        )
                    }

                    arenaState.p1?.let { drawFighter(it) }
                    arenaState.p2?.let { drawFighter(it) }

                    // Projectiles
                    arenaState.projectiles.forEach { b ->
                        drawCircle(
                            color = b.color.copy(alpha = 0.35f),
                            radius = b.radius * 1.7f,
                            center = Offset(b.x, b.y)
                        )
                        drawCircle(
                            color = b.color,
                            radius = b.radius,
                            center = Offset(b.x, b.y)
                        )
                    }

                    // Lightning strikes (Thor Hammer)
                    arenaState.lightnings.forEach { l ->
                        val bolt = Path().apply {
                            moveTo(l.x, 0f)
                            lineTo(l.x - 16f, arenaState.groundY * 0.38f)
                            lineTo(l.x + 16f, arenaState.groundY * 0.68f)
                            lineTo(l.x, arenaState.groundY)
                        }
                        drawPath(
                            path = bolt,
                            color = NeonCyan.copy(alpha = l.life),
                            style = Stroke(width = 6f, cap = StrokeCap.Round)
                        )
                    }

                    // Impact particles
                    arenaState.particles.forEach { pt ->
                        drawCircle(
                            color = pt.color.copy(alpha = pt.life.coerceIn(0f, 1f)),
                            radius = pt.size,
                            center = Offset(pt.x, pt.y)
                        )
                    }

                    // Floating combat popups ("ONE SHOT!", "HALF HP!", "-15")
                    arenaState.floatingTexts.forEach { ft ->
                        val measured = textMeasurer.measure(
                            text = ft.text,
                            style = TextStyle(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ft.color.copy(alpha = ft.life.coerceIn(0f, 1f))
                            )
                        )
                        drawText(
                            textLayoutResult = measured,
                            topLeft = Offset(
                                (ft.x - measured.size.width / 2f).coerceIn(8f, arenaState.arenaWidth - measured.size.width - 8f),
                                ft.y.coerceAtLeast(16f)
                            )
                        )
                    }
                }
            }
        }

        // TOP HALF: PLAYER 2 ROTATED 180 DEGREES (Split-screen Rotated Phone)
        arenaState.p2?.let { p2 ->
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .graphicsLayer { rotationZ = 180f }
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArcadeJoystick(
                        accentColor = p2.color,
                        isRotatedPlayer = true,
                        testTag = "p2_joystick",
                        onInputChanged = { onJoystickInput(2, it) }
                    )

                    AbilityTriggerButton(
                        weaponShortName = p2.weapon.shortName,
                        abilityTimerMs = p2.abilityTimerMs,
                        abilityReady = p2.abilityReady,
                        abilityActive = p2.abilityActive,
                        accentGradient = listOf(NeonOrange, NeonCrimson),
                        testTag = "p2_ability_button",
                        onTrigger = { onTriggerAbility(2) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                FighterHealthBar(
                    label = if (arenaState.vsBot) "BOT" else "P2",
                    hp = p2.hp,
                    maxHp = p2.maxHp,
                    accentColor = p2.color,
                    weaponName = p2.weapon.shortName
                )
            }
        }

        // CENTER-RIGHT: Quick Home / Lobby button
        Surface(
            onClick = onReturnToLobby,
            color = ArenaCardSurface.copy(alpha = 0.85f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, ArenaCardBorder),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp)
                .height(48.dp)
                .testTag("arena_lobby_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Home,
                    contentDescription = "Return to Lobby",
                    tint = TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "LOBBY",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
        }

        // BOTTOM HALF: PLAYER 1 NORMAL ORIENTATION
        arenaState.p1?.let { p1 ->
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FighterHealthBar(
                    label = "P1",
                    hp = p1.hp,
                    maxHp = p1.maxHp,
                    accentColor = p1.color,
                    weaponName = p1.weapon.shortName
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArcadeJoystick(
                        accentColor = p1.color,
                        isRotatedPlayer = false,
                        testTag = "p1_joystick",
                        onInputChanged = { onJoystickInput(1, it) }
                    )

                    AbilityTriggerButton(
                        weaponShortName = p1.weapon.shortName,
                        abilityTimerMs = p1.abilityTimerMs,
                        abilityReady = p1.abilityReady,
                        abilityActive = p1.abilityActive,
                        accentGradient = listOf(NeonCyan, Color(0xFF0072FF)),
                        testTag = "p1_ability_button",
                        onTrigger = { onTriggerAbility(1) }
                    )
                }
            }
        }

        // MATCH OVER OVERLAY
        AnimatedVisibility(
            visible = arenaState.phase == GamePhase.MATCH_OVER,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val winnerText = when {
                arenaState.winnerId == 2 && arenaState.vsBot -> "BOT WINS!"
                arenaState.winnerId == 2 -> "PLAYER 2 WINS!"
                else -> "PLAYER 1 WINS!"
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.84f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = ArenaCardSurface,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(2.dp, NeonGold),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Winner Trophy",
                            tint = NeonGold,
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = winnerText,
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "+${arenaState.lastRewardCoins} Coins Earned!",
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonGold
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = onRematch,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonEmerald,
                                contentColor = Color.Black
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("rematch_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Rematch"
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.rematch),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = onReturnToLobby,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonGold,
                                contentColor = Color.Black
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("post_match_lobby_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Home,
                                contentDescription = "Lobby and Shop"
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.back_to_lobby),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FighterHealthBar(
    label: String,
    hp: Int,
    maxHp: Int,
    accentColor: Color,
    weaponName: String
) {
    val ratio = if (maxHp > 0) (hp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f) else 0f
    val barColor = if (ratio > 0.4f) NeonEmerald else NeonCrimson

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$label • $weaponName",
                style = MaterialTheme.typography.labelMedium,
                color = accentColor
            )
            Text(
                text = "$hp / $maxHp HP",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(Color(0xFF282B3E))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio)
                    .height(14.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(barColor, barColor.copy(alpha = 0.75f))
                        )
                    )
            )
        }
    }
}
