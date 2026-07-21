package dev.sxxxi.multiplatform.data.repository

import co.touchlab.kermit.Logger
import dev.sxxxi.multiplatform.data.local.DatabaseDriverFactory
import dev.sxxxi.multiplatform.db.AppDatabase
import dev.sxxxi.multiplatform.domain.model.sntdb.ConversionMode
import dev.sxxxi.multiplatform.domain.model.sntdb.DataUnit
import dev.sxxxi.multiplatform.domain.model.sntdb.Diagnosis
import dev.sxxxi.multiplatform.domain.model.sntdb.DiagnosisDisplay
import dev.sxxxi.multiplatform.domain.model.sntdb.DiagnosisItem
import dev.sxxxi.multiplatform.domain.model.sntdb.DiagnosisRecord
import dev.sxxxi.multiplatform.domain.model.sntdb.DisplayFormat
import dev.sxxxi.multiplatform.domain.model.sntdb.EngineOperatingHours
import dev.sxxxi.multiplatform.domain.model.sntdb.EngineParam
import dev.sxxxi.multiplatform.domain.repository.sntdb.ECUTemplateRepository

class ECUTemplateRepositoryImpl(driverFactory: DatabaseDriverFactory) : ECUTemplateRepository {
    private val database: AppDatabase = AppDatabase.Companion(driverFactory.createDriver())
    private val dbQuery = database.sntdbQueries

    /*
    init {
        dbQuery.init()
    }
     */

    override fun getEngineParamsByCheckCode(checkCode: Int): List<EngineParam> {
        return dbQuery.getEngineParamsByCheckCode(checkCode.toLong())
            .executeAsList()
            .groupBy { it.id }
            .map { (key, value) ->
                val row = value.first()
                EngineParam(
                    id = key.toInt(),
                    page = row.page.toInt(),
                    opCode = row.opCode,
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

    override fun getAllEngineOperatingHours(): List<EngineOperatingHours> {
        return dbQuery.getAllEngineOperatingHours().executeAsList()
            .map { row ->
                EngineOperatingHours(
                    id = row.id.toInt(),
                    minRpm = row.minRpm.toInt(),
                    maxRpm = row.maxRpm.toInt(),
                    opCode = row.opCode,
                    dataUnit = DataUnit(
                        id = row.dataUnitId.toInt(),
                        value = row.dataUnitValue
                    ),
                    displayFormat = DisplayFormat(
                        id = row.displayFormatId.toInt(),
                        value = row.displayFormatValue
                    )
                )
            }
    }

    override fun getDiagnosisItemsByDiagCodes(diagCodes: List<Int>): List<Diagnosis> {
        val li = dbQuery.getDiagnosisByDiagCodes(diagCodes.map(Int::toLong))
            .executeAsList()

        Logger.d(tag="TemplateRepo") { li.size.toString() }

        return li
            .groupBy { it.diagId }
            .map { (diagId, diagnosisRows) ->
                Diagnosis(
                    id = diagId.toInt(),
                    records = diagnosisRows
                        .groupBy { it.recordId }
                        .map { (_, recordRows) ->
                            val first = recordRows.first()
                            DiagnosisRecord(
                                opCode = first.opCode,
                                items = recordRows.map { row ->
                                    DiagnosisItem(
                                        id = row.diagItemId.toInt(),
                                        code = row.diagCode.toInt(),
                                        bit = row.diagBit.toInt(),
                                        extraMessage = row.diagExtraMessage,
                                        diagnosisDisplay = DiagnosisDisplay(
                                            id = row.diagDisplayId.toInt(),
                                            normal = row.diagDisplayNormal,
                                            irregular = row.diagDisplayIrregular
                                        )
                                    )
                                }
                            )
                        }
                )
            }
    }
}