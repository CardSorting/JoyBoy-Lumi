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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.lumi.joy.bridge.GameBoyJsBridge
import com.lumi.joy.model.Cartridge
import com.lumi.joy.ui.theme.DmgAccentRed
import com.lumi.joy.ui.theme.DmgScreenGreen

/**
 * Full-Sized Authentic GameBoy Screen View.
 * Fills the entire upper chassis area above the controls with full-bleed 60 FPS LCD display.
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
    // Outer Frame Enclosure
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF222226))
            .border(3.dp, Color(0xFF18181C), RoundedCornerShape(10.dp))
            .padding(4.dp)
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

            // Floating Top Header Bar (Subtle Authentic Overlay)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Red Battery LED Dot
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(DmgAccentRed)
                            .shadow(4.dp, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "BATTERY",
                        color = Color(0x99000000),
                        fontSize = 6.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Dot Matrix Label
                Text(
                    text = "DOT MATRIX DISPLAY",
                    color = Color(0x66000000),
                    fontSize = 6.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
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
