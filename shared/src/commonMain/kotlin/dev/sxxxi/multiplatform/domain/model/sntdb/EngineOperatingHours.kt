package dev.sxxxi.multiplatform.domain.model.sntdb

data class EngineOperatingHours(
    val id: Int,
    val minRpm: Int,
    val maxRpm: Int,
    override val opCode: ByteArray,
    val rawValue: Long = 0L,
    val dataUnit: DataUnit,
    val displayFormat: DisplayFormat,
) : Operation {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false

        other as EngineOperatingHours

        if (id != other.id) return false
        if (minRpm != other.minRpm) return false
        if (maxRpm != other.maxRpm) return false
        if (!opCode.contentEquals(other.opCode)) return false
        if (dataUnit != other.dataUnit) return false
        if (displayFormat != other.displayFormat) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id
        result = 31 * result + minRpm
        result = 31 * result + maxRpm
        result = 31 * result + opCode.contentHashCode()
        result = 31 * result + dataUnit.hashCode()
        result = 31 * result + displayFormat.hashCode()
        return result
    }
}
