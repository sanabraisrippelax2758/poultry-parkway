package com.pidtino0.hohxit.presentation.game

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pidtino0.hohxit.R
import com.pidtino0.hohxit.core.config.GameConfig
import com.pidtino0.hohxit.core.theme.HazardRed
import com.pidtino0.hohxit.core.theme.PlankEdge
import com.pidtino0.hohxit.core.theme.RoadAsphalt
import com.pidtino0.hohxit.core.theme.RoadDusk
import com.pidtino0.hohxit.core.theme.SageGreen
import com.pidtino0.hohxit.core.theme.ShieldBlue
import com.pidtino0.hohxit.domain.model.TrafficKind
import kotlin.math.floor

private val BOARD_PAD = 8.dp
private val BOARD_BORDER = 3.dp

@Composable
fun LaneBoard(
    state: GameUiState,
    modifier: Modifier = Modifier,
    onBoardTap: ((Float) -> Unit)? = null
) {
    val laneState = stringResource(R.string.cd_lane, state.henLane, GameConfig.LANES)
    BoxWithConstraints(
        modifier = modifier.semantics { stateDescription = laneState },
        contentAlignment = Alignment.TopCenter
    ) {
        val frame = BOARD_PAD + BOARD_BORDER
        val widthCap = minOf(maxWidth - 32.dp, 380.dp)
        val laneWidth = Dp(floor((widthCap - frame * 2).value / GameConfig.LANES))
        val boardWidth = laneWidth * GameConfig.LANES + frame * 2
        val boardHeight = maxHeight
        val rowHeight = (boardHeight - frame * 2) / GameConfig.ROWS

        val tapModifier = if (onBoardTap == null) {
            Modifier
        } else {
            Modifier.pointerInput(onBoardTap) {
                detectTapGestures { position: Offset ->
                    onBoardTap(position.x / size.width.toFloat())
                }
            }
        }

        Box(
            modifier = Modifier
                .width(boardWidth)
                .height(boardHeight)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            RoadAsphalt.copy(alpha = 0.88f),
                            RoadDusk.copy(alpha = 0.94f)
                        )
                    )
                )
                .border(
                    BOARD_BORDER,
                    PlankEdge.copy(alpha = 0.30f),
                    RoundedCornerShape(16.dp)
                )
                .then(tapModifier)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(frame)
            ) {
                for (lane in 1..GameConfig.LANES) {
                    if (state.blockedLanes.contains(lane)) {
                        Box(
                            modifier = Modifier
                                .offset(x = laneWidth * (lane - 1))
                                .width(laneWidth)
                                .fillMaxHeight()
                                .background(HazardRed.copy(alpha = 0.22f))
                        )
                    }
                    if (state.telegraphLanes.contains(lane)) {
                        Box(
                            modifier = Modifier
                                .offset(x = laneWidth * (lane - 1))
                                .width(laneWidth)
                                .height(4.dp)
                                .background(HazardRed)
                        )
                    }
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 16f), 0f)
                    val step = size.width / GameConfig.LANES
                    for (index in 1 until GameConfig.LANES) {
                        val x = step * index
                        drawLine(
                            color = SageGreen.copy(alpha = 0.28f),
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = 2f,
                            pathEffect = dash
                        )
                    }
                }

                for (item in state.objects) {
                    val spriteRes = when (item.kind) {
                        TrafficKind.SUPPLY -> R.drawable.sprite_2
                        TrafficKind.DECOY -> R.drawable.sprite_3
                        TrafficKind.BARRIER -> R.drawable.sprite_4
                        TrafficKind.EGG -> R.drawable.sprite_5
                    }
                    val description = when (item.kind) {
                        TrafficKind.SUPPLY -> stringResource(R.string.cd_supply)
                        TrafficKind.DECOY -> stringResource(R.string.cd_decoy)
                        TrafficKind.BARRIER -> stringResource(R.string.cd_barrier)
                        TrafficKind.EGG -> stringResource(R.string.cd_egg)
                    }
                    val spriteSize = when (item.kind) {
                        TrafficKind.BARRIER -> 30.dp
                        TrafficKind.EGG -> 44.dp
                        else -> 52.dp
                    }
                    val spriteWidth =
                        if (item.kind == TrafficKind.BARRIER) laneWidth else spriteSize
                    val outlined = item.kind == TrafficKind.DECOY &&
                        state.options.highContrastDecoys
                    Box(
                        modifier = Modifier
                            .offset(
                                x = laneWidth * (item.lane - 1) + (laneWidth - spriteWidth) / 2,
                                y = rowHeight * item.row + (rowHeight - spriteSize) / 2
                            )
                            .width(spriteWidth)
                            .height(spriteSize)
                    ) {
                        Image(
                            painter = painterResource(spriteRes),
                            contentDescription = description,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (outlined) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .border(3.dp, HazardRed, RoundedCornerShape(8.dp))
                            )
                        }
                    }
                }

                val henWidth = 64.dp
                val henOffset by animateDpAsState(
                    targetValue = laneWidth * (state.henLane - 1) + (laneWidth - henWidth) / 2,
                    animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                    label = "hen_lane"
                )
                Box(
                    modifier = Modifier
                        .offset(
                            x = henOffset,
                            y = rowHeight * GameConfig.CATCH_ROW + (rowHeight - henWidth) / 2
                        )
                        .size(henWidth)
                ) {
                    if (state.shieldActive) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(4.dp, ShieldBlue, CircleShape)
                        )
                    }
                    if (state.stunned) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(2.dp, HazardRed, CircleShape)
                        )
                    }
                    Image(
                        painter = painterResource(R.drawable.sprite_1),
                        contentDescription = stringResource(R.string.cd_hen),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .alpha(if (state.stunned) 0.55f else 1f)
                    )
                }
            }
        }
    }
}
