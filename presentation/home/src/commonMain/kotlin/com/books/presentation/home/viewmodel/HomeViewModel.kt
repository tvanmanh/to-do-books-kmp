package com.books.presentation.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.books.domain.model.domain.HomeSummaryDomain
import com.books.domain.usecase.home.ObserveHomeSummaryUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/**
 * ViewModel for the home screen.
 *
 * It exposes the dashboard summary used for counters, sync attention, and navigation badges.
 */
class HomeViewModel(
    observeHomeSummaryUseCase: ObserveHomeSummaryUseCase,
) : ViewModel() {
    val summary: StateFlow<HomeSummaryDomain> = observeHomeSummaryUseCase.call()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeSummaryDomain(0, 0, 0, true, false),
        )
}
