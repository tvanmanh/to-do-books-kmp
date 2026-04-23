package com.books.presentation.buy.state

import androidx.compose.runtime.Immutable
import com.books.domain.model.domain.BuySortOptionDomain

@Immutable
data class BuyUiState(
    val query: String = "",
    val sort: BuySortOptionDomain = BuySortOptionDomain.TITLE,
    val showWishlistOnly: Boolean = false,
)
