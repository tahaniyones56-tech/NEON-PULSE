package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

enum class SfxType {
    JUMP,
    LAND,
    CRYSTAL,
    PORTAL,
    COLLISION,
    DEATH,
    VICTORY,
    MENU_CLICK,
    ACHIEVEMENT,
    LEVEL_UNLOCK,
    ABILITY
}

private data class ActiveSfxVoice(
    var active: Boolean = false,
    var type: SfxType = SfxType.MENU_CLICK,
    var elapsedSamples: Int = 0,
    var totalSamples: Int = 1,
    var phase: Float = 0f
)

class AudioEngine {
    companion object {
        private const val SAMPLE_RATE = 22050
        private const val BUFFER_FRAMES = 512
        private const val MAX_SFX_VOICES = 8
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playbackJob: Job? = null
    private var audioTrack: AudioTrack? = null

    @Volatile private var currentTrack: SynthTrackSpec = SynthTrackCatalog.menuTheme
    @Volatile private var musicPlaying: Boolean = false
    @Volatile private var musicVolume: Float = 0.78f
    @Volatile private var sfxVolume: Float = 0.85f
    @Volatile private var musicMuted: Boolean = false
    @Volatile private var sfxMuted: Boolean = false

    // Sample-accurate beat telemetry read by GameEngine & Canvas
    @Volatile var beatProgress: Float = 0f
        private set
    @Volatile var currentBeatIndex: Int = 0
        private set
    @Volatile var pulseEnergy: Float = 0f
        private set

    private val sfxVoices = Array(MAX_SFX_VOICES) { ActiveSfxVoice() }
    private val sfxLock = Any()

    fun start() {
        if (playbackJob?.isActive == true) return
        playbackJob = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(BUFFER_FRAMES * 4)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(SAMPLE_RATE)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            audioTrack = track
            runCatching { track.play() }.onFailure {
                runCatching { track.release() }
                return@launch
            }

            val pcm = ShortArray(BUFFER_FRAMES)
            var totalSamples = 0L
            var bassPhase = 0f
            var leadPhase = 0f
            var pluckPhase = 0f
            var subPhase = 0f
            var lfsr = 0x5A17

            while (isActive) {
                val spec = currentTrack
                val bpm = spec.bpm.coerceIn(80, 180)
                val samplesPerBeat = (SAMPLE_RATE * 60f / bpm)
                val samplesPerStep = (samplesPerBeat / 4f).coerceAtLeast(100f)
                val mVol = if (musicPlaying && !musicMuted) musicVolume else 0f
                val sVol = if (!sfxMuted) sfxVolume else 0f

                for (i in 0 until BUFFER_FRAMES) {
                    var mix = 0f

                    if (mVol > 0.001f) {
                        val stepFloat = totalSamples / samplesPerStep
                        val stepIndex = stepFloat.toInt()
                        val stepPos = stepFloat - stepIndex
                        val patternIdx = stepIndex % 16

                        // Update beat telemetry once per frame block
                        val beatFloat = totalSamples / samplesPerBeat
                        val beatIdx = beatFloat.toInt()
                        val beatFrac = beatFloat - beatIdx
                        beatProgress = beatFrac
                        currentBeatIndex = beatIdx
                        pulseEnergy = exp(-beatFrac * 4.5f)

                        // Kick / Daf Drum
                        val isKick = if (spec.dafPercussion) {
                            (patternIdx % 4 == 0) || (patternIdx == 6) || (patternIdx == 14)
                        } else {
                            patternIdx % 4 == 0
                        }
                        if (isKick && stepPos < 0.85f) {
                            val t = stepPos * (samplesPerStep / SAMPLE_RATE)
                            val kickFreq = if (spec.dafPercussion) 135f * exp(-t * 16f) + 52f else 150f * exp(-t * 24f) + 46f
                            subPhase += kickFreq / SAMPLE_RATE
                            if (subPhase > 1f) subPhase -= 1f
                            mix += sin(subPhase * 2f * PI.toFloat()) * exp(-t * 12f) * 0.48f
                        }

                        // Hi-hat / Daf Jingle
                        val isHat = (patternIdx % 2 == 1)
                        if (isHat && stepPos < 0.35f) {
                            lfsr = (lfsr shl 1) xor if ((lfsr and 0x8000) != 0) 0x1021 else 0
                            val noise = ((lfsr and 0xFFFF) / 32768f) - 1f
                            val env = exp(-stepPos * 14f)
                            mix += noise * env * (if (spec.dafPercussion) 0.14f else 0.09f)
                        }

                        // Bassline
                        val bassNote = spec.bassPattern[patternIdx]
                        if (bassNote >= 0) {
                            val semi = spec.scaleSemitones[bassNote % spec.scaleSemitones.size]
                            val freq = spec.baseFreqHz * 2f.pow(semi / 12f)
                            bassPhase += freq / SAMPLE_RATE
                            if (bassPhase > 1f) bassPhase -= 1f
                            val saw = (bassPhase * 2f - 1f)
                            val sub = sin(bassPhase * 2f * PI.toFloat())
                            val env = exp(-stepPos * 3.2f)
                            mix += (saw * 0.35f + sub * 0.65f) * env * 0.28f
                        }

                        // Lead / Persian Santur Pluck & Ney Flute
                        val leadNote = spec.leadPattern[patternIdx]
                        if (leadNote >= 0) {
                            val semi = spec.scaleSemitones[leadNote % spec.scaleSemitones.size]
                            val freq = spec.baseFreqHz * 2f * 2f.pow(semi / 12f)
                            leadPhase += freq / SAMPLE_RATE
                            if (leadPhase > 1f) leadPhase -= 1f

                            if (spec.persianPluckMix > 0.05f) {
                                // Santur/Tar harmonic plucked shimmer (fundamental + octave + 3rd harmonic)
                                pluckPhase += (freq * 2f) / SAMPLE_RATE
                                if (pluckPhase > 1f) pluckPhase -= 1f
                                val pWave = sin(leadPhase * 2f * PI.toFloat()) * 0.65f +
                                    sin(pluckPhase * 2f * PI.toFloat()) * 0.35f
                                val pEnv = exp(-stepPos * 5.8f)
                                mix += pWave * pEnv * 0.28f * spec.persianPluckMix
                            }

                            if (spec.fluteLeadMix > 0.05f) {
                                // Breath-modulated Ney tone
                                val vibrato = 1f + 0.008f * sin(stepPos * 12f)
                                val fWave = sin(leadPhase * vibrato * 2f * PI.toFloat())
                                val fEnv = (stepPos * 6f).coerceAtMost(1f) * exp(-stepPos * 1.8f)
                                mix += fWave * fEnv * 0.18f * spec.fluteLeadMix
                            }

                            if (spec.persianPluckMix < 0.5f) {
                                // Crisp electronic synth lead
                                val sq = if (leadPhase < 0.45f) 1f else -1f
                                val sEnv = exp(-stepPos * 2.8f)
                                mix += sq * sEnv * 0.16f
                            }
                        }
                        mix *= mVol
                    } else {
                        // Still advance silent beat clock when muted/paused menu preview
                        val beatFloat = totalSamples / samplesPerBeat
                        beatProgress = beatFloat - beatFloat.toInt()
                        currentBeatIndex = beatFloat.toInt()
                        pulseEnergy = exp(-beatProgress * 4.5f)
                    }

                    // Mix SFX voices
                    if (sVol > 0.001f) {
                        var sfxMix = 0f
                        synchronized(sfxLock) {
                            for (v in sfxVoices) {
                                if (!v.active) continue
                                val progress = v.elapsedSamples.toFloat() / v.totalSamples.toFloat()
                                if (progress >= 1f) {
                                    v.active = false
                                    continue
                                }
                                sfxMix += synthesizeSfxSample(v, progress)
                                v.elapsedSamples++
                            }
                        }
                        mix += sfxMix * sVol
                    }

                    totalSamples++
                    val clamped = (mix * 0.78f).coerceIn(-0.98f, 0.98f)
                    pcm[i] = (clamped * 32767f).toInt().toShort()
                }

                runCatching { track.write(pcm, 0, BUFFER_FRAMES) }.onFailure { break }
            }

            runCatching {
                track.pause()
                track.flush()
                track.release()
            }
            audioTrack = null
        }
    }

