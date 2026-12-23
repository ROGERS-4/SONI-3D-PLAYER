package com.roytech.sonidj.ui.components

import android.view.ViewGroup
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.roytech.sonidj.audio.DeckAudioEngine
import com.roytech.sonidj.ui.theme.HardwareOrange

@Composable
fun VideoJogView(
    engine: DeckAudioEngine,
    isVideo: Boolean,
    playing: Boolean,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(175.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF3A4050), Color(0xFF040507))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isVideo) {
            AndroidView(
                modifier = Modifier.fillMaxSize().clip(CircleShape),
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = engine.player
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { view ->
                    if (view.player !== engine.player) {
                        view.player = engine.player
                    }
                }
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.minDimension / 2f
                val c = Offset(size.width / 2f, size.height / 2f)
                drawCircle(
                    color = accent.copy(alpha = if (playing) 0.95f else 0.55f),
                    radius = r * 0.90f,
                    center = c,
                    style = Stroke(width = r * 0.09f)
                )
                drawCircle(
                    color = Color.Black.copy(alpha = 0.18f),
                    radius = r,
                    center = c
                )
                // Center hub
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFEFF3FB), Color(0xFF7A8296))
                    ),
                    radius = r * 0.16f,
                    center = c
                )
            }
        } else {
            VinylView(playing = playing, accent = accent, modifier = Modifier.fillMaxSize())
        }
    }
}