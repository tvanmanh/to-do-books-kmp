package com.books.data.repository.ext

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

suspend fun <T> Flow<T>.collectFirst(): T = first()
