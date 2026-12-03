package com.playerstream.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.playerstream.app.R
import com.playerstream.app.apps.DriveStatus
import com.playerstream.app.ui.theme.PsColors

@Composable
fun StatusChip(status: DriveStatus, speedKmh: Int?, modifier: Modifier = Modifier) {
    val (dot, text) = when (status) {
        DriveStatus.PARKED -> PsColors.Parked to stringResource(R.string.status_parked)
        DriveStatus.DRIVING -> PsColors.Driving to (
            stringResource(R.string.status_driving) +
                (speedKmh?.let { " · " + stringResource(R.string.speed_value, it) } ?: "")
            )
        DriveStatus.LOCATION_OFF -> PsColors.Dim to stringResource(R.string.status_location_off)
    }
    val compact = LocalCompact.current
    Row(
        modifier
            .height(if (compact) 34.dp else 44.dp)
            .clip(CircleShape)
            .background(PsColors.Panel)
            .border(1.dp, PsColors.Line, CircleShape)
            .padding(horizontal = if (compact) 12.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(8.dp).shadow(6.dp, CircleShape, ambientColor = dot, spotColor = dot).clip(CircleShape).background(dot))
        Text(text, style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyLarge, color = PsColors.Text.copy(alpha = 0.85f), maxLines = 1)
    }
}
