package com.books.presentation.sync.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.books.domain.model.domain.SyncStatusDomain
import com.books.domain.usecase.sync.EnqueueBackgroundSyncUseCase
import com.books.domain.usecase.sync.ObserveSyncStatusUseCase
import com.books.domain.usecase.sync.RunManualSyncUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for the sync screen.
 *
 * It exposes sync status and triggers manual or background sync work through domain use cases.
 */
class SyncViewModel(
    observeSyncStatusUseCase: ObserveSyncStatusUseCase,
    private val runManualSyncUseCase: RunManualSyncUseCase,
    private val enqueueBackgroundSyncUseCase: EnqueueBackgroundSyncUseCase,
) : ViewModel() {
    val status: StateFlow<SyncStatusDomain> = observeSyncStatusUseCase.call()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SyncStatusDomain())

    fun manualSync() {
        viewModelScope.launch { runManualSyncUseCase.call() }
    }

    fun backgroundSync() = enqueueBackgroundSyncUseCase.call()
}
