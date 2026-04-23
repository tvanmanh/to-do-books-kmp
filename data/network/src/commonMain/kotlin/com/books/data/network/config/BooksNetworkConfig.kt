package com.books.data.network.config

import com.books.data.network.mock.MockBooksRemoteStore
import com.books.shared.constants.AppConstants

/**
 * Declares which backend the shared Ktor client should talk to.
 *
 * The app uses [Mock] today, but switching to [Real] later should only require
 * updating DI/config wiring rather than rewriting datasource or API code.
 */
sealed interface BooksNetworkConfig {
    data class Mock(
        val store: MockBooksRemoteStore = MockBooksRemoteStore(),
        val baseUrl: String = AppConstants.BOOKS_BASE_URL,
    ) : BooksNetworkConfig

    data class Real(
        val baseUrl: String = AppConstants.BOOKS_BASE_URL,
    ) : BooksNetworkConfig
}
