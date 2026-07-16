package dev.sxxxi.multiplatform.domain.repository.sntdb

import dev.sxxxi.multiplatform.domain.model.sntdb.EngineParam

interface ECUTemplateRepository {
    fun getEngineParamsByCheckCode(checkCode: Int): List<EngineParam>
}