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
import com.roytech.sonidj.ui.theme.ChromeDark
import com.roytech.sonidj.ui.theme.ChromeLight
import com.roytech.sonidj.ui.theme.ChromeMid
import com.roytech.sonidj.ui.theme.HardwareOrange

@Composable
fun Crossfader(onValueChange: (Float) -> Unit = {}) {
    var value by remember { mutableStateOf(0.5f) }
    var width by remember { mutableStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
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
            val pad = 10f

            // Deep black slot
            drawRoundRect(
                color = Color(0xFF030406),
                topLeft = Offset(pad, cy - 4f),
                size = Size(w - pad * 2f, 8f),
                cornerRadius = CornerRadius(4f)
            )
            // Blue/red sides glow
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(AccentBlue.copy(alpha = 0.75f), Color.Transparent, Color.Transparent)
                ),
                topLeft = Offset(pad, cy - 3f),
                size = Size((w - pad * 2f) / 2f, 6f),
                cornerRadius = CornerRadius(3f)
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color.Transparent, AccentSecondary.copy(alpha = 0.75f))
                ),
                topLeft = Offset(w / 2f, cy - 3f),
                size = Size((w - pad * 2f) / 2f, 6f),
                cornerRadius = CornerRadius(3f)
            )

            // Center tick
            drawLine(
                color = HardwareOrange,
                start = Offset(w / 2f, cy - 11f),
                end = Offset(w / 2f, cy + 11f),
                strokeWidth = 1.5f
            )

            // Brushed metal cap
            val capW = 44f
            val capH = 24f
            val capX = pad + (w - pad * 2f - capW) * value
            val capY = cy - capH / 2f

            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(ChromeLight, ChromeMid, ChromeDark)
                ),
                topLeft = Offset(capX, capY),
                size = Size(capW, capH),
                cornerRadius = CornerRadius(3f)
            )
            drawRoundRect(
                color = Color(0xFF030406),
                topLeft = Offset(capX, capY),
                size = Size(capW, capH),
                cornerRadius = CornerRadius(3f),
                style = Stroke(width = 1.5f)
            )
            // Orange center line on cap
            drawLine(
                color = HardwareOrange,
                start = Offset(capX + capW / 2f, capY + 3f),
                end = Offset(capX + capW / 2f, capY + capH - 3f),
                strokeWidth = 2.5f
            )
        }
    }
}