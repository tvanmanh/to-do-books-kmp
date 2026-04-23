package com.books.domain.usecase.buy

import com.books.domain.adapter.mapData
import com.books.domain.adapter.toDomain
import com.books.domain.model.domain.BuyBookDetailDomain
import com.books.domain.repository.BuyRepository
import com.books.domain.usecase.BaseUseCase
import com.books.shared.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveBuyDetailUseCase(
    private val repository: BuyRepository,
) : BaseUseCase<String, Flow<Resource<BuyBookDetailDomain>>> {
    override fun call(input: String): Flow<Resource<BuyBookDetailDomain>> =
        repository.observeBookDetail(input).map { resource -> resource.mapData { detail -> detail.toDomain() } }
}
