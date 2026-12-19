package com.roytech.sonidj.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.sonidj.ui.theme.AccentPrimary
import com.roytech.sonidj.ui.theme.MetalDark
import com.roytech.sonidj.ui.theme.MetalLight
import com.roytech.sonidj.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun Knob(
    label: String,
    initial: Float = 0.5f,
    accent: Color = AccentPrimary,
    size: Int = 52,
    onValueChange: (Float) -> Unit = {}
) {
    var value by remember { mutableStateOf(initial.coerceIn(0f, 1f)) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(size.dp)
                .pointerInput(Unit) {
                    detectDragGestures { _, drag ->
                        value = (value - drag.y / 300f).coerceIn(0f, 1f)
                        onValueChange(value)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = this.size.minDimension / 2f
                val center = Offset(this.size.width / 2f, this.size.height / 2f)

                // Base ring
                drawCircle(
                    color = MetalDark,
                    radius = radius,
                    center = center
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(MetalLight, MetalDark),
                        center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
                        radius = radius * 1.4f
                    ),
                    radius = radius * 0.92f,
                    center = center
                )

                // Indicator arc
                val startAngle = 135f
                val sweepTotal = 270f
                drawArc(
                    color = accent.copy(alpha = 0.35f),
                    startAngle = startAngle,
                    sweepAngle = sweepTotal,
                    useCenter = false,
                    topLeft = Offset(center.x - radius * 0.82f, center.y - radius * 0.82f),
                    size = androidx.compose.ui.geometry.Size(radius * 1.64f, radius * 1.64f),
                    style = Stroke(width = 3f)
                )
                drawArc(
                    color = accent,
                    startAngle = startAngle,
                    sweepAngle = sweepTotal * value,
                    useCenter = false,
                    topLeft = Offset(center.x - radius * 0.82f, center.y - radius * 0.82f),
                    size = androidx.compose.ui.geometry.Size(radius * 1.64f, radius * 1.64f),
                    style = Stroke(width = 3f)
                )

                // Indicator line
                val angle = (135f + 270f * value) * PI.toFloat() / 180f
                val inner = radius * 0.28f
                val outer = radius * 0.72f
                drawLine(
                    color = Color.White,
                    start = Offset(center.x + cos(angle) * inner, center.y + sin(angle) * inner),
                    end = Offset(center.x + cos(angle) * outer, center.y + sin(angle) * outer),
                    strokeWidth = 4f
                )
            }
        }
        Text(label, color = TextSecondary, fontSize = 8.sp)
    }
}