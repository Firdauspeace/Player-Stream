package com.playerstream.app

import android.Manifest
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.playerstream.app.apps.AppLauncher
import com.playerstream.app.apps.DriveStatus
import com.playerstream.app.settings.LanguageManager
import com.playerstream.app.ui.PlayerStreamApp
import com.playerstream.app.ui.theme.PlayerStreamTheme

class MainActivity : AppCompatActivity() {

    private val app get() = application as PlayerStreamApplication

    private val viewModel: MainViewModel by viewModels {
        viewModelFactory {
            initializer {
                val a = application as PlayerStreamApplication
                MainViewModel(
                    settings = a.settings,
                    launcher = AppLauncher(a),
                    status = a.drivingMonitor.status,
                    speed = a.drivingMonitor.speedKmh,
                    initialLanguage = LanguageManager.current(),
                    onThresholdChanged = { a.drivingMonitor.setThreshold(it.toFloat()) },
                )
            }
        }
    }

    private val locationPermission = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        app.drivingMonitor.stop()
        app.drivingMonitor.start()
        if (app.drivingMonitor.status.value == DriveStatus.LOCATION_OFF) viewModel.showMessage(R.string.location_rationale)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent { PlayerStreamTheme { PlayerStreamApp(viewModel) } }
        if (savedInstanceState == null) {
            locationPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    override fun onStart() {
        super.onStart()
        app.drivingMonitor.start()
    }

    override fun onStop() {
        super.onStop()
        app.drivingMonitor.stop()
    }
}
