package com.playerstream.app.driving

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.playerstream.app.apps.DriveStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

/** Feeds GPS speed into a [DrivingDetector] and publishes the resulting [DriveStatus]. */
class DrivingMonitor(context: Context, thresholdKmh: Float) {
    private val appContext = context.applicationContext
    private val locationManager = appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private val detector = DrivingDetector(startKmh = thresholdKmh)

    private val _status = MutableStateFlow(DriveStatus.LOCATION_OFF)
    val status: StateFlow<DriveStatus> = _status.asStateFlow()

    private val _speedKmh = MutableStateFlow<Int?>(null)
    val speedKmh: StateFlow<Int?> = _speedKmh.asStateFlow()

    private var listening = false

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) = onLocation(location)
        override fun onProviderEnabled(provider: String) {
            if (_status.value == DriveStatus.LOCATION_OFF) _status.value = currentStatus()
        }
        override fun onProviderDisabled(provider: String) {
            _status.value = DriveStatus.LOCATION_OFF
            _speedKmh.value = null
        }
    }

    private var everStarted = false

    private fun currentStatus() = if (detector.isDriving) DriveStatus.DRIVING else DriveStatus.PARKED

    fun setThreshold(kmh: Float) {
        detector.startKmh = kmh
    }

    @SuppressLint("MissingPermission")
    fun start() {
        if (listening) return
        if (!hasPermission()) {
            _status.value = DriveStatus.LOCATION_OFF
            _speedKmh.value = null
            return
        }
        if (everStarted) detector.markStale()
        everStarted = true
        _status.value = if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) currentStatus() else DriveStatus.LOCATION_OFF
        try {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1_000L, 0f, listener, Looper.getMainLooper())
            listening = true
        } catch (_: IllegalArgumentException) {
            _status.value = DriveStatus.LOCATION_OFF
        } catch (_: SecurityException) {
            _status.value = DriveStatus.LOCATION_OFF
        }
    }

    fun stop() {
        if (!listening) return
        locationManager.removeUpdates(listener)
        listening = false
    }

    private fun onLocation(location: Location) {
        if (!location.hasSpeed()) return
        val kmh = location.speed * 3.6f
        _speedKmh.value = kmh.roundToInt()
        detector.onSpeed(kmh, SystemClock.elapsedRealtime())
        _status.value = currentStatus()
    }

    private fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
}
