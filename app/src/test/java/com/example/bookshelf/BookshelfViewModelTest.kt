package com.example.bookshelf

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.bookshelf.ui.list.BookshelfUiState
import com.example.bookshelf.ui.list.BookshelfViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds

@ExperimentalCoroutinesApi
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = StandardTestDispatcher()
) : org.junit.rules.TestWatcher() {
    override fun starting(description: org.junit.runner.Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: org.junit.runner.Description) {
        Dispatchers.resetMain()
    }
}

@ExperimentalCoroutinesApi
class BookshelfViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: BookshelfViewModel
    private lateinit var fakeRepository: FakeBooksRepository

    @Before
    fun setup() {
        fakeRepository = FakeBooksRepository()
        viewModel = BookshelfViewModel(fakeRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialSearch_success_loadsBooks() = runTest {
        advanceUntilIdle()

        val successState = viewModel.uiState.first()
        assertTrue(successState is BookshelfUiState.Success)
        assertEquals(2, (successState as BookshelfUiState.Success).books.size)
    }

    @Test
    fun initialSearch_fails_returnsError() = runTest {
        val failingRepository = FakeBooksRepository().apply {
            shouldReturnError = true
        }
        val failingViewModel = BookshelfViewModel(failingRepository)

        advanceUntilIdle()

        val errorState = failingViewModel.uiState.first()
        assertTrue(errorState is BookshelfUiState.Error)
    }

    @Test
    fun updateQuery_lessThanMinLength_doesNotSearch() = runTest {
        advanceUntilIdle()

        viewModel.updateQuery("ab")

        advanceTimeBy(500.milliseconds)
        advanceUntilIdle()

        val stateAfterShortQuery = viewModel.uiState.first()
        assertTrue(stateAfterShortQuery is BookshelfUiState.Success)
    }

    @Test
    fun updateQuery_validLength_triggersDebouncedSearch() = runTest {
        advanceUntilIdle()

        viewModel.updateQuery("Test")

        advanceTimeBy(200.milliseconds)

        val stateDuringDebounce = viewModel.uiState.first()
        assertTrue(stateDuringDebounce is BookshelfUiState.Success)
        assertEquals(2, (stateDuringDebounce as BookshelfUiState.Success).books.size)

        advanceUntilIdle()

        val finalState = viewModel.uiState.first()
        assertTrue(finalState is BookshelfUiState.Success)
        assertEquals(2, (finalState as BookshelfUiState.Success).books.size)
    }

    @Test
    fun search_withNoMatches_returnsEmptyList() = runTest {
        advanceUntilIdle()

        viewModel.updateQuery("NoSuchBook")

        advanceUntilIdle()

        val emptyState = viewModel.uiState.first()
        assertTrue(emptyState is BookshelfUiState.Success)
        assertEquals(0, (emptyState as BookshelfUiState.Success).books.size)
    }

    @Test
    fun retrySearch_returnsToErrorState_whenRepositoryFails() = runTest {
        advanceUntilIdle()

        fakeRepository.shouldReturnError = true

        viewModel.retrySearch()
        advanceUntilIdle()

        val errorState = viewModel.uiState.first()
        assertTrue(errorState is BookshelfUiState.Error)
    }
}