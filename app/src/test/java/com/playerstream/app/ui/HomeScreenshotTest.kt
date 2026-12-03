package com.playerstream.app.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.playerstream.app.UiState
import com.playerstream.app.apps.DriveStatus
import com.playerstream.app.apps.StreamApp
import com.playerstream.app.ui.theme.PlayerStreamTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1280dp-h720dp-land-xhdpi", sdk = [35, 36])
class HomeScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private val recents = listOf(StreamApp.NETFLIX, StreamApp.YOUTUBE, StreamApp.TIKTOK)

    @Test fun homeParked() {
        compose.setContent { PlayerStreamTheme { PlayerStreamScreen(UiState(status = DriveStatus.PARKED, recents = recents)) } }
        compose.onNodeWithText("Recently opened").assertExists()
        compose.onAllNodesWithText("When parked").assertCountEquals(0)
        compose.onRoot().captureRoboImage("build/screens/home-parked.png")
    }

    @Test fun homeDriving() {
        compose.setContent {
            PlayerStreamTheme { PlayerStreamScreen(UiState(status = DriveStatus.DRIVING, speedKmh = 62, recents = recents)) }
        }
        compose.onAllNodesWithText("When parked").assertCountEquals(6) // 3 tiles + 3 locked recents
        compose.onRoot().captureRoboImage("build/screens/home-driving.png")
    }

    @Test fun homeEmptyRecents() {
        compose.setContent { PlayerStreamTheme { PlayerStreamScreen(UiState(status = DriveStatus.LOCATION_OFF)) } }
        compose.onNodeWithText("Apps you open will show here").assertExists()
        compose.onNodeWithText("Location off").assertExists()
    }
}
