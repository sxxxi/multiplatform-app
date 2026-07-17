package dev.sxxxi.multiplatform.domain.model.sntdb

data class Diagnosis(
    val id: Int,
    val records: List<DiagnosisRecord>,
)

data class DiagnosisRecord(
    override val opCode: ByteArray,
    val items: List<DiagnosisItem>
) : Operation {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false

        other as DiagnosisRecord

        if (!opCode.contentEquals(other.opCode)) return false
        if (items != other.items) return false

        return true
    }

    override fun hashCode(): Int {
        var result = opCode.contentHashCode()
        result = 31 * result + items.hashCode()
        return result
    }
}

data class DiagnosisItem(
    val id: Int,
    val code: Int,
    val bit: Int,
    val extraMessage: String,
    val diagnosisDisplay: DiagnosisDisplay,
)

data class DiagnosisDisplay(
    val id: Int,
    val normal: String,
    val irregular: String,
)
