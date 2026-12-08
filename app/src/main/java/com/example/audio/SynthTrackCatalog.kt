package com.example.audio

enum class SynthGenre {
    SYNTHWAVE,
    CYBERPUNK_BASS,
    FUTURE_BASS,
    EDM_DRIVE,
    AMBIENT_ELECTRONIC,
    DIGITAL_RHYTHM,
    PERSIAN_ELECTRONIC,
    COSMIC_PERSIAN
}

data class SynthTrackSpec(
    val id: String,
    val title: String,
    val genre: SynthGenre,
    val bpm: Int,
    val baseFreqHz: Float,
    val scaleSemitones: List<Int>,
    val bassPattern: List<Int>,
    val leadPattern: List<Int>,
    val persianPluckMix: Float = 0f,
    val fluteLeadMix: Float = 0f,
    val dafPercussion: Boolean = false
)

object SynthTrackCatalog {
    // Persian Dastgah-inspired intervals (e.g., Chahargah / Esfahan / Homayoun microtonal-friendly approximations in 12-TET + quarter-tone bend)
    private val scaleMinor = listOf(0, 2, 3, 5, 7, 8, 10, 12)
    private val scalePhrygian = listOf(0, 1, 4, 5, 7, 8, 10, 12)
    private val scaleDorian = listOf(0, 2, 3, 5, 7, 9, 10, 12)
    private val scalePersianChahargah = listOf(0, 1, 4, 5, 7, 8, 11, 12)
    private val scalePersianEsfahan = listOf(0, 2, 3, 6, 7, 8, 11, 12)

    val menuTheme = SynthTrackSpec(
        id = "track_menu",
        title = "Pulse Horizon",
        genre = SynthGenre.AMBIENT_ELECTRONIC,
        bpm = 112,
        baseFreqHz = 110f,
        scaleSemitones = scaleMinor,
        bassPattern = listOf(0, -1, 0, -1, 3, -1, 4, -1, 0, -1, 0, -1, 5, -1, 4, -1),
        leadPattern = listOf(0, 4, 7, 4, 3, 5, 7, -1, 0, 2, 4, 7, 5, 4, 2, -1)
    )

