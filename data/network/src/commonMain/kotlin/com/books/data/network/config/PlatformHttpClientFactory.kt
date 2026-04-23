package com.books.data.network.config

import io.ktor.client.HttpClient

internal expect fun createRealBooksHttpClient(
    baseUrl: String,
): HttpClient
