package com.example.game.model

import androidx.compose.ui.graphics.Color

enum class CosmeticCategory(val labelEn: String, val labelFa: String) {
    SKIN("Character Skins", "پوسته‌های شخصیت"),
    TRAIL("Trail Effects", "رد نور"),
    JUMP("Jump Effects", "افکت پرش"),
    DEATH("Death Effects", "افکت شکست"),
    VICTORY("Victory Effects", "افکت پیروزی"),
    COLOR_THEME("Color Themes", "تم‌های رنگی"),
    ANIMATION("Special Animations", "انیمیشن‌های ویژه"),
    BACKGROUND("Background Themes", "تم‌های پس‌زمینه")
}

enum class SkinPattern {
    CLASSIC_GLASS,
    CIRCUIT_GRID,
    PRISM_CORE,
    PLASMA_RINGS,
    ROYAL_GIRIH,
    STAR_NEBULA,
    HEX_MATRIX,
    FLAME_SHARD
}

data class CosmeticItem(
    val id: String,
    val category: CosmeticCategory,
    val nameEn: String,
    val nameFa: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val coreColor: Color,
    val price: Int,
    val pattern: SkinPattern = SkinPattern.CLASSIC_GLASS,
    val unlockNoteEn: String? = null,
    val unlockNoteFa: String? = null
)

