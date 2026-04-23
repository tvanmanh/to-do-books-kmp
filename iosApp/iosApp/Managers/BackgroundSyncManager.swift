import BackgroundTasks
import ComposeApp
import Foundation
import UIKit

final class BackgroundSyncManager {
    static let shared = BackgroundSyncManager()

    private let syncTaskIdentifier = "com.books.sync.refresh"
    private let lastSyncKey = "books.sync.lastSyncLabel"

    private init() {}

    func configure() {
        registerBackgroundRefresh()
        scheduleRefresh()
    }

    func scheduleRefresh() {
        let request = makeRefreshRequest()
        try? BGTaskScheduler.shared.submit(request)
    }

    private func registerBackgroundRefresh() {
        BGTaskScheduler.shared.register(forTaskWithIdentifier: syncTaskIdentifier, using: nil) { task in
            self.handleRefresh(task: task as! BGAppRefreshTask)
        }
    }

    private func makeRefreshRequest() -> BGAppRefreshTaskRequest {
        let request = BGAppRefreshTaskRequest(identifier: syncTaskIdentifier)
        request.earliestBeginDate = Date(timeIntervalSinceNow: 15 * 60)
        return request
    }

    private func handleRefresh(task: BGAppRefreshTask) {
        scheduleRefresh()

        let operation = BlockOperation {
            BooksPlatformBridgeKt.performIosBooksBackgroundSync()
        }

        task.expirationHandler = {
            operation.cancel()
        }

        operation.completionBlock = {
            task.setTaskCompleted(success: !operation.isCancelled)
        }

        OperationQueue().addOperation(operation)
    }
}
