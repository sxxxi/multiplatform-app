package dev.sxxxi.multiplatform.ui.enginemonitor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository
import dev.sxxxi.multiplatform.domain.repository.sntdb.ECURepository
import dev.sxxxi.multiplatform.domain.usecase.UpdateEngineDataUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EngineMonitorViewModel(
    bluetoothConnectionRepository: BluetoothConnectionRepository,
    private val ecuRepository: ECURepository,
    private val updateEngineDataUseCase: UpdateEngineDataUseCase,
) : ViewModel() {

    val bluetoothConnectionState = bluetoothConnectionRepository.connectionState
    val engineMonitorUiState = combine(
        ecuRepository.engineParams,
        flowOf(1),
    ) { params, _ ->
        EngineMonitorUiState(
            engineParams = params.map { param ->
                EngineParamItem(
                    label = param.id.toString(),
                    value = param.rawValue.toString(),
                    unit = param.unit.value
                )
            }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EngineMonitorUiState(),
    )

    fun updateParams() = viewModelScope.launch {
        val engineParams = ecuRepository.engineParams.value
        val updated = updateEngineDataUseCase(engineParams)
            .firstOrNull() ?: engineParams
        ecuRepository.updateParamValues(
            updated.associate { it.id to it.rawValue }
        )
    }
}