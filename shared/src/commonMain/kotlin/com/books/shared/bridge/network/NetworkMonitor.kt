package com.books.shared.bridge.network

/**
 * Platform bridge for observing network connectivity changes from shared UI code.
 */
expect object NetworkMonitor {
    /**
     * Returns the latest known connectivity state synchronously.
     */
    fun currentStatus(): Boolean

    /**
     * Starts listening for connectivity changes and returns a function that stops observation.
     */
    fun startObserving(onStatusChange: (Boolean) -> Unit): () -> Unit

    /**
     * Updates the shared network state when a platform callback reports a new value.
     */
    fun updateStatus(isOnline: Boolean)
}
