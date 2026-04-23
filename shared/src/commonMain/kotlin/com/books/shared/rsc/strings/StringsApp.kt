package com.books.shared.rsc.strings

/**
 * Centralized user-facing strings and small label builders for the shared UI.
 */
object StringsApp {
    const val appName = "BOOKS"
    const val apply = "Apply"
    const val add = "Add"
    const val filter = "Filter"
    const val retry = "Retry"
    const val delete = "Delete"
    const val undo = "Undo"
    const val cancel = "Cancel"
    const val select = "Select"
    const val notificationChannelName = "New Items"
    const val notificationChannelDescription = "Alerts when new server items arrive."
    const val newItemsNotificationTitle = "New items received"
    const val offlineTitle = "No network connection"
    const val online = "Online"
    const val offline = "Offline"
    const val synced = "Synced"
    const val autoSyncOn = "Auto Sync On"
    const val error = "Error"
    const val never = "Never"

    const val homeTitle = "BOOKS"
    const val homeHeroEyebrow = "Books Workspace"
    const val homeHeroTitle = "Four focused daily flows"
    const val homeHeroDescription = "Open outreach, buying, selling, or sync in one tap."
    const val homeCallDescription = "Review contact pages and move the outreach queue."
    const val homeBuyDescription = "Browse the catalog and revisit saved books fast."
    const val homeSellDescription = "Create and manage local listings before sync."
    const val homeSyncDescriptionOnline = "Connection is ready to sync pending changes."
    const val homeSyncDescriptionOffline = "Offline mode is active until connection returns."
    const val homeSyncDescriptionFailed = "The last sync attempt failed. Open Sync to retry or review the status."
    const val syncNeedsAttention = "Sync Failed"

    const val callTitle = "Call"
    const val callHeroEyebrow = "Contact Desk"
    const val callHeroTitle = "Modal filtering instead of inline clutter"
    const val callHeroDescription = "Refine the queue from the bottom sheet, then scan priority, genre, and phone details."
    const val callFilterSummaryTitle = "Current Filters"
    const val callControlsTitle = "Contact Controls"
    const val callControlsDescription = "Filter the list and choose how the queue is ordered."
    const val callFilterLabel = "Filter by name or genre"
    const val callAction = "Call"
    const val calling = "Calling"
    const val endCall = "End Call"
    const val sortBy = "Sort By"
    const val previous = "Previous"
    const val next = "Next"
    const val page = "Page"
    const val of = "of"
    const val warm = "Warm"
    const val hot = "Hot"
    const val followUp = "Follow up"

    const val buyTitle = "Buy"
    const val buyDetailTitle = "Book Detail"
    const val buyHeroEyebrow = "Catalog Floor"
    const val buyHeroTitle = "Wishlist-first browsing"
    const val buyHeroDescription = "Saved books stay visible, and search or sort controls live in one bottom sheet."
    const val buyControlsTitle = "Catalog Controls"
    const val buyControlsDescription = "Search, sort, and focus on wishlist items from one sheet."
    const val buySearchLabel = "Search by title or author"
    const val buyFullTab = "Full"
    const val buyWishlistTab = "Wishlist"
    const val wishlist = "Wishlist"
    const val saved = "Saved"
    const val saveToWishlist = "Save to Wishlist"
    const val removeFromWishlist = "Remove from Wishlist"
    const val searchAllBooks = "Search all books"
    const val bookProfile = "Book Profile"
    const val bookNotFound = "Book not found"
    const val bookNotFoundMessage = "The selected book is no longer available in the shared store."
    const val emptyWishlistMessage = "No books are currently saved in the wishlist."
    const val emptySearchMessage = "No books match the current search."
    const val priceLowToHigh = "Price Low to High"
    const val priceHighToLow = "Price High to Low"

    const val sellTitle = "Sell"
    const val sellHeroEyebrow = "Seller Studio"
    const val sellHeroTitle = "Create inventory locally, then sync later"
    const val sellHeroDescription = "Manage listings offline first and let sync deliver them when the network is ready."
    const val createListingTitle = "Create Listing"
    const val createListingDescription = "Add the book details here, then save the draft locally for the next sync."
    const val deleteListing = "Delete Listing"
    const val deleteSelected = "Delete Selected"
    const val selectionActive = "Selection active"
    const val undoDelete = "Undo Delete"
    const val pendingSync = "Pending Sync"
    const val titleLabel = "Title"
    const val authorLabel = "Author"
    const val conditionLabel = "Condition"
    const val priceLabel = "Price"
    const val notesLabel = "Notes"
    const val defaultCondition = "Good"

    const val syncTitle = "Sync"
    const val emptyLastSync = "Never synced"
    const val syncHeroEyebrow = "Background Delivery"
    const val syncHeroTitle = "One status view for Android and iOS"
    const val syncHeroDescription = "This keeps the cross-platform demo honest by showing pending local sell listings before they are delivered."
    const val runManualSync = "Run Manual Sync"
    const val manualSyncUnavailable = "Manual Sync Unavailable"
    const val nothingToSync = "Nothing to Sync"
    const val currentView = "Current View"
    const val autoSyncWaiting = "Auto Sync Waiting"

