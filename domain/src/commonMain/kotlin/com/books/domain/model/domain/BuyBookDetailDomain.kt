package com.books.domain.model.domain

import androidx.compose.runtime.Immutable

@Immutable
data class BuyBookDetailDomain(
    val book: BuyBookDomain,
    val description: String,
    val stock: Int,
    val remoteUpdatedAt: Long,
)
