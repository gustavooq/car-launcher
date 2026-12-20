package com.carlauncher.minimal.service.location

import kotlinx.coroutines.flow.StateFlow

data class TelemetrySnapshot(
    val speedKmh: Int = 0,
    val hasGpsSignal: Boolean = false,
    val showVehicleImage: Boolean = true,
    val isGpsLostWhileMoving: Boolean = false
)

interface TelemetrySource {
    val telemetry: StateFlow<TelemetrySnapshot>
    fun start()
    fun stop()
}
