package com.roytech.sonidj.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.roytech.sonidj.ui.theme.AccentBlue
import com.roytech.sonidj.ui.theme.AccentSecondary
import com.roytech.sonidj.ui.theme.MetalDark
import com.roytech.sonidj.ui.theme.MetalHighlight
import com.roytech.sonidj.ui.theme.MetalLight
import com.roytech.sonidj.ui.theme.MetalMid

@Composable
fun Crossfader(onValueChange: (Float) -> Unit = {}) {
    var value by remember { mutableStateOf(0.5f) }
    var width by remember { mutableStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .onSizeChanged { width = it.width }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, drag ->
                    change.consume()
                    val delta = drag / (width.takeIf { it > 0 } ?: 1)
                    value = (value + delta).coerceIn(0f, 1f)
                    onValueChange(value)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cy = h / 2f
            val pad = 14f

            // Rail recess
            drawRoundRect(
                color = Color(0xFF06070A),
                topLeft = Offset(pad, cy - 5f),
                size = Size(w - pad * 2f, 10f),
                cornerRadius = CornerRadius(5f)
            )
            // Center tick
            drawLine(
                color = Color(0xFF454A58),
                start = Offset(w / 2f, cy - 14f),
                end = Offset(w / 2f, cy + 14f),
                strokeWidth = 1.5f
            )
            // Color glow sides
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(AccentBlue.copy(alpha = 0.7f), Color.Transparent, Color.Transparent)
                ),
                topLeft = Offset(pad, cy - 4f),
                size = Size((w - pad * 2f) / 2f, 8f),
                cornerRadius = CornerRadius(4f)
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color.Transparent, AccentSecondary.copy(alpha = 0.7f))
                ),
                topLeft = Offset(w / 2f, cy - 4f),
                size = Size((w - pad * 2f) / 2f, 8f),
                cornerRadius = CornerRadius(4f)
            )

            // Fader cap
            val capW = 46f
            val capH = 26f
            val capX = pad + (w - pad * 2f - capW) * value
            val capY = cy - capH / 2f

            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(MetalHighlight, MetalLight, MetalMid, MetalDark)
                ),
                topLeft = Offset(capX, capY),
                size = Size(capW, capH),
                cornerRadius = CornerRadius(4f)
            )
            drawRoundRect(
                color = Color(0xFF05060A),
                topLeft = Offset(capX, capY),
                size = Size(capW, capH),
                cornerRadius = CornerRadius(4f),
                style = Stroke(width = 1.5f)
            )
            // Center line on cap
            val lineColor = if (value < 0.5f) AccentBlue else AccentSecondary
            drawLine(
                color = lineColor,
                start = Offset(capX + capW / 2f, capY + 4f),
                end = Offset(capX + capW / 2f, capY + capH - 4f),
                strokeWidth = 2.5f
            )
        }
    }
}