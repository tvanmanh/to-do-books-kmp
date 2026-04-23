package com.books.domain.usecase.sell

import com.books.domain.repository.SellRepository
import com.books.domain.usecase.SuspendNoInputUseCase

class UndoSellDeleteUseCase(
    private val repository: SellRepository,
) : SuspendNoInputUseCase<Unit> {
    override suspend fun call() = repository.undoDelete()
}
