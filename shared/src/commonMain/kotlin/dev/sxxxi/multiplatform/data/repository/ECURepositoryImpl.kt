package dev.sxxxi.multiplatform.data.repository

import dev.sxxxi.multiplatform.domain.model.sntdb.EngineOperatingHours
import dev.sxxxi.multiplatform.domain.model.sntdb.EngineParam
import dev.sxxxi.multiplatform.domain.model.sntdb.SysData
import dev.sxxxi.multiplatform.domain.repository.sntdb.ECURepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlin.collections.emptyList

class ECURepositoryImpl(
    private val templateRepository: ECUTemplateRepositoryImpl,
    private val scope: CoroutineScope
) : ECURepository {
    private val mutSysData = MutableStateFlow<SysData?>(null)
    private val paramValues = MutableStateFlow(emptyMap<Int, Long>())

    override val sysData: StateFlow<SysData?> = mutSysData.asStateFlow()
    override val engineParams: StateFlow<List<EngineParam>> = combine(
        sysData,
        paramValues
    ) { data, values ->
        if (data != null) {
            templateRepository
                .getEngineParamsByCheckCode(data.checkCode)
                .map { param ->
                    param.copy(rawValue = values[param.id] ?: 0L)
                }
        } else {
            emptyList()
        }
    }
    .stateIn(
        scope = scope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val mutEngineOperatingHours = MutableStateFlow<List<EngineOperatingHours>>(emptyList())
    override val engineOperatingHours: StateFlow<List<EngineOperatingHours>> = mutEngineOperatingHours

    override fun updateSysData(sysData: SysData) {
        mutSysData.value = sysData
    }

    override fun updateParamValues(newValues: Map<Int, Long>) {
        paramValues.value = newValues
    }

    override fun updateEngineOperatingHours(newValues: List<EngineOperatingHours>) {
        mutEngineOperatingHours.value = newValues
    }
}