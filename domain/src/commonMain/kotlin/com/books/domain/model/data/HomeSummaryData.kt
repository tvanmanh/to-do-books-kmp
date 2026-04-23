package com.books.domain.model.data

data class HomeSummaryData(
    val toCallCount: Int,
    val wishlistCount: Int,
    val sellCount: Int,
    val isOnline: Boolean,
    val syncFailed: Boolean = false,
)
