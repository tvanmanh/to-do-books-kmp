# Unit Test Results

## Latest Run

- Date: April 24, 2026
- Command:

```bash
./gradlew testDebugUnitTest
```

- Result: `PASSED`
- Total executed tests: `64`
- Passed: `64`
- Failed: `0`
- Skipped: `0`

## Module Summary

| Module | Test Classes | Executed | Result |
| ------ | ------------ | -------- | ------ |
| `:domain` | `SaveSellBookUseCaseTest`, `UseCaseDelegationTest` | `18` | `PASSED` |
| `:data:network` | `BooksRemoteDataSourceTest` | `6` | `PASSED` |
| `:data:database` | `BooksDatabaseSeederTest`, `SellBookLocalDataSourceImplTest`, `SyncStateLocalDataSourceImplTest`, `WishlistLocalDataSourceImplTest` | `12` | `PASSED` |
| `:data:repository` | `RepositoryUtilsTest`, `SellRepositoryImplTest` | `8` | `PASSED` |
| `:presentation:buy` | `BuyDetailViewModelTest`, `BuyViewModelTest` | `5` | `PASSED` |
| `:presentation:call` | `CallViewModelTest` | `6` | `PASSED` |
| `:presentation:home` | `HomeViewModelTest` | `1` | `PASSED` |
| `:presentation:sell` | `SellViewModelTest` | `5` | `PASSED` |
| `:presentation:sync` | `SyncViewModelTest` | `3` | `PASSED` |

## Class Summary

| Test Class | Executed | Result |
| ---------- | -------- | ------ |
| `SaveSellBookUseCaseTest` | `7` | `PASSED` |
| `UseCaseDelegationTest` | `11` | `PASSED` |
| `BooksRemoteDataSourceTest` | `6` | `PASSED` |
| `BooksDatabaseSeederTest` | `3` | `PASSED` |
| `SellBookLocalDataSourceImplTest` | `4` | `PASSED` |
| `SyncStateLocalDataSourceImplTest` | `1` | `PASSED` |
| `WishlistLocalDataSourceImplTest` | `4` | `PASSED` |
| `RepositoryUtilsTest` | `3` | `PASSED` |
| `SellRepositoryImplTest` | `5` | `PASSED` |
| `BuyDetailViewModelTest` | `1` | `PASSED` |
| `BuyViewModelTest` | `4` | `PASSED` |
| `CallViewModelTest` | `6` | `PASSED` |
| `HomeViewModelTest` | `1` | `PASSED` |
| `SellViewModelTest` | `5` | `PASSED` |
| `SyncViewModelTest` | `3` | `PASSED` |

## Notes

- The project now prints readable per-test and per-class results directly in the CLI while `testDebugUnitTest` runs.
- Some modules reported `NO-SOURCE` for Android unit tests in this run:
  - `:app`
  - `:composeApp`
  - `:di`
  - `:navigation`
  - `:shared`
