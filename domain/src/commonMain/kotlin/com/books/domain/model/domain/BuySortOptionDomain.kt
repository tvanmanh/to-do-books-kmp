package com.books.domain.model.domain

import com.books.shared.rsc.strings.StringsApp

enum class BuySortOptionDomain {
    TITLE,
    AUTHOR,
    PRICE_ASC,
    PRICE_DESC,
    ;

    fun displayName(): String = when (this) {
        TITLE -> StringsApp.titleLabel
        AUTHOR -> StringsApp.authorLabel
        PRICE_ASC -> StringsApp.priceLowToHigh
        PRICE_DESC -> StringsApp.priceHighToLow
    }
}
