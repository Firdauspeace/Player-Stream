package com.playerstream.app.driving

import android.Manifest
import android.app.Application
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.playerstream.app.apps.DriveStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35, 36])
class DrivingMonitorTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val lm = app.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private fun fix(speedMs: Float?) = Location(LocationManager.GPS_PROVIDER).apply {
        latitude = 3.1; longitude = 101.6; time = System.currentTimeMillis()
        elapsedRealtimeNanos = android.os.SystemClock.elapsedRealtimeNanos()
        if (speedMs != null) speed = speedMs
    }

    private fun deliver(location: Location) {
        shadowOf(lm).simulateLocation(location)
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test fun withoutPermissionStatusIsLocationOff() {
        val m = DrivingMonitor(app, 10f).apply { start() }
        assertEquals(DriveStatus.LOCATION_OFF, m.status.value)
        assertNull(m.speedKmh.value)
    }

    @Test fun withPermissionAndStillFixStatusIsParked() {
        shadowOf(app).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        shadowOf(lm).setProviderEnabled(LocationManager.GPS_PROVIDER, true)
        val m = DrivingMonitor(app, 10f).apply { start() }
        deliver(fix(0f))
        assertEquals(DriveStatus.PARKED, m.status.value)
        assertEquals(0, m.speedKmh.value)
    }

    @Test fun fixWithoutSpeedIsIgnored() {
        shadowOf(app).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        shadowOf(lm).setProviderEnabled(LocationManager.GPS_PROVIDER, true)
        val m = DrivingMonitor(app, 10f).apply { start() }
        deliver(fix(null))
        assertNull(m.speedKmh.value)
    }

    @Test fun speedIsReportedInKmh() {
        shadowOf(app).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        shadowOf(lm).setProviderEnabled(LocationManager.GPS_PROVIDER, true)
        val m = DrivingMonitor(app, 10f).apply { start() }
        deliver(fix(20f))
        assertEquals(72, m.speedKmh.value)
    }

    @Test fun gpsSwitchedOffShowsLocationOff() {
        shadowOf(app).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        shadowOf(lm).setProviderEnabled(LocationManager.GPS_PROVIDER, false)
        val m = DrivingMonitor(app, 10f).apply { start() }
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(DriveStatus.LOCATION_OFF, m.status.value)
    }

    @Test fun gpsSwitchedOnLaterLeavesLocationOff() {
        shadowOf(app).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        shadowOf(lm).setProviderEnabled(LocationManager.GPS_PROVIDER, false)
        val m = DrivingMonitor(app, 10f).apply { start() }
        shadowOf(lm).setProviderEnabled(LocationManager.GPS_PROVIDER, true)
        shadowOf(Looper.getMainLooper()).idle()
        deliver(fix(0f))
        assertEquals(DriveStatus.PARKED, m.status.value)
    }

    @Test fun returningWhileMovingLocksOnFirstFix() {
        shadowOf(app).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        shadowOf(lm).setProviderEnabled(LocationManager.GPS_PROVIDER, true)
        val m = DrivingMonitor(app, 10f).apply { start() }
        deliver(fix(0f))
        m.stop()
        m.start()
        deliver(fix(20f))
        assertEquals(DriveStatus.DRIVING, m.status.value)
    }
}
