package com.roytech.sonidj.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import com.roytech.sonidj.booth.BoothWebView
import com.roytech.sonidj.ui.components.DeckPanel
import com.roytech.sonidj.ui.components.MixerPanel
import com.roytech.sonidj.ui.components.WaveformPlaceholder
import com.roytech.sonidj.ui.theme.AccentBlue
import com.roytech.sonidj.ui.theme.AccentPrimary
import com.roytech.sonidj.ui.theme.AccentSecondary
import com.roytech.sonidj.ui.theme.Background
import com.roytech.sonidj.ui.theme.Background2
import com.roytech.sonidj.ui.theme.HardwareOrange
import com.roytech.sonidj.ui.theme.TextPrimary
import com.roytech.sonidj.ui.theme.TextSecondary

@Composable
fun StudioScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(4.dp)
    ) {
        // Top dual-waveform header (like VirtualDJ/djay top overview)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF0C0D12))
                .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(4.dp)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WaveformPlaceholder(
                modifier = Modifier.weight(1f),
                accent = AccentBlue,
                progress = 0.15f,
                seed = 1.7f
            )
            // Center REC indicator
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.Black.copy(alpha = 0.7f))
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                Text("● REC", color = HardwareOrange, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
            WaveformPlaceholder(
                modifier = Modifier.weight(1f),
                accent = AccentSecondary,
                progress = 0.35f,
                seed = 3.1f
            )
        }

        Spacer(Modifier.height(4.dp))

        // Three-column hardware deck + mixer + deck
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            DeckPanel(
                deckLabel = "DECK A",
                accent = AccentBlue,
                modifier = Modifier.weight(1f),
                seed = 1.3f
            )
            MixerPanel(
                modifier = Modifier.width(220.dp).fillMaxWidth()
            )
            DeckPanel(
                deckLabel = "DECK B",
                accent = AccentSecondary,
                modifier = Modifier.weight(1f),
                seed = 2.4f
            )
        }

        Spacer(Modifier.height(4.dp))

        // 3D booth strip (bottom). Height increased so the 3D scene is clearly visible.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Brush.verticalGradient(listOf(Background2, Background)))
                .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(4.dp))
        ) {
            BoothWebView(modifier = Modifier.fillMaxSize())
        }
    }
}