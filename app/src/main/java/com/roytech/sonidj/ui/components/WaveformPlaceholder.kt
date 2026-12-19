package com.roytech.sonidj.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WaveformPlaceholder(
    modifier: Modifier = Modifier,
    accent: Color = Color(0xFFFF7A18),
    progress: Float = 0.25f,
    seed: Float = 1f,
    onSeek: (Float) -> Unit = {}
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val p = (offset.x / size.width).coerceIn(0f, 1f)
                    onSeek(p)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val p = (change.position.x / size.width).coerceIn(0f, 1f)
                    onSeek(p)
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val mid = h / 2f
        val steps = 220

        drawLine(
            color = Color.White.copy(alpha = 0.08f),
            start = Offset(0f, mid),
            end = Offset(w, mid),
            strokeWidth = 1f
        )

        for (i in 0..steps) {
            val x = w * i / steps
            val amp = (
                abs(sin(i * 0.13f * seed) * 0.45f) +
                abs(sin(i * 0.31f * seed) * 0.25f) +
                abs(cos(i * 0.71f * seed) * 0.15f)
            ).coerceIn(0.05f, 0.9f) * (h * 0.42f)

            val played = i.toFloat() / steps <= progress
            drawLine(
                color = if (played) accent else Color.White.copy(alpha = 0.55f),
                start = Offset(x, mid - amp),
                end = Offset(x, mid + amp),
                strokeWidth = w / steps * 0.9f
            )
        }

        val px = w * progress.coerceIn(0f, 1f)
        drawLine(
            color = Color.White,
            start = Offset(px, 0f),
            end = Offset(px, h),
            strokeWidth = 2f
        )
    }
}