package com.roytech.sonidj.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.sonidj.ui.theme.AccentPrimary
import com.roytech.sonidj.ui.theme.Background
import com.roytech.sonidj.ui.theme.TextSecondary

@Composable
fun LibraryScreen() {
    PlaceholderScreen(
        title = "MUSIC LIBRARY",
        subtitle = "Media import and browsing arrives in Phase 3.\nThis screen will list local songs, artists, albums and folders."
    )
}

@Composable
fun VideoDjScreen() {
    PlaceholderScreen(
        title = "VIDEO DJ",
        subtitle = "Two independent video decks with transitions\narrive in Phase 5."
    )
}

@Composable
fun PlaylistsScreen() {
    PlaceholderScreen(
        title = "PLAYLISTS",
        subtitle = "Create, rename, reorder and load playlists.\nImplemented in Phase 6."
    )
}

@Composable
fun RecordingsScreen() {
    PlaceholderScreen(
        title = "RECORDINGS",
        subtitle = "Record the real master mix, save & share.\nImplemented in Phase 6."
    )
}

@Composable
fun EffectsScreen() {
    PlaceholderScreen(
        title = "DJ EFFECTS",
        subtitle = "Echo, Reverb, Filter, Flanger, Phaser, Delay.\nImplemented in Phase 4."
    )
}

@Composable
fun SettingsScreen() {
    PlaceholderScreen(
        title = "SETTINGS",
        subtitle = "Appearance, latency, output routing, 3D quality,\nstorage, recording & About. Implemented in Phase 7."
    )
}

@Composable
private fun PlaceholderScreen(title: String, subtitle: String) {
    Box(
        modifier = Modifier.fillMaxSize().background(Background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Text(
                text = title,
                color = AccentPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp
            )
            androidx.compose.foundation.layout.Spacer(Modifier.padding(8.dp))
            Text(
                text = subtitle,
                color = TextSecondary,
                fontSize = 12.sp
            )
        }
    }
}