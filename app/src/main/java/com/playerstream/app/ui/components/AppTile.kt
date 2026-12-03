package com.playerstream.app.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.playerstream.app.R
import com.playerstream.app.apps.StreamApp
import com.playerstream.app.ui.theme.PsColors

@Composable
fun AppTile(
    app: StreamApp,
    locked: Boolean,
    focused: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val compact = LocalCompact.current
    val shape = RoundedCornerShape(if (compact) 20.dp else 26.dp)
    Box(
        modifier
            .then(if (compact) Modifier else Modifier.height(132.dp))
            .clip(shape)
            .background(PsColors.Panel)
            .drawBehind {
                drawCircle(
                    Brush.radialGradient(
                        listOf(app.accent.copy(alpha = 0.26f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.05f),
                        radius = size.width * 0.55f,
                    ),
                    radius = size.width * 0.55f,
                    center = Offset(size.width * 0.85f, size.height * 0.05f),
                )
            }
            .border(if (focused) 2.dp else 1.dp, if (focused) Color.White.copy(alpha = 0.85f) else PsColors.Line, shape)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        if (compact) {
            CompactTileContent(app, locked)
            return@Box
        }
        Row(
            Modifier.fillMaxHeight().padding(start = 22.dp, end = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(app, Modifier.alpha(if (locked) 0.4f else 1f))
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(app.label), style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (locked) {
                    LockedLabel()
                } else {
                    Text(stringResource(app.subtitle), style = MaterialTheme.typography.bodyMedium, color = PsColors.Muted, maxLines = 1)
                }
            }
            Spacer(Modifier.width(8.dp))
            CornerButton(locked)
        }
    }
}

/** Phone layout: icon and corner button on top, name below, so the name gets the full tile width. */
@Composable
private fun CompactTileContent(app: StreamApp, locked: Boolean) {
    // Height follows the content, so large phone fonts grow the tile instead of clipping the subtitle.
    Column(Modifier.fillMaxWidth().padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIcon(app, Modifier.alpha(if (locked) 0.4f else 1f), size = 44.dp)
            Spacer(Modifier.weight(1f))
            CornerButton(locked, size = 30.dp)
        }
        Spacer(Modifier.height(10.dp))
        Text(stringResource(app.label), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (locked) {
            LockedLabel()
        } else {
            Text(stringResource(app.subtitle), style = MaterialTheme.typography.bodySmall, color = PsColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun LockedLabel(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(PsIcons.Lock, contentDescription = null, tint = PsColors.Driving, modifier = Modifier.size(13.dp))
        Text(
            stringResource(R.string.locked_badge),
            style = if (LocalCompact.current) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
            color = PsColors.Driving,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CornerButton(locked: Boolean, size: Dp = 40.dp) {
    val tint = if (locked) PsColors.Driving else PsColors.Text.copy(alpha = 0.8f)
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(if (locked) PsColors.Driving.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.06f))
            .then(if (locked) Modifier.border(1.dp, PsColors.Driving.copy(alpha = 0.35f), CircleShape) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Icon(if (locked) PsIcons.Lock else PsIcons.ArrowUpRight, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.4f))
    }
}
