package com.playerstream.app.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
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

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1280dp-h720dp-land-xhdpi", sdk = [35, 36])
class SingleScreenshotTest {
    @get:Rule val compose = createComposeRule()

    @Test fun singleParked() {
        compose.setContent {
            PlayerStreamTheme {
                PlayerStreamScreen(UiState(destination = Destination.SINGLE, status = DriveStatus.PARKED, selectedSingle = StreamApp.YOUTUBE))
            }
        }
        compose.onNodeWithText("Open YouTube").assertExists()
        compose.onRoot().captureRoboImage("build/screens/single-parked.png")
    }

    @Test fun singleDriving() {
        compose.setContent {
            PlayerStreamTheme {
                PlayerStreamScreen(
                    UiState(destination = Destination.SINGLE, status = DriveStatus.DRIVING, speedKmh = 62, selectedSingle = StreamApp.YOUTUBE),
                )
            }
        }
        compose.onNodeWithText("Video apps open when the car stops.").assertExists()
        compose.onNodeWithText("Open YouTube").assertDoesNotExist()
        compose.onRoot().captureRoboImage("build/screens/single-driving.png")
    }

    @Test fun googleDestinationShowsBackAndWeb() {
        compose.setContent {
            PlayerStreamTheme { PlayerStreamScreen(UiState(destination = Destination.GOOGLE, status = DriveStatus.PARKED)) }
        }
        compose.onNodeWithText("Back").assertExists()
        compose.onRoot().captureRoboImage("build/screens/google.png")
    }
}
