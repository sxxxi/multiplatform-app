package dev.sxxxi.multiplatform.ui.enginemonitor

data class EngineMonitorUiState(
    val engineParams: List<EngineParamItem> = emptyList()
)

data class EngineParamItem(
    val id: Int,
    val value: String = "",
    val unit: String = "",
)
