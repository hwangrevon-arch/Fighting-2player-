package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.GamePhase
import com.example.ui.GameViewModel
import com.example.ui.screens.ArenaScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.theme.StickmanDuelTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            StickmanDuelTheme {
                val gameViewModel: GameViewModel = viewModel()
                val saveData by gameViewModel.saveData.collectAsStateWithLifecycle()
                val arenaState by gameViewModel.arenaState.collectAsStateWithLifecycle()
                val inventoryModal by gameViewModel.inventoryModal.collectAsStateWithLifecycle()

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val logicalW = maxWidth.value
                    val logicalH = maxHeight.value
                    LaunchedEffect(logicalW, logicalH) {
                        gameViewModel.updateArenaSize(logicalW, logicalH)
                    }

                    if (arenaState.phase == GamePhase.LOBBY) {
                        LobbyScreen(
                            saveData = saveData,
                            inventoryModal = inventoryModal,
                            onCycleColor = gameViewModel::cycleColor,
                            onCycleHead = gameViewModel::cycleHead,
                            onOpenInventory = gameViewModel::openInventory,
                            onCloseInventory = gameViewModel::closeInventory,
                            onEquipWeapon = gameViewModel::equipWeapon,
                            onBuyWeapon = gameViewModel::buyWeapon,
                            onEquipArmor = gameViewModel::equipArmor,
                            onBuyArmor = gameViewModel::buyArmor,
                            onStartMatch = gameViewModel::startMatch
                        )
                    } else {
                        ArenaScreen(
                            arenaState = arenaState,
                            onArenaSizeChanged = gameViewModel::updateArenaSize,
                            onStepSimulation = gameViewModel::stepSimulation,
                            onJoystickInput = gameViewModel::setJoystickInput,
                            onTriggerAbility = gameViewModel::requestAbility,
                            onRematch = gameViewModel::rematch,
                            onReturnToLobby = gameViewModel::returnToLobby
                        )
                    }
                }
            }
        }
    }
}
