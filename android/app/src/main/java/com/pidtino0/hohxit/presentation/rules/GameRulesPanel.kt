package com.pidtino0.hohxit.presentation.rules

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pidtino0.hohxit.R
import com.pidtino0.hohxit.core.di.AppViewModelFactory
import com.pidtino0.hohxit.core.theme.InkDark
import com.pidtino0.hohxit.core.theme.InkMid
import com.pidtino0.hohxit.core.theme.InkMuted
import com.pidtino0.hohxit.core.theme.PlankEdge
import com.pidtino0.hohxit.core.theme.PlankMid
import com.pidtino0.hohxit.core.theme.RoadNight
import com.pidtino0.hohxit.core.theme.SageGreen
import com.pidtino0.hohxit.core.theme.SandCream
import com.pidtino0.hohxit.core.theme.Terracotta
import com.pidtino0.hohxit.core.ui.GlassPlankCard
import com.pidtino0.hohxit.core.ui.ScreenHeader
import com.pidtino0.hohxit.core.ui.SecondaryButton
import com.pidtino0.hohxit.data.sample.SampleData
import com.pidtino0.hohxit.domain.model.ControlScheme

@Composable
fun GameRulesPanel(onMenu: () -> Unit) {
    val rulesViewModel: GameRulesViewModel = viewModel(factory = AppViewModelFactory)
    val state by rulesViewModel.state.collectAsStateWithLifecycle()
    val scroll = rememberScrollState()

    val buttonsLabel = stringResource(R.string.opt_buttons)
    val sideTouchLabel = stringResource(R.string.opt_side_touch)
    val onLabel = stringResource(R.string.opt_on)
    val offLabel = stringResource(R.string.opt_off)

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
                            InkDark.copy(alpha = 0.86f),
                            RoadNight.copy(alpha = 0.90f),
                            InkDark.copy(alpha = 0.92f)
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
                title = stringResource(R.string.rules_title),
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
                SectionTitle(text = stringResource(R.string.rules_legend))
                Spacer(modifier = Modifier.height(10.dp))
                GlassPlankCard(modifier = Modifier.fillMaxWidth()) {
                    SampleData.roadLegend.forEachIndexed { index, entry ->
                        if (index > 0) Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(entry.spriteRes),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(entry.titleRes),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontSize = 14.sp,
                                    color = InkDark
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(entry.bodyRes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontSize = 12.sp,
                                    color = InkMid
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                SectionTitle(text = stringResource(R.string.rules_controls_title))
                Spacer(modifier = Modifier.height(10.dp))
                GlassPlankCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.rules_controls_body),
                        style = MaterialTheme.typography.bodyLarge,
                        fontSize = 13.sp,
                        color = InkMid
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
                SectionTitle(text = stringResource(R.string.rules_options))
                Spacer(modifier = Modifier.height(10.dp))
                GlassPlankCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.opt_controls),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkDark
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SchemeChip(
                                label = buttonsLabel,
                                selected = state.options.controlScheme == ControlScheme.BUTTONS,
                                onAction = {
                                    rulesViewModel.selectControlScheme(ControlScheme.BUTTONS)
                                }
                            )
                            SchemeChip(
                                label = sideTouchLabel,
                                selected = state.options.controlScheme == ControlScheme.SIDE_TOUCH,
                                onAction = {
                                    rulesViewModel.selectControlScheme(ControlScheme.SIDE_TOUCH)
                                }
                            )
                        }
                    }
                    OptionRow(
                        label = stringResource(R.string.opt_contrast),
                        checked = state.options.highContrastDecoys,
                        description = if (state.options.highContrastDecoys) onLabel else offLabel,
                        onAction = { rulesViewModel.toggleContrast() }
                    )
                    OptionRow(
                        label = stringResource(R.string.opt_hint),
                        checked = state.options.hintBanner,
                        description = if (state.options.hintBanner) onLabel else offLabel,
                        onAction = { rulesViewModel.toggleHintBanner() }
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.disclaimer),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = InkMuted
                )
                Spacer(modifier = Modifier.height(16.dp))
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

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium,
        fontSize = 18.sp,
        color = SandCream
    )
}

@Composable
private fun OptionRow(
    label: String,
    checked: Boolean,
    description: String,
    onAction: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = InkDark,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = { onAction() },
            colors = SwitchDefaults.colors(checkedTrackColor = SageGreen),
            modifier = Modifier.semantics { stateDescription = description }
        )
    }
}

@Composable
private fun SchemeChip(
    label: String,
    selected: Boolean,
    onAction: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Terracotta else PlankMid,
        border = BorderStroke(1.5.dp, if (selected) Terracotta else PlankEdge),
        onClick = onAction,
        modifier = Modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
                color = if (selected) SandCream else InkMid,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}
