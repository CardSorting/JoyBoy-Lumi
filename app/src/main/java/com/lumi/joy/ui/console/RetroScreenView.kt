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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import com.lumi.joy.ui.theme.DmgBezel
import com.lumi.joy.ui.theme.DmgScreenGreen

/**
 * Full-Sized Authentic GameBoy Screen View & Bezel.
 * Maximizes screen display area to fill the upper console deck:
 * - Slim authentic bezel margins
 * - Edge-to-edge high resolution LCD display
 * - Top dual magenta/navy accent stripes
 * - Glowing BATTERY LED indicator
 * - 60 FPS integer-scaled canvas with CRT scanline filter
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(bottomStart = 32.dp, topStart = 10.dp, topEnd = 10.dp, bottomEnd = 10.dp))
            .clip(RoundedCornerShape(bottomStart = 32.dp, topStart = 10.dp, topEnd = 10.dp, bottomEnd = 10.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF72707C), DmgBezel, Color(0xFF585660))
                )
            )
            .border(2.dp, Color(0xFF42404A), RoundedCornerShape(bottomStart = 32.dp, topStart = 10.dp, topEnd = 10.dp, bottomEnd = 10.dp))
            .padding(top = 6.dp, bottom = 8.dp, start = 8.dp, end = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Bezel Top Header (Slim Dual Accent Stripes & DOT MATRIX WITH STEREO SOUND)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Dual Stripes
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Box(modifier = Modifier.size(width = 32.dp, height = 2.5.dp).background(Color(0xFF8B1D43)))
                    Box(modifier = Modifier.size(width = 32.dp, height = 2.5.dp).background(Color(0xFF30227B)))
                }

                Text(
                    text = "DOT MATRIX WITH STEREO SOUND",
                    color = Color(0xFFD6D3DF),
                    fontSize = 7.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )

                // Right Dual Stripes
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Box(modifier = Modifier.size(width = 32.dp, height = 2.5.dp).background(Color(0xFF8B1D43)))
                    Box(modifier = Modifier.size(width = 32.dp, height = 2.5.dp).background(Color(0xFF30227B)))
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Main Display Screen Area (Fills entire remaining bezel height)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Slim Battery Indicator on Left
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF240D12))
                            .padding(1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(Color(0xFFFF4D4D), DmgAccentRed, Color(0xFF800000))
                                    )
                                )
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "BATTERY",
                        color = Color(0xFFC0BCC9),
                        fontSize = 5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Maximized Game Display Screen
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .shadow(8.dp, RoundedCornerShape(4.dp))
                        .clip(RoundedCornerShape(4.dp))
                        .background(DmgScreenGreen)
                        .border(2.dp, Color(0xFF1E1E22), RoundedCornerShape(4.dp))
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
                            color = Color(0x18FFFFFF),
                            start = Offset(0f, 0f),
                            end = Offset(w * 0.8f, 0f),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = Color(0x10FFFFFF),
                            start = Offset(0f, 0f),
                            end = Offset(0f, h * 0.8f),
                            strokeWidth = 2f
                        )
                    }
                }
            }
        }
    }
}
