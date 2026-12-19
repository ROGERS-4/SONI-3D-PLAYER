package com.roytech.sonidj.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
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
import com.roytech.sonidj.ui.theme.AccentSecondary
import com.roytech.sonidj.ui.theme.HardwareGreen
import com.roytech.sonidj.ui.theme.HardwareOrange
import com.roytech.sonidj.ui.theme.MetalDark
import com.roytech.sonidj.ui.theme.MetalLight
import com.roytech.sonidj.ui.theme.MetalMid
import com.roytech.sonidj.ui.theme.TextPrimary
import com.roytech.sonidj.ui.theme.TextSecondary

@Composable
fun DeckPanel(
    deckLabel: String,
    accent: Color,
    modifier: Modifier = Modifier,
    seed: Float = 1f
) {
    var playing by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFF1B1F2A), Color(0xFF101219)))
            )
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .padding(6.dp)
    ) {
        // Header: deck label + BPM + track
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                deckLabel,
                color = accent,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                letterSpacing = 2.sp
            )
            Row {
                Text("BPM ", color = TextSecondary, fontSize = 9.sp)
                Text("120.0", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Track title
        Text(
            "No Track Loaded",
            color = TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("00:00", color = TextPrimary, fontSize = 10.sp)
            Text("PITCH +0.0%", color = TextSecondary, fontSize = 9.sp)
            Text("00:00", color = TextSecondary, fontSize = 10.sp)
        }

        Spacer(Modifier.height(4.dp))

        // Waveform strip
        WaveformPlaceholder(accent = accent, progress = 0.25f, seed = seed)

        Spacer(Modifier.height(4.dp))

        // LOOP row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text("LOOP", color = TextSecondary, fontSize = 8.sp, letterSpacing = 1.sp)
            HardwareChip("IN", accent = HardwareOrange, filled = true) {}
            HardwareChip("OUT", accent = HardwareOrange) {}
            listOf("1", "2", "4", "8", "16").forEach { len ->
                HardwareChip(len, accent = HardwareOrange) {}
            }
            HardwareChip("RELOOP", accent = HardwareOrange) {}
        }

        Spacer(Modifier.height(4.dp))

        // Controls row: Jog (left) + Transport/transport (right) + Pitch (far right)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Jog wheel
            VinylView(
                playing = playing,
                accent = if (accent == AccentBlue) accent else accent,
                modifier = Modifier
            )

            Spacer(Modifier.width(6.dp))

            // Middle column: transport + hot cues
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Hot cue row
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    listOf("1", "2", "3", "4").forEach { n ->
                        HardwareChip("C$n", accent = accent) {}
                    }
                }

                // Transport buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HardwareRoundIcon(Icons.Filled.FastRewind, accent) {}
                    CueButton {}
                    PlayButton(playing = playing) { playing = !playing }
                    HardwareRoundIcon(Icons.Filled.FastForward, accent) {}
                }

                // Sync / FX / Sampler row
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    SyncButton {}
                    HardwareChip("FX", accent = accent) {}
                    HardwareChip("SAMPLER", accent = accent) {}
                }
            }

            Spacer(Modifier.width(6.dp))

            // Pitch fader
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("PITCH", color = TextSecondary, fontSize = 8.sp, letterSpacing = 1.sp)
                VerticalFader("", initial = 0.5f, accent = accent, height = 100)
                Text("+5%", color = TextSecondary, fontSize = 8.sp)
            }
        }
    }
}

@Composable
private fun HardwareRoundIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(1.dp)
            .clip(RoundedCornerShape(50))
            .background(MetalMid)
            .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(50))
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.width(16.dp).height(16.dp)
        )
    }
}