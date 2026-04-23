package com.books.presentation.buy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.books.domain.model.domain.BuySortOptionDomain
import com.books.domain.usecase.buy.ObserveBuyCatalogParams
import com.books.domain.usecase.buy.ObserveBuyCatalogUseCase
import com.books.domain.usecase.buy.ToggleWishlistUseCase
import com.books.presentation.buy.state.BuyUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the buy catalog screen.
 *
 * It owns search, sort, wishlist filtering, and wishlist toggle actions for the catalog flow.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class BuyViewModel(
    private val observeCatalogUseCase: ObserveBuyCatalogUseCase,
    private val toggleWishlistUseCase: ToggleWishlistUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(BuyUiState())
    val uiState: StateFlow<BuyUiState> = _uiState.asStateFlow()

    val catalog = uiState.flatMapLatest { controls ->
        observeCatalogUseCase.call(
            ObserveBuyCatalogParams(
                query = controls.query,
                sort = controls.sort,
            ),
        )
    }

    fun updateQuery(query: String) = _uiState.update { it.copy(query = query) }

    fun updateSort(sort: BuySortOptionDomain) = _uiState.update { it.copy(sort = sort) }

    fun updateWishlistOnly(showWishlistOnly: Boolean) = _uiState.update {
        it.copy(showWishlistOnly = showWishlistOnly)
    }

    fun toggleWishlist(id: String) {
        viewModelScope.launch { toggleWishlistUseCase.call(id) }
    }
}
