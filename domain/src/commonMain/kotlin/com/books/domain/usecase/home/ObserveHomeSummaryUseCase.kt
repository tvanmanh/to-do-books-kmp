package com.books.domain.usecase.home

import com.books.domain.adapter.toDomain
import com.books.domain.model.domain.HomeSummaryDomain
import com.books.domain.repository.HomeRepository
import com.books.domain.usecase.NoInputUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveHomeSummaryUseCase(
    private val repository: HomeRepository,
) : NoInputUseCase<Flow<HomeSummaryDomain>> {
    override fun call(): Flow<HomeSummaryDomain> = repository.observeSummary().map { summary -> summary.toDomain() }
}
