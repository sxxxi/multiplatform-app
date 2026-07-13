package dev.sxxxi.multiplatform.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.util.Log
import androidx.annotation.RequiresPermission
import dev.sxxxi.multiplatform.domain.bluetooth.BleDevice
import dev.sxxxi.multiplatform.domain.bluetooth.BluetoothScanRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.Uuid

class BluetoothScanRepositoryImpl(
    bluetoothManager: BluetoothManager,
    private val scannerScope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) : BluetoothScanRepository {
    private val bluetoothAdapter = bluetoothManager.adapter
    private val leScanner = bluetoothAdapter?.bluetoothLeScanner
    private val devices = MutableStateFlow<Set<BluetoothDevice>>(setOf())
    @SuppressLint("MissingPermission")
    override val scanResults: StateFlow<List<BleDevice>> = devices
        .map { nativeList ->
            nativeList.map { bluetoothDevice ->
                BleDevice(
                    id = bluetoothDevice.address,
                    name = bluetoothDevice.name
                )
            }
        }
        .stateIn(
            scope = scannerScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    private var scanTimer: Job? = null;
    private val scanCallback = object : ScanCallback() {
        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onScanResult(callbackType: Int, result: ScanResult?) {
            super.onScanResult(callbackType, result)

            result?.let { result ->
                devices.update {
                    it + result.device
                }
            }
        }
    }

    companion object {
        const val TAG = "BluetoothDeviceScanServiceImpl"
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    override fun scan() {
        val  p = if (bluetoothAdapter == null) "BLE not available" else "BLE available"
        Log.d(TAG, p)
        if (isScanning()) {
            clearResults()
            stopScan()
        }

        leScanner?.let  { leScanner ->
            leScanner.startScan(scanCallback)
            startTimer(BluetoothScanRepository.DEFAULT_SCAN_PERIOD_MILLIS.milliseconds)
        } ?: {
            Log.e(TAG, "BLE scanner not available")
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    override fun stopScan() {
        leScanner?.let  { leScanner ->
            leScanner.stopScan(scanCallback)
            stopTimer()
        } ?: {
            Log.e(TAG, "BLE scanner not available")
        }
    }

    private fun isScanning() = scanTimer != null

    private fun clearResults() {
        devices.value = setOf()
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    private fun startTimer(duration: Duration) {
        scanTimer = scannerScope.launch {
            delay(duration)
            stopScan()
        }
    }

    private fun stopTimer() {
        scanTimer?.cancel()
        scanTimer = null
    }

    private fun macToUuid(macAddress: String): Uuid {
        val cleanMac = macAddress.replace(":", "").lowercase()
        val paddedUuidString = "00000000-0000-0000-0000-$cleanMac"
        return Uuid.parse(paddedUuidString)
    }
}
