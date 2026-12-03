package com.playerstream.app.settings

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.playerstream.app.apps.StreamApp
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35, 36])
class SettingsStoreTest {
    private val ctx: Context = ApplicationProvider.getApplicationContext()

    @Test fun defaultsMatchSpec() {
        val s = SettingsStore(ctx)
        assertEquals(StreamApp.MAPS, s.splitLeft)
        assertEquals(StreamApp.YOUTUBE, s.splitRight)
        assertEquals(10, s.speedThresholdKmh)
        assertEquals(emptyList<StreamApp>(), s.recents)
        assertEquals("", s.homeAddress)
        assertEquals("", s.workAddress)
    }

    @Test fun addressesRoundTrip() {
        val s = SettingsStore(ctx)
        s.homeAddress = "No 5, Jalan Mawar"
        s.workAddress = "Menara KL"
        assertEquals("No 5, Jalan Mawar", SettingsStore(ctx).homeAddress)
        assertEquals("Menara KL", SettingsStore(ctx).workAddress)
    }

    @Test fun recentsRoundTripAndDropUnknownIds() {
        val s = SettingsStore(ctx)
        s.recents = listOf(StreamApp.NETFLIX, StreamApp.MAPS)
        assertEquals(listOf(StreamApp.NETFLIX, StreamApp.MAPS), SettingsStore(ctx).recents)
        ctx.getSharedPreferences("player_stream", Context.MODE_PRIVATE).edit().putString("recents", "bogus,maps").commit()
        assertEquals(listOf(StreamApp.MAPS), SettingsStore(ctx).recents)
    }
}
