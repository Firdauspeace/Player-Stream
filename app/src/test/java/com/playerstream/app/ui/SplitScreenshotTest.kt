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
@Config(qualifiers = "w1280dp-h720dp-land-xhdpi", sdk = [35, 36])
class SplitScreenshotTest {
    @get:Rule val compose = createComposeRule()

    @Test fun splitParked() {
        compose.setContent { PlayerStreamTheme { PlayerStreamScreen(UiState(destination = Destination.SPLIT, status = DriveStatus.PARKED)) } }
        compose.onNodeWithText("Start split screen").assertExists()
        compose.onNodeWithText("LEFT").assertExists() // label is shown uppercase
        compose.onRoot().captureRoboImage("build/screens/split.png")
    }

    @Test fun splitDrivingShowsLockOnVideoSide() {
        compose.setContent {
            PlayerStreamTheme { PlayerStreamScreen(UiState(destination = Destination.SPLIT, status = DriveStatus.DRIVING, speedKmh = 62)) }
        }
        compose.onNodeWithText("When parked").assertExists()
        compose.onRoot().captureRoboImage("build/screens/split-driving.png")
    }
}
