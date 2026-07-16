package dev.sxxxi.multiplatform.domain.utils

import co.touchlab.kermit.Logger
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothResponse
import dev.sxxxi.multiplatform.domain.model.sntdb.Operation


object BluetoothPacketUtils {

    /**
     * Converts a Big-Endian ByteArray (up to 8 bytes) into a Long.
     * Pad with leading zeros if the buffer is smaller than 8 bytes.
     */
    fun toLongBigEndian(buf: ByteArray): Long {
        require(buf.isNotEmpty() && buf.size <= 8) {
            "Buffer size must be between 1 and 8 bytes. Got: ${buf.size}"
        }

        var result = 0L
        for (i in buf.indices) {
            result = result shl 8
            result = result or (buf[i].toLong() and 0xFFL)
        }
        return result
    }

    fun <T : Operation> updateItemsFromResponse(
        engineDataCollection: List<T>,
        response: BluetoothResponse,
        prefix: ByteArray = byteArrayOf(),
        update: (item: T, data: Long) -> T
    ): List<T> {
        val qEcho = ArrayDeque(response.body.echo.asList())
        val qData = ArrayDeque(response.body.data.asList())

        if (qEcho.isEmpty() || qData.isEmpty()) {
            Logger.e(tag = "DEBUG") { "Empty queue payload received." }
            return engineDataCollection
        }

        if (prefix.isNotEmpty()) {
            val resOpCode = qEcho.removeFirst().toInt()
            val resOpResult = qData.removeFirst().toInt()

            if (resOpCode != -81 || resOpResult != 0) {
                Logger.e(tag = "DEBUG") { "BAD REQUEST [${resOpCode.toHexString()}, ${resOpResult.toHexString()}]" }
                return engineDataCollection
            }
        }

        return engineDataCollection.map { item ->
            val opCode = item.opCode
            val size = opCode.size

            if (qEcho.size < size || qData.size < size) {
                Logger.e(tag = "DEBUG") { "Payload size mismatch." }
                return engineDataCollection
            }

            val echoOpCode = ByteArray(size) { qEcho.removeFirst() }

            if (!echoOpCode.contentEquals(opCode)) {
                val s = "Bluetooth response not in order [${response.body.echo.joinToString(", ") { it.toHexString() }}], [${response.body.data.joinToString(", ") { it.toHexString() }}], [ ${opCode.toHexString()}, ${echoOpCode.toHexString()} ]"
                Logger.d(tag = "DEBUG") { s }
                return engineDataCollection
            }

            val dataBytes = ByteArray(size) { qData.removeFirst() }
            val dataLong = BluetoothPacketUtils.toLongBigEndian(dataBytes)

            // Execute the updater lambda passed by the caller
            update(item, dataLong)
        }
    }
}
