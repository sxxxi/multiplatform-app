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
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository.Companion.CCCD_CHARACTERISTIC_UUID
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository.Companion.READ_CHARACTERISTIC_UUID
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository.Companion.TAG
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository.Companion.WRITE_CHARACTERISTIC_UUID
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnectionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.uuid.toJavaUuid

class AndroidBluetoothConnectionRepository(
    bluetoothManager: BluetoothManager,
    private val context: Context,
) : BluetoothConnectionRepository {

    private val btAdapter = bluetoothManager.adapter

    private val _state = MutableStateFlow<BluetoothConnectionState>(BluetoothConnectionState.Disconnected)
    override val connectionState: StateFlow<BluetoothConnectionState> = _state.asStateFlow()

    private val gattCallback = object : BluetoothGattCallback() {
        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
            super.onConnectionStateChange(gatt, status, newState)

            when (newState) {
                BluetoothProfile.STATE_DISCONNECTED -> {
                    _state.value = BluetoothConnectionState.Disconnected
                    gatt?.close()
                }

                BluetoothProfile.STATE_CONNECTING -> {
                    _state.value = BluetoothConnectionState.Connecting
                }

                BluetoothProfile.STATE_CONNECTED -> {
                    when {
                        gatt != null -> {
                            gatt.discoverServices()
                        }

                        else -> {
                            _state.value =
                                BluetoothConnectionState.Disconnected
                        }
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
                gatt?.disconnect()
                return
            }

            val targetService = gatt.getService(BluetoothConnectionRepository.SERVICE_UUID.toJavaUuid())
            if (targetService == null) {
                gatt.disconnect()
                return
            }

            val writeChar = targetService.getCharacteristic(WRITE_CHARACTERISTIC_UUID.toJavaUuid())
            val readChar = targetService.getCharacteristic(READ_CHARACTERISTIC_UUID.toJavaUuid())
            if (writeChar == null || readChar == null) {
                gatt.disconnect()
                return
            }

            val desc = readChar.getDescriptor(CCCD_CHARACTERISTIC_UUID.toJavaUuid())
            if (desc == null) {
                gatt.disconnect()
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

            _state.value = BluetoothConnectionState.Connected(
                AndroidBluetoothConnection(
                    gatt = gatt,
                    writeCharacteristic = writeChar
                )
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
    }

    private fun getActiveConnection(): BluetoothConnectionState.Connected? {
        val res = _state.value as? BluetoothConnectionState.Connected
        if (res == null) {
            Log.w(TAG, "I CANT FIND THE CONNECTION!")
        }
        return res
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

    override fun disconnect() {
        getActiveConnection()?.connection?.disconnect()
    }
}