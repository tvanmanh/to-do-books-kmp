package com.books.presentation.sell

import com.books.domain.model.data.SellBookData
import com.books.domain.repository.SellRepository
import com.books.domain.usecase.sell.DeleteSellBooksUseCase
import com.books.domain.usecase.sell.ObserveSellBooksUseCase
import com.books.domain.usecase.sell.SaveSellBookUseCase
import com.books.domain.usecase.sell.UndoSellDeleteUseCase
import com.books.presentation.sell.viewmodel.SellViewModel
import com.books.shared.rsc.strings.StringsApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
/**
 * Verifies sell-screen form state, save feedback, and delete/undo actions.
 */
class SellViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    // Form updates from the UI should be reflected immediately in the exposed screen state.
    fun updatesFormState() {
        val viewModel = newViewModel()

        viewModel.updateForm { it.copy(title = "Book") }

        assertEquals("Book", viewModel.form.value.title)
    }

    @Test
    // A successful save should show the success message and forward the normalized listing to the repository.
    fun saveSetsSuccessMessage() = runTest {
        val repository = FakeSellRepository()
        val viewModel = newViewModel(repository)
        viewModel.updateForm { it.copy(title = "Book", author = "Author", price = "12", condition = "Good") }

        viewModel.save()
        advanceUntilIdle()

        assertEquals(StringsApp.listingSavedMessage, viewModel.form.value.message)
        assertEquals("Book", repository.savedBooks.single().title)
    }

    @Test
    // Repository failures should surface their error message to the form state.
    fun saveSetsFailureMessageWhenRepositoryFails() = runTest {
        val repository = FakeSellRepository(saveResult = Result.failure(IllegalStateException("save failed")))
        val viewModel = newViewModel(repository)
        viewModel.updateForm { it.copy(title = "Book", author = "Author", price = "12", condition = "Good") }

        viewModel.save()
        advanceUntilIdle()

        assertEquals("save failed", viewModel.form.value.message)
    }

    @Test
    // Batch delete should delegate the selected ids and show a count-aware confirmation message.
    fun deleteUpdatesMessageAndDelegatesIds() = runTest {
        val repository = FakeSellRepository()
        val viewModel = newViewModel(repository)

        viewModel.delete(listOf("1", "2"))
        advanceUntilIdle()

        assertEquals(StringsApp.deletedItems(2), viewModel.form.value.message)
        assertEquals(listOf(listOf("1", "2")), repository.deletedBatches)
    }

    @Test
    // Undo delete should delegate restoration and report completion back to the UI.
    fun undoDeleteUpdatesMessageAndDelegatesCall() = runTest {
        val repository = FakeSellRepository()
        val viewModel = newViewModel(repository)

        viewModel.undoDelete()
        advanceUntilIdle()

        assertEquals(StringsApp.undoCompletedMessage, viewModel.form.value.message)
        assertTrue(repository.undoCalled)
    }
}

private fun newViewModel(repository: FakeSellRepository = FakeSellRepository()) = SellViewModel(
    observeSellBooksUseCase = ObserveSellBooksUseCase(repository),
    saveSellBookUseCase = SaveSellBookUseCase(repository),
    deleteSellBooksUseCase = DeleteSellBooksUseCase(repository),
    undoSellDeleteUseCase = UndoSellDeleteUseCase(repository),
)

private class FakeSellRepository(
    private val saveResult: Result<Unit> = Result.success(Unit),
) : SellRepository {
    val books = MutableStateFlow(emptyList<SellBookData>())
    val savedBooks = mutableListOf<SellBookData>()
    val deletedBatches = mutableListOf<List<String>>()
    var undoCalled = false

    override fun observeSellBooks() = books

    override suspend fun saveBook(book: SellBookData): Result<Unit> {
        savedBooks += book
        if (saveResult.isSuccess) {
            books.value = listOf(book) + books.value.filterNot { it.id == book.id }
        }
        return saveResult
    }

    override suspend fun deleteBooks(ids: List<String>) {
        deletedBatches += ids
        books.value = books.value.filterNot { it.id in ids }
    }

    override suspend fun undoDelete() {
        undoCalled = true
    }
}
