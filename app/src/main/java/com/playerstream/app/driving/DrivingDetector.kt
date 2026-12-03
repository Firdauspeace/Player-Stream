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

    fun onSpeed(kmh: Float, atMs: Long): Boolean {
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
