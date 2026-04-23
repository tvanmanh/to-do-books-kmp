package com.books.domain.usecase.call

import com.books.domain.adapter.mapData
import com.books.domain.adapter.toDomain
import com.books.domain.model.domain.CallBookContactDomain
import com.books.domain.model.domain.PagedResultDomain
import com.books.domain.repository.CallRepository
import com.books.domain.usecase.SuspendBaseUseCase
import com.books.shared.utils.Resource

class GetCallContactsUseCase(
    private val repository: CallRepository,
) : SuspendBaseUseCase<GetCallContactsParams, Resource<PagedResultDomain<CallBookContactDomain>>> {
    override suspend fun call(input: GetCallContactsParams): Resource<PagedResultDomain<CallBookContactDomain>> {
        return repository.getContacts(page = input.page, filter = input.filter, sort = input.sort)
            .mapData { page -> page.toDomain { it.toDomain() } }
    }
}
