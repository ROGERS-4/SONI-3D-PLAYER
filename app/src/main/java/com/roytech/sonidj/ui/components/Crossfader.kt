package com.roytech.sonidj.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.roytech.sonidj.ui.theme.AccentBlue
import com.roytech.sonidj.ui.theme.AccentSecondary
import com.roytech.sonidj.ui.theme.MetalDark
import com.roytech.sonidj.ui.theme.MetalLight
import com.roytech.sonidj.ui.theme.Panel

@Composable
fun Crossfader(onValueChange: (Float) -> Unit = {}) {
    var value by remember { mutableStateOf(0.5f) }
    var width by remember { mutableStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .onSizeChanged { width = it.width }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, drag ->
                    change.consume()
                    val delta = drag / (width.takeIf { it > 0 } ?: 1)
                    value = (value + delta).coerceIn(0f, 1f)
                    onValueChange(value)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(AccentBlue.copy(alpha = 0.5f), MetalDark, AccentSecondary.copy(alpha = 0.5f))
                    )
                )
        )
        // Cap
        Box(
            modifier = Modifier
                .fillMaxWidth(0.14f)
                .height(36.dp)
                .align(Alignment.CenterStart)
                .padding(start = ((width * (value - 0.07f)).coerceAtLeast(0f)).dp.coerceAtMost(width.dp))
                .clip(RoundedCornerShape(6.dp))
                .background(
                    Brush.verticalGradient(listOf(MetalLight, Panel, MetalDark))
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.Center)
                    .background(if (value < 0.5f) AccentBlue else AccentSecondary)
            )
        }
    }
}