package com.books.shared.bridge.sync

/**
 * Key used by platform storage for the last sync label.
 */
const val LAST_SYNC_KEY = "books.sync.lastSyncLabel"

/**
 * Platform bridge for automatic sync scheduling and last-sync persistence.
 */
expect object SyncRuntime {
    /**
     * Loads the last recorded sync label from platform storage.
     */
    fun loadLastSyncLabel(): String

    /**
     * Records a successful sync and returns the newly formatted sync label.
     */
    fun recordSync(): String

    /**
     * Ensures platform background sync is registered when supported by the OS.
     */
    fun ensureAutomaticSync()
}
