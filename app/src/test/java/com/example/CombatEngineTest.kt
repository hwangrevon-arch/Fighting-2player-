package com.example

import com.example.game.CombatEngine
import com.example.game.JoystickInput
import com.example.model.GamePhase
import com.example.model.PlayerSaveData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CombatEngineTest {

    @Test
    fun jumpHoldsInAirForOneSecondThenSlamsDown() {
        val engine = CombatEngine()
        var state = engine.createNewMatch(PlayerSaveData(), vsBot = false, arenaWidth = 400f, arenaHeight = 800f)

        // Pull joystick up to jump
        state = engine.step(
            current = state,
            dtMs = 16.67f,
            p1Joy = JoystickInput(active = true, dx = 0f, dy = -0.9f),
            p2Joy = JoystickInput(),
            p1AbilityRequested = false,
            p2AbilityRequested = false
        ).state

        assertFalse(state.p1!!.isGrounded)
        assertTrue(state.p1!!.vy < 0f)

        // Advance until apex (16 frames rise + 4 frames into 1s air hold)
        repeat(20) {
            state = engine.step(state, 16.67f, JoystickInput(), JoystickInput(), false, false).state
        }
        val atApex = state.p1!!
        assertFalse(atApex.isGrounded)
        assertEquals(0f, atApex.vy, 0.01f)
        assertTrue(atApex.airHoldTimerMs > 500f)

        // Advance 75 frames (1250ms) so 1s air hold finishes and fighter slams down to ground
        repeat(75) {
            state = engine.step(state, 16.67f, JoystickInput(), JoystickInput(), false, false).state
        }
        val landed = state.p1!!
        assertTrue(landed.isGrounded)
        assertEquals(state.groundY, landed.y, 0.01f)
    }

    @Test
    fun abilityUnlocksEveryTwoSecondsAndRechargesAfterUse() {
        val engine = CombatEngine()
        var state = engine.createNewMatch(
            PlayerSaveData(p1WeaponId = "mjolnir"),
            vsBot = false,
            arenaWidth = 400f,
            arenaHeight = 800f
        )

        assertFalse(state.p1!!.abilityReady)

        // 1.5s -> still locked
        repeat(90) {
            state = engine.step(state, 16.67f, JoystickInput(), JoystickInput(), false, false).state
        }
        assertFalse(state.p1!!.abilityReady)

        // +0.6s (total > 2.0s) -> unlocked!
        repeat(36) {
            state = engine.step(state, 16.67f, JoystickInput(), JoystickInput(), false, false).state
        }
        assertTrue(state.p1!!.abilityReady)

        // Trigger ability -> resets to locked
        state = engine.step(state, 16.67f, JoystickInput(), JoystickInput(), p1AbilityRequested = true, p2AbilityRequested = false).state
        assertFalse(state.p1!!.abilityReady)

        // Wait another 2.1s -> unlocked again!
        repeat(126) {
            state = engine.step(state, 16.67f, JoystickInput(), JoystickInput(), false, false).state
        }
        assertTrue(state.p1!!.abilityReady)
    }

    @Test
    fun swordAbilityOneShotsOpponent() {
        val engine = CombatEngine()
        var state = engine.createNewMatch(
            PlayerSaveData(p1WeaponId = "sword", p2WeaponId = "mace"),
            vsBot = false,
            arenaWidth = 400f,
            arenaHeight = 800f
        )

        state = state.copy(
            p1 = state.p1!!.copy(x = 180f, abilityReady = true),
            p2 = state.p2!!.copy(x = 230f)
        )

        state = engine.step(
            current = state,
            dtMs = 16.67f,
            p1Joy = JoystickInput(active = true, dx = 1f, dy = 0f),
            p2Joy = JoystickInput(),
            p1AbilityRequested = true,
            p2AbilityRequested = false
        ).state

        assertEquals(0, state.p2!!.hp)
        assertEquals(GamePhase.MATCH_OVER, state.phase)
        assertEquals(1, state.winnerId)
    }

    @Test
    fun maceAbilityCutsOpponentHpInHalf() {
        val engine = CombatEngine()
        var state = engine.createNewMatch(
            PlayerSaveData(p1WeaponId = "mace", p2WeaponId = "sword"),
            vsBot = false,
            arenaWidth = 400f,
            arenaHeight = 800f
        )

        state = state.copy(
            p1 = state.p1!!.copy(x = 180f, abilityReady = true),
            p2 = state.p2!!.copy(x = 230f, hp = 100, maxHp = 100)
        )

        state = engine.step(
            current = state,
            dtMs = 16.67f,
            p1Joy = JoystickInput(active = true, dx = 1f, dy = 0f),
            p2Joy = JoystickInput(),
            p1AbilityRequested = true,
            p2AbilityRequested = false
        ).state

        assertEquals(50, state.p2!!.hp)
        assertEquals(GamePhase.PLAYING, state.phase)
    }
}
