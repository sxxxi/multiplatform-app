package dev.sxxxi.multiplatform.bluetooth

import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnection
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnectionState
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository.Companion.READ_CHARACTERISTIC_UUID
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository.Companion.SERVICE_UUID
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository.Companion.TAG
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository.Companion.WRITE_CHARACTERISTIC_UUID
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import platform.CoreBluetooth.CBCentralManager
import platform.CoreBluetooth.CBCentralManagerDelegateProtocol
import platform.CoreBluetooth.CBCharacteristic
import platform.CoreBluetooth.CBPeripheral
import platform.CoreBluetooth.CBPeripheralDelegateProtocol
import platform.CoreBluetooth.CBService
import platform.CoreBluetooth.CBUUID
import platform.Foundation.NSError
import platform.Foundation.NSLog
import platform.Foundation.NSUUID
import platform.darwin.NSObject
import kotlin.concurrent.Volatile
import kotlin.uuid.Uuid

class IosBluetoothConnectionRepository : BluetoothConnectionRepository {

    private val hexFormat = HexFormat {
        upperCase = true
        bytes {
            byteSeparator = " "
        }
    }

    @Volatile private var isInitialized = false
    @Volatile private var pendingConnection: BluetoothConnection? = null

    private val repositoryScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private val _state = MutableStateFlow<BluetoothConnectionState>(BluetoothConnectionState.Disconnected)
    override val connectionState: StateFlow<BluetoothConnectionState> = _state.asStateFlow()

    private var centralManager: CBCentralManager? = null
    private var connectedPeripheral: CBPeripheral? = null

    private fun updateState(newState: BluetoothConnectionState) {
        NSLog("[$TAG] Connection state updated to: $newState")
        _state.value = newState
    }

    /**
     * Centralized cleanup method to wipe states and prevent "Zombie Connection" states.
     * Can be safely called from any thread or callback lifecycle stage.
     */
    private fun resetConnectionState(peripheral: CBPeripheral? = null) {
        isInitialized = false
        pendingConnection = null
        updateState(BluetoothConnectionState.Disconnected)
        connectedPeripheral = null

        try {
            val p = peripheral ?: connectedPeripheral
            if (p != null) {
                centralManager?.cancelPeripheralConnection(p)
            }
        } catch (e: Exception) {
            NSLog("[$TAG] Error canceling peripheral connection: ${e.message}")
        }
    }

    private val centralDelegate = object : NSObject(), CBCentralManagerDelegateProtocol {
        override fun centralManagerDidUpdateState(central: CBCentralManager) {
            NSLog("[$TAG] Central manager state updated: ${central.state}")
        }

        override fun centralManager(central: CBCentralManager, didConnectPeripheral: CBPeripheral) {
            NSLog("[$TAG] Connected to peripheral: ${didConnectPeripheral.name}")
            connectedPeripheral = didConnectPeripheral
            didConnectPeripheral.delegate = peripheralDelegate
            didConnectPeripheral.discoverServices(listOf(SERVICE_UUID.toCBUUID()))
        }

        @ObjCSignatureOverride
        override fun centralManager(
            central: CBCentralManager,
            didFailToConnectPeripheral: CBPeripheral,
            error: NSError?
        ) {
            NSLog("[$TAG] Failed to connect to peripheral: ${error?.localizedDescription}")
            resetConnectionState(didFailToConnectPeripheral)
        }

        @ObjCSignatureOverride
        override fun centralManager(
            central: CBCentralManager,
            didDisconnectPeripheral: CBPeripheral,
            error: NSError?
        ) {
            NSLog("[$TAG] Disconnected from peripheral: ${error?.localizedDescription}")
            resetConnectionState(didDisconnectPeripheral)
        }
    }

