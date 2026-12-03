package com.playerstream.app.ui.components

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
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (leading != null) {
            leading()
        } else {
            Column {
                if (showGreeting) {
                    Text(stringResource(greetingFor(clock.hour)), style = MaterialTheme.typography.bodyLarge, color = PsColors.Muted)
                }
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
            }
        }
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatusChip(status, speedKmh)
            Spacer(Modifier.width(6.dp))
            Text(clock.text, style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"))
        }
    }
}