object SkinsCatalog {
    val allSkins: List<CosmeticItem> = listOf(
        CosmeticItem("skin_neon_blue", CosmeticCategory.SKIN, "Neon Blue", "آبی نئونی", Color(0xFF00F0FF), Color(0xFF0077FF), Color.White, 0, SkinPattern.CLASSIC_GLASS),
        CosmeticItem("skin_purple_storm", CosmeticCategory.SKIN, "Purple Storm", "طوفان بنفش", Color(0xFFAA44FF), Color(0xFF6200EA), Color(0xFFE0B0FF), 50, SkinPattern.PLASMA_RINGS),
        CosmeticItem("skin_cyber_pink", CosmeticCategory.SKIN, "Cyber Pink", "صورتی سایبری", Color(0xFFFF2A85), Color(0xFFFF77B4), Color.White, 60, SkinPattern.CIRCUIT_GRID),
        CosmeticItem("skin_toxic_green", CosmeticCategory.SKIN, "Toxic Green", "سبز سمی", Color(0xFF22FF88), Color(0xFF00A859), Color(0xFFCCFF90), 75, SkinPattern.HEX_MATRIX),
        CosmeticItem("skin_golden_core", CosmeticCategory.SKIN, "Golden Core", "هسته طلایی", Color(0xFFFFB800), Color(0xFFFF7A00), Color(0xFFFFF59D), 90, SkinPattern.PRISM_CORE),
        CosmeticItem("skin_ice_crystal", CosmeticCategory.SKIN, "Ice Crystal", "کریستال یخی", Color(0xFF80F5FF), Color(0xFF40C4FF), Color.White, 100, SkinPattern.PRISM_CORE),
        CosmeticItem("skin_dark_matter", CosmeticCategory.SKIN, "Dark Matter", "ماده تاریک", Color(0xFF7C4DFF), Color(0xFF1A103D), Color(0xFFD500F9), 110, SkinPattern.STAR_NEBULA),
        CosmeticItem("skin_solar_flame", CosmeticCategory.SKIN, "Solar Flame", "شعله خورشید", Color(0xFFFF5722), Color(0xFFFFC107), Color.White, 120, SkinPattern.FLAME_SHARD),
        CosmeticItem("skin_electric_white", CosmeticCategory.SKIN, "Electric White", "سفید الکتریکی", Color(0xFFFFFFFF), Color(0xFF90CAF9), Color(0xFF00E5FF), 130, SkinPattern.CIRCUIT_GRID),
        CosmeticItem("skin_shadow_cube", CosmeticCategory.SKIN, "Shadow Cube", "مکعب سایه", Color(0xFF607D8B), Color(0xFF263238), Color(0xFFFF1744), 140, SkinPattern.HEX_MATRIX),
        CosmeticItem("skin_plasma_core", CosmeticCategory.SKIN, "Plasma Core", "هسته پلاسما", Color(0xFF00E5FF), Color(0xFFFF00E5), Color.White, 150, SkinPattern.PLASMA_RINGS),
        CosmeticItem("skin_quantum_cube", CosmeticCategory.SKIN, "Quantum Cube", "مکعب کوانتومی", Color(0xFF18FFFF), Color(0xFF00B0FF), Color(0xFFFFEA00), 165, SkinPattern.CIRCUIT_GRID),
        CosmeticItem("skin_crystal_soul", CosmeticCategory.SKIN, "Crystal Soul", "روح کریستال", Color(0xFFE040FB), Color(0xFF00E5FF), Color.White, 175, SkinPattern.PRISM_CORE),
        CosmeticItem("skin_frozen_pulse", CosmeticCategory.SKIN, "Frozen Pulse", "پالس منجمد", Color(0xFFB2EBF2), Color(0xFF0097A7), Color.White, 185, SkinPattern.CLASSIC_GLASS),
        CosmeticItem("skin_cyber_gold", CosmeticCategory.SKIN, "Cyber Gold", "طلای سایبری", Color(0xFFFFD54F), Color(0xFF212121), Color(0xFF00F0FF), 195, SkinPattern.CIRCUIT_GRID),
        CosmeticItem("skin_midnight_energy", CosmeticCategory.SKIN, "Midnight Energy", "انرژی نیمه‌شب", Color(0xFF304FFE), Color(0xFF0D1B5E), Color(0xFF8C9EFF), 210, SkinPattern.STAR_NEBULA),
        CosmeticItem("skin_rainbow_core", CosmeticCategory.SKIN, "Rainbow Core", "هسته رنگین‌کمان", Color(0xFFFF4081), Color(0xFF00E5FF), Color(0xFFFFEA00), 230, SkinPattern.PRISM_CORE),
        CosmeticItem("skin_digital_ghost", CosmeticCategory.SKIN, "Digital Ghost", "شبح دیجیتال", Color(0xFFA7FFEB), Color(0xFF004D40), Color.White, 240, SkinPattern.HEX_MATRIX),
        CosmeticItem("skin_lava_cube", CosmeticCategory.SKIN, "Lava Cube", "مکعب گدازه", Color(0xFFFF3D00), Color(0xFF4A0000), Color(0xFFFFEA00), 255, SkinPattern.FLAME_SHARD),
        CosmeticItem("skin_galaxy_heart", CosmeticCategory.SKIN, "Galaxy Heart", "قلب کهکشان", Color(0xFFD500F9), Color(0xFF311B92), Color(0xFF80D8FF), 270, SkinPattern.STAR_NEBULA),
        CosmeticItem("skin_emerald_pulse", CosmeticCategory.SKIN, "Emerald Pulse", "پالس زمردین", Color(0xFF00E676), Color(0xFF004D40), Color(0xFFB9F6CA), 285, SkinPattern.CLASSIC_GLASS),
        CosmeticItem("skin_crimson_energy", CosmeticCategory.SKIN, "Crimson Energy", "انرژی سرخ", Color(0xFFFF1744), Color(0xFF880E4F), Color(0xFFFFCDD2), 300, SkinPattern.FLAME_SHARD),
        CosmeticItem("skin_phantom_core", CosmeticCategory.SKIN, "Phantom Core", "هسته فانتوم", Color(0xFF7E57C2), Color(0xFF1A237E), Color(0xFF00E5FF), 320, SkinPattern.PLASMA_RINGS),
        CosmeticItem("skin_silver_matrix", CosmeticCategory.SKIN, "Silver Matrix", "ماتریس نقره‌ای", Color(0xFFE0E0E0), Color(0xFF424242), Color(0xFF00E676), 340, SkinPattern.HEX_MATRIX),
        CosmeticItem("skin_thunder_cube", CosmeticCategory.SKIN, "Thunder Cube", "مکعب آذرخش", Color(0xFFFFEA00), Color(0xFF00B0FF), Color.White, 360, SkinPattern.CIRCUIT_GRID),
        CosmeticItem("skin_cosmic_light", CosmeticCategory.SKIN, "Cosmic Light", "نور کیهانی", Color(0xFF40C4FF), Color(0xFFFF80AB), Color.White, 380, SkinPattern.STAR_NEBULA),
        CosmeticItem("skin_void_walker", CosmeticCategory.SKIN, "Void Walker", "سفرکننده خلأ", Color(0xFF536DFE), Color(0xFF0A0A14), Color(0xFFFF2A85), 400, SkinPattern.PLASMA_RINGS),
        CosmeticItem("skin_diamond_soul", CosmeticCategory.SKIN, "Diamond Soul", "روح الماس", Color(0xFFE0F7FA), Color(0xFF00B8D4), Color.White, 440, SkinPattern.PRISM_CORE),
        CosmeticItem("skin_hyper_neon", CosmeticCategory.SKIN, "Hyper Neon", "هایپر نئون", Color(0xFF00F0FF), Color(0xFFFF2A85), Color(0xFFFFEA00), 480, SkinPattern.CIRCUIT_GRID),
        CosmeticItem("skin_ultimate_pulse", CosmeticCategory.SKIN, "Ultimate Pulse", "پالس نهایی", Color(0xFFFFD700), Color(0xFF00F0FF), Color.White, 550, SkinPattern.PRISM_CORE),
        CosmeticItem(
            "skin_persian_legend",
            CosmeticCategory.SKIN,
            "Persian Legend",
            "افسانه پارس",
            Color(0xFF00B8A9),
            Color(0xFFF4C430),
            Color(0xFF1B4DFF),
            9999,
            SkinPattern.ROYAL_GIRIH,
            unlockNoteEn = "Unlocked by completing Secret of Persia",
            unlockNoteFa = "باز شدن با تکمیل مرحله راز پارس"
        )
    )