    private val peripheralDelegate = object : NSObject(), CBPeripheralDelegateProtocol {
        @ObjCSignatureOverride
        override fun peripheral(peripheral: CBPeripheral, didDiscoverServices: NSError?) {
            if (didDiscoverServices != null) {
                NSLog("[$TAG] Error discovering services: ${didDiscoverServices.localizedDescription}")
                resetConnectionState(peripheral)
                return
            }

            val targetService = peripheral.services?.firstOrNull {
                val s = it as CBService
                s.UUID == SERVICE_UUID.toCBUUID()
            } as? CBService

            if (targetService == null) {
                NSLog("[$TAG] Target service not found")
                resetConnectionState(peripheral)
                return
            }

            peripheral.discoverCharacteristics(
                listOf(WRITE_CHARACTERISTIC_UUID.toCBUUID(), READ_CHARACTERISTIC_UUID.toCBUUID()),
                forService = targetService
            )
        }

        @ObjCSignatureOverride
        override fun peripheral(
            peripheral: CBPeripheral,
            didDiscoverCharacteristicsForService: CBService,
            error: NSError?
        ) {
            if (error != null) {
                NSLog("[$TAG] Error discovering characteristics: ${error.localizedDescription}")
                resetConnectionState(peripheral)
                return
            }

            val writeChar = didDiscoverCharacteristicsForService.characteristics?.firstOrNull {
                val c = it as CBCharacteristic
                c.UUID == WRITE_CHARACTERISTIC_UUID.toCBUUID()
            } as? CBCharacteristic

            val readChar = didDiscoverCharacteristicsForService.characteristics?.firstOrNull {
                val c = it as CBCharacteristic
                c.UUID == READ_CHARACTERISTIC_UUID.toCBUUID()
            } as? CBCharacteristic

            if (writeChar == null || readChar == null) {
                NSLog("[$TAG] Required characteristics not found")
                resetConnectionState(peripheral)
                return
            }

            pendingConnection = IosBluetoothConnection(
                centralManager = centralManager!!,
                peripheral = peripheral,
                writeCharacteristic = writeChar
            )

            // Enable notifications for read characteristic (iOS equivalent to Android's CCCD write)
            peripheral.setNotifyValue(true, forCharacteristic = readChar)
        }

        @ObjCSignatureOverride
        override fun peripheral(
            peripheral: CBPeripheral,
            didUpdateNotificationStateForCharacteristic: CBCharacteristic,
            error: NSError?
        ) {
            if (error != null) {
                NSLog("[$TAG] Error updating notification state: ${error.localizedDescription}")
                resetConnectionState(peripheral)
                return
            }

            if (!isInitialized) {
                val connectionToInit = pendingConnection
                if (connectionToInit != null) {
                    repositoryScope.launch {
                        val echoPayload = byteArrayOf(0x03, 0x01, 0x00)
                        NSLog("[$TAG] Sending initialization payload: [ ${echoPayload.toHexString(hexFormat)} ]")
                        connectionToInit.send(echoPayload)
                            .onSuccess { response ->
                                NSLog("[$TAG] Initialization response: [ ${response.toHexString(hexFormat)} ]")
                                isInitialized = true
                                pendingConnection = null
                                updateState(BluetoothConnectionState.Connected(connectionToInit))
                            }
                            .onFailure {
                                NSLog("[$TAG] Failed to initialize connection")
                                resetConnectionState(peripheral)
                            }
                    }
                }
            }
        }

        @ObjCSignatureOverride
        override fun peripheral(
            peripheral: CBPeripheral,
            didUpdateValueForCharacteristic: CBCharacteristic,
            error: NSError?
        ) {
            if (error != null) {
                NSLog("[$TAG] Error updating characteristic value: ${error.localizedDescription}")
                return
            }

            val value = didUpdateValueForCharacteristic.value
            if (value != null && didUpdateValueForCharacteristic.UUID == READ_CHARACTERISTIC_UUID.toCBUUID()) {
                val bytes = value.toByteArray()
                NSLog("[$TAG] Received: [ ${bytes.toHexString(hexFormat)} ]")
                getActiveConnection()?.connection?.notifyResponse(bytes)
            }
        }
    }

    init {
        centralManager = CBCentralManager(delegate = centralDelegate, queue = null)
    }

    private fun getActiveConnection(): BluetoothConnectionState.Connected? {
        val currentPending = pendingConnection
        if (!isInitialized && currentPending != null) {
            return BluetoothConnectionState.Connected(currentPending)
        }
        return _state.value as? BluetoothConnectionState.Connected
    }

    override fun connect(identifier: String) {
        val manager = centralManager ?: return
        val uuid = NSUUID(uUIDString = identifier)
        val peripherals = manager.retrievePeripheralsWithIdentifiers(listOf(uuid))
        val peripheral = peripherals.firstOrNull() as? CBPeripheral

        if (peripheral == null) {
            NSLog("[$TAG] Peripheral not found for identifier: $identifier")
            return
        }

        updateState(BluetoothConnectionState.Connecting)
        manager.connectPeripheral(peripheral, options = null)
    }

    override fun disconnect() {
        val activeConn = getActiveConnection()?.connection
        if (activeConn != null) {
            updateState(BluetoothConnectionState.Disconnecting)
            activeConn.disconnect()
        } else {
            // Fallback: forcefully reset everything locally if active connection isn't visible
            resetConnectionState()
        }
    }
}

fun Uuid.toCBUUID(): CBUUID {
    return CBUUID.UUIDWithString(this.toString())
}
