package com.pidtino0.hohxit.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Shadow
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
import com.pidtino0.hohxit.core.theme.InkMuted
import com.pidtino0.hohxit.core.theme.PlankEdge
import com.pidtino0.hohxit.core.theme.RoadAsphalt
import com.pidtino0.hohxit.core.theme.RoadDusk
import com.pidtino0.hohxit.core.theme.RoadNight
import com.pidtino0.hohxit.core.theme.SageGreen
import com.pidtino0.hohxit.core.theme.ShadowInk
import com.pidtino0.hohxit.core.theme.Terracotta

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = AppViewModelFactory)
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()
    var entered by remember { mutableStateOf(false) }

    LaunchedEffect(finished) {
        if (finished) onFinished()
    }
    LaunchedEffect(Unit) {
        entered = true
    }

    val entryScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.82f,
        animationSpec = tween(durationMillis = 620, delayMillis = 120, easing = FastOutSlowInEasing),
        label = "splash_scale"
    )
    val entryAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 620, delayMillis = 120, easing = FastOutSlowInEasing),
        label = "splash_alpha"
    )
    val titleAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 520, delayMillis = 380, easing = FastOutSlowInEasing),
        label = "splash_title"
    )
    val titleLift by animateFloatAsState(
        targetValue = if (entered) 0f else 18f,
        animationSpec = tween(durationMillis = 520, delayMillis = 380, easing = FastOutSlowInEasing),
        label = "splash_lift"
    )

    val drift = rememberInfiniteTransition(label = "splash_drift")
    val mote by drift.animateFloat(
        initialValue = 0f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splash_mote"
    )
    val rim by drift.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splash_rim"
    )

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
                            RoadNight.copy(alpha = 0.94f),
                            RoadDusk.copy(alpha = 0.92f),
                            RoadAsphalt.copy(alpha = 0.92f)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Terracotta.copy(alpha = 0.16f), Color.Transparent),
                        radius = 640f
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 54.dp, top = 180.dp)
                .offset(y = mote.dp)
                .size(6.dp)
                .background(PlankEdge.copy(alpha = 0.22f), CircleShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 70.dp, top = 240.dp)
                .offset(y = (28f - mote).dp)
                .size(5.dp)
                .background(Terracotta.copy(alpha = 0.26f), CircleShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 96.dp, bottom = 230.dp)
                .offset(y = mote.dp)
                .size(4.dp)
                .background(SageGreen.copy(alpha = 0.30f), CircleShape)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 32.dp)
        ) {
            Spacer(modifier = Modifier.height(116.dp))
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF1A1510).copy(alpha = 0.72f),
                border = BorderStroke(2.dp, Terracotta.copy(alpha = rim)),
                shadowElevation = 24.dp,
                modifier = Modifier
                    .size(196.dp)
                    .graphicsLayer {
                        scaleX = entryScale
                        scaleY = entryScale
                        alpha = entryAlpha
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = stringResource(R.string.cd_logo),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(168.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(34.dp))
            Text(
                text = stringResource(R.string.app_title),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 40.sp,
                    shadow = Shadow(color = ShadowInk.copy(alpha = 0.55f), blurRadius = 10f)
                ),
                color = Color(0xFFF2EAD8),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = titleLift.dp)
                    .alpha(titleAlpha)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.splash_tagline),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
                color = Color(0xFFD8C9A8).copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(titleAlpha)
            )
            Spacer(modifier = Modifier.weight(1f))
            LinearProgressIndicator(
                color = SageGreen,
                trackColor = RoadAsphalt,
                modifier = Modifier
                    .width(176.dp)
                    .height(5.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.splash_loading),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                letterSpacing = 2.sp,
                color = InkMuted
            )
            Spacer(modifier = Modifier.height(26.dp))
            Text(
                text = stringResource(R.string.disclaimer_short),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = Color(0xFF6B5E4B)
            )
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
