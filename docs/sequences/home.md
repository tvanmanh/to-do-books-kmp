# Home Feature Sequence

The Home screen does not own much business logic directly. Its job is to subscribe to a summarized view of the application state and present quick entry points into the major flows.

The Home flow also includes a lightweight server-update path:

- poll the remote contact count
- compare the latest count with the previous count
- update the Home counter when new items appear
- trigger a local notification when the server count increases

```mermaid
sequenceDiagram
    participant UI as "Home Screen"
    participant VM as "HomeViewModel"
    participant UC as "ObserveHomeSummaryUseCase"
    participant REPO as "HomeRepository"
    participant WISH as "WishlistLocalDataSource"
    participant SELL as "SellBookLocalDataSource"
    participant SYNC as "SyncStateLocalDataSource"
    participant REMOTE as "BooksRemoteDataSource"

    UI->>VM: Screen starts
    VM->>UC: call()
    UC->>REPO: observeSummary()
    REPO->>REMOTE: poll contact count
    REPO->>WISH: observe wishlist ids
    REPO->>SELL: observe sell books
    REPO->>SYNC: observe sync state
    REMOTE-->>REPO: Contact count updates
    WISH-->>REPO: Wishlist ids
    SELL-->>REPO: Sell inventory
    SYNC-->>REPO: Latest sync state
    REPO-->>VM: HomeSummaryDomain
    VM-->>UI: Render counters and current status
```

## Counter Update And Notification Flow

```mermaid
sequenceDiagram
    participant REPO as "HomeRepository"
    participant REMOTE as "BooksRemoteDataSource"
    participant NOTIFIER as "ServerUpdateNotifier"
    participant VM as "HomeViewModel"
    participant UI as "Home Screen"

    REPO->>REMOTE: request contactCount()
    REMOTE-->>REPO: latest server count
    REPO->>REPO: compare with previous count

    alt Count increased
        REPO->>NOTIFIER: notifyNewContacts(newItems, totalItems)
        NOTIFIER-->>REPO: notification scheduled
        REPO-->>VM: emit updated HomeSummaryDomain
        VM-->>UI: render new counter value
    else Count unchanged
        REPO-->>VM: emit current HomeSummaryDomain
        VM-->>UI: keep current counter
    end
```

## Home Counter Rules

- The counter should increase only when the remote source reports new items.
- The repository should compare the latest server count with the previous observed count.
- A local notification may be triggered when the count increases.
- The UI should not need manual refresh to reflect those changes.
- Home should stay lightweight: it shows the new count and entry status, not full remote-detail screens.
