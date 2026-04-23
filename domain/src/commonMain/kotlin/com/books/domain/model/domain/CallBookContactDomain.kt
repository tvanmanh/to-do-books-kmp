package com.books.domain.model.domain

import androidx.compose.runtime.Immutable

@Immutable
data class CallBookContactDomain(
    val id: String,
    val name: String,
    val genre: String,
    val phone: String,
    val priority: Int,
)
