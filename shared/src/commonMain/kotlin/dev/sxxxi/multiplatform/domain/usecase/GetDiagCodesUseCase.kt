package dev.sxxxi.multiplatform.domain.usecase

import dev.sxxxi.multiplatform.domain.gateway.EcuGateway
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothRequest
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothResponse

class GetDiagCodesUseCase(
    private val ecuGateway: EcuGateway,
) {
    suspend operator fun invoke(): List<Int> {
        val diagCodes = mutableListOf<Int>()

        diagCodes += getDiagCodes(
            code = 0xD0,
            0x01, 0x02, 0x03, 0x04, 0x05
        )

        diagCodes += getDiagCodes(
            code = 0xD1,
            0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0A
        )

        diagCodes += getDiagCodes(
            code = 0xD7,
            0x01, 0x02, 0x03, 0x04, 0x05
        )

        diagCodes += getDiagCodes(
            code = 0xD8,
            0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0A
        )

        return diagCodes
    }

    private suspend fun getDiagCodes(code: Int, vararg position: Int): List<Int> {
        val request = BluetoothRequest.fromData(code, *position, 0x00)

        ecuGateway.request(request).onSuccess { response ->
            val isValid = isResponseValid(request, response) { response ->
                val resCode = response.body.echo[0]
                val status = response.body.data[0]
                resCode == code.toByte() && status == 0x00.toByte()
            }
            if (isValid) {
                val data = response.body.data
                return data.slice(1 until (data.size - 1) )
                    .filter { it != 0x00.toByte() }
                    .map { it.toInt() and 0xFF }
            }
        }

        return emptyList()
    }

    private fun isResponseValid(
        request: BluetoothRequest,
        response: BluetoothResponse?,
        additional: (BluetoothResponse) -> Boolean = { true },
    ): Boolean {
        return response != null && response.header.bodySize == request.header.dataSize * 2 &&
                response.body.echo.contentEquals(request.body.data) &&
                additional(response)
    }
}