package com.books.shared.utils

import com.books.shared.rsc.strings.StringsApp

/**
 * Resolves the manual sync button label from connectivity and pending-item state.
 */
fun manualSyncButtonText(
    isOnline: Boolean,
    pendingItems: Int,
): String = when {
    !isOnline -> StringsApp.manualSyncUnavailable
    pendingItems == 0 -> StringsApp.nothingToSync
    else -> StringsApp.runManualSync
}
