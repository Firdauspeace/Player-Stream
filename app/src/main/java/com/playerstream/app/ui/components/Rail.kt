package com.playerstream.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.playerstream.app.R
import com.playerstream.app.ui.theme.PsColors

enum class Destination { HOME, SPLIT, SINGLE, SETTINGS, GOOGLE }

@Composable
fun Rail(current: Destination, onSelect: (Destination) -> Unit, modifier: Modifier = Modifier) {
    val compact = LocalCompact.current
    val gap = if (compact) 6.dp else 14.dp
    Column(
        modifier
            .width(if (compact) 72.dp else 96.dp)
            .fillMaxHeight()
            .drawBehind { drawLine(PsColors.Line, Offset(size.width, 0f), Offset(size.width, size.height), 1.dp.toPx()) }
            .padding(vertical = if (compact) 14.dp else 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Logo(if (compact) 40 else 52)
        Spacer(Modifier.height(if (compact) 16.dp else 36.dp))
        RailItem(PsIcons.Home, R.string.nav_home, current == Destination.HOME) { onSelect(Destination.HOME) }
        Spacer(Modifier.height(gap))
        RailItem(PsIcons.Split, R.string.nav_split, current == Destination.SPLIT) { onSelect(Destination.SPLIT) }
        Spacer(Modifier.height(gap))
        RailItem(PsIcons.Single, R.string.nav_single, current == Destination.SINGLE || current == Destination.GOOGLE) {
            onSelect(Destination.SINGLE)
        }
        Spacer(Modifier.weight(1f))
        RailItem(PsIcons.Settings, R.string.nav_settings, current == Destination.SETTINGS) { onSelect(Destination.SETTINGS) }
    }
}

@Composable
fun Logo(size: Int = 52) {
    Box(
        Modifier
            .size(size.dp)
            .clip(RoundedCornerShape((size * 0.3f).dp))
            .background(Brush.linearGradient(listOf(PsColors.Accent, PsColors.TikTok))),
        contentAlignment = Alignment.Center,
    ) {
        Icon(PsIcons.Play, contentDescription = null, tint = PsColors.Bg, modifier = Modifier.size((size * 0.42f).dp))
    }
}

@Composable
private fun RailItem(icon: ImageVector, label: Int, active: Boolean, onClick: () -> Unit) {
    val compact = LocalCompact.current
    val shape = RoundedCornerShape(if (compact) 14.dp else 18.dp)
    Box(
        Modifier
            .size(if (compact) 48.dp else 60.dp)
            .clip(shape)
            .then(if (active) Modifier.background(PsColors.Panel2).border(1.dp, PsColors.Line, shape) else Modifier)
            .clickable(role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = stringResource(label),
            tint = if (active) PsColors.Text else PsColors.Dim,
            modifier = Modifier.size(if (compact) 22.dp else 26.dp),
        )
    }
}

