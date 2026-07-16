package dev.sxxxi.multiplatform.domain.usecase

import co.touchlab.kermit.Logger
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnectionState
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothRequest
import dev.sxxxi.multiplatform.domain.model.sntdb.SysData
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository
import dev.sxxxi.multiplatform.domain.repository.sntdb.ECURepository
import dev.sxxxi.multiplatform.domain.repository.sntdb.ECUTemplateRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.seconds

class ConnectBluetoothDeviceUseCase(
    private val sendBluetoothRequest: SendBluetoothRequestUseCase,
    private val bluetoothConnectionRepository: BluetoothConnectionRepository,
    private val ecuRepository: ECURepository,
    private val ecuTemplateRepository: ECUTemplateRepository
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
        val diagnosisStartRequest = BluetoothRequest.fromData(0xFD)

        val requestDeviceName = BluetoothRequest.fromData(0xF0 , 0xEF, 0xEE, 0xED, 0xEC, 0xE4,
            0xE3, 0xE2, 0xE1, 0xE0)
        val requestCheckCode = BluetoothRequest.fromData(0xFE, 0xFF)
        val requestShi = BluetoothRequest.fromData(0xEB, 0xEA, 0xE9)
        val requestModelName = BluetoothRequest.fromData(0xF9, 0xF8, 0xF7, 0xF6, 0xF5, 0xF4, 0xF3, 0xF2)

        val diagnosisStartResponse = sendBluetoothRequest(diagnosisStartRequest).onFailure {
            Logger.w(tag = "Diagnosis Start") { "UNABLE TO START DIAGNOSIS" }
        }


        val deviceName = sendBluetoothRequest(requestDeviceName)
            .map { it.toAsciiString() }
            .getOrNull()
        val checkCode = sendBluetoothRequest(requestCheckCode)
            .map { it.toIntBigEndian() }
            .getOrNull()
        val engineSerial = sendBluetoothRequest(requestShi)
            .map { it.toHexString() }
            .getOrNull()
        val modelName = sendBluetoothRequest(requestModelName)
            .map { it.toHexString() }
            .getOrNull()

        checkCode?.let { cc ->
            val sysData = SysData(
                checkCode = cc,
                productNumber = deviceName ?: ""
            )
            ecuRepository.updateSysData(sysData)
        }

        /*
        PROC_DIAG_MODE_START
        PROC_GET_PRODUCTNUMBER
        PROC_GET_CHECKCODE
        PROC_GET_ENGINE_SERIAL
		PROC_LOGGING_RESTART_INIT
         */

        Logger.d { deviceName ?: "HMM" }
        Logger.d { engineSerial ?: "HMM" }
        Logger.d { modelName?: "HMM" }
    }
}