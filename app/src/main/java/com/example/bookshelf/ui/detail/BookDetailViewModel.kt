package com.example.bookshelf.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bookshelf.data.model.Book
import com.example.bookshelf.data.network.BookshelfService
import com.example.bookshelf.data.repository.BooksRepository
import com.example.bookshelf.data.repository.NetworkBooksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import retrofit2.HttpException

sealed class BookDetailUiState {
    object Loading : BookDetailUiState()
    data class Success(val book: Book) : BookDetailUiState()
    data class Error(val message: String) : BookDetailUiState()
}

class BookDetailViewModel(
    private val repository: BooksRepository,
    private val bookId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow<BookDetailUiState>(BookDetailUiState.Loading)
    val uiState: StateFlow<BookDetailUiState> = _uiState.asStateFlow()

    init {
        getBookDetails(bookId)
    }

    fun retryLoadDetails() {
        getBookDetails(bookId)
    }

    private fun getBookDetails(id: String) {
        _uiState.value = BookDetailUiState.Loading
        viewModelScope.launch {
            try {
                val book = repository.getBook(id)
                _uiState.value = BookDetailUiState.Success(book)
            } catch (e: Exception) {
                val errorMessage = when (e) {
                    is IOException -> "Network Error: Please check your internet connection and try again."
                    is HttpException -> "Server Error: Could not reach the book service. (${e.code()})"
                    else -> "An unexpected error occurred: ${e.localizedMessage}"
                }
                _uiState.value = BookDetailUiState.Error(errorMessage)
            }
        }
    }

    companion object {
        fun provideFactory(bookId: String): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val apiService = BookshelfService.apiService
                    val repository = NetworkBooksRepository(apiService)
                    return BookDetailViewModel(repository, bookId) as T
                }
            }
    }
}