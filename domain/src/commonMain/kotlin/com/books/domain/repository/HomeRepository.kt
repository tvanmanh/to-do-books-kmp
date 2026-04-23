package com.books.domain.repository

import com.books.domain.model.data.HomeSummaryData
import kotlinx.coroutines.flow.Flow

/** Domain contract for the aggregated home dashboard summary. */
interface HomeRepository {
    /** Emits the current entry-point counters shown on the home screen. */
    fun observeSummary(): Flow<HomeSummaryData>
}
