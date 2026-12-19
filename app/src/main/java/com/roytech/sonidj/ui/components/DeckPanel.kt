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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.roytech.sonidj.ui.theme.TextPrimary
import com.roytech.sonidj.ui.theme.TextSecondary

@Composable
fun DeckPanel(
    deckLabel: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    var playing by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(listOf(PanelElevated, Panel))
            )
            .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = deckLabel,
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 2.sp
            )
            Row {
                Text("120.0", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(2.dp))
                Text("BPM", color = TextSecondary, fontSize = 9.sp)
            }
        }

        Spacer(Modifier.height(4.dp))

        // Track info
        Text(
            text = "No Track Loaded",
            color = TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
        Text(
            text = "Tap LIBRARY to load",
            color = TextSecondary,
            fontSize = 10.sp,
            maxLines = 1
        )

        Spacer(Modifier.height(6.dp))

        // Waveform
        WaveformPlaceholder(accent = accent, progress = 0f)

        Spacer(Modifier.height(8.dp))

        // Vinyl + controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VinylView(playing = playing)

            Spacer(Modifier.width(8.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Time displays
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("00:00", color = TextPrimary, fontSize = 11.sp)
                    Text("PITCH +0.0%", color = TextSecondary, fontSize = 9.sp)
                    Text("00:00", color = TextSecondary, fontSize = 11.sp)
                }

                // Transport
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CueButton { /* Phase 3: real cue */ }
                    PlayButton(playing = playing) { playing = !playing }
                    SyncButton { /* Phase 4: real sync */ }
                }

                // Hot cues + loops
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(4) { i ->
                        ChipButton(
                            label = "C${i + 1}",
                            accent = accent,
                            onClick = { /* Phase 4 */ }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("1", "2", "4", "8").forEach { len ->
                        ChipButton(
                            label = "LOOP $len",
                            accent = AccentBlue,
                            onClick = { /* Phase 4 */ }
                        )
                    }
                }
            }
        }
    }
}