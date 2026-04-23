package com.books.shared.bridge.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.books.shared.rsc.strings.StringsApp

private const val CHANNEL_ID = "books.new-items"

fun initializeServerUpdateNotifier(context: Context) {
    AndroidNotificationEnvironment.appContext = context.applicationContext
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            StringsApp.notificationChannelName,
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = StringsApp.notificationChannelDescription
        }
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }
}

actual object ServerUpdateNotifier {
    actual fun notifyNewContacts(newItems: Int, totalItems: Int) {
        val context = AndroidNotificationEnvironment.appContext ?: return
        if (!hasNotificationPermission(context)) return
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(StringsApp.newItemsNotificationTitle)
            .setContentText(StringsApp.newItemsNotificationBody(newItems, totalItems))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(totalItems, notification)
    }

    private fun hasNotificationPermission(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }
}

private object AndroidNotificationEnvironment {
    var appContext: Context? = null
}
