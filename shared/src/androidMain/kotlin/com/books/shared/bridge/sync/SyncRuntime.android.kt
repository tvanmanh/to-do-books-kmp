package com.books.shared.bridge.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val PREFS_NAME = "books.sync.runtime"

fun initializeSyncRuntime(context: Context) {
    AndroidSyncEnvironment.appContext = context.applicationContext
}

actual object SyncRuntime {
    actual fun loadLastSyncLabel(): String {
        val context = AndroidSyncEnvironment.appContext ?: return "Never"
        return context
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(LAST_SYNC_KEY, "Never")
            ?: "Never"
    }

    actual fun recordSync(): String {
        val context = AndroidSyncEnvironment.appContext ?: return "Never"
        val label = formatNow()
        context
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(LAST_SYNC_KEY, label)
            .apply()
        return label
    }

    actual fun ensureAutomaticSync() {
        // Android schedules the real periodic sync from :app where the full DI graph is available.
        // This shared runtime still exists for the common bootstrap contract used by composeApp.
    }
}

private object AndroidSyncEnvironment {
    var appContext: Context? = null
}

private fun formatNow(): String {
    return SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()).format(Date())
}

class BooksSyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        SyncRuntime.recordSync()
        return Result.success()
    }
}
