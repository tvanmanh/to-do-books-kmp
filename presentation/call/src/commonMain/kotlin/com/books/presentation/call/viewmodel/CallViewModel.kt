package com.books.presentation.call.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.books.domain.usecase.call.GetCallContactsParams
import com.books.domain.usecase.call.GetCallContactsUseCase
import com.books.presentation.call.state.CallSortOption
import com.books.presentation.call.state.CallUiState
import com.books.shared.constants.AppConstants
import com.books.shared.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for the call screen.
 *
 * It coordinates filtering, sorting, refresh, and incremental page loading for contact outreach.
 */
class CallViewModel(
    private val getContactsUseCase: GetCallContactsUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CallUiState())
    val uiState: StateFlow<CallUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun onFilterChange(value: String) {
        _uiState.value = _uiState.value.copy(
            filter = value,
            currentPage = AppConstants.FIRST_PAGE,
            totalPages = AppConstants.FIRST_PAGE,
            lastSyncAt = null,
            isLoadingMore = false,
        )
        refresh()
    }

    fun onSortChange(value: CallSortOption) {
        _uiState.value = _uiState.value.copy(
            sort = value,
            currentPage = AppConstants.FIRST_PAGE,
            totalPages = AppConstants.FIRST_PAGE,
            lastSyncAt = null,
            isLoadingMore = false,
        )
        refresh()
    }

    fun loadNextPage() {
        val currentState = _uiState.value
        if (currentState.isLoadingMore) return
        if (currentState.data !is Resource.Success) return
        if (currentState.currentPage >= currentState.totalPages) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingMore = true)
            when (
                val result = getContactsUseCase.call(
                    GetCallContactsParams(
                        page = currentState.currentPage + 1,
                        filter = currentState.filter,
                        sort = currentState.sort.name,
                    ),
                )
            ) {
                is Resource.Success -> {
                    val mergedContacts = currentState.data
                        .data
                        .plus(result.data.items)
                        .distinctBy { it.id }
                    _uiState.value = _uiState.value.copy(
                        currentPage = result.data.page,
                        totalPages = result.data.totalPages,
                        lastSyncAt = result.data.lastSyncAt,
                        isLoadingMore = false,
                        data = Resource.Success(mergedContacts),
                    )
                }

                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(isLoadingMore = false)
                }

                else -> {
                    _uiState.value = _uiState.value.copy(isLoadingMore = false)
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                currentPage = AppConstants.FIRST_PAGE,
                totalPages = AppConstants.FIRST_PAGE,
                lastSyncAt = null,
                isLoadingMore = false,
                data = Resource.Loading,
            )
            _uiState.value = when (
                val result = getContactsUseCase.call(
                    GetCallContactsParams(
                        page = AppConstants.FIRST_PAGE,
                        filter = _uiState.value.filter,
                        sort = _uiState.value.sort.name,
                    ),
                )
            ) {
                is Resource.Success -> _uiState.value.copy(
                    currentPage = result.data.page,
                    totalPages = result.data.totalPages,
                    lastSyncAt = result.data.lastSyncAt,
                    data = Resource.Success(result.data.items),
                )

                is Resource.Error -> _uiState.value.copy(data = result)
                Resource.Idle -> _uiState.value.copy(data = Resource.Idle)
                Resource.Loading -> _uiState.value.copy(data = Resource.Loading)
            }
        }
    }
}
