package com.books.domain.usecase.sell

import com.books.domain.adapter.toDomain
import com.books.domain.model.domain.SellBookDomain
import com.books.domain.repository.SellRepository
import com.books.domain.usecase.NoInputUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveSellBooksUseCase(
    private val repository: SellRepository,
) : NoInputUseCase<Flow<List<SellBookDomain>>> {
    override fun call(): Flow<List<SellBookDomain>> = repository.observeSellBooks().map { books ->
        books.map { it.toDomain() }
    }
}
