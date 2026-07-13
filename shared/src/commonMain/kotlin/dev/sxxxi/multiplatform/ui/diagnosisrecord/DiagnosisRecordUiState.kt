package dev.sxxxi.multiplatform.ui.diagnosisrecord

data class DiagnosisRecordUiState(
    val serialNumber: String = "",
    val diagnosisRecords: List<DiagnosisRecordItem> = emptyList(),
    val engineSpeedRecords: List<EngineSpeedRecordItem> = emptyList(),
)

data class DiagnosisRecordItem(
    val code: Int = 0,
    val name: String = "",
    val occurrenceCount: Int = 0,
)

data class EngineSpeedRecordItem(
    val lower: Int = 0,
    val upper: Int = 0,
    val time: Double = 0.0,
)