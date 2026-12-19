package com.roytech.sonidj.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.roytech.sonidj.ui.theme.AccentPrimary
import com.roytech.sonidj.ui.theme.AccentSecondary

@Composable
fun VinylView(playing: Boolean, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "vinyl")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vinylRotation"
    )
    val currentAngle = if (playing) rotation else 0f

    Box(
        modifier = modifier
            .size(180.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            rotate(currentAngle, center) {
                // Vinyl body
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF1A1A1A), Color(0xFF050505)),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )
                // Grooves
                var r = radius * 0.92f
                while (r > radius * 0.36f) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.05f),
                        radius = r,
                        center = center,
                        style = Stroke(width = 1f)
                    )
                    r -= radius * 0.035f
                }
                // Highlight sheen
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.10f),
                            Color.Transparent
                        ),
                        start = Offset(center.x - radius, center.y - radius),
                        end = Offset(center.x, center.y)
                    ),
                    radius = radius * 0.98f,
                    center = center
                )
                // Label
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentPrimary, AccentSecondary),
                        center = center,
                        radius = radius * 0.34f
                    ),
                    radius = radius * 0.34f,
                    center = center
                )
                // Spindle
                drawCircle(
                    color = Color(0xFFB0B0B0),
                    radius = radius * 0.04f,
                    center = center
                )
                // Label marker (rotates visibly)
                drawLine(
                    color = Color.White,
                    start = center,
                    end = Offset(center.x, center.y - radius * 0.33f),
                    strokeWidth = 3f
                )
            }
            // Outer ring
            drawCircle(
                color = AccentPrimary.copy(alpha = 0.35f),
                radius = radius,
                center = center,
                style = Stroke(width = 2f)
            )
        }
    }
}