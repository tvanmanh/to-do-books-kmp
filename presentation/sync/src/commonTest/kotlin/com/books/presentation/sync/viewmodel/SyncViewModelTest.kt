package com.books.presentation.sync.viewmodel

import com.books.domain.model.data.SyncStatusData
import com.books.domain.model.domain.SyncStateDomain
import com.books.domain.repository.SyncRepository
import com.books.domain.usecase.sync.EnqueueBackgroundSyncUseCase
import com.books.domain.usecase.sync.ObserveSyncStatusUseCase
import com.books.domain.usecase.sync.RunManualSyncUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
/**
 * Covers the sync-screen state stream and the user-triggered sync actions.
 */
class SyncViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    // While collected by the UI, sync status updates should flow through to the exposed state.
    fun statusTracksRepositoryFlow() = runTest {
        val repository = FakeSyncRepository()
        val viewModel = SyncViewModel(
            observeSyncStatusUseCase = ObserveSyncStatusUseCase(repository),
            runManualSyncUseCase = RunManualSyncUseCase(repository),
            enqueueBackgroundSyncUseCase = EnqueueBackgroundSyncUseCase(repository),
        )
        val collectionJob = launch { viewModel.status.collect { } }
        advanceUntilIdle()

        repository.status.value = SyncStatusData(state = SyncStateDomain.SUCCESS.name, pendingItems = 4, message = "done")
        advanceUntilIdle()

        assertEquals(SyncStateDomain.SUCCESS, viewModel.status.value.state)
        assertEquals(4, viewModel.status.value.pendingItems)
        collectionJob.cancel()
    }

    @Test
    // The manual sync action should delegate exactly one request to the repository.
    fun manualSyncDelegatesToRepository() = runTest {
        val repository = FakeSyncRepository()
        val viewModel = SyncViewModel(
            observeSyncStatusUseCase = ObserveSyncStatusUseCase(repository),
            runManualSyncUseCase = RunManualSyncUseCase(repository),
            enqueueBackgroundSyncUseCase = EnqueueBackgroundSyncUseCase(repository),
        )

        viewModel.manualSync()
        advanceUntilIdle()

        assertEquals(1, repository.manualSyncCalls)
    }

    @Test
    // The background sync action should delegate scheduling to the repository.
    fun backgroundSyncDelegatesToRepository() {
        val repository = FakeSyncRepository()
        val viewModel = SyncViewModel(
            observeSyncStatusUseCase = ObserveSyncStatusUseCase(repository),
            runManualSyncUseCase = RunManualSyncUseCase(repository),
            enqueueBackgroundSyncUseCase = EnqueueBackgroundSyncUseCase(repository),
        )

        viewModel.backgroundSync()

        assertEquals(1, repository.backgroundSyncCalls)
    }
}

private class FakeSyncRepository : SyncRepository {
    val status = MutableStateFlow(SyncStatusData())
    var manualSyncCalls = 0
    var backgroundSyncCalls = 0

    override fun observeStatus() = status

    override suspend fun runManualSync(): Result<Unit> {
        manualSyncCalls += 1
        return Result.success(Unit)
    }

    override fun enqueueBackgroundSync() {
        backgroundSyncCalls += 1
    }
}
