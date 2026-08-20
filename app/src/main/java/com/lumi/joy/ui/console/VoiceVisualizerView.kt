package com.lumi.joy.ui.console

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.sin

/**
 * Animated 8-bit retro frequency waveform visualizer orb.
 * Reacts dynamically to speech volume amplitude when listening to voice prompts.
 */
@Composable
fun VoiceVisualizerView(
    isListening: Boolean,
    amplitude: Float,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "VoiceWaveTransition")
    val pulseAnim by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Pulse"
    )

    Box(
        modifier = modifier.size(width = 64.dp, height = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val numBars = 7
            val barWidth = w / (numBars * 2f)
            val spacing = barWidth

            for (i in 0 until numBars) {
                val waveFactor = sin((i * 0.8f + pulseAnim * 2f).toDouble()).toFloat()
                val currentAmp = if (isListening) {
                    (amplitude * 0.8f + (waveFactor * 0.3f).coerceAtLeast(0.1f)).coerceIn(0.15f, 1.0f)
                } else {
                    0.12f
                }

                val barHeight = h * currentAmp
                val x = i * (barWidth + spacing) + spacing / 2f
                val y = (h - barHeight) / 2f

                val barColor = if (isListening) {
                    Color(0xFF00F0FF) // Cyber neon cyan when listening
                } else {
                    Color(0x669BBC0F) // Dim DMG screen green
                }

                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(2f, 2f)
                )
            }
        }
    }
}
