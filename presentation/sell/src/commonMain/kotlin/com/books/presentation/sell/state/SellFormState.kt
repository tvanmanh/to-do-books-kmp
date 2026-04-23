package com.books.presentation.sell.state

import androidx.compose.runtime.Immutable

@Immutable
data class SellFormState(
    val id: String? = null,
    val title: String = "",
    val author: String = "",
    val condition: String = "",
    val price: String = "",
    val notes: String = "",
    val message: String? = null,
)
