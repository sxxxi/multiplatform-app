package dev.sxxxi.multiplatform.ui.enginemonitor

data class EngineMonitorUiState(
    val engineParams: List<EngineParamItem> = emptyList()
)

data class EngineParamItem(
    val label: String = "",
    val value: String = "",
    val unit: String = "",
)
