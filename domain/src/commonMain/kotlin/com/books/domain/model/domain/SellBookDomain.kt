package com.books.domain.model.domain

import androidx.compose.runtime.Immutable

@Immutable
data class SellBookDomain(
    val id: String,
    val title: String,
    val author: String,
    val condition: String,
    val price: Double,
    val notes: String,
    val updatedAt: Long,
    val pendingSync: Boolean,
)
