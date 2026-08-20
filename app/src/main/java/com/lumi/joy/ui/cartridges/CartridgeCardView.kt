package com.lumi.joy.ui.cartridges

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.lumi.joy.model.Cartridge

/**
 * 3D Physical Game Boy Cartridge Card.
 * Renders an authentic retro game cartridge with custom pixel art label,
 * high score badge, version history count, and active insertion state.
 */
@Composable
fun CartridgeCardView(
    cartridge: Cartridge,
    isActive: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(140.dp)
            .shadow(if (isActive) 12.dp else 4.dp, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
            .background(Color(0xFF8B8780)) // Classic Gray Cartridge Plastic
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) Color(0xFF00F0FF) else Color(0xFF555555),
                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
            )
            .clickable(onClick = onSelect)
            .padding(8.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Cartridge Top Grip Ridges
            Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
                val w = size.width
                for (i in 0..4) {
                    val x = w * 0.15f + i * (w * 0.14f)
                    drawLine(
                        color = Color(0xFF65625C),
                        start = Offset(x, 2f),
                        end = Offset(x, 8f),
                        strokeWidth = 2f
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Cartridge Sticker Label
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFE8E5DF))
                    .border(1.dp, Color(0xFF333333), RoundedCornerShape(4.dp))
                    .padding(6.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Top Brand Ribbon
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LUMI-JOY",
                            color = Color(0xFF30227B),
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "v${cartridge.currentVersion}",
                            color = Color(0xFF888888),
                            fontSize = 7.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Pixel Emoji & Art
                    Text(
                        text = cartridge.archetype.iconEmoji,
                        fontSize = 32.sp,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )

                    // Title
                    Text(
                        text = cartridge.title,
                        color = Color(0xFF1E1E1E),
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )

                    // Genre / Archetype
                    Text(
                        text = cartridge.archetype.displayName.uppercase(),
                        color = Color(0xFF8B1D43),
                        fontSize = 7.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Status / Inserted Indicator
            if (isActive) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF00F0FF))
                        .padding(vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "● SLOTTED IN",
                        color = Color.Black,
                        fontSize = 7.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(
                    text = "TAP TO INSERT",
                    color = Color(0xFF333333),
                    fontSize = 7.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
