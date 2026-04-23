package com.books.di

import android.app.Application
import com.books.data.database.BooksDatabase
import com.books.data.database.buildBooksDatabase
import com.books.data.database.getBooksDatabaseBuilder
import com.books.data.database.initializeBooksDatabaseContext
import com.books.data.database.datasource.BooksDatabaseSeeder
import com.books.data.network.config.BooksNetworkConfig
import com.books.data.network.mock.MockBooksRemoteStore
import com.books.data.repository.sync.BackgroundSyncScheduler
import com.books.data.repository.sync.BackgroundSyncSchedulerImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val targetModule: Module = module {
    single<BooksNetworkConfig> { BooksNetworkConfig.Mock(get<MockBooksRemoteStore>()) }
    single { MockBooksRemoteStore() }
    single { buildBooksDatabase(getBooksDatabaseBuilder()) }
    single<BackgroundSyncScheduler> { BackgroundSyncSchedulerImpl(get()) }
}

fun initializeKoinAndroid(application: Application) {
    initializeBooksDatabaseContext(application)
    if (GlobalContext.getOrNull() == null) {
        startBooksKoin {
            androidContext(application)
        }
    }
}

fun seedDemoDataAndroid() {
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
        GlobalContext.get().get<BooksDatabaseSeeder>().seedDemoDataIfEmpty()
    }
}

actual fun ensureKoinStarted() = Unit
