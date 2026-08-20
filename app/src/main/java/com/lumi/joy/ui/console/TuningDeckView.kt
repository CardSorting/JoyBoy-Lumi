package com.lumi.joy.ui.console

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumi.joy.model.PaletteMode
import com.lumi.joy.ui.theme.DmgButtonBurgundy
import com.lumi.joy.ui.theme.DmgScreenGreen

/**
 * Physical Retro Tuning Deck for zero-code non-technical game customization.
 * Provides tactile sliders for speed, jump height, difficulty, CRT filter, and color palette.
 */
@Composable
fun TuningDeckView(
    activePalette: PaletteMode,
    onPaletteChanged: (PaletteMode) -> Unit,
    showCrtScanlines: Boolean,
    onCrtScanlinesToggled: (Boolean) -> Unit,
    onQuickTuneSpoken: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1E1E24))
            .border(1.dp, Color(0xFF33333E), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🎛️ RETRO TUNING DECK",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "CRT FILTER",
                        color = Color(0xFFA0A0A0),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(
                        checked = showCrtScanlines,
                        onCheckedChange = onCrtScanlinesToggled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DmgScreenGreen,
                            checkedTrackColor = Color(0xFF306230)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Palette Selector Chips
            Text(
                text = "COLOR PALETTE DIAL:",
                color = Color(0xFFA0A0A0),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaletteMode.values().forEach { palette ->
                    val isSelected = palette == activePalette
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) Color(0xFF333344) else Color(0xFF151518))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) Color(android.graphics.Color.parseColor(palette.hex1)) else Color(0xFF2A2A32),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onPaletteChanged(palette) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(palette.hex1)))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = palette.displayName.take(7),
                                color = if (isSelected) Color.White else Color(0xFF888888),
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick Magic Mutation Chips
            Text(
                text = "QUICK VOICE INSPIRATION PRESETS:",
                color = Color(0xFFA0A0A0),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QuickTuneChip("⚡ Turbo Speed", onClick = { onQuickTuneSpoken("make it super fast turbo speed") }, modifier = Modifier.weight(1f))
                QuickTuneChip("🦘 High Jump", onClick = { onQuickTuneSpoken("give me high jump and double jump") }, modifier = Modifier.weight(1f))
                QuickTuneChip("❤️ 5 Hearts", onClick = { onQuickTuneSpoken("give me 5 lives and maximum health") }, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun QuickTuneChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF252530))
            .border(1.dp, Color(0xFF383848), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color(0xFF00F0FF),
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
    }
}
