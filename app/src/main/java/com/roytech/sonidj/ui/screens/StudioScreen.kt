package com.roytech.sonidj.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.sonidj.booth.BoothWebView
import com.roytech.sonidj.ui.components.DeckPanel
import com.roytech.sonidj.ui.components.MixerPanel
import com.roytech.sonidj.ui.theme.AccentBlue
import com.roytech.sonidj.ui.theme.AccentPrimary
import com.roytech.sonidj.ui.theme.AccentSecondary
import com.roytech.sonidj.ui.theme.Background
import com.roytech.sonidj.ui.theme.Background2
import com.roytech.sonidj.ui.theme.TextPrimary
import com.roytech.sonidj.ui.theme.TextSecondary

@Composable
fun StudioScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(6.dp)
    ) {
        // Top branding strip
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "SONI DJ 3D",
                    color = AccentPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp
                )
                Text(
                    text = "FEEL THE MIX. CONTROL THE BEAT.",
                    color = TextSecondary,
                    fontSize = 8.sp,
                    letterSpacing = 2.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("POWERED BY", color = TextSecondary, fontSize = 8.sp)
                Text("ROYTECH DEVS", color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }

        // Main studio area (landscape optimized)
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DeckPanel(
                deckLabel = "DECK A",
                accent = AccentBlue,
                modifier = Modifier.weight(1f)
            )

            MixerPanel(modifier = Modifier.padding(top = 0.dp).fillMaxWidth(0.35f))

            DeckPanel(
                deckLabel = "DECK B",
                accent = AccentSecondary,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(4.dp))

        // 3D Booth strip at bottom
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(
                    Brush.verticalGradient(listOf(Background2, Background))
                )
        ) {
            BoothWebView(modifier = Modifier.fillMaxSize())
        }
    }
}