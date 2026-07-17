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

/*

-- op, code, bit, display, extra
0xA001 = (40961, x'84'),
0xA005 = (40965, x'84'),
0xA007 = (40967, x'84'),
0xA00A = (40970, x'84'),
0xA00B = (40971, x'84'),
0xA00C = (40972, x'85'),
0xA00D = (40973, x'84'),
0xA012 = (40978, x'84'),
0xA014 = (40980, x'85'),
0xA015 = (40981, x'85'),
0xA02D = (41005, x'86'),
0xA02E = (41006, x'86'),
0xA02F = (41007, x'86'),
0xA032 = (41010, x'86'),
0xA033 = (41011, x'86'),
0xA034 = (41012, x'86'),
0xA036 = (41014, x'81'),
0xA037 = (41015, x'82'),
0xA038 = (41016, x'80'),
0xA038 = (41016, x'83'),
0xA047 = (41031, x'87'),
0xA05F = (41055, x'87'),
0xA062 = (41058, x'81'),

INSERT INTO diagnosisItem (diag_code, op_code, bit, display_id, extra_message) VALUES
(13, 132, 0, 4097, ''),
(15, 132, 1, 4097, ''),
(17, 134, 7, 4097, ''),
(19, 132, 3, 4097, ''),
(23, 132, 4, 4097, ''),
(24, 134, 0, 4097, ''),
(27, 132, 5, 4097, ''),
(28, 132, 6, 4097, ''),
(29, 132, 7, 4097, ''),
(39, 133, 2, 4097, ''),
(44, 133, 3, 4100, ''),
(45, 133, 4, 4097, ''),
(56, 135, 1, 4097, ''),
(57, 135, 2, 4097, ''),
(58, 135, 3, 4097, ''),
(71, 134, 1, 4097, ''),
(72, 134, 2, 4097, ''),
(73, 134, 5, 4097, ''),
(74, 134, 6, 4097, ''),
(124, 129, 3, 4097, ''),
(125, 129, 4, 4097, ''),
(126, 129, 5, 4097, ''),
(127, 129, 6, 4097, ''),
(128, 129, 7, 4097, ''),
(131, 130, 1, 4097, ''),
(132, 130, 2, 4097, ''),
(133, 130, 3, 4097, ''),
(134, 130, 4, 4097, ''),
(135, 130, 5, 4097, ''),
(112, 128, 0, 4097, ''),
(113, 128, 1, 4097, ''),
(114, 128, 2, 4097, ''),
(115, 128, 3, 4097, ''),
(116, 128, 4, 4097, ''),
(117, 128, 5, 4097, ''),
(119, 128, 7, 4097, ''),
(123, 129, 2, 4097, ''),
(138, 131, 0, 4097, ''),
(141, 131, 2, 4097, ''),
(142, 131, 3, 4097, ''),
(143, 131, 4, 4097, ''),
(144, 131, 5, 4097, ''),
(145, 131, 6, 4097, ''),
(86, 135, 7, 4097, '');
 */
