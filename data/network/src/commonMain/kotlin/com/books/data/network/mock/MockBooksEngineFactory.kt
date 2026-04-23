package com.books.data.network.mock

import com.books.data.network.api.KtorBooksApiService
import com.books.data.network.config.booksJson
import com.books.shared.constants.AppConstants
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.encodeToString

/** Builds the shared mock engine used by both Android and iOS demo flows. */
fun createMockBooksEngine(
    store: MockBooksRemoteStore,
): MockEngine = MockEngine { request ->
    respond(
        content = resolveMockResponseBody(request, store),
        status = HttpStatusCode.OK,
        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
    )
}

private fun resolveMockResponseBody(
    request: io.ktor.client.request.HttpRequestData,
    store: MockBooksRemoteStore,
): String = when {
    request.url.encodedPath == "/contacts" -> booksJson.encodeToString(
        store.contactPage(
            page = request.url.parameters["page"]?.toIntOrNull() ?: AppConstants.FIRST_PAGE,
            filter = request.url.parameters["filter"].orEmpty(),
            sort = request.url.parameters["sort"].orEmpty(),
        ),
    )

    request.url.encodedPath == "/catalog" -> booksJson.encodeToString(
        store.catalog(
            query = request.url.parameters["query"].orEmpty(),
            sort = request.url.parameters["sort"].orEmpty(),
        ),
    )

    request.url.encodedPath.startsWith("/catalog/") -> booksJson.encodeToString(
        store.detail(request.url.encodedPath.substringAfterLast('/')),
    )

    request.url.encodedPath == "/sync/wishlist" -> booksJson.encodeToString(
        store.syncResponse(
            request.headers[KtorBooksApiService.MOCK_ITEM_COUNT_HEADER]?.toIntOrNull() ?: 1,
        ),
    )

    request.url.encodedPath == "/sync/sell" -> booksJson.encodeToString(
        store.syncResponse(
            request.headers[KtorBooksApiService.MOCK_ITEM_COUNT_HEADER]?.toIntOrNull() ?: 1,
        ),
    )

    else -> "{}"
}