    val worldTracks: Map<Int, SynthTrackSpec> = mapOf(
        1 to SynthTrackSpec(
            id = "track_w1",
            title = "Neon Skyline Drive",
            genre = SynthGenre.SYNTHWAVE,
            bpm = 128,
            baseFreqHz = 110f,
            scaleSemitones = scaleMinor,
            bassPattern = listOf(0, 0, -1, 0, 3, 3, -1, 3, 4, 4, -1, 4, 2, 2, -1, 4),
            leadPattern = listOf(0, -1, 4, 7, -1, 5, 4, -1, 2, -1, 4, 5, 7, -1, 4, 2)
        ),
        2 to SynthTrackSpec(
            id = "track_w2",
            title = "Tunnel Protocol",
            genre = SynthGenre.CYBERPUNK_BASS,
            bpm = 134,
            baseFreqHz = 98f,
            scaleSemitones = scalePhrygian,
            bassPattern = listOf(0, 0, 0, -1, 1, 1, -1, 0, 3, 3, -1, 1, 4, -1, 1, 0),
            leadPattern = listOf(7, -1, 4, 1, 0, -1, 4, 5, 7, -1, 8, 7, 4, -1, 1, 0)
        ),
        3 to SynthTrackSpec(
            id = "track_w3",
            title = "Prism Refraction",
            genre = SynthGenre.FUTURE_BASS,
            bpm = 126,
            baseFreqHz = 130.8f,
            scaleSemitones = scaleDorian,
            bassPattern = listOf(0, -1, 4, -1, 3, -1, 5, -1, 2, -1, 4, -1, 6, -1, 4, -1),
            leadPattern = listOf(7, 5, 4, 2, 4, 7, -1, 5, 4, 2, 0, 2, 4, 5, 7, -1)
        ),
        4 to SynthTrackSpec(
            id = "track_w4",
            title = "High Voltage Surge",
            genre = SynthGenre.EDM_DRIVE,
            bpm = 140,
            baseFreqHz = 116.5f,
            scaleSemitones = scalePhrygian,
            bassPattern = listOf(0, 0, 7, 0, 0, 0, 5, 0, 3, 3, 7, 3, 4, 4, 5, 1),
            leadPattern = listOf(0, 4, 7, 4, 8, 7, 4, 1, 0, 4, 7, 8, 7, 5, 4, 1)
        ),
        5 to SynthTrackSpec(
            id = "track_w5",
            title = "Cryo Starlight",
            genre = SynthGenre.AMBIENT_ELECTRONIC,
            bpm = 122,
            baseFreqHz = 146.8f,
            scaleSemitones = scaleMinor,
            bassPattern = listOf(0, -1, -1, 0, 4, -1, -1, 4, 3, -1, -1, 3, 5, -1, 4, -1),
            leadPattern = listOf(7, -1, 5, -1, 4, 2, 0, -1, 2, -1, 4, -1, 7, 5, 4, -1)
        ),
        6 to SynthTrackSpec(
            id = "track_w6",
            title = "Reactor Pulse",
            genre = SynthGenre.CYBERPUNK_BASS,
            bpm = 136,
            baseFreqHz = 92.5f,
            scaleSemitones = scalePhrygian,
            bassPattern = listOf(0, 1, 0, 0, 3, 1, 0, -1, 0, 1, 4, 0, 5, 4, 1, 0),
            leadPattern = listOf(0, -1, 1, 4, -1, 5, 4, 1, 0, -1, 7, 5, 4, -1, 1, 0)
        ),
        7 to SynthTrackSpec(
            id = "track_w7",
            title = "Matrix Vector",
            genre = SynthGenre.DIGITAL_RHYTHM,
            bpm = 132,
            baseFreqHz = 123.5f,
            scaleSemitones = scaleDorian,
            bassPattern = listOf(0, 0, 4, 0, 2, 2, 5, 2, 3, 3, 6, 3, 4, 4, 7, 4),
            leadPattern = listOf(4, 7, 5, 4, 2, 4, 7, -1, 6, 7, 5, 4, 2, 0, 2, 4)
        ),
        8 to SynthTrackSpec(
            id = "track_w8",
            title = "Obsidian Echo",
            genre = SynthGenre.AMBIENT_ELECTRONIC,
            bpm = 124,
            baseFreqHz = 103.8f,
            scaleSemitones = scaleMinor,
            bassPattern = listOf(0, -1, 0, 4, -1, 3, -1, 2, 0, -1, 5, -1, 4, -1, 1, -1),
            leadPattern = listOf(0, -1, 3, -1, 5, 4, 2, -1, 7, -1, 5, -1, 4, 3, 0, -1)
        ),
        9 to SynthTrackSpec(
            id = "track_w9",
            title = "Helios Overdrive",
            genre = SynthGenre.FUTURE_BASS,
            bpm = 138,
            baseFreqHz = 130.8f,
            scaleSemitones = scaleDorian,
            bassPattern = listOf(0, 4, 0, 7, 3, 5, 3, 7, 4, 7, 4, 5, 2, 4, 5, 7),
            leadPattern = listOf(7, 5, 7, 4, 5, 4, 2, 4, 7, 5, 7, 8, 7, 5, 4, 2)
        ),
        10 to SynthTrackSpec(
            id = "track_w10",
            title = "Omega Singularity",
            genre = SynthGenre.EDM_DRIVE,
            bpm = 146,
            baseFreqHz = 110f,
            scaleSemitones = scalePhrygian,
            bassPattern = listOf(0, 0, 4, 7, 1, 1, 5, 7, 3, 3, 7, 5, 4, 5, 7, 8),
            leadPattern = listOf(0, 4, 7, 8, 7, 4, 5, 7, 8, 7, 5, 4, 1, 4, 5, 7)
        ),
        11 to SynthTrackSpec(
            id = "track_w11_persia",
            title = "Esfahan Cyber Santur",
            genre = SynthGenre.PERSIAN_ELECTRONIC,
            bpm = 128,
            baseFreqHz = 123.5f,
            scaleSemitones = scalePersianEsfahan,
            bassPattern = listOf(0, -1, 4, 0, 3, -1, 4, 0, 0, -1, 5, 4, 3, 2, 0, -1),
            leadPattern = listOf(0, 2, 3, 6, 7, 6, 3, 2, 3, 6, 7, 8, 7, 6, 3, 0),
            persianPluckMix = 0.85f,
            fluteLeadMix = 0.45f,
            dafPercussion = true
        ),
        12 to SynthTrackSpec(
            id = "track_secret_persia",
            title = "Secret of Persia (Chahargah)",
            genre = SynthGenre.COSMIC_PERSIAN,
            bpm = 136,
            baseFreqHz = 130.8f,
            scaleSemitones = scalePersianChahargah,
            bassPattern = listOf(0, 0, 4, 0, 1, 4, 5, 4, 0, 0, 4, 7, 5, 4, 1, 0),
            leadPattern = listOf(0, 1, 4, 5, 7, 8, 11, 12, 11, 8, 7, 5, 4, 1, 4, 0),
            persianPluckMix = 0.9f,
            fluteLeadMix = 0.6f,
            dafPercussion = true
        )
    )

    fun trackForWorld(worldId: Int): SynthTrackSpec = worldTracks[worldId] ?: menuTheme
}
