package dev.sxxxi.multiplatform.domain.bluetooth

interface BluetoothDeviceWriteService {
    suspend fun write(device: BleDevice, buffer: ByteArray): Result<ByteArray>
}