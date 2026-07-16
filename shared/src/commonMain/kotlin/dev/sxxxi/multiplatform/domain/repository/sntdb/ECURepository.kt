package dev.sxxxi.multiplatform.domain.repository.sntdb

import dev.sxxxi.multiplatform.domain.model.sntdb.EngineParam
import dev.sxxxi.multiplatform.domain.model.sntdb.SysData
import kotlinx.coroutines.flow.StateFlow

interface ECURepository {
    val sysData: StateFlow<SysData?>
    val engineParams: StateFlow<List<EngineParam>>

    fun updateSysData(sysData: SysData)
    fun updateParamValues(newValues: Map<Int, Long>)
}
