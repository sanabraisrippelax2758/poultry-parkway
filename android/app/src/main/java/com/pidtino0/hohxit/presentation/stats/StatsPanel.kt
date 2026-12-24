package com.pidtino0.hohxit.presentation.stats

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pidtino0.hohxit.R
import com.pidtino0.hohxit.core.di.AppViewModelFactory
import com.pidtino0.hohxit.core.theme.InkDark
import com.pidtino0.hohxit.core.theme.InkMid
import com.pidtino0.hohxit.core.theme.PlankEdge
import com.pidtino0.hohxit.core.theme.PlankLight
import com.pidtino0.hohxit.core.theme.RoadNight
import com.pidtino0.hohxit.core.theme.SageGreen
import com.pidtino0.hohxit.core.theme.SandCream
import com.pidtino0.hohxit.core.theme.ShieldBlue
import com.pidtino0.hohxit.core.theme.Terracotta
import com.pidtino0.hohxit.core.ui.GlassPlankCard
import com.pidtino0.hohxit.core.ui.ScreenHeader
import com.pidtino0.hohxit.core.ui.SecondaryButton
import com.pidtino0.hohxit.core.ui.StatCard

@Composable
fun StatsPanel(onMenu: () -> Unit) {
    val statsViewModel: StatsViewModel = viewModel(factory = AppViewModelFactory)
    val state by statsViewModel.state.collectAsStateWithLifecycle()
    val scroll = rememberScrollState()

    LaunchedEffect(Unit) {
        statsViewModel.refresh()
    }

    val cards = ArrayList<StatEntry>(4)
    if (state.stats.bestScore > 0) {
        cards.add(
            StatEntry(
                stringResource(R.string.fmt_number, state.stats.bestScore),
                stringResource(R.string.stat_best),
                Terracotta
            )
        )
    }
    if (state.stats.totalRuns > 0) {
        cards.add(
            StatEntry(
                stringResource(R.string.fmt_number, state.stats.totalRuns),
                stringResource(R.string.stat_runs),
                SageGreen
            )
        )
    }
    if (state.stats.totalCrates > 0) {
        cards.add(
            StatEntry(
                stringResource(R.string.fmt_number, state.stats.totalCrates),
                stringResource(R.string.stat_crates_caught),
                ShieldBlue
            )
        )
    }
    if (state.stats.longestDistanceM > 0) {
        cards.add(
            StatEntry(
                stringResource(R.string.fmt_metres, state.stats.longestDistanceM),
                stringResource(R.string.stat_longest),
                PlankEdge
            )
        )
    }
    val rows = cards.size / 2

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RoadNight)
    ) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            InkDark.copy(alpha = 0.88f),
                            RoadNight.copy(alpha = 0.90f),
                            InkDark.copy(alpha = 0.94f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.stats_title),
                leading = {
                    IconButton(onClick = onMenu, modifier = Modifier.size(48.dp)) {
                        Image(
                            painter = painterResource(R.drawable.icon_home),
                            contentDescription = stringResource(R.string.cd_home),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scroll)
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                if (rows > 0) {
                    GlassPlankCard(modifier = Modifier.fillMaxWidth()) {
                        for (row in 0 until rows) {
                            if (row > 0) Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatCard(
                                    value = cards[row * 2].value,
                                    label = cards[row * 2].label,
                                    valueColor = cards[row * 2].tint,
                                    modifier = Modifier.weight(1f)
                                )
                                StatCard(
                                    value = cards[row * 2 + 1].value,
                                    label = cards[row * 2 + 1].label,
                                    valueColor = cards[row * 2 + 1].tint,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.sprite_2),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.stats_log),
                        style = MaterialTheme.typography.headlineMedium,
                        fontSize = 18.sp,
                        color = SandCream
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                if (state.runs.isEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.sprite_2),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(72.dp)
                                .alpha(0.5f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.stats_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 13.sp,
                            color = PlankEdge,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    val best = state.runs.maxOf { it.score }
                    state.runs.forEachIndexed { index, record ->
                        if (index > 0) Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PlankLight, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(22.dp)
                                    .background(
                                        if (record.score == best) Terracotta else SageGreen
                                    )
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(
                                    R.string.fmt_run_row,
                                    record.index,
                                    record.score,
                                    record.crates,
                                    record.distanceM
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 12.sp,
                                color = InkMid
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                SecondaryButton(
                    text = stringResource(R.string.btn_menu),
                    onAction = onMenu,
                    imageRes = R.drawable.icon_home,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

private data class StatEntry(
    val value: String,
    val label: String,
    val tint: Color
)
