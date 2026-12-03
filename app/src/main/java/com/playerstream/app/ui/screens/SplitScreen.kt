package com.playerstream.app.ui.screens

import com.playerstream.app.ui.components.LocalCompact
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.playerstream.app.R
import com.playerstream.app.UiState
import com.playerstream.app.apps.StreamApp
import com.playerstream.app.apps.canOpen
import com.playerstream.app.ui.components.AppIcon
import com.playerstream.app.ui.components.LockedLabel
import com.playerstream.app.ui.components.PsIcons
import com.playerstream.app.ui.theme.PsColors

@Composable
fun SplitScreen(
    state: UiState,
    onLeft: (StreamApp) -> Unit,
    onRight: (StreamApp) -> Unit,
    onStart: () -> Unit,
) {
    val compact = LocalCompact.current
    ScreenFrame(state, leading = { ScreenTitle(R.string.nav_split) }) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 16.dp)) {
                SplitPane(R.string.split_left, state.splitLeft, !canOpen(state.splitLeft, state.status), onLeft, Modifier.weight(1.15f))
                SplitPane(R.string.split_right, state.splitRight, !canOpen(state.splitRight, state.status), onRight, Modifier.weight(1f))
            }
            Spacer(Modifier.height(if (compact) 10.dp else 18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier
                        .height(if (compact) 48.dp else 60.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(role = Role.Button, onClick = onStart)
                        .padding(horizontal = if (compact) 20.dp else 28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(PsIcons.Split, contentDescription = null, tint = PsColors.Bg, modifier = Modifier.size(20.dp))
                    Text(stringResource(R.string.split_start), style = MaterialTheme.typography.labelLarge, color = PsColors.Bg)
                }
                Spacer(Modifier.width(if (compact) 14.dp else 22.dp))
                Text(
                    stringResource(R.string.split_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = PsColors.Dim,
                    maxLines = if (compact) 2 else Int.MAX_VALUE,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SplitPane(label: Int, app: StreamApp, locked: Boolean, onPick: (StreamApp) -> Unit, modifier: Modifier) {
    val compact = LocalCompact.current
    Stage(accent = app.accent, modifier = modifier) {
        // Stacked top to bottom so the picker row can never overlap the app name.
        Column(Modifier.fillMaxSize().padding(if (compact) 12.dp else 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                stringResource(label).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = PsColors.Muted,
                modifier = Modifier.align(Alignment.Start),
            )
            Spacer(Modifier.weight(1f))
            AppIcon(app, size = if (compact) 56.dp else 96.dp)
            Spacer(Modifier.height(if (compact) 8.dp else 14.dp))
            Text(stringResource(app.label), style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            if (locked) LockedLabel() else Text(stringResource(app.subtitle), style = MaterialTheme.typography.bodyMedium, color = PsColors.Muted, maxLines = 1)
            Spacer(Modifier.weight(1f))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp)) {
                StreamApp.entries.forEach { option -> PickerIcon(option, option == app) { onPick(option) } }
            }
        }
    }
}

@Composable
private fun PickerIcon(app: StreamApp, selected: Boolean, onClick: () -> Unit) {
    val name = stringResource(app.label)
    val compact = LocalCompact.current
    val shape = RoundedCornerShape(if (compact) 12.dp else 16.dp)
    Box(
        Modifier
            .size(if (compact) 40.dp else 56.dp)
            .clip(shape)
            .then(if (selected) Modifier.border(2.dp, Color.White, shape) else Modifier)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = selected; contentDescription = name },
        contentAlignment = Alignment.Center,
    ) {
        AppIcon(app, size = if (compact) 32.dp else 44.dp)
    }
}
