package com.pidtino0.hohxit.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.pidtino0.hohxit.R
import com.pidtino0.hohxit.core.theme.InkMuted
import com.pidtino0.hohxit.core.theme.ShieldBlue
import com.pidtino0.hohxit.core.theme.Terracotta

@Composable
fun FeatherRow(
    total: Int,
    remaining: Int,
    spare: Boolean,
    description: String,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.semantics {
            stateDescription = description
            liveRegion = LiveRegionMode.Polite
        }
    ) {
        repeat(total) { index ->
            val alive = index < remaining
            Icon(
                painter = painterResource(
                    if (alive) R.drawable.ic_feather else R.drawable.ic_feather_outline
                ),
                contentDescription = null,
                tint = if (alive) Terracotta else InkMuted,
                modifier = Modifier.size(20.dp)
            )
        }
        if (spare) {
            Icon(
                painter = painterResource(R.drawable.ic_feather_outline),
                contentDescription = null,
                tint = ShieldBlue,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
