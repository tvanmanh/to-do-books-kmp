package com.books.domain.usecase.sell

import com.books.domain.adapter.toData
import com.books.domain.model.domain.SellBookDomain
import com.books.domain.repository.SellRepository
import com.books.domain.usecase.SuspendBaseUseCase
import com.books.shared.bridge.time.Time

/**
 * Validates local sell drafts before they reach the repository layer.
 */
class SaveSellBookUseCase(
    private val repository: SellRepository,
) : SuspendBaseUseCase<SaveSellBookParams, Result<Unit>> {
    override suspend fun call(input: SaveSellBookParams): Result<Unit> {
        if (input.title.isBlank()) return Result.failure(IllegalArgumentException("Title is required"))
        if (input.author.isBlank()) return Result.failure(IllegalArgumentException("Author is required"))

        val amount = input.price.toDoubleOrNull()
            ?: return Result.failure(IllegalArgumentException("Price must be numeric"))
        if (amount <= 0.0) return Result.failure(IllegalArgumentException("Price must be greater than zero"))

        return repository.saveBook(
            SellBookDomain(
                id = input.id ?: "sell-${Time.now()}",
                title = input.title.trim(),
                author = input.author.trim(),
                condition = input.condition.ifBlank { "Good" },
                price = amount,
                notes = input.notes.trim(),
                updatedAt = Time.now(),
                pendingSync = true,
            ).toData(),
        )
    }
}
