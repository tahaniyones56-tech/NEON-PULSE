package com.example.game.levels

import com.example.audio.SynthTrackCatalog
import com.example.game.model.CulturalNote
import com.example.game.model.Difficulty
import com.example.game.model.LevelElement
import com.example.game.model.LevelSpec
import com.example.game.model.ObstacleType
import com.example.game.model.PortalType

object LevelGenerator {

    private val worldLevelNames: Map<Int, List<Pair<String, String>>> = mapOf(
        1 to listOf(
            "Neon Dawn" to "طلوع نئونی",
            "Skyline Dash" to "شتاب در آسمان‌خراش",
            "Metro Pulse" to "نبض مترو",
            "Tower Cascade" to "آبشار برج‌ها",
            "Metropolis Core" to "هسته کلان‌شهر"
        ),
        2 to listOf(
            "Conduit Entry" to "ورودی تونل",
            "Arc Corridor" to "راهروی قوسی",
            "Surge Pipe" to "لوله ولتاژ",
            "Fiber Velocity" to "سرعت فیبر نوری",
            "Tunnel Overdrive" to "اوج تونل سایبری"
        ),
        3 to listOf(
            "Prism Gate" to "دروازه منشور",
            "Glass Steps" to "پله‌های شیشه‌ای",
            "Facet Mirage" to "سراب بلورین",
            "Quartz Spire" to "مناره کوارتز",
            "Diamond Resonance" to "رزونانس الماس"
        ),
        4 to listOf(
            "Static Spark" to "جرقه الکتریکی",
            "Thunder Rail" to "ریل آذرخش",
            "Ion Tempest" to "طوفان یون",
            "Arc Reactor" to "راکتور قوس",
            "Lightning Singularity" to "تکینگی صاعقه"
        ),
        5 to listOf(
            "Frost Orbit" to "مدار یخی",
            "Glacier Bridge" to "پل یخچال",
            "Aurora Drift" to "رقص شفق",
            "Cryo Helix" to "مارپیچ سرما",
            "Absolute Zero" to "صفر مطلق"
        ),
        6 to listOf(
            "Valve Sector" to "بخش دریچه‌ها",
            "Acid Conduit" to "مجرای اسیدی",
            "Piston Beat" to "ضرب پیستون",
            "Turbine Core" to "هسته توربین",
            "Meltdown Protocol" to "پروتکل ذوب"
        ),
        7 to listOf(
            "Bit Stream" to "جریان بیت",
            "Logic Bridge" to "پل منطقی",
            "Voxel Horizon" to "افق واکسلی",
            "Cipher Labyrinth" to "هزارتوی رمز",
            "Root Kernel" to "کرنل اصلی"
        ),
        8 to listOf(
            "Umbra Path" to "مسیر سایه",
            "Ghost Grid" to "شبکه شبح",
            "Eclipse Gate" to "دروازه کسوف",
            "Phantom Veil" to "پرده فانتوم",
            "Obsidian Heart" to "قلب ابسیدین"
        ),
        9 to listOf(
            "Dawn Flare" to "شعله سپیده‌دم",
            "Corona Jump" to "جهش تاج خورشید",
            "Helios Track" to "مسیر هلیوس",
            "Solar Eclipse" to "خورشیدگرفتگی",
            "Supernova Spire" to "برج ابرنواختر"
        ),
        10 to listOf(
            "Omega Threshold" to "آستانه امگا",
            "Hyper Paradox" to "پارادوکس نوری",
            "Quantum Gauntlet" to "آزمون کوانتومی",
            "Convergence Nexus" to "تلاقی ابعاد",
            "Pulse Ascension" to "عروج پالس"
        ),
        11 to listOf(
            "Isfahan Dream" to "رویای اصفهان",
            "The Bridge of Light" to "پل نور",
            "Persepolis Rise" to "شکوه تخت جمشید",
            "Persian Garden" to "باغ ایرانی",
            "Gate of Civilization" to "دروازه تمدن"
        )
    )

    val allLevels: List<LevelSpec> by lazy { buildAll56Levels() }

    fun levelsForWorld(worldId: Int): List<LevelSpec> = allLevels.filter { it.worldId == worldId }

    fun findLevel(levelId: String): LevelSpec = allLevels.firstOrNull { it.levelId == levelId } ?: allLevels.first()

