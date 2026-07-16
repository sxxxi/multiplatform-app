package dev.sxxxi.multiplatform.domain.model.sntdb

data class EngineParam(
    val id: Int,
    val page: Int,
    val opCode: ByteArray,
    val unit: DataUnit,
    val format: DisplayFormat,
    val conversionMode: ConversionMode,
    val rawValue: Long = 0L,
)
