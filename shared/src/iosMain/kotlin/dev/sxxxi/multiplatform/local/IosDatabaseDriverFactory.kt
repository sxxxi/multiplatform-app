package dev.sxxxi.multiplatform.local

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import co.touchlab.sqliter.DatabaseConfiguration
import dev.sxxxi.multiplatform.data.local.DatabaseDriverFactory
import dev.sxxxi.multiplatform.db.AppDatabase
import kotlinx.cinterop.BetaInteropApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.runBlocking
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import multiplatform.shared.generated.resources.Res
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask
import platform.Foundation.NSData
import platform.Foundation.NSLog
import platform.Foundation.create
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
        NSLog("[Database] Documents path: $documentsPath")
        NSLog("[Database] Full database path: $databasePath")

        // 2. Safely delete existing DB and journal files on every restart
        try {
            val pathsToDelete = listOf(
                databasePath,
                "$databasePath-journal",
                "$databasePath-wal",
                "$databasePath-shm"
            )
            for (path in pathsToDelete) {
                if (fileManager.fileExistsAtPath(path)) {
                    NSLog("[Database] Deleting existing file at: $path")
                    fileManager.removeItemAtPath(path, null)
                }
            }
        } catch (e: Exception) {
            NSLog("[Database] Error deleting files: ${e.message}")
            e.printStackTrace()
        }

        // 3. Copy the fresh seed file from composeResources
        runBlocking(Dispatchers.IO) {
            try {
                NSLog("[Database] Reading bytes from: files/database/$databaseName")
                val bytes = Res.readBytes("files/database/$databaseName")
                NSLog("[Database] Successfully read ${bytes.size} bytes")

                // Pin the bytes to Kotlin-Native memory and convert to iOS NSData
                val nsData = bytes.usePinned { pinned ->
                    NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong())
                }

                // Write the file to the documents folder
                val success = nsData.writeToFile(databasePath, true)
                if (success) {
                    NSLog("[Database] Successfully wrote database to: $databasePath")
                } else {
                    NSLog("[Database] Failed to write database to: $databasePath")
                }
            } catch (e: Exception) {
                NSLog("[Database] Error copying seed database: ${e.message}")
                e.printStackTrace()
            }
        }

        // 4. Return Native Driver with Foreign Key support enabled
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
}

