package com.roytech.sonidj.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.sonidj.ui.theme.HardwareGreen
import com.roytech.sonidj.ui.theme.HardwareOrange
import com.roytech.sonidj.ui.theme.MetalDark
import com.roytech.sonidj.ui.theme.MetalHighlight
import com.roytech.sonidj.ui.theme.MetalLight
import com.roytech.sonidj.ui.theme.MetalMid

@Composable
fun PlayButton(playing: Boolean, onClick: () -> Unit) {
    HardwareRoundButton(
        icon = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
        size = 54,
        ringColor = HardwareGreen,
        glow = playing,
        onClick = onClick
    )
}

@Composable
fun CueButton(onClick: () -> Unit) {
    HardwareRoundButton(
        icon = Icons.Filled.PlayArrow,
        size = 44,
        ringColor = HardwareOrange,
        glow = false,
        label = "CUE",
        onClick = onClick
    )
}

@Composable
fun SyncButton(onClick: () -> Unit) {
    HardwareRoundButton(
        icon = Icons.Filled.Sync,
        size = 40,
        ringColor = Color(0xFFB64CFF),
        glow = false,
        label = "SYNC",
        onClick = onClick
    )
}

@Composable
private fun HardwareRoundButton(
    icon: ImageVector,
    size: Int,
    ringColor: Color,
    glow: Boolean,
    label: String? = null,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = if (glow)
                        listOf(ringColor.copy(alpha = 0.9f), ringColor.copy(alpha = 0.35f))
                    else listOf(MetalHighlight, MetalLight, MetalMid, MetalDark)
                )
            )
            .border(2.dp, ringColor, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (label != null) {
            Text(
                label,
                color = Color.White,
                fontSize = (size * 0.22f).sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (glow) Color.White else ringColor,
                modifier = Modifier.size((size * 0.55).dp)
            )
        }
    }
}

@Composable
fun HardwareChip(
    label: String,
    accent: Color = HardwareOrange,
    filled: Boolean = false,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .padding(1.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(
                if (filled) accent else MetalDark
            )
            .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
            .clickable { onClick() }
            .padding(horizontal = 5.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = if (filled) Color.Black else Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}