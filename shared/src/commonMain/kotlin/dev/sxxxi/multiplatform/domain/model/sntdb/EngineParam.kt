package dev.sxxxi.multiplatform.domain.model.sntdb

data class EngineParam(
    val id: Int,
    val page: Int,
    override val opCode: ByteArray,
    val unit: DataUnit,
    val format: DisplayFormat,
    val conversionMode: ConversionMode,
    val rawValue: Long = 0L,
) : Operation {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false

        other as EngineParam

        if (id != other.id) return false
        if (page != other.page) return false
        if (rawValue != other.rawValue) return false
        if (!opCode.contentEquals(other.opCode)) return false
        if (unit != other.unit) return false
        if (format != other.format) return false
        if (conversionMode != other.conversionMode) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id
        result = 31 * result + page
        result = 31 * result + rawValue.hashCode()
        result = 31 * result + opCode.contentHashCode()
        result = 31 * result + unit.hashCode()
        result = 31 * result + format.hashCode()
        result = 31 * result + conversionMode.hashCode()
        return result
    }
}
