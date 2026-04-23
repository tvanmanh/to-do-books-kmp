package com.books.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Stores wishlist membership locally.
 *
 * Each row represents one saved book id and whether that wishlist change has
 * already been synchronized to the remote backend.
 */
@Entity(tableName = "wishlist")
data class WishlistEntity(
    @PrimaryKey val id: String,
    val synced: Boolean,
)
