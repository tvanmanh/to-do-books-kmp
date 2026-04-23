package com.books.shared.bridge.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Handler
import android.os.Looper

fun initializeNetworkMonitor(context: Context) {
    AndroidNetworkEnvironment.appContext = context.applicationContext
}

actual object NetworkMonitor {
    private var callback: ConnectivityManager.NetworkCallback? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val observers = linkedMapOf<Int, (Boolean) -> Unit>()
    private var lastStatus: Boolean? = null
    private var nextObserverId = 0

    actual fun currentStatus(): Boolean {
        val manager = AndroidNetworkEnvironment.connectivityManager() ?: return true
        return manager.allNetworks.any { network ->
            val capabilities = manager.getNetworkCapabilities(network) ?: return@any false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }
    }

    actual fun startObserving(onStatusChange: (Boolean) -> Unit): () -> Unit {
        val manager = AndroidNetworkEnvironment.connectivityManager() ?: return {}
        val observerId = nextObserverId++
        observers[observerId] = onStatusChange
        if (callback != null) {
            dispatch(currentStatus())
            return { removeObserver(observerId) }
        }

        fun refreshStatus() {
            mainHandler.postDelayed(
                { dispatch(currentStatus()) },
                150L,
            )
        }

        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                refreshStatus()
            }

            override fun onLost(network: Network) {
                refreshStatus()
            }

            override fun onUnavailable() {
                refreshStatus()
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                refreshStatus()
            }
        }

        callback = networkCallback
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        manager.registerNetworkCallback(request, networkCallback)
        lastStatus = null
        dispatch(currentStatus())
        return { removeObserver(observerId) }
    }

    private fun dispatch(value: Boolean) {
        if (lastStatus == value) return
        lastStatus = value
        mainHandler.post {
            observers.values.forEach { observer -> observer(value) }
        }
    }

    private fun removeObserver(observerId: Int) {
        observers.remove(observerId)
        if (observers.isNotEmpty()) return
        val manager = AndroidNetworkEnvironment.connectivityManager() ?: return
        callback?.let(manager::unregisterNetworkCallback)
        callback = null
        lastStatus = null
    }

    actual fun updateStatus(isOnline: Boolean) = Unit
}

private object AndroidNetworkEnvironment {
    var appContext: Context? = null

    fun connectivityManager(): ConnectivityManager? {
        return appContext?.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    }
}
