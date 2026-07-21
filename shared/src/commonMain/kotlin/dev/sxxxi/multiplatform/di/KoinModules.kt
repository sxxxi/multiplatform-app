package dev.sxxxi.multiplatform.di

import dev.sxxxi.multiplatform.data.repository.ECURepositoryImpl
import dev.sxxxi.multiplatform.data.repository.ECUTemplateRepositoryImpl
import dev.sxxxi.multiplatform.domain.gateway.BluetoothEcuGateway
import dev.sxxxi.multiplatform.domain.gateway.EcuGateway
import dev.sxxxi.multiplatform.domain.repository.sntdb.ECURepository
import dev.sxxxi.multiplatform.domain.repository.sntdb.ECUTemplateRepository
import dev.sxxxi.multiplatform.domain.usecase.ConnectBluetoothDeviceUseCase
import dev.sxxxi.multiplatform.domain.usecase.GetDiagCodesUseCase
import dev.sxxxi.multiplatform.domain.usecase.GetEngineOperatingHoursUseCase
import dev.sxxxi.multiplatform.domain.usecase.UpdateEngineDataUseCase
import dev.sxxxi.multiplatform.ui.app.AppViewModel
import dev.sxxxi.multiplatform.ui.diagnosisrecord.DiagnosisRecordViewModel
import dev.sxxxi.multiplatform.ui.enginemonitor.EngineMonitorViewModel
import dev.sxxxi.multiplatform.ui.widget.BottomBarViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val cacheModule = module {
    singleOf(::ECUTemplateRepositoryImpl)
}

val viewModelModule = module {
    viewModelOf(::AppViewModel)
    viewModelOf(::EngineMonitorViewModel)
    viewModelOf(::BottomBarViewModel)
    viewModelOf(::DiagnosisRecordViewModel)
}

val useCaseModule = module {
    singleOf(::UpdateEngineDataUseCase)
    singleOf(::ConnectBluetoothDeviceUseCase)
    singleOf(::GetEngineOperatingHoursUseCase)
    singleOf(::GetDiagCodesUseCase)
}

val repositoryModule = module {
    singleOf(::ECUTemplateRepositoryImpl) bind ECUTemplateRepository::class
    singleOf(::ECURepositoryImpl) bind ECURepository::class
}

val gatewayModule = module {
    singleOf(::BluetoothEcuGateway) bind EcuGateway::class
}

val commonModule = module {
    // App coroutine scope
    single<CoroutineScope> {
        CoroutineScope(Dispatchers.Main + SupervisorJob())
    }

    includes(
        cacheModule,
        viewModelModule,
        useCaseModule,
        repositoryModule,
        gatewayModule,
    )
}

expect fun platformModule(): Module
expect fun bluetoothModule(): Module
