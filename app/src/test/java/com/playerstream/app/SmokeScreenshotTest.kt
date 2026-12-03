package com.playerstream.app

import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.playerstream.app.ui.theme.PlayerStreamTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1280dp-h720dp-land-xhdpi", sdk = [35, 36])
class SmokeScreenshotTest {
    @get:Rule val compose = createComposeRule()

    @Test fun themeRendersTitle() {
        compose.setContent { PlayerStreamTheme { Text("Player Stream") } }
        compose.onNodeWithText("Player Stream").assertExists()
        compose.onRoot().captureRoboImage("build/screens/smoke.png")
    }
}
