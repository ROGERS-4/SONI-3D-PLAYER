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
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "MIXER",
            color = HardwareOrange,
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(2.dp))

        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Channel A knobs (compact)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxHeight()
            ) {
                Knob("TREB", initial = 0.55f, accent = AccentBlue, size = 28) {
                    audioManager.deckA.setEqValues(0.55f, 0.55f, it)
                }
                Knob("MID", initial = 0.55f, accent = AccentBlue, size = 28) {
                    audioManager.deckA.setEqValues(0.55f, it, 0.55f)
                }
                Knob("BASS", initial = 0.55f, accent = AccentBlue, size = 28) {
                    audioManager.deckA.setEqValues(it, 0.55f, 0.55f)
                }
                Knob("FILT", initial = 0.5f, accent = AccentBlue, size = 28) {
                    audioManager.deckA.setFilter(it)
                }
                Knob("GAIN", initial = 0.65f, accent = AccentBlue, size = 28) {
                    audioManager.deckA.setGain(it)
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                VuMeterBar(level = 0.55f, accent = AccentBlue)
            }

            // Center master + crossfader
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxHeight()
            ) {
                Knob("MST", initial = 0.9f, accent = HardwareOrange, size = 36) {
                    audioManager.setMasterVolume(it)
                }
                Crossfader { audioManager.setCrossfader(it) }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    VerticalFader("VOL A", initial = 0.85f, accent = AccentBlue, height = 46) {
                        audioManager.deckA.setChannelVolume(it)
                    }
                    VerticalFader("VOL B", initial = 0.85f, accent = AccentSecondary, height = 46) {
                        audioManager.deckB.setChannelVolume(it)
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                VuMeterBar(level = 0.55f, accent = AccentSecondary)
            }

            // Channel B knobs (compact)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxHeight()
            ) {
                Knob("TREB", initial = 0.55f, accent = AccentSecondary, size = 28) {
                    audioManager.deckB.setEqValues(0.55f, 0.55f, it)
                }
                Knob("MID", initial = 0.55f, accent = AccentSecondary, size = 28) {
                    audioManager.deckB.setEqValues(0.55f, it, 0.55f)
                }
                Knob("BASS", initial = 0.55f, accent = AccentSecondary, size = 28) {
                    audioManager.deckB.setEqValues(it, 0.55f, 0.55f)
                }
                Knob("FILT", initial = 0.5f, accent = AccentSecondary, size = 28) {
                    audioManager.deckB.setFilter(it)
                }
                Knob("GAIN", initial = 0.65f, accent = AccentSecondary, size = 28) {
                    audioManager.deckB.setGain(it)
                }
            }
        }
    }
}

@Composable
private fun VuMeterBar(level: Float, accent: Color) {
    Canvas(modifier = Modifier.width(10.dp).fillMaxHeight(0.85f)) {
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