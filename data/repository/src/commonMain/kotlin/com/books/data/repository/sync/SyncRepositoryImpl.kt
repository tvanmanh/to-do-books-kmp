package com.books.data.repository.sync

import com.books.data.database.datasource.SellBookLocalDataSource
import com.books.data.database.datasource.SyncStateLocalDataSource
import com.books.data.network.datasource.BooksRemoteDataSource
import com.books.data.network.model.SellBookSyncDto
import com.books.data.repository.retryWithTimeout
import com.books.domain.model.data.SyncStatusData
import com.books.domain.model.domain.SyncStateDomain
import com.books.domain.repository.SyncRepository
import com.books.shared.bridge.network.NetworkMonitor
import com.books.shared.rsc.strings.StringsApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Synchronization coordinator for pending sell-listing changes.
 *
 * It exposes sync status, runs foreground sync requests, and schedules background work.
 */
class SyncRepositoryImpl(
    private val sellBookLocalDataSource: SellBookLocalDataSource,
    private val syncStateLocalDataSource: SyncStateLocalDataSource,
    private val remote: BooksRemoteDataSource,
    private val backgroundSyncScheduler: BackgroundSyncScheduler,
) : SyncRepository {
    private val status = MutableStateFlow(SyncStatusData())
    private val networkStatus = MutableStateFlow(NetworkMonitor.currentStatus())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    init {
        NetworkMonitor.startObserving { isOnline -> networkStatus.value = isOnline }
        scope.launch {
            combine(
                sellBookLocalDataSource.observeSellBooks(),
                syncStateLocalDataSource.observeSyncState(),
                networkStatus,
            ) { sellBooks, sync, isOnline ->
                val syncState = sync?.status
                    ?.let { runCatching { SyncStateDomain.valueOf(it) }.getOrDefault(SyncStateDomain.IDLE) }
                    ?: SyncStateDomain.IDLE
                val pendingSellItems = sellBooks.count { it.pendingSync }
                SyncStatusData(
                    state = if (isOnline) syncState.name else SyncStateDomain.ERROR.name,
                    lastSyncAt = sync?.lastSyncAt,
                    pendingItems = pendingSellItems,
                    message = if (isOnline) {
                        syncState.displayMessage()
                    } else {
                        StringsApp.syncManualBlockedMessage
                    },
                )
            }.collect(status::emit)
        }
    }

    override fun observeStatus(): Flow<SyncStatusData> = status

    override suspend fun runManualSync(): Result<Unit> {
        if (!networkStatus.value) {
            return Result.failure(IllegalStateException(StringsApp.syncManualBlockedMessage))
        }
        return runCatching {
            val previousSyncAt = status.value.lastSyncAt
            syncStateLocalDataSource.saveSyncState(lastSyncAt = previousSyncAt, status = SyncStateDomain.RUNNING.name)
            val pendingBooks = sellBookLocalDataSource.pendingSellBooks(limit = 50)
            val syncResult = retryWithTimeout {
                remote.syncSellBooks(
                    items = pendingBooks.map {
                        SellBookSyncDto(
                            id = it.id,
                            title = it.title,
                            author = it.author,
                            condition = it.condition,
                            price = it.price,
                            notes = it.notes,
                            updatedAt = it.updatedAt,
                        )
                    },
                    lastSyncAt = previousSyncAt,
                )
            }
            sellBookLocalDataSource.markSellBooksSynced(
                ids = pendingBooks.map { it.id },
                syncedAt = syncResult.syncedAt,
            )
            val finalState = if (syncResult.conflictedIds.isEmpty()) SyncStateDomain.SUCCESS else SyncStateDomain.CONFLICT
            syncStateLocalDataSource.saveSyncState(syncResult.syncedAt, finalState.name)
        }.onFailure {
            syncStateLocalDataSource.saveSyncState(status.value.lastSyncAt, SyncStateDomain.ERROR.name)
        }
    }

    override fun enqueueBackgroundSync() = backgroundSyncScheduler.enqueue()

    private fun SyncStateDomain.displayMessage(): String = when (this) {
        SyncStateDomain.SUCCESS -> StringsApp.syncManualSuccessMessage
        SyncStateDomain.ERROR -> StringsApp.syncFailedMessage
        SyncStateDomain.CONFLICT -> StringsApp.listingUpdatedMessage
        SyncStateDomain.RUNNING -> StringsApp.loadingCatalog
        SyncStateDomain.IDLE -> StringsApp.syncAutoMessage
    }
}
