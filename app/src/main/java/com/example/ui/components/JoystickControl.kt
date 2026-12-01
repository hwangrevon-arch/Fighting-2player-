package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.JoystickInput
import com.example.ui.theme.NeonGold
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun ArcadeJoystick(
    accentColor: Color,
    isRotatedPlayer: Boolean,
    testTag: String,
    onInputChanged: (JoystickInput) -> Unit,
    modifier: Modifier = Modifier
) {
    val zoneSize = 114.dp
    val knobSize = 48.dp
    val maxDistPx = with(LocalDensity.current) { 36.dp.toPx() }
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(zoneSize)
            .testTag(testTag)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (isPressed) 0.24f else 0.12f),
                        Color.White.copy(alpha = 0.08f)
                    )
                )
            )
            .border(
                width = 2.dp,
                color = if (isPressed) accentColor else Color.White.copy(alpha = 0.4f),
                shape = CircleShape
            )
            .pointerInput(isRotatedPlayer) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val pointerId = down.id
                    val center = Offset(size.width / 2f, size.height / 2f)

                    fun emitPosition(pos: Offset) {
                        var delta = pos - center
                        val dist = hypot(delta.x, delta.y)
                        if (dist > maxDistPx && dist > 0f) {
                            delta = Offset(delta.x / dist * maxDistPx, delta.y / dist * maxDistPx)
                        }
                        knobOffset = delta
                        val normX = delta.x / maxDistPx
                        val normY = delta.y / maxDistPx
                        // For the 180-rotated top player: pushing visually UP (local dy < 0) jumps UP,
                        // while pushing physically left/right moves & aims in screen direction.
                        val arenaDx = if (isRotatedPlayer) -normX else normX
                        onInputChanged(JoystickInput(active = true, dx = arenaDx, dy = normY))
                    }

                    isPressed = true
                    emitPosition(down.position)

                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == pointerId }
                        if (change == null || !change.pressed) {
                            break
                        }
                        change.consume()
                        emitPosition(change.position)
                    }

                    isPressed = false
                    knobOffset = Offset.Zero
                    onInputChanged(JoystickInput(active = false, dx = 0f, dy = 0f))
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Inner directional guide ring
        Box(
            modifier = Modifier
                .size(64.dp)
                .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
        )

        // Draggable thumb knob
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt())
                }
                .size(knobSize)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color.White, accentColor.copy(alpha = 0.85f))
                    )
                )
                .border(2.dp, Color.White, CircleShape)
        )
    }
}

@Composable
fun AbilityTriggerButton(
    weaponShortName: String,
    abilityTimerMs: Float,
    abilityReady: Boolean,
    abilityActive: Boolean,
    accentGradient: List<Color>,
    testTag: String,
    onTrigger: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "abilityPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(550),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val progress = (abilityTimerMs / 2000f).coerceIn(0f, 1f)
    val remainingSec = ((2000f - abilityTimerMs).coerceAtLeast(0f) / 1000f)

    Box(
        modifier = modifier
            .size(86.dp)
            .scale(if (abilityReady) pulseScale else 1f)
            .testTag(testTag)
            .clip(CircleShape)
            .alpha(if (abilityReady || abilityActive) 1f else 0.72f)
            .background(
                if (abilityReady || abilityActive) {
                    Brush.linearGradient(accentGradient)
                } else {
                    Brush.linearGradient(listOf(Color(0xFF282B3E), Color(0xFF1D1F2E)))
                }
            )
            .border(
                width = 2.5.dp,
                color = if (abilityReady) NeonGold else Color.White.copy(alpha = 0.45f),
                shape = CircleShape
            )
            .pointerInput(abilityReady) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    if (abilityReady) {
                        onTrigger()
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (!abilityReady && !abilityActive) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = accentGradient.first(),
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = 6f, cap = StrokeCap.Round)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = when {
                    abilityActive -> "CHARGED"
                    abilityReady -> "SKILL"
                    else -> weaponShortName.uppercase()
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = when {
                    abilityActive -> "HIT!"
                    abilityReady -> "READY!"
                    else -> String.format("%.1fs", remainingSec)
                },
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                ),
                color = if (abilityReady) NeonGold else Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}
