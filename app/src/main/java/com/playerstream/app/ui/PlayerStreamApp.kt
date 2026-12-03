package com.playerstream.app.ui

import com.playerstream.app.ui.components.isCompact
import com.playerstream.app.ui.components.LocalCompact
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.playerstream.app.MainViewModel
import com.playerstream.app.UiState
import com.playerstream.app.apps.StreamApp
import com.playerstream.app.ui.components.Destination
import com.playerstream.app.ui.components.LocalClock
import com.playerstream.app.ui.components.Rail
import com.playerstream.app.ui.components.rememberLiveClock
import com.playerstream.app.ui.screens.GoogleScreen
import com.playerstream.app.ui.screens.HomeScreen
import com.playerstream.app.ui.screens.SettingsScreen
import com.playerstream.app.ui.screens.SingleScreen
import com.playerstream.app.ui.screens.SplitScreen
import com.playerstream.app.ui.theme.PsColors

/** Every user action the screens can raise. Defaults are no-ops so previews/tests stay short. */
data class AppActions(
    val onNavigate: (Destination) -> Unit = {},
    val onOpen: (StreamApp) -> Unit = {},
    val onSelectSingle: (StreamApp) -> Unit = {},
    val onSplitLeft: (StreamApp) -> Unit = {},
    val onSplitRight: (StreamApp) -> Unit = {},
    val onStartSplit: () -> Unit = {},
    val onLanguage: (String) -> Unit = {},
    val onSpeed: (Int) -> Unit = {},
    val onHomeAddress: (String) -> Unit = {},
    val onWorkAddress: (String) -> Unit = {},
    val onConsumeMessage: () -> Unit = {},
)

@Composable
fun PlayerStreamApp(vm: MainViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val actions = remember(vm) {
        AppActions(
            onNavigate = vm::navigate,
            onOpen = vm::openApp,
            onSelectSingle = vm::selectSingle,
            onSplitLeft = vm::setSplitLeft,
            onSplitRight = vm::setSplitRight,
            onStartSplit = vm::startSplit,
            onLanguage = vm::setLanguage,
            onSpeed = vm::setSpeedThreshold,
            onHomeAddress = vm::setHomeAddress,
            onWorkAddress = vm::setWorkAddress,
            onConsumeMessage = vm::consumeMessage,
        )
    }
    CompositionLocalProvider(LocalClock provides rememberLiveClock()) {
        PlayerStreamScreen(state, actions)
    }
}

@Composable
fun PlayerStreamScreen(state: UiState, actions: AppActions = AppActions()) {
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(resources.getString(it))
            actions.onConsumeMessage()
        }
    }
    Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            CompositionLocalProvider(LocalCompact provides isCompact(maxWidth, maxHeight)) {
                Row(Modifier.fillMaxSize()) {
                    Rail(current = state.destination, onSelect = actions.onNavigate)
                    Box(Modifier.weight(1f).fillMaxSize()) {
                        when (state.destination) {
                            Destination.HOME -> HomeScreen(state, actions.onOpen)
                            Destination.SINGLE -> SingleScreen(state, actions.onSelectSingle, actions.onOpen)
                            Destination.GOOGLE -> GoogleScreen(state, actions.onSelectSingle) { actions.onNavigate(Destination.HOME) }
                            Destination.SPLIT -> SplitScreen(state, actions.onSplitLeft, actions.onSplitRight, actions.onStartSplit)
                            Destination.SETTINGS -> SettingsScreen(state, actions.onLanguage, actions.onSplitLeft, actions.onSplitRight, actions.onSpeed, actions.onHomeAddress, actions.onWorkAddress)
                        }
                    }
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(24.dp)) {
            Snackbar(containerColor = PsColors.Panel2, contentColor = PsColors.Text) { Text(it.visuals.message) }
        }
    }
}
