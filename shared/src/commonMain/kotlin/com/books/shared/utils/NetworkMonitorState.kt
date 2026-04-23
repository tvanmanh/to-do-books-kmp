package com.books.shared.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.books.shared.bridge.network.NetworkMonitor

/**
 * Remembers the current network state and updates the composable when the platform monitor changes.
 */
@Composable
fun rememberNetworkStatus(): Boolean {
    var isOnline by remember { mutableStateOf(NetworkMonitor.currentStatus()) }

    DisposableEffect(Unit) {
        val stopObserving = NetworkMonitor.startObserving { status ->
            isOnline = status
        }
        onDispose {
            stopObserving()
        }
    }

    return isOnline
}
