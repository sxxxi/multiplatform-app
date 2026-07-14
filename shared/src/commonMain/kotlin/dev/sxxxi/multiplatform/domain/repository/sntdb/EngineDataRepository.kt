package dev.sxxxi.multiplatform.domain.repository.sntdb

import dev.sxxxi.multiplatform.domain.model.sntdb.EngineData
import kotlinx.coroutines.flow.StateFlow

interface EngineDataRepository {
    val engineData: StateFlow<List<EngineData>>
    fun updateEngineDataValues(newData: List<EngineData>)
}