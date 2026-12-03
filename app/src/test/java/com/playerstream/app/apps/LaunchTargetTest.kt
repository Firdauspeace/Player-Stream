package com.playerstream.app.apps

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LaunchTargetTest {
    @Test fun googleIsInApp() =
        assertEquals(LaunchTarget.InApp, resolveLaunchTarget(StreamApp.GOOGLE) { true })

    @Test fun installedAppLaunchesPackage() =
        assertEquals(LaunchTarget.Package("com.netflix.mediaclient"), resolveLaunchTarget(StreamApp.NETFLIX) { true })

    @Test fun mapsIsGoogleMaps() =
        assertEquals(LaunchTarget.Package("com.google.android.apps.maps"), resolveLaunchTarget(StreamApp.MAPS) { true })

    @Test fun tiktokPrefersTrillThenMusically() {
        assertEquals(LaunchTarget.Package("com.ss.android.ugc.trill"), resolveLaunchTarget(StreamApp.TIKTOK) { true })
        assertEquals(
            LaunchTarget.Package("com.zhiliaoapp.musically"),
            resolveLaunchTarget(StreamApp.TIKTOK) { it == "com.zhiliaoapp.musically" },
        )
    }

    @Test fun missingAppGoesToPlayStoreWithFirstPackage() =
        assertEquals(LaunchTarget.PlayStore("com.ss.android.ugc.trill"), resolveLaunchTarget(StreamApp.TIKTOK) { false })

    @Test fun videoAppsBlockedOnlyWhileDriving() {
        listOf(StreamApp.YOUTUBE, StreamApp.NETFLIX, StreamApp.TIKTOK).forEach {
            assertFalse(canOpen(it, DriveStatus.DRIVING))
            assertTrue(canOpen(it, DriveStatus.PARKED))
            assertTrue(canOpen(it, DriveStatus.LOCATION_OFF))
        }
        listOf(StreamApp.GOOGLE, StreamApp.MAPS, StreamApp.YOUTUBE_MUSIC).forEach {
            assertTrue(canOpen(it, DriveStatus.DRIVING))
        }
    }

    @Test fun fromIdRoundTrips() = StreamApp.entries.forEach { assertEquals(it, StreamApp.fromId(it.id)) }

    @Test fun unknownIdIsNull() = assertEquals(null, StreamApp.fromId("nope"))
}
