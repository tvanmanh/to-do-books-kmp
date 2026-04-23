package com.books.data.network.mock

import com.books.data.network.model.BuyBookDto
import com.books.data.network.model.CallContactDto
import com.books.data.network.model.ContactPageDto
import com.books.data.network.model.SyncResponseDto
import com.books.shared.bridge.time.Time

/**
 * Shared in-memory mock backend used by both Android and iOS demo network flows.
 *
 * Keeping this in common code ensures both platforms expose the same catalog,
 * contact paging rules, and simulated live-counter behavior.
 */
class MockBooksRemoteStore {
    private val serverBootAt = Time.now()

    private val catalog = List(15) { index ->
        BuyBookDto(
            id = "book-$index",
            title = "Book Title ${index + 1}",
            author = "Author ${index + 1}",
            genre = listOf("Novel", "Business", "Biography")[index % 3],
            price = 10.0 + index,
            rating = 3.5 + (index % 2),
            description = "A curated summary for book ${index + 1}.",
            stock = 2 + index,
            updatedAt = Time.now() - index * 1_000L,
        )
    }

    private val baseContacts = List(18) { index ->
        CallContactDto(
            id = "contact-$index",
            name = "Store ${(index + 1).toString().padStart(2, '0')}",
            genre = listOf("Fiction", "Science", "History")[index % 3],
            phone = "0900-000-${100 + index}",
            priority = (index % 5) + 1,
        )
    }

    fun contactPage(page: Int, filter: String, sort: String): ContactPageDto {
        val filtered = simulatedContacts()
            .filter {
                filter.isBlank() ||
                    it.name.contains(filter, ignoreCase = true) ||
                    it.genre.contains(filter, ignoreCase = true)
            }
            .sortedWith(contactComparator(sort))
        val totalPages = (filtered.size + CONTACT_PAGE_SIZE - 1) / CONTACT_PAGE_SIZE
        val safePage = page.coerceIn(1, totalPages.coerceAtLeast(1))
        return ContactPageDto(
            items = filtered.drop((safePage - 1) * CONTACT_PAGE_SIZE).take(CONTACT_PAGE_SIZE),
            page = safePage,
            totalPages = totalPages.coerceAtLeast(1),
            totalItems = filtered.size,
            lastSyncAt = Time.now(),
        )
    }

    fun contactCount(): Int = simulatedContacts().size

    fun catalog(query: String, sort: String): List<BuyBookDto> = catalog
        .filter {
            query.isBlank() ||
                it.title.contains(query, ignoreCase = true) ||
                it.author.contains(query, ignoreCase = true)
        }
        .sortedWith(
            when (sort) {
                "AUTHOR" -> compareBy { it.author }
                "PRICE_ASC" -> compareBy { it.price }
                "PRICE_DESC" -> compareByDescending<BuyBookDto> { it.price }
                else -> compareBy { it.title }
            },
        )

    fun detail(id: String): BuyBookDto = catalog.first { it.id == id }

    fun syncResponse(itemCount: Int): SyncResponseDto = SyncResponseDto(
        syncedCount = itemCount,
        conflictedIds = emptyList(),
        syncedAt = Time.now(),
    )

    private fun contactComparator(sort: String): Comparator<CallContactDto> = when (sort) {
        "PRIORITY" -> compareByDescending<CallContactDto> { it.priority }.thenBy { it.name }
        "GENRE" -> compareBy<CallContactDto> { it.genre }.thenBy { it.name }
        else -> compareBy { it.name }
    }

    private fun simulatedContacts(): List<CallContactDto> {
        val additionalContacts = ((Time.now() - serverBootAt) / CONTACT_REFRESH_WINDOW_MILLIS)
            .toInt()
            .coerceIn(0, MAX_SIMULATED_NEW_CONTACTS)
        val extra = List(additionalContacts) { index ->
            val number = baseContacts.size + index + 1
            CallContactDto(
                id = "contact-live-$number",
                name = "Store ${number.toString().padStart(2, '0')}",
                genre = listOf("Fiction", "Science", "History")[number % 3],
                phone = "0900-001-${(100 + number).toString().padStart(3, '0')}",
                priority = (number % 5) + 1,
            )
        }
        return baseContacts + extra
    }

    private companion object {
        const val CONTACT_PAGE_SIZE = 5
        const val CONTACT_REFRESH_WINDOW_MILLIS = 30_000L
        const val MAX_SIMULATED_NEW_CONTACTS = 6
    }
}
