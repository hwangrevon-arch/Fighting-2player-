package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.model.ArenaUiState
import com.example.model.FighterState
import com.example.model.FloatingText
import com.example.model.GameCatalog
import com.example.model.GamePhase
import com.example.model.LightningStrike
import com.example.model.Particle
import com.example.model.PlayerSaveData
import com.example.model.Projectile
import com.example.model.SlashTrail
import com.example.model.WeaponType
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.NeonPurple
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

data class JoystickInput(
    val active: Boolean = false,
    val dx: Float = 0f,
    val dy: Float = 0f
)

data class CombatTickOutput(
    val state: ArenaUiState,
    val matchJustEnded: Boolean = false,
    val impactOccurred: Boolean = false,
    val abilityUsed: Boolean = false
)

class CombatEngine {

    private var botTimerMs: Float = 0f
    private var delayedShots: MutableList<DelayedShot> = mutableListOf()

    private data class DelayedShot(
        val ownerId: Int,
        var delayMs: Float,
        val angleOffset: Float,
        val speed: Float,
        val dmg: Int,
        val color: Color,
        val radius: Float
    )

    fun createNewMatch(
        saveData: PlayerSaveData,
        vsBot: Boolean,
        arenaWidth: Float,
        arenaHeight: Float
    ): ArenaUiState {
        botTimerMs = 0f
        delayedShots.clear()
        val groundY = arenaHeight * 0.58f
        val p1 = createFighter(
            id = 1,
            x = arenaWidth * 0.24f,
            groundY = groundY,
            saveData = saveData
        )
        val p2 = createFighter(
            id = 2,
            x = arenaWidth * 0.76f,
            groundY = groundY,
            saveData = saveData
        )
        return ArenaUiState(
            phase = GamePhase.PLAYING,
            vsBot = vsBot,
            arenaWidth = arenaWidth,
            arenaHeight = arenaHeight,
            groundY = groundY,
            p1 = p1,
            p2 = p2
        )
    }

    private fun createFighter(
        id: Int,
        x: Float,
        groundY: Float,
        saveData: PlayerSaveData
    ): FighterState {
        val color = if (id == 1) {
            GameCatalog.colors[saveData.p1ColorIdx].color
        } else {
            GameCatalog.colors[saveData.p2ColorIdx].color
        }
        val head = if (id == 1) {
            GameCatalog.heads[saveData.p1HeadIdx]
        } else {
            GameCatalog.heads[saveData.p2HeadIdx]
        }
        val weapon = GameCatalog.findWeapon(if (id == 1) saveData.p1WeaponId else saveData.p2WeaponId)
        val armor = GameCatalog.findArmor(if (id == 1) saveData.p1ArmorId else saveData.p2ArmorId)
        val totalHp = 100 + armor.bonusHp
        return FighterState(
            id = id,
            x = x,
            y = groundY,
            color = color,
            head = head,
            weapon = weapon,
            armor = armor,
            hp = totalHp,
            maxHp = totalHp,
            weaponAngle = if (id == 1) 0f else PI.toFloat(),
            facing = if (id == 1) 1 else -1
        )
    }

