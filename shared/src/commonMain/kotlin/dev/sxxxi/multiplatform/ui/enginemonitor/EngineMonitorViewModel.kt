package dev.sxxxi.multiplatform.ui.enginemonitor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import dev.sxxxi.multiplatform.di.viewModelModule
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothScanRepository
import dev.sxxxi.multiplatform.domain.repository.sntdb.EngineDataRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EngineMonitorViewModel(
    private val engineDataRepository: EngineDataRepository,
    private val bluetoothConnectionRepository: BluetoothConnectionRepository
) : ViewModel() {

    val bluetoothConnectionState = bluetoothConnectionRepository.connectionState

    val engineMonitorUiState = combine(
        engineDataRepository.engineData,
        flowOf(Unit)
    ) { engineData, _ ->
        EngineMonitorUiState(
            engineParams = engineData.map { data ->
                EngineParamItem(
                    label = "UNKNOWN",
                    value = data.rawValue.toString(),
                    unit = "V"
                )
            }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EngineMonitorUiState()
    )

    fun updateParams() = viewModelScope.launch {
        try {
            engineDataRepository.updateEngineDataValues()
        } catch (e: Exception) {
            Logger.e(throwable = e, tag = "EngineMonitorViewModel") { "Write after disconnect" }
        }
    }
}