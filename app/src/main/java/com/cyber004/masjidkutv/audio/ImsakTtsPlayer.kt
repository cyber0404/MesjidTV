package com.cyber004.masjidkutv.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

enum class TtsState {
    IDLE,
    INITIALIZING,
    READY,
    SPEAKING,
    ERROR
}

data class TtsPlaybackInfo(
    val state: TtsState = TtsState.IDLE,
    val isSpeaking: Boolean = false,
    val lastSpokenText: String = "",
    val errorMessage: String = ""
)

object ImsakTtsPlayer : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var pendingText: String? = null
    private var pendingVolume: Float = 1.0f
    private var pendingSpeechRate: Float = 1.0f

    private val _ttsInfo = MutableStateFlow(TtsPlaybackInfo())
    val ttsInfo: StateFlow<TtsPlaybackInfo> = _ttsInfo.asStateFlow()

    fun init(context: Context) {
        if (tts == null) {
            _ttsInfo.update { it.copy(state = TtsState.INITIALIZING) }
            try {
                tts = TextToSpeech(context.applicationContext, this)
            } catch (e: Exception) {
                _ttsInfo.update {
                    it.copy(
                        state = TtsState.ERROR,
                        errorMessage = e.localizedMessage ?: "Error inisialisasi TTS"
                    )
                }
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            val ttsEngine = tts
            if (ttsEngine != null) {
                // Set language to Indonesian
                val indonesianLocale = Locale("id", "ID")
                val result = ttsEngine.setLanguage(indonesianLocale)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    val altIndonesian = Locale("in", "ID")
                    val altResult = ttsEngine.setLanguage(altIndonesian)
                    if (altResult == TextToSpeech.LANG_MISSING_DATA || altResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                        ttsEngine.language = Locale.getDefault()
                    }
                }

                ttsEngine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _ttsInfo.update { it.copy(state = TtsState.SPEAKING, isSpeaking = true) }
                    }

                    override fun onDone(utteranceId: String?) {
                        _ttsInfo.update { it.copy(state = TtsState.READY, isSpeaking = false) }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _ttsInfo.update {
                            it.copy(
                                state = TtsState.ERROR,
                                isSpeaking = false,
                                errorMessage = "Error memutar suara TTS"
                            )
                        }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _ttsInfo.update {
                            it.copy(
                                state = TtsState.ERROR,
                                isSpeaking = false,
                                errorMessage = "Error TTS Code: " + errorCode
                            )
                        }
                    }
                })
            }
            _ttsInfo.update { it.copy(state = TtsState.READY, errorMessage = "") }

            pendingText?.let { text ->
                speakInternal(text, pendingVolume, pendingSpeechRate)
                pendingText = null
            }
        } else {
            isInitialized = false
            _ttsInfo.update {
                it.copy(
                    state = TtsState.ERROR,
                    errorMessage = "TTS gagal diinisialisasi (Code: " + status + ")"
                )
            }
        }
    }

    fun speak(
        context: Context,
        text: String,
        volumePercent: Int = 100,
        speechRate: Float = 1.0f
    ) {
        if (text.isBlank()) return

        val vol = (volumePercent.coerceIn(0, 100) / 100f)

        if (tts == null) {
            pendingText = text
            pendingVolume = vol
            pendingSpeechRate = speechRate
            init(context)
            return
        }

        if (!isInitialized) {
            pendingText = text
            pendingVolume = vol
            pendingSpeechRate = speechRate
            return
        }

        speakInternal(text, vol, speechRate)
    }

    private fun speakInternal(text: String, volume: Float, speechRate: Float) {
        val ttsEngine = tts ?: return
        try {
            ttsEngine.setSpeechRate(speechRate.coerceIn(0.5f, 2.0f))
            ttsEngine.setPitch(1.0f)

            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0.0f, 1.0f))
            }
            val utteranceId = "imsak_tts_" + System.currentTimeMillis()
            _ttsInfo.update { it.copy(lastSpokenText = text) }
            ttsEngine.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        } catch (e: Exception) {
            _ttsInfo.update {
                it.copy(
                    state = TtsState.ERROR,
                    errorMessage = e.localizedMessage ?: "Gagal memproses ucapan TTS"
                )
            }
        }
    }

    fun stop() {
        try {
            tts?.stop()
            _ttsInfo.update { it.copy(state = TtsState.READY, isSpeaking = false) }
        } catch (_: Exception) {}
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
            tts = null
            isInitialized = false
            _ttsInfo.update { it.copy(state = TtsState.IDLE, isSpeaking = false) }
        } catch (_: Exception) {}
    }
}
