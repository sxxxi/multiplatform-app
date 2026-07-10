package dev.sxxxi.multiplatform.ui.viewmodels

import androidx.lifecycle.ViewModel
import dev.sxxxi.multiplatform.domain.bluetooth.BluetoothDeviceScanService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class EngineMonitorViewModel(
    private val scanService: BluetoothDeviceScanService
) : ViewModel() {
    val scanResults = scanService.scanResults
    fun scan() = scanService.scan()
}