package dev.sxxxi.multiplatform.domain.repository.sntdb

import dev.sxxxi.multiplatform.data.repository.ECUData
import dev.sxxxi.multiplatform.domain.model.sntdb.EngineOperatingHours
import dev.sxxxi.multiplatform.domain.model.sntdb.EngineParam
import dev.sxxxi.multiplatform.domain.model.sntdb.SysData
import kotlinx.coroutines.flow.StateFlow

interface ECURepository {
    val sysData: StateFlow<SysData?>
    val engineParams: StateFlow<List<EngineParam>>

    fun updateSysData(sysData: SysData)
    fun updateParamValues(newValues: Map<Int, Long>)
    fun updateEngineOperatingHours(newValues: List<EngineOperatingHours>)
    val engineOperatingHours: StateFlow<List<EngineOperatingHours>>
    val ecuData: StateFlow<ECUData>

    fun updateDiagnosisRecords(codes: List<Int>)
}
