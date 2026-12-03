package com.playerstream.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.playerstream.app.apps.DriveStatus
import com.playerstream.app.apps.StreamApp
import com.playerstream.app.ui.components.AppTabs
import com.playerstream.app.ui.components.AppTile
import com.playerstream.app.ui.components.Destination
import com.playerstream.app.ui.components.Rail
import com.playerstream.app.ui.components.TopBar
import com.playerstream.app.ui.theme.PlayerStreamTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1280dp-h720dp-land-xhdpi", sdk = [35, 36])
class ComponentsScreenshotTest {
    @get:Rule val compose = createComposeRule()

    @Test fun componentsRender() {
        compose.setContent {
            PlayerStreamTheme {
                Row(Modifier.fillMaxSize()) {
                    Rail(current = Destination.HOME, onSelect = {})
                    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        TopBar(status = DriveStatus.PARKED, speedKmh = null)
                        TopBar(status = DriveStatus.DRIVING, speedKmh = 62)
                        AppTabs(selected = StreamApp.YOUTUBE, onSelect = {})
                        StreamApp.entries.chunked(3).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                row.forEach { app ->
                                    AppTile(
                                        app = app,
                                        locked = app == StreamApp.YOUTUBE,
                                        focused = app == StreamApp.GOOGLE,
                                        onClick = {},
                                        modifier = Modifier.width(340.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        compose.onNodeWithText("Driving · 62 km/h").assertExists()
        compose.onNodeWithText("When parked").assertExists()
        compose.onRoot().captureRoboImage("build/screens/components.png")
    }
}
