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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.sonidj.ui.theme.ChromeDark
import com.roytech.sonidj.ui.theme.ChromeLight
import com.roytech.sonidj.ui.theme.ChromeMid
import com.roytech.sonidj.ui.theme.MetalDark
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
                        value = (value - drag.y / 200f).coerceIn(0f, 1f)
                        onValueChange(value)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = this.size.minDimension / 2f
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f
                val center = Offset(cx, cy)

                // Deep recessed socket
                drawCircle(color = Color(0xFF030406), radius = r, center = center)

                // Glowing outer bezel ring (DiscDj orange/red halo)
                drawCircle(
                    color = accent.copy(alpha = 0.30f),
                    radius = r * 0.97f,
                    center = center,
                    style = Stroke(width = r * 0.10f)
                )
                drawCircle(
                    color = accent,
                    radius = r * 0.95f,
                    center = center,
                    style = Stroke(width = r * 0.06f)
                )

                // Fine tick dots around perimeter (270° sweep)
                val start = 135f
                val sweep = 270f
                for (i in 0..12) {
                    val a = (start + sweep * (i / 12f)) * PI.toFloat() / 180f
                    val rr = r * 0.83f
                    drawCircle(
                        color = if (i <= (value * 12).toInt()) Color.White else Color(0xFF505668),
                        radius = 1.4f,
                        center = Offset(cx + cos(a) * rr, cy + sin(a) * rr)
                    )
                }

                // Brushed chrome skirt
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            ChromeLight, ChromeMid, ChromeDark,
                            ChromeLight, ChromeMid, ChromeDark, ChromeLight
                        ),
                        center = center
                    ),
                    radius = r * 0.74f,
                    center = center
                )
                drawCircle(
                    color = Color(0xFF050608),
                    radius = r * 0.74f,
                    center = center,
                    style = Stroke(width = 2f)
                )

                // Inner dark cap
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF2B3040), Color(0xFF0B0D13)),
                        center = Offset(cx - r * 0.2f, cy - r * 0.2f),
                        radius = r * 0.9f
                    ),
                    radius = r * 0.52f,
                    center = center
                )
                drawCircle(
                    color = accent.copy(alpha = 0.5f),
                    radius = r * 0.52f,
                    center = center,
                    style = Stroke(width = 1.2f)
                )

                // White indicator notch
                val a = (135f + 270f * value) * PI.toFloat() / 180f
                drawLine(
                    color = Color.White,
                    start = Offset(cx + cos(a) * r * 0.18f, cy + sin(a) * r * 0.18f),
                    end = Offset(cx + cos(a) * r * 0.70f, cy + sin(a) * r * 0.70f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
        }
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 7.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp
        )
    }
}