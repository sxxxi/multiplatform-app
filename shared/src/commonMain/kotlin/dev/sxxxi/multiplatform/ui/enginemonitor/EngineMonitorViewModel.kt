package dev.sxxxi.multiplatform.ui.enginemonitor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import dev.sxxxi.multiplatform.di.viewModelModule
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothRequest
import dev.sxxxi.multiplatform.domain.model.sntdb.EngineData
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothScanRepository
import dev.sxxxi.multiplatform.domain.repository.sntdb.EngineDataRepository
import dev.sxxxi.multiplatform.domain.usecase.SendBluetoothRequestUseCase
import dev.sxxxi.multiplatform.domain.usecase.UpdateEngineDataUseCase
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
    bluetoothConnectionRepository: BluetoothConnectionRepository,
    private val updateEngineDataUseCase: UpdateEngineDataUseCase,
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
            // engineDataRepository.updateEngineDataValues()
            updateEngineDataUseCase(engineDataRepository.engineData.value).collect {
                engineDataRepository.updateEngineDataValues(it)
            }
        } catch (e: Exception) {
            Logger.e(throwable = e, tag = "EngineMonitorViewModel") { "Write after disconnect" }
        }
    }

    private fun buildRequest(engineDataCollection: List<EngineData>): BluetoothRequest {
        val totalOpCodeSize = engineDataCollection.sumOf { it.opCode.size }
        val data = IntArray(1 + totalOpCodeSize)

        data[0] = 0xAF

        var targetIndex = 1
        for (engineData in engineDataCollection) {
            val opCode = engineData.opCode
            opCode.copyInto(
                data,
                targetIndex,
                0,
                opCode.size
            )
            targetIndex += opCode.size
        }

        val body = BluetoothRequest.Body(data)
        val header = BluetoothRequest.Header(code = 0x03, dataSize = body.data.size)
        return BluetoothRequest(header, body)
    }
}