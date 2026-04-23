package com.books.data.network.model

import kotlinx.serialization.Serializable

@Serializable
data class WishlistSyncRequest(
    val ids: List<String>,
    val lastSyncAt: Long?,
)
