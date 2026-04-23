package com.books.data.database.datasource.model

/**
 * Platform-neutral snapshot of the last recorded sync state.
 *
 * It lets shared repository logic observe sync metadata without depending on Room entities.
 */
data class SyncStateLocalItem(
    val lastSyncAt: Long?,
    val status: String,
)
