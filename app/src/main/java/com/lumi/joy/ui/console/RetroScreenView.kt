package com.lumi.joy.ui.console

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.lumi.joy.bridge.GameBoyJsBridge
import com.lumi.joy.model.Cartridge
import com.lumi.joy.ui.theme.DmgScreenGreen

/**
 * Full-Sized Authentic Pure GameBoy Screen View.
 * 100% pure edge-to-edge 60 FPS retro LCD display without top chips or button overlays.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RetroScreenView(
    activeCartridge: Cartridge?,
    jsBridge: GameBoyJsBridge,
    showCrtScanlines: Boolean,
    modifier: Modifier = Modifier,
    onWebViewCreated: (WebView) -> Unit = {}
) {
    // Outer Screen Bevel Enclosure
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF202024))
            .border(3.dp, Color(0xFF16161A), RoundedCornerShape(10.dp))
            .padding(3.dp)
    ) {
        // Inner Game LCD Screen (Fills 100% of the entire area)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(6.dp))
                .background(DmgScreenGreen)
                .border(1.5.dp, Color(0xFF141418), RoundedCornerShape(6.dp))
        ) {
            // Sandboxed WebView Game Runtime (Edge-to-Edge 100% Fill)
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
                            color = Color(0x18000000),
                            start = Offset(0f, y.toFloat()),
                            end = Offset(w, y.toFloat()),
                            strokeWidth = 1f
                        )
                    }
                }
            }

            // Inner Glass Lens Reflection Highlight
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawLine(
                    color = Color(0x15FFFFFF),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.85f, 0f),
                    strokeWidth = 2f
                )
                drawLine(
                    color = Color(0x0EFFFFFF),
                    start = Offset(0f, 0f),
                    end = Offset(0f, h * 0.85f),
                    strokeWidth = 2f
                )
            }
        }
    }
}
