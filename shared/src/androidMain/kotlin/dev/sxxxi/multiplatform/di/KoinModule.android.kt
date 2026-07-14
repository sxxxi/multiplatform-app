package dev.sxxxi.multiplatform.di

import android.bluetooth.BluetoothManager
import android.content.Context
import dev.sxxxi.multiplatform.bluetooth.AndroidBluetoothConnectionRepository
import dev.sxxxi.multiplatform.bluetooth.AndroidBluetoothScanRepository
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothScanRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single {
        val context: Context = get()
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    }
    single<CoroutineScope>(named("main")) {
        CoroutineScope(Dispatchers.Main.immediate)
    }
}

actual fun bluetoothModule() = module {
    singleOf(::AndroidBluetoothScanRepository) bind BluetoothScanRepository::class
    single<BluetoothScanRepository> {
        AndroidBluetoothScanRepository(
            bluetoothManager = get(),
            scannerScope = get(named("main"))
        )
    }
    singleOf(::AndroidBluetoothConnectionRepository) bind BluetoothConnectionRepository::class
}

