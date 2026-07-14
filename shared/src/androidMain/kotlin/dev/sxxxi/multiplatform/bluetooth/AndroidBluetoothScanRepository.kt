package dev.sxxxi.multiplatform.bluetooth

import android.Manifest
import android.bluetooth.BluetoothManager
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.util.Log
import androidx.annotation.RequiresPermission
import dev.sxxxi.multiplatform.domain.model.bluetooth.BleDevice
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothScanRepository
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothScanRepository.Companion.TAG
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class AndroidBluetoothScanRepository(
    bluetoothManager: BluetoothManager,
    private val scannerScope: CoroutineScope = CoroutineScope(Dispatchers.Main.immediate)
) : BluetoothScanRepository {

    private val leScanner = bluetoothManager.adapter?.bluetoothLeScanner
    private var activeScanJob: Job? = null

    private val _scanResults = MutableStateFlow<List<BleDevice>>(emptyList())
    override val scanResults: StateFlow<List<BleDevice>> = _scanResults.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    override val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    @RequiresPermission(allOf = [Manifest.permission.BLUETOOTH_SCAN])
    override fun startScan() {
        stopScan()
        _scanResults.value = emptyList()
        _isScanning.value = true

        val scanner = leScanner ?: run {
            Log.e(TAG, "BLE scanner not available")
            _isScanning.value = false
            return
        }

        activeScanJob = scannerScope.launch {
            try {
                scanColdFlow(scanner).collect { devices ->
                    _scanResults.value = devices
                }
            } finally {
                _isScanning.value = false
            }
        }
    }

    override fun stopScan() {
        activeScanJob?.cancel()
        activeScanJob = null
        _isScanning.value = false
    }

    @RequiresPermission(allOf = [Manifest.permission.BLUETOOTH_SCAN])
    private fun scanColdFlow(scanner: BluetoothLeScanner): Flow<List<BleDevice>> = callbackFlow {
        val discoveredDevices = mutableSetOf<BleDevice>()
        val scanCallback = object : ScanCallback() {
            @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
            override fun onScanResult(callbackType: Int, result: ScanResult?) {
                val device = result?.device ?: return
                val deviceName = try { device.name } catch (_: SecurityException) { null }

                val bleDevice = BleDevice(id = device.address, name = deviceName ?: "Unknown")
                discoveredDevices.add(bleDevice)
                trySend(discoveredDevices.toList())
            }
        }

        scanner.startScan(scanCallback)

        val timer = launch {
            delay(BluetoothScanRepository.DEFAULT_SCAN_PERIOD_MILLIS.milliseconds)
            channel.close()
        }

        awaitClose {
            timer.cancel()
            try {
                scanner.stopScan(scanCallback)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to stop BLE scan", e)
            }
        }
    }
}