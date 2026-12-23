
package com.roytech.sonidj.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.sonidj.ui.theme.ChromeDark
import com.roytech.sonidj.ui.theme.ChromeLight
import com.roytech.sonidj.ui.theme.ChromeMid
import com.roytech.sonidj.ui.theme.HardwareGreen
import com.roytech.sonidj.ui.theme.HardwareYellow
import com.roytech.sonidj.ui.theme.HardwareRed
import com.roytech.sonidj.ui.theme.TextSecondary

@Composable
fun VerticalFader(
    label: String,
    initial: Float = 0.8f,
    accent: Color = Color(0xFFFF7A18),
    height: Int = 130,
    onValueChange: (Float) -> Unit = {}
) {
    var value by remember { mutableStateOf(initial.coerceIn(0f, 1f)) }
    var trackHeight by remember { mutableStateOf(0) }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .width(28.dp)
                .height(height.dp)
                .onSizeChanged { trackHeight = it.height }
                .pointerInput(Unit) {
                    detectVerticalDragGestures { change, drag ->
                        change.consume()
                        val delta = -drag / (trackHeight.takeIf { it > 0 } ?: 1)
                        value = (value + delta).coerceIn(0f, 1f)
                        onValueChange(value)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val h = size.height
                val railW = 6f

                // Center groove track
                drawRoundRect(
                    color = Color(0xFF040507),
                    topLeft = Offset(cx - railW / 2f, 8f),
                    size = Size(railW, h - 16f),
                    cornerRadius = CornerRadius(railW / 2f)
                )

                // Side tick marks
                for (i in 0..10) {
                    val y = 8f + (h - 16f) * (1f - i / 10f)
                    val tickLen = if (i % 5 == 0) 6f else 3f
                    drawLine(
                        color = if (i <= (value * 10).toInt()) accent else Color(0xFF404654),
                        start = Offset(cx - 12f, y),
                        end = Offset(cx - 12f + tickLen, y),
                        strokeWidth = 1.2f
                    )
                    drawLine(
                        color = if (i <= (value * 10).toInt()) accent else Color(0xFF404654),
                        start = Offset(cx + 12f, y),
                        end = Offset(cx + 12f - tickLen, y),
                        strokeWidth = 1.2f
                    )
                }

                // Glowing orange/red LED strip on the left
                val capH = 20f
                val usable = h - capH - 4f
                val capTop = 2f + usable * (1f - value)
                val ledH = 10f
                val ledTop = 4f
                val steps = 8
                for (i in 0 until steps) {
                    val segY = ledTop + (h - 8f - ledTop - ledH) * (i / (steps - 1f))
                    val lit = (1f - i / (steps - 1f)) <= value
                    val col = when {
                        i <= 1 -> HardwareRed
                        i <= 3 -> HardwareYellow
                        else -> HardwareGreen
                    }
                    drawRoundRect(
                        color = if (lit) col else col.copy(alpha = 0.15f),
                        topLeft = Offset(1f, segY),
                        size = Size(3.5f, ledH),
                        cornerRadius = CornerRadius(1.5f)
                    )
                }

                // Brushed chrome fader cap
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        listOf(ChromeDark, ChromeLight, ChromeMid, ChromeDark)
                    ),
                    topLeft = Offset(cx - 11f, capTop),
                    size = Size(22f, capH),
                    cornerRadius = CornerRadius(3f)
                )
                drawRoundRect(
                    color = Color(0xFF030406),
                    topLeft = Offset(cx - 11f, capTop),
                    size = Size(22f, capH),
                    cornerRadius = CornerRadius(3f),
                    style = Stroke(width = 1.5f)
                )
                drawLine(
                    color = accent,
                    start = Offset(cx - 11f, capTop + capH / 2f),
                    end = Offset(cx + 11f, capTop + capH / 2f),
                    strokeWidth = 2.2f
                )
            }
        }
        if (label.isNotEmpty()) {
            Text(
                text = label,
                color = TextSecondary,
                fontSize = 7.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 1.dp)
            )
        }
    }
}