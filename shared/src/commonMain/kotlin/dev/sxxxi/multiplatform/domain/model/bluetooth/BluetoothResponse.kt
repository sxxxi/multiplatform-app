package dev.sxxxi.multiplatform.domain.model.bluetooth

data class BluetoothResponse(
    val header: Header = Header(),
    val body: Body = Body(),
) {
    data class Header(
        val code: Int = 0,
        val bodySize: Int = 0,
    )

    data class Body(
        val echo: ByteArray = byteArrayOf(),
        val data: ByteArray = byteArrayOf()
    ) {

        override fun hashCode(): Int = 31 * echo.contentHashCode() + data.contentHashCode()

        companion object {
            fun from(buf: ByteArray, offset: Int, expectedSize: Int): Body {
                if (expectedSize <= 0 || buf.size <= offset) return Body()

                val actualBodyLength = minOf(expectedSize, buf.size - offset)

                val echoSize = (actualBodyLength + 1) / 2
                val dataSize = actualBodyLength / 2

                val echoBuf = ByteArray(echoSize)
                val dataBuf = ByteArray(dataSize)

                for (i in 0 until actualBodyLength) {
                    val targetIndex = i / 2
                    if (i % 2 == 0) {
                        echoBuf[targetIndex] = buf[offset + i]
                    } else {
                        dataBuf[targetIndex] = buf[offset + i]
                    }
                }

                return Body(echo = echoBuf, data = dataBuf)
            }
        }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other == null || this::class != other::class) return false

            other as Body

            if (!echo.contentEquals(other.echo)) return false
            if (!data.contentEquals(other.data)) return false

            return true
        }
    }

    fun toAsciiString(): String {
        return body.data.decodeToString()
    }

    fun toHexString(): String {
        return body.data.toHexString(HexFormat.UpperCase)
    }

    companion object {
        fun from(buf: ByteArray): BluetoothResponse {
            if (buf.size < 2) return BluetoothResponse()

            val code = buf[0].toInt() and 0xFF
            val bodySize = buf[1].toInt() and 0xFF

            return BluetoothResponse(
                header = Header(code = code, bodySize = bodySize),
                body = Body.from(buf, offset = 2, expectedSize = bodySize)
            )
        }

    }

    fun toIntBigEndian(): Int {
        val bytes: ByteArray = body.data
        var result = 0
        val length = bytes.size.coerceAtMost(4)

        for (i in 0 until length) {
            val byteValue = bytes[i].toInt() and 0xFF
            val shiftAmount = (length - 1 - i) * 8
            result = result or (byteValue shl shiftAmount)
        }

        return result
    }
}
