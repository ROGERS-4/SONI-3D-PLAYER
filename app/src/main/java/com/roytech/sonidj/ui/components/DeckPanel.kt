package com.roytech.sonidj.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import com.roytech.sonidj.ui.theme.ChromeDark
import com.roytech.sonidj.ui.theme.ChromeLight
import com.roytech.sonidj.ui.theme.ChromeMid
import com.roytech.sonidj.ui.theme.HardwareGreen
import com.roytech.sonidj.ui.theme.HardwareOrange
import com.roytech.sonidj.ui.theme.HardwareRed
import com.roytech.sonidj.ui.theme.HardwareYellow
import com.roytech.sonidj.ui.theme.MetalDark
import com.roytech.sonidj.ui.theme.PianoGlossMid
import com.roytech.sonidj.ui.theme.PianoGlossTop
import com.roytech.sonidj.ui.theme.TextPrimary
import com.roytech.sonidj.ui.theme.TextSecondary

@Composable
fun DeckPanel(
    deckLabel: String,
    accent: Color,
    engine: DeckAudioEngine,
    modifier: Modifier = Modifier,
    seed: Float = 1f,
    onSyncClick: () -> Unit = {}
) {
    val state by engine.state.collectAsState()

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Brush.verticalGradient(listOf(PianoGlossTop, PianoGlossMid)))
            .border(1.5.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // LEFT OUTER HOT CUE COLUMN (DiscDj style: 1,2,3,4 vertical + SET/DEL)
        Column(
            modifier = Modifier.fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text("HOT", color = TextSecondary, fontSize = 6.sp, fontWeight = FontWeight.Bold)
            state.hotCues.forEachIndexed { idx, cueMs ->
                val isSet = cueMs >= 0
                HotCuePad(
                    number = idx + 1,
                    isSet = isSet,
                    onClick = { engine.toggleHotCue(idx) }
                )
            }
            HardwareChip("DEL", accent = HardwareRed) {
                engine.clearHotCue(0)
                engine.clearHotCue(1)
                engine.clearHotCue(2)
                engine.clearHotCue(3)
            }
        }

        Spacer(Modifier.width(4.dp))

        // MAIN DECK CONTENT COLUMN
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            // Title + BPM
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(deckLabel, color = accent, fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.5.sp)
                Row {
                    Text("BPM ", color = TextSecondary, fontSize = 7.sp)
                    Text(
                        if (state.bpm > 0f) "%.0f".format(state.bpm) else "--",
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Text(
                state.trackName,
                color = TextPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(fmtTime(state.positionMs), color = TextPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text("PITCH %+.1f%%".format(state.pitchPercent), color = TextSecondary, fontSize = 7.sp)
                Text(fmtTime(state.durationMs), color = TextSecondary, fontSize = 9.sp)
            }

            // Waveform
            val progress = if (state.durationMs > 0)
                (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
            else 0f

            WaveformPlaceholder(
                accent = accent,
                progress = progress,
                seed = seed,
                onSeek = { p ->
                    if (state.durationMs > 0) engine.seekToMs((state.durationMs * p).toLong())
                }
            )

            // LOOP + SET/RELOOP strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                LoopBtn("IN", HardwareYellow) { engine.setLoopIn() }
                LoopBtn("OUT", HardwareYellow) { engine.setLoopOut() }
                listOf(1, 2, 4, 8, 16).forEach { len ->
                    val active = state.activeLoopBeats == len
                    HardwareChip("$len", accent = if (active) HardwareOrange else Color(0xFF5A6070), filled = active) {
                        engine.setLoopBeats(len)
                    }
                }
                HardwareChip("RELOOP", accent = HardwareOrange) {
                    if (state.activeLoopBeats > 0) engine.exitLoop() else engine.reloop()
                }
            }

            // Jog + Transport + Pitch
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Recessed black jog frame
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF030406))
                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                        .padding(3.dp)
                ) {
                    VideoJogView(
                        engine = engine,
                        isVideo = state.isVideo,
                        playing = state.isPlaying,
                        accent = HardwareOrange
                    )
                }

                Spacer(Modifier.width(4.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Transport row: rewind | CUE | PLAY/PAUSE | forward
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DiscDjRoundButton(
                            size = 34,
                            ringColor = Color(0xFFB64CFF),
                            glow = false,
                            label = null,
                            icon = Icons.Filled.FastRewind
                        ) { engine.nudge(-10_000L) }
                        CueButton { engine.cue() }
                        PlayButton(playing = state.isPlaying) { engine.togglePlay() }
                        DiscDjRoundButton(
                            size = 34,
                            ringColor = Color(0xFFB64CFF),
                            glow = false,
                            label = null,
                            icon = Icons.Filled.FastForward
                        ) { engine.nudge(10_000L) }
                    }

                    // SYNC / FX / SAMPLER
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        SyncButton { onSyncClick() }
                        HardwareChip("FX", accent = accent) {}
                        HardwareChip("SMP", accent = accent) {}
                    }
                }

                Spacer(Modifier.width(4.dp))

                // TEMPO / PITCH vertical fader
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TEMPO", color = TextSecondary, fontSize = 6.sp, fontWeight = FontWeight.Bold)
                    VerticalFader(
                        "",
                        initial = 0.5f,
                        accent = accent,
                        height = 90,
                        onValueChange = { v ->
                            engine.setPitchPercent((v - 0.5f) * 32f)
                        }
                    )
                    Text("%+.1f%%".format(state.pitchPercent), color = TextSecondary, fontSize = 6.sp)
                }
            }
        }
    }
}

@Composable
private fun HotCuePad(number: Int, isSet: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(
                if (isSet) HardwareGreen else Color(0xFF0B0D13)
            )
            .border(1.dp, if (isSet) Color.White else Color(0xFF3A4050), RoundedCornerShape(3.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            "$number",
            color = if (isSet) Color.Black else HardwareRed,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
private fun LoopBtn(label: String, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .background(color)
            .clickable { onClick() }
            .padding(horizontal = 5.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.Black, fontSize = 7.sp, fontWeight = FontWeight.Black)
    }
}

private fun fmtTime(ms: Long): String {
    if (ms <= 0) return "00:00"
    val totalSec = ms / 1000
    val m = totalSec / 60
    val s = totalSec % 60
    return "%02d:%02d".format(m, s)
}