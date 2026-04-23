import UIKit
import ComposeApp
import UserNotifications

final class AppDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate {
    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey : Any]? = nil
    ) -> Bool {
        BooksPlatformBridgeKt.initializeIosBooksPlatform()
        requestNotificationPermission()
        NetworkStatusManager.shared.configure()
        BackgroundSyncManager.shared.configure()
        return true
    }

    func applicationDidEnterBackground(_ application: UIApplication) {
        BackgroundSyncManager.shared.scheduleRefresh()
    }

    func applicationDidBecomeActive(_ application: UIApplication) {
        BackgroundSyncManager.shared.scheduleRefresh()
        NetworkStatusManager.shared.refreshNetworkStatus()
    }

    func applicationWillTerminate(_ application: UIApplication) {
        NetworkStatusManager.shared.stop()
    }

    private func requestNotificationPermission() {
        let center = UNUserNotificationCenter.current()
        center.delegate = self
        center.requestAuthorization(options: [.alert, .badge, .sound]) { _, _ in }
    }

    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        completionHandler([.banner, .sound, .badge])
    }
}
