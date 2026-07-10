package dev.sxxxi.multiplatform.bluetooth

import dev.sxxxi.multiplatform.domain.bluetooth.BleDevice
import dev.sxxxi.multiplatform.domain.bluetooth.BluetoothDeviceScanService
import platform.CoreBluetooth.*
import platform.darwin.NSObject
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import platform.Foundation.NSLog
import kotlin.uuid.Uuid

class IosBluetoothDeviceScanService(
    private val scannerScope: CoroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
) : BluetoothDeviceScanService {

    // On iOS, the CentralManager drives all BLE actions
    private var centralManager: CBCentralManager? = null

    // Holds the underlying native discovered peripherals
    private val peripherals = MutableStateFlow<Set<CBPeripheral>>(setOf())
    private var scanTimer: Job? = null

    // Bridge the CoreBluetooth Delegate calls over to our service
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
            peripherals.update { it + didDiscoverPeripheral }
        }
    }

    init {
        // Initialize the central manager on the main thread queue
        centralManager = CBCentralManager(delegate = centralDelegate, queue = null)
    }

    override val scanResults: StateFlow<List<BleDevice>> = peripherals
        .map { nativeSet ->
            nativeSet.map { peripheral ->
                BleDevice(
                    // iOS hides MAC addresses, so we map Apple's tracking NSUUID directly to your KMP Uuid
                    id = Uuid.parse(peripheral.identifier.UUIDString),
                    name = peripheral.name ?: "Unknown iOS Device"
                )
            }
        }
        .stateIn(
            scope = scannerScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    override fun scan() {
        val manager = centralManager
        if (manager == null) {
            NSLog("[$TAG] CBCentralManager not initialized")
            return
        }

        if (isScanning()) {
            stopScan()
        }
        clearResults()

        // Guard check: iOS crashes or rejects scanning if the antenna isn't powered on
        if (manager.state == CBCentralManagerStatePoweredOn) {
            NSLog("[$TAG] Starting iOS BLE Scan...")
            // Passing null means "scan for all BLE devices"
            manager.scanForPeripheralsWithServices(serviceUUIDs = null, options = null)
            startTimer(BluetoothDeviceScanService.DEFAULT_SCAN_PERIOD_MILLIS.milliseconds)
        } else {
            NSLog("[$TAG] Cannot scan. Central Manager State is: ${manager.state}")
        }
    }

    override fun stopScan() {
        stopTimer()
        centralManager?.stopScan()
        NSLog("[$TAG] Stopped iOS BLE Scan.")
    }

    private fun isScanning() = scanTimer != null

    private fun clearResults() {
        peripherals.value = setOf()
    }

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

    companion object {
        const val TAG = "IosBluetoothDeviceScanService"
    }
}
