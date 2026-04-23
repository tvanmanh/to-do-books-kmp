package com.books.domain.repository

import com.books.domain.model.data.CallBookContactData
import com.books.domain.model.data.PagedResultData
import com.books.shared.utils.Resource

/** Domain contract for the outreach/contact queue. */
interface CallRepository {
    /**
     * Loads one page of contacts using the requested [page], text [filter], and [sort] mode.
     */
    suspend fun getContacts(page: Int, filter: String, sort: String): Resource<PagedResultData<CallBookContactData>>
}
