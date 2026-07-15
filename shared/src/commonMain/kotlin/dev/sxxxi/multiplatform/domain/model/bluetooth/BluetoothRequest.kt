package dev.sxxxi.multiplatform.domain.model.bluetooth

data class BluetoothRequest(
    val header: Header,
    val body: Body,
) {

    data class Header(
        val code: Int,
        val dataSize: Int,
    )

    data class Body(
        val data: IntArray
    ) {

        override fun hashCode(): Int {
            return data.contentHashCode()
        }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other == null || this::class != other::class) return false

            other as Body

            if (!data.contentEquals(other.data)) return false

            return true
        }
    }

    fun toByteArray(): ByteArray {
        val code = header.code
        val size = header.dataSize
        val raw = intArrayOf(code, size) + body.data
        return raw.map { it.toByte() }.toByteArray()
    }

    companion object {
        fun from(buf: ByteArray): BluetoothRequest {
            val ints = buf.map { b -> b.toInt() }
            if (buf.size < 3 || ints[1] != buf.size - 2) {
                throw IllegalStateException("Verify your request packet")
            }

            return BluetoothRequest(
                Header(
                    code = ints[0],
                    dataSize = ints[1],
                ),
                Body(
                    data = ints.slice(2..<ints.size).toIntArray()
                )
            )
        }

        fun fromData(vararg data: Int): BluetoothRequest {
            return BluetoothRequest(
                header = Header(
                    code = 0x03,
                    dataSize = data.size
                ),
                body = Body(
                    data = data
                )
            )
        }
    }
}