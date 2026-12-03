package com.playerstream.app.ui.components

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.playerstream.app.R
import com.playerstream.app.apps.StreamApp
import com.playerstream.app.ui.theme.PsColors

@Composable
fun AppTabs(selected: StreamApp?, onSelect: (StreamApp) -> Unit, modifier: Modifier = Modifier) {
    val compact = LocalCompact.current
    val outer = RoundedCornerShape(if (compact) 16.dp else 20.dp)
    Row(
        modifier.clip(outer).background(PsColors.Panel).border(1.dp, PsColors.Line, outer).padding(if (compact) 3.dp else 5.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        StreamApp.entries.forEach { app ->
            val on = app == selected
            val shape = RoundedCornerShape(15.dp)
            Row(
                Modifier
                    .height(if (compact) 34.dp else 42.dp)
                    .clip(shape)
                    .then(if (on) Modifier.background(Color.White) else Modifier)
                    .clickable(role = Role.Tab) { onSelect(app) }
                    .padding(horizontal = if (compact) 10.dp else 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(app.accent))
                Text(
                    stringResource(shortLabel(app)),
                    maxLines = 1,
                    style = (if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium).copy(fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium),
                    color = if (on) PsColors.Bg else PsColors.Muted,
                )
            }
        }
    }
}

private fun shortLabel(app: StreamApp): Int = if (app == StreamApp.YOUTUBE_MUSIC) R.string.app_ytmusic_short else app.label
