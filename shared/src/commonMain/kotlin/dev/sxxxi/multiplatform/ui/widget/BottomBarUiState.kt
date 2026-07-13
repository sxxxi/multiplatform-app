package dev.sxxxi.multiplatform.ui.widget

data class BottomBarUiState(
    val scanResults: List<ScanResult> = emptyList()
)

data class ScanResult(
    val id: String,
    val name: String? = null,
)