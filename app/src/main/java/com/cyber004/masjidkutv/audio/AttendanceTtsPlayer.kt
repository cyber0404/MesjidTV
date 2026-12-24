package com.cyber004.masjidkutv.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import java.util.Locale

object AttendanceTtsPlayer : TextToSpeech.OnInitListener {

    private const val TAG = "AttendanceTtsPlayer"
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var pendingText: String? = null
    private var pendingVolume: Float = 1.0f

    fun init(context: Context) {
        if (tts == null) {
            try {
                tts = TextToSpeech(context.applicationContext, this)
            } catch (e: Exception) {
                Log.e(TAG, "Error initializing Attendance TTS: ${e.message}", e)
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            val ttsEngine = tts ?: return
            
            // Set Indonesian Locale
            val idLocale = Locale("id", "ID")
            val result = ttsEngine.setLanguage(idLocale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                val inLocale = Locale("in", "ID")
                val altResult = ttsEngine.setLanguage(inLocale)
                if (altResult == TextToSpeech.LANG_MISSING_DATA || altResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    ttsEngine.language = Locale.getDefault()
                }
            }

            // Attempt to choose a high-quality natural Indonesian voice
            try {
                val voices = ttsEngine.voices
                if (voices != null) {
                    val idVoices = voices.filter { it.locale.language.equals("id", ignoreCase = true) || it.locale.language.equals("in", ignoreCase = true) }
                    val highQualityVoice = idVoices.firstOrNull { voice ->
                        voice.quality >= Voice.QUALITY_HIGH && !voice.isNetworkConnectionRequired
                    } ?: idVoices.firstOrNull()

                    if (highQualityVoice != null) {
                        ttsEngine.voice = highQualityVoice
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Voice selection fallback: ${e.message}")
            }

            // Natural speech cadence
            ttsEngine.setPitch(1.02f)
            ttsEngine.setSpeechRate(1.0f)

            pendingText?.let { text ->
                speak(text, pendingVolume)
                pendingText = null
            }
        } else {
            isInitialized = false
            Log.e(TAG, "TTS Initialization failed with status: $status")
        }
    }

    fun speak(text: String, volume: Float = 1.0f) {
        if (text.isBlank()) return

        if (!isInitialized || tts == null) {
            pendingText = text
            pendingVolume = volume
            return
        }

        try {
            val ttsEngine = tts ?: return
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0f, 1f))
            }
            val utteranceId = "ATTENDANCE_${System.currentTimeMillis()}"
            ttsEngine.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        } catch (e: Exception) {
            Log.e(TAG, "Error playing attendance speech: ${e.message}", e)
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {}
    }

    fun destroy() {
        try {
            tts?.stop()
            tts?.shutdown()
            tts = null
            isInitialized = false
        } catch (_: Exception) {}
    }
}
