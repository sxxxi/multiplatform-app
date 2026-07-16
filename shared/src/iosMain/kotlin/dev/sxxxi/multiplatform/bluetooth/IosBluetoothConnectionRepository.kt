package dev.sxxxi.multiplatform.bluetooth

import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnectionState
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository.Companion.READ_CHARACTERISTIC_UUID
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository.Companion.SERVICE_UUID
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository.Companion.TAG
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository.Companion.WRITE_CHARACTERISTIC_UUID
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
import kotlin.uuid.Uuid

class IosBluetoothConnectionRepository : BluetoothConnectionRepository {

    private val _state = MutableStateFlow<BluetoothConnectionState>(BluetoothConnectionState.Disconnected)
    override val connectionState: StateFlow<BluetoothConnectionState> = _state.asStateFlow()

    private var centralManager: CBCentralManager? = null
    private var connectedPeripheral: CBPeripheral? = null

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
            _state.value = BluetoothConnectionState.Disconnected
        }

        @ObjCSignatureOverride
        override fun centralManager(
            central: CBCentralManager,
            didDisconnectPeripheral: CBPeripheral,
            error: NSError?
        ) {
            NSLog("[$TAG] Disconnected from peripheral: ${error?.localizedDescription}")
            _state.value = BluetoothConnectionState.Disconnected
            connectedPeripheral = null
        }
    }

    private val peripheralDelegate = object : NSObject(), CBPeripheralDelegateProtocol {
        override fun peripheral(peripheral: CBPeripheral, didDiscoverServices: NSError?) {
            if (didDiscoverServices != null) {
                NSLog("[$TAG] Error discovering services: ${didDiscoverServices.localizedDescription}")
                centralManager?.cancelPeripheralConnection(peripheral)
                return
            }

            val service = peripheral.services?.firstOrNull {
                val s = it as CBService
                s.UUID == SERVICE_UUID.toCBUUID()
            } as? CBService

            if (service == null) {
                NSLog("[$TAG] Target service not found")
                centralManager?.cancelPeripheralConnection(peripheral)
                return
            }

            peripheral.discoverCharacteristics(
                listOf(WRITE_CHARACTERISTIC_UUID.toCBUUID(), READ_CHARACTERISTIC_UUID.toCBUUID()),
                forService = service
            )
        }

        override fun peripheral(
            peripheral: CBPeripheral,
            didDiscoverCharacteristicsForService: CBService,
            error: NSError?
        ) {
            if (error != null) {
                NSLog("[$TAG] Error discovering characteristics: ${error.localizedDescription}")
                centralManager?.cancelPeripheralConnection(peripheral)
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
                centralManager?.cancelPeripheralConnection(peripheral)
                return
            }

            // Enable notifications for read characteristic
            peripheral.setNotifyValue(true, forCharacteristic = readChar)

            _state.value = BluetoothConnectionState.Connected(
                IosBluetoothConnection(
                    centralManager = centralManager!!,
                    peripheral = peripheral,
                    writeCharacteristic = writeChar
                )
            )
        }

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
                getActiveConnection()?.connection?.notifyResponse(value.toByteArray())
            }
        }
    }

    init {
        centralManager = CBCentralManager(delegate = centralDelegate, queue = null)
    }

    private fun getActiveConnection(): BluetoothConnectionState.Connected? {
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

        _state.value = BluetoothConnectionState.Connecting
        manager.connectPeripheral(peripheral, options = null)
    }

    override fun disconnect() {
        val connection = getActiveConnection()
        connection?.connection?.disconnect()
    }
}

fun Uuid.toCBUUID(): CBUUID {
    return CBUUID.UUIDWithString(this.toString())
}
