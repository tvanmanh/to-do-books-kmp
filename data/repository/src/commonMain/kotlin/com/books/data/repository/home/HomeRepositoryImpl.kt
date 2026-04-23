package com.books.data.repository.home

import com.books.data.database.datasource.SellBookLocalDataSource
import com.books.data.database.datasource.SyncStateLocalDataSource
import com.books.data.database.datasource.WishlistLocalDataSource
import com.books.data.network.datasource.BooksRemoteDataSource
import com.books.domain.model.data.HomeSummaryData
import com.books.domain.model.domain.SyncStateDomain
import com.books.domain.repository.HomeRepository
import com.books.shared.bridge.notifications.ServerUpdateNotifier
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive

/** Aggregates summary information for the home screen entry cards. */
class HomeRepositoryImpl(
    private val wishlistLocalDataSource: WishlistLocalDataSource,
    private val sellBookLocalDataSource: SellBookLocalDataSource,
    private val syncStateLocalDataSource: SyncStateLocalDataSource,
    private val remote: BooksRemoteDataSource,
) : HomeRepository {
    override fun observeSummary(): Flow<HomeSummaryData> = combine(
        observeRemoteContactCount(),
        wishlistLocalDataSource.observeWishlistIds(),
        sellBookLocalDataSource.observeSellBooks(),
        syncStateLocalDataSource.observeSyncState(),
    ) { toCallCount, wishlist, sellBooks, sync ->
        HomeSummaryData(
            toCallCount = toCallCount,
            wishlistCount = wishlist.size,
            sellCount = sellBooks.size,
            isOnline = remote.isOnline,
            syncFailed = sync?.status == SyncStateDomain.ERROR.name,
        )
    }

    private fun observeRemoteContactCount(): Flow<Int> = flow {
        var previousCount = remote.contactCount()
        emit(previousCount)
        while (currentCoroutineContext().isActive) {
            delay(HOME_COUNTER_POLL_MILLIS)
            val latestCount = remote.contactCount()
            if (latestCount > previousCount) {
                ServerUpdateNotifier.notifyNewContacts(
                    newItems = latestCount - previousCount,
                    totalItems = latestCount,
                )
            }
            previousCount = latestCount
            emit(latestCount)
        }
    }

    private companion object {
        const val HOME_COUNTER_POLL_MILLIS = 15_000L
    }
}