    private fun buildAll56Levels(): List<LevelSpec> {
        val list = mutableListOf<LevelSpec>()
        for (worldId in 1..11) {
            val names = worldLevelNames[worldId]!!
            val track = SynthTrackCatalog.trackForWorld(worldId)
            for (lvl in 1..5) {
                val difficulty = Difficulty.entries[lvl - 1]
                val baseSpeed = when (worldId) {
                    1 -> 8.2f + lvl * 0.45f
                    11 -> 8.6f + lvl * 0.50f
                    else -> 8.4f + (worldId * 0.14f) + (lvl * 0.55f)
                }
                val length = 155f + lvl * 28f + worldId * 4f
                val elements = buildStageChoreography(worldId, lvl, length)
                val notes = if (worldId == 11) culturalNotesForIranianLevel(lvl) else emptyList()
                val relicIdx = if (worldId == 11) (lvl - 1) else -1
                list.add(
                    LevelSpec(
                        levelId = "${worldId}_${lvl}",
                        worldId = worldId,
                        levelNumber = lvl,
                        nameEn = names[lvl - 1].first,
                        nameFa = names[lvl - 1].second,
                        difficulty = difficulty,
                        baseSpeed = baseSpeed,
                        bpm = track.bpm + (lvl - 1) * 2,
                        lengthUnits = length,
                        parTimeSec = (length / baseSpeed) * 0.92f,
                        elements = elements,
                        culturalNotes = notes,
                        relicBitIndex = relicIdx
                    )
                )
            }
        }

        // 56th level: SECRET OF PERSIA
        val secretLen = 290f
        list.add(
            LevelSpec(
                levelId = "12_1",
                worldId = 12,
                levelNumber = 1,
                nameEn = "SECRET OF PERSIA",
                nameFa = "راز پارس",
                difficulty = Difficulty.INSANE,
                baseSpeed = 11.4f,
                bpm = 136,
                lengthUnits = secretLen,
                parTimeSec = secretLen / 11.4f,
                elements = buildStageChoreography(12, 5, secretLen),
                culturalNotes = listOf(
                    CulturalNote(35f, "CYRUS CYLINDER — ANCIENT CHARTER OF HUMANITY", "استوانه کوروش — میراث جاودان تمدن ایران"),
                    CulturalNote(110f, "GONBAD-E QABUS — SOARING BRICK TOWER OF GOLESTAN", "برج گنبد قابوس — بلندترین برج آجری جهان"),
                    CulturalNote(195f, "ARG-E BAM — ANCIENT CITADEL OF KERMAN", "ارگ بم — بزرگ‌ترین بنای خشتی جهان")
                ),
                relicBitIndex = -1
            )
        )
        return list
    }

    private fun culturalNotesForIranianLevel(levelNumber: Int): List<CulturalNote> = when (levelNumber) {
        1 -> listOf(
            CulturalNote(35f, "ISFAHAN — HALF OF THE WORLD (NESF-E JAHAN)", "اصفهان — نصف جهان"),
            CulturalNote(105f, "NAQSH-E JAHAN SQUARE — UNESCO WORLD HERITAGE", "میدان نقش جهان — شاهکار معماری صفوی")
        )
        2 -> listOf(
            CulturalNote(40f, "SI-O-SE-POL — 33 ARCHES OVER ZAYANDEH RUD", "سی‌وسه‌پل — پل تاریخی با ۳۳ دهانه بر زاینده‌رود"),
            CulturalNote(125f, "KHAJU BRIDGE — ARCHITECTURE, WATER & ACOUSTIC DESIGN", "پل خواجو — پیوند نور، آب و مهندسی ایرانی")
        )
        3 -> listOf(
            CulturalNote(42f, "PERSEPOLIS — ANCIENT PERSIAN HERITAGE", "تخت جمشید — میراث باشکوه ایران باستان"),
            CulturalNote(135f, "GATE OF ALL NATIONS — SYMBOL OF UNITY", "دروازه ملل — نماد صلح و هم‌زیستی تمدن‌ها")
        )
        4 -> listOf(
            CulturalNote(40f, "PERSIAN GARDENS — SYMMETRY, WATER AND NATURE", "باغ ایرانی — تقارن، آب، سایه و آرامش"),
            CulturalNote(145f, "FIN GARDEN & SHAZDEH MAHAN — DESERT OASIS GENIUS", "باغ فین کاشان و باغ شازده ماهان — نبوغ مهندسی آب")
        )
        else -> listOf(
            CulturalNote(45f, "NASIR AL-MOLK — SYMPHONY OF LIGHT & STAINED GLASS", "مسجد نصیرالملک شیراز — رقص نور و رنگ"),
            CulturalNote(155f, "AZADI & MILAD — BRIDGING PAST AND FUTURE", "برج آزادی و برج میلاد — پیوند تاریخ و آینده ایران")
        )
    }

