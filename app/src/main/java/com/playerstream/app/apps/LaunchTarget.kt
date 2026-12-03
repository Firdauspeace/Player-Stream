package com.playerstream.app.apps

enum class DriveStatus { PARKED, DRIVING, LOCATION_OFF }

sealed interface LaunchTarget {
    data object InApp : LaunchTarget
    data class Package(val pkg: String) : LaunchTarget
    data class PlayStore(val pkg: String) : LaunchTarget
}

fun resolveLaunchTarget(app: StreamApp, isInstalled: (String) -> Boolean): LaunchTarget {
    if (app.packages.isEmpty()) return LaunchTarget.InApp
    val installed = app.packages.firstOrNull(isInstalled)
    return if (installed != null) LaunchTarget.Package(installed) else LaunchTarget.PlayStore(app.packages.first())
}

fun canOpen(app: StreamApp, status: DriveStatus): Boolean = !(app.isVideo && status == DriveStatus.DRIVING)
