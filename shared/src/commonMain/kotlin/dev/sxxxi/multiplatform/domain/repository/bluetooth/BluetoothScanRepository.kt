package dev.sxxxi.multiplatform.domain.repository.bluetooth

import dev.sxxxi.multiplatform.domain.model.bluetooth.BleDevice
import kotlinx.coroutines.flow.StateFlow

interface BluetoothScanRepository {
    val scanResults: StateFlow<List<BleDevice>>
    val isScanning: StateFlow<Boolean>
    fun startScan()
    fun stopScan()

    companion object {
        const val TAG = "BluetoothScanRepository"
        const val DEFAULT_SCAN_PERIOD_MILLIS: Long = 8000
    }
}