    private fun buildStageChoreography(worldId: Int, lvl: Int, lengthUnits: Float): List<LevelElement> {
        val els = mutableListOf<LevelElement>()
        val worldObstacles = obstaclePaletteForWorld(worldId)
        val worldPortals = portalPaletteForWorld(worldId)

        var cursorX = 18f
        var beatIndex = 0
        val minSpacing = (9.5f - lvl * 0.45f).coerceAtLeast(6.6f)
        var relicPlaced = false

        while (cursorX < lengthUnits - 16f) {
            val sectionType = (beatIndex + worldId + lvl) % 9

            when (sectionType) {
                0 -> {
                    // Ground obstacle + rhythmic crystal arc
                    val obs = worldObstacles[beatIndex % worldObstacles.size]
                    els.add(LevelElement(cursorX, 0f, 0.9f, 0.9f, obstacleType = obs))
                    els.add(LevelElement(cursorX, 2.3f, isCrystal = true))
                    if (lvl >= 3) {
                        els.add(LevelElement(cursorX + 0.95f, 0f, 0.9f, 0.9f, obstacleType = ObstacleType.ENERGY_SPIKE))
                    }
                    cursorX += minSpacing + 2.5f
                }
                1 -> {
                    // Elevated Light Bridge + Electric Floor hazard underneath (bonus upper route!)
                    val bridgeLen = 4.2f
                    els.add(LevelElement(cursorX, 1.5f, bridgeLen, 0.45f, obstacleType = ObstacleType.LIGHT_BRIDGE))
                    els.add(LevelElement(cursorX + 0.6f, 0f, bridgeLen - 0.6f, 0.35f, obstacleType = ObstacleType.ELECTRIC_FLOOR))
                    els.add(LevelElement(cursorX + bridgeLen * 0.5f, 2.8f, isCrystal = true))
                    if (lvl >= 2) {
                        els.add(LevelElement(cursorX + bridgeLen + 2.2f, 2.4f, 3.4f, 0.45f, obstacleType = ObstacleType.DISAPPEARING_PLATFORM, phaseOffset = beatIndex * 0.5f))
                        els.add(LevelElement(cursorX + bridgeLen + 3.8f, 3.8f, isCrystal = true))
                        cursorX += bridgeLen + 7.5f
                    } else {
                        cursorX += bridgeLen + 5.0f
                    }
                }
                2 -> {
                    // Moving platform or Invisible platform + Crystal bonus
                    val platType = if (worldId % 2 == 0 || lvl >= 4) ObstacleType.INVISIBLE_PLATFORM else ObstacleType.MOVING_PLATFORM
                    els.add(LevelElement(cursorX, 1.7f, 3.4f, 0.45f, obstacleType = platType, motionAmp = 0.7f, motionFreq = 1.9f))
                    els.add(LevelElement(cursorX + 1.5f, 3.1f, isCrystal = true))
                    els.add(LevelElement(cursorX + 6.2f, 0f, 0.95f, 1.0f, obstacleType = ObstacleType.ROTATING_BLADE))
                    cursorX += 11.5f
                }
                3 -> {
                    // Portal sequence!
                    val portal = worldPortals[(beatIndex / 2) % worldPortals.size]
                    els.add(LevelElement(cursorX, 1.4f, 1.2f, 2.4f, portalType = portal))

                    if (portal == PortalType.FLIGHT) {
                        // Safe flight corridor with upper & lower pillars
                        els.add(LevelElement(cursorX + 7.5f, 0f, 1.0f, 2.4f, obstacleType = ObstacleType.ENERGY_TOWER))
                        els.add(LevelElement(cursorX + 7.5f, 4.4f, isCrystal = true))
                        els.add(LevelElement(cursorX + 14.5f, 5.8f, 1.0f, 2.8f, obstacleType = ObstacleType.VERTICAL_LASER))
                        els.add(LevelElement(cursorX + 14.5f, 3.2f, isCrystal = true))
                        // Return to normal cube via Dimension Portal
                        els.add(LevelElement(cursorX + 21f, 1.5f, 1.2f, 2.4f, portalType = PortalType.DIMENSION))
                        cursorX += 27f
                    } else if (portal == PortalType.GRAVITY_REVERSE) {
                        // Reverse gravity corridor with ceiling hazard + return portal
                        els.add(LevelElement(cursorX + 7f, 7.6f, 0.9f, 1.0f, obstacleType = ObstacleType.CRYSTAL_BARRIER))
                        els.add(LevelElement(cursorX + 7f, 5.5f, isCrystal = true))
                        els.add(LevelElement(cursorX + 13.5f, 1.5f, 1.2f, 2.4f, portalType = PortalType.GRAVITY_NORMAL))
                        cursorX += 19.5f
                    } else {
                        els.add(LevelElement(cursorX + 6.5f, 0f, 0.9f, 1.0f, obstacleType = worldObstacles[(beatIndex + 1) % worldObstacles.size]))
                        els.add(LevelElement(cursorX + 6.5f, 2.4f, isCrystal = true))
                        cursorX += 13f
                    }
                }
                4 -> {
                    // Laser / Moving Wall rhythm jump
                    val wallObs = if (beatIndex % 2 == 0) ObstacleType.LASER_GATE else ObstacleType.MOVING_WALL
                    els.add(LevelElement(cursorX, 2.7f, 0.85f, 2.1f, obstacleType = wallObs, motionAmp = 0.95f, motionFreq = 2.1f))
                    els.add(LevelElement(cursorX, 1.0f, isCrystal = true))
                    cursorX += minSpacing + 2.0f
                }
                5 -> {
                    // Falling Block / Falling Crystal + Energy Ring
                    val fallObs = if (worldId == 3 || worldId == 5 || worldId == 11) ObstacleType.FALLING_CRYSTAL else ObstacleType.FALLING_BLOCK
                    els.add(LevelElement(cursorX + 1.5f, 5.4f, 0.95f, 1.0f, obstacleType = fallObs))
                    els.add(LevelElement(cursorX + 7.5f, 1.8f, 1.0f, 1.0f, obstacleType = ObstacleType.ROTATING_RING))
                    els.add(LevelElement(cursorX + 7.5f, 0.8f, isCrystal = true))
                    cursorX += 13.0f
                }
                6 -> {
                    // Environmental field (Magnetic / Gravity / Time / Speed trap) + obstacle
                    val envObs = when (beatIndex % 4) {
                        0 -> ObstacleType.MAGNETIC_FIELD
                        1 -> ObstacleType.GRAVITY_TRAP
                        2 -> ObstacleType.TIME_GATE
                        else -> ObstacleType.SPEED_TRAP
                    }
                    els.add(LevelElement(cursorX, 1.2f, 2.2f, 2.0f, obstacleType = envObs))
                    els.add(LevelElement(cursorX + 6.5f, 0f, 0.9f, 0.95f, obstacleType = ObstacleType.ENERGY_WAVE))
                    els.add(LevelElement(cursorX + 6.5f, 2.6f, isCrystal = true))
                    cursorX += 12.5f
                }
                7 -> {
                    // Dual-path bonus: Ground jump vs High Light Bridge with Hidden Relic!
                    els.add(LevelElement(cursorX, 1.7f, 3.6f, 0.45f, obstacleType = ObstacleType.LIGHT_BRIDGE))
                    els.add(LevelElement(cursorX + 4.8f, 3.0f, 3.6f, 0.45f, obstacleType = ObstacleType.LIGHT_BRIDGE))
                    if ((worldId == 11) && !relicPlaced && cursorX > lengthUnits * 0.48f) {
                        els.add(LevelElement(cursorX + 6.6f, 4.3f, isRelic = true))
                        relicPlaced = true
                    } else {
                        els.add(LevelElement(cursorX + 6.6f, 4.3f, isCrystal = true))
                    }
                    els.add(LevelElement(cursorX + 3.0f, 0f, 0.9f, 0.9f, obstacleType = ObstacleType.DIGITAL_GATE))
                    els.add(LevelElement(cursorX + 9.2f, 0f, 0.9f, 0.9f, obstacleType = ObstacleType.PLASMA_BARRIER))
                    cursorX += 15.0f
                }
                else -> {
                    // Moving Cube + Horizontal Laser rhythm test
                    els.add(LevelElement(cursorX, 2.1f, 0.95f, 0.95f, obstacleType = ObstacleType.MOVING_CUBE, motionAmp = 1.0f, motionFreq = 2.0f))
                    els.add(LevelElement(cursorX + 5.8f, 3.4f, 1.8f, 0.5f, obstacleType = ObstacleType.HORIZONTAL_LASER))
                    els.add(LevelElement(cursorX + 5.8f, 1.1f, isCrystal = true))
                    els.add(LevelElement(cursorX + 11.2f, 0f, 0.9f, 0.9f, obstacleType = ObstacleType.DIMENSION_BARRIER))
                    cursorX += 16.5f
                }
            }

            // Practice checkpoint marker every ~42 units
            if (beatIndex > 0 && beatIndex % 4 == 0) {
                els.add(LevelElement(cursorX - 2.0f, 0.5f, isCheckpoint = true))
            }

            beatIndex++
        }

        // Guarantee Iranian Legacy Relic placement if loop ended early
        if (worldId == 11 && !relicPlaced) {
            els.add(LevelElement(lengthUnits * 0.65f, 3.4f, isRelic = true))
        }

        // Final Victory Portal
        els.add(LevelElement(lengthUnits - 2f, 1.2f, 1.6f, 2.8f, portalType = PortalType.ENERGY))
        return els
    }

