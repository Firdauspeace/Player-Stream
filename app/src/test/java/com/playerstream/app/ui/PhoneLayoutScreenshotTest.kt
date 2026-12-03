package com.playerstream.app.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.playerstream.app.UiState
import com.playerstream.app.apps.DriveStatus
import com.playerstream.app.apps.StreamApp
import com.playerstream.app.ui.components.Destination
import com.playerstream.app.ui.theme.PlayerStreamTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Typical 20:9 phone in landscape (2400x1080 at 420 dpi = 914x411 dp). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w914dp-h411dp-land-420dpi")
class PhoneLayoutScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private fun shot(name: String, state: UiState) {
        compose.setContent { PlayerStreamTheme { PlayerStreamScreen(state) } }
        compose.onRoot().captureRoboImage("build/screens/phone-$name.png")
    }

    @Test fun home() = shot("home", UiState(status = DriveStatus.PARKED, recents = listOf(StreamApp.MAPS, StreamApp.YOUTUBE)))
    @Test fun homeDriving() = shot("home-driving", UiState(status = DriveStatus.DRIVING, speedKmh = 42))
    @Test fun single() = shot("single", UiState(destination = Destination.SINGLE, status = DriveStatus.PARKED))
    @Test fun split() = shot("split", UiState(destination = Destination.SPLIT, status = DriveStatus.PARKED))
    @Test fun settings() = shot("settings", UiState(destination = Destination.SETTINGS, status = DriveStatus.PARKED))
}

/** Narrow phone with "Display size: large" and font 130%, the worst case seen on a real phone. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w740dp-h340dp-land-xxhdpi", fontScale = 1.3f)
class NarrowPhoneLayoutScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private fun shot(name: String, state: UiState) {
        compose.setContent { PlayerStreamTheme { PlayerStreamScreen(state) } }
        compose.onRoot().captureRoboImage("build/screens/narrow-$name.png")
    }

    @Test fun home() = shot("home", UiState(status = DriveStatus.PARKED, recents = listOf(StreamApp.MAPS, StreamApp.YOUTUBE_MUSIC)))
    @Test fun homeDriving() = shot("home-driving", UiState(status = DriveStatus.DRIVING, speedKmh = 42))
    @Test fun single() = shot("single", UiState(destination = Destination.SINGLE, status = DriveStatus.PARKED))
    @Test fun split() = shot("split", UiState(destination = Destination.SPLIT, status = DriveStatus.PARKED))
    @Test fun settings() = shot("settings", UiState(destination = Destination.SETTINGS, status = DriveStatus.PARKED, language = "ms"))
}
