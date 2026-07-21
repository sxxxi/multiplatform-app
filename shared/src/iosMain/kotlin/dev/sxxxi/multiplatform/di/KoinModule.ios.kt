package dev.sxxxi.multiplatform.di

import dev.sxxxi.multiplatform.bluetooth.IosBluetoothConnectionRepository
import dev.sxxxi.multiplatform.bluetooth.IosBluetoothScanRepository
import dev.sxxxi.multiplatform.data.local.DatabaseDriverFactory
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothScanRepository
import dev.sxxxi.multiplatform.local.IosDatabaseDriverFactory
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val sqlDelightModule = module {
    singleOf(::IosDatabaseDriverFactory) bind DatabaseDriverFactory::class
}

actual fun platformModule() = module {
    includes(
        sqlDelightModule
    )
}

actual fun bluetoothModule() = module {
    single<BluetoothScanRepository> {
        IosBluetoothScanRepository()
    }
    single<BluetoothConnectionRepository> {
        IosBluetoothConnectionRepository()
    }
}
