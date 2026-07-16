package dev.sxxxi.multiplatform.data.repository

import dev.sxxxi.multiplatform.data.local.DatabaseDriverFactory
import dev.sxxxi.multiplatform.db.AppDatabase
import dev.sxxxi.multiplatform.domain.model.sntdb.ConversionMode
import dev.sxxxi.multiplatform.domain.model.sntdb.DataUnit
import dev.sxxxi.multiplatform.domain.model.sntdb.DisplayFormat
import dev.sxxxi.multiplatform.domain.model.sntdb.EngineParam
import dev.sxxxi.multiplatform.domain.repository.sntdb.ECUTemplateRepository

class ECUTemplateRepositoryImpl(driverFactory: DatabaseDriverFactory) : ECUTemplateRepository {
    private val database: AppDatabase = AppDatabase.Companion(driverFactory.createDriver())
    private val dbQuery = database.sntdbQueries

    init {
        dbQuery.init()
    }

    override fun getEngineParamsByCheckCode(checkCode: Int): List<EngineParam> {
        return dbQuery.getEngineParamsByCheckCode(checkCode.toLong())
            .executeAsList()
            .groupBy { it.id }
            .map { (key, value) ->
                val row = value.first()
                EngineParam(
                    id = key.toInt(),
                    page = row.page.toInt(),
                    opCode = byteArrayOf(
                        row.opCode1?.toByte() ?: 0,
                        row.opCode2?.toByte() ?: 0,
                        row.opCode3?.toByte() ?: 0,
                        row.opCode4?.toByte() ?: 0,
                    ),
                    conversionMode = ConversionMode.entries
                        .find {
                            it.value.toLong() == row.conversionMode
                        } ?: ConversionMode.Map,
                    unit = DataUnit(
                        id = row.dataUnitId.toInt(),
                        value = row.dataUnitValue
                    ),
                    format = DisplayFormat(
                        id = row.displayFormatId.toInt(),
                        value = row.displayFormatValue
                    )
                )
            }
    }
}