    private fun synthesizeSfxSample(v: ActiveSfxVoice, p: Float): Float {
        val freq = when (v.type) {
            SfxType.JUMP -> 340f + 420f * p
            SfxType.LAND -> 140f - 60f * p
            SfxType.CRYSTAL -> if (p < 0.45f) 880f else 1320f
            SfxType.PORTAL -> 260f + 560f * sin(p * PI.toFloat())
            SfxType.COLLISION -> 190f - 130f * p
            SfxType.DEATH -> 240f * exp(-p * 3.5f)
            SfxType.VICTORY -> when {
                p < 0.25f -> 523.25f
                p < 0.50f -> 659.25f
                p < 0.75f -> 783.99f
                else -> 1046.50f
            }
            SfxType.MENU_CLICK -> 680f - 180f * p
            SfxType.ACHIEVEMENT -> if (p < 0.5f) 784f else 1174f
            SfxType.LEVEL_UNLOCK -> 440f + 440f * p
            SfxType.ABILITY -> 420f + 620f * p
        }
        v.phase += freq / SAMPLE_RATE
        if (v.phase > 1f) v.phase -= 1f
        val raw = when (v.type) {
            SfxType.DEATH, SfxType.COLLISION -> (v.phase * 2f - 1f)
            SfxType.CRYSTAL, SfxType.VICTORY, SfxType.ACHIEVEMENT -> sin(v.phase * 2f * PI.toFloat())
            else -> if (v.phase < 0.5f) 0.7f else -0.7f
        }
        val env = exp(-p * if (v.type == SfxType.VICTORY) 1.8f else 4.2f)
        return raw * env * 0.42f
    }

