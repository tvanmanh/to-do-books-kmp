package com.books.domain.usecase.buy

import com.books.domain.adapter.mapData
import com.books.domain.adapter.toDomain
import com.books.domain.model.domain.BuyBookDomain
import com.books.domain.repository.BuyRepository
import com.books.domain.usecase.BaseUseCase
import com.books.shared.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveBuyCatalogUseCase(
    private val repository: BuyRepository,
) : BaseUseCase<ObserveBuyCatalogParams, Flow<Resource<List<BuyBookDomain>>>> {
    override fun call(input: ObserveBuyCatalogParams): Flow<Resource<List<BuyBookDomain>>> {
        return repository.observeCatalog(query = input.query, sort = input.sort)
            .map { resource -> resource.mapData { books -> books.map { it.toDomain() } } }
    }
}
