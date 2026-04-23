# Call Feature Sequence

The Call flow is request-driven. Each page change or filter update triggers a fresh use-case execution, and the UI reacts to loading, success, or error states returned by the repository chain.

```mermaid
sequenceDiagram
    participant UI as "Call Screen"
    participant VM as "CallViewModel"
    participant UC as "GetCallContactsUseCase"
    participant REPO as "CallRepository"
    participant REMOTE as "BooksRemoteDataSource"

    UI->>VM: Refresh or change filter
    VM->>UC: call(page, filter, sort)
    UC->>REPO: getContacts(page, filter, sort)
    REPO->>REMOTE: getContacts(page, filter, sort)
    REMOTE-->>REPO: Paged contacts response
    REPO-->>VM: Resource result
    VM-->>UI: Render list, loading, or error state
```
