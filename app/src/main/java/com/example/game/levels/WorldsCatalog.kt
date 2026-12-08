package com.example.game.levels

import androidx.compose.ui.graphics.Color
import com.example.game.model.WorldThemeSpec

object WorldsCatalog {
    val worlds: List<WorldThemeSpec> = listOf(
        WorldThemeSpec(
            worldId = 1,
            nameEn = "NEON CITY",
            nameFa = "شهر نئونی",
            subtitleEn = "Towering cyber skylines & midnight grid highways",
            subtitleFa = "آسمان‌خراش‌های آینده‌نگر و بزرگراه‌های نئونی",
            skyTop = Color(0xFF06091A),
            skyBottom = Color(0xFF131D42),
            primaryNeon = Color(0xFF00F0FF),
            secondaryNeon = Color(0xFFFF2A85),
            groundColor = Color(0xFF0A1229),
            unlockCostCrystals = 0
        ),
        WorldThemeSpec(
            worldId = 2,
            nameEn = "CYBER TUNNEL",
            nameFa = "تونل سایبری",
            subtitleEn = "High-speed data conduits & electric corridors",
            subtitleFa = "تونل‌های انتقال داده با خطوط و موانع الکتریکی",
            skyTop = Color(0xFF090418),
            skyBottom = Color(0xFF1F0C3D),
            primaryNeon = Color(0xFFB44CFF),
            secondaryNeon = Color(0xFF00E5FF),
            groundColor = Color(0xFF130829),
            unlockCostCrystals = 80
        ),
        WorldThemeSpec(
            worldId = 3,
            nameEn = "CRYSTAL DIMENSION",
            nameFa = "بعد کریستال",
            subtitleEn = "Refracted prism shards & transparent platforms",
            subtitleFa = "جهانی از کریستال‌های درخشان و سکوهای شفاف",
            skyTop = Color(0xFF051824),
            skyBottom = Color(0xFF0E394D),
            primaryNeon = Color(0xFF64FFDA),
            secondaryNeon = Color(0xFFE040FB),
            groundColor = Color(0xFF082230),
            unlockCostCrystals = 130
        ),
        WorldThemeSpec(
            worldId = 4,
            nameEn = "ELECTRIC STORM",
            nameFa = "طوفان الکتریکی",
            subtitleEn = "Charged lightning arcs & high-voltage towers",
            subtitleFa = "طوفان‌های انرژی و رعدوبرق‌های دیجیتال",
            skyTop = Color(0xFF0A0D1C),
            skyBottom = Color(0xFF1B2B4B),
            primaryNeon = Color(0xFFFFEA00),
            secondaryNeon = Color(0xFF00B0FF),
            groundColor = Color(0xFF0F182D),
            unlockCostCrystals = 180
        ),
        WorldThemeSpec(
            worldId = 5,
            nameEn = "FROZEN GALAXY",
            nameFa = "کهکشان یخی",
            subtitleEn = "Crystalline frost fields beneath orbital stars",
            subtitleFa = "محیطی یخی با ستاره‌ها و ساختارهای بلوری",
            skyTop = Color(0xFF040F1C),
            skyBottom = Color(0xFF0E2C47),
            primaryNeon = Color(0xFF80F5FF),
            secondaryNeon = Color(0xFFFFFFFF),
            groundColor = Color(0xFF081C30),
            unlockCostCrystals = 220
        ),
        WorldThemeSpec(
            worldId = 6,
            nameEn = "TOXIC FACTORY",
            nameFa = "کارخانه سمی",
            subtitleEn = "Bio-reactor conduits, gears & plasma vats",
            subtitleFa = "کارخانه آینده‌نگر با لوله‌ها، چرخ‌دنده‌ها و مایعات نورانی",
            skyTop = Color(0xFF06140D),
            skyBottom = Color(0xFF0E2E1D),
            primaryNeon = Color(0xFF22FF88),
            secondaryNeon = Color(0xFFFFB800),
            groundColor = Color(0xFF091C12),
            unlockCostCrystals = 260
        ),
        WorldThemeSpec(
            worldId = 7,
            nameEn = "DIGITAL UNIVERSE",
            nameFa = "جهان دیجیتال",
            subtitleEn = "Infinite wireframe grids & vector horizons",
            subtitleFa = "شبکه‌های هندسی بی‌انتها و مسیرهای دیجیتال",
            skyTop = Color(0xFF040814),
            skyBottom = Color(0xFF0A1D3B),
            primaryNeon = Color(0xFF00E5FF),
            secondaryNeon = Color(0xFF22FF88),
            groundColor = Color(0xFF061126),
            unlockCostCrystals = 310
        ),
        WorldThemeSpec(
            worldId = 8,
            nameEn = "SHADOW WORLD",
            nameFa = "دنیای سایه‌ها",
            subtitleEn = "Low-visibility obsidian abyss with crimson signals",
            subtitleFa = "جهانی تاریک و اسرارآمیز با نورهای محدود",
            skyTop = Color(0xFF050508),
            skyBottom = Color(0xFF180A14),
            primaryNeon = Color(0xFFFF3B5C),
            secondaryNeon = Color(0xFF7C4DFF),
            groundColor = Color(0xFF0B070D),
            unlockCostCrystals = 360
        ),
        WorldThemeSpec(
            worldId = 9,
            nameEn = "SOLAR DIMENSION",
            nameFa = "بعد خورشیدی",
            subtitleEn = "Radiant golden coronas & orbital energy rings",
            subtitleFa = "جهانی با نورهای طلایی، خورشید و حلقه‌های انرژی",
            skyTop = Color(0xFF1A0904),
            skyBottom = Color(0xFF421C09),
            primaryNeon = Color(0xFFFFB800),
            secondaryNeon = Color(0xFFFF5722),
            groundColor = Color(0xFF210C05),
            unlockCostCrystals = 420
        ),
        WorldThemeSpec(
            worldId = 10,
            nameEn = "FINAL DIMENSION",
            nameFa = "بعد نهایی",
            subtitleEn = "The Omega Core convergence — ultimate challenge",
            subtitleFa = "هسته نهایی و چالش حماسی پایانی",
            skyTop = Color(0xFF0C0216),
            skyBottom = Color(0xFF2A0636),
            primaryNeon = Color(0xFFFF2A85),
            secondaryNeon = Color(0xFF00F0FF),
            groundColor = Color(0xFF140421),
            unlockCostCrystals = 500
        ),
        WorldThemeSpec(
            worldId = 11,
            nameEn = "IRANIAN LEGACY",
            nameFa = "میراث ایرانی",
            subtitleEn = "A future built on the beauty of Iranian architecture",
            subtitleFa = "آینده‌ای ساخته شده بر شکوه هنر و معماری ایران",
            skyTop = Color(0xFF061326),
            skyBottom = Color(0xFF0B2A45),
            primaryNeon = Color(0xFF00B8A9),
            secondaryNeon = Color(0xFFF4C430),
            groundColor = Color(0xFF081D33),
            unlockCostCrystals = 0,
            isIranianLegacy = true
        ),
        WorldThemeSpec(
            worldId = 12,
            nameEn = "SECRET OF PERSIA",
            nameFa = "راز پارس",
            subtitleEn = "Cosmic Persian sanctuary unlocked by 5 ancient relics",
            subtitleFa = "پناهگاه کیهانی پارس • باز شده با ۵ عتیقه باستانی",
            skyTop = Color(0xFF05081B),
            skyBottom = Color(0xFF18113E),
            primaryNeon = Color(0xFFF4C430),
            secondaryNeon = Color(0xFF00B8A9),
            groundColor = Color(0xFF0C0E2B),
            unlockCostCrystals = 0,
            isIranianLegacy = true,
            isSecretWorld = true
        )
    )

    fun worldFor(worldId: Int): WorldThemeSpec = worlds.firstOrNull { it.worldId == worldId } ?: worlds.first()
}
