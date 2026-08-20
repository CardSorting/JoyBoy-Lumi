package com.lumi.joy.bridge

import android.webkit.JavascriptInterface
import android.webkit.WebView
import com.lumi.joy.engine.ChiptuneAudioSynthesizer
import com.lumi.joy.model.PaletteMode
import com.lumi.joy.sandbox.SandboxProcessSupervisor

/**
 * Two-way JavaScript Interface Bridge connecting Android native hardware controls
 * (tactile D-Pad, A/B buttons, haptics, Chiptune AudioTrack) with the sandboxed HTML5 GameBoy canvas.
 */
class GameBoyJsBridge(
    private val supervisor: SandboxProcessSupervisor,
    private val audioSynth: ChiptuneAudioSynthesizer,
    private val onScoreUpdated: (Int) -> Unit
) {
    private var activeCartridgeId: String = ""

    fun setActiveCartridgeId(id: String) {
        this.activeCartridgeId = id
    }

    @JavascriptInterface
    fun onRuntimeError(errorMessage: String, lineNumber: Int) {
        supervisor.handleRuntimeError(activeCartridgeId, errorMessage, lineNumber)
    }

    @JavascriptInterface
    fun onScoreUpdate(score: Int) {
        onScoreUpdated(score)
    }

    @JavascriptInterface
    fun playNativeSound(soundType: String) {
        when (soundType.lowercase()) {
            "jump" -> audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.JUMP)
            "laser" -> audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.LASER)
            "coin" -> audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.COIN)
            "hit" -> audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.EXPLOSION)
            "victory" -> audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.VICTORY_FANFARE)
            "gameover" -> audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.GAME_OVER)
        }
    }

    companion object {
        fun sendButtonEvent(webView: WebView?, buttonName: String, isDown: Boolean) {
            val fn = if (isDown) "onNativeButtonDown" else "onNativeButtonUp"
            val js = "if (window.$fn) { window.$fn('$buttonName'); }"
            webView?.post {
                webView.evaluateJavascript(js, null)
            }
        }

        fun applyPalette(webView: WebView?, palette: PaletteMode) {
            val js = """
                document.documentElement.style.setProperty('--gb-c0', '${palette.hex0}');
                document.documentElement.style.setProperty('--gb-c1', '${palette.hex1}');
                document.documentElement.style.setProperty('--gb-c2', '${palette.hex2}');
                document.documentElement.style.setProperty('--gb-c3', '${palette.hex3}');
            """.trimIndent()
            webView?.post {
                webView.evaluateJavascript(js, null)
            }
        }
    }
}
