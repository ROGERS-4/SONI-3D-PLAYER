package com.roytech.sonidj.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.sonidj.audio.DjAudioManager
import com.roytech.sonidj.ui.theme.AccentBlue
import com.roytech.sonidj.ui.theme.AccentSecondary
import com.roytech.sonidj.ui.theme.HardwareGreen
import com.roytech.sonidj.ui.theme.HardwareOrange
import com.roytech.sonidj.ui.theme.HardwareRed
import com.roytech.sonidj.ui.theme.HardwareYellow
import com.roytech.sonidj.ui.theme.PianoGlossMid
import com.roytech.sonidj.ui.theme.PianoGlossTop
import com.roytech.sonidj.ui.theme.TextSecondary

@Composable
fun MixerPanel(
    audioManager: DjAudioManager,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Brush.verticalGradient(listOf(PianoGlossTop, PianoGlossMid)))
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(6.dp))
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "MIXER",
            color = HardwareOrange,
            fontSize = 8.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(2.dp))

        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // LEFT CHANNEL A KNOBS (TREBLE, MID, BASS, FILTER) — DiscDj orange/blue bezels
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxHeight()
            ) {
                Knob("TREBLE", initial = 0.55f, accent = HardwareOrange, size = 28) {
                    audioManager.deckA.setEqValues(0.55f, 0.55f, it)
                }
                Knob("MID", initial = 0.55f, accent = HardwareOrange, size = 28) {
                    audioManager.deckA.setEqValues(0.55f, it, 0.55f)
                }
                Knob("BASS", initial = 0.55f, accent = HardwareOrange, size = 28) {
                    audioManager.deckA.setEqValues(it, 0.55f, 0.55f)
                }
                Knob("FILTER", initial = 0.5f, accent = HardwareOrange, size = 28) {
                    audioManager.deckA.setFilter(it)
                }
            }

            // CHANNEL A VU METER
            VuMeter(accent = AccentBlue)

            // CENTER MASTER: big VOLUME knob + crossfader + channel faders
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxHeight()
            ) {
                Knob("VOLUME", initial = 0.9f, accent = HardwareOrange, size = 38) {
                    audioManager.setMasterVolume(it)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    VerticalFader("A", initial = 0.85f, accent = AccentBlue, height = 40) {
                        audioManager.deckA.setChannelVolume(it)
                    }
                    VerticalFader("B", initial = 0.85f, accent = AccentSecondary, height = 40) {
                        audioManager.deckB.setChannelVolume(it)
                    }
                }
                Crossfader { audioManager.setCrossfader(it) }
            }

            // CHANNEL B VU METER
            VuMeter(accent = HardwareRed)

            // RIGHT CHANNEL B KNOBS
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxHeight()
            ) {
                Knob("TREBLE", initial = 0.55f, accent = HardwareOrange, size = 28) {
                    audioManager.deckB.setEqValues(0.55f, 0.55f, it)
                }
                Knob("MID", initial = 0.55f, accent = HardwareOrange, size = 28) {
                    audioManager.deckB.setEqValues(0.55f, it, 0.55f)
                }
                Knob("BASS", initial = 0.55f, accent = HardwareOrange, size = 28) {
                    audioManager.deckB.setEqValues(it, 0.55f, 0.55f)
                }
                Knob("FILTER", initial = 0.5f, accent = HardwareOrange, size = 28) {
                    audioManager.deckB.setFilter(it)
                }
            }
        }
    }
}

@Composable
private fun VuMeter(accent: Color) {
    Canvas(modifier = Modifier.width(12.dp).fillMaxHeight(0.75f)) {
        val w = size.width
        val h = size.height
        val segs = 10
        val segH = h / segs - 2f
        for (i in 0 until segs) {
            val on = (i.toFloat() / segs) < 0.55f
            val segColor = when {
                i >= 8 -> HardwareRed
                i >= 6 -> HardwareYellow
                else   -> HardwareGreen
            }
            drawRoundRect(
                color = if (on) segColor else Color.White.copy(alpha = 0.08f),
                topLeft = Offset(0f, h - (i + 1) * (segH + 2f)),
                size = Size(w, segH),
                cornerRadius = CornerRadius(1.5f)
            )
        }
    }
}