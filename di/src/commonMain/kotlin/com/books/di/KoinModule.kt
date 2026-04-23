package com.books.di

import com.books.data.database.BooksDatabase
import com.books.data.database.dao.SellBookDao
import com.books.data.database.dao.SyncStateDao
import com.books.data.database.dao.WishlistDao
import com.books.data.database.datasource.BooksDatabaseSeeder
import com.books.data.database.datasource.SellBookLocalDataSource
import com.books.data.database.datasource.SellBookLocalDataSourceImpl
import com.books.data.database.datasource.SyncStateLocalDataSource
import com.books.data.database.datasource.SyncStateLocalDataSourceImpl
import com.books.data.database.datasource.WishlistLocalDataSource
import com.books.data.database.datasource.WishlistLocalDataSourceImpl
import com.books.data.network.config.BooksNetworkConfig
import com.books.data.network.api.BooksApiService
import com.books.data.network.datasource.BooksRemoteDataSource
import com.books.data.network.datasource.BooksRemoteDataSourceImpl
import com.books.data.network.provideBooksApiService
import com.books.data.repository.buy.BuyRepositoryImpl
import com.books.data.repository.call.CallRepositoryImpl
import com.books.data.repository.home.HomeRepositoryImpl
import com.books.data.repository.sell.SellRepositoryImpl
import com.books.data.repository.sync.SyncRepositoryImpl
import com.books.domain.repository.BuyRepository
import com.books.domain.repository.CallRepository
import com.books.domain.repository.HomeRepository
import com.books.domain.repository.SellRepository
import com.books.domain.repository.SyncRepository
import com.books.domain.usecase.buy.ObserveBuyCatalogUseCase
import com.books.domain.usecase.buy.ObserveBuyDetailUseCase
import com.books.domain.usecase.buy.ToggleWishlistUseCase
import com.books.domain.usecase.call.GetCallContactsUseCase
import com.books.domain.usecase.home.ObserveHomeSummaryUseCase
import com.books.domain.usecase.sell.DeleteSellBooksUseCase
import com.books.domain.usecase.sell.ObserveSellBooksUseCase
import com.books.domain.usecase.sell.SaveSellBookUseCase
import com.books.domain.usecase.sell.UndoSellDeleteUseCase
import com.books.domain.usecase.sync.EnqueueBackgroundSyncUseCase
import com.books.domain.usecase.sync.ObserveSyncStatusUseCase
import com.books.domain.usecase.sync.RunManualSyncUseCase
import com.books.presentation.buy.viewmodel.BuyDetailViewModel
import com.books.presentation.buy.viewmodel.BuyViewModel
import com.books.presentation.call.viewmodel.CallViewModel
import com.books.presentation.home.viewmodel.HomeViewModel
import com.books.presentation.sell.viewmodel.SellViewModel
import com.books.presentation.sync.viewmodel.SyncViewModel
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

private val dataModule = module {
    single<WishlistDao> { get<BooksDatabase>().wishlistDao() }
    single<SellBookDao> { get<BooksDatabase>().sellBookDao() }
    single<SyncStateDao> { get<BooksDatabase>().syncStateDao() }

    single<WishlistLocalDataSource> { WishlistLocalDataSourceImpl(get()) }
    single<SellBookLocalDataSource> { SellBookLocalDataSourceImpl(get()) }
    single<SyncStateLocalDataSource> { SyncStateLocalDataSourceImpl(get()) }
    single { BooksDatabaseSeeder(get(), get()) }
    single<BooksApiService> { provideBooksApiService(get<BooksNetworkConfig>()) }
    single<BooksRemoteDataSource> { BooksRemoteDataSourceImpl(get()) }

    single<CallRepository> { CallRepositoryImpl(get()) }
    single<BuyRepository> { BuyRepositoryImpl(get(), get()) }
    single<SellRepository> { SellRepositoryImpl(get()) }
    single<SyncRepository> { SyncRepositoryImpl(get(), get(), get(), get()) }
    single<HomeRepository> { HomeRepositoryImpl(get(), get(), get(), get()) }
}

private val useCaseModule = module {
    single { ObserveHomeSummaryUseCase(get()) }
    single { GetCallContactsUseCase(get()) }
    single { ObserveBuyCatalogUseCase(get()) }
    single { ObserveBuyDetailUseCase(get()) }
    single { ToggleWishlistUseCase(get()) }
    single { SaveSellBookUseCase(get()) }
    single { ObserveSellBooksUseCase(get()) }
    single { DeleteSellBooksUseCase(get()) }
    single { UndoSellDeleteUseCase(get()) }
    single { ObserveSyncStatusUseCase(get()) }
    single { RunManualSyncUseCase(get()) }
    single { EnqueueBackgroundSyncUseCase(get()) }
}

private val viewModelModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::CallViewModel)
    viewModelOf(::BuyViewModel)
    viewModelOf(::BuyDetailViewModel)
    viewModelOf(::SellViewModel)
    viewModelOf(::SyncViewModel)
}

expect val targetModule: Module

internal fun startBooksKoin(
    config: (KoinApplication.() -> Unit)? = null,
) {
    startKoin {
        config?.invoke(this)
        modules(dataModule, useCaseModule, viewModelModule, targetModule)
    }
}

expect fun ensureKoinStarted()
