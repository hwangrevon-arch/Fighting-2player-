package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import com.example.model.FighterState
import com.example.model.HeadStyle
import com.example.model.WeaponType
import com.example.ui.theme.ArenaDeepSlate
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonOrange
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawArenaBackground(
    logicalWidth: Float,
    logicalHeight: Float,
    groundY: Float
) {
    // Deep cyber-arena gradient backdrop
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF0E101D), Color(0xFF171A2E), Color(0xFF0E101D))
        ),
        size = Size(logicalWidth, logicalHeight)
    )

    // Subtle background vertical grid lines
    val gridSpacing = 48f
    var gx = gridSpacing
    while (gx < logicalWidth) {
        drawLine(
            color = Color.White.copy(alpha = 0.04f),
            start = Offset(gx, 0f),
            end = Offset(gx, groundY),
            strokeWidth = 1f
        )
        gx += gridSpacing
    }

    // Ambient center glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(NeonCyan.copy(alpha = 0.12f), Color.Transparent),
            center = Offset(logicalWidth / 2f, groundY - 40f),
            radius = logicalWidth * 0.55f
        ),
        center = Offset(logicalWidth / 2f, groundY - 40f),
        radius = logicalWidth * 0.55f
    )

    // Arena ground platform
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF282C45), Color(0xFF181B2C))
        ),
        topLeft = Offset(0f, groundY),
        size = Size(logicalWidth, 18f)
    )

    // Neon floor line
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(NeonCyan, NeonGold, NeonOrange)
        ),
        start = Offset(0f, groundY),
        end = Offset(logicalWidth, groundY),
        strokeWidth = 2.5f
    )
}

