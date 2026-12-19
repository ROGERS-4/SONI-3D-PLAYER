package com.roytech.sonidj.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.sonidj.ui.theme.AccentBlue
import com.roytech.sonidj.ui.theme.AccentPrimary
import com.roytech.sonidj.ui.theme.AccentSecondary
import com.roytech.sonidj.ui.theme.MetalDark
import com.roytech.sonidj.ui.theme.MetalLight

@Composable
fun PlayButton(playing: Boolean, onClick: () -> Unit) {
    CircularButton(
        icon = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
        size = 54,
        accent = AccentPrimary,
        onClick = onClick
    )
}

@Composable
fun CueButton(onClick: () -> Unit) {
    CircularButton(
        icon = Icons.Filled.SportsEsports,
        size = 44,
        accent = AccentSecondary,
        onClick = onClick
    )
}

@Composable
fun SyncButton(onClick: () -> Unit) {
    CircularButton(
        icon = Icons.Filled.Sync,
        size = 44,
        accent = AccentBlue,
        onClick = onClick
    )
}

@Composable
private fun CircularButton(
    icon: ImageVector,
    size: Int,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(MetalLight, MetalDark)
                )
            )
            .border(1.5.dp, accent.copy(alpha = 0.7f), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size((size * 0.5).dp)
        )
    }
}

@Composable
fun ChipButton(label: String, onClick: () -> Unit, accent: Color = AccentPrimary) {
    Box(
        modifier = Modifier
            .padding(2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MetalDark)
            .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(label, color = Color.White, fontSize = 10.sp)
    }
}