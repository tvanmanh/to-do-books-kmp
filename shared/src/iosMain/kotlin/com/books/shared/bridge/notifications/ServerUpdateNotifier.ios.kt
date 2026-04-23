package com.books.shared.bridge.notifications

import com.books.shared.rsc.strings.StringsApp
import platform.Foundation.NSUUID
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter

actual object ServerUpdateNotifier {
    actual fun notifyNewContacts(newItems: Int, totalItems: Int) {
        val content = UNMutableNotificationContent().apply {
            setTitle(StringsApp.newItemsNotificationTitle)
            setBody(StringsApp.newItemsNotificationBody(newItems, totalItems))
        }
        val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(1.0, false)
        val request = UNNotificationRequest.requestWithIdentifier(
            identifier = NSUUID().UUIDString(),
            content = content,
            trigger = trigger,
        )
        UNUserNotificationCenter.currentNotificationCenter().addNotificationRequest(request, withCompletionHandler = null)
    }
}
