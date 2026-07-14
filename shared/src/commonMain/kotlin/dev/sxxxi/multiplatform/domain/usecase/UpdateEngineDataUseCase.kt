package dev.sxxxi.multiplatform.domain.usecase

import co.touchlab.kermit.Logger
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothRequest
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothResponse
import dev.sxxxi.multiplatform.domain.model.sntdb.EngineData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class UpdateEngineDataUseCase(
    private val sendBluetoothRequestUseCase: SendBluetoothRequestUseCase,
) {
    operator fun invoke(engineData: List<EngineData>): Flow<List<EngineData>> {
        return flow {
            val request = buildRequest(engineData)
            val response = sendBluetoothRequestUseCase(request).getOrNull()

            if (response == null) {
                emit(engineData)
                return@flow
            }

            val updated = updateEngineDataCollection(engineData, response)
            emit(updated)
        }
    }

    private fun buildRequest(engineDataCollection: List<EngineData>): BluetoothRequest {
        val totalOpCodeSize = engineDataCollection.sumOf { it.opCode.size }
        val data = IntArray(1 + totalOpCodeSize)

        data[0] = 0xAF

        var targetIndex = 1
        for (engineData in engineDataCollection) {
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
        val header = BluetoothRequest.Header(code = 0x03, dataSize = body.data.size)
        return BluetoothRequest(header, body)
    }

    fun updateEngineDataCollection(
        engineDataCollection: List<EngineData>,
        response: BluetoothResponse,
    ): List<EngineData> {
        val qEcho = ArrayDeque(response.body.echo.asList())
        val qData = ArrayDeque(response.body.data.asList())

        // Check opcode
        val resOpCode = qEcho.removeFirst().toInt()
        val resOpResult = qData.removeFirst().toInt()

        if (resOpCode != -81 || resOpResult != 0) {
            Logger.e(tag = "DEBUG") { "BAD REQUEST [${resOpCode}, ${resOpResult}]" }
            return engineDataCollection
        }

        return engineDataCollection.map { engineData ->
            val opCode = engineData.opCode
            val size = opCode.size
            val echoOpCode = IntArray(size) { qEcho.removeFirst().toInt() }

            if (!echoOpCode.contentEquals(opCode)) {
                val s = "Bluetooth response not in order [${response.body.echo.contentToString()}, ${response.body.data.contentToString()}, ${opCode.contentToString()}, ${echoOpCode.contentToString()}]"
                Logger.d(tag = "DEBUG") { s }
                return engineDataCollection
            }

            val dataBytes = ByteArray(size) { qData.removeFirst() }

            // Pure Kotlin Big-Endian byte reconstruction
            var parsedValue = 0
            for (b in dataBytes) {
                parsedValue = (parsedValue shl 8) or (b.toInt() and 0xFF)
            }

            engineData.copy(rawValue = parsedValue)
        }
    }
}