package com.pidtino0.hohxit.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pidtino0.hohxit.core.theme.InkDark
import com.pidtino0.hohxit.core.theme.PlankEdge
import com.pidtino0.hohxit.core.theme.SandCream

@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    titleColor: Color = SandCream,
    leading: @Composable (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .background(InkDark.copy(alpha = 0.42f))
                .padding(horizontal = 16.dp)
        ) {
            Box(contentAlignment = Alignment.CenterStart) {
                if (leading != null) leading()
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = titleColor,
                maxLines = 1
            )
            Box(contentAlignment = Alignment.CenterEnd) {
                if (trailing != null) trailing()
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(1.dp)
                .background(PlankEdge.copy(alpha = 0.35f))
        )
    }
}
