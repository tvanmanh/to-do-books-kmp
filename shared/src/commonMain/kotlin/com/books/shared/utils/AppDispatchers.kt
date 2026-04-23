package com.books.shared.utils

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Centralizes coroutine dispatchers so data and domain classes can receive test-friendly schedulers.
 */
data class AppDispatchers(
    val io: CoroutineDispatcher = Dispatchers.Default,
    val computation: CoroutineDispatcher = Dispatchers.Default,
)
