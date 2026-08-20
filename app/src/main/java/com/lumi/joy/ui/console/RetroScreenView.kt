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
 * Authentic Full Retro GameBoy Screen View & Bezel.
 * Mirrors physical Game Boy hardware / standalone emulators with:
 * - Signature chamfered bezel geometry
 * - Dual magenta/navy accent stripes
 * - "DOT MATRIX WITH STEREO SOUND" branding
 * - Authentic glowing red BATTERY LED
 * - Recessed LCD lens with inner shadow
 * - Pure 160:144 pixel grid with CRT scanlines (no overlays, chips, or mic buttons).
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
            .shadow(12.dp, RoundedCornerShape(bottomStart = 38.dp, topStart = 14.dp, topEnd = 14.dp, bottomEnd = 14.dp))
            .clip(RoundedCornerShape(bottomStart = 38.dp, topStart = 14.dp, topEnd = 14.dp, bottomEnd = 14.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF757380), DmgBezel, Color(0xFF5E5C68))
                )
            )
            .border(2.dp, Color(0xFF484652), RoundedCornerShape(bottomStart = 38.dp, topStart = 14.dp, topEnd = 14.dp, bottomEnd = 14.dp))
            .padding(top = 10.dp, bottom = 14.dp, start = 14.dp, end = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Bezel Top Header (Authentic Dual Stripes & DOT MATRIX WITH STEREO SOUND)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Dual Stripes (Magenta #8B1D43 & Navy #30227B)
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Box(modifier = Modifier.size(width = 28.dp, height = 2.5.dp).background(Color(0xFF8B1D43)))
                    Box(modifier = Modifier.size(width = 28.dp, height = 2.5.dp).background(Color(0xFF30227B)))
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
                    Box(modifier = Modifier.size(width = 28.dp, height = 2.5.dp).background(Color(0xFF8B1D43)))
                    Box(modifier = Modifier.size(width = 28.dp, height = 2.5.dp).background(Color(0xFF30227B)))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Main Display Screen Area
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Battery Indicator LED on Left Bezel
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(end = 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2B1015)) // Recessed LED Well
                            .padding(1.5.dp),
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
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "BATTERY",
                        color = Color(0xFFC0BCC9),
                        fontSize = 5.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Internal Screen View (160:144 Game Boy aspect ratio)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(160f / 144f)
                        .shadow(6.dp, RoundedCornerShape(4.dp))
                        .clip(RoundedCornerShape(4.dp))
                        .background(DmgScreenGreen)
                        .border(2.5.dp, Color(0xFF1E1E22), RoundedCornerShape(4.dp))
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
                                    color = Color(0x1F000000),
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
                            color = Color(0x1AFFFFFF),
                            start = Offset(0f, 0f),
                            end = Offset(w * 0.7f, 0f),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = Color(0x12FFFFFF),
                            start = Offset(0f, 0f),
                            end = Offset(0f, h * 0.7f),
                            strokeWidth = 2f
                        )
                    }
                }
            }
        }
    }
}
