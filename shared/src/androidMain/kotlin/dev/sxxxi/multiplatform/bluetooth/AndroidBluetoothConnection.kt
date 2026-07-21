package dev.sxxxi.multiplatform.bluetooth

import android.Manifest
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresPermission
import co.touchlab.kermit.Logger
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnection
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnection.Companion.REQUEST_TIMEOUT_MS
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnection.Companion.TAG
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnection.Companion.WRITE_QUEUE_SIZE
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.concurrent.TimeoutException
import kotlin.time.Duration.Companion.milliseconds

class AndroidBluetoothConnection(
    private val gatt: BluetoothGatt,
    private val writeCharacteristic: BluetoothGattCharacteristic,
) : BluetoothConnection {

    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
    private val semaphore = Semaphore(WRITE_QUEUE_SIZE)
    private val writeMutex = Mutex()
    private var writeContinuation: CancellableContinuation<ByteArray>? = null

    private val hexFormat = HexFormat {
        upperCase = true
        bytes {
            byteSeparator = " " // Set your delimiter here
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    override suspend fun send(buf: ByteArray): Result<ByteArray> = withContext(ioDispatcher) {
        if (!semaphore.tryAcquire()) {
            return@withContext Result.failure(
                IllegalStateException("Queue full. Try reducing the your poll rate")
            )
        }

        try {
            writeMutex.withLock {
                awaitGattResponse(buf, REQUEST_TIMEOUT_MS)
            }
        } finally {
            semaphore.release()
        }
    }

    /**
     * Suspends the coroutine until [notifyResponse] is called. Used in conjunction with
     * [awaitGattResponse]
     */
    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private suspend fun writeGattRequest(buf: ByteArray): ByteArray {
        return suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation { _ ->
                writeContinuation = null
            }
            writeContinuation = continuation
            Log.d(TAG, "Write: [ ${buf.toHexString(hexFormat)} ]")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                gatt.writeCharacteristic(
                    writeCharacteristic,
                    buf,
                    BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                )
            } else {
                @Suppress("DEPRECATION")    // Handled above
                writeCharacteristic.value = buf
                writeCharacteristic.writeType =
                    BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                @Suppress("DEPRECATION")    // Same goes here
                gatt.writeCharacteristic(writeCharacteristic)
            }
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private suspend fun awaitGattResponse(
        request: ByteArray,
        timeout: Long,
    ): Result<ByteArray> {
        return try {
            val result = withTimeout(timeout.milliseconds) {
                writeGattRequest(request)
            }
            Result.success(result)
        } catch (e: TimeoutCancellationException) {
            val timeoutException = TimeoutException("No response from the device")
            timeoutException.message?.let { Log.i(TAG, it) }
            writeContinuation?.cancel(e)
            cleanupContinuation()
            Result.failure(timeoutException)
        }
    }

    override fun notifyResponse(response: ByteArray) {
        Log.d(TAG, "Notification: [ ${response.toHexString(hexFormat)} ]")
        writeContinuation?.let { continuation ->
            if (continuation.isActive) {
                continuation.resume(response) { _, _, _ ->
                    writeContinuation = null
                }
                cleanupContinuation()
            }
        }
    }

    private fun cleanupContinuation() {
        writeContinuation = null
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    override fun connect() {
        Log.i(TAG, "Connecting to GATT server")
        gatt.connect()
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    override fun disconnect() {
        Log.i(TAG, "Disconnecting from GATT server")
        gatt.disconnect()
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    override fun close() {
        Log.i(TAG, "Closing GATT connection")
        gatt.close()
    }
}