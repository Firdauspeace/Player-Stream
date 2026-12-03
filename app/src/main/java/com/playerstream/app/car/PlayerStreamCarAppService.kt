package com.playerstream.app.car

import android.content.Intent
import android.content.pm.ApplicationInfo
import androidx.car.app.CarAppService
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.validation.HostValidator
import com.playerstream.app.PlayerStreamApplication

/** Entry point Android Auto binds to. Its presence in the manifest is what puts Player Stream in the car launcher. */
class PlayerStreamCarAppService : CarAppService() {
    override fun createHostValidator(): HostValidator =
        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) {
            HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
        } else {
            HostValidator.Builder(applicationContext).addAllowedHosts(androidx.car.app.R.array.hosts_allowlist_sample).build()
        }

    override fun onCreateSession(): Session = object : Session() {
        override fun onCreateScreen(intent: Intent): Screen {
            val settings = (application as PlayerStreamApplication).settings
            return HomeCarScreen(carContext) { SavedAddresses(settings.homeAddress, settings.workAddress) }
        }
    }
}