    fun step(
        current: ArenaUiState,
        dtMs: Float,
        p1Joy: JoystickInput,
        p2Joy: JoystickInput,
        p1AbilityRequested: Boolean,
        p2AbilityRequested: Boolean
    ): CombatTickOutput {
        if (current.phase == GamePhase.LOBBY) return CombatTickOutput(current)

        val p1Init = current.p1 ?: return CombatTickOutput(current)
        val p2Init = current.p2 ?: return CombatTickOutput(current)

        val clampedDt = dtMs.coerceIn(1f, 50f)
        val timeScale = clampedDt / 16.67f

        var p1 = p1Init
        var p2 = p2Init
        val projectiles = current.projectiles.toMutableList()
        val particles = current.particles.toMutableList()
        val lightnings = current.lightnings.toMutableList()
        val floatingTexts = current.floatingTexts.toMutableList()
        val slashTrails = current.slashTrails.toMutableList()
        var shakeTimeMs = max(0f, current.shakeTimeMs - clampedDt)
        var impactOccurred = false
        var abilityUsed = false
        var matchEnded = false
        var winnerId = current.winnerId
        var phase = current.phase
        var rewardCoins = current.lastRewardCoins

        if (phase == GamePhase.PLAYING) {
            var effectiveP2Joy = p2Joy
            var botAbilityReq = p2AbilityRequested

            if (current.vsBot) {
                val (botJoy, botSkill) = computeBotInput(p1, p2, clampedDt)
                effectiveP2Joy = botJoy
                botAbilityReq = botAbilityReq || botSkill
            }

            if (p1AbilityRequested && p1.abilityReady) {
                val res = activateAbility(p1, p2, projectiles, particles, lightnings, floatingTexts)
                p1 = res.user
                p2 = res.enemy
                if (res.impacted) {
                    shakeTimeMs = 170f
                    impactOccurred = true
                }
                abilityUsed = true
            }

            if (botAbilityReq && p2.abilityReady && p2.hp > 0) {
                val res = activateAbility(p2, p1, projectiles, particles, lightnings, floatingTexts)
                p2 = res.user
                p1 = res.enemy
                if (res.impacted) {
                    shakeTimeMs = 170f
                    impactOccurred = true
                }
                abilityUsed = true
            }

            // Process delayed burst shots (e.g., Pistol triple shot)
            val shotIter = delayedShots.iterator()
            while (shotIter.hasNext()) {
                val shot = shotIter.next()
                shot.delayMs -= clampedDt
                if (shot.delayMs <= 0f) {
                    val owner = if (shot.ownerId == 1) p1 else p2
                    projectiles += createBullet(owner, shot.angleOffset, shot.speed, shot.dmg, shot.color, shot.radius)
                    shotIter.remove()
                }
            }

            // Update fighters
            val u1 = updateFighter(
                p = p1,
                joy = p1Joy,
                dtMs = clampedDt,
                timeScale = timeScale,
                groundY = current.groundY,
                arenaWidth = current.arenaWidth,
                projectiles = projectiles,
                particles = particles,
                slashTrails = slashTrails
            )
            p1 = u1.fighter
            if (u1.landedSlam) {
                shakeTimeMs = max(shakeTimeMs, 110f)
                impactOccurred = true
            }

            val u2 = updateFighter(
                p = p2,
                joy = effectiveP2Joy,
                dtMs = clampedDt,
                timeScale = timeScale,
                groundY = current.groundY,
                arenaWidth = current.arenaWidth,
                projectiles = projectiles,
                particles = particles,
                slashTrails = slashTrails
            )
            p2 = u2.fighter
            if (u2.landedSlam) {
                shakeTimeMs = max(shakeTimeMs, 110f)
                impactOccurred = true
            }

            // Update projectiles
            val projIter = projectiles.listIterator()
            while (projIter.hasNext()) {
                val b = projIter.next()
                val nx = b.x + b.vx * timeScale
                val ny = b.y + b.vy * timeScale
                val nLife = b.life - 1
                val target = if (b.ownerId == 1) p2 else p1
                val attacker = if (b.ownerId == 1) p1 else p2

                if (hypot(nx - target.x, ny - (target.y - 36f)) < target.hitRadius + b.radius) {
                    val dmgResult = applyDamage(
                        attacker = attacker,
                        defender = target,
                        dmg = b.dmg,
                        knockback = 8f,
                        particleColor = b.color,
                        particles = particles,
                        floatingTexts = floatingTexts,
                        labelOverride = null
                    )
                    if (b.ownerId == 1) p2 = dmgResult else p1 = dmgResult
                    shakeTimeMs = max(shakeTimeMs, 130f)
                    impactOccurred = true
                    projIter.remove()
                    continue
                }
                if (nLife <= 0 || nx < 0f || nx > current.arenaWidth || ny > current.groundY) {
                    projIter.remove()
                } else {
                    projIter.set(b.copy(x = nx, y = ny, life = nLife))
                }
            }

            // Melee weapon hits: P1 -> P2, P2 -> P1
            val hit1 = checkMeleeHit(p1, p2, particles, floatingTexts)
            if (hit1 != null) {
                p1 = hit1.attacker
                p2 = hit1.defender
                shakeTimeMs = max(shakeTimeMs, hit1.shakeMs)
                impactOccurred = true
            }

            if (p2.hp > 0) {
                val hit2 = checkMeleeHit(p2, p1, particles, floatingTexts)
                if (hit2 != null) {
                    p2 = hit2.attacker
                    p1 = hit2.defender
                    shakeTimeMs = max(shakeTimeMs, hit2.shakeMs)
                    impactOccurred = true
                }
            }

            // Check knockout
            if (p1.hp <= 0 || p2.hp <= 0) {
                phase = GamePhase.MATCH_OVER
                winnerId = if (p2.hp <= 0) 1 else 2
                rewardCoins = 150
                matchEnded = true
                delayedShots.clear()
            }
        }

        // Update VFX
        val ptIter = particles.listIterator()
        while (ptIter.hasNext()) {
            val pt = ptIter.next()
            val nLife = pt.life - 0.04f * timeScale
            if (nLife <= 0f) {
                ptIter.remove()
            } else {
                ptIter.set(
                    pt.copy(
                        x = pt.x + pt.vx * timeScale,
                        y = pt.y + pt.vy * timeScale,
                        life = nLife
                    )
                )
            }
        }

        val lIter = lightnings.listIterator()
        while (lIter.hasNext()) {
            val l = lIter.next()
            val nLife = l.life - 0.06f * timeScale
            if (nLife <= 0f) lIter.remove() else lIter.set(l.copy(life = nLife))
        }

        val ftIter = floatingTexts.listIterator()
        while (ftIter.hasNext()) {
            val ft = ftIter.next()
            val nLife = ft.life - 0.025f * timeScale
            if (nLife <= 0f) {
                ftIter.remove()
            } else {
                ftIter.set(ft.copy(y = ft.y - 0.8f * timeScale, life = nLife))
            }
        }

        val trIter = slashTrails.listIterator()
        while (trIter.hasNext()) {
            val tr = trIter.next()
            val nLife = tr.life - 0.12f * timeScale
            if (nLife <= 0f) trIter.remove() else trIter.set(tr.copy(life = nLife))
        }

        return CombatTickOutput(
            state = current.copy(
                phase = phase,
                p1 = p1,
                p2 = p2,
                projectiles = projectiles,
                particles = particles,
                lightnings = lightnings,
                floatingTexts = floatingTexts,
                slashTrails = slashTrails,
                shakeTimeMs = shakeTimeMs,
                winnerId = winnerId,
                lastRewardCoins = rewardCoins
            ),
            matchJustEnded = matchEnded,
            impactOccurred = impactOccurred,
            abilityUsed = abilityUsed
        )
    }

