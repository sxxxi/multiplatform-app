package dev.sxxxi.multiplatform.ui.app

import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnectionState

data class AppUiState(
    val scanResults: List<ScanResult> = emptyList(),
    val showScanResults: Boolean = false,
    val connectionState: BluetoothConnectionState = BluetoothConnectionState.Disconnected,
)

data class ScanResult(
    val id: String,
    val name: String? = null,
)
