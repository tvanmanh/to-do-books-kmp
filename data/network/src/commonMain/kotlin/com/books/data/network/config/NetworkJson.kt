package com.books.data.network.config

import kotlinx.serialization.json.Json

internal val booksJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}
