package com.books.app.background

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.books.domain.repository.SyncRepository
import org.koin.java.KoinJavaComponent.getKoin
import java.util.concurrent.TimeUnit

private const val WORK_NAME = "books-periodic-sync"

/**
 * Android application-level periodic sync worker.
 *
 * It lives in `:app` so it can depend on the initialized DI graph without
 * pushing sync orchestration responsibilities down into `:shared`.
 */
class BooksAutomaticSyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val repository = getKoin().get<SyncRepository>()
        return repository.runManualSync()
            .fold(
                onSuccess = { Result.success() },
                onFailure = { Result.retry() },
            )
    }
}

fun scheduleAutomaticSync(context: Context) {
    val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()
    val request = PeriodicWorkRequestBuilder<BooksAutomaticSyncWorker>(15, TimeUnit.MINUTES)
        .setConstraints(constraints)
        .build()

    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        WORK_NAME,
        ExistingPeriodicWorkPolicy.UPDATE,
        request,
    )
}