    private fun computeBotInput(p1: FighterState, p2: FighterState, dtMs: Float): Pair<JoystickInput, Boolean> {
        botTimerMs += dtMs
        val dxToEnemy = p1.x - p2.x
        val dist = abs(dxToEnemy)

        val moveDx = if (dist > 68f) {
            if (dxToEnemy > 0f) 0.85f else -0.85f
        } else {
            sin(botTimerMs * 0.006f) * 0.6f
        }

        val baseAngle = if (dxToEnemy > 0f) 0f else PI.toFloat()
        val swingAngle = baseAngle + sin(botTimerMs * 0.015f) * 1.25f
        var aimDy = sin(swingAngle)
        val aimDx = if (dist > 68f) moveDx else cos(swingAngle)

        if (p2.isGrounded && Random.nextFloat() < 0.012f) {
            aimDy = -0.85f
        }

        val useSkill = p2.abilityReady && dist < 240f
        return JoystickInput(active = true, dx = aimDx.coerceIn(-1f, 1f), dy = aimDy.coerceIn(-1f, 1f)) to useSkill
    }

    private data class AbilityActivationResult(
        val user: FighterState,
        val enemy: FighterState,
        val impacted: Boolean
    )

    private fun activateAbility(
        user: FighterState,
        enemy: FighterState,
        projectiles: MutableList<Projectile>,
        particles: MutableList<Particle>,
        lightnings: MutableList<LightningStrike>,
        floatingTexts: MutableList<FloatingText>
    ): AbilityActivationResult {
        var nextUser = user.copy(abilityReady = false, abilityTimerMs = 0f)
        var nextEnemy = enemy
        var impacted = false

        spawnParticles(user.x, user.y - 44f, NeonGold, 20, particles)

        when (user.weapon.id) {
            "pistol" -> {
                projectiles += createBullet(user, 0f, 14f, 14, NeonGold, 5f)
                delayedShots += DelayedShot(user.id, 110f, 0f, 14f, 14, NeonGold, 5f)
                delayedShots += DelayedShot(user.id, 220f, 0f, 14f, 14, NeonGold, 5f)
            }
            "shotgun" -> {
                for (i in -2..2) {
                    projectiles += createBullet(user, i * 0.125f, 12f, 10, NeonOrange, 4f)
                }
            }
            "sniper" -> {
                projectiles += createBullet(user, 0f, 24f, 45, NeonEmerald, 6f)
            }
            "trident", "laser" -> {
                projectiles += createBullet(user, 0f, 15f, 34, NeonCyan, 10f)
            }
            "boomerang" -> {
                projectiles += createBullet(user, -0.1f, 13f, 22, NeonCrimson, 8f)
                projectiles += createBullet(user, 0.1f, 13f, 22, NeonCrimson, 8f)
            }
            "plasma" -> {
                projectiles += createBullet(user, 0f, 11f, 48, NeonPurple, 14f)
            }
            "mjolnir" -> {
                lightnings += LightningStrike(enemy.x, 1f)
                nextEnemy = applyDamage(user, enemy, 50, 12f, NeonCyan, particles, floatingTexts, "THUNDER -50!")
                impacted = true
            }
            "spear", "katana" -> {
                nextUser = nextUser.copy(
                    vx = cos(user.weaponAngle) * 18f,
                    abilityActive = true
                )
            }
            "katar" -> {
                nextUser = nextUser.copy(
                    vy = -14f,
                    isGrounded = false,
                    abilityActive = true
                )
            }
            else -> {
                nextUser = nextUser.copy(abilityActive = true)
            }
        }
        return AbilityActivationResult(nextUser, nextEnemy, impacted)
    }

