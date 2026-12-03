package com.playerstream.app

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.playerstream.app.apps.AppOpener
import com.playerstream.app.apps.DriveStatus
import com.playerstream.app.apps.StreamApp
import com.playerstream.app.apps.canOpen
import com.playerstream.app.settings.LanguageManager
import com.playerstream.app.settings.SettingsStore
import com.playerstream.app.settings.pushRecent
import com.playerstream.app.ui.components.Destination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class UiState(
    val destination: Destination = Destination.HOME,
    val status: DriveStatus = DriveStatus.LOCATION_OFF,
    val speedKmh: Int? = null,
    val recents: List<StreamApp> = emptyList(),
    val splitLeft: StreamApp = StreamApp.MAPS,
    val splitRight: StreamApp = StreamApp.YOUTUBE,
    val speedThresholdKmh: Int = 10,
    val language: String = LanguageManager.EN,
    val selectedSingle: StreamApp = StreamApp.YOUTUBE,
    @StringRes val message: Int? = null,
)

class MainViewModel(
    private val settings: SettingsStore,
    private val launcher: AppOpener,
    private val status: StateFlow<DriveStatus>,
    speed: StateFlow<Int?>,
    private val applyLanguage: (String) -> Unit = LanguageManager::apply,
    initialLanguage: String = LanguageManager.EN,
) : ViewModel() {

    private val local = MutableStateFlow(
        UiState(
            recents = settings.recents,
            splitLeft = settings.splitLeft,
            splitRight = settings.splitRight,
            speedThresholdKmh = settings.speedThresholdKmh,
            language = initialLanguage,
        ),
    )

    val state: StateFlow<UiState> = combine(local, status, speed) { s, st, sp -> s.copy(status = st, speedKmh = sp) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, local.value.copy(status = status.value, speedKmh = speed.value))

    fun navigate(destination: Destination) = local.update { it.copy(destination = destination) }

    fun openApp(app: StreamApp) {
        if (!canOpen(app, status.value)) {
            showMessage(R.string.locked_message)
            return
        }
        rememberOpened(app)
        if (app == StreamApp.GOOGLE) navigate(Destination.GOOGLE) else launcher.launch(app, false)
    }

    /** Picks a tab. Leaving the Google page for another app's tab moves to the Single screen. */
    fun selectSingle(app: StreamApp) = local.update {
        val dest = if (it.destination == Destination.GOOGLE && app != StreamApp.GOOGLE) Destination.SINGLE else it.destination
        it.copy(selectedSingle = app, destination = dest)
    }

    fun showMessage(@StringRes message: Int) = local.update { it.copy(message = message) }

    fun consumeMessage() = local.update { it.copy(message = null) }

    private fun rememberOpened(app: StreamApp) {
        val recents = pushRecent(local.value.recents, app)
        settings.recents = recents
        local.update { it.copy(recents = recents) }
    }
}