    private fun obstaclePaletteForWorld(worldId: Int): List<ObstacleType> = when (worldId) {
        1 -> listOf(ObstacleType.ENERGY_SPIKE, ObstacleType.DIGITAL_GATE, ObstacleType.ENERGY_TOWER)
        2 -> listOf(ObstacleType.LASER_GATE, ObstacleType.HORIZONTAL_LASER, ObstacleType.ENERGY_WAVE)
        3 -> listOf(ObstacleType.CRYSTAL_BARRIER, ObstacleType.FALLING_CRYSTAL, ObstacleType.ROTATING_RING)
        4 -> listOf(ObstacleType.ELECTRIC_FLOOR, ObstacleType.VERTICAL_LASER, ObstacleType.ENERGY_SPIKE)
        5 -> listOf(ObstacleType.FALLING_CRYSTAL, ObstacleType.CRYSTAL_BARRIER, ObstacleType.ROTATING_BLADE)
        6 -> listOf(ObstacleType.PLASMA_BARRIER, ObstacleType.MOVING_WALL, ObstacleType.ROTATING_BLADE)
        7 -> listOf(ObstacleType.DIGITAL_GATE, ObstacleType.MOVING_CUBE, ObstacleType.DIMENSION_BARRIER)
        8 -> listOf(ObstacleType.DIMENSION_BARRIER, ObstacleType.ROTATING_RING, ObstacleType.ENERGY_SPIKE)
        9 -> listOf(ObstacleType.ENERGY_WAVE, ObstacleType.ROTATING_BLADE, ObstacleType.LASER_GATE)
        10 -> listOf(ObstacleType.DIMENSION_BARRIER, ObstacleType.PLASMA_BARRIER, ObstacleType.VERTICAL_LASER)
        11 -> listOf(ObstacleType.CRYSTAL_BARRIER, ObstacleType.ENERGY_WAVE, ObstacleType.ROTATING_RING, ObstacleType.ENERGY_SPIKE)
        else -> listOf(ObstacleType.DIMENSION_BARRIER, ObstacleType.ROTATING_RING, ObstacleType.CRYSTAL_BARRIER, ObstacleType.ENERGY_WAVE)
    }

