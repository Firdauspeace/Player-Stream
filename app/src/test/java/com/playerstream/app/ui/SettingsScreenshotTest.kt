package com.playerstream.app.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.playerstream.app.UiState
import com.playerstream.app.apps.DriveStatus
import com.playerstream.app.ui.components.Destination
import com.playerstream.app.ui.theme.PlayerStreamTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35, 36])
class SettingsScreenshotTest {
    @get:Rule val compose = createComposeRule()

    @Test
    @Config(qualifiers = "w1280dp-h720dp-land-xhdpi")
    fun settingsEnglish() {
        compose.setContent { PlayerStreamTheme { PlayerStreamScreen(UiState(destination = Destination.SETTINGS, status = DriveStatus.PARKED)) } }
        compose.onNodeWithText("Language").assertExists()
        compose.onNodeWithText("10 km/h").assertExists()
        compose.onRoot().captureRoboImage("build/screens/settings-en.png")
    }

    @Test
    @Config(qualifiers = "ms-w1280dp-h720dp-land-xhdpi")
    fun settingsMalay() {
        compose.setContent {
            PlayerStreamTheme { PlayerStreamScreen(UiState(destination = Destination.SETTINGS, status = DriveStatus.PARKED, language = "ms")) }
        }
        compose.onNodeWithText("Bahasa").assertExists()
        compose.onNodeWithText("Tetapan").assertExists()
        compose.onRoot().captureRoboImage("build/screens/settings-ms.png")
    }
}
