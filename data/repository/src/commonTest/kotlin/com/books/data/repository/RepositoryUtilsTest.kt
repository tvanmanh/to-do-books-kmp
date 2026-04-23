package com.books.data.repository

import io.ktor.utils.io.errors.IOException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Verifies the shared remote retry policy used by repository network calls.
 */
class RepositoryUtilsTest {
    @Test
    fun retryableHttpStatusCodesIncludeTemporaryServerAndRateLimitFailures() {
        assertTrue(isRetryableHttpStatusCode(500))
        assertTrue(isRetryableHttpStatusCode(502))
        assertTrue(isRetryableHttpStatusCode(503))
        assertTrue(isRetryableHttpStatusCode(599))
        assertTrue(isRetryableHttpStatusCode(429))
    }

    @Test
    fun retryableHttpStatusCodesExcludeValidationAuthNotFoundAndConflictFailures() {
        assertFalse(isRetryableHttpStatusCode(400))
        assertFalse(isRetryableHttpStatusCode(401))
        assertFalse(isRetryableHttpStatusCode(403))
        assertFalse(isRetryableHttpStatusCode(404))
        assertFalse(isRetryableHttpStatusCode(409))
        assertFalse(isRetryableHttpStatusCode(422))
    }

    @Test
    fun retryWithTimeoutRetriesTemporaryTransportFailures() = runTest {
        var attempts = 0

        val result = retryWithTimeout(retries = 2) {
            attempts += 1
            if (attempts == 1) throw IOException("temporary disconnect")
            "ok"
        }

        assertEquals("ok", result)
        assertEquals(2, attempts)
    }
}
