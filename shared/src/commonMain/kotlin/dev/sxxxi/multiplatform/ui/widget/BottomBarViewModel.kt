package dev.sxxxi.multiplatform.ui.widget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.sxxxi.multiplatform.domain.bluetooth.BluetoothScanRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

class BottomBarViewModel(
    private val btScanner: BluetoothScanRepository
) : ViewModel() {
    val uiState = combine(btScanner.scanResults, flowOf(1)) { res, _ ->
        BottomBarUiState(
            scanResults = res
                .filter {
                    it.name?.startsWith("YDIS") ?: false
                }
                .map {
                    ScanResult(it.id, it.name)
                }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BottomBarUiState()
    )

    fun scan() = btScanner.scan()
    fun stopScan() = btScanner.stopScan()
}