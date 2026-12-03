package com.playerstream.app

import android.app.Application
import com.playerstream.app.driving.DrivingMonitor
import com.playerstream.app.settings.SettingsStore

/** Owns objects that must outlive activity recreation (e.g. a language switch). */
class PlayerStreamApplication : Application() {
    val settings by lazy { SettingsStore(this) }
    val drivingMonitor by lazy { DrivingMonitor(this, settings.speedThresholdKmh.toFloat()) }
}
