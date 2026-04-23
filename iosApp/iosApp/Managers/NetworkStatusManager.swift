import ComposeApp
import Foundation
import Reachability

final class NetworkStatusManager {
    static let shared = NetworkStatusManager()

    private var reachability: Reachability?

    private init() {}

    func configure() {
        registerNetChangingState()
    }

    func refreshNetworkStatus() {
        notifyNetChange(status: isNetAvailable())
    }

    func stop() {
        reachability?.stopNotifier()
    }

    func isNetAvailable() -> Bool {
        guard let reachability else { return true }
        return isNetAvailable(reachability: reachability)
    }

    private func registerNetChangingState() {
        do {
            let reachability = try Reachability(hostname: "www.google.com")
            reachability.whenReachable = { activeReachability in
                self.notifyNetChangeHandler()
                self.notifyNetChange(status: self.isNetAvailable(reachability: activeReachability))
            }
            reachability.whenUnreachable = { _ in
                self.notifyNetChangeHandler()
                self.notifyNetChange(status: false)
            }
            try reachability.startNotifier()
            self.reachability = reachability
            notifyNetChange(status: isNetAvailable())
        } catch {
            print("Unable to start notifier")
            notifyNetChange(status: true)
        }
    }

    private func isNetAvailable(reachability: Reachability) -> Bool {
        return reachability.connection == .wifi || reachability.connection == .cellular
    }

    private func notifyNetChangeHandler() {
        refreshNetworkStatus()
    }

    private func notifyNetChange(status: Bool) {
        DispatchQueue.main.async {
            BooksPlatformBridgeKt.updateIosBooksNetworkStatus(isOnline: status)
        }
    }
}