    const val loadingCatalog = "Pulling fresh catalog entries..."
    const val loadingContacts = "Gathering contact cards..."
    const val loadingMoreContacts = "Loading more contacts..."
    const val loadingDetail = "Opening book profile..."

    const val callOfflineMessage = "Contact browsing is available, but call outreach and fresh network data are paused until the connection returns."
    const val buyOfflineMessage = "Saved books remain visible offline. Search and sync-dependent updates will fully refresh when the network is back."
    const val buyDetailOfflineMessage = "Book details are still available offline, but stock freshness and sync actions may be delayed until the connection returns."
    const val sellOfflineMessage = "You can still create and edit listings offline. Pending inventory will be uploaded automatically after the network returns."
    const val syncOfflineMessage = "Automatic sync will wait for connectivity. Manual sync is disabled until the device is back online."
    const val syncAllCaughtUpMessage = "Everything is already synced. Background sync will keep watching for new changes."

    const val wishlistPendingMessage = "Wishlist changes are waiting to sync."
    const val listingSavedMessage = "Listing saved locally and queued for sync."
    const val listingPendingMessage = "A new local listing is waiting to sync."
    const val listingUpdatedMessage = "The listing list was updated."
    const val undoCompletedMessage = "Undo completed"
    const val syncManualSuccessMessage = "Manual sync completed. Automatic background sync remains enabled."
    const val syncFailedMessage = "The last sync attempt failed. Retry when the connection and server are ready."
    const val syncOfflinePendingMessage = "No network connection. Pending changes will sync when you are back online."
    const val syncRestoredMessage = "Connection restored. Automatic background sync is ready again."
    const val syncManualBlockedMessage = "No network connection. Reconnect to run a manual sync."
    const val syncAutoMessage = "Background sync is scheduled roughly every 15 minutes when the OS allows it."
    const val sellValidationMessage = "Title, author, and price are required."
    const val sampleUpdatedFallback = "Apr 22, 2026 • 10:45"

    /** Builds the home badge for the call queue count. */
    fun callBadge(count: Int) = "$count contacts"

    /** Builds the home badge for the wishlist count. */
    fun buyBadge(count: Int) = "$count wishlists"

    /** Builds the home badge for the local listing count. */
    fun sellBadge(count: Int) = "$count listings"

    /** Builds the home badge for the current sync connectivity state. */
    fun syncBadge(isOnline: Boolean) = if (isOnline) online else offline

    /** Describes sync readiness for the home screen based on connectivity. */
    fun syncDescription(isOnline: Boolean) = if (isOnline) {
        homeSyncDescriptionOnline
    } else {
        homeSyncDescriptionOffline
    }

    /** Prefixes a sort value for summary cards. */
    fun sortLabel(value: String) = "Sort: $value"

    /** Builds a user-facing filter summary from a raw query. */
    fun filterSummary(value: String) = if (value.isBlank()) "Filter: None" else "Filter: $value"

    /** Builds a user-facing search summary from a raw query. */
    fun searchSummary(value: String) = if (value.isBlank()) searchAllBooks else "Search: $value"

    /** Builds the wishlist tab label with the current count. */
    fun wishlistTab(count: Int) = "$buyWishlistTab ($count)"

    /** Builds the pagination label for paged screens. */
    fun pageSummary(page: Int, totalPages: Int) = "${this.page} $page $of $totalPages"

    /** Builds a last-updated label from an already formatted timestamp. */
    fun lastUpdated(value: String) = "Last updated $value"

    /** Builds a last-sync label from an already formatted timestamp. */
    fun lastSync(value: String) = "Last sync: $value"

    /** Builds the pending-item count label used by sync status. */
    fun pendingItems(count: Int) = "$count pending item(s)"

    /** Builds a rating label from an already formatted rating. */
    fun rating(value: String) = "Rating $value"

    /** Builds a priority label from an already formatted priority. */
    fun priority(value: String) = "Priority $value"

    /** Builds the stock label for a book detail screen. */
    fun stock(count: Int) = "Stock $count"

    /** Builds a generic state label. */
    fun state(value: String) = "State: $value"

    /** Builds the detail subtitle from author and genre metadata. */
    fun detailSubtitle(author: String, genre: String) = "$author • $genre"

    /** Builds compact book metadata from price and rating. */
    fun bookMeta(price: String, ratingValue: String) = "$price • ${rating(ratingValue)}"

    /** Builds compact listing metadata from price and update time. */
    fun listingMeta(price: String, updated: String) = "$price • $updated"

    /** Builds the snackbar text after deleting one or more local listings. */
    fun deletedItems(count: Int) = "Deleted $count item(s)"

    /** Builds the selection count label. */
    fun selectedItems(count: Int) = "$count selected"

    /** Builds the notification body for newly synced server contacts. */
    fun newItemsNotificationBody(newItems: Int, totalItems: Int) =
        "$newItems new item(s) arrived from the server. Home counter is now $totalItems."

    /** Maps the call sort enum name into a display label. */
    fun callSortLabel(value: String) = when (value) {
        "PRIORITY" -> "Priority"
        "NAME" -> "Name"
        "GENRE" -> "Genre"
        else -> value
    }
}
