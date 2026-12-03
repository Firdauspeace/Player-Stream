package com.playerstream.app.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import org.junit.Assert.assertEquals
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

    @Test
    @Config(qualifiers = "w1280dp-h720dp-land-xhdpi")
    fun carAddressesAreEditable() {
        // Hoisted like the real ViewModel, so each edit flows back into the field.
        var state by mutableStateOf(UiState(destination = Destination.SETTINGS, status = DriveStatus.PARKED, homeAddress = "Shah Alam"))
        compose.setContent {
            PlayerStreamTheme {
                PlayerStreamScreen(
                    state,
                    AppActions(onHomeAddress = { state = state.copy(homeAddress = it) }, onWorkAddress = { state = state.copy(workAddress = it) }),
                )
            }
        }
        compose.onNodeWithText("Shah Alam").performScrollTo().performTextReplacement("No 5, Jalan Mawar")
        compose.onNodeWithText("Work address").assertExists()
        compose.onAllNodes(hasSetTextAction())[1].performScrollTo().performTextReplacement("Menara KL")
        assertEquals("No 5, Jalan Mawar", state.homeAddress)
        assertEquals("Menara KL", state.workAddress)
        compose.onRoot().captureRoboImage("build/screens/settings-addresses.png")
    }
}
