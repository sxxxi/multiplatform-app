package dev.sxxxi.multiplatform.domain.bluetooth

import kotlinx.coroutines.flow.StateFlow
import kotlin.uuid.Uuid

interface BluetoothConnectionRepository {
    fun connect(identifier: String): StateFlow<BluetoothConnectionState>
    fun disconnect(identifier: String)

    companion object {
        private const val TAG = "BluetoothConnectionRepositoryImpl"
        val SERVICE_UUID = Uuid.parse("7713FCE2-64F9-4B02-8AF4-2B9BBDA0DB2E")
        val WRITE_CHARACTERISTIC_UUID =
            Uuid.parse("73867F0B-4FDF-4DAF-99E3-89B3CC28F267")
        val READ_CHARACTERISTIC_UUID =
            Uuid.parse("9076D3A5-AD2E-4764-AC89-91DF8B4A18DD")
        val CCCD_CHARACTERISTIC_UUID =
            Uuid.parse("00002902-0000-1000-8000-00805f9b34fb")
    }
}