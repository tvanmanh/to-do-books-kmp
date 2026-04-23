package com.books.domain.model.domain

import androidx.compose.runtime.Immutable

@Immutable
data class BuyBookDomain(
    val id: String,
    val title: String,
    val author: String,
    val genre: String,
    val price: Double,
    val rating: Double,
    val isWishlisted: Boolean,
) 