    private data class FighterUpdateResult(
        val fighter: FighterState,
        val landedSlam: Boolean
    )

    private fun updateFighter(
        p: FighterState,
        joy: JoystickInput,
        dtMs: Float,
        timeScale: Float,
        groundY: Float,
        arenaWidth: Float,
        projectiles: MutableList<Projectile>,
        particles: MutableList<Particle>,
        slashTrails: MutableList<SlashTrail>
    ): FighterUpdateResult {
        var hitCooldown = max(0f, p.hitCooldownMs - dtMs)
        var shootCooldown = max(0f, p.shootCooldownMs - dtMs)

        var abilityTimer = p.abilityTimerMs
        var abilityReady = p.abilityReady
        if (!abilityReady && !p.abilityActive) {
            abilityTimer += dtMs
            if (abilityTimer >= 2000f) {
                abilityTimer = 2000f
                abilityReady = true
            }
        }

        var vx = p.vx
        var vy = p.vy
        var x = p.x
        var y = p.y
        var facing = p.facing
        var weaponAngle = p.weaponAngle
        var angVel = p.angVel
        var isGrounded = p.isGrounded
        var airHoldTimer = p.airHoldTimerMs
        var isSlamming = p.isSlamming
        var walkCycle = p.walkCycle
        var landedSlam = false

        if (joy.active) {
            vx = joy.dx * 6.5f
            if (abs(joy.dx) > 0.15f) {
                facing = if (joy.dx > 0f) 1 else -1
            }

            val mag = hypot(joy.dx, joy.dy)
            if (mag > 0.15f) {
                val targetAng = atan2(joy.dy, joy.dx)
                var diff = targetAng - weaponAngle
                while (diff < -PI.toFloat()) diff += (2f * PI).toFloat()
                while (diff > PI.toFloat()) diff -= (2f * PI).toFloat()
                angVel = diff * 0.38f
                weaponAngle += angVel * timeScale

                if (abs(angVel) > 0.16f) {
                    slashTrails += SlashTrail(
                        x = x,
                        y = y - 44f,
                        angle = weaponAngle,
                        length = p.weapon.length,
                        color = if (p.abilityActive) NeonCrimson else p.color
                    )
                }
            } else {
                angVel *= 0.85f
            }

            if (p.weapon.type == WeaponType.GUN && shootCooldown <= 0f && mag > 0.35f) {
                shootCooldown = 500f
                projectiles += createBullet(
                    owner = p.copy(weaponAngle = weaponAngle),
                    angleOffset = 0f,
                    speed = 12f,
                    dmg = p.weapon.damage,
                    color = Color.White,
                    radius = 4f
                )
            }

            // Pushing joystick up -> jump up, hold 1 second in air, then slam down
            if (joy.dy < -0.55f && isGrounded) {
                isGrounded = false
                vy = -13.5f
                airHoldTimer = 1000f
                isSlamming = false
            }
        } else {
            vx *= 0.82f
            angVel *= 0.85f
        }

        walkCycle = if (isGrounded && abs(vx) > 0.4f) {
            walkCycle + abs(vx) * 0.06f * timeScale
        } else {
            0f
        }

        if (!isGrounded) {
            if (vy < 0f) {
                y += vy * timeScale
                vy += 0.85f * timeScale
            } else if (airHoldTimer > 0f) {
                airHoldTimer = max(0f, airHoldTimer - dtMs)
                vy = 0f
            } else {
                isSlamming = true
                vy += 1.85f * timeScale
                y += vy * timeScale
            }

            if (y >= groundY) {
                y = groundY
                vy = 0f
                isGrounded = true
                if (isSlamming) {
                    spawnParticles(x, groundY, Color.White, 12, particles)
                    landedSlam = true
                    isSlamming = false
                }
            }
        }

        x = (x + vx * timeScale).coerceIn(26f, arenaWidth - 26f)

        return FighterUpdateResult(
            fighter = p.copy(
                x = x,
                y = y,
                vx = vx,
                vy = vy,
                facing = facing,
                weaponAngle = weaponAngle,
                angVel = angVel,
                walkCycle = walkCycle,
                isGrounded = isGrounded,
                airHoldTimerMs = airHoldTimer,
                isSlamming = isSlamming,
                abilityTimerMs = abilityTimer,
                abilityReady = abilityReady,
                hitCooldownMs = hitCooldown,
                shootCooldownMs = shootCooldown
            ),
            landedSlam = landedSlam
        )
    }

