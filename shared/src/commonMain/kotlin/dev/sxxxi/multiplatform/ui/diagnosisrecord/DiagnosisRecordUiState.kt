package dev.sxxxi.multiplatform.ui.diagnosisrecord

data class DiagnosisRecordUiState(
    val serialNumber: String = "",
    val diagnosisRecords: List<DiagnosisRecordItemUi> = emptyList(),
    val engineSpeedRecords: List<EngineSpeedRecordItemUi> = emptyList(),
)

data class DiagnosisRecordItemUi(
    val diagnosisId: Int = 0,
    val code: Int = 0,
    val name: String = "",
    val occurrenceCount: Int = 0,
)

data class EngineSpeedRecordItemUi(
    val lower: Int = 0,
    val upper: Int = 0,
    val time: Double = 0.0,
)