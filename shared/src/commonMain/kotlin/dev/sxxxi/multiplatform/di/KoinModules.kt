package dev.sxxxi.multiplatform.di

import dev.sxxxi.multiplatform.ui.enginemonitor.EngineMonitorViewModel
import dev.sxxxi.multiplatform.ui.widget.BottomBarViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val commonModule = module {
    viewModelOf(::EngineMonitorViewModel)
    viewModelOf(::BottomBarViewModel)

    /*
    single<BluetoothDeviceScanService> {
        KableBleScanService()
    }
     */
}

expect fun platformModule(): Module
expect fun bluetoothModule(): Module