    private data class MeleeHitResult(
        val attacker: FighterState,
        val defender: FighterState,
        val shakeMs: Float
    )

    private fun checkMeleeHit(
        attacker: FighterState,
        defender: FighterState,
        particles: MutableList<Particle>,
        floatingTexts: MutableList<FloatingText>
    ): MeleeHitResult? {
        if (defender.hitCooldownMs > 0f) return null
        val sx = attacker.x
        val sy = attacker.y - 44f
        val x2 = sx + cos(attacker.weaponAngle) * attacker.weapon.length
        val y2 = sy + sin(attacker.weaponAngle) * attacker.weapon.length
        val dist = pointToSegmentDist(defender.x, defender.y - 36f, sx, sy, x2, y2)
        val isSwinging = abs(attacker.angVel) > 0.05f ||
            attacker.isSlamming ||
            attacker.abilityActive ||
            abs(attacker.vx) > 1.5f

        if (dist >= defender.hitRadius || !isSwinging) return null

        val hitCooldown = if (attacker.weapon.id == "dagger") 250f else 420f
        var nextAttacker = attacker
        var nextDefender = defender.copy(hitCooldownMs = hitCooldown)

        if (attacker.abilityActive) {
            nextAttacker = attacker.copy(abilityActive = false, abilityTimerMs = 0f, abilityReady = false)
            var dmg = 38
            var knock = 11f
            var label: String? = null

            when (attacker.weapon.id) {
                "sword" -> {
                    // User requested: Sword ability one-shots anyone!
                    dmg = defender.maxHp + 100
                    knock = 16f
                    label = "ONE SHOT!"
                }
                "mace" -> {
                    // User requested: Mace ability cuts enemy HP directly to half!
                    val targetHalfHp = if (defender.hp <= 1) 0 else max(1, defender.hp / 2)
                    dmg = defender.hp - targetHalfHp
                    knock = 14f
                    label = "HALF HP!"
                }
                "boxing" -> {
                    dmg = 36
                    knock = 22f
                    label = "KO PUNCH!"
                }
                "axe", "chainsaw" -> {
                    dmg = 42
                    label = "CRUSH -42!"
                }
                "hammer" -> {
                    dmg = 38
                    nextDefender = nextDefender.copy(vy = -15f, isGrounded = false)
                    label = "LAUNCH!"
                }
                "scythe" -> {
                    dmg = 32
                    nextAttacker = nextAttacker.copy(
                        hp = min(attacker.maxHp, attacker.hp + 25)
                    )
                    label = "DRAIN +25!"
                }
            }

            nextDefender = applyDamage(
                attacker = nextAttacker,
                defender = nextDefender,
                dmg = dmg,
                knockback = knock,
                particleColor = NeonCrimson,
                particles = particles,
                floatingTexts = floatingTexts,
                labelOverride = label
            )
            return MeleeHitResult(nextAttacker, nextDefender, 180f)
        } else {
            val dmg = attacker.weapon.damage + if (attacker.isSlamming) 8 else 0
            nextDefender = applyDamage(
                attacker = nextAttacker,
                defender = nextDefender,
                dmg = dmg,
                knockback = 9f,
                particleColor = NeonGold,
                particles = particles,
                floatingTexts = floatingTexts,
                labelOverride = if (attacker.isSlamming) "SLAM -$dmg" else "-$dmg"
            )
            return MeleeHitResult(nextAttacker, nextDefender, 140f)
        }
    }

