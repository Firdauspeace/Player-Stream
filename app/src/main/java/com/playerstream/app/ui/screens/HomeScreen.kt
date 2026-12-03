package com.playerstream.app.ui.screens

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.playerstream.app.R
import com.playerstream.app.UiState
import com.playerstream.app.apps.StreamApp
import com.playerstream.app.apps.canOpen
import com.playerstream.app.ui.components.AppIcon
import com.playerstream.app.ui.components.AppTile
import com.playerstream.app.ui.components.LockedLabel
import com.playerstream.app.ui.components.TopBar
import com.playerstream.app.ui.theme.PsColors

@Composable
fun HomeScreen(state: UiState, onOpen: (StreamApp) -> Unit) {
    Column(Modifier.fillMaxSize().padding(start = 40.dp, end = 40.dp, top = 30.dp, bottom = 28.dp)) {
        TopBar(status = state.status, speedKmh = state.speedKmh)
        SectionTitle(stringResource(R.string.section_apps), stringResource(R.string.section_apps_hint))
        StreamApp.entries.chunked(3).forEachIndexed { index, row ->
            if (index > 0) Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                row.forEach { app ->
                    AppTile(
                        app = app,
                        locked = !canOpen(app, state.status),
                        focused = app == StreamApp.GOOGLE,
                        onClick = { onOpen(app) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        SectionTitle(stringResource(R.string.section_recent), null)
        if (state.recents.isEmpty()) {
            Text(stringResource(R.string.recent_empty), style = MaterialTheme.typography.bodyLarge, color = PsColors.Dim)
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                state.recents.forEach { app ->
                    RecentCard(app, locked = !canOpen(app, state.status), onClick = { onOpen(app) }, modifier = Modifier.weight(1f))
                }
                repeat(3 - state.recents.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, hint: String?) {
    Row(Modifier.fillMaxWidth().padding(top = 26.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = PsColors.Text.copy(alpha = 0.9f))
        Spacer(Modifier.weight(1f))
        if (hint != null) Text(hint, style = MaterialTheme.typography.bodyMedium, color = PsColors.Dim)
    }
}

@Composable
private fun RecentCard(app: StreamApp, locked: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier
            .height(104.dp)
            .clip(shape)
            .background(PsColors.Panel)
            .border(1.dp, PsColors.Line, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(128.dp)
                .height(80.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(app.accent.copy(alpha = 0.55f), app.accent.copy(alpha = 0.12f), Color(0xFF0E1116)))),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(app, size = 48.dp)
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(app.accent))
                Text(stringResource(app.label).uppercase(), style = MaterialTheme.typography.labelSmall, color = PsColors.Muted, maxLines = 1)
            }
            Spacer(Modifier.height(6.dp))
            Text(stringResource(app.label), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            if (locked) {
                LockedLabel()
            } else {
                Text(stringResource(app.subtitle), style = MaterialTheme.typography.bodySmall, color = PsColors.Dim, maxLines = 1)
            }
        }
    }
}
