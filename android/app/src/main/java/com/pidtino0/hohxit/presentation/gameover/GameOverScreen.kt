package com.pidtino0.hohxit.presentation.gameover

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import com.pidtino0.hohxit.core.theme.PlankEdge
import com.pidtino0.hohxit.core.theme.RoadDusk
import com.pidtino0.hohxit.core.theme.RoadNight
import com.pidtino0.hohxit.core.theme.SageGreen
import com.pidtino0.hohxit.core.theme.SandCream
import com.pidtino0.hohxit.core.theme.ShieldBlue
import com.pidtino0.hohxit.core.theme.Terracotta
import com.pidtino0.hohxit.core.ui.GlassPlankCard
import com.pidtino0.hohxit.core.ui.PrimaryButton
import com.pidtino0.hohxit.core.ui.SecondaryButton
import com.pidtino0.hohxit.core.ui.StatCard
import com.pidtino0.hohxit.domain.model.RunEnding
import com.pidtino0.hohxit.domain.model.RunResult

@Composable
fun GameOverScreen(
    result: RunResult,
    onRunAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = AppViewModelFactory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(result) {
        gameOverViewModel.refresh()
    }

    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        appeared = true
    }
    val entry by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "over_entry"
    )

    val headline = when {
        result.newBest -> stringResource(R.string.over_record)
        result.ending == RunEnding.OUT_OF_FEATHERS -> stringResource(R.string.over_out_of_feathers)
        else -> stringResource(R.string.over_road_closed)
    }

    val cards = ArrayList<OverStat>(6)
    cards.add(
        OverStat(
            stringResource(R.string.fmt_number, result.score),
            stringResource(R.string.stat_score),
            Terracotta
        )
    )
    cards.add(
        OverStat(
            stringResource(R.string.fmt_metres, result.distanceM),
            stringResource(R.string.stat_distance),
            PlankEdge
        )
    )
    if (result.crates > 0) {
        cards.add(
            OverStat(
                stringResource(R.string.fmt_number, result.crates),
                stringResource(R.string.stat_crates),
                SageGreen
            )
        )
    }
    if (result.bestStreak > 0) {
        cards.add(
            OverStat(
                stringResource(R.string.fmt_number, result.bestStreak),
                stringResource(R.string.stat_best_streak),
                ShieldBlue
            )
        )
    }
    if (state.bestScore > 0) {
        cards.add(
            OverStat(
                stringResource(R.string.fmt_number, state.bestScore),
                stringResource(R.string.stat_best),
                Terracotta
            )
        )
    }
    if (state.totalRuns > 0) {
        cards.add(
            OverStat(
                stringResource(R.string.fmt_number, state.totalRuns),
                stringResource(R.string.stat_runs),
                SageGreen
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
                            RoadDusk.copy(alpha = 0.80f),
                            InkDark.copy(alpha = 0.86f),
                            RoadNight.copy(alpha = 0.92f)
                        )
                    )
                )
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 22.dp)
        ) {
            Spacer(modifier = Modifier.height(56.dp))
            Text(
                text = headline,
                style = MaterialTheme.typography.displayLarge,
                color = SandCream,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = ((1f - entry) * -20f).dp)
                    .alpha(entry)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Image(
                painter = painterResource(R.drawable.sprite_1),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(96.dp)
                    .graphicsLayer { rotationZ = -6f }
                    .alpha(0.9f)
            )
            Spacer(modifier = Modifier.height(18.dp))
            if (result.newBest) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Terracotta,
                    modifier = Modifier.alpha(entry)
                ) {
                    Text(
                        text = stringResource(R.string.over_new_best),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = SandCream,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
            GlassPlankCard(modifier = Modifier.fillMaxWidth().alpha(entry)) {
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
            Spacer(modifier = Modifier.weight(1f))
            PrimaryButton(
                text = stringResource(R.string.cta_again),
                onAction = onRunAgain,
                iconRes = R.drawable.ic_play
            )
            Spacer(modifier = Modifier.height(14.dp))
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

private data class OverStat(
    val value: String,
    val label: String,
    val tint: Color
)
