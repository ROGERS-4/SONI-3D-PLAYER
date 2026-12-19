package com.roytech.sonidj.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.roytech.sonidj.ui.theme.AccentBlue
import com.roytech.sonidj.ui.theme.AccentPrimary

@Composable
fun WaveformPlaceholder(
    modifier: Modifier = Modifier,
    accent: Color = AccentPrimary,
    progress: Float = 0f
) {
    Canvas(modifier = modifier.fillMaxWidth().height(70.dp)) {
        val w = size.width
        val h = size.height
        val mid = h / 2f
        val path = Path().apply {
            moveTo(0f, mid)
            val steps = 120
            for (i in 0..steps) {
                val x = w * i / steps
                val amp = (kotlin.math.sin(i * 0.31).toFloat() * 0.35f +
                           kotlin.math.sin(i * 0.77).toFloat() * 0.2f +
                           kotlin.math.cos(i * 1.9).toFloat() * 0.1f).coerceIn(-0.45f, 0.45f)
                lineTo(x, mid + amp * h)
            }
        }
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(
                colors = listOf(AccentBlue, accent, AccentBlue)
            ),
            style = Stroke(width = 2f)
        )
        // Center line
        drawLine(
            color = Color.White.copy(alpha = 0.15f),
            start = androidx.compose.ui.geometry.Offset(0f, mid),
            end = androidx.compose.ui.geometry.Offset(w, mid),
            strokeWidth = 1f
        )
        // Progress cursor
        val px = w * progress.coerceIn(0f, 1f)
        drawLine(
            color = Color.White,
            start = androidx.compose.ui.geometry.Offset(px, 0f),
            end = androidx.compose.ui.geometry.Offset(px, h),
            strokeWidth = 2f
        )
    }
}