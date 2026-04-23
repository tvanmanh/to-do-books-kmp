package com.books.domain.usecase.call

data class GetCallContactsParams(
    val page: Int,
    val filter: String,
    val sort: String,
)