    val extraCosmetics: List<CosmeticItem> = listOf(
        // Trails
        CosmeticItem("trail_cyan_stream", CosmeticCategory.TRAIL, "Cyan Stream", "جریان فیروزه‌ای", Color(0xFF00F0FF), Color(0xFF0077FF), Color.White, 0),
        CosmeticItem("trail_magenta_ribbon", CosmeticCategory.TRAIL, "Magenta Ribbon", "روبان سرخابی", Color(0xFFFF2A85), Color(0xFFAA00FF), Color.White, 70),
        CosmeticItem("trail_golden_dust", CosmeticCategory.TRAIL, "Golden Dust", "غبار طلایی", Color(0xFFFFB800), Color(0xFFFF6B2B), Color.White, 110),
        CosmeticItem("trail_persian_turquoise", CosmeticCategory.TRAIL, "Isfahan Silk", "ابریشم اصفهان", Color(0xFF00B8A9), Color(0xFFF4C430), Color.White, 140),
        // Jump Effects
        CosmeticItem("jump_pulse_ring", CosmeticCategory.JUMP, "Pulse Ring", "حلقه پالس", Color(0xFF00F0FF), Color.White, Color.White, 0),
        CosmeticItem("jump_spark_burst", CosmeticCategory.JUMP, "Spark Burst", "انفجار جرقه", Color(0xFFFFB800), Color(0xFFFF2A85), Color.White, 80),
        CosmeticItem("jump_girih_wave", CosmeticCategory.JUMP, "Girih Ripple", "موج گره‌چینی", Color(0xFF00B8A9), Color(0xFFF4C430), Color.White, 120),
        // Death Effects
        CosmeticItem("death_neon_shatter", CosmeticCategory.DEATH, "Neon Shatter", "تلاشی نئونی", Color(0xFFFF3B5C), Color(0xFF00F0FF), Color.White, 0),
        CosmeticItem("death_plasma_nova", CosmeticCategory.DEATH, "Plasma Nova", "ابرنواختر پلاسما", Color(0xFFE040FB), Color(0xFFFFB800), Color.White, 95),
        // Victory Effects
        CosmeticItem("victory_star_nova", CosmeticCategory.VICTORY, "Star Nova", "نوای ستاره", Color(0xFF22FF88), Color(0xFF00F0FF), Color.White, 0),
        CosmeticItem("victory_solar_crown", CosmeticCategory.VICTORY, "Solar Crown", "تاج خورشید", Color(0xFFF4C430), Color(0xFF00B8A9), Color.White, 130),
        // Color Themes
        CosmeticItem("theme_cyber_cyan", CosmeticCategory.COLOR_THEME, "Cyber Cyan", "تم سایبر فیروزه‌ای", Color(0xFF00F0FF), Color(0xFFFF2A85), Color.White, 0),
        CosmeticItem("theme_persian_royal", CosmeticCategory.COLOR_THEME, "Persian Royal", "تم فیروزه‌ای پارس", Color(0xFF00B8A9), Color(0xFFF4C430), Color.White, 150),
        CosmeticItem("theme_solar_flare", CosmeticCategory.COLOR_THEME, "Solar Flare", "تم شعله خورشیدی", Color(0xFFFFB800), Color(0xFFFF3B5C), Color.White, 150),
        // Special Animations
        CosmeticItem("anim_gyro_spin", CosmeticCategory.ANIMATION, "Gyro Spin", "چرخش ژیروسکوپی", Color(0xFF00F0FF), Color.White, Color.White, 0),
        CosmeticItem("anim_quantum_flip", CosmeticCategory.ANIMATION, "Quantum Flip", "چرخش کوانتومی", Color(0xFFE040FB), Color(0xFF00F0FF), Color.White, 125),
        // Background Themes
        CosmeticItem("bg_default_world", CosmeticCategory.BACKGROUND, "World Native", "پس‌زمینه بومی جهان", Color(0xFF00F0FF), Color(0xFF0E1428), Color.White, 0),
        CosmeticItem("bg_starlight_grid", CosmeticCategory.BACKGROUND, "Starlight Matrix", "شبکه ستاره‌باران", Color(0xFF7C4DFF), Color(0xFF00E5FF), Color.White, 160)
    )

    val allItems: List<CosmeticItem> = allSkins + extraCosmetics

    fun findById(id: String): CosmeticItem = allItems.firstOrNull { it.id == id } ?: allSkins.first()
}
