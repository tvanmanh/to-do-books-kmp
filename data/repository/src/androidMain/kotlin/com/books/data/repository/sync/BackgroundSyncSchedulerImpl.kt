package com.books.data.repository.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.books.data.repository.BooksSyncWorker

class BackgroundSyncSchedulerImpl(
    private val context: Context,
) : BackgroundSyncScheduler {
    override fun enqueue() {
        val request = OneTimeWorkRequestBuilder<BooksSyncWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build(),
            )
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork("books-sync", ExistingWorkPolicy.KEEP, request)
    }
}
