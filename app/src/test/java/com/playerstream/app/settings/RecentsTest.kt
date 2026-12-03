package com.playerstream.app.settings

import com.playerstream.app.apps.StreamApp
import com.playerstream.app.apps.StreamApp.MAPS
import com.playerstream.app.apps.StreamApp.NETFLIX
import com.playerstream.app.apps.StreamApp.TIKTOK
import com.playerstream.app.apps.StreamApp.YOUTUBE
import org.junit.Assert.assertEquals
import org.junit.Test

class RecentsTest {
    @Test fun newestFirstDedupedCappedAtThree() {
        var r = emptyList<StreamApp>()
        listOf(MAPS, YOUTUBE, NETFLIX, MAPS, TIKTOK).forEach { r = pushRecent(r, it) }
        assertEquals(listOf(TIKTOK, MAPS, NETFLIX), r)
    }
}
