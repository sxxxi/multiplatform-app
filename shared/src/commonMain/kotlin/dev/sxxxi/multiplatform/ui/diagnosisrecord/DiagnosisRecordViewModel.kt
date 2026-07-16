package dev.sxxxi.multiplatform.ui.diagnosisrecord

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository
import dev.sxxxi.multiplatform.domain.repository.sntdb.ECURepository
import dev.sxxxi.multiplatform.domain.usecase.GetEngineOperatingHoursUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DiagnosisRecordViewModel(
    private val ecuRepository: ECURepository,
    private val getEngineOperatingHoursUseCase: GetEngineOperatingHoursUseCase,
    private val bluetoothConnectionRepository: BluetoothConnectionRepository
) : ViewModel() {
    val bluetoothConnectionState = bluetoothConnectionRepository.connectionState

    val uiState: StateFlow<DiagnosisRecordUiState> = combine(
        ecuRepository.engineOperatingHours,
        ecuRepository.sysData,
    ) { engineOp, sysData ->
        DiagnosisRecordUiState(
            serialNumber = sysData?.productNumber ?: "",
            engineSpeedRecords = engineOp.map {
                EngineSpeedRecordItem(
                    lower = it.minRpm,
                    upper = it.maxRpm,
                    time = it.rawValue.toDouble()
                )
            }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DiagnosisRecordUiState()
    )

    fun updateParams() = viewModelScope.launch {
        getEngineOperatingHoursUseCase(
            ecuRepository.engineOperatingHours.value
        ).collect {
            ecuRepository.updateEngineOperatingHours(it)
        }
    }
}