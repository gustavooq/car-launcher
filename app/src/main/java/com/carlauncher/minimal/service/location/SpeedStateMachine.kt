package com.carlauncher.minimal.service.location

class SpeedStateMachine(
    private val moveThresholdKmh: Int = 8,
    private val stopThresholdKmh: Int = 3,
    private val stopHoldMs: Long = 5_000L,
    private val gpsLostThresholdMs: Long = 5_000L,
    private val gpsLostReturnToVehicleMs: Long = 30_000L
) {
    private var isMoving: Boolean = false
    private var hasEverHadGps: Boolean = false
    private var lastGpsFixMs: Long? = null
    private var belowStopSinceMs: Long? = null
    private var lastSpeedKmh: Int = 0

    fun onSpeedSample(rawSpeedKmh: Int, nowMs: Long): TelemetrySnapshot {
        hasEverHadGps = true
        lastGpsFixMs = nowMs
        val clamped = if (rawSpeedKmh < stopThresholdKmh) 0 else rawSpeedKmh
        lastSpeedKmh = clamped

        if (!isMoving) {
            belowStopSinceMs = null
            if (rawSpeedKmh > moveThresholdKmh) {
                isMoving = true
            }
        } else {
            if (rawSpeedKmh < stopThresholdKmh) {
                val start = belowStopSinceMs ?: nowMs.also { belowStopSinceMs = it }
                if (nowMs - start >= stopHoldMs) {
                    isMoving = false
                    belowStopSinceMs = null
                }
            } else {
                belowStopSinceMs = null
            }
        }

        return TelemetrySnapshot(
            speedKmh = clamped,
            hasGpsSignal = true,
            showVehicleImage = !isMoving,
            isGpsLostWhileMoving = false
        )
    }

    fun onTick(nowMs: Long): TelemetrySnapshot {
        val lastFix = lastGpsFixMs
        if (!hasEverHadGps || lastFix == null) {
            return TelemetrySnapshot(
                speedKmh = 0,
                hasGpsSignal = false,
                showVehicleImage = true,
                isGpsLostWhileMoving = false
            )
        }

        val elapsedSinceFix = nowMs - lastFix
        if (elapsedSinceFix <= gpsLostThresholdMs) {
            return TelemetrySnapshot(
                speedKmh = lastSpeedKmh,
                hasGpsSignal = true,
                showVehicleImage = !isMoving,
                isGpsLostWhileMoving = false
            )
        }

        // Lost GPS signal
        if (isMoving && elapsedSinceFix < gpsLostReturnToVehicleMs) {
            return TelemetrySnapshot(
                speedKmh = 0,
                hasGpsSignal = false,
                showVehicleImage = false,
                isGpsLostWhileMoving = true
            )
        }

        // Either wasn't moving or lost signal for >= 30s -> back to vehicle PNG
        isMoving = false
        belowStopSinceMs = null
        return TelemetrySnapshot(
            speedKmh = 0,
            hasGpsSignal = false,
            showVehicleImage = true,
            isGpsLostWhileMoving = false
        )
    }
}