    private fun portalPaletteForWorld(worldId: Int): List<PortalType> = when (worldId) {
        1 -> listOf(PortalType.SPEED_BOOST, PortalType.FLIGHT, PortalType.ENERGY)
        2 -> listOf(PortalType.SPEED_BOOST, PortalType.GRAVITY_REVERSE, PortalType.TELEPORT)
        3 -> listOf(PortalType.MINI, PortalType.FLIGHT, PortalType.DIMENSION)
        4 -> listOf(PortalType.SPEED_BOOST, PortalType.ENERGY, PortalType.GRAVITY_REVERSE)
        5 -> listOf(PortalType.SLOW_MOTION, PortalType.FLIGHT, PortalType.GIANT)
        6 -> listOf(PortalType.MINI, PortalType.SPEED_BOOST, PortalType.TELEPORT)
        7 -> listOf(PortalType.DIMENSION, PortalType.TELEPORT, PortalType.FLIGHT)
        8 -> listOf(PortalType.GRAVITY_REVERSE, PortalType.MINI, PortalType.ENERGY)
        9 -> listOf(PortalType.FLIGHT, PortalType.SPEED_BOOST, PortalType.GIANT)
        10 -> listOf(PortalType.GRAVITY_REVERSE, PortalType.FLIGHT, PortalType.SPEED_BOOST, PortalType.DIMENSION)
        11 -> listOf(PortalType.FLIGHT, PortalType.ENERGY, PortalType.SLOW_MOTION, PortalType.DIMENSION)
        else -> listOf(PortalType.FLIGHT, PortalType.GRAVITY_REVERSE, PortalType.SPEED_BOOST, PortalType.TELEPORT)
    }
}
