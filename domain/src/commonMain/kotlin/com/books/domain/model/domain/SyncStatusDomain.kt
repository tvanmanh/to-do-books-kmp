package com.books.domain.model.domain

import androidx.compose.runtime.Immutable
import com.books.shared.rsc.strings.StringsApp

@Immutable
data class SyncStatusDomain(
    val state: SyncStateDomain = SyncStateDomain.IDLE,
    val lastSyncAt: Long? = null,
    val pendingItems: Int = 0,
    val message: String = "Ready",
) {
    fun autoSyncLabel(isOnline: Boolean): String = when {
        !isOnline -> StringsApp.offline
        pendingItems == 0 -> StringsApp.synced
        hasStaleOfflineError(isOnline = isOnline) -> StringsApp.autoSyncOn
        state == SyncStateDomain.ERROR -> StringsApp.autoSyncWaiting
        else -> StringsApp.autoSyncOn
    }

    fun bodyMessage(isOnline: Boolean): String = when {
        !isOnline -> StringsApp.syncOfflineMessage
        pendingItems == 0 -> StringsApp.syncAllCaughtUpMessage
        hasStaleOfflineError(isOnline = isOnline) -> StringsApp.syncAutoMessage
        state == SyncStateDomain.ERROR -> message
        else -> StringsApp.syncAutoMessage
    }

    fun shouldHighlightError(isOnline: Boolean): Boolean {
        return !isOnline || (state == SyncStateDomain.ERROR && !hasStaleOfflineError(isOnline = isOnline))
    }

    private fun hasStaleOfflineError(isOnline: Boolean): Boolean {
        if (!isOnline || state != SyncStateDomain.ERROR) return false
        return message == StringsApp.syncManualBlockedMessage ||
            message == StringsApp.syncOfflineMessage ||
            message == StringsApp.syncOfflinePendingMessage
    }
}
