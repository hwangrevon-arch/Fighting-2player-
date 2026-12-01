package com.example.model

import androidx.compose.ui.graphics.Color

data class StickmanColor(
    val id: String,
    val name: String,
    val color: Color
)

enum class HeadStyle(val id: String, val displayName: String) {
    NORMAL("normal", "Normal"),
    CROWN("crown", "Gold Crown"),
    NINJA("ninja", "Ninja Band"),
    HORNS("horns", "Devil Horns"),
    VISOR("visor", "Cyber Visor"),
    KNIGHT("knight", "Knight Helm")
}

data class ArmorItem(
    val id: String,
    val name: String,
    val price: Int,
    val bonusHp: Int,
    val color: Color?,
    val description: String
)

enum class WeaponType {
    MELEE,
    GUN
}

data class WeaponItem(
    val id: String,
    val name: String,
    val shortName: String,
    val price: Int,
    val damage: Int,
    val length: Float,
    val type: WeaponType,
    val abilityName: String,
    val description: String
)

object GameCatalog {
    val colors: List<StickmanColor> = listOf(
        StickmanColor("cyan", "Cyan", Color(0xFF00D2FF)),
        StickmanColor("orange", "Orange", Color(0xFFFF9F43)),
        StickmanColor("red", "Neon Red", Color(0xFFFF3F34)),
        StickmanColor("lime", "Lime", Color(0xFF00E676)),
        StickmanColor("purple", "Purple", Color(0xFFBE2EDD)),
        StickmanColor("gold", "Gold", Color(0xFFFFD32A)),
        StickmanColor("pink", "Pink", Color(0xFFFF6B81)),
        StickmanColor("white", "White", Color(0xFFFFFFFF))
    )

    val heads: List<HeadStyle> = HeadStyle.entries

    val armors: List<ArmorItem> = listOf(
        ArmorItem("none", "No Armor", 0, 0, null, "100 Base HP"),
        ArmorItem("leather", "Leather Vest", 100, 25, Color(0xFFA1887F), "+25 Max HP"),
        ArmorItem("iron", "Iron Knight", 250, 50, Color(0xFFB0BEC5), "+50 Max HP"),
        ArmorItem("gold", "Gold Paladin", 450, 80, Color(0xFFFFD32A), "+80 Max HP"),
        ArmorItem("dragon", "Dragon Titan", 750, 120, Color(0xFFFF3F34), "+120 Max HP")
    )

    val weapons: List<WeaponItem> = listOf(
        WeaponItem("sword", "1. Sword", "Sword", 0, 12, 78f, WeaponType.MELEE, "One-Shot Slash", "Instant KO on skill hit!"),
        WeaponItem("mace", "2. Heavy Mace", "Heavy Mace", 0, 15, 72f, WeaponType.MELEE, "Half-HP Crush", "Cuts enemy HP in half!"),
        WeaponItem("spear", "3. War Spear", "War Spear", 120, 13, 105f, WeaponType.MELEE, "Dash Lunge", "Long reach + dash"),
        WeaponItem("boxing", "4. Boxing Gloves", "Boxing Gloves", 150, 11, 48f, WeaponType.MELEE, "3x Mega Punch", "Massive knockback"),
        WeaponItem("pistol", "5. Pistol Gun", "Pistol Gun", 180, 10, 45f, WeaponType.GUN, "Triple Rapid Shot", "Fires 3 fast bullets"),
        WeaponItem("axe", "6. Battle Axe", "Battle Axe", 200, 18, 76f, WeaponType.MELEE, "Armor Breaker (42)", "Heavy cleave attack"),
        WeaponItem("dagger", "7. Twin Daggers", "Twin Daggers", 220, 10, 52f, WeaponType.MELEE, "Blink Strike", "Super fast strikes"),
        WeaponItem("katana", "8. Katana", "Katana", 260, 14, 88f, WeaponType.MELEE, "Shadow Slash (40)", "Dash + lethal arc"),
        WeaponItem("hammer", "9. Warhammer", "Warhammer", 300, 19, 75f, WeaponType.MELEE, "Sky Launch", "Launches enemy skyward"),
        WeaponItem("trident", "10. Sea Trident", "Sea Trident", 340, 14, 98f, WeaponType.MELEE, "Water Wave", "Melee + tidal blast"),
        WeaponItem("shotgun", "11. Shotgun", "Shotgun", 380, 12, 55f, WeaponType.GUN, "5-Pellet Blast", "Spread buckshot"),
        WeaponItem("scythe", "12. Grim Scythe", "Grim Scythe", 420, 15, 92f, WeaponType.MELEE, "Life Steal (+25 HP)", "Drains enemy vitality"),
        WeaponItem("flail", "13. Spiked Flail", "Spiked Flail", 460, 17, 86f, WeaponType.MELEE, "Giant Spike Ball", "Long-arc smash"),
        WeaponItem("sniper", "14. Sniper Rifle", "Sniper Rifle", 500, 14, 75f, WeaponType.GUN, "Rail Bullet (45)", "Ultra-fast precision shot"),
        WeaponItem("chainsaw", "15. Chainsaw", "Chainsaw", 550, 16, 72f, WeaponType.MELEE, "Shredder Rush (42)", "High-RPM shred"),
        WeaponItem("boomerang", "16. Razor Rang", "Razor Rang", 600, 13, 58f, WeaponType.GUN, "Twin Blade Throw", "Dual spinning blades"),
        WeaponItem("katar", "17. Royal Katars", "Royal Katars", 650, 15, 56f, WeaponType.MELEE, "Dragon Uppercut", "Aerial uppercut slash"),
        WeaponItem("laser", "18. Laser Saber", "Laser Saber", 720, 18, 92f, WeaponType.MELEE, "Laser Beam Wave", "Glowing beam wave"),
        WeaponItem("plasma", "19. Plasma Gun", "Plasma Gun", 800, 16, 62f, WeaponType.GUN, "Mega Plasma Orb", "48 DMG plasma sphere"),
        WeaponItem("mjolnir", "20. Thor Hammer", "Thor Hammer", 950, 22, 74f, WeaponType.MELEE, "Sky Lightning (50)", "Strikes enemy from sky")
    )

