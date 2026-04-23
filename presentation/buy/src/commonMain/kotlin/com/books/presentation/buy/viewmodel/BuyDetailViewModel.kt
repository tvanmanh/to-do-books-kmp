package com.books.presentation.buy.viewmodel

import androidx.lifecycle.ViewModel
import com.books.domain.usecase.buy.ObserveBuyDetailUseCase

/**
 * ViewModel for the buy-detail screen.
 *
 * It keeps the screen dependent on presentation state instead of directly
 * invoking domain use cases from composables.
 */
class BuyDetailViewModel(
    bookId: String,
    observeDetailUseCase: ObserveBuyDetailUseCase,
) : ViewModel() {
    val detail = observeDetailUseCase.call(bookId)
}
