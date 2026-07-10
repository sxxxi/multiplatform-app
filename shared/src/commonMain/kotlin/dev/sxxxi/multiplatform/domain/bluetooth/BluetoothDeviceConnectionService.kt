package dev.sxxxi.multiplatform.domain.bluetooth

interface BluetoothDeviceConnectionService {
    fun connect(device: BleDevice)
    fun disconnect(device: BleDevice)
}