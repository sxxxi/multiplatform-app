package dev.sxxxi.multiplatform.local

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import co.touchlab.sqliter.DatabaseConfiguration
import dev.sxxxi.multiplatform.data.local.DatabaseDriverFactory
import dev.sxxxi.multiplatform.db.AppDatabase
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.runBlocking
import multiplatform.shared.generated.resources.Res
import platform.CoreCrypto.CC_SHA256
import platform.CoreCrypto.CC_SHA256_DIGEST_LENGTH
import platform.Foundation.NSData
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSLog
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.stringWithContentsOfFile
import platform.Foundation.writeToFile

class IosDatabaseDriverFactory : DatabaseDriverFactory {
    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    override fun createDriver(): SqlDriver {
        val databaseName = "sntdb.db"

        // 1. Locate the iOS Documents directory path
        val fileManager = NSFileManager.defaultManager
        val documentsUrl = fileManager.URLsForDirectory(NSDocumentDirectory, NSUserDomainMask).first() as platform.Foundation.NSURL
        val documentsPath = documentsUrl.path ?: ""

        val databasePath = "$documentsPath/$databaseName"
        val sentinelPath = "$databasePath.sha256"
        
        NSLog("[Database] Documents path: $documentsPath")

        // 2. Optimized Copy Logic
        runBlocking(Dispatchers.IO) {
            try {
                NSLog("[Database] Checking for updates in resources...")
                val bytes = Res.readBytes("files/database/$databaseName")
                val newHash = bytes.sha256()
                
                val currentHash = if (fileManager.fileExistsAtPath(sentinelPath)) {
                    NSString.stringWithContentsOfFile(sentinelPath, encoding = NSUTF8StringEncoding, error = null)
                } else null
                
                if (currentHash == newHash && fileManager.fileExistsAtPath(databasePath)) {
                    NSLog("[Database] Database is up to date (SHA-256: $newHash). Skipping copy.")
                } else {
                    NSLog("[Database] Update required. (Current: $currentHash, New: $newHash)")
                    
                    // Clean up old files
                    val pathsToDelete = listOf(
                        databasePath,
                        "$databasePath-journal",
                        "$databasePath-wal",
                        "$databasePath-shm",
                        sentinelPath
                    )
                    for (path in pathsToDelete) {
                        if (fileManager.fileExistsAtPath(path)) {
                            fileManager.removeItemAtPath(path, null)
                        }
                    }

                    // Copy the fresh seed file
                    val nsData = bytes.usePinned { pinned ->
                        NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong())
                    }

                    if (nsData.writeToFile(databasePath, true)) {
                        NSLog("[Database] Successfully wrote database to: $databasePath")
                        // Save the new hash sentinel
                        val nsHash = NSString.create(string = newHash)
                        nsHash.writeToFile(sentinelPath, true, NSUTF8StringEncoding, null)
                    } else {
                        NSLog("[Database] Failed to write database to: $databasePath")
                    }
                }
            } catch (e: Exception) {
                NSLog("[Database] Error in database initialization: ${e.message}")
                e.printStackTrace()
            }
        }

        // 3. Return Native Driver with Foreign Key support enabled
        return NativeSqliteDriver(
            schema = AppDatabase.Schema,
            name = databaseName,
            onConfiguration = { config ->
                NSLog("[Database] Configuring driver with basePath: $documentsPath")
                config.copy(
                    extendedConfig = DatabaseConfiguration.Extended(
                        foreignKeyConstraints = true,
                        basePath = documentsPath
                    )
                )
            }
        )
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun ByteArray.sha256(): String {
        val digest = ByteArray(CC_SHA256_DIGEST_LENGTH)
        digest.usePinned { pinnedDigest ->
            this@sha256.usePinned { pinnedData ->
                CC_SHA256(pinnedData.addressOf(0), this@sha256.size.toUInt(), pinnedDigest.addressOf(0).reinterpret())
            }
        }
        return digest.joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }
    }
}
