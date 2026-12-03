package com.playerstream.app.apps

/** The two apps shown side by side. Picking the app already on the other side swaps them, so both sides never match. */
data class SplitPair(val left: StreamApp, val right: StreamApp) {
    fun withLeft(app: StreamApp): SplitPair = if (app == right) SplitPair(right, left) else copy(left = app)
    fun withRight(app: StreamApp): SplitPair = if (app == left) SplitPair(right, left) else copy(right = app)
}
