package com.books.domain.usecase.buy

import com.books.domain.repository.BuyRepository
import com.books.domain.usecase.SuspendBaseUseCase

class ToggleWishlistUseCase(
    private val repository: BuyRepository,
) : SuspendBaseUseCase<String, Unit> {
    override suspend fun call(input: String) = repository.toggleWishlist(input)
}
