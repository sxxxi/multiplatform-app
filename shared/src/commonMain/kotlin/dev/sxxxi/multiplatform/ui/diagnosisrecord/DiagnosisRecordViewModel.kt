package dev.sxxxi.multiplatform.ui.diagnosisrecord

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnectionState
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository
import dev.sxxxi.multiplatform.domain.repository.sntdb.ECURepository
import dev.sxxxi.multiplatform.domain.usecase.GetDiagCodesUseCase
import dev.sxxxi.multiplatform.domain.usecase.GetEngineOperatingHoursUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DiagnosisRecordViewModel(
    private val ecuRepository: ECURepository,
    private val getEngineOperatingHoursUseCase: GetEngineOperatingHoursUseCase,
    private val bluetoothConnectionRepository: BluetoothConnectionRepository,
    private val getDiagCodesUseCase: GetDiagCodesUseCase,
) : ViewModel() {
    val bluetoothConnectionState = bluetoothConnectionRepository.connectionState

    val uiState: StateFlow<DiagnosisRecordUiState> = combine(
        bluetoothConnectionState,
        ecuRepository.ecuData,
    ) { conn, ecuData ->
        Logger.d(tag = "DIAGNOSIS") { ecuData.diagnosisRecords.size.toString() }
        if (conn !is BluetoothConnectionState.Connected) {
            return@combine DiagnosisRecordUiState()
        }

        val sysData = ecuData.sysData

        DiagnosisRecordUiState(
            serialNumber = sysData?.productNumber ?: "",
            engineSpeedRecords = ecuData.engineOperatingHours
                .filter { it.minRpm != 0 || it.maxRpm != 7000 }
                .map {
                    EngineSpeedRecordItemUi(
                        lower = it.minRpm,
                        upper = it.maxRpm,
                        time = it.rawValue.toDouble()
                    )
                },
            diagnosisRecords = ecuData.diagnosisRecords.flatMap { diagnosis ->
                diagnosis.records.flatMap { record ->
                    record.items.map { item ->
                        DiagnosisRecordItemUi(
                            diagnosisId = diagnosis.id,
                            code = item.code
                        )
                    }
                }
            }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DiagnosisRecordUiState()
    )

    fun updateParams() = viewModelScope.launch {
        ecuRepository.updateDiagnosisRecords(
            getDiagCodesUseCase()
        )

        getEngineOperatingHoursUseCase(
            ecuRepository.ecuData.value.engineOperatingHours
        ).collect {
            ecuRepository.updateEngineOperatingHours(it)
        }
    }
}