fun DrawScope.drawFighter(p: FighterState) {
    translate(left = p.x, top = p.y) {
        val strokeCol = if (p.hitCooldownMs > 300f) Color.White else p.color

        // 1-second Air Hold countdown ring around stickman
        if (!p.isGrounded && p.airHoldTimerMs > 0f) {
            drawArc(
                color = Color.White.copy(alpha = 0.7f),
                startAngle = -90f,
                sweepAngle = 360f * (p.airHoldTimerMs / 1000f),
                useCenter = false,
                topLeft = Offset(-40f, -76f),
                size = Size(80f, 80f),
                style = Stroke(width = 3f, cap = StrokeCap.Round)
            )
        }

        // Charged ability aura
        if (p.abilityActive) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonCrimson.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(0f, -38f),
                    radius = 52f
                ),
                center = Offset(0f, -38f),
                radius = 52f
            )
        }

        val hipY = -26f
        val shoulderY = -48f
        val headY = -62f

        var lx = -10f
        var ly = 0f
        var rx = 10f
        var ry = 0f
        if (!p.isGrounded) {
            lx = -10f
            ly = -8f
            rx = 12f
            ry = -12f
        } else if (abs(p.vx) > 0.4f) {
            val s = sin(p.walkCycle) * 14f
            lx = -s
            ly = -abs(cos(p.walkCycle)) * 4f
            rx = s
            ry = -abs(sin(p.walkCycle)) * 4f
        }

        // Legs
        drawLine(strokeCol, Offset(0f, hipY), Offset(lx, ly), strokeWidth = 4.5f, cap = StrokeCap.Round)
        drawLine(strokeCol, Offset(0f, hipY), Offset(rx, ry), strokeWidth = 4.5f, cap = StrokeCap.Round)

        // Torso
        drawLine(strokeCol, Offset(0f, hipY), Offset(0f, shoulderY), strokeWidth = 4.5f, cap = StrokeCap.Round)

        // Armor vest
        p.armor.color?.let { armorCol ->
            drawRect(
                color = armorCol,
                topLeft = Offset(-7.5f, shoulderY + 2f),
                size = Size(15f, 18f)
            )
        }

        // Head circle
        drawCircle(color = ArenaDeepSlate, radius = 11f, center = Offset(0f, headY))
        drawCircle(color = strokeCol, radius = 11f, center = Offset(0f, headY), style = Stroke(width = 4f))

        // Head accessory
        when (p.head) {
            HeadStyle.CROWN -> {
                val crownPath = Path().apply {
                    moveTo(-9f, headY - 10f)
                    lineTo(-6f, headY - 19f)
                    lineTo(0f, headY - 12f)
                    lineTo(6f, headY - 19f)
                    lineTo(9f, headY - 10f)
                    close()
                }
                drawPath(crownPath, color = NeonGold)
            }
            HeadStyle.NINJA -> {
                drawRect(
                    color = NeonCrimson,
                    topLeft = Offset(-11f, headY - 6f),
                    size = Size(22f, 4f)
                )
            }
            HeadStyle.HORNS -> {
                drawLine(NeonCrimson, Offset(-7f, headY - 9f), Offset(-13f, headY - 19f), strokeWidth = 3f, cap = StrokeCap.Round)
                drawLine(NeonCrimson, Offset(7f, headY - 9f), Offset(13f, headY - 19f), strokeWidth = 3f, cap = StrokeCap.Round)
            }
            HeadStyle.VISOR -> {
                drawRect(
                    color = NeonEmerald,
                    topLeft = Offset(if (p.facing > 0) 1f else -10f, headY - 4f),
                    size = Size(9f, 4f)
                )
            }
            HeadStyle.KNIGHT -> {
                drawArc(
                    color = Color(0xFFB0BEC5),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(-12f, headY - 14f),
                    size = Size(24f, 24f)
                )
            }
            HeadStyle.NORMAL -> Unit
        }

        if (p.head != HeadStyle.VISOR) {
            drawCircle(
                color = Color.White,
                radius = 2.2f,
                center = Offset(p.facing * 4f, headY - 1f)
            )
        }

        // Off-hand arm
        drawLine(
            color = strokeCol,
            start = Offset(0f, shoulderY + 3f),
            end = Offset(-p.facing * 12f, shoulderY + 15f),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round
        )

        // Weapon arm + weapon rotated by weaponAngle
        translate(left = 0f, top = shoulderY + 4f) {
            val degrees = (p.weaponAngle * 180f / PI.toFloat())
            rotate(degrees = degrees, pivot = Offset.Zero) {
                drawLine(strokeCol, Offset.Zero, Offset(16f, 0f), strokeWidth = 4.5f, cap = StrokeCap.Round)

                val wId = p.weapon.id
                val len = p.weapon.length
                val activeCol = if (p.abilityActive) NeonCrimson else null

                if (p.abilityActive) {
                    drawLine(
                        color = NeonCrimson.copy(alpha = 0.5f),
                        start = Offset(14f, 0f),
                        end = Offset(len + 6f, 0f),
                        strokeWidth = 14f,
                        cap = StrokeCap.Round
                    )
                }

                when {
                    wId == "boxing" -> {
                        drawCircle(
                            color = activeCol ?: NeonCrimson,
                            radius = 12f,
                            center = Offset(24f, 0f)
                        )
                    }
                    p.weapon.type == WeaponType.GUN -> {
                        drawRect(
                            color = activeCol ?: Color(0xFF7F8FA6),
                            topLeft = Offset(14f, -5f),
                            size = Size(len - 18f, 9f)
                        )
                        drawRect(
                            color = Color(0xFF2F3640),
                            topLeft = Offset(14f, 2f),
                            size = Size(7f, 10f)
                        )
                    }
                    wId == "spear" || wId == "trident" -> {
                        drawRect(
                            color = Color(0xFFA1887F),
                            topLeft = Offset(12f, -2.5f),
                            size = Size(len - 24f, 5f)
                        )
                        val tipPath = Path().apply {
                            moveTo(len - 14f, -7f)
                            lineTo(len, 0f)
                            lineTo(len - 14f, 7f)
                            close()
                        }
                        drawPath(tipPath, color = activeCol ?: NeonCyan)
                    }
                    wId == "mace" || wId == "hammer" || wId == "flail" || wId == "mjolnir" -> {
                        drawRect(
                            color = Color(0xFF8D6E63),
                            topLeft = Offset(12f, -3f),
                            size = Size(len - 26f, 6f)
                        )
                        if (wId == "hammer" || wId == "mjolnir") {
                            drawRect(
                                color = activeCol ?: Color(0xFFB2BEC3),
                                topLeft = Offset(len - 22f, -13f),
                                size = Size(18f, 26f)
                            )
                        } else {
                            drawCircle(
                                color = activeCol ?: Color(0xFFB2BEC3),
                                radius = 13f,
                                center = Offset(len - 14f, 0f)
                            )
                            // Spikes for Mace / Flail
                            for (sp in 0 until 6) {
                                val sa = sp * (PI.toFloat() / 3f)
                                drawLine(
                                    color = activeCol ?: Color.White,
                                    start = Offset(len - 14f + cos(sa) * 11f, sin(sa) * 11f),
                                    end = Offset(len - 14f + cos(sa) * 17f, sin(sa) * 17f),
                                    strokeWidth = 2.5f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                    wId == "axe" || wId == "scythe" -> {
                        drawRect(
                            color = Color(0xFF8D6E63),
                            topLeft = Offset(12f, -3f),
                            size = Size(len - 18f, 6f)
                        )
                        drawArc(
                            color = activeCol ?: Color(0xFFDCDDE1),
                            startAngle = -126f,
                            sweepAngle = 162f,
                            useCenter = true,
                            topLeft = Offset(len - 30f, -12f),
                            size = Size(32f, 32f)
                        )
                    }
                    else -> {
                        // Sword, Katana, Dagger, Chainsaw, Laser Saber
                        drawRect(
                            color = Color(0xFF8D6E63),
                            topLeft = Offset(12f, -3f),
                            size = Size(10f, 6f)
                        )
                        drawRect(
                            color = NeonGold,
                            topLeft = Offset(21f, -8f),
                            size = Size(4f, 16f)
                        )
                        val bladeColor = activeCol ?: if (wId == "laser") NeonEmerald else Color(0xFFE0F7FA)
                        val bladePath = Path().apply {
                            moveTo(25f, -4f)
                            lineTo(len, 0f)
                            lineTo(25f, 4f)
                            close()
                        }
                        drawPath(bladePath, color = bladeColor)
                    }
                }
            }
        }
    }
}
