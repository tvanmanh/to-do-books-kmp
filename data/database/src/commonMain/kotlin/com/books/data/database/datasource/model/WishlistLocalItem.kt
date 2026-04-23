package com.books.data.database.datasource.model

/**
 * Platform-neutral local wishlist row used by shared repository and seeding logic.
 *
 * Android maps this to Room entities, while iOS keeps it in memory.
 */
data class WishlistLocalItem(
    val id: String,
    val synced: Boolean,
)
