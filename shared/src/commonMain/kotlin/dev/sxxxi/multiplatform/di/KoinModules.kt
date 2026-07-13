package dev.sxxxi.multiplatform.di

import dev.sxxxi.multiplatform.ui.enginemonitor.EngineMonitorViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val commonModule = module {
    viewModelOf(::EngineMonitorViewModel)
}

expect fun platformModule(): Module
expect fun bluetoothModule(): Module
