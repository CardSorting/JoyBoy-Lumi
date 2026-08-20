package com.lumi.joy.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Native Text-To-Speech Service ("Talk Back") for LUMI-JOY.
 * Gives LUMI an enthusiastic, supportive Game Boy companion voice.
 * Automatically strips raw code blocks and technical jargon so non-technical users
 * only hear friendly, natural retro game narration.
 */
class TextToSpeechService(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context, this)

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private var isInitialized = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            tts?.setPitch(1.15f) // Slightly higher upbeat retro pitch
            tts?.setSpeechRate(1.05f)
            isInitialized = true

            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                }
            })
        }
    }

    /**
     * Speaks the provided text aloud, ensuring all technical tokens are scrubbed.
     */
    fun speak(text: String) {
        if (!isInitialized) return
        val cleanSpeech = sanitizeForSpeech(text)
        if (cleanSpeech.isBlank()) return

        tts?.speak(cleanSpeech, TextToSpeech.QUEUE_FLUSH, null, "LumiUtterance_${System.currentTimeMillis()}")
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }

    private fun sanitizeForSpeech(raw: String): String {
        var clean = raw
        // Strip markdown backticks and code blocks
        clean = clean.replace(Regex("""```[\s\S]*?```"""), "")
        clean = clean.replace(Regex("""`[^`]*`"""), "")
        // Strip HTML tags
        clean = clean.replace(Regex("""<[^>]*>"""), "")
        // Strip JSON artifacts
        clean = clean.replace(Regex("""[{}\[\]"':]"""), " ")
        // Replace common technical abbreviations with friendly words
        clean = clean.replace("JS", "script")
        clean = clean.replace("HTML", "game")
        clean = clean.replace("FPS", "frames per second")
        clean = clean.replace("HP", "health")
        return clean.trim()
    }
}
