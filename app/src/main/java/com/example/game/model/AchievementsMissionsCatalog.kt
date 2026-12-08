package com.example.game.model

data class AchievementDef(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val descEn: String,
    val descFa: String,
    val target: Int,
    val rewardCrystals: Int
)

data class MissionTemplate(
    val id: String,
    val isWeekly: Boolean,
    val metricType: String,
    val titleEn: String,
    val titleFa: String,
    val target: Int,
    val rewardCrystals: Int
)

object AchievementsMissionsCatalog {
    val achievements: List<AchievementDef> = listOf(
        AchievementDef("ach_first_jump", "FIRST JUMP", "اولین پرش", "Perform your very first jump.", "اولین پرش خود را انجام دهید.", 1, 15),
        AchievementDef("ach_first_victory", "FIRST VICTORY", "اولین پیروزی", "Complete any stage.", "یک مرحله را به پایان برسانید.", 1, 30),
        AchievementDef("ach_perfect_run", "PERFECT RUN", "عبور بی‌نقص", "Clear a stage with zero crashes in one run.", "یک مرحله را بدون برخورد تمام کنید.", 1, 45),
        AchievementDef("ach_crystal_hunter", "CRYSTAL HUNTER", "شکارچی کریستال", "Collect 100 Crystals.", "۱۰۰ کریستال جمع‌آوری کنید.", 100, 40),
        AchievementDef("ach_crystal_tycoon", "CRYSTAL TYCOON", "گنجینه کریستال", "Collect 500 Crystals.", "۵۰۰ کریستال جمع‌آوری کنید.", 500, 100),
        AchievementDef("ach_master_jumper", "MASTER JUMPER", "استاد پرش", "Perform 250 jumps.", "۲۵۰ پرش انجام دهید.", 250, 35),
        AchievementDef("ach_1000_jumps", "1000 JUMPS", "هزار پرش", "Perform 1,000 total jumps.", "۱۰۰۰ پرش انجام دهید.", 1000, 80),
        AchievementDef("ach_speed_demon", "SPEED DEMON", "شیطان سرعت", "Finish a Time Attack stage.", "یک مرحله حمله زمانی را تمام کنید.", 1, 50),
        AchievementDef("ach_endless_survivor", "ENDLESS SURVIVOR", "بازمانده بی‌پایان", "Reach 500 score in Endless Run.", "در حالت بی‌پایان به امتیاز ۵۰۰ برسید.", 500, 60),
        AchievementDef("ach_endless_legend", "ENDLESS LEGEND", "افسانه بی‌پایان", "Reach 1,500 score in Endless Run.", "در حالت بی‌پایان به امتیاز ۱۵۰۰ برسید.", 1500, 120),
        AchievementDef("ach_portal_master", "PORTAL MASTER", "استاد پورتال", "Pass through 50 portals.", "از ۵۰ پورتال عبور کنید.", 50, 50),
        AchievementDef("ach_world_explorer", "WORLD EXPLORER", "کاشف جهان‌ها", "Complete stages in 5 different worlds.", "در ۵ جهان مختلف مرحله کامل کنید.", 5, 85),
        AchievementDef("ach_all_worlds", "DIMENSION SAVIOR", "ناجی ابعاد", "Complete stages in 10 different worlds.", "در ۱۰ جهان مختلف مرحله کامل کنید.", 10, 160),
        AchievementDef("ach_skin_collector", "SKIN COLLECTOR", "کلکسیونر پوسته", "Unlock 5 character skins.", "۵ پوسته شخصیت باز کنید.", 5, 65),
        AchievementDef("ach_skin_master", "STYLE ARCHITECT", "معمار سبک", "Unlock 15 character skins.", "۱۵ پوسته شخصیت باز کنید.", 15, 140),
        AchievementDef("ach_no_failure", "NO FAILURE", "بدون شکست", "Achieve 5 Perfect Runs.", "۵ عبور بی‌نقص ثبت کنید.", 5, 90),
        AchievementDef("ach_perfect_timing", "PERFECT TIMING", "زمان‌بندی طلایی", "Complete a Precision Mode stage.", "یک مرحله حالت دقت بالا را تمام کنید.", 1, 60),
        AchievementDef("ach_100_attempts", "100 ATTEMPTS", "صد تلاش", "Make 100 total attempts.", "۱۰۰ تلاش ثبت کنید.", 100, 40),
        AchievementDef("ach_practice_scholar", "PRACTICE SCHOLAR", "تمرین‌گر دقیق", "Use Practice Mode checkpoints 10 times.", "۱۰ بار در حالت تمرین چک‌پوینت ثبت کنید.", 10, 30),
        AchievementDef("ach_ability_adept", "ABILITY ADEPT", "ماهر قدرت‌ها", "Activate special abilities 25 times.", "۲۵ بار از قدرت ویژه استفاده کنید.", 25, 45),
        AchievementDef("ach_shield_saver", "SHIELD SAVER", "سپر نجات‌بخش", "Survive a crash using Energy Shield.", "با سپر انرژی از برخورد جان سالم به در ببرید.", 1, 40),
        AchievementDef("ach_challenger", "CHALLENGER", "چالش‌گر", "Clear a Challenge Mode run.", "یک مرحله حالت چالش را کامل کنید.", 1, 55),
        AchievementDef("ach_editor_creator", "LEVEL ARCHITECT", "طراح مرحله", "Create & validate a custom level.", "یک مرحله اختصاصی بسازید و تأیید کنید.", 1, 50),
        AchievementDef("ach_isfahan_visitor", "ISFAHAN DREAMER", "رویای اصفهان", "Complete Isfahan Dream in Iranian Legacy.", "مرحله رویای اصفهان را تمام کنید.", 1, 60),
        AchievementDef("ach_bridge_runner", "BRIDGE OF LIGHT", "پل نور", "Complete The Bridge of Light.", "مرحله پل نور را تمام کنید.", 1, 65),
        AchievementDef("ach_persepolis_hero", "PERSEPOLIS HEIR", "میراث تخت جمشید", "Complete Persepolis Rise.", "مرحله شکوه تخت جمشید را تمام کنید.", 1, 70),
        AchievementDef("ach_garden_keeper", "GARDEN KEEPER", "نگهبان باغ ایرانی", "Complete Persian Garden.", "مرحله باغ ایرانی را تمام کنید.", 1, 75),
        AchievementDef("ach_persian_relics", "RELIC SEEKER", "جوینده عتیقه‌ها", "Discover all 5 hidden Persian Relics.", "هر ۵ عتیقه پنهان میراث ایرانی را بیابید.", 5, 120),
        AchievementDef("ach_secret_persia", "SECRET OF PERSIA", "راز پارس", "Complete the secret Secret of Persia stage.", "مرحله مخفی راز پارس را تکمیل کنید.", 1, 200),
        AchievementDef("ach_ultimate_player", "ULTIMATE PLAYER", "بازیکن نهایی", "Complete 25 total stages.", "۲۵ مرحله را به پایان برسانید.", 25, 250)
    )

