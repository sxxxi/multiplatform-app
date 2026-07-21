package dev.sxxxi.multiplatform.domain.gateway

import co.touchlab.kermit.Logger
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnection
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnectionState
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothRequest
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothResponse
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository

class BluetoothEcuGateway(
    private val connectionRepository: BluetoothConnectionRepository,
) : EcuGateway {
    override suspend fun request(request: BluetoothRequest): Result<BluetoothResponse> {
        try {
            val requestRaw = request.toByteArray()
            val connection = getConnection()
            val res = connection.send(requestRaw).map { raw ->
                BluetoothResponse.from(raw)
            }
            return res
        } catch (e: IllegalStateException) {
            return Result.failure(e)
        }
    }

    private fun getConnection(): BluetoothConnection {
        val state = connectionRepository.connectionState.value
        Logger.d { state.toString() }
        if (state !is BluetoothConnectionState.Connected) {
            throw IllegalStateException("Must be connected to a device before writing")
        }
        return state.connection
    }
}