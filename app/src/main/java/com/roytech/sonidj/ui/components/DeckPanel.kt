package com.roytech.sonidj.ui.components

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.sonidj.audio.DeckAudioEngine
import com.roytech.sonidj.ui.theme.AccentBlue
import com.roytech.sonidj.ui.theme.AccentSecondary
import com.roytech.sonidj.ui.theme.HardwareOrange
import com.roytech.sonidj.ui.theme.MetalMid
import com.roytech.sonidj.ui.theme.TextPrimary
import com.roytech.sonidj.ui.theme.TextSecondary

@Composable
fun DeckPanel(
    deckLabel: String,
    accent: Color,
    engine: DeckAudioEngine,
    modifier: Modifier = Modifier,
    seed: Float = 1f
) {
    val state by engine.state.collectAsState()

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFF1B1F2A), Color(0xFF101219)))
            )
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .padding(6.dp)
    ) {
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
                Text(
                    if (state.bpm > 0f) "%.1f".format(state.bpm) else "---.-",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            state.trackName,
            color = TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(fmtTime(state.positionMs), color = TextPrimary, fontSize = 10.sp)
            Text("PITCH %+.1f%%".format(state.pitchPercent), color = TextSecondary, fontSize = 9.sp)
            Text(fmtTime(state.durationMs), color = TextSecondary, fontSize = 10.sp)
        }

        Spacer(Modifier.height(4.dp))

        val progress = if (state.durationMs > 0)
            (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
        else 0f

        WaveformPlaceholder(
            accent = accent,
            progress = progress,
            seed = seed,
            onSeek = { p ->
                if (state.durationMs > 0) {
                    engine.seekToMs((state.durationMs * p).toLong())
                }
            }
        )

        Spacer(Modifier.height(4.dp))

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

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VinylView(playing = state.isPlaying, accent = accent)

            Spacer(Modifier.width(6.dp))

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    listOf("1", "2", "3", "4").forEach { n ->
                        HardwareChip("C$n", accent = accent) {
                            engine.cue()
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HardwareRoundIcon(Icons.Filled.FastRewind, accent) {
                        engine.nudge(-10_000L)
                    }
                    CueButton { engine.cue() }
                    PlayButton(playing = state.isPlaying) { engine.togglePlay() }
                    HardwareRoundIcon(Icons.Filled.FastForward, accent) {
                        engine.nudge(10_000L)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    SyncButton {}
                    HardwareChip("FX", accent = accent) {}
                    HardwareChip("SAMPLER", accent = accent) {}
                }
            }

            Spacer(Modifier.width(6.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("PITCH", color = TextSecondary, fontSize = 8.sp, letterSpacing = 1.sp)
                VerticalFader(
                    "",
                    initial = 0.5f,
                    accent = accent,
                    height = 100,
                    onValueChange = { v ->
                        val pct = (v - 0.5f) * 10f   // -5..+5
                        engine.setPitchPercent(pct)
                    }
                )
                Text(
                    "%+.1f%%".format((0.5f - 0.5f) * 10f + state.pitchPercent - state.pitchPercent + state.pitchPercent),
                    color = TextSecondary,
                    fontSize = 8.sp
                )
            }
        }
    }
}

private fun fmtTime(ms: Long): String {
    if (ms <= 0) return "00:00"
    val totalSec = ms / 1000
    val m = totalSec / 60
    val s = totalSec % 60
    return "%02d:%02d".format(m, s)
}

@Composable
private fun HardwareRoundIcon(
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(1.dp)
            .clip(CircleShape)
            .background(MetalMid)
            .border(1.dp, accent.copy(alpha = 0.6f), CircleShape)
            .clickable { onClick() }
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
    }
}