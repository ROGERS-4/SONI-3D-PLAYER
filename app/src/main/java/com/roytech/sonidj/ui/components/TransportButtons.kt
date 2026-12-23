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
import com.roytech.sonidj.ui.theme.ChromeDark
import com.roytech.sonidj.ui.theme.ChromeLight
import com.roytech.sonidj.ui.theme.ChromeMid
import com.roytech.sonidj.ui.theme.HardwareGreen
import com.roytech.sonidj.ui.theme.HardwareOrange
import com.roytech.sonidj.ui.theme.HardwareRed
import com.roytech.sonidj.ui.theme.MetalDark

@Composable
fun PlayButton(playing: Boolean, onClick: () -> Unit) {
    DiscDjRoundButton(
        size = 52,
        ringColor = if (playing) HardwareRed else HardwareGreen,
        glow = true,
        label = null,
        icon = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
        onClick = onClick
    )
}

@Composable
fun CueButton(onClick: () -> Unit) {
    DiscDjRoundButton(
        size = 44,
        ringColor = HardwareOrange,
        glow = false,
        label = "CUE",
        icon = null,
        onClick = onClick
    )
}

@Composable
fun SyncButton(onClick: () -> Unit) {
    DiscDjRoundButton(
        size = 34,
        ringColor = Color(0xFFB64CFF),
        glow = false,
        label = "SYNC",
        icon = null,
        onClick = onClick
    )
}

@Composable
fun DiscDjRoundButton(
    size: Int,
    ringColor: Color,
    glow: Boolean,
    label: String?,
    icon: ImageVector?,
    onClick: () -> Unit
) {
    val innerBrush = Brush.radialGradient(
        colors = if (glow)
            listOf(ringColor.copy(alpha = 0.75f), ringColor.copy(alpha = 0.25f), MetalDark)
        else listOf(ChromeLight, ChromeMid, ChromeDark)
    )

    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Color(0xFF040507))
            .border(3.dp, ringColor.copy(alpha = if (glow) 1f else 0.85f), CircleShape)
            .padding(3.dp)
            .clip(CircleShape)
            .background(brush = innerBrush)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        when {
            label != null -> Text(
                text = label,
                color = Color.White,
                fontSize = (size * 0.22f).sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.4.sp
            )
            icon != null -> Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (glow) Color.White else ringColor,
                modifier = Modifier.size((size * 0.50).dp)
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
    val chipBrush = if (filled) null else Brush.verticalGradient(
        listOf(Color(0xFF2B303E), Color(0xFF0E1017))
    )

    Box(
        modifier = Modifier
            .padding(1.dp)
            .clip(RoundedCornerShape(3.dp))
            .then(
                if (filled) Modifier.background(accent)
                else Modifier.background(brush = chipBrush!!)
            )
            .border(1.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(3.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            color = if (filled) Color.Black else Color.White,
            fontSize = 8.sp,
            fontWeight = FontWeight.Black
        )
    }
}