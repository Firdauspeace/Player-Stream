package com.playerstream.app.apps

fun interface AppOpener {
    fun launch(app: StreamApp, adjacent: Boolean): LaunchTarget
}
