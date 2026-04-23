package com.books.data.network.model

import kotlinx.serialization.Serializable

@Serializable
data class SyncResponseDto(
    val syncedCount: Int,
    val conflictedIds: List<String>,
    val syncedAt: Long,
)
