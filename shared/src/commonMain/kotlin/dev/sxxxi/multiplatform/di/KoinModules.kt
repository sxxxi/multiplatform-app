package dev.sxxxi.multiplatform.di

import dev.sxxxi.multiplatform.domain.usecase.SendBluetoothRequestUseCase
import dev.sxxxi.multiplatform.ui.app.AppViewModel
import dev.sxxxi.multiplatform.ui.enginemonitor.EngineMonitorViewModel
import dev.sxxxi.multiplatform.ui.widget.BottomBarViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::AppViewModel)
    viewModelOf(::EngineMonitorViewModel)
    viewModelOf(::BottomBarViewModel)
}

val useCaseModule = module {
    singleOf(::SendBluetoothRequestUseCase)
}

val commonModule = module {
    includes(
        viewModelModule,
        useCaseModule
    )
}

expect fun platformModule(): Module
expect fun bluetoothModule(): Module
