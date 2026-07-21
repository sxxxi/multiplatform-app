package dev.sxxxi.multiplatform.bluetooth

import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnection
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnection.Companion.REQUEST_TIMEOUT_MS
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnection.Companion.TAG
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnection.Companion.WRITE_QUEUE_SIZE
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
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
import platform.CoreBluetooth.CBCentralManager
import platform.CoreBluetooth.CBCharacteristic
import platform.CoreBluetooth.CBCharacteristicWriteWithResponse
import platform.CoreBluetooth.CBPeripheral
import platform.Foundation.NSData
import platform.Foundation.NSLog
import platform.Foundation.create
import platform.posix.memcpy
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
class IosBluetoothConnection(
    private val centralManager: CBCentralManager,
    private val peripheral: CBPeripheral,
    private val writeCharacteristic: CBCharacteristic
) : BluetoothConnection {

    private val ioDispatcher: CoroutineDispatcher = Dispatchers.Default
    private val semaphore = Semaphore(WRITE_QUEUE_SIZE)
    private val writeMutex = Mutex()
    private var writeContinuation: CancellableContinuation<ByteArray>? = null

    private val hexFormat = HexFormat {
        upperCase = true
        bytes {
            byteSeparator = " "
        }
    }

    override suspend fun send(buf: ByteArray): Result<ByteArray> = withContext(ioDispatcher) {
        if (!semaphore.tryAcquire()) {
            return@withContext Result.failure(
                IllegalStateException("Queue full. Try reducing your poll rate")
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

    private suspend fun writeGattRequest(buf: ByteArray): ByteArray {
        return suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation {
                writeContinuation = null
            }
            writeContinuation = continuation
            NSLog("[$TAG] Write: [ ${buf.toHexString(hexFormat)} ]")
            
            val data = buf.toNSData()
            peripheral.writeValue(data, writeCharacteristic, CBCharacteristicWriteWithResponse)
        }
    }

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
            NSLog("[$TAG] No response from the device")
            writeContinuation?.cancel(e)
            cleanupContinuation()
            Result.failure(e)
        }
    }

    override fun notifyResponse(response: ByteArray) {
        NSLog("[$TAG] Notification: [ ${response.toHexString(hexFormat)} ]")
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

    override fun connect() {
        NSLog("[$TAG] Connecting to peripheral")
        centralManager.connectPeripheral(peripheral, options = null)
    }

    override fun disconnect() {
        NSLog("[$TAG] Disconnecting from peripheral")
        centralManager.cancelPeripheralConnection(peripheral)
    }

    override fun close() {
        NSLog("[$TAG] Closing connection")
        disconnect()
    }
}

// Helper to convert ByteArray to NSData
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
fun ByteArray.toNSData(): NSData = usePinned { pinned ->
    NSData.create(bytes = pinned.addressOf(0), length = size.toULong())
}

// Helper to convert NSData to ByteArray
@OptIn(ExperimentalForeignApi::class)
fun NSData.toByteArray(): ByteArray {
    val size = length.toInt()
    val byteArray = ByteArray(size)
    if (size > 0) {
        byteArray.usePinned { pinned ->
            memcpy(pinned.addressOf(0), bytes, length)
        }
    }
    return byteArray
}