    private fun applyDamage(
        attacker: FighterState,
        defender: FighterState,
        dmg: Int,
        knockback: Float,
        particleColor: Color,
        particles: MutableList<Particle>,
        floatingTexts: MutableList<FloatingText>,
        labelOverride: String?
    ): FighterState {
        val newHp = max(0, defender.hp - dmg)
        val newVx = cos(attacker.weaponAngle) * knockback
        spawnParticles(defender.x, defender.y - 36f, particleColor, 18, particles)
        floatingTexts += FloatingText(
            x = defender.x,
            y = defender.y - 78f,
            text = labelOverride ?: "-$dmg",
            color = particleColor,
            life = 1f
        )
        return defender.copy(hp = newHp, vx = newVx)
    }

    private fun createBullet(
        owner: FighterState,
        angleOffset: Float,
        speed: Float,
        dmg: Int,
        color: Color,
        radius: Float
    ): Projectile {
        val ang = owner.weaponAngle + angleOffset
        return Projectile(
            ownerId = owner.id,
            x = owner.x + cos(ang) * 40f,
            y = (owner.y - 44f) + sin(ang) * 40f,
            vx = cos(ang) * speed,
            vy = sin(ang) * speed,
            dmg = dmg,
            color = color,
            radius = radius
        )
    }

    private fun spawnParticles(
        x: Float,
        y: Float,
        color: Color,
        count: Int,
        particles: MutableList<Particle>
    ) {
        repeat(count) {
            val ang = Random.nextFloat() * (2f * PI).toFloat()
            val spd = 2f + Random.nextFloat() * 6f
            particles += Particle(
                x = x,
                y = y,
                vx = cos(ang) * spd,
                vy = sin(ang) * spd,
                life = 1f,
                color = color,
                size = 2.5f + Random.nextFloat() * 3.5f
            )
        }
    }

    private fun pointToSegmentDist(
        px: Float,
        py: Float,
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float
    ): Float {
        val dx = x2 - x1
        val dy = y2 - y1
        val l2 = dx * dx + dy * dy
        if (l2 == 0f) return hypot(px - x1, py - y1)
        val t = (((px - x1) * dx + (py - y1) * dy) / l2).coerceIn(0f, 1f)
        return hypot(px - (x1 + t * dx), py - (y1 + t * dy))
    }
}
