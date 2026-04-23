package com.books.domain.model.data

data class SyncStatusData(
    val state: String = "IDLE",
    val lastSyncAt: Long? = null,
    val pendingItems: Int = 0,
    val message: String = "Ready",
)
