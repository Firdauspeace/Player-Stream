package com.playerstream.app.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import com.playerstream.app.ui.components.LocalCompact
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.playerstream.app.R
import com.playerstream.app.UiState
import com.playerstream.app.apps.DriveStatus
import com.playerstream.app.apps.StreamApp
import com.playerstream.app.apps.canOpen
import com.playerstream.app.ui.components.AppIcon
import com.playerstream.app.ui.components.AppTabs
import com.playerstream.app.ui.components.PsIcons
import com.playerstream.app.ui.components.TopBar
import com.playerstream.app.ui.theme.PsColors

@Composable
fun SingleScreen(state: UiState, onSelect: (StreamApp) -> Unit, onOpen: (StreamApp) -> Unit) {
    val app = state.selectedSingle
    ScreenFrame(state, leading = { AppTabs(selected = app, onSelect = onSelect) }) {
        Stage(accent = app.accent) {
            if (app == StreamApp.GOOGLE) {
                GoogleWebView(paused = state.status == DriveStatus.DRIVING, modifier = Modifier.fillMaxSize())
            } else {
                AppLaunchPanel(app, locked = !canOpen(app, state.status), onOpen = { onOpen(app) })
            }
        }
    }
}

@Composable
fun GoogleScreen(state: UiState, onSelect: (StreamApp) -> Unit, onBack: () -> Unit) {
    ScreenFrame(
        state,
        leading = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BackChip(onBack)
                AppTabs(selected = StreamApp.GOOGLE, onSelect = onSelect)
            }
        },
    ) {
        Stage(accent = StreamApp.GOOGLE.accent) {
            GoogleWebView(paused = state.status == DriveStatus.DRIVING, modifier = Modifier.fillMaxSize(), onExit = onBack)
        }
    }
}

/** Top bar with a custom leading slot plus a full-height content area, as in the mockup's inner screens. */
@Composable
fun ScreenFrame(state: UiState, leading: @Composable () -> Unit, content: @Composable () -> Unit) {
    val compact = LocalCompact.current
    Column(Modifier.fillMaxSize().padding(screenPadding(compact))) {
        TopBar(status = state.status, speedKmh = state.speedKmh, leading = leading)
        Spacer(Modifier.height(if (compact) 12.dp else 20.dp))
        Box(Modifier.weight(1f).fillMaxWidth()) { content() }
    }
}

@Composable
fun Stage(accent: Color, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier
            .fillMaxSize()
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF1C1A2A), Color(0xFF14202F), Color(0xFF0D1117))))
            .drawBehind {
                drawCircle(
                    Brush.radialGradient(listOf(accent.copy(alpha = 0.28f), Color.Transparent), Offset(size.width * 0.3f, size.height * 0.4f), size.minDimension * 0.6f),
                    radius = size.minDimension * 0.6f,
                    center = Offset(size.width * 0.3f, size.height * 0.4f),
                )
                drawCircle(
                    Brush.radialGradient(listOf(PsColors.Accent.copy(alpha = 0.18f), Color.Transparent), Offset(size.width * 0.75f, size.height * 0.65f), size.minDimension * 0.6f),
                    radius = size.minDimension * 0.6f,
                    center = Offset(size.width * 0.75f, size.height * 0.65f),
                )
            }
            .border(1.dp, PsColors.Line, shape),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
fun AppLaunchPanel(app: StreamApp, locked: Boolean, onOpen: () -> Unit) {
    val compact = LocalCompact.current
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 16.dp)) {
        AppIcon(app, size = if (compact) 72.dp else 120.dp)
        Spacer(Modifier.height(if (compact) 10.dp else 20.dp))
        Text(stringResource(app.label), style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium)
        Text(stringResource(app.subtitle), style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge, color = PsColors.Muted)
        Spacer(Modifier.height(if (compact) 14.dp else 28.dp))
        if (locked) {
            Row(
                Modifier
                    .clip(CircleShape)
                    .background(PsColors.Driving.copy(alpha = 0.12f))
                    .border(1.dp, PsColors.Driving.copy(alpha = 0.35f), CircleShape)
                    .padding(horizontal = 22.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(PsIcons.Lock, contentDescription = null, tint = PsColors.Driving, modifier = Modifier.size(18.dp))
                Text(stringResource(R.string.locked_message), style = MaterialTheme.typography.bodyLarge, color = PsColors.Driving)
            }
        } else {
            Row(
                Modifier
                    .height(if (compact) 48.dp else 60.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(role = Role.Button, onClick = onOpen)
                    .padding(horizontal = 30.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(PsIcons.Play, contentDescription = null, tint = PsColors.Bg, modifier = Modifier.size(20.dp))
                Text(stringResource(R.string.single_open, stringResource(app.label)), style = MaterialTheme.typography.labelLarge, color = PsColors.Bg)
            }
        }
    }
}

@Composable
private fun BackChip(onBack: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .height(52.dp)
            .clip(shape)
            .background(PsColors.Panel)
            .border(1.dp, PsColors.Line, shape)
            .clickable(role = Role.Button, onClick = onBack)
            .padding(start = 12.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(PsIcons.Back, contentDescription = null, tint = PsColors.Text, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(6.dp))
        Text(stringResource(R.string.web_back), style = MaterialTheme.typography.bodyLarge)
    }
}

/** Outer padding of every screen; tighter on phones. */
fun screenPadding(compact: Boolean): PaddingValues =
    if (compact) PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 12.dp)
    else PaddingValues(start = 40.dp, end = 40.dp, top = 30.dp, bottom = 28.dp)

@Composable
fun ScreenTitle(@StringRes text: Int) = Text(
    stringResource(text),
    style = if (LocalCompact.current) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
    maxLines = 1,
)
