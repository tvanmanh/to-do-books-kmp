package com.books.domain.usecase.sync

import com.books.domain.adapter.toDomain
import com.books.domain.model.domain.SyncStatusDomain
import com.books.domain.repository.SyncRepository
import com.books.domain.usecase.NoInputUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveSyncStatusUseCase(
    private val repository: SyncRepository,
) : NoInputUseCase<Flow<SyncStatusDomain>> {
    override fun call(): Flow<SyncStatusDomain> = repository.observeStatus().map { status -> status.toDomain() }
}
