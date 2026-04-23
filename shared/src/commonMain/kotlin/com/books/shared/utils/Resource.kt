package com.books.shared.utils

import androidx.compose.runtime.Immutable

/**
 * Represents loading, success, empty, and error states returned by shared use cases.
 */
@Immutable
sealed interface Resource<out T> {
    data object Idle : Resource<Nothing>
    data object Loading : Resource<Nothing>
    data class Success<T>(val data: T) : Resource<T>
    data class Error(val message: String, val canRetry: Boolean = true) : Resource<Nothing>
}