    fun playSfx(type: SfxType) {
        if (sfxMuted || sfxVolume <= 0.01f) return
        val durationMs = when (type) {
            SfxType.VICTORY -> 650
            SfxType.ACHIEVEMENT, SfxType.LEVEL_UNLOCK -> 380
            SfxType.DEATH, SfxType.PORTAL -> 280
            SfxType.CRYSTAL, SfxType.ABILITY -> 180
            SfxType.JUMP -> 130
            SfxType.LAND, SfxType.COLLISION -> 110
            SfxType.MENU_CLICK -> 65
        }
        val samples = (SAMPLE_RATE * durationMs / 1000).coerceAtLeast(256)
        synchronized(sfxLock) {
            val slot = sfxVoices.firstOrNull { !it.active } ?: sfxVoices[0]
            slot.active = true
            slot.type = type
            slot.elapsedSamples = 0
            slot.totalSamples = samples
            slot.phase = 0f
        }
    }

    fun setWorldMusic(worldId: Int, play: Boolean = true) {
        currentTrack = if (worldId == 0) SynthTrackCatalog.menuTheme else SynthTrackCatalog.trackForWorld(worldId)
        musicPlaying = play
    }

    fun setMenuMusic(play: Boolean = true) {
        currentTrack = SynthTrackCatalog.menuTheme
        musicPlaying = play
    }

    fun pauseMusic() {
        musicPlaying = false
    }

    fun resumeMusic() {
        musicPlaying = true
    }

    fun updateVolumes(
        musicVol: Float,
        sfxVol: Float,
        muteMusic: Boolean,
        muteSfx: Boolean
    ) {
        this.musicVolume = musicVol.coerceIn(0f, 1f)
        this.sfxVolume = sfxVol.coerceIn(0f, 1f)
        this.musicMuted = muteMusic
        this.sfxMuted = muteSfx
    }

    fun release() {
        playbackJob?.cancel()
        playbackJob = null
    }
}
