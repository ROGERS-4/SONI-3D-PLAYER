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
import com.roytech.sonidj.ui.theme.TextSecondary

@Composable
fun MixerPanel(
    audioManager: DjAudioManager,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFF1E222D), Color(0xFF0F1118)))
            )
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "MIXER",
            color = HardwareOrange,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Channel A knobs
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Knob("FILTER", initial = 0.5f, accent = AccentBlue, size = 36) {
                    audioManager.deckA.setFilter(it)
                }
                Knob("BASS", initial = 0.55f, accent = AccentBlue, size = 36) {
                    audioManager.deckA.setEqValues(it, 0.55f, 0.55f)
                }
                Knob("MID", initial = 0.55f, accent = AccentBlue, size = 36) {
                    audioManager.deckA.setEqValues(0.55f, it, 0.55f)
                }
                Knob("TREBLE", initial = 0.55f, accent = AccentBlue, size = 36) {
                    audioManager.deckA.setEqValues(0.55f, 0.55f, it)
                }
                Knob("GAIN", initial = 0.65f, accent = AccentBlue, size = 36) {
                    audioManager.deckA.setGain(it)
                }
            }

            Column(
                modifier = Modifier.padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                VuMeterBar(level = 0.55f, accent = AccentBlue)
            }

            // Center master + crossfader
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Knob("MASTER", initial = 0.9f, accent = HardwareOrange, size = 46) {
                    audioManager.setMasterVolume(it)
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("A", color = AccentBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("◄───►", color = HardwareOrange, fontSize = 10.sp)
                    Text("B", color = AccentSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(4.dp))
                Crossfader { audioManager.setCrossfader(it) }
            }

            Column(
                modifier = Modifier.padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                VuMeterBar(level = 0.55f, accent = AccentSecondary)
            }

            // Channel B knobs
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Knob("FILTER", initial = 0.5f, accent = AccentSecondary, size = 36) {
                    audioManager.deckB.setFilter(it)
                }
                Knob("BASS", initial = 0.55f, accent = AccentSecondary, size = 36) {
                    audioManager.deckB.setEqValues(it, 0.55f, 0.55f)
                }
                Knob("MID", initial = 0.55f, accent = AccentSecondary, size = 36) {
                    audioManager.deckB.setEqValues(0.55f, it, 0.55f)
                }
                Knob("TREBLE", initial = 0.55f, accent = AccentSecondary, size = 36) {
                    audioManager.deckB.setEqValues(0.55f, 0.55f, it)
                }
                Knob("GAIN", initial = 0.65f, accent = AccentSecondary, size = 36) {
                    audioManager.deckB.setGain(it)
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            VerticalFader("VOL A", initial = 0.85f, accent = AccentBlue, height = 64) {
                audioManager.deckA.setChannelVolume(it)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("CROSSFADER", color = TextSecondary, fontSize = 8.sp, letterSpacing = 1.sp)
                Spacer(Modifier.height(2.dp))
                Crossfader { audioManager.setCrossfader(it) }
            }
            VerticalFader("VOL B", initial = 0.85f, accent = AccentSecondary, height = 64) {
                audioManager.deckB.setChannelVolume(it)
            }
        }
    }
}

@Composable
private fun VuMeterBar(level: Float, accent: Color) {
    Canvas(modifier = Modifier.width(14.dp).fillMaxHeight(0.85f)) {
        val w = size.width
        val h = size.height
        val segs = 10
        val segH = h / segs - 2f
        for (i in 0 until segs) {
            val on = (i.toFloat() / segs) < level
            val segColor = when {
                i >= 8 -> Color(0xFFFF304F)
                i >= 6 -> Color(0xFFFFC107)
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