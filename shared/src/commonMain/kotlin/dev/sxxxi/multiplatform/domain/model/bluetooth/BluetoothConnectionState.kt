package dev.sxxxi.multiplatform.domain.model.bluetooth

sealed interface BluetoothConnectionState {
    data object Disconnecting : BluetoothConnectionState
    data object Disconnected : BluetoothConnectionState
    // data object Listening : BluetoothConnectionState
    data object Connecting : BluetoothConnectionState
    data class Connected(
        val connection: BluetoothConnection,
    ) : BluetoothConnectionState

    data class Failed(val error: Throwable) : BluetoothConnectionState
}