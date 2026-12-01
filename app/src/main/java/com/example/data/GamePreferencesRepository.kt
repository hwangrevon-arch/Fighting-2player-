package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.GameCatalog
import com.example.model.PlayerSaveData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "stickman_duel_prefs")

class GamePreferencesRepository(private val context: Context) {

    private object Keys {
        val COINS = intPreferencesKey("coins")
        val UNLOCKED_WEAPONS = stringSetPreferencesKey("unlocked_weapons")
        val UNLOCKED_ARMORS = stringSetPreferencesKey("unlocked_armors")
        val P1_COLOR_IDX = intPreferencesKey("p1_color_idx")
        val P2_COLOR_IDX = intPreferencesKey("p2_color_idx")
        val P1_HEAD_IDX = intPreferencesKey("p1_head_idx")
        val P2_HEAD_IDX = intPreferencesKey("p2_head_idx")
        val P1_WEAPON_ID = stringPreferencesKey("p1_weapon_id")
        val P1_ARMOR_ID = stringPreferencesKey("p1_armor_id")
        val P2_WEAPON_ID = stringPreferencesKey("p2_weapon_id")
        val P2_ARMOR_ID = stringPreferencesKey("p2_armor_id")
    }

    val saveDataFlow: Flow<PlayerSaveData> = context.dataStore.data.map { prefs ->
        PlayerSaveData(
            coins = prefs[Keys.COINS] ?: 300,
            unlockedWeapons = prefs[Keys.UNLOCKED_WEAPONS] ?: setOf("sword", "mace"),
            unlockedArmors = prefs[Keys.UNLOCKED_ARMORS] ?: setOf("none"),
            p1ColorIdx = (prefs[Keys.P1_COLOR_IDX] ?: 0) % GameCatalog.colors.size,
            p2ColorIdx = (prefs[Keys.P2_COLOR_IDX] ?: 1) % GameCatalog.colors.size,
            p1HeadIdx = (prefs[Keys.P1_HEAD_IDX] ?: 0) % GameCatalog.heads.size,
            p2HeadIdx = (prefs[Keys.P2_HEAD_IDX] ?: 0) % GameCatalog.heads.size,
            p1WeaponId = prefs[Keys.P1_WEAPON_ID] ?: "sword",
            p1ArmorId = prefs[Keys.P1_ARMOR_ID] ?: "none",
            p2WeaponId = prefs[Keys.P2_WEAPON_ID] ?: "mace",
            p2ArmorId = prefs[Keys.P2_ARMOR_ID] ?: "none"
        )
    }

    suspend fun updateSaveData(transform: (PlayerSaveData) -> PlayerSaveData) {
        context.dataStore.edit { prefs ->
            val current = PlayerSaveData(
                coins = prefs[Keys.COINS] ?: 300,
                unlockedWeapons = prefs[Keys.UNLOCKED_WEAPONS] ?: setOf("sword", "mace"),
                unlockedArmors = prefs[Keys.UNLOCKED_ARMORS] ?: setOf("none"),
                p1ColorIdx = (prefs[Keys.P1_COLOR_IDX] ?: 0) % GameCatalog.colors.size,
                p2ColorIdx = (prefs[Keys.P2_COLOR_IDX] ?: 1) % GameCatalog.colors.size,
                p1HeadIdx = (prefs[Keys.P1_HEAD_IDX] ?: 0) % GameCatalog.heads.size,
                p2HeadIdx = (prefs[Keys.P2_HEAD_IDX] ?: 0) % GameCatalog.heads.size,
                p1WeaponId = prefs[Keys.P1_WEAPON_ID] ?: "sword",
                p1ArmorId = prefs[Keys.P1_ARMOR_ID] ?: "none",
                p2WeaponId = prefs[Keys.P2_WEAPON_ID] ?: "mace",
                p2ArmorId = prefs[Keys.P2_ARMOR_ID] ?: "none"
            )
            val updated = transform(current)
            prefs[Keys.COINS] = updated.coins
            prefs[Keys.UNLOCKED_WEAPONS] = updated.unlockedWeapons
            prefs[Keys.UNLOCKED_ARMORS] = updated.unlockedArmors
            prefs[Keys.P1_COLOR_IDX] = updated.p1ColorIdx
            prefs[Keys.P2_COLOR_IDX] = updated.p2ColorIdx
            prefs[Keys.P1_HEAD_IDX] = updated.p1HeadIdx
            prefs[Keys.P2_HEAD_IDX] = updated.p2HeadIdx
            prefs[Keys.P1_WEAPON_ID] = updated.p1WeaponId
            prefs[Keys.P1_ARMOR_ID] = updated.p1ArmorId
            prefs[Keys.P2_WEAPON_ID] = updated.p2WeaponId
            prefs[Keys.P2_ARMOR_ID] = updated.p2ArmorId
        }
    }
}
