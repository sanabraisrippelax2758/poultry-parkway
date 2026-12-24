package com.pidtino0.hohxit.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pidtino0.hohxit.core.theme.PlankEdge
import com.pidtino0.hohxit.core.theme.ShieldBlue

@Composable
fun MeterBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    trackColor: Color = PlankEdge,
    fillColor: Color = ShieldBlue,
    barHeight: Dp = 4.dp
) {
    val target = fraction.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 220),
        label = "meter_fill"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .background(trackColor, RoundedCornerShape(barHeight / 2))
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(animated)
                .fillMaxHeight()
                .background(fillColor, RoundedCornerShape(barHeight / 2))
        )
    }
}
