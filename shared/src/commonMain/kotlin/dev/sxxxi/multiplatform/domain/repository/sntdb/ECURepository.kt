package dev.sxxxi.multiplatform.domain.repository.sntdb

import dev.sxxxi.multiplatform.domain.model.sntdb.Diagnosis
import dev.sxxxi.multiplatform.domain.model.sntdb.EngineOperatingHours
import dev.sxxxi.multiplatform.domain.model.sntdb.EngineParam
import dev.sxxxi.multiplatform.domain.model.sntdb.SysData
import kotlinx.coroutines.flow.StateFlow

interface ECURepository {

    data class ECUData(
        val sysData: SysData? = null,
        val engineParams: List<EngineParam> = emptyList(),
        val diagnosisRecords: List<Diagnosis> = emptyList(),
        val engineOperatingHours: List<EngineOperatingHours> = emptyList(),
    )

    val ecuData: StateFlow<ECUData>

    fun updateSysData(sysData: SysData)
    fun updateParamValues(newValues: Map<Int, Long>)
    fun updateEngineOperatingHours(newValues: List<EngineOperatingHours>)

    fun updateDiagnosisRecords(codes: List<Int>)
}
