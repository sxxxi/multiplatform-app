package dev.sxxxi.multiplatform.local

import android.content.Context
import android.util.Log
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dev.sxxxi.multiplatform.data.local.DatabaseDriverFactory
import dev.sxxxi.multiplatform.db.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import multiplatform.shared.generated.resources.Res
import java.io.File
import java.security.MessageDigest

class AndroidDatabaseDriverFactory(
    private val context: Context
) : DatabaseDriverFactory {
    override fun createDriver(): SqlDriver {
        val databaseName = "sntdb.db"
        val databaseFile = context.getDatabasePath(databaseName)
        val sentinelFile = File("${databaseFile.path}.sha256")

        // Optimized Copy Logic
        runBlocking(Dispatchers.IO) {
            try {
                Log.d("Database", "Checking for updates in resources...")
                val bytes = Res.readBytes("files/database/$databaseName")
                val newHash = bytes.sha256()

                val currentHash = if (sentinelFile.exists()) {
                    sentinelFile.readText()
                } else null

                if (currentHash == newHash && databaseFile.exists()) {
                    Log.d("Database", "Database is up to date (SHA-256: $newHash). Skipping copy.")
                } else {
                    Log.d("Database", "Update required. (Current: $currentHash, New: $newHash)")

                    // Clean up old files
                    try {
                        if (databaseFile.exists()) {
                            databaseFile.delete()
                        }
                        File("${databaseFile.path}-journal").delete()
                        File("${databaseFile.path}-wal").delete()
                        File("${databaseFile.path}-shm").delete()
                        if (sentinelFile.exists()) {
                            sentinelFile.delete()
                        }
                    } catch (e: Exception) {
                        Log.e("Database", "Error deleting old files: ${e.message}")
                    }

                    // Copy the fresh seed file
                    databaseFile.parentFile?.mkdirs()
                    databaseFile.writeBytes(bytes)
                    Log.d("Database", "Successfully wrote database to: ${databaseFile.path}")

                    // Save the new hash sentinel
                    sentinelFile.writeText(newHash)
                }
            } catch (e: Exception) {
                Log.e("Database", "Error in database initialization: ${e.message}")
                e.printStackTrace()
            }
        }

        return AndroidSqliteDriver(
            schema = AppDatabase.Schema,
            context = context,
            name = databaseName,
            callback = object : AndroidSqliteDriver.Callback(AppDatabase.Schema) {
                override fun onOpen(db: SupportSQLiteDatabase) {
                    db.setForeignKeyConstraintsEnabled(true)
                }
            }
        )
    }

    private fun ByteArray.sha256(): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(this)
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}
