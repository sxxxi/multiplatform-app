package dev.sxxxi.multiplatform.domain.usecase

import co.touchlab.kermit.Logger
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothRequest
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothResponse
import dev.sxxxi.multiplatform.domain.model.sntdb.EngineParam
import dev.sxxxi.multiplatform.domain.utils.BluetoothPacketUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class UpdateEngineDataUseCase(
    private val sendBluetoothRequestUseCase: SendBluetoothRequestUseCase,
) {
    operator fun invoke(engineData: List<EngineParam>): Flow<List<EngineParam>> {
        return flow {
            val bodyPrefix = byteArrayOf(0xAF.toByte())
            val request = BluetoothRequest.fromOperations(
                code = 0x03,
                prefix = bodyPrefix,
                operations = engineData
            )
            val response = sendBluetoothRequestUseCase(request).getOrNull()

            if (response == null) {
                emit(engineData)
                return@flow
            }

            // val updated = updateEngineDataCollection(engineData, response)
            val updated = BluetoothPacketUtils.updateItemsFromResponse(
                engineDataCollection = engineData,
                prefix = bodyPrefix,
                response = response
            ) { item, data ->
                item.copy(rawValue = data)
            }
            emit(updated)
        }
    }
}