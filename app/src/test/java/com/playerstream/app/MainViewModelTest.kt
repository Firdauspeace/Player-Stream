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
@Config(sdk = [35, 36])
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

    @Test fun splitWithVideoWhileDrivingIsBlocked() {
        status.value = DriveStatus.DRIVING
        vm.startSplit()
        assertTrue(opener.calls.isEmpty())
        assertEquals(R.string.locked_message, vm.state.value.message)
    }

    @Test fun splitLaunchesLeftAdjacentThenRight() {
        status.value = DriveStatus.DRIVING
        vm.setSplitRight(StreamApp.YOUTUBE_MUSIC)
        vm.startSplit()
        assertEquals(listOf(StreamApp.MAPS to true), opener.calls)
        main.dispatcher.scheduler.advanceTimeBy(601)
        assertEquals(listOf(StreamApp.MAPS to true, StreamApp.YOUTUBE_MUSIC to false), opener.calls)
        assertEquals(listOf(StreamApp.YOUTUBE_MUSIC, StreamApp.MAPS), vm.state.value.recents)
    }

    @Test fun splitWithGoogleKeepsPlayerStreamAsGoogleSide() {
        vm.setSplitLeft(StreamApp.GOOGLE)
        vm.startSplit()
        main.dispatcher.scheduler.advanceTimeBy(601)
        assertEquals(listOf(StreamApp.YOUTUBE to true), opener.calls)
        assertEquals(Destination.GOOGLE, vm.state.value.destination)
    }

    @Test fun choosingOtherSidesAppSwapsAndPersists() {
        vm.setSplitLeft(StreamApp.YOUTUBE)
        assertEquals(StreamApp.YOUTUBE, vm.state.value.splitLeft)
        assertEquals(StreamApp.MAPS, vm.state.value.splitRight)
        assertEquals(StreamApp.YOUTUBE, SettingsStore(ctx).splitLeft)
        assertEquals(StreamApp.MAPS, SettingsStore(ctx).splitRight)
    }

    @Test fun setLanguageAppliesAndUpdatesState() {
        vm.setLanguage("ms")
        assertEquals(listOf("ms"), languages)
        assertEquals("ms", vm.state.value.language)
    }

    @Test fun setSpeedThresholdPersistsAllowedValues() {
        vm.setSpeedThreshold(15)
        assertEquals(15, vm.state.value.speedThresholdKmh)
        assertEquals(15, SettingsStore(ctx).speedThresholdKmh)
    }

    @Test fun setSpeedThresholdIgnoresOtherValues() {
        vm.setSpeedThreshold(7)
        assertEquals(10, vm.state.value.speedThresholdKmh)
        assertEquals(10, SettingsStore(ctx).speedThresholdKmh)
    }

    @Test fun speedThresholdChangeIsForwarded() {
        val forwarded = mutableListOf<Int>()
        val v = MainViewModel(settings, opener, status, speed, applyLanguage = {}, onThresholdChanged = { forwarded += it })
        v.setSpeedThreshold(20)
        assertEquals(listOf(20), forwarded)
    }

    @Test fun addressesLoadFromSettingsAndPersistOnEdit() {
        settings.homeAddress = "Shah Alam"
        assertEquals("Shah Alam", vm.state.value.homeAddress)
        vm.setHomeAddress("No 5, Jalan Mawar")
        vm.setWorkAddress("Menara KL")
        assertEquals("No 5, Jalan Mawar", settings.homeAddress)
        assertEquals("Menara KL", settings.workAddress)
        assertEquals("Menara KL", vm.state.value.workAddress)
    }
}
