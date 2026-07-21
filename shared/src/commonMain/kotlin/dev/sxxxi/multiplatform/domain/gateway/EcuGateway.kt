package dev.sxxxi.multiplatform.domain.gateway

import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothRequest
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothResponse

interface EcuGateway {
    suspend fun request(request: BluetoothRequest): Result<BluetoothResponse>
}