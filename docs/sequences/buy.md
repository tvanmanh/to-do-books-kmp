# Buy Feature Sequence

The Buy flow combines remote catalog data with locally stored wishlist state. The repository is responsible for merging those two sources into a stream the UI can render directly.

```mermaid
sequenceDiagram
    participant UI as "Buy Screen"
    participant VM as "BuyViewModel"
    participant UC as "ObserveBuyCatalogUseCase"
    participant REPO as "BuyRepository"
    participant REMOTE as "BooksRemoteDataSource"
    participant LOCAL as "WishlistLocalDataSource"

    UI->>VM: Update query or sort
    VM->>UC: call(query, sort)
    UC->>REPO: observeCatalog(query, sort)
    REPO->>REMOTE: fetch catalog
    REPO->>LOCAL: observe wishlist ids
    REMOTE-->>REPO: Book data list
    LOCAL-->>REPO: Wishlist ids
    REPO-->>VM: Resource<List<BuyBookDomain>>
    VM-->>UI: Render catalog with wishlist state
```
