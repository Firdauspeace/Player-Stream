package com.playerstream.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay

data class ClockState(val text: String, val hour: Int)

/** Provided by the app root with a live ticker; tests get the fixed default. */
val LocalClock = staticCompositionLocalOf { ClockState("21:45", 21) }

private val fmt = DateTimeFormatter.ofPattern("HH:mm")

private fun nowState(): ClockState = LocalTime.now().let { ClockState(it.format(fmt), it.hour) }

@Composable
fun rememberLiveClock(): ClockState {
    var state by remember { mutableStateOf(nowState()) }
    LaunchedEffect(Unit) {
        while (true) {
            val now = LocalTime.now()
            delay(((60 - now.second) * 1000L).coerceAtLeast(1000L))
            state = nowState()
        }
    }
    return state
}
