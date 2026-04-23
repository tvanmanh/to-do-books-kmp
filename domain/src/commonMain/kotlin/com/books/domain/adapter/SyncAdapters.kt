package com.books.domain.adapter

import com.books.domain.model.data.SyncStatusData
import com.books.domain.model.domain.SyncStateDomain
import com.books.domain.model.domain.SyncStatusDomain

fun SyncStatusData.toDomain(): SyncStatusDomain = SyncStatusDomain(
    state = runCatching { SyncStateDomain.valueOf(state) }.getOrDefault(SyncStateDomain.IDLE),
    lastSyncAt = lastSyncAt,
    pendingItems = pendingItems,
    message = message,
)
