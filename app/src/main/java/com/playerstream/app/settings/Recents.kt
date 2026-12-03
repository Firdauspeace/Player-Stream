package com.playerstream.app.settings

import com.playerstream.app.apps.StreamApp

fun pushRecent(current: List<StreamApp>, opened: StreamApp, max: Int = 3): List<StreamApp> =
    (listOf(opened) + current.filter { it != opened }).take(max)
