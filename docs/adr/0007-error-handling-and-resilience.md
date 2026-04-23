# ADR 0007: Error Handling And Resilience Across Networked Flows

## Status

Accepted

## Context

BOOKS depends on several flows that can fail for different reasons:

- no network connection
- unstable or delayed network responses
- backend errors
- partially synced local changes
- user actions that should not proceed when the app is offline

If every screen handled these situations differently, the app would feel inconsistent and unreliable. Error handling needs to be treated as a cross-cutting product rule, not as a screen-by-screen afterthought.

## Decision

The project adopts a layered error-handling strategy with four main rules:

1. network status is observed explicitly and surfaced to the UI
2. network operations use bounded retry and timeout behavior
3. UI actions are disabled or redirected when the preconditions are not met
4. server and transport failures are translated into user-facing messages at the data boundary

## Handling Flow

```mermaid
flowchart TD
    A["User Action"] --> B{"Does this action require network?"}
    B -- "No" --> C["Continue local flow"]
    C --> D["Persist local state"]
    D --> E["Show normal or deferred-sync UI"]

    B -- "Yes" --> F{"Is device online?"}
    F -- "No" --> G["Block unsafe action"]
    G --> H["Show offline alert and guidance"]

    F -- "Yes" --> I["Run use case"]
    I --> J["Repository"]
    J --> K["Remote data source"]
    K --> L{"Result type"}

    L -- "Success" --> M["Map to domain/UI state"]
    M --> N["Render success or updated state"]

    L -- "Timeout / transport failure" --> O["Apply bounded retry policy"]
    O --> P{"Retry recovered?"}
    P -- "Yes" --> M
    P -- "No" --> Q["Map to readable error state"]
    Q --> R["Render retryable error UI"]

    L -- "HTTP response error" --> S["Parse response/body/status"]
    S --> T{"Retryable status?"}
    T -- "5xx / 429 / 503" --> O
    T -- "4xx validation/auth/business" --> U["Translate to app message or typed failure"]
    U --> R
```

## Why This Decision Fits BOOKS

- The app is offline-aware, so connectivity state must be visible and actionable.
- The `Sync` flow can become misleading if failure is treated as success or if stale state remains on screen.
- The `Buy` and `Call` flows depend on remote data and should fail clearly instead of silently.
- The `Sell` flow is local-first, so failures should preserve user work and explain what will happen later.

## Network Status Handling

The app treats connectivity as explicit state.

### Approach

- A shared `NetworkMonitor` provides the current online/offline state.
- Active screens observe that state and update alert banners or status cards in real time.
- Features that require connectivity, such as manual sync, should block unsafe actions when offline.
- Features that can continue locally, such as `Sell`, should remain usable while showing that sync is deferred.

### Why This Matters

- Users should understand whether a failure is caused by connectivity or by business logic.
- The UI should not pretend a network-dependent action is available when it is not.
- Status indicators on `Home` and `Sync` must reflect the current device state, not stale assumptions.

## Retry Strategy

Retry exists to smooth out short-lived transport failures, not to hide permanent problems.

### Approach

- Remote repository calls use bounded retry behavior in the data layer.
- Retry is applied close to transport concerns so UI code does not need to duplicate it.
- The UI should still show an error state if retry does not recover successfully.

### Design Rule

- Retry should be limited and deterministic.
- It should not create endless loops.
- It should not mask offline mode as a success case.
- Retry should be based on failure classification, not on a generic catch-all.

### Retry Classification

Retry is allowed when the failure is likely temporary:

- Timeout: the server did not respond within the configured limit.
- Connection lost or transport failure: the request failed because the network connection dropped, DNS failed, or the socket/transport layer could not complete the request.
- `5xx`: server-side HTTP errors from `500` to `599`, meaning the server accepted the request path but failed while handling it.
- `503`: Service Unavailable, a specific `5xx` error that usually means the backend is temporarily overloaded, down, or in maintenance.
- `429`: Too Many Requests, meaning the server is rate-limiting the client; retry is allowed only with a bounded delay, ideally using the server's `Retry-After` header.

Retry is not allowed for deterministic client or business errors:

- `4xx`: client-side HTTP errors from `400` to `499`.
- `400`: Bad Request, usually invalid request shape or invalid input.
- `401`: Unauthorized, authentication is missing or invalid.
- `403`: Forbidden, the user is authenticated but not allowed to do the action.
- `404`: Not Found, the requested item or endpoint does not exist.
- `409`: Conflict, the request conflicts with current server state and needs conflict handling, not blind retry.
- `422`: Unprocessable Entity, validation failed and the user or app must correct the submitted data.

The reason is simple: retry helps when the same request may succeed later without changing anything. For validation, authentication, authorization, not-found, and conflict errors, sending the same request again usually repeats the same failure and can waste battery, network, and server capacity.

### UI And API Relationship

- API retry helps with transient failures.
- UI retry gives the user a deliberate way to try again after a visible failure.
- These two mechanisms serve different purposes and should coexist without duplicating each other.

### Retry And Timeout Logic

```mermaid
flowchart TD
    A["Start remote request"] --> B["Apply request timeout"]
    B --> C{"Response returned in time?"}

    C -- "Yes" --> D{"HTTP / payload valid?"}
    D -- "Yes" --> E["Return success"]
    D -- "No" --> F["Parse HTTP status and server error"]
    F --> G{"Retryable status?"}
    G -- "5xx / 429 / 503" --> I
    G -- "4xx validation/auth/business" --> N["Return mapped non-retryable error"]

    C -- "No" --> H["Timeout failure"]
    H --> I{"Retry budget left?"}
    I -- "Yes" --> J["Wait bounded backoff"]
    J --> A
    I -- "No" --> K["Return timeout error"]

    N --> L["UI shows readable failure state"]
    K --> L
    E --> M["UI shows updated state"]
```

## Timeout Handling

Timeouts are treated as expected failure modes, not exceptional edge cases.

### Approach

- Remote calls are bounded by network timeout configuration.
- The app should fail fast enough to keep feedback understandable.
- Timeout failures should be mapped to readable error states instead of leaking transport-level wording directly into the UI.

### Why This Matters

- Without timeouts, the app can feel frozen or ambiguous.
- With overly aggressive timeouts, the app can feel fragile.
- A balanced timeout policy helps users trust both `Call` and `Buy`, while keeping `Sync` honest about whether work completed.

## Error Parsing

Errors should be translated at the data boundary before they reach presentation.

### Approach

- Repository and remote-data-source layers interpret transport failures and convert them into project-friendly messages or typed result states.
- The UI consumes those mapped outcomes through `Resource`, sync state, or feature state models.
- Raw backend wording should not leak into screens unless it has been intentionally approved as user-facing copy.

### Design Rule

- Domain and presentation layers should not parse HTTP or Retrofit details directly.
- Transport-specific failure interpretation belongs in `data:network` or `data:repository`.
- Error messages should describe what the user can understand or do next.

## UI Behavior Rules

Error handling is not only about showing red text. It also changes interaction behavior.

### Rules

- Disable actions that are impossible to complete safely, such as manual sync while offline.
- Show offline alerts where connectivity materially affects the feature.
- Keep local-first features usable even when remote sync is unavailable.
- Preserve the last valid successful state where that improves continuity, but do not present stale success as current truth.

## Consequences

- The project becomes more predictable because failures are handled consistently.
- The data layer takes on more responsibility for translating technical failures into stable app behavior.
- The UI becomes clearer because it responds to network state instead of guessing.
- Additional backend sophistication later, such as structured error bodies or richer retry rules, can be added without redesigning presentation modules.