    val dailyMissions: List<MissionTemplate> = listOf(
        MissionTemplate("daily_crystals", false, "CRYSTALS", "Collect 20 Crystals", "جمع‌آوری ۲۰ کریستال", 20, 35),
        MissionTemplate("daily_jumps", false, "JUMPS", "Perform 30 Jumps", "انجام ۳۰ پرش", 30, 25),
        MissionTemplate("daily_clear", false, "STAGES_CLEARED", "Complete 1 Stage", "تکمیل ۱ مرحله", 1, 40),
        MissionTemplate("daily_portals", false, "PORTALS", "Pass 5 Portals", "عبور از ۵ پورتال", 5, 30),
        MissionTemplate("daily_endless", false, "ENDLESS_RUNS", "Play 1 Endless Run", "یک بار بازی در حالت بی‌پایان", 1, 35)
    )

    val weeklyMissions: List<MissionTemplate> = listOf(
        MissionTemplate("weekly_clears", true, "STAGES_CLEARED", "Complete 5 Stages", "تکمیل ۵ مرحله", 5, 120),
        MissionTemplate("weekly_records", true, "NEW_RECORDS", "Set 3 New Records", "ثبت ۳ رکورد جدید", 3, 110),
        MissionTemplate("weekly_crystals", true, "CRYSTALS", "Collect 200 Crystals", "جمع‌آوری ۲۰۰ کریستال", 200, 150),
        MissionTemplate("weekly_skin", true, "SKINS_UNLOCKED", "Unlock 1 New Cosmetic", "باز کردن ۱ پوسته یا افکت جدید", 1, 130)
    )
}
