package com.books.shared.bridge.notifications

/**
 * Platform bridge for notifying the user when server sync delivers new contact items.
 */
expect object ServerUpdateNotifier {
    /**
     * Shows or schedules a notification that the contact counter has increased.
     */
    fun notifyNewContacts(newItems: Int, totalItems: Int)
}
