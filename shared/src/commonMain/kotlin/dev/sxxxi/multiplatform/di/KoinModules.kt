package dev.sxxxi.multiplatform.di

import dev.sxxxi.multiplatform.domain.repository.sntdb.EngineDataRepository
import dev.sxxxi.multiplatform.domain.repository.sntdb.EngineDataRepositoryImpl
import dev.sxxxi.multiplatform.domain.usecase.ConnectBluetoothDeviceUseCase
import dev.sxxxi.multiplatform.domain.usecase.SendBluetoothRequestUseCase
import dev.sxxxi.multiplatform.domain.usecase.UpdateEngineDataUseCase
import dev.sxxxi.multiplatform.ui.app.AppViewModel
import dev.sxxxi.multiplatform.ui.enginemonitor.EngineMonitorViewModel
import dev.sxxxi.multiplatform.ui.widget.BottomBarViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::AppViewModel)
    viewModelOf(::EngineMonitorViewModel)
    viewModelOf(::BottomBarViewModel)
}

val useCaseModule = module {
    singleOf(::SendBluetoothRequestUseCase)
    singleOf(::UpdateEngineDataUseCase)
    singleOf(::ConnectBluetoothDeviceUseCase)
}

val repositoryModule = module {
    singleOf(::EngineDataRepositoryImpl) bind EngineDataRepository::class
}

val commonModule = module {
    includes(
        viewModelModule,
        useCaseModule,
        repositoryModule,
    )
}

expect fun platformModule(): Module
expect fun bluetoothModule(): Module
