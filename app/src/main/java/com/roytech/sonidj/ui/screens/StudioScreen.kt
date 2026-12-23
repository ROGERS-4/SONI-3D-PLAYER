package com.roytech.sonidj.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.sonidj.audio.DjAudioManager
import com.roytech.sonidj.ui.components.DeckPanel
import com.roytech.sonidj.ui.components.MixerPanel
import com.roytech.sonidj.ui.components.WaveformPlaceholder
import com.roytech.sonidj.ui.theme.AccentBlue
import com.roytech.sonidj.ui.theme.AccentSecondary
import com.roytech.sonidj.ui.theme.Background
import com.roytech.sonidj.ui.theme.HardwareOrange
import com.roytech.sonidj.ui.theme.PianoGlossMid
import com.roytech.sonidj.ui.theme.PianoGlossTop

@Composable
fun StudioScreen(audioManager: DjAudioManager) {
    val context = LocalContext.current
    var loadedA by remember { mutableStateOf(false) }
    var loadedB by remember { mutableStateOf(false) }

    val pickerA = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val name = queryName(context, uri) ?: "Track A"
            audioManager.loadTrackA(uri, name)
            loadedA = true
        }
    }

    val pickerB = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val name = queryName(context, uri) ?: "Track B"
            audioManager.loadTrackB(uri, name)
            loadedB = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(4.dp)
    ) {
        // Top full-width DiscDj-style orange overview waveform bar with ● REC
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color(0xFF06070A))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(3.dp)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WaveformPlaceholder(
                modifier = Modifier.weight(1f),
                accent = HardwareOrange,
                progress = 0.45f,
                seed = 2.1f
            )
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.Black)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text("● REC", color = HardwareOrange, fontSize = 8.sp, fontWeight = FontWeight.Black)
            }
            WaveformPlaceholder(
                modifier = Modifier.weight(1f),
                accent = HardwareOrange,
                progress = 0.18f,
                seed = 4.3f
            )
        }

        Spacer(Modifier.height(4.dp))

        // Load audio/video picker row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LoadFileChip(
                label = if (loadedA) "LOAD A (Audio/Video)" else "LOAD TRACK A",
                accent = AccentBlue,
                modifier = Modifier.weight(1f)
            ) {
                pickerA.launch(arrayOf("audio/*", "video/*"))
            }
            LoadFileChip(
                label = if (loadedB) "LOAD B (Audio/Video)" else "LOAD TRACK B",
                accent = AccentSecondary,
                modifier = Modifier.weight(1f)
            ) {
                pickerB.launch(arrayOf("audio/*", "video/*"))
            }
        }

        Spacer(Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            DeckPanel(
                deckLabel = "DECK A",
                accent = AccentBlue,
                engine = audioManager.deckA,
                modifier = Modifier.weight(1f),
                seed = 1.3f,
                onSyncClick = { audioManager.syncDeckAtoB() }
            )
            MixerPanel(
                audioManager = audioManager,
                modifier = Modifier.width(220.dp)
            )
            DeckPanel(
                deckLabel = "DECK B",
                accent = AccentSecondary,
                engine = audioManager.deckB,
                modifier = Modifier.weight(1f),
                seed = 2.4f,
                onSyncClick = { audioManager.syncDeckBtoA() }
            )
        }
    }
}

@Composable
private fun LoadFileChip(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Brush.verticalGradient(listOf(PianoGlossTop, PianoGlossMid)))
            .border(1.dp, accent, RoundedCornerShape(4.dp))
            .clickable { onClick() }
            .padding(vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = accent,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black
        )
    }
}

private fun queryName(context: Context, uri: Uri): String? {
    var name: String? = null
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (idx >= 0 && cursor.moveToFirst()) name = cursor.getString(idx)
    }
    return name
}