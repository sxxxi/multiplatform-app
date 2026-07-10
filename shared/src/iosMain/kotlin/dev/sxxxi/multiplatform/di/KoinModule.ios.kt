package dev.sxxxi.multiplatform.di

import dev.sxxxi.multiplatform.bluetooth.IosBluetoothDeviceScanService
import dev.sxxxi.multiplatform.domain.bluetooth.BluetoothDeviceScanService
import org.koin.dsl.module

actual fun platformModule() = module {
}

actual fun bluetoothModule() = module {
    single<BluetoothDeviceScanService> {
        IosBluetoothDeviceScanService()
    }
}