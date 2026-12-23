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
import com.roytech.sonidj.ui.theme.ChromeDark
import com.roytech.sonidj.ui.theme.ChromeLight
import com.roytech.sonidj.ui.theme.ChromeMid
import com.roytech.sonidj.ui.theme.HardwareOrange
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VinylView(
    playing: Boolean,
    accent: Color = HardwareOrange,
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
            .size(175.dp)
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

            // Deep black outer recess ring
            drawCircle(color = Color(0xFF020305), radius = r, center = c)
            // Outer metallic grey rim
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF3A4050), Color(0xFF0A0C10)),
                    center = c,
                    radius = r
                ),
                radius = r * 0.98f,
                center = c
            )

            rotate(angle, c) {
                // Thick glowing outer ring (orange when active, dim when paused)
                drawCircle(
                    color = accent.copy(alpha = if (playing) 1f else 0.55f),
                    radius = r * 0.90f,
                    center = c,
                    style = Stroke(width = r * 0.09f)
                )
                // Inner black ring
                drawCircle(
                    color = Color(0xFF050608),
                    radius = r * 0.84f,
                    center = c,
                    style = Stroke(width = 3f)
                )

                // Brushed chrome spinning disc (DiscDj metallic sheen)
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            ChromeLight, ChromeMid, ChromeDark,
                            ChromeLight, ChromeMid, ChromeDark, ChromeLight
                        ),
                        center = c
                    ),
                    radius = r * 0.81f,
                    center = c
                )
                // Radial brushed-metal hairlines
                for (i in 0 until 48) {
                    val a = i * (Math.PI.toFloat() * 2f / 48f)
                    drawLine(
                        color = Color.White.copy(alpha = 0.06f),
                        start = Offset(c.x + cos(a) * r * 0.35f, c.y + sin(a) * r * 0.35f),
                        end = Offset(c.x + cos(a) * r * 0.80f, c.y + sin(a) * r * 0.80f),
                        strokeWidth = 1.2f
                    )
                }
                // Fine groove rings
                var rr = r * 0.78f
                while (rr > r * 0.36f) {
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.10f),
                        radius = rr,
                        center = c,
                        style = Stroke(width = 1f)
                    )
                    rr -= r * 0.04f
                }
                // Center bright silver label
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFF0F3FA), Color(0xFF8E96AA)),
                        center = Offset(c.x - r * 0.1f, c.y - r * 0.1f),
                        radius = r * 0.34f
                    ),
                    radius = r * 0.34f,
                    center = c
                )
                drawCircle(
                    color = Color(0xFF101218),
                    radius = r * 0.34f,
                    center = c,
                    style = Stroke(width = 2f)
                )
                // Center logo bar
                drawLine(
                    color = Color(0xFF101218),
                    start = Offset(c.x, c.y - r * 0.18f),
                    end = Offset(c.x, c.y + r * 0.18f),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round
                )
                // Rotation indicator dot near outer rim
                drawCircle(
                    color = accent,
                    radius = r * 0.035f,
                    center = Offset(c.x + r * 0.62f, c.y)
                )
            }

            // Outer thin black border
            drawCircle(
                color = Color(0xFF040507),
                radius = r,
                center = c,
                style = Stroke(width = 3f)
            )
        }
    }
}