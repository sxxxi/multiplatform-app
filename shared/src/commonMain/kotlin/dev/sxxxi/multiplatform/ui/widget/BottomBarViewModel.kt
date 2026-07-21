package dev.sxxxi.multiplatform.ui.widget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothScanRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class BottomBarViewModel(
    btScanner: BluetoothScanRepository,
    private val btConnectionRepository: BluetoothConnectionRepository,
) : ViewModel() {
    val uiState = combine(
        btScanner.scanResults,
        btConnectionRepository.connectionState,
    ) { res, conn ->
        BottomBarUiState(
            scanResults = res
                .filter {
                    it.name?.startsWith("YDIS") ?: false
                }
                .map {
                    ScanResult(it.id, it.name)
                },
            connectionState = conn,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BottomBarUiState()
    )

    fun connect(id: String) = btConnectionRepository.connect(id)
}