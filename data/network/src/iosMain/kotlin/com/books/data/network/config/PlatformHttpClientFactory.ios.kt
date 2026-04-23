package com.books.data.network.config

import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin

internal actual fun createRealBooksHttpClient(
    baseUrl: String,
): HttpClient = HttpClient(Darwin) {
    configureBooksHttpClient(baseUrl)
}
