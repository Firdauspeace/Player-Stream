package com.playerstream.app.driving

/**
 * Turns a stream of speed readings into a parked/driving decision.
 * A state change needs the opposite condition to hold continuously for [holdMs].
 */
class DrivingDetector(
    var startKmh: Float = 10f,
    val stopKmh: Float = 3f,
    val holdMs: Long = 5_000,
) {
    var isDriving: Boolean = false
        private set

    private var candidateSince: Long? = null

    private var stale = false

    /**
     * Call when readings stopped for a while (app was in the background). The next reading then decides
     * the state at once, so returning to the app while moving locks video apps on the first GPS fix.
     */
    fun markStale() {
        stale = true
        candidateSince = null
    }

    fun onSpeed(kmh: Float, atMs: Long): Boolean {
        if (stale) {
            stale = false
            if (kmh > startKmh) isDriving = true else if (kmh < stopKmh) isDriving = false
            return isDriving
        }
        val wantsChange = if (isDriving) kmh < stopKmh else kmh > startKmh
        if (!wantsChange) {
            candidateSince = null
            return isDriving
        }
        val since = candidateSince ?: atMs.also { candidateSince = it }
        if (atMs - since >= holdMs) {
            isDriving = !isDriving
            candidateSince = null
        }
        return isDriving
    }
}
