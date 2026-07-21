package dev.sxxxi.multiplatform.local

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dev.sxxxi.multiplatform.data.local.DatabaseDriverFactory
import dev.sxxxi.multiplatform.db.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import multiplatform.shared.generated.resources.Res
import java.io.File

class AndroidDatabaseDriverFactory(
    private val context: Context
) : DatabaseDriverFactory {
    override fun createDriver(): SqlDriver {
        val databaseName = "sntdb.db"
        val databaseFile = context.getDatabasePath(databaseName)

        try {
            if (databaseFile.exists()) {
                databaseFile.delete()
            }
            // Delete companion SQLite journal files to prevent corruption
            File("${databaseFile.path}-journal").delete()
            File("${databaseFile.path}-wal").delete()
            File("${databaseFile.path}-shm").delete()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Copy the seed
        runBlocking(Dispatchers.IO) {
            try {
                val bytes = Res.readBytes("files/database/$databaseName")
                databaseFile.parentFile?.mkdirs()
                databaseFile.writeBytes(bytes)
            } catch (e: Exception) {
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
}