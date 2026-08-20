package com.lumi.joy.ui.console

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.lumi.joy.bridge.GameBoyJsBridge
import com.lumi.joy.model.Cartridge
import com.lumi.joy.ui.theme.DmgAccentRed
import com.lumi.joy.ui.theme.DmgBezel
import com.lumi.joy.ui.theme.DmgScreenGreen

/**
 * High-fidelity Retro GameBoy Screen View.
 * Encases the sandboxed HTML5/JS runtime inside a physical bezel with authentic battery LED,
 * CRT scanline filter overlay, and live voice transcription speech bubble.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RetroScreenView(
    activeCartridge: Cartridge?,
    jsBridge: GameBoyJsBridge,
    voiceTranscript: String,
    isListening: Boolean,
    showCrtScanlines: Boolean,
    modifier: Modifier = Modifier,
    onWebViewCreated: (WebView) -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 36.dp, topStart = 12.dp, topEnd = 12.dp, bottomEnd = 12.dp))
            .background(DmgBezel)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Bezel Top Header (Lines & DOT MATRIX WITH STEREO SOUND)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Dual decorative stripes
                Box(
                    modifier = Modifier
                        .size(width = 24.dp, height = 3.dp)
                        .background(Color(0xFF8B1D43))
                )
                Text(
                    text = "DOT MATRIX WITH STEREO SOUND",
                    color = Color(0xFFC0BCC9),
                    fontSize = 7.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Box(
                    modifier = Modifier
                        .size(width = 24.dp, height = 3.dp)
                        .background(Color(0xFF30227B))
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Main Display Screen Area
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Battery Indicator LED on Left Bezel
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(DmgAccentRed)
                            .shadow(4.dp, CircleShape)
                    )
                    Text(
                        text = "BATTERY",
                        color = Color(0xFFA09DA8),
                        fontSize = 5.5.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                // Internal Screen View (160:144 aspect ratio)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(160f / 144f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(DmgScreenGreen)
                        .border(2.dp, Color(0xFF1E1E1E), RoundedCornerShape(6.dp))
                ) {
                    // Sandboxed WebView Game Runtime
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                settings.apply {
                                    javaScriptEnabled = true
                                    domStorageEnabled = true
                                    allowFileAccess = false
                                    allowContentAccess = false
                                    setSupportZoom(false)
                                    cacheMode = WebSettings.LOAD_NO_CACHE
                                }
                                addJavascriptInterface(jsBridge, "AndroidBridge")
                                webViewClient = object : WebViewClient() {
                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        super.onPageFinished(view, url)
                                    }
                                }
                                webChromeClient = WebChromeClient()
                                onWebViewCreated(this)
                            }
                        },
                        update = { webView ->
                            activeCartridge?.let { cart ->
                                jsBridge.setActiveCartridgeId(cart.id)
                                webView.loadDataWithBaseURL(
                                    "https://sandbox.lumi.local/",
                                    cart.htmlPayload,
                                    "text/html",
                                    "UTF-8",
                                    null
                                )
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Optional CRT Scanline / Dot-Matrix Grid Filter Overlay
                    if (showCrtScanlines) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val h = size.height
                            val w = size.width
                            for (y in 0 until h.toInt() step 3) {
                                drawLine(
                                    color = Color(0x22000000),
                                    start = Offset(0f, y.toFloat()),
                                    end = Offset(w, y.toFloat()),
                                    strokeWidth = 1f
                                )
                            }
                        }
                    }

                    // Live Voice Transcription Comic Bubble
                    if (voiceTranscript.isNotBlank() || isListening) {
                        VoiceBubble(
                            transcript = voiceTranscript,
                            isListening = isListening,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceBubble(
    transcript: String,
    isListening: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xE60F380F))
            .border(1.dp, Color(0xFF9BBC0F), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Text(
            text = if (transcript.isNotBlank()) "🎙️ \"$transcript\"" else "🎙️ Listening...",
            color = Color(0xFF9BBC0F),
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            maxLines = 2
        )
    }
}

