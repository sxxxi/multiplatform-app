package dev.sxxxi.multiplatform.domain.model.sntdb

data class EngineData(
    val id: Int,
    val opCode: IntArray,
    val unit: DataUnit,
    val page: Int = 0,
    val rawValue: Int = 0,
) {

    override fun hashCode(): Int {
        var result = id
        result = 31 * result + page
        result = 31 * result + rawValue
        result = 31 * result + opCode.contentHashCode()
        result = 31 * result + unit.hashCode()
        return result
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false

        other as EngineData

        if (id != other.id) return false
        if (page != other.page) return false
        if (rawValue != other.rawValue) return false
        if (!opCode.contentEquals(other.opCode)) return false
        if (unit != other.unit) return false

        return true
    }
}
