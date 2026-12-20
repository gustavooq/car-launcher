package com.carlauncher.minimal

import com.carlauncher.minimal.service.location.SpeedStateMachine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeedStateMachineTest {

    @Test
    fun initialTickWithoutGps_showsVehicleImage() {
        val sm = SpeedStateMachine()
        val snap = sm.onTick(nowMs = 1_000L)
        assertTrue(snap.showVehicleImage)
        assertFalse(snap.hasGpsSignal)
        assertFalse(snap.isGpsLostWhileMoving)
    }

    @Test
    fun hysteresis_staysVehicleUntilOver8_thenHoldsSpeedUntilBelow3For5Seconds() {
        val sm = SpeedStateMachine()

        // 5 km/h should NOT switch to moving (GPS noise)
        val noise = sm.onSpeedSample(rawSpeedKmh = 5, nowMs = 1_000L)
        assertTrue(noise.showVehicleImage)

        // 12 km/h switches to moving
        val moving = sm.onSpeedSample(rawSpeedKmh = 12, nowMs = 2_000L)
        assertFalse(moving.showVehicleImage)
        assertEquals(12, moving.speedKmh)

        // Dropping to 2 km/h for 3 seconds should stay in speedometer mode
        val stoppedBrief1 = sm.onSpeedSample(rawSpeedKmh = 2, nowMs = 3_000L)
        val stoppedBrief2 = sm.onSpeedSample(rawSpeedKmh = 0, nowMs = 6_000L)
        assertFalse(stoppedBrief1.showVehicleImage)
        assertEquals(0, stoppedBrief1.speedKmh)
        assertFalse(stoppedBrief2.showVehicleImage)

        // Reaching 5 seconds below 3 km/h returns to vehicle image
        val returned = sm.onSpeedSample(rawSpeedKmh = 0, nowMs = 8_000L)
        assertTrue(returned.showVehicleImage)
    }

    @Test
    fun gpsLostWhileMoving_showsDashedThenReturnsToVehicleAfter30s() {
        val sm = SpeedStateMachine()
        sm.onSpeedSample(rawSpeedKmh = 60, nowMs = 10_000L)

        // Within 5s: still valid
        val stillValid = sm.onTick(nowMs = 14_000L)
        assertTrue(stillValid.hasGpsSignal)
        assertFalse(stillValid.isGpsLostWhileMoving)
        assertEquals(60, stillValid.speedKmh)

        // At 16s (6s without GPS while moving): shows "-- km/h"
        val lost = sm.onTick(nowMs = 16_000L)
        assertFalse(lost.hasGpsSignal)
        assertTrue(lost.isGpsLostWhileMoving)
        assertFalse(lost.showVehicleImage)

        // At 41s (31s without GPS): returns to vehicle image
        val timeout = sm.onTick(nowMs = 41_000L)
        assertFalse(timeout.hasGpsSignal)
        assertFalse(timeout.isGpsLostWhileMoving)
        assertTrue(timeout.showVehicleImage)
    }
}
