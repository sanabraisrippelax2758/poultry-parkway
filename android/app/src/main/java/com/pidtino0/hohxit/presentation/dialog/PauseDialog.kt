package com.pidtino0.hohxit.presentation.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pidtino0.hohxit.R
import com.pidtino0.hohxit.core.theme.InkDark
import com.pidtino0.hohxit.core.theme.InkMid
import com.pidtino0.hohxit.core.theme.PlankLight
import com.pidtino0.hohxit.core.theme.SageGreen
import com.pidtino0.hohxit.core.theme.ShieldBlue
import com.pidtino0.hohxit.core.theme.Terracotta
import com.pidtino0.hohxit.core.ui.StatCard

@Composable
fun PauseDialog(
    score: Int,
    feathers: Int,
    shieldCharge: Int,
    hintVisible: Boolean,
    onResume: () -> Unit,
    onMenu: () -> Unit,
    onToggleHint: () -> Unit
) {
    val hintState = stringResource(if (hintVisible) R.string.opt_on else R.string.opt_off)
    AlertDialog(
        onDismissRequest = onResume,
        shape = RoundedCornerShape(20.dp),
        containerColor = PlankLight,
        title = {
            Text(
                text = stringResource(R.string.pause_title),
                style = MaterialTheme.typography.headlineMedium,
                fontSize = 20.sp,
                color = InkDark
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard(
                        value = stringResource(R.string.fmt_number, score),
                        label = stringResource(R.string.stat_score),
                        valueColor = Terracotta,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = stringResource(R.string.fmt_number, feathers),
                        label = stringResource(R.string.stat_feathers),
                        valueColor = SageGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = stringResource(R.string.game_shield_caption, shieldCharge),
                        label = stringResource(R.string.btn_shield),
                        valueColor = ShieldBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.pause_hint_toggle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMid
                    )
                    Switch(
                        checked = hintVisible,
                        onCheckedChange = { onToggleHint() },
                        colors = SwitchDefaults.colors(checkedTrackColor = SageGreen),
                        modifier = Modifier.semantics { stateDescription = hintState }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onResume) {
                Text(
                    text = stringResource(R.string.btn_resume),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 15.sp,
                    color = SageGreen
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onMenu) {
                Text(
                    text = stringResource(R.string.btn_menu),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 15.sp,
                    color = InkMid
                )
            }
        }
    )
}
