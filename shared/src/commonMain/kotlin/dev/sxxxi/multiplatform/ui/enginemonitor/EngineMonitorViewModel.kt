package dev.sxxxi.multiplatform.ui.enginemonitor

import androidx.lifecycle.ViewModel
import dev.sxxxi.multiplatform.domain.bluetooth.BluetoothDeviceScanService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class EngineMonitorViewModel(
    private val scanService: BluetoothDeviceScanService
) : ViewModel() {

    private val _engineMonitorUiState = MutableStateFlow(
        EngineMonitorUiState(
            engineParams = List(11) {
                EngineParamItem("10.5", "V")
            }
        )
    )
    val engineMonitorUiState = _engineMonitorUiState.asStateFlow()

    val scanResults = scanService.scanResults
    fun scan() = scanService.scan()
}