package dev.sxxxi.multiplatform.bluetooth

import dev.sxxxi.multiplatform.domain.model.bluetooth.BleDevice
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothScanRepository
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothScanRepository.Companion.TAG
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import platform.CoreBluetooth.CBCentralManager
import platform.CoreBluetooth.CBCentralManagerDelegateProtocol
import platform.CoreBluetooth.CBCentralManagerStatePoweredOff
import platform.CoreBluetooth.CBCentralManagerStatePoweredOn
import platform.CoreBluetooth.CBCentralManagerStateUnauthorized
import platform.CoreBluetooth.CBPeripheral
import platform.Foundation.NSLog
import platform.darwin.NSObject
import kotlin.time.Duration.Companion.milliseconds

class IosBluetoothScanRepository(
    private val scannerScope: CoroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
) : BluetoothScanRepository {

    // On iOS, the CentralManager drives all BLE actions
    private var centralManager: CBCentralManager? = null
    private var activeScanJob: Job? = null

    private val _scanResults = MutableStateFlow<List<BleDevice>>(emptyList())
    override val scanResults: StateFlow<List<BleDevice>> = _scanResults.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    override val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    // Bridge the CoreBluetooth Delegate calls over to our service
    private val discoveredPeripherals = MutableSharedFlow<CBPeripheral>(extraBufferCapacity = 64)

    private val centralDelegate = object : NSObject(), CBCentralManagerDelegateProtocol {

        override fun centralManagerDidUpdateState(central: CBCentralManager) {
            when (central.state) {
                CBCentralManagerStatePoweredOn -> NSLog("[$TAG] iOS BLE is powered on and ready.")
                CBCentralManagerStatePoweredOff -> NSLog("[$TAG] iOS BLE is turned off.")
                CBCentralManagerStateUnauthorized -> NSLog("[$TAG] BLE permissions denied on iOS.")
                else -> NSLog("[$TAG] Central Manager state updated: ${central.state}")
            }
        }

        override fun centralManager(
            central: CBCentralManager,
            didDiscoverPeripheral: CBPeripheral,
            advertisementData: Map<Any?, *>,
            RSSI: platform.Foundation.NSNumber
        ) {
            discoveredPeripherals.tryEmit(didDiscoverPeripheral)
        }
    }

    init {
        // Initialize the central manager on the main thread queue
        centralManager = CBCentralManager(delegate = centralDelegate, queue = null)
    }

    override fun startScan() {
        stopScan()
        _scanResults.value = emptyList()
        _isScanning.value = true

        val manager = centralManager ?: run {
            NSLog("[$TAG] CBCentralManager not initialized")
            _isScanning.value = false
            return
        }

        activeScanJob = scannerScope.launch {
            try {
                scanColdFlow(manager).collect { devices ->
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

    private fun scanColdFlow(manager: CBCentralManager): Flow<List<BleDevice>> = callbackFlow {
        val discoveredDevices = mutableSetOf<BleDevice>()

        // Guard check: iOS crashes or rejects scanning if the antenna isn't powered on
        if (manager.state != CBCentralManagerStatePoweredOn) {
            NSLog("[$TAG] Cannot scan. Central Manager State is: ${manager.state}")
            channel.close()
            return@callbackFlow
        }

        NSLog("[$TAG] Starting iOS BLE Scan...")
        // Passing null means "scan for all BLE devices"
        manager.scanForPeripheralsWithServices(serviceUUIDs = null, options = null)

        val collectJob = launch {
            discoveredPeripherals.collect { peripheral ->
                val bleDevice = BleDevice(
                    // iOS hides MAC addresses, so we map Apple's tracking NSUUID directly to your KMP String ID
                    id = peripheral.identifier.UUIDString,
                    name = peripheral.name ?: "Unknown"
                )
                if (discoveredDevices.add(bleDevice)) {
                    trySend(discoveredDevices.toList())
                }
            }
        }

        val timer = launch {
            delay(BluetoothScanRepository.DEFAULT_SCAN_PERIOD_MILLIS.milliseconds)
            channel.close()
        }

        awaitClose {
            timer.cancel()
            collectJob.cancel()
            manager.stopScan()
            NSLog("[$TAG] Stopped iOS BLE Scan.")
        }
    }
}
