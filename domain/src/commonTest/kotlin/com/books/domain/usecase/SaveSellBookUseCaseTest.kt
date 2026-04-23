package com.books.domain.usecase

import com.books.domain.model.data.SellBookData
import com.books.domain.repository.SellRepository
import com.books.domain.usecase.sell.SaveSellBookParams
import com.books.domain.usecase.sell.SaveSellBookUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Covers sell-draft validation and mapping rules before data reaches the repository layer.
 */
class SaveSellBookUseCaseTest {
    private var savedBook: SellBookData? = null
    private val repository = object : SellRepository {
        override fun observeSellBooks() = kotlinx.coroutines.flow.emptyFlow<List<SellBookData>>()

        override suspend fun saveBook(book: SellBookData): Result<Unit> {
            savedBook = book
            return Result.success(Unit)
        }

        override suspend fun deleteBooks(ids: List<String>) = Unit

        override suspend fun undoDelete() = Unit
    }

    @Test
    // Reject a draft that omits the required title field.
    fun rejectsBlankTitle() = kotlinx.coroutines.test.runTest {
        val result = SaveSellBookUseCase(repository).call(
            SaveSellBookParams("", "", "Author", "Good", "10", ""),
        )
        assertTrue(result.isFailure)
    }

    @Test
    // Reject a draft that omits the required author field.
    fun rejectsBlankAuthor() = kotlinx.coroutines.test.runTest {
        val result = SaveSellBookUseCase(repository).call(
            SaveSellBookParams("", "Title", "", "Good", "10", ""),
        )
        assertTrue(result.isFailure)
    }

    @Test
    // Reject a draft whose price cannot be parsed as a number.
    fun rejectsNonNumericPrice() = kotlinx.coroutines.test.runTest {
        val result = SaveSellBookUseCase(repository).call(
            SaveSellBookParams("", "Title", "Author", "Good", "x", ""),
        )
        assertTrue(result.isFailure)
    }

    @Test
    // Reject zero-priced drafts because listings must have a positive price.
    fun rejectsZeroPrice() = kotlinx.coroutines.test.runTest {
        val result = SaveSellBookUseCase(repository).call(
            SaveSellBookParams("", "Title", "Author", "Good", "0", ""),
        )
        assertTrue(result.isFailure)
    }

    @Test
    // Allow a valid draft to pass validation and return a success result.
    fun acceptsValidDraft() = kotlinx.coroutines.test.runTest {
        val result = SaveSellBookUseCase(repository).call(
            SaveSellBookParams("", "Title", "Author", "Good", "20", ""),
        )
        assertFalse(result.isFailure)
    }

    @Test
    // Normalize user input before persistence by trimming text and defaulting empty condition values.
    fun trimsFieldsAndDefaultsConditionBeforeSaving() = kotlinx.coroutines.test.runTest {
        SaveSellBookUseCase(repository).call(
            SaveSellBookParams(
                id = null,
                title = "  Title  ",
                author = "  Author  ",
                condition = "",
                price = "20",
                notes = "  Notes  ",
            ),
        )

        val book = assertNotNull(savedBook)
        assertEquals("Title", book.title)
        assertEquals("Author", book.author)
        assertEquals("Good", book.condition)
        assertEquals("Notes", book.notes)
        assertEquals(20.0, book.price)
        assertTrue(book.pendingSync)
        assertTrue(book.id.startsWith("sell-"))
    }

    @Test
    // Preserve the existing id when editing a listing instead of generating a new draft id.
    fun keepsExistingIdWhenUpdatingDraft() = kotlinx.coroutines.test.runTest {
        SaveSellBookUseCase(repository).call(
            SaveSellBookParams(
                id = "sell-123",
                title = "Title",
                author = "Author",
                condition = "Fair",
                price = "12.5",
                notes = "",
            ),
        )

        assertEquals("sell-123", assertNotNull(savedBook).id)
    }
}
