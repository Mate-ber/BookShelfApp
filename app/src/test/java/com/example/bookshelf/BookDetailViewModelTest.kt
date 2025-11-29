package com.example.bookshelf

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.bookshelf.data.model.Book
import com.example.bookshelf.ui.detail.BookDetailUiState
import com.example.bookshelf.ui.detail.BookDetailViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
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

@ExperimentalCoroutinesApi
class BookDetailViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeRepository: FakeBooksRepository
    private val TEST_BOOK_ID = "id1"

    @Before
    fun setup() {
        fakeRepository = FakeBooksRepository()
        fakeRepository.bookListToReturn = listOf(
            Book(TEST_BOOK_ID, "Detail Book Title", "Full description.", "http://image.jpg")
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialLoad_failure_returnsError() = runTest {
        fakeRepository.shouldReturnError = true
        val viewModel = BookDetailViewModel(fakeRepository, TEST_BOOK_ID)

        advanceUntilIdle()

        val errorState = viewModel.uiState.first()
        assertTrue(errorState is BookDetailUiState.Error)
    }

    @Test
    fun retryLoadDetails_successAfterFailure() = runTest {
        fakeRepository.shouldReturnError = true
        val viewModel = BookDetailViewModel(fakeRepository, TEST_BOOK_ID)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.first() is BookDetailUiState.Error)

        fakeRepository.shouldReturnError = false
        viewModel.retryLoadDetails()

        advanceUntilIdle()

        val successState = viewModel.uiState.first()
        assertTrue(successState is BookDetailUiState.Success)
        val book = (successState as BookDetailUiState.Success).book
        assertEquals(TEST_BOOK_ID, book.id)
    }
}