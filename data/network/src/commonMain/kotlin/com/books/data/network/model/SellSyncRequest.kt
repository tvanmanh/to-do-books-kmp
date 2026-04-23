package com.books.data.network.model

import kotlinx.serialization.Serializable

@Serializable
data class SellSyncRequest(
    val items: List<SellBookSyncDto>,
    val lastSyncAt: Long?,
)
