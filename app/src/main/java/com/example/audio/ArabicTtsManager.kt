package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

data class TtsPlaybackState(
    val isReady: Boolean = false,
    val activeItemId: String? = null,
    val isQueuePlaying: Boolean = false,
    val statusMessage: String? = null
)

class ArabicTtsManager(context: Context) {

    private var tts: TextToSpeech? = null
    private var queue: List<Pair<String, String>> = emptyList()
    private var queueIndex: Int = 0

    private val _state = MutableStateFlow(TtsPlaybackState())
    val state: StateFlow<TtsPlaybackState> = _state.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val arabicLocale = Locale.forLanguageTag("ar")
                val result = tts?.setLanguage(arabicLocale)
                val supported = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
                tts?.setSpeechRate(0.92f)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _state.update { it.copy(activeItemId = utteranceId, statusMessage = null) }
                    }

                    override fun onDone(utteranceId: String?) {
                        if (_state.value.isQueuePlaying) {
                            advanceQueue()
                        } else {
                            _state.update { it.copy(activeItemId = null) }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _state.update {
                            it.copy(
                                activeItemId = null,
                                isQueuePlaying = false,
                                statusMessage = "تعذر تشغيل النطق الصوتي على هذا الجهاز."
                            )
                        }
                    }
                })
                _state.update {
                    it.copy(
                        isReady = true,
                        statusMessage = if (supported) null else "قد يتطلب النطق العربي تفعيل حزمة اللغة العربية في إعدادات الجهاز."
                    )
                }
            } else {
                _state.update {
                    it.copy(
                        isReady = false,
                        statusMessage = "محرك القراءة الصوتية غير متاح حاليًا."
                    )
                }
            }
        }
    }

    fun speakSingle(id: String, text: String) {
        if (_state.value.activeItemId == id && !_state.value.isQueuePlaying) {
            stop()
            return
        }
        queue = emptyList()
        _state.update { it.copy(isQueuePlaying = false, activeItemId = id, statusMessage = null) }
        tts?.speak(cleanForSpeech(text), TextToSpeech.QUEUE_FLUSH, null, id)
    }

    fun speakQueue(items: List<Pair<String, String>>) {
        if (items.isEmpty()) return
        if (_state.value.isQueuePlaying) {
            stop()
            return
        }
        queue = items
        queueIndex = 0
        _state.update { it.copy(isQueuePlaying = true, statusMessage = null) }
        val first = queue[0]
        tts?.speak(cleanForSpeech(first.second), TextToSpeech.QUEUE_FLUSH, null, first.first)
    }

    private fun advanceQueue() {
        queueIndex += 1
        if (queueIndex < queue.size) {
            val next = queue[queueIndex]
            _state.update { it.copy(activeItemId = next.first) }
            tts?.speak(cleanForSpeech(next.second), TextToSpeech.QUEUE_FLUSH, null, next.first)
        } else {
            queue = emptyList()
            _state.update { it.copy(activeItemId = null, isQueuePlaying = false) }
        }
    }

    fun stop() {
        queue = emptyList()
        tts?.stop()
        _state.update { it.copy(activeItemId = null, isQueuePlaying = false) }
    }

    fun clearStatus() {
        _state.update { it.copy(statusMessage = null) }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    private fun cleanForSpeech(text: String): String {
        return text
            .replace("ﷺ", "صلى الله عليه وسلم")
            .replace("ۚ", " ")
            .replace("ۗ", " ")
            .replace("ۖ", " ")
            .replace("...", " ")
    }
}
