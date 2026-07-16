package dev.sxxxi.multiplatform.domain.model.bluetooth

import dev.sxxxi.multiplatform.domain.model.sntdb.Operation


data class BluetoothRequest(
    val header: Header,
    val body: Body,
) {

    data class Header(
        val code: Int,
        val dataSize: Int,
    )

    data class Body(
        val data: ByteArray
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
        val raw = byteArrayOf(code.toByte(), size.toByte()) + body.data
        return raw.map { it }.toByteArray()
    }

    companion object {
        fun from(buf: ByteArray): BluetoothRequest {
            val code = buf[0].toInt()
            val size = buf[1].toInt()
            if (buf.size < 3 || size != buf.size - 2) {
                throw IllegalStateException("Verify your request packet")
            }

            return BluetoothRequest(
                Header(
                    code = code,
                    dataSize = size,
                ),
                Body(
                    data = buf.slice(2..<buf.size).toByteArray()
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
                    data = data.map { it.toByte() }.toTypedArray().toByteArray()
                )
            )
        }

        fun fromOperations(
            code: Int = 0x03,
            prefix: ByteArray = byteArrayOf(),
            operations: List<Operation>
        ): BluetoothRequest {
            // Body content definition
            val totalOpCodeSize = operations.sumOf { it.opCode.size }
            val prefixSize = prefix.size
            val data = ByteArray(prefixSize + totalOpCodeSize)

            prefix.copyInto(data, 0, 0, prefixSize)

            var targetIndex = prefixSize

            for (engineData in operations) {
                val opCode = engineData.opCode
                opCode.copyInto(
                    data,
                    targetIndex,
                    0,
                    opCode.size
                )
                targetIndex += opCode.size
            }

            val body = BluetoothRequest.Body(data)
            val header = BluetoothRequest.Header(code = code, dataSize = body.data.size)
            return BluetoothRequest(header, body)
        }
    }
}