package com.cyber004.masjidkutv.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.net.Uri
import android.util.Log
import com.cyber004.masjidkutv.R
import com.cyber004.masjidkutv.data.model.MosqueConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.sin

object BuzzerSoundPlayer {

    private const val TAG = "BuzzerSoundPlayer"
    private var toneGenerator: ToneGenerator? = null
    private var activeMediaPlayer: MediaPlayer? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
        } catch (_: Exception) {}
    }

    /**
     * Plays the configured prayer arrival alert (Adhan arrival).
     */
    fun playPrayerArrivalAlert(
        context: Context?,
        config: MosqueConfig,
        scope: CoroutineScope
    ) {
        if (!config.soundAlertEnabled) return
        playPrayerArrivalAlertWithType(
            context = context,
            beepType = config.prayerBeepType,
            volume = config.prayerBeepVolume,
            customPath = config.customPrayerBeepPath,
            scope = scope
        )
    }

    /**
     * Plays prayer arrival alert with specific type and volume parameters (for live test & preview).
     */
    fun playPrayerArrivalAlertWithType(
        context: Context?,
        beepType: String,
        volume: Int,
        customPath: String = "",
        scope: CoroutineScope
    ) {
        val volumeScale = (volume.coerceIn(10, 100)) / 100f

        when (beepType.uppercase()) {
            "CUSTOM_PRESET" -> {
                if (context != null) {
                    playPresetRawAudio(context, R.raw.beep_prayer_alert, volumeScale)
                } else {
                    playAdhanArrivalChime(scope, volumeScale)
                }
            }
            "CUSTOM_UPLOAD" -> {
                if (context != null && customPath.isNotBlank() && File(customPath).exists()) {
                    playCustomAudioFile(context, customPath, volumeScale)
                } else if (context != null) {
                    playPresetRawAudio(context, R.raw.beep_prayer_alert, volumeScale)
                } else {
                    playAdhanArrivalChime(scope, volumeScale)
                }
            }
            "ISLAMIC_CHIME" -> {
                playAdhanArrivalChime(scope, volumeScale)
            }
            "GENTLE_BEEP" -> {
                playTimeMarkerChime(scope, volumeScale)
            }
            else -> {
                // DEFAULT_TONE (3 rhythmic standard electronic beeps)
                scope.launch(Dispatchers.IO) {
                    try {
                        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 250)
                        delay(350)
                        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 250)
                        delay(350)
                        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 450)
                    } catch (_: Exception) {
                        if (context != null) {
                            playPresetRawAudio(context, R.raw.beep_prayer_alert, volumeScale)
                        } else {
                            playAdhanArrivalChime(scope, volumeScale)
                        }
                    }
                }
            }
        }
    }

    /**
     * Plays raw resource audio via MediaPlayer safely.
     */
    fun playPresetRawAudio(context: Context?, resId: Int, volumeScale: Float = 1.0f) {
        if (context == null) return
        try {
            stopActivePlayer()
            val mp = MediaPlayer.create(context.applicationContext, resId) ?: return
            activeMediaPlayer = mp
            mp.setVolume(volumeScale, volumeScale)
            mp.setOnCompletionListener {
                it.release()
                if (activeMediaPlayer == it) activeMediaPlayer = null
            }
            mp.start()
        } catch (e: Exception) {
            Log.e(TAG, "playPresetRawAudio error: ${e.message}")
        }
    }

    /**
     * Plays a custom uploaded audio file via MediaPlayer.
     */
    fun playCustomAudioFile(context: Context?, filePath: String, volumeScale: Float = 1.0f) {
        if (context == null) return
        try {
            stopActivePlayer()
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(context.applicationContext, Uri.fromFile(File(filePath)))
                setVolume(volumeScale, volumeScale)
                prepare()
                start()
            }
            activeMediaPlayer = mp
            mp.setOnCompletionListener {
                it.release()
                if (activeMediaPlayer == it) activeMediaPlayer = null
            }
        } catch (e: Exception) {
            Log.e(TAG, "playCustomAudioFile error: ${e.message}")
        }
    }

    fun stopActivePlayer() {
        try {
            activeMediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Exception) {}
        activeMediaPlayer = null
    }

    /**
     * Plays a pleasant 6-tone Islamic harp chime alert for Adhan arrival
     */
    fun playAdhanArrivalChime(scope: CoroutineScope, volumeScale: Float = 1.0f) {
        scope.launch(Dispatchers.IO) {
            // E4, G#4, B4, E5, G#5, B5 arpeggio melody
            val notes = listOf(
                330 to 180,
                415 to 180,
                493 to 180,
                659 to 200,
                830 to 220,
                987 to 450
            )
            playSyntheticMelody(notes, volumeScale)
        }
    }

    /**
     * Plays a pleasant gentle 3-tone chime alert (G#4, B4, E5)
     */
    fun playTimeMarkerChime(scope: CoroutineScope, volumeScale: Float = 1.0f) {
        scope.launch(Dispatchers.IO) {
            val notes = listOf(
                415 to 220,
                493 to 220,
                659 to 400
            )
            playSyntheticMelody(notes, volumeScale)
        }
    }

    /**
     * Short beep for last 5 seconds countdown before Iqomah / Adhan
     */
    fun playCountdownBeep(isFinal: Boolean = false, config: MosqueConfig? = null, context: Context? = null) {
        try {
            if (isFinal) {
                if (context != null && config != null && (config.prayerBeepType == "CUSTOM_PRESET" || config.prayerBeepType == "CUSTOM_UPLOAD")) {
                    val volumeScale = (config.prayerBeepVolume.coerceIn(10, 100)) / 100f
                    if (config.prayerBeepType == "CUSTOM_UPLOAD" && config.customPrayerBeepPath.isNotBlank() && File(config.customPrayerBeepPath).exists()) {
                        playCustomAudioFile(context, config.customPrayerBeepPath, volumeScale)
                    } else {
                        playPresetRawAudio(context, R.raw.beep_prayer_alert, volumeScale)
                    }
                    return
                }
                toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 700)
            } else {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
            }
        } catch (_: Exception) {}
    }

    /**
     * Synthesizes smooth sine wave melody via AudioTrack as a single continuous buffer
     */
    private fun playSyntheticMelody(notes: List<Pair<Int, Int>>, volumeScale: Float = 1.0f) {
        try {
            val sampleRate = 22050
            var totalSamples = 0
            for ((_, dur) in notes) {
                totalSamples += (dur * sampleRate) / 1000
            }
            val buffer = ShortArray(totalSamples)
            var offset = 0
            val doublePi = 2.0 * Math.PI

            for ((freqHz, durMs) in notes) {
                val noteSamples = (durMs * sampleRate) / 1000
                for (i in 0 until noteSamples) {
                    val envelope = (1.0 - (i.toDouble() / noteSamples.toDouble())).coerceIn(0.0, 1.0)
                    val sample = (sin(doublePi * i * freqHz / sampleRate) * 32767 * envelope * volumeScale * 0.85).toInt()
                    if (offset + i < buffer.size) {
                        buffer[offset + i] = sample.coerceIn(-32768, 32767).toShort()
                    }
                }
                offset += noteSamples
            }

            val audioTrack = AudioTrack(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
                buffer.size * 2,
                AudioTrack.MODE_STATIC,
                AudioManager.AUDIO_SESSION_ID_GENERATE
            )
            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()

            CoroutineScope(Dispatchers.IO).launch {
                val totalDurationMs = notes.sumOf { it.second } + 200
                delay(totalDurationMs.toLong())
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (_: Exception) {}
            }
        } catch (e: Exception) {
            Log.e(TAG, "playSyntheticMelody fallback: ${e.message}")
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 400)
            } catch (_: Exception) {}
        }
    }
}
