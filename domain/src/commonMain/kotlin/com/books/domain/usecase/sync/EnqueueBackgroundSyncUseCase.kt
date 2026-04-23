package com.books.domain.usecase.sync

import com.books.domain.repository.SyncRepository
import com.books.domain.usecase.NoInputUseCase

class EnqueueBackgroundSyncUseCase(
    private val repository: SyncRepository,
) : NoInputUseCase<Unit> {
    override fun call() = repository.enqueueBackgroundSync()
}
