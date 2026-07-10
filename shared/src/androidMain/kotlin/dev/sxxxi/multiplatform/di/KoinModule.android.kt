package dev.sxxxi.multiplatform.di

import android.bluetooth.BluetoothManager
import android.content.Context
import dev.sxxxi.multiplatform.bluetooth.BluetoothDeviceScanServiceImpl
import dev.sxxxi.multiplatform.domain.bluetooth.BluetoothDeviceScanService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single {
        val context: Context = get()
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    }

    single<CoroutineScope>(named("backgroundScope")) {
        CoroutineScope(Dispatchers.IO)
    }
}

actual fun bluetoothModule() = module {
    single<BluetoothDeviceScanService> {
        BluetoothDeviceScanServiceImpl(
            bluetoothManager = get(),
            scannerScope = get(named("backgroundScope"))
        )
    }
}

