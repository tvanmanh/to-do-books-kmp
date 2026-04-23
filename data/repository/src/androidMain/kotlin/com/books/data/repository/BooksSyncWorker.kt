package com.books.data.repository

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.books.domain.repository.SyncRepository
import org.koin.java.KoinJavaComponent.getKoin

/** WorkManager entry point for background sync execution. */
class BooksSyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    /** Resolves the sync repository from DI and performs one sync attempt. */
    override suspend fun doWork(): Result {
        val repository = getKoin().get<SyncRepository>()
        return repository.runManualSync()
            .fold(
                onSuccess = { Result.success() },
                onFailure = { Result.retry() },
            )
    }
}
