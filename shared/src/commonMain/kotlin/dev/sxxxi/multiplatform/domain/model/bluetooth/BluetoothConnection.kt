package dev.sxxxi.multiplatform.domain.model.bluetooth

interface BluetoothConnection {
    /**
     * Use to write to a BluetoothGattCharacteristic. Must suspend the coroutine until the
     * response is supplied using [notifyResponse].
     *
     * @throws java.util.concurrent.TimeoutException if no response is received within
     * a set amount of time
     */
    suspend fun send(buf: ByteArray): Result<ByteArray>

    /**
     * This is intended to be called in the GATT callback's
     * onCharacteristicChange in response to [send] method.
     */
    fun notifyResponse(response: ByteArray)

    fun connect()
    fun disconnect()
    fun close()

    companion object {
        const val TAG = "BluetoothConnection"
        const val REQUEST_TIMEOUT_MS = 2_000L
        const val WRITE_QUEUE_SIZE = 100
    }
}