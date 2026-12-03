package com.playerstream.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.playerstream.app.apps.AppOpener
import com.playerstream.app.apps.DriveStatus
import com.playerstream.app.apps.LaunchTarget
import com.playerstream.app.apps.StreamApp
import com.playerstream.app.settings.SettingsStore
import com.playerstream.app.ui.components.Destination
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

class FakeOpener : AppOpener {
    val calls = mutableListOf<Pair<StreamApp, Boolean>>()
    override fun launch(app: StreamApp, adjacent: Boolean): LaunchTarget {
        calls += app to adjacent
        return if (app == StreamApp.GOOGLE) LaunchTarget.InApp else LaunchTarget.Package(app.packages.first())
    }
}

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class MainViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val ctx: Context = ApplicationProvider.getApplicationContext()
    val opener = FakeOpener()
    val status = MutableStateFlow(DriveStatus.PARKED)
    val speed = MutableStateFlow<Int?>(null)
    val languages = mutableListOf<String>()
    val settings = SettingsStore(ctx)
    val vm by lazy { MainViewModel(settings, opener, status, speed, applyLanguage = { languages += it }) }

    @Test fun drivingBlocksVideoApp() {
        status.value = DriveStatus.DRIVING
        vm.openApp(StreamApp.NETFLIX)
        assertTrue(opener.calls.isEmpty())
        assertEquals(R.string.locked_message, vm.state.value.message)
        assertTrue(vm.state.value.recents.isEmpty())
    }

    @Test fun parkedOpensVideoAppAndRecordsRecent() {
        vm.openApp(StreamApp.NETFLIX)
        assertEquals(listOf(StreamApp.NETFLIX to false), opener.calls)
        assertEquals(StreamApp.NETFLIX, vm.state.value.recents.first())
        assertEquals(listOf(StreamApp.NETFLIX), SettingsStore(ctx).recents)
    }

    @Test fun googleOpensInApp() {
        vm.openApp(StreamApp.GOOGLE)
        assertEquals(Destination.GOOGLE, vm.state.value.destination)
        assertTrue(opener.calls.isEmpty())
    }

    @Test fun drivingStillOpensMusic() {
        status.value = DriveStatus.DRIVING
        vm.openApp(StreamApp.YOUTUBE_MUSIC)
        assertEquals(listOf(StreamApp.YOUTUBE_MUSIC to false), opener.calls)
    }

    @Test fun statusAndSpeedFlowIntoState() {
        status.value = DriveStatus.DRIVING
        speed.value = 62
        assertEquals(DriveStatus.DRIVING, vm.state.value.status)
        assertEquals(62, vm.state.value.speedKmh)
    }

    @Test fun consumeMessageClearsIt() {
        status.value = DriveStatus.DRIVING
        vm.openApp(StreamApp.TIKTOK)
        vm.consumeMessage()
        assertNull(vm.state.value.message)
    }

    @Test fun navigateChangesDestination() {
        vm.navigate(Destination.SETTINGS)
        assertEquals(Destination.SETTINGS, vm.state.value.destination)
    }

    @Test fun selectSingleChangesTab() {
        assertEquals(StreamApp.YOUTUBE, vm.state.value.selectedSingle)
        vm.selectSingle(StreamApp.TIKTOK)
        assertEquals(StreamApp.TIKTOK, vm.state.value.selectedSingle)
    }
}
