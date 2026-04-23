package com.books.domain.usecase.sell

import com.books.domain.repository.SellRepository
import com.books.domain.usecase.SuspendBaseUseCase

class DeleteSellBooksUseCase(
    private val repository: SellRepository,
) : SuspendBaseUseCase<List<String>, Unit> {
    override suspend fun call(input: List<String>) = repository.deleteBooks(input)
}
