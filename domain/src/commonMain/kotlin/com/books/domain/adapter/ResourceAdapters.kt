package com.books.domain.adapter

import com.books.shared.utils.Resource

inline fun <T, R> Resource<T>.mapData(transform: (T) -> R): Resource<R> = when (this) {
    is Resource.Success -> Resource.Success(transform(data))
    is Resource.Error -> Resource.Error(message = message, canRetry = canRetry)
    Resource.Idle -> Resource.Idle
    Resource.Loading -> Resource.Loading
}
