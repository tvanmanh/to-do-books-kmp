package com.books.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Stores locally created sell listings.
 *
 * The row keeps the listing payload shown in the Sell screen together with the
 * current synchronization flag so pending and synced states survive app restarts.
 */
@Entity(tableName = "sell_books")
data class SellBookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val condition: String,
    val price: Double,
    val notes: String,
    val updatedAt: Long,
    val pendingSync: Boolean,
)
