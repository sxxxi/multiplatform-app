package dev.sxxxi.multiplatform.domain.repository.sntdb

import dev.sxxxi.multiplatform.domain.model.sntdb.Diagnosis
import dev.sxxxi.multiplatform.domain.model.sntdb.EngineOperatingHours
import dev.sxxxi.multiplatform.domain.model.sntdb.EngineParam

interface ECUTemplateRepository {
    fun getEngineParamsByCheckCode(checkCode: Int): List<EngineParam>
    fun getAllEngineOperatingHours(): List<EngineOperatingHours>
    fun getDiagnosisItemsByDiagCodes(diagCodes: List<Int>): List<Diagnosis>
}