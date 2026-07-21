package dev.sxxxi.multiplatform.domain.usecase

import dev.sxxxi.multiplatform.domain.gateway.EcuGateway
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothRequest
import dev.sxxxi.multiplatform.domain.model.sntdb.EngineOperatingHours
import dev.sxxxi.multiplatform.domain.repository.sntdb.ECUTemplateRepository
import dev.sxxxi.multiplatform.domain.utils.BluetoothPacketUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetEngineOperatingHoursUseCase(
    private val ecuTemplateRepository: ECUTemplateRepository,
    private val ecuGateway: EcuGateway,
) {
    operator fun invoke(
        engineOperatingHours: List<EngineOperatingHours> = emptyList()
    ): Flow<List<EngineOperatingHours>> = flow {
        val vals = engineOperatingHours.ifEmpty {
            ecuTemplateRepository.getAllEngineOperatingHours()
        }
        val request = BluetoothRequest.fromOperations(operations = vals)
        val updated = ecuGateway.request(request).map { response ->
            BluetoothPacketUtils.updateItemsFromResponse(
                engineDataCollection = ecuTemplateRepository.getAllEngineOperatingHours(),
                response = response
            ) { item, data ->
                item.copy(rawValue = data)
            }
        }

        updated.onFailure {
            emit(engineOperatingHours)
        }.onSuccess { values ->
            emit(values)
        }
    }
}