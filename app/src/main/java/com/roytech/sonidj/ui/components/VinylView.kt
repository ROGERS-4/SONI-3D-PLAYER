package com.roytech.sonidj.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VinylView(
    playing: Boolean,
    accent: Color = Color(0xFFFF7A18),
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "jog")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin"
    )
    var scratchAngle by remember { mutableStateOf(0f) }
    val angle = if (playing) spin + scratchAngle else scratchAngle

    Box(
        modifier = modifier
            .size(190.dp)
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, drag ->
                    change.consume()
                    scratchAngle += drag * 0.6f
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val c = Offset(size.width / 2f, size.height / 2f)

            // Outer dark housing
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1A1D26), Color(0xFF0A0B0F)),
                    center = c,
                    radius = r
                ),
                radius = r,
                center = c
            )

            // Rotating platter
            rotate(angle, c) {
                // Orange accent ring (visual play state)
                drawCircle(
                    color = accent.copy(alpha = if (playing) 0.95f else 0.55f),
                    radius = r * 0.95f,
                    center = c,
                    style = Stroke(width = r * 0.06f)
                )

                // Brushed metal disc (many radial hairlines)
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color(0xFF9AA1B2), Color(0xFF5E6577),
                            Color(0xFFB7BDCB), Color(0xFF50576A),
                            Color(0xFF9AA1B2)
                        ),
                        center = c
                    ),
                    radius = r * 0.86f,
                    center = c
                )
                // Fine grooves
                var rr = r * 0.82f
                while (rr > r * 0.42f) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.04f),
                        radius = rr,
                        center = c,
                        style = Stroke(width = 1f)
                    )
                    rr -= r * 0.03f
                }
                // Inner ring shadow
                drawCircle(
                    color = Color(0xFF101218),
                    radius = r * 0.86f,
                    center = c,
                    style = Stroke(width = 2.5f)
                )
                // Center label disc
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFE8ECF4), Color(0xFF8C93A6)),
                        center = c,
                        radius = r * 0.34f
                    ),
                    radius = r * 0.34f,
                    center = c
                )
                // Center label accent ring
                drawCircle(
                    color = Color(0xFF20242E),
                    radius = r * 0.34f,
                    center = c,
                    style = Stroke(width = 2f)
                )
                // Logo mark (simple S)
                drawLine(
                    color = Color(0xFF20242E),
                    start = Offset(c.x, c.y - r * 0.22f),
                    end = Offset(c.x, c.y + r * 0.22f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
                // Rotation visible notch
                drawCircle(
                    color = accent,
                    radius = r * 0.045f,
                    center = Offset(c.x + r * 0.62f, c.y)
                )
                // Outer ticks around platter
                for (i in 0 until 36) {
                    val a = i * 10f * Math.PI.toFloat() / 180f
                    drawLine(
                        color = Color.White.copy(alpha = 0.12f),
                        start = Offset(c.x + cos(a) * r * 0.88f, c.y + sin(a) * r * 0.88f),
                        end = Offset(c.x + cos(a) * r * 0.91f, c.y + sin(a) * r * 0.91f),
                        strokeWidth = 1.4f
                    )
                }
            }

            // Fixed rim
            drawCircle(
                color = Color(0xFF05060A),
                radius = r,
                center = c,
                style = Stroke(width = 3f)
            )
        }
    }
}