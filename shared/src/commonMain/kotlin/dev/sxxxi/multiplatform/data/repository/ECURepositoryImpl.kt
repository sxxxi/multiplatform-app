package dev.sxxxi.multiplatform.data.repository

import dev.sxxxi.multiplatform.domain.model.sntdb.Diagnosis
import dev.sxxxi.multiplatform.domain.model.sntdb.EngineOperatingHours
import dev.sxxxi.multiplatform.domain.model.sntdb.SysData
import dev.sxxxi.multiplatform.domain.repository.sntdb.ECURepository
import dev.sxxxi.multiplatform.domain.repository.sntdb.ECURepository.ECUData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class ECURepositoryImpl(
    private val templateRepository: ECUTemplateRepositoryImpl,
    private val scope: CoroutineScope
) : ECURepository {
    private val mutSysData = MutableStateFlow<SysData?>(null)
    private val mutDiagRecords = MutableStateFlow<List<Diagnosis>>(emptyList())
    private val engineParamValues = MutableStateFlow(emptyMap<Int, Long>())
    private val mutEngineOperatingHours = MutableStateFlow<List<EngineOperatingHours>>(emptyList())

    override val ecuData = combine(
        mutSysData,
        mutDiagRecords,
        engineParamValues,
        mutEngineOperatingHours,
    ) { sys, records, values, engineOperatingHours ->
        if (sys == null) {
            return@combine ECUData()
        }

        ECUData(
            sysData = sys,
            diagnosisRecords = records,
            engineOperatingHours = engineOperatingHours,
            engineParams = templateRepository
                .getEngineParamsByCheckCode(sys.checkCode)
                .map { param ->
                    param.copy(rawValue = values[param.id] ?: 0L)
                }
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ECUData()
    )

    override fun updateSysData(sysData: SysData) {
        mutSysData.value = sysData
    }

    /**
     * Update each engine parameter's value
     *
     * @param newValues engine parameter ID to parameter value map
     */
    override fun updateParamValues(newValues: Map<Int, Long>) {
        engineParamValues.value = newValues
    }

    override fun updateEngineOperatingHours(newValues: List<EngineOperatingHours>) {
        mutEngineOperatingHours.value = newValues
    }

    override fun updateDiagnosisRecords(codes: List<Int>) {
        val diagnosis = templateRepository.getDiagnosisItemsByDiagCodes(codes)
        mutDiagRecords.value = diagnosis
    }
}