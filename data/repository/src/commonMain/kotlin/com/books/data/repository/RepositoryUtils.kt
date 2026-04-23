package com.books.data.repository

import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.utils.io.errors.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlin.math.min

/**
 * Runs a remote operation with timeout and bounded retry classification.
 *
 * Retries are limited to transient transport failures, timeouts, and retryable HTTP statuses.
 * Validation, authentication, conflict, and other deterministic `4xx` failures fail fast.
 */
suspend fun <T> retryWithTimeout(
    retries: Int = 3,
    timeoutMillis: Long = 10_000,
    block: suspend () -> T,
): T {
    var lastError: Throwable? = null
    repeat(retries) { attempt ->
        runCatching {
            return withTimeout(timeoutMillis) { block() }
        }.onFailure {
            lastError = it
            if (!it.isRetryableFailure() || attempt >= retries - 1) throw it
            delay(it.retryDelayMillis(attempt))
        }
    }
    throw (lastError ?: IllegalStateException("Unknown error"))
}

private fun Throwable.isRetryableFailure(): Boolean = when (this) {
    is TimeoutCancellationException,
    is HttpRequestTimeoutException,
    is IOException,
    -> true

    is ResponseException -> response.status.isRetryableHttpStatus()

    else -> false
}

private fun HttpStatusCode.isRetryableHttpStatus(): Boolean {
    return isRetryableHttpStatusCode(value)
}

internal fun isRetryableHttpStatusCode(value: Int): Boolean {
    return value == TOO_MANY_REQUESTS ||
        value == SERVICE_UNAVAILABLE ||
        value in SERVER_ERROR_RANGE
}

private fun Throwable.retryDelayMillis(attempt: Int): Long {
    val retryAfterDelay = (this as? ResponseException)
        ?.response
        ?.headers
        ?.get(HttpHeaders.RetryAfter)
        ?.toLongOrNull()
        ?.let { seconds -> seconds * MILLIS_PER_SECOND }

    return retryAfterDelay ?: min(
        DEFAULT_RETRY_DELAY_MILLIS * (attempt + 1),
        MAX_RETRY_DELAY_MILLIS,
    )
}

private const val DEFAULT_RETRY_DELAY_MILLIS = 300L
private const val MAX_RETRY_DELAY_MILLIS = 2_000L
private const val MILLIS_PER_SECOND = 1_000L
private const val TOO_MANY_REQUESTS = 429
private const val SERVICE_UNAVAILABLE = 503
private val SERVER_ERROR_RANGE = 500..599