    fun findWeapon(id: String): WeaponItem = weapons.find { it.id == id } ?: weapons.first()
    fun findArmor(id: String): ArmorItem = armors.find { it.id == id } ?: armors.first()
}

data class PlayerSaveData(
    val coins: Int = 300,
    val unlockedWeapons: Set<String> = setOf("sword", "mace"),
    val unlockedArmors: Set<String> = setOf("none"),
    val p1ColorIdx: Int = 0,
    val p2ColorIdx: Int = 1,
    val p1HeadIdx: Int = 0,
    val p2HeadIdx: Int = 0,
    val p1WeaponId: String = "sword",
    val p1ArmorId: String = "none",
    val p2WeaponId: String = "mace",
    val p2ArmorId: String = "none"
)

data class FighterState(
    val id: Int,
    val x: Float,
    val y: Float,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val hitRadius: Float = 30f,
    val color: Color,
    val head: HeadStyle,
    val weapon: WeaponItem,
    val armor: ArmorItem,
    val hp: Int,
    val maxHp: Int,
    val weaponAngle: Float,
    val angVel: Float = 0f,
    val walkCycle: Float = 0f,
    val facing: Int,
    val isGrounded: Boolean = true,
    val airHoldTimerMs: Float = 0f,
    val isSlamming: Boolean = false,
    val abilityTimerMs: Float = 0f,
    val abilityReady: Boolean = false,
    val abilityActive: Boolean = false,
    val hitCooldownMs: Float = 0f,
    val shootCooldownMs: Float = 0f
)

data class Projectile(
    val ownerId: Int,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val dmg: Int,
    val color: Color,
    val radius: Float,
    val life: Int = 90
)

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val life: Float = 1f,
    val color: Color,
    val size: Float = 4f
)

data class LightningStrike(
    val x: Float,
    val life: Float = 1f
)

data class FloatingText(
    val x: Float,
    val y: Float,
    val text: String,
    val color: Color,
    val life: Float = 1f
)

data class SlashTrail(
    val x: Float,
    val y: Float,
    val angle: Float,
    val length: Float,
    val color: Color,
    val life: Float = 1f
)

enum class GamePhase {
    LOBBY,
    PLAYING,
    MATCH_OVER
}

enum class InventoryTab {
    WEAPONS,
    ARMORS
}

data class InventoryModalState(
    val isOpen: Boolean = false,
    val playerNum: Int = 1,
    val tab: InventoryTab = InventoryTab.WEAPONS
)

data class ArenaUiState(
    val phase: GamePhase = GamePhase.LOBBY,
    val vsBot: Boolean = false,
    val arenaWidth: Float = 800f,
    val arenaHeight: Float = 800f,
    val groundY: Float = 464f,
    val p1: FighterState? = null,
    val p2: FighterState? = null,
    val projectiles: List<Projectile> = emptyList(),
    val particles: List<Particle> = emptyList(),
    val lightnings: List<LightningStrike> = emptyList(),
    val floatingTexts: List<FloatingText> = emptyList(),
    val slashTrails: List<SlashTrail> = emptyList(),
    val shakeTimeMs: Float = 0f,
    val winnerId: Int? = null,
    val lastRewardCoins: Int = 0
)
