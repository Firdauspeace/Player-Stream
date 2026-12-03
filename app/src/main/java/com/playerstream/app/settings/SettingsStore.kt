package com.playerstream.app.settings

import android.content.Context
import androidx.core.content.edit
import com.playerstream.app.apps.StreamApp

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("player_stream", Context.MODE_PRIVATE)

    var splitLeft: StreamApp
        get() = StreamApp.fromId(prefs.getString(KEY_LEFT, null) ?: "") ?: StreamApp.MAPS
        set(value) = prefs.edit { putString(KEY_LEFT, value.id) }

    var splitRight: StreamApp
        get() = StreamApp.fromId(prefs.getString(KEY_RIGHT, null) ?: "") ?: StreamApp.YOUTUBE
        set(value) = prefs.edit { putString(KEY_RIGHT, value.id) }

    var speedThresholdKmh: Int
        get() = prefs.getInt(KEY_SPEED, 10)
        set(value) = prefs.edit { putInt(KEY_SPEED, value) }

    var recents: List<StreamApp>
        get() = (prefs.getString(KEY_RECENTS, "") ?: "").split(',').mapNotNull { StreamApp.fromId(it) }
        set(value) = prefs.edit { putString(KEY_RECENTS, value.joinToString(",") { it.id }) }

    var homeAddress: String
        get() = prefs.getString(KEY_HOME, "") ?: ""
        set(value) = prefs.edit { putString(KEY_HOME, value) }

    var workAddress: String
        get() = prefs.getString(KEY_WORK, "") ?: ""
        set(value) = prefs.edit { putString(KEY_WORK, value) }

    private companion object {
        const val KEY_LEFT = "split_left"
        const val KEY_RIGHT = "split_right"
        const val KEY_SPEED = "speed_threshold"
        const val KEY_RECENTS = "recents"
        const val KEY_HOME = "home_address"
        const val KEY_WORK = "work_address"
    }
}
