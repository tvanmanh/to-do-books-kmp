package com.books.presentation.call.viewmodel

import com.books.domain.model.data.CallBookContactData
import com.books.domain.model.data.PagedResultData
import com.books.domain.model.domain.CallBookContactDomain
import com.books.domain.repository.CallRepository
import com.books.domain.usecase.call.GetCallContactsUseCase
import com.books.presentation.call.state.CallSortOption
import com.books.shared.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
/**
 * Covers paging, filtering, and sorting behavior for the call-screen state machine.
 */
class CallViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    // The initial load should request page one using the default NAME sort order.
    fun initRefreshesFirstPageWithDefaultNameSort() = runTest {
        val repository = FakeCallRepository(
            responses = ArrayDeque(
                listOf(
                    Resource.Success(
                        PagedResultData(
                            items = listOf(contact("1")),
                            page = 1,
                            totalPages = 2,
                            lastSyncAt = 100L,
                        ),
                    ),
                ),
            ),
        )

        val viewModel = CallViewModel(GetCallContactsUseCase(repository))
        advanceUntilIdle()

        assertEquals(1, repository.requests.size)
        assertEquals(Request(page = 1, filter = "", sort = "NAME"), repository.requests.first())
        assertEquals(1, viewModel.uiState.value.currentPage)
        assertEquals(2, viewModel.uiState.value.totalPages)
        assertEquals(100L, viewModel.uiState.value.lastSyncAt)
    }

    @Test
    // Changing the filter should reset paging and reload the first page for the new query.
    fun onFilterChangeResetsPagingAndRefreshes() = runTest {
        val repository = FakeCallRepository(
            responses = ArrayDeque(
                listOf(
                    successPage(page = 1, totalPages = 3, ids = listOf("1")),
                    successPage(page = 1, totalPages = 1, ids = listOf("2")),
                ),
            ),
        )
        val viewModel = CallViewModel(GetCallContactsUseCase(repository))
        advanceUntilIdle()

        viewModel.onFilterChange("fiction")
        advanceUntilIdle()

        assertEquals("fiction", viewModel.uiState.value.filter)
        assertEquals(Request(page = 1, filter = "fiction", sort = "NAME"), repository.requests.last())
        assertEquals(1, viewModel.uiState.value.currentPage)
        assertEquals(1, viewModel.uiState.value.totalPages)
    }

    @Test
    // Loading the next page should append only new contacts and keep the list stable.
    fun loadNextPageAppendsDistinctContacts() = runTest {
        val repository = FakeCallRepository(
            responses = ArrayDeque(
                listOf(
                    successPage(page = 1, totalPages = 2, ids = listOf("1", "2")),
                    successPage(page = 2, totalPages = 2, ids = listOf("2", "3")),
                ),
            ),
        )
        val viewModel = CallViewModel(GetCallContactsUseCase(repository))
        advanceUntilIdle()

        viewModel.loadNextPage()
        advanceUntilIdle()

        val contacts = (viewModel.uiState.value.data as Resource.Success).data
        assertEquals(listOf("1", "2", "3"), contacts.map { it.id })
        assertEquals(2, viewModel.uiState.value.currentPage)
        assertFalse(viewModel.uiState.value.isLoadingMore)
    }

    @Test
    // Reaching the last page should prevent any extra repository request.
    fun loadNextPageDoesNothingOnLastPage() = runTest {
        val repository = FakeCallRepository(
            responses = ArrayDeque(listOf(successPage(page = 1, totalPages = 1, ids = listOf("1")))),
        )
        val viewModel = CallViewModel(GetCallContactsUseCase(repository))
        advanceUntilIdle()

        viewModel.loadNextPage()
        advanceUntilIdle()

        assertEquals(1, repository.requests.size)
    }

    @Test
    // A paging error should stop the loading indicator and preserve the contacts already shown.
    fun loadNextPageErrorStopsLoadingAndKeepsExistingData() = runTest {
        val repository = FakeCallRepository(
            responses = ArrayDeque(
                listOf(
                    successPage(page = 1, totalPages = 2, ids = listOf("1")),
                    Resource.Error("boom"),
                ),
            ),
        )
        val viewModel = CallViewModel(GetCallContactsUseCase(repository))
        advanceUntilIdle()

        viewModel.loadNextPage()
        advanceUntilIdle()

        val contacts = (viewModel.uiState.value.data as Resource.Success).data
        assertEquals(listOf("1"), contacts.map { it.id })
        assertFalse(viewModel.uiState.value.isLoadingMore)
        assertEquals(1, viewModel.uiState.value.currentPage)
    }

    @Test
    // Changing sort should restart the list from page one using the selected order.
    fun onSortChangeRefreshesFromFirstPage() = runTest {
        val repository = FakeCallRepository(
            responses = ArrayDeque(
                listOf(
                    successPage(page = 1, totalPages = 2, ids = listOf("1")),
                    successPage(page = 1, totalPages = 2, ids = listOf("2")),
                ),
            ),
        )
        val viewModel = CallViewModel(GetCallContactsUseCase(repository))
        advanceUntilIdle()

        viewModel.onSortChange(CallSortOption.PRIORITY)
        advanceUntilIdle()

        assertEquals(CallSortOption.PRIORITY, viewModel.uiState.value.sort)
        assertEquals(Request(page = 1, filter = "", sort = "PRIORITY"), repository.requests.last())
    }
}

private data class Request(val page: Int, val filter: String, val sort: String)

private class FakeCallRepository(
    val responses: ArrayDeque<Resource<PagedResultData<CallBookContactData>>>,
) : CallRepository {
    val requests = mutableListOf<Request>()

    override suspend fun getContacts(page: Int, filter: String, sort: String): Resource<PagedResultData<CallBookContactData>> {
        requests += Request(page, filter, sort)
        return responses.removeFirst()
    }
}

private fun successPage(page: Int, totalPages: Int, ids: List<String>): Resource.Success<PagedResultData<CallBookContactData>> {
    return Resource.Success(
        PagedResultData(
            items = ids.map(::contact),
            page = page,
            totalPages = totalPages,
            lastSyncAt = 100L + page,
        ),
    )
}

private fun contact(id: String) = CallBookContactData(
    id = id,
    name = "Store $id",
    genre = "Genre",
    phone = "0900",
    priority = 1,
)
