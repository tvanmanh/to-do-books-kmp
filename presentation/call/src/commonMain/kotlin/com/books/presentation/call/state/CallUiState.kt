package com.books.presentation.call.state

import androidx.compose.runtime.Immutable
import com.books.domain.model.domain.CallBookContactDomain
import com.books.shared.constants.AppConstants
import com.books.shared.utils.Resource

@Immutable
data class CallUiState(
    val filter: String = "",
    val sort: CallSortOption = CallSortOption.NAME,
    val currentPage: Int = AppConstants.FIRST_PAGE,
    val totalPages: Int = AppConstants.FIRST_PAGE,
    val lastSyncAt: Long? = null,
    val isLoadingMore: Boolean = false,
    val data: Resource<List<CallBookContactDomain>> = Resource.Idle,
)
