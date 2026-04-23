package com.books.domain.usecase.sync

import com.books.domain.repository.SyncRepository
import com.books.domain.usecase.SuspendNoInputUseCase

class RunManualSyncUseCase(
    private val repository: SyncRepository,
) : SuspendNoInputUseCase<Result<Unit>> {
    override suspend fun call() = repository.runManualSync()
}
