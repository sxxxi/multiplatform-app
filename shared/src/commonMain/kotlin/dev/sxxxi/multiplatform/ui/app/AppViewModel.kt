package dev.sxxxi.multiplatform.ui.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothRequest
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothResponse
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothScanRepository
import dev.sxxxi.multiplatform.domain.usecase.ConnectBluetoothDeviceUseCase
import dev.sxxxi.multiplatform.domain.usecase.SendBluetoothRequestUseCase
import dev.sxxxi.multiplatform.ui.widget.BottomBarUiState
import dev.sxxxi.multiplatform.ui.widget.ScanResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(
    private val btScanner: BluetoothScanRepository,
    private val btConnectionRepository: BluetoothConnectionRepository,
    private val sendBluetoothRequest: SendBluetoothRequestUseCase,
    private val connectBluetoothDevice: ConnectBluetoothDeviceUseCase,
) : ViewModel() {

    val uiState = combine(
        btScanner.scanResults,
        btConnectionRepository.connectionState,
    ) { res, conn ->
        BottomBarUiState(
            scanResults = res
                .filter {
                    it.name?.startsWith("YDIS") ?: false
                }
                .map {
                    ScanResult(it.id, it.name)
                },
            connectionState = conn,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BottomBarUiState()
    )

    fun scan() = btScanner.startScan()
    fun stopScan() = btScanner.stopScan()
    fun connect(id: String) = viewModelScope.launch {
        connectBluetoothDevice(id)
    }
    fun disconnect() = btConnectionRepository.disconnect()

    fun sendRequest(): Flow<BluetoothResponse?> {
        Logger.i { "Trying to send request" }
        return flow {
            val request = BluetoothRequest.from(byteArrayOf(0x03, 0x01, 0x00))
            val response = sendBluetoothRequest(request).getOrNull()
            Logger.i { response.toString() }
            emit(response)
        }
    }
}
