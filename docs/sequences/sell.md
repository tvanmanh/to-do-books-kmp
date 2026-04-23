# Sell Feature Sequence

The Sell flow is local-first. User edits are validated and persisted through the repository path before the UI reflects the updated state back to the screen.

The feature is not only a simple create form. It represents a local inventory lifecycle:

- create listing
- mark listing as `Pending Sync`
- keep the listing visible offline
- delete one or many items
- allow undo after delete
- transition items to `Synced` after a successful sync
- keep `Sell` and `Sync` counts aligned

```mermaid
sequenceDiagram
    participant UI as "Sell Screen"
    participant VM as "SellViewModel"
    participant UC as "SaveSellBookUseCase"
    participant REPO as "SellRepository"
    participant LOCAL as "SellBookLocalDataSource"

    UI->>VM: Save book form
    VM->>UC: call(params)
    UC->>REPO: saveBook(book)
    REPO->>LOCAL: insert or update sell item
    LOCAL-->>REPO: Persisted sell item
    REPO-->>VM: Result.Success
    VM-->>UI: Show updated list with pending sync state
```

## Inventory State Flow

```mermaid
flowchart TD
    A["User opens Sell screen"] --> B["Observe local sell inventory"]
    B --> C["Render current listings"]

    C --> D["User creates or edits listing"]
    D --> E["Validate title, author, price"]
    E --> F{"Valid?"}
    F -- "No" --> G["Show validation error"]
    F -- "Yes" --> H["Save listing locally"]
    H --> I["Mark item as Pending Sync"]
    I --> J["Render updated card state"]

    J --> K{"Manual or background sync succeeds?"}
    K -- "Yes" --> L["Mark item as Synced"]
    L --> M["Render synced status"]
    K -- "No" --> N["Keep Pending Sync state"]
    N --> O["Wait for later retry"]
```

## Delete And Undo Flow

The Sell feature supports both single delete and bulk delete, and both paths should expose undo.

```mermaid
sequenceDiagram
    participant UI as "Sell Screen"
    participant VM as "SellViewModel"
    participant UC as "DeleteSellBooksUseCase"
    participant REPO as "SellRepository"
    participant LOCAL as "SellBookLocalDataSource"
    participant SNAPSHOT as "In-memory lastDeleted batch"

    alt Single delete
        UI->>VM: Delete one listing
    else Bulk delete
        UI->>VM: Delete selected listings
    end

    VM->>UC: call(ids)
    UC->>REPO: deleteBooks(ids)
    REPO->>LOCAL: load current sell items
    LOCAL-->>REPO: Current list snapshot
    REPO->>SNAPSHOT: keep deleted items for undo
    REPO->>LOCAL: delete sell items
    REPO-->>VM: Deletion completed
    VM-->>UI: Remove items from list and show snackbar with Undo

    alt User taps Undo
        UI->>VM: Undo delete
        VM->>REPO: undoDelete()
        REPO->>SNAPSHOT: read lastDeleted batch
        SNAPSHOT-->>REPO: Deleted items to restore
        REPO->>LOCAL: restore last deleted batch
        LOCAL-->>REPO: Restored items
        REPO-->>VM: Undo completed
        VM-->>UI: Render restored listings
    else Snackbar dismissed
        UI-->>UI: Keep deletion result
    end
```

## UI State Rules

### Pending Sync

- New or edited local listings should show `Pending Sync`.
- Pending listings must remain visible after app restart.
- The `Sync` screen should count them as pending work.

### Synced

- After successful sync, the listing should stay visible.
- Its status should change from `Pending Sync` to `Synced`.
- The `Sync` screen should no longer count it as pending.

### Delete

- Single delete and bulk delete should behave consistently.
- Deleted items should be removed from the list immediately.
- The delete action should show snackbar-based undo feedback.
- The repository should capture the deleted items into a temporary restore batch before removing them from local storage.

### Undo

- Undo should restore the last deleted batch, whether one item or multiple items were removed.
- Restored items should return with their previous sync state intact.
- In the current design, this restore batch is held in repository memory as `lastDeleted`, not in a separate durable table.

## Key Rules

- Sell is local-first and should stay usable offline.
- Saving a listing should not depend on immediate network availability.
- New local listings should default to `Pending Sync`.
- Delete and bulk delete should both support undo.
- `Sell` status and `Sync` pending count must stay consistent with each other.
- Undo is available only while the repository still holds the last deleted batch; once that temporary snapshot is replaced or lost, the delete becomes final.
