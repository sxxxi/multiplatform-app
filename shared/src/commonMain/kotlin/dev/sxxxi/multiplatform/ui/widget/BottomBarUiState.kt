package dev.sxxxi.multiplatform.ui.widget

import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnectionState

data class BottomBarUiState(
    val scanResults: List<ScanResult> = emptyList(),
    val showScanResults: Boolean = false,
    val connectionState: BluetoothConnectionState = BluetoothConnectionState.Disconnected,
)

data class ScanResult(
    val id: String,
    val name: String? = null,
)