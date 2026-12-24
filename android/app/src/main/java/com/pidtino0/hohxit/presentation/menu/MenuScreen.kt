package com.pidtino0.hohxit.presentation.menu

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import com.pidtino0.hohxit.core.theme.InkMuted
import com.pidtino0.hohxit.core.theme.SageGreen
import com.pidtino0.hohxit.core.theme.SandCream
import com.pidtino0.hohxit.core.theme.ShieldBlue
import com.pidtino0.hohxit.core.theme.Terracotta
import com.pidtino0.hohxit.core.ui.GlassPlankCard
import com.pidtino0.hohxit.core.ui.PrimaryButton
import com.pidtino0.hohxit.core.ui.SecondaryButton
import com.pidtino0.hohxit.core.ui.StatCard

@Composable
fun MenuScreen(
    onStartRun: () -> Unit,
    onRules: () -> Unit,
    onStats: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = AppViewModelFactory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        menuViewModel.refresh()
    }

    MenuContent(
        state = state,
        onStartRun = onStartRun,
        onRules = onRules,
        onStats = onStats
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onStartRun: () -> Unit,
    onRules: () -> Unit,
    onStats: () -> Unit
) {
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        appeared = true
    }
    val entry by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "menu_entry"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SandCream)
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
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.28f to SandCream.copy(alpha = 0.18f),
                            0.52f to SandCream.copy(alpha = 0.86f),
                            0.66f to SandCream
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Image(
                    painter = painterResource(R.drawable.sprite_1),
                    contentDescription = stringResource(R.string.cd_hero_hen),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                        .height(132.dp)
                        .alpha(entry)
                )
            }

            GlassPlankCard(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = ((1f - entry) * 28f).dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(SageGreen.copy(alpha = 0.5f))
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.app_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkDark
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.menu_tagline),
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 14.sp,
                    color = InkMid
                )

                val cards = ArrayList<MenuStat>(3)
                if (state.bestScore > 0) {
                    cards.add(
                        MenuStat(
                            stringResource(R.string.fmt_number, state.bestScore),
                            stringResource(R.string.stat_best),
                            Terracotta
                        )
                    )
                }
                if (state.cratesCaught > 0) {
                    cards.add(
                        MenuStat(
                            stringResource(R.string.fmt_number, state.cratesCaught),
                            stringResource(R.string.stat_crates_caught),
                            SageGreen
                        )
                    )
                }
                if (state.topStreak > 0) {
                    cards.add(
                        MenuStat(
                            stringResource(R.string.fmt_number, state.topStreak),
                            stringResource(R.string.stat_top_streak),
                            ShieldBlue
                        )
                    )
                }
                if (cards.size >= 2) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        cards.forEach { card ->
                            StatCard(
                                value = card.value,
                                label = card.label,
                                valueColor = card.tint,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.menu_hint),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    color = InkMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
                PrimaryButton(
                    text = stringResource(R.string.cta_start),
                    onAction = onStartRun,
                    iconRes = R.drawable.ic_play
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SecondaryButton(
                        text = stringResource(R.string.btn_rules),
                        onAction = onRules,
                        iconRes = R.drawable.ic_info,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = stringResource(R.string.btn_stats),
                        onAction = onStats,
                        iconRes = R.drawable.ic_list,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.disclaimer),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = InkMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private data class MenuStat(
    val value: String,
    val label: String,
    val tint: Color
)
