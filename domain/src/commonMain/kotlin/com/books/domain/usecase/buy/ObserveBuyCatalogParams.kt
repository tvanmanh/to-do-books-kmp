package com.books.domain.usecase.buy

import com.books.domain.model.domain.BuySortOptionDomain

data class ObserveBuyCatalogParams(
    val query: String,
    val sort: BuySortOptionDomain,
)
