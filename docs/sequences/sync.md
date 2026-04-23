# Sync Feature Sequence

The Sync flow exists to reconcile local pending work with the remote side and then expose the newest sync status back to the user interface.

The feature is intentionally network-aware. It does not treat sync as a simple button action. Before a sync is allowed to proceed, the screen and repository coordinate around:

- current network availability
- whether there are any pending items to sync
- timeout and retry behavior for remote calls
- status persistence after success or failure
- user-facing error messaging when sync cannot complete

The project supports two sync entry paths:

- `Manual Sync` triggered by the user from the Sync screen
- `Automatic Sync` triggered in the background by the platform scheduler when conditions allow

```mermaid
sequenceDiagram
    participant UI as "Sync Screen"
    participant VM as "SyncViewModel"
    participant UC as "RunManualSyncUseCase"
    participant REPO as "SyncRepository"
    participant SELL as "SellBookLocalDataSource"
    participant STATE as "SyncStateLocalDataSource"
    participant REMOTE as "BooksRemoteDataSource"

    UI->>VM: Run manual sync
    VM->>UC: call()
    UC->>REPO: runManualSync()
    REPO->>SELL: load pending sell books
    REPO->>REMOTE: send sell sync payload
    REMOTE-->>REPO: Sync result
    REPO->>SELL: mark sell books synced
    REPO->>STATE: save sync state
    REPO-->>VM: Updated status
    VM-->>UI: Render latest sync information
```

## Manual Sync Flow

Manual sync is the user-controlled path. It is visible, network-aware, and intentionally strict.

```mermaid
sequenceDiagram
    participant UI as "Sync Screen"
    participant VM as "SyncViewModel"
    participant UC as "RunManualSyncUseCase"
    participant REPO as "SyncRepository"

    UI->>VM: Tap Run Manual Sync
    VM->>VM: Check isOnline and pendingItems
    alt Internet unavailable or no pending items
        VM-->>UI: Keep button disabled / show blocked state
    else Sync allowed
        VM->>UC: call()
        UC->>REPO: runManualSync()
        REPO-->>VM: Success or failure result
        VM-->>UI: Update status card, pending count, and button state
    end
```

### Manual Sync Rules

- Only available when the device is online.
- Only available when there are pending items.
- Should show visible running, success, conflict, or error state.
- Should never fake success while offline.

## Automatic Sync Flow

Automatic sync is the background path. It is not user-initiated, but it should still update the same sync state visible in the UI.

```mermaid
sequenceDiagram
    participant OS as "OS Scheduler"
    participant BG as "Background worker / task"
    participant REPO as "SyncRepository"
    participant STATE as "SyncStateLocalDataSource"
    participant UI as "Sync Screen"

    OS->>BG: Trigger background sync
    BG->>REPO: enqueue or run sync work
    REPO->>STATE: Update sync state during execution
    REPO-->>BG: Success, conflict, or error
    BG->>STATE: Persist latest sync outcome
    UI->>STATE: Observe latest sync state
    STATE-->>UI: Updated last sync and pending count
```

### Automatic Sync Rules

- Runs only when the OS allows background work.
- Should respect connectivity requirements.
- Uses the same underlying sync logic and state model as manual sync.
- Updates the last sync time only on real success.
- Must not silently clear pending items if sync fails.

## Manual vs Automatic Sync

| Aspect | Manual Sync | Automatic Sync |
| ------ | ----------- | -------------- |
| Trigger | User taps button | OS scheduler / background task |
| Visibility | Immediate in UI | Reflected later through observed status |
| Preconditions | Online and pending items required | Online and OS/background constraints required |
| Failure Feedback | Directly shown in Sync screen | Reflected through status card and pending state |
| Last Sync Update | Only on success | Only on success |

## Failure And Resilience Flow

The Sync feature also has an explicit failure path. This is important because the app supports offline-first local changes and should never pretend that a blocked or failed sync completed successfully.

```mermaid
flowchart TD
    A["User opens Sync screen"] --> B["Observe sync status and network state"]
    B --> C{"Is device online?"}

    C -- "No" --> D["Show offline alert"]
    D --> E["Disable manual sync button"]
    E --> F["Keep pending item count visible"]

    C -- "Yes" --> G{"Are there pending items?"}
    G -- "No" --> H["Disable manual sync button"]
    H --> I["Show already-synced message"]

    G -- "Yes" --> J["Enable Run Manual Sync"]
    J --> K["User taps sync"]
    K --> L["Repository writes RUNNING state"]
    L --> M["Load pending sell items"]
    M --> N["Send remote sell sync request with lastSyncAt"]
    N --> O{"Remote call completed?"}

    O -- "Yes" --> P["Mark local items synced"]
    P --> Q["Save SUCCESS or CONFLICT state"]
    Q --> R["Update last sync time"]
    R --> S["Render success state"]

    O -- "Timeout / transport failure" --> T["Apply bounded retry"]
    O -- "HTTP 5xx / 429 / 503" --> T
    T --> U{"Retry recovered?"}
    U -- "Yes" --> P
    U -- "No" --> V["Save ERROR state"]
    V --> W["Preserve previous last sync time"]
    W --> X["Keep pending items unchanged"]
    X --> Y["Render error message and retryable UI"]

    O -- "HTTP 4xx validation/auth/business" --> Z["Map non-retryable error"]
    Z --> V

    O -- "Offline detected mid-flow" --> V
```

## UI Behavior During Sync

The UI should reflect the true sync state rather than only the button tap.

### Normal State

- Show the last successful sync time.
- Show the number of pending items.
- Show that background sync runs automatically when allowed by the OS.
- Enable manual sync only when the device is online and there is pending work.

### Offline State

- Show the offline alert banner.
- Disable `Run Manual Sync`.
- Keep pending items visible so the user understands there is deferred work.
- Show a message such as reconnecting is required before manual sync can run.

### Running State

- Show that sync is in progress.
- Prevent duplicate manual sync requests while the current sync is active.
- Keep pending items visible until success is confirmed.

### Error State

- Show a clear error message on the Sync status card.
- Keep the previous valid `last sync` time instead of replacing it with a failed attempt time.
- Keep pending items unchanged so the user can retry later.
- Re-enable manual sync only when the action becomes valid again.

### Recovered State

- Once connectivity returns and the user retries successfully, replace the error card state with the normal background-sync message.
- Do not keep stale offline error copy highlighted once the device is online again.

## Key Rules

- Manual sync must never succeed while offline.
- Automatic sync must follow the same truth rules as manual sync.
- Timeout and transport failures should use bounded retry and should not clear local pending items.
- Retryable server statuses are `5xx`, `429`, and `503`; retry should remain limited and should honor `Retry-After` when available.
- Non-retryable `4xx` errors such as `400`, `401`, `403`, `404`, `409`, and `422` should be mapped to readable errors instead of blindly retried.
- Only a real successful sync should update the last sync time.
- Pending counts shown in `Sell` and `Sync` should remain consistent.
- The Sync screen should stay honest: blocked, running, success, conflict, and error are different user-visible states.
