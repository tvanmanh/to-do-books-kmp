package com.books.app

import android.app.Application
import com.books.app.background.scheduleAutomaticSync
import com.books.shared.bridge.network.initializeNetworkMonitor
import com.books.shared.bridge.notifications.initializeServerUpdateNotifier
import com.books.shared.bridge.sync.SyncRuntime
import com.books.shared.bridge.sync.initializeSyncRuntime
import com.books.di.initializeKoinAndroid
import com.books.di.seedDemoDataAndroid

class BooksApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initializeNetworkMonitor(this)
        initializeServerUpdateNotifier(this)
        initializeSyncRuntime(this)
        initializeKoinAndroid(this)
        seedDemoDataAndroid()
        scheduleAutomaticSync(this)
        SyncRuntime.ensureAutomaticSync()
    }
}
