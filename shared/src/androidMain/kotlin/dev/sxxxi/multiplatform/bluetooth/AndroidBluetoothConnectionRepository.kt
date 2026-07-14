package dev.sxxxi.multiplatform.bluetooth

import android.Manifest
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattConnectionSettings
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresPermission
import co.touchlab.kermit.Logger
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnection
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository.Companion.CCCD_CHARACTERISTIC_UUID
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository.Companion.READ_CHARACTERISTIC_UUID
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository.Companion.TAG
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository.Companion.WRITE_CHARACTERISTIC_UUID
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnectionState
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository.Companion.SERVICE_UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.uuid.toJavaUuid
class AndroidBluetoothConnectionRepository(
    bluetoothManager: BluetoothManager,
    private val context: Context,
) : BluetoothConnectionRepository {

    @Volatile private var isInitialized = false
    @Volatile private var pendingConnection: BluetoothConnection? = null

    private val btAdapter = bluetoothManager.adapter
    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val _state = MutableStateFlow<BluetoothConnectionState>(BluetoothConnectionState.Disconnected)
    override val connectionState: StateFlow<BluetoothConnectionState> = _state.asStateFlow()

    /**
     * Centralized cleanup method to wipe states and prevent "Zombie Connection" states.
     * Can be safely called from any thread or callback lifecycle stage.
     */
    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private fun resetConnectionState(gatt: BluetoothGatt? = null) {
        isInitialized = false
        pendingConnection = null
        _state.value = BluetoothConnectionState.Disconnected

        try {
            gatt?.close()
        } catch (e: Exception) {
            Logger.e(e) { "Error closing GATT client" }
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
            super.onConnectionStateChange(gatt, status, newState)

            when (newState) {
                BluetoothProfile.STATE_DISCONNECTED -> {
                    resetConnectionState(gatt)
                }

                BluetoothProfile.STATE_CONNECTING -> {
                    _state.value = BluetoothConnectionState.Connecting
                }

                BluetoothProfile.STATE_CONNECTED -> {
                    if (gatt != null) {
                        gatt.discoverServices()
                    } else {
                        resetConnectionState()
                    }
                }

                BluetoothProfile.STATE_DISCONNECTING -> {
                    _state.value = BluetoothConnectionState.Disconnecting
                }
            }
        }

        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
            super.onServicesDiscovered(gatt, status)
            if (status != BluetoothGatt.GATT_SUCCESS || gatt == null) {
                resetConnectionState(gatt)
                return
            }

            val targetService = gatt.getService(BluetoothConnectionRepository.SERVICE_UUID.toJavaUuid()) ?: run {
                resetConnectionState(gatt)
                return
            }

            val writeChar = targetService.getCharacteristic(WRITE_CHARACTERISTIC_UUID.toJavaUuid())
            val readChar = targetService.getCharacteristic(READ_CHARACTERISTIC_UUID.toJavaUuid())

            if (writeChar == null || readChar == null) {
                resetConnectionState(gatt)
                return
            }

            val desc = readChar.getDescriptor(CCCD_CHARACTERISTIC_UUID.toJavaUuid()) ?: run {
                resetConnectionState(gatt)
                return
            }

            gatt.setCharacteristicNotification(readChar, true)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                gatt.writeDescriptor(desc, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)
            } else {
                @Suppress("DEPRECATION")
                desc.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                @Suppress("DEPRECATION")
                gatt.writeDescriptor(desc)
            }

            pendingConnection = AndroidBluetoothConnection(
                gatt = gatt,
                writeCharacteristic = writeChar
            )
        }

        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray
        ) {
            super.onCharacteristicChanged(gatt, characteristic, value)
            if (characteristic.uuid.equals(READ_CHARACTERISTIC_UUID.toJavaUuid())) {
                getActiveConnection()?.connection?.notifyResponse(value)
            }
        }

        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onDescriptorWrite(
            gatt: BluetoothGatt?,
            descriptor: BluetoothGattDescriptor?,
            status: Int
        ) {
            super.onDescriptorWrite(gatt, descriptor, status)

            if (status != BluetoothGatt.GATT_SUCCESS || gatt == null) {
                resetConnectionState(gatt)
                return
            }

            if (!isInitialized) {
                val connectionToInit = pendingConnection
                if (connectionToInit != null) {
                    repositoryScope.launch {
                        val echoPayload = byteArrayOf(0x03, 0x01, 0x00)
                        connectionToInit.send(echoPayload)
                            .onSuccess {
                                isInitialized = true
                                pendingConnection = null
                                _state.value = BluetoothConnectionState.Connected(connectionToInit)
                            }
                            .onFailure {
                                resetConnectionState(gatt)
                            }
                    }
                }
            }
        }
    }

    private fun getActiveConnection(): BluetoothConnectionState.Connected? {
        val currentPending = pendingConnection
        if (!isInitialized && currentPending != null) {
            return BluetoothConnectionState.Connected(currentPending)
        }
        return _state.value as? BluetoothConnectionState.Connected
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    override fun connect(identifier: String) {
        val device = btAdapter?.getRemoteDevice(identifier)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
            val settings = BluetoothGattConnectionSettings.Builder().build()
            device?.connectGatt(settings, context.mainExecutor, gattCallback)
        } else {
            @Suppress("DEPRECATION")
            device?.connectGatt(context, false, gattCallback)
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    override fun disconnect() {
        val activeConn = getActiveConnection()?.connection
        if (activeConn != null) {
            activeConn.disconnect()
        } else {
            // Fallback: forcefully reset everything locally if active connection isn't visible
            resetConnectionState()
        }
    }
}
