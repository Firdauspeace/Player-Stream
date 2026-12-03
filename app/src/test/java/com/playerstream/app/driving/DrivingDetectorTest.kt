package com.playerstream.app.driving

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DrivingDetectorTest {
    private fun driving() = DrivingDetector().apply { onSpeed(30f, 0); onSpeed(30f, 5_000) }

    @Test fun startsParked() = assertFalse(DrivingDetector().isDriving)

    @Test fun drivesAfterFiveSecondsAboveThreshold() {
        val d = DrivingDetector()
        d.onSpeed(20f, 0)
        assertFalse(d.onSpeed(20f, 4_999))
        assertTrue(d.onSpeed(20f, 5_000))
    }

    @Test fun singleSpikeDoesNotDrive() {
        val d = DrivingDetector()
        d.onSpeed(15f, 0)
        d.onSpeed(0f, 1_000)
        assertFalse(d.onSpeed(15f, 6_000))
    }

    @Test fun shortStopKeepsDriving() {
        val d = driving()
        d.onSpeed(0f, 10_000)
        assertTrue(d.onSpeed(0f, 14_000))
    }

    @Test fun parksAfterFiveSecondsBelowStop() {
        val d = driving()
        d.onSpeed(2f, 10_000)
        assertFalse(d.onSpeed(2f, 15_000))
    }

    @Test fun speedBetweenStopAndStartHoldsState() {
        val d = driving()
        d.onSpeed(5f, 10_000)
        assertTrue(d.onSpeed(5f, 30_000))
    }

    @Test fun thresholdIsAdjustable() {
        val d = DrivingDetector(startKmh = 20f)
        d.onSpeed(15f, 0)
        assertFalse(d.onSpeed(15f, 6_000))
    }

    @Test fun afterResumeFirstFastReadingDrivesImmediately() {
        val d = DrivingDetector()
        d.markStale()
        assertTrue(d.onSpeed(40f, 100_000))
    }

    @Test fun afterResumeFirstStillReadingParksImmediately() {
        val d = driving()
        d.markStale()
        assertFalse(d.onSpeed(0f, 100_000))
    }

    @Test fun afterResumeMiddleSpeedKeepsStateThenNormalRulesApply() {
        val d = DrivingDetector()
        d.markStale()
        assertFalse(d.onSpeed(5f, 100_000))
        d.onSpeed(40f, 101_000)
        assertFalse(d.onSpeed(40f, 102_000))
    }
}
