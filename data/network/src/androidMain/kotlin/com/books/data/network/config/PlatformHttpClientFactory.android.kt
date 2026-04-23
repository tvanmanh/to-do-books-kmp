package com.books.data.network.config

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp

internal actual fun createRealBooksHttpClient(
    baseUrl: String,
): HttpClient = HttpClient(OkHttp) {
    configureBooksHttpClient(baseUrl)
}
