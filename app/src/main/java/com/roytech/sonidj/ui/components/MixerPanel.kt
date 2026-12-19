package com.roytech.sonidj.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.sonidj.ui.theme.AccentBlue
import com.roytech.sonidj.ui.theme.AccentPrimary
import com.roytech.sonidj.ui.theme.AccentSecondary
import com.roytech.sonidj.ui.theme.Panel
import com.roytech.sonidj.ui.theme.PanelElevated
import com.roytech.sonidj.ui.theme.TextSecondary

@Composable
fun MixerPanel(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(listOf(PanelElevated, Panel))
            )
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "MIXER",
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ChannelStrip(label = "A", accent = AccentBlue)
            ChannelStrip(label = "B", accent = AccentSecondary)
            MasterStrip()
        }

        Spacer(Modifier.height(8.dp))

        // Crossfader
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "CROSSFADER",
                color = TextSecondary,
                fontSize = 9.sp,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(4.dp))
            Crossfader()
        }
    }
}

@Composable
private fun ChannelStrip(label: String, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Spacer(Modifier.height(2.dp))
        Knob("HI", accent = accent)
        Knob("MID", accent = accent)
        Knob("LOW", accent = accent)
        Spacer(Modifier.height(2.dp))
        VerticalFader("VOL", accent = accent)
    }
}

@Composable
private fun MasterStrip() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("MASTER", color = AccentPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Spacer(Modifier.height(2.dp))
        Knob("GAIN", accent = AccentPrimary)
        Spacer(Modifier.height(10.dp))
        // VU meter visual
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(6) {
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height(60.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        VerticalFader("MASTER", accent = AccentPrimary)
    }
}