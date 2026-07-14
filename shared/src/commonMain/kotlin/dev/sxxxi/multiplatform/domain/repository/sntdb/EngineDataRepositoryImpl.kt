package dev.sxxxi.multiplatform.domain.repository.sntdb

import co.touchlab.kermit.Logger
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnectionState
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothRequest
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothResponse
import dev.sxxxi.multiplatform.domain.model.sntdb.DataUnit
import dev.sxxxi.multiplatform.domain.model.sntdb.EngineData
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class EngineDataRepositoryImpl (
    private val btRepo: BluetoothConnectionRepository,
) : EngineDataRepository {

    private val btConnectState: StateFlow<BluetoothConnectionState> = btRepo.connectionState

    private val _engineData = MutableStateFlow(List(5) { num ->
        EngineData(
            id = num,
            opCode = intArrayOf(0x00, 0x01),
            unit = DataUnit.Volts
        )
    })
    override val engineData: StateFlow<List<EngineData>> = _engineData.asStateFlow()

    /**
     * I should probably use this for when updating a stateflow
     *
     * ```
     * val zeroes = MutableStateFlow<Collection<EngineData>>(listOf())
     * zeroes.update { getUpdatedEngineDataValues(it) }
     * ```
     */
    override suspend fun updateEngineDataValues() {
        if (btConnectState.value !is BluetoothConnectionState.Connected) {
            Logger.d("DEBUG") { "Youre not connected blud: ${btRepo.connectionState.value}" }
            return
        }

        _engineData.update { engineData ->
            val request = buildRequest(engineData)
            val response = sendRequest(request).getOrElse { throw it }
            updateEngineDataCollection(engineData, response)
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

    private suspend fun sendRequest(request: BluetoothRequest): Result<BluetoothResponse> {
        val connectState = btConnectState.value
        Logger.d(withTag = "DEBUG") { connectState.toString() }
        if (connectState is BluetoothConnectionState.Connected) {
            val responseRaw = connectState.connection.send(request.toByteArray())

            val data = responseRaw.getOrElse {
                return Result.failure(it)
            }

            return Result.success(BluetoothResponse.from(data))
        }
        return Result.failure(IllegalStateException("Not connected to bluetooth device"))
    }

    private fun updateEngineDataCollection(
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