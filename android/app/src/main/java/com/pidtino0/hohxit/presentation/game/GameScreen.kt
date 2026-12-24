package com.pidtino0.hohxit.presentation.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pidtino0.hohxit.R
import com.pidtino0.hohxit.core.config.GameConfig
import com.pidtino0.hohxit.core.di.AppViewModelFactory
import com.pidtino0.hohxit.core.theme.HazardRed
import com.pidtino0.hohxit.core.theme.InkDark
import com.pidtino0.hohxit.core.theme.InkMuted
import com.pidtino0.hohxit.core.theme.PlankEdge
import com.pidtino0.hohxit.core.theme.PlankLight
import com.pidtino0.hohxit.core.theme.PlankMid
import com.pidtino0.hohxit.core.theme.RoadNight
import com.pidtino0.hohxit.core.theme.SageGreen
import com.pidtino0.hohxit.core.theme.SandCream
import com.pidtino0.hohxit.core.theme.ShieldBlue
import com.pidtino0.hohxit.core.theme.Terracotta
import com.pidtino0.hohxit.core.ui.FeatherRow
import com.pidtino0.hohxit.core.ui.HazardBadge
import com.pidtino0.hohxit.core.ui.MeterBar
import com.pidtino0.hohxit.domain.model.ControlScheme
import com.pidtino0.hohxit.domain.model.RunResult
import com.pidtino0.hohxit.presentation.dialog.PauseDialog

@Composable
fun GameScreen(
    runToken: Int,
    onRunFinished: (RunResult) -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel =
        viewModel(key = "parkway_run_" + runToken, factory = AppViewModelFactory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()
    var dialogOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            if (event is GameEvent.Finished) onRunFinished(event.result)
        }
    }
    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    val shake = remember { Animatable(0f) }
    LaunchedEffect(state.shakeId) {
        if (state.shakeId > 0) {
            shake.animateTo(1f, tween(durationMillis = 110))
            shake.animateTo(0f, tween(durationMillis = 110))
        }
    }
    var popVisible by remember { mutableStateOf(false) }
    LaunchedEffect(state.popId) {
        if (state.popId > 0) {
            popVisible = true
            kotlinx.coroutines.delay(420L)
            popVisible = false
        }
    }

    val boardTap: ((Float) -> Unit)? =
        if (state.options.controlScheme == ControlScheme.SIDE_TOUCH) {
            { fraction ->
                when {
                    fraction < 0.34f -> gameViewModel.shiftLane(-1)
                    fraction > 0.66f -> gameViewModel.shiftLane(1)
                    else -> gameViewModel.fireShield()
                }
            }
        } else {
            null
        }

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
                            InkDark.copy(alpha = 0.72f),
                            RoadNight.copy(alpha = 0.80f),
                            InkDark.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .offset(x = (shake.value * 6f).dp)
        ) {
            GameHeader(
                state = state,
                onPause = {
                    dialogOpen = true
                    gameViewModel.pause()
                }
            )

            if (state.hintVisible) {
                Text(
                    text = stringResource(R.string.game_hint),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    color = PlankEdge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .fillMaxWidth()
                        .background(InkDark.copy(alpha = 0.60f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(10.dp))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                LaneBoard(
                    state = state,
                    onBoardTap = boardTap,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 104.dp)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                ) {
                    if (state.phase == GamePhase.READY) {
                        HazardBadge(
                            text = stringResource(R.string.game_dispatch, state.countdown),
                            container = InkDark.copy(alpha = 0.85f),
                            labelColor = SandCream
                        )
                    }
                    if (state.banner != GameBanner.NONE) {
                        Spacer(modifier = Modifier.height(6.dp))
                        HazardBadge(
                            text = when (state.banner) {
                                GameBanner.WAVE -> stringResource(R.string.game_wave)
                                GameBanner.HEAD_BONUS ->
                                    stringResource(R.string.game_head_bonus, state.bannerValue)
                                GameBanner.STREAK_LOST -> stringResource(R.string.game_streak_lost)
                                else -> stringResource(R.string.game_pace)
                            },
                            container = when (state.banner) {
                                GameBanner.HEAD_BONUS -> SageGreen
                                GameBanner.PACE -> Terracotta
                                else -> HazardRed
                            }
                        )
                    }
                    if (popVisible && state.popValue != 0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.fmt_points, state.popValue),
                            style = MaterialTheme.typography.displaySmall,
                            fontSize = 20.sp,
                            color = if (state.popValue > 0) SageGreen else HazardRed,
                            modifier = Modifier.alpha(0.95f)
                        )
                    }
                }

                ControlPlank(
                    state = state,
                    onLeft = { gameViewModel.shiftLane(-1) },
                    onRight = { gameViewModel.shiftLane(1) },
                    onShield = { gameViewModel.fireShield() },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
                )
            }
        }
    }

    if (dialogOpen) {
        PauseDialog(
            score = state.score,
            feathers = state.feathers,
            shieldCharge = state.shieldCharge,
            hintVisible = state.hintVisible,
            onResume = {
                dialogOpen = false
                gameViewModel.resume()
            },
            onMenu = {
                dialogOpen = false
                gameViewModel.abandon()
                onMenu()
            },
            onToggleHint = { gameViewModel.toggleHint() }
        )
    }
}

@Composable
private fun GameHeader(state: GameUiState, onPause: () -> Unit) {
    val featherState = stringResource(
        R.string.cd_feathers,
        state.feathers,
        GameConfig.FEATHERS
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(InkDark.copy(alpha = 0.42f))
            .padding(horizontal = 16.dp)
    ) {
        IconButton(
            onClick = onPause,
            modifier = Modifier.size(48.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.icon_pause),
                contentDescription = stringResource(R.string.cd_pause),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(26.dp)
            )
        }
        FeatherRow(
            total = GameConfig.FEATHERS,
            remaining = state.feathers,
            spare = state.spareFeather,
            description = featherState
        )
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = stringResource(R.string.fmt_number, state.score),
                style = MaterialTheme.typography.displaySmall,
                color = SandCream,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (state.multiplier > 1) {
                    Text(
                        text = stringResource(R.string.game_multiplier, state.multiplier),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = Terracotta
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                }
                Text(
                    text = stringResource(R.string.game_score_caption),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = PlankEdge
                )
            }
        }
    }
}

@Composable
private fun ControlPlank(
    state: GameUiState,
    onLeft: () -> Unit,
    onRight: () -> Unit,
    onShield: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shieldState = stringResource(R.string.cd_shield_meter, state.shieldCharge)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .background(PlankLight.copy(alpha = 0.94f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        LaneButton(
            text = stringResource(R.string.btn_go_left),
            onAction = onLeft,
            modifier = Modifier.weight(1f)
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1.4f)
                .semantics { stateDescription = shieldState }
        ) {
            Button(
                onClick = onShield,
                enabled = state.shieldReady,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ShieldBlue,
                    disabledContainerColor = PlankEdge
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = stringResource(R.string.btn_shield),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 15.sp,
                    color = if (state.shieldReady) SandCream else InkMuted
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            MeterBar(
                fraction = state.shieldCharge / GameConfig.SHIELD_MAX.toFloat(),
                trackColor = PlankEdge,
                fillColor = if (state.shieldReady) ShieldBlue else InkMuted
            )
        }
        LaneButton(
            text = stringResource(R.string.btn_go_right),
            onAction = onRight,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun LaneButton(
    text: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onAction,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(2.dp, SageGreen),
        contentPadding = PaddingValues(horizontal = 4.dp),
        colors = ButtonDefaults.buttonColors(containerColor = PlankMid),
        modifier = modifier.height(56.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontSize = 14.sp,
            color = InkDark,
            maxLines = 1
        )
    }
}
