package com.roytech.sonidj.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.sonidj.ui.theme.AccentPrimary
import com.roytech.sonidj.ui.theme.MetalDark
import com.roytech.sonidj.ui.theme.MetalLight
import com.roytech.sonidj.ui.theme.Panel
import com.roytech.sonidj.ui.theme.TextSecondary

@Composable
fun VerticalFader(
    label: String,
    initial: Float = 0.8f,
    accent: Color = AccentPrimary,
    onValueChange: (Float) -> Unit = {}
) {
    var value by remember { mutableStateOf(initial.coerceIn(0f, 1f)) }
    var trackHeight by remember { mutableStateOf(0) }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .width(30.dp)
                .height(150.dp)
                .onSizeChanged { trackHeight = it.height }
                .pointerInput(Unit) {
                    detectVerticalDragGestures { change, drag ->
                        change.consume()
                        val delta = -drag / (trackHeight.takeIf { it > 0 } ?: 1)
                        value = (value + delta).coerceIn(0f, 1f)
                        onValueChange(value)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            // Track
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(MetalDark)
            )
            // Filled portion
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .fillMaxHeight(value)
                    .align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(4.dp))
                    .background(accent.copy(alpha = 0.55f))
            )
            // Cap
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .align(Alignment.TopCenter)
                    .padding(top = ((1f - value) * (trackHeight - 22f).coerceAtLeast(0f)).dp.coerceAtLeast(0.dp))
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(MetalLight, Panel, MetalDark)
                        )
                    )
            )
            // Indicator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.TopCenter)
                    .padding(top = ((1f - value) * (trackHeight - 22f).coerceAtLeast(0f) + 9f).dp.coerceAtLeast(0.dp))
                    .background(accent)
            )
        }
        Text(label, color = TextSecondary, fontSize = 8.sp, modifier = Modifier.padding(top = 4.dp))
    }
}