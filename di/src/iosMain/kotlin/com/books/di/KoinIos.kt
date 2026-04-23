package com.books.di

import com.books.data.database.BooksDatabase
import com.books.data.database.buildBooksDatabase
import com.books.data.database.datasource.BooksDatabaseSeeder
import com.books.data.database.datasource.SyncStateLocalDataSource
import com.books.data.database.getBooksDatabaseBuilder
import com.books.data.network.config.BooksNetworkConfig
import com.books.data.network.mock.MockBooksRemoteStore
import com.books.data.repository.sync.BackgroundSyncScheduler
import com.books.data.repository.sync.BackgroundSyncSchedulerImpl
import com.books.domain.repository.SyncRepository
import com.books.shared.bridge.network.NetworkMonitor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

actual val targetModule: Module = module {
    single { MockBooksRemoteStore() }
    single<BooksNetworkConfig> { BooksNetworkConfig.Mock(get<MockBooksRemoteStore>()) }
    single { buildBooksDatabase(getBooksDatabaseBuilder()) }
    single<BackgroundSyncScheduler> { BackgroundSyncSchedulerImpl() }
}

actual fun ensureKoinStarted() {
    if (KoinPlatform.getKoinOrNull() == null) {
        startBooksKoin()
        iosBridgeScope.launch {
            KoinPlatform.getKoin().get<BooksDatabaseSeeder>().seedDemoDataIfEmpty()
        }
    }
}

private val iosBridgeScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

fun updateIosOnlineStatus(isOnline: Boolean) {
    NetworkMonitor.updateStatus(isOnline)
}

fun recordIosBackgroundSync(timestampMillis: Long) {
    iosBridgeScope.launch {
        KoinPlatform.getKoin().get<SyncStateLocalDataSource>()
            .saveSyncState(lastSyncAt = timestampMillis, status = "SUCCESS")
    }
}

fun performIosBackgroundSync() {
    ensureKoinStarted()
    iosBridgeScope.launch {
        KoinPlatform.getKoin().get<SyncRepository>().runManualSync()
    }
}
