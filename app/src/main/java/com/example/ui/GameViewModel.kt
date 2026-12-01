package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GamePreferencesRepository
import com.example.game.CombatEngine
import com.example.game.JoystickInput
import com.example.model.ArenaUiState
import com.example.model.GameCatalog
import com.example.model.GamePhase
import com.example.model.InventoryModalState
import com.example.model.InventoryTab
import com.example.model.PlayerSaveData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GamePreferencesRepository(application.applicationContext)
    private val engine = CombatEngine()

    val saveData: StateFlow<PlayerSaveData> = repository.saveDataFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PlayerSaveData()
    )

    private val _arenaState = MutableStateFlow(ArenaUiState())
    val arenaState: StateFlow<ArenaUiState> = _arenaState.asStateFlow()

    private val _inventoryModal = MutableStateFlow(InventoryModalState())
    val inventoryModal: StateFlow<InventoryModalState> = _inventoryModal.asStateFlow()

    private var p1Joy = JoystickInput()
    private var p2Joy = JoystickInput()
    private var p1AbilityQueued = false
    private var p2AbilityQueued = false

    private var currentArenaWidth = 400f
    private var currentArenaHeight = 800f

    fun updateArenaSize(widthLogical: Float, heightLogical: Float) {
        if (widthLogical <= 0f || heightLogical <= 0f) return
        val changed = kotlin.math.abs(currentArenaWidth - widthLogical) > 1f ||
            kotlin.math.abs(currentArenaHeight - heightLogical) > 1f
        currentArenaWidth = widthLogical
        currentArenaHeight = heightLogical
        if (changed && _arenaState.value.phase != GamePhase.LOBBY) {
            val newGroundY = heightLogical * 0.58f
            _arenaState.update { state ->
                state.copy(
                    arenaWidth = widthLogical,
                    arenaHeight = heightLogical,
                    groundY = newGroundY,
                    p1 = state.p1?.let { f ->
                        f.copy(
                            x = f.x.coerceIn(26f, widthLogical - 26f),
                            y = if (f.isGrounded) newGroundY else f.y.coerceAtMost(newGroundY)
                        )
                    },
                    p2 = state.p2?.let { f ->
                        f.copy(
                            x = f.x.coerceIn(26f, widthLogical - 26f),
                            y = if (f.isGrounded) newGroundY else f.y.coerceAtMost(newGroundY)
                        )
                    }
                )
            }
        }
    }

    fun startMatch(vsBot: Boolean) {
        p1Joy = JoystickInput()
        p2Joy = JoystickInput()
        p1AbilityQueued = false
        p2AbilityQueued = false
        _arenaState.value = engine.createNewMatch(
            saveData = saveData.value,
            vsBot = vsBot,
            arenaWidth = currentArenaWidth,
            arenaHeight = currentArenaHeight
        )
    }

    fun rematch() {
        startMatch(_arenaState.value.vsBot)
    }

    fun returnToLobby() {
        p1Joy = JoystickInput()
        p2Joy = JoystickInput()
        p1AbilityQueued = false
        p2AbilityQueued = false
        _arenaState.update { it.copy(phase = GamePhase.LOBBY) }
    }

    fun setJoystickInput(playerId: Int, input: JoystickInput) {
        if (playerId == 1) p1Joy = input else p2Joy = input
    }

    fun requestAbility(playerId: Int) {
        if (playerId == 1) p1AbilityQueued = true else p2AbilityQueued = true
    }

    fun stepSimulation(dtMs: Float): StepFeedback {
        val current = _arenaState.value
        if (current.phase == GamePhase.LOBBY) return StepFeedback()

        val output = engine.step(
            current = current,
            dtMs = dtMs,
            p1Joy = p1Joy,
            p2Joy = p2Joy,
            p1AbilityRequested = p1AbilityQueued,
            p2AbilityRequested = p2AbilityQueued
        )
        p1AbilityQueued = false
        p2AbilityQueued = false

        _arenaState.value = output.state

        if (output.matchJustEnded) {
            viewModelScope.launch {
                repository.updateSaveData { data ->
                    data.copy(coins = data.coins + output.state.lastRewardCoins)
                }
            }
        }

        return StepFeedback(
            impactOccurred = output.impactOccurred,
            abilityUsed = output.abilityUsed,
            matchJustEnded = output.matchJustEnded
        )
    }

    fun cycleColor(playerNum: Int) {
        viewModelScope.launch {
            repository.updateSaveData { data ->
                if (playerNum == 1) {
                    data.copy(p1ColorIdx = (data.p1ColorIdx + 1) % GameCatalog.colors.size)
                } else {
                    data.copy(p2ColorIdx = (data.p2ColorIdx + 1) % GameCatalog.colors.size)
                }
            }
        }
    }

    fun cycleHead(playerNum: Int) {
        viewModelScope.launch {
            repository.updateSaveData { data ->
                if (playerNum == 1) {
                    data.copy(p1HeadIdx = (data.p1HeadIdx + 1) % GameCatalog.heads.size)
                } else {
                    data.copy(p2HeadIdx = (data.p2HeadIdx + 1) % GameCatalog.heads.size)
                }
            }
        }
    }

    fun openInventory(playerNum: Int, tab: InventoryTab) {
        _inventoryModal.value = InventoryModalState(isOpen = true, playerNum = playerNum, tab = tab)
    }

    fun closeInventory() {
        _inventoryModal.update { it.copy(isOpen = false) }
    }

    fun equipWeapon(playerNum: Int, weaponId: String) {
        viewModelScope.launch {
            repository.updateSaveData { data ->
                if (playerNum == 1) data.copy(p1WeaponId = weaponId)
                else data.copy(p2WeaponId = weaponId)
            }
        }
    }

    fun buyWeapon(playerNum: Int, weaponId: String, price: Int): Boolean {
        if (saveData.value.coins < price) return false
        viewModelScope.launch {
            repository.updateSaveData { data ->
                if (data.coins < price) data
                else {
                    val unlocked = data.unlockedWeapons + weaponId
                    if (playerNum == 1) {
                        data.copy(
                            coins = data.coins - price,
                            unlockedWeapons = unlocked,
                            p1WeaponId = weaponId
                        )
                    } else {
                        data.copy(
                            coins = data.coins - price,
                            unlockedWeapons = unlocked,
                            p2WeaponId = weaponId
                        )
                    }
                }
            }
        }
        return true
    }

    fun equipArmor(playerNum: Int, armorId: String) {
        viewModelScope.launch {
            repository.updateSaveData { data ->
                if (playerNum == 1) data.copy(p1ArmorId = armorId)
                else data.copy(p2ArmorId = armorId)
            }
        }
    }

    fun buyArmor(playerNum: Int, armorId: String, price: Int): Boolean {
        if (saveData.value.coins < price) return false
        viewModelScope.launch {
            repository.updateSaveData { data ->
                if (data.coins < price) data
                else {
                    val unlocked = data.unlockedArmors + armorId
                    if (playerNum == 1) {
                        data.copy(
                            coins = data.coins - price,
                            unlockedArmors = unlocked,
                            p1ArmorId = armorId
                        )
                    } else {
                        data.copy(
                            coins = data.coins - price,
                            unlockedArmors = unlocked,
                            p2ArmorId = armorId
                        )
                    }
                }
            }
        }
        return true
    }

    data class StepFeedback(
        val impactOccurred: Boolean = false,
        val abilityUsed: Boolean = false,
        val matchJustEnded: Boolean = false
    )
}
