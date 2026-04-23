package com.books.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Stores the latest global sync snapshot for the app.
 *
 * The table keeps the last successful sync timestamp and the latest sync status
 * used by Home and Sync screens to render current synchronization state.
 */
@Entity(tableName = "sync_state")
data class SyncStateEntity(
    @PrimaryKey val key: String = "global",
    val lastSyncAt: Long?,
    val status: String,
)
