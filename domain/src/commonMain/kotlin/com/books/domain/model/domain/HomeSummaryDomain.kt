package com.books.domain.model.domain

import androidx.compose.runtime.Immutable

@Immutable
data class HomeSummaryDomain(
    val toCallCount: Int,
    val wishlistCount: Int,
    val sellCount: Int,
    val isOnline: Boolean,
    val syncFailed: Boolean = false,
)
