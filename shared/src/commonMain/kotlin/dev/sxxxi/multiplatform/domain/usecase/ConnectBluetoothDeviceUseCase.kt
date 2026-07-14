package dev.sxxxi.multiplatform.domain.usecase

import co.touchlab.kermit.Logger
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnectionState
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothRequest
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.seconds

class ConnectBluetoothDeviceUseCase(
    private val sendBluetoothRequest: SendBluetoothRequestUseCase,
    private val bluetoothConnectionRepository: BluetoothConnectionRepository,
) {
    suspend operator fun invoke(deviceId: String) {
        bluetoothConnectionRepository.connect(deviceId)

        Logger.d { "Waiting to establish connection" }

        withTimeout(10.seconds) {
            bluetoothConnectionRepository.connectionState.first { state ->
                state is BluetoothConnectionState.Connected
            }
        }

        // Here's where we initialize SNTDB crap

        val echo = BluetoothRequest.from(byteArrayOf(0x03, 0x01, 0x00))
        Logger.d { sendBluetoothRequest(echo).getOrNull()?.body?.data?.toHexString() ?: "HMM" }
    }
}