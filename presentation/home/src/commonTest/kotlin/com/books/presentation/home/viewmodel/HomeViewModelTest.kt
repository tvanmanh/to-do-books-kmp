package com.books.presentation.home.viewmodel

import com.books.domain.model.data.HomeSummaryData
import com.books.domain.model.domain.HomeSummaryDomain
import com.books.domain.repository.HomeRepository
import com.books.domain.usecase.home.ObserveHomeSummaryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
/**
 * Verifies the home screen keeps reflecting repository summary updates while collected by the UI.
 */
class HomeViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    // While the StateFlow is subscribed, repository summary updates should propagate to the screen state.
    fun exposesRepositorySummaryUpdates() = runTest {
        val summaryFlow = MutableStateFlow(HomeSummaryData(1, 2, 3, true, false))
        val viewModel = HomeViewModel(
            ObserveHomeSummaryUseCase(
                object : HomeRepository {
                    override fun observeSummary() = summaryFlow
                },
            ),
        )
        val collectionJob = launch { viewModel.summary.collect { } }
        advanceUntilIdle()

        summaryFlow.value = HomeSummaryData(4, 5, 6, false, true)
        advanceUntilIdle()

        assertEquals(HomeSummaryDomain(4, 5, 6, false, true), viewModel.summary.value)
        collectionJob.cancel()
    }
}
