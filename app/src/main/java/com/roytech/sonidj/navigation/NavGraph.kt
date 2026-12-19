package com.roytech.sonidj.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.roytech.sonidj.audio.DjAudioManager
import com.roytech.sonidj.ui.screens.EffectsScreen
import com.roytech.sonidj.ui.screens.LibraryScreen
import com.roytech.sonidj.ui.screens.PlaylistsScreen
import com.roytech.sonidj.ui.screens.RecordingsScreen
import com.roytech.sonidj.ui.screens.SettingsScreen
import com.roytech.sonidj.ui.screens.StudioScreen
import com.roytech.sonidj.ui.screens.VideoDjScreen
import com.roytech.sonidj.ui.theme.AccentPrimary
import com.roytech.sonidj.ui.theme.Background
import com.roytech.sonidj.ui.theme.Background2
import com.roytech.sonidj.ui.theme.TextSecondary
import kotlinx.coroutines.CoroutineScope

private data class Destination(val route: String, val label: String, val icon: ImageVector)

private val destinations = listOf(
    Destination("studio", "STUDIO", Icons.Filled.GraphicEq),
    Destination("library", "LIBRARY", Icons.Filled.LibraryMusic),
    Destination("video", "VIDEO DJ", Icons.Filled.Movie),
    Destination("playlists", "PLAYLISTS", Icons.Filled.QueueMusic),
    Destination("recordings", "RECORDINGS", Icons.Filled.Radio),
    Destination("effects", "EFFECTS", Icons.Filled.Tune),
    Destination("settings", "SETTINGS", Icons.Filled.Settings)
)

@Composable
fun SoniNavHost(
    audioManager: DjAudioManager,
    scope: CoroutineScope
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Column(Modifier.fillMaxSize().background(Background)) {
        Box(Modifier.weight(1f)) {
            NavHost(
                navController = navController,
                startDestination = "studio",
                modifier = Modifier.fillMaxSize()
            ) {
                composable("studio") { StudioScreen(audioManager = audioManager) }
                composable("library") { LibraryScreen() }
                composable("video") { VideoDjScreen() }
                composable("playlists") { PlaylistsScreen() }
                composable("recordings") { RecordingsScreen() }
                composable("effects") { EffectsScreen() }
                composable("settings") { SettingsScreen() }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Background2, Background)
                    )
                )
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            destinations.forEach { dest ->
                val selected = currentRoute == dest.route
                Column(
                    modifier = Modifier
                        .clickable {
                            if (!selected) {
                                navController.navigate(dest.route) {
                                    popUpTo("studio") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = dest.icon,
                        contentDescription = dest.label,
                        tint = if (selected) AccentPrimary else TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = dest.label,
                        color = if (selected) AccentPrimary else TextSecondary,
                        fontSize = 9.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}