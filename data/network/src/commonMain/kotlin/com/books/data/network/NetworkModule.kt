package com.books.data.network

import com.books.data.network.api.BooksApiService
import com.books.data.network.api.KtorBooksApiService
import com.books.data.network.config.BooksNetworkConfig
import com.books.data.network.config.configureBooksHttpClient
import com.books.data.network.config.createRealBooksHttpClient
import com.books.data.network.mock.createMockBooksEngine
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine

private fun provideMockHttpClient(
    config: BooksNetworkConfig.Mock,
): HttpClient = createBooksHttpClient(
    baseUrl = config.baseUrl,
    engine = createMockBooksEngine(config.store),
)

private fun createBooksHttpClient(
    baseUrl: String,
    engine: HttpClientEngine,
): HttpClient = HttpClient(engine) {
    configureBooksHttpClient(baseUrl)
}

/** Creates the shared Ktor-backed BOOKS API implementation. */
private fun provideBooksApiService(client: HttpClient): BooksApiService = KtorBooksApiService(client)

/** Creates the shared BOOKS API service for either mock or real backends. */
fun provideBooksApiService(
    config: BooksNetworkConfig = BooksNetworkConfig.Mock(),
): BooksApiService = when (config) {
    is BooksNetworkConfig.Mock -> provideBooksApiService(provideMockHttpClient(config))
    is BooksNetworkConfig.Real -> provideBooksApiService(createRealBooksHttpClient(config.baseUrl))
}
