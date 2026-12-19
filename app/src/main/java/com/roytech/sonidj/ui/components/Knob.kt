package com.roytech.sonidj.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.sonidj.ui.theme.MetalDark
import com.roytech.sonidj.ui.theme.MetalHighlight
import com.roytech.sonidj.ui.theme.MetalLight
import com.roytech.sonidj.ui.theme.MetalMid
import com.roytech.sonidj.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun Knob(
    label: String,
    initial: Float = 0.55f,
    accent: Color = Color(0xFFFF7A18),
    size: Int = 44,
    onValueChange: (Float) -> Unit = {}
) {
    var value by remember { mutableStateOf(initial.coerceIn(0f, 1f)) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(1.dp)
    ) {
        Box(
            modifier = Modifier
                .size(size.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        value = (value - drag.y / 220f).coerceIn(0f, 1f)
                        onValueChange(value)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = this.size.minDimension / 2f
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f
                val center = Offset(cx, cy)

                // Outer dark recess
                drawCircle(color = Color(0xFF07080B), radius = r, center = center)

                // Scale ticks (270° arc)
                val start = 135f
                val sweep = 270f
                for (i in 0..10) {
                    val a = (start + sweep * (i / 10f)) * PI.toFloat() / 180f
                    val inner = r * 0.86f
                    val outer = r * 0.96f
                    drawLine(
                        color = if (i <= (value * 10).toInt()) accent else Color(0xFF454A58),
                        start = Offset(cx + cos(a) * inner, cy + sin(a) * inner),
                        end = Offset(cx + cos(a) * outer, cy + sin(a) * outer),
                        strokeWidth = 2.2f,
                        cap = StrokeCap.Round
                    )
                }

                // Brushed metal cap
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(MetalHighlight, MetalLight, MetalMid, MetalDark),
                        center = Offset(cx - r * 0.28f, cy - r * 0.28f),
                        radius = r * 1.5f
                    ),
                    radius = r * 0.78f,
                    center = center
                )
                // Rim ring
                drawCircle(
                    color = Color(0xFF0A0B0F),
                    radius = r * 0.78f,
                    center = center,
                    style = Stroke(width = 2f)
                )
                // Recessed center
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(MetalDark, MetalMid),
                        center = center,
                        radius = r * 0.55f
                    ),
                    radius = r * 0.52f,
                    center = center
                )
                // White indicator notch
                val a = (135f + 270f * value) * PI.toFloat() / 180f
                drawLine(
                    color = Color.White,
                    start = Offset(cx + cos(a) * r * 0.2f, cy + sin(a) * r * 0.2f),
                    end = Offset(cx + cos(a) * r * 0.72f, cy + sin(a) * r * 0.72f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
        }
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}