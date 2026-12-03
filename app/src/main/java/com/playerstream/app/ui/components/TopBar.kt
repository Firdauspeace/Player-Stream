package com.playerstream.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.playerstream.app.R
import com.playerstream.app.apps.DriveStatus
import com.playerstream.app.ui.theme.PsColors

@StringRes
fun greetingFor(hour: Int): Int = when (hour) {
    in 5..11 -> R.string.greeting_morning
    in 12..14 -> R.string.greeting_afternoon
    in 15..19 -> R.string.greeting_evening
    else -> R.string.greeting_night
}

@Composable
fun TopBar(
    status: DriveStatus,
    speedKmh: Int?,
    modifier: Modifier = Modifier,
    showGreeting: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    val clock = LocalClock.current
    val compact = LocalCompact.current
    val type = MaterialTheme.typography
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        // The leading slot gets the room left after the status chip and clock, so wide tab bars scroll instead of squashing the clock.
        Box(Modifier.weight(1f)) {
            if (leading != null) {
                leading()
            } else {
                Column {
                    if (showGreeting) {
                        Text(stringResource(greetingFor(clock.hour)), style = if (compact) type.bodySmall else type.bodyLarge, color = PsColors.Muted, maxLines = 1)
                    }
                    Text(stringResource(R.string.app_name), style = if (compact) type.titleLarge else type.headlineMedium, maxLines = 1)
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)) {
            StatusChip(status, speedKmh)
            Spacer(Modifier.width(if (compact) 2.dp else 6.dp))
            Text(
                clock.text,
                style = (if (compact) type.titleLarge else type.displaySmall).copy(fontFeatureSettings = "tnum"),
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}
