package dev.sxxxi.multiplatform.di

import dev.sxxxi.multiplatform.bluetooth.IosBluetoothScanRepository
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothScanRepository
import org.koin.dsl.module

actual fun platformModule() = module {
}

actual fun bluetoothModule() = module {
    single<BluetoothScanRepository> {
        IosBluetoothScanRepository()
    }
}