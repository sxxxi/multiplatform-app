package dev.sxxxi.multiplatform.domain.repository.bluetooth

import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnectionState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid

interface BluetoothConnectionRepository {
    val connectionState: StateFlow<BluetoothConnectionState>
    fun connect(identifier: String)
    fun disconnect()

    suspend fun connectBlocking(identifier: String) {
        connect(identifier)
        withTimeout(10.seconds) {
            connectionState.first { state ->
                state is BluetoothConnectionState.Connected
            }
        }
    }

    companion object {
        const val TAG = "BluetoothConnectionRepository"
        val SERVICE_UUID = Uuid.parse("7713FCE2-64F9-4B02-8AF4-2B9BBDA0DB2E")
        val WRITE_CHARACTERISTIC_UUID =
            Uuid.parse("73867F0B-4FDF-4DAF-99E3-89B3CC28F267")
        val READ_CHARACTERISTIC_UUID =
            Uuid.parse("9076D3A5-AD2E-4764-AC89-91DF8B4A18DD")
        val CCCD_CHARACTERISTIC_UUID =
            Uuid.parse("00002902-0000-1000-8000-00805f9b34fb")
    }
}