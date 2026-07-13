package dev.sxxxi.multiplatform.domain.bluetooth

import kotlinx.coroutines.flow.StateFlow

interface BluetoothScanRepository {
    val scanResults: StateFlow<List<BleDevice>>
    fun scan()
    fun stopScan()

    companion object {
        const val DEFAULT_SCAN_PERIOD_MILLIS: Long = 8000
    }
}