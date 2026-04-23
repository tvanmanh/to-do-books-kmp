package com.books.domain.adapter

import com.books.domain.model.data.HomeSummaryData
import com.books.domain.model.domain.HomeSummaryDomain

fun HomeSummaryData.toDomain(): HomeSummaryDomain = HomeSummaryDomain(
    toCallCount = toCallCount,
    wishlistCount = wishlistCount,
    sellCount = sellCount,
    isOnline = isOnline,
    syncFailed = syncFailed,